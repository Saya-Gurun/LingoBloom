package com.example.service

import android.content.Context
import android.os.Build
import android.util.Log
import com.example.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "LingoBloomStorage"
private const val PREFS_NAME = "lingobloom_storage_maintenance"
private const val KEY_LAST_RUN_MS = "last_maintenance_ms"
private const val KEY_LAST_FREED_BYTES = "last_freed_bytes"

data class StorageUsageSnapshot(
    val userDatabaseBytes: Long = 0L,
    val appCacheBytes: Long = 0L,
    val adWebViewCacheBytes: Long = 0L,
    val userPrefsBytes: Long = 0L,
    val lastCleanedAtMs: Long = 0L,
    val lastFreedBytes: Long = 0L,
) {
    val cleanableCacheBytes: Long
        get() = appCacheBytes + adWebViewCacheBytes

    val totalManagedAppDataBytes: Long
        get() = userDatabaseBytes + appCacheBytes + adWebViewCacheBytes + userPrefsBytes
}

data class StorageMaintenanceReport(
    val ranCleanup: Boolean,
    val freedBytes: Long,
    val deletedFilesCount: Int,
    val walCheckpointed: Boolean,
    val snapshotAfter: StorageUsageSnapshot,
)

/**
 * Automated, non-blocking storage & cache hygiene manager with:
 * - TTL expiration for WebView / AdMob / temporary caches
 * - LRU size-bounded eviction (oldest modified files deleted first down to budget)
 * - Safe SQLite WAL checkpoint (`PRAGMA wal_checkpoint(TRUNCATE)`)
 * - Strict protection for user progress DB (`lingobloom.db`) and SharedPreferences
 */
object StorageMaintenanceManager {

    const val DEFAULT_MAX_CACHE_BYTES: Long = 12L * 1024L * 1024L // 12 MB LRU budget
    const val AUTO_TRIGGER_CACHE_BYTES: Long = 16L * 1024L * 1024L // Trigger immediately if > 16 MB
    const val MAINTENANCE_INTERVAL_MS: Long = 6L * 60L * 60L * 1000L // Run periodically every 6h
    const val WEBVIEW_TEMP_TTL_MS: Long = 24L * 60L * 60L * 1000L // 24h TTL for WebView/AdMob temp caches
    const val GENERAL_CACHE_TTL_MS: Long = 48L * 60L * 60L * 1000L // 48h TTL for general cache files
    const val WAL_CHECKPOINT_THRESHOLD_BYTES: Long = 256L * 1024L // 256 KB

    private val maintenanceMutex = Mutex()

    suspend fun inspectStorageUsage(context: Context): StorageUsageSnapshot = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val dbBytes = measureDatabaseBytes(appContext)
        val appCacheBytes = measureAppCacheDirs(appContext)
        val adWebViewBytes = measureAdWebViewCacheDirs(appContext)
        val prefsBytes = measureSharedPrefsBytes(appContext)

        StorageUsageSnapshot(
            userDatabaseBytes = dbBytes,
            appCacheBytes = appCacheBytes,
            adWebViewCacheBytes = adWebViewBytes,
            userPrefsBytes = prefsBytes,
            lastCleanedAtMs = prefs.getLong(KEY_LAST_RUN_MS, 0L),
            lastFreedBytes = prefs.getLong(KEY_LAST_FREED_BYTES, 0L),
        )
    }

    suspend fun runMaintenanceIfNeeded(
        context: Context,
        database: AppDatabase? = null,
        force: Boolean = false,
        nowMs: Long = System.currentTimeMillis(),
        maxCacheBytes: Long = DEFAULT_MAX_CACHE_BYTES,
    ): StorageMaintenanceReport = withContext(Dispatchers.IO) {
        maintenanceMutex.withLock {
            val appContext = context.applicationContext
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val lastRunMs = prefs.getLong(KEY_LAST_RUN_MS, 0L)
            val elapsedMs = nowMs - lastRunMs

            val currentCleanableBytes = measureAppCacheDirs(appContext) + measureAdWebViewCacheDirs(appContext)
            val walFile = File("${appContext.getDatabasePath(AppDatabase.DATABASE_NAME).absolutePath}-wal")
            val walExceedsThreshold = walFile.exists() && walFile.length() >= WAL_CHECKPOINT_THRESHOLD_BYTES

            val shouldRun = force ||
                elapsedMs >= MAINTENANCE_INTERVAL_MS ||
                currentCleanableBytes > AUTO_TRIGGER_CACHE_BYTES ||
                walExceedsThreshold

            if (!shouldRun) {
                return@withLock StorageMaintenanceReport(
                    ranCleanup = false,
                    freedBytes = 0L,
                    deletedFilesCount = 0,
                    walCheckpointed = false,
                    snapshotAfter = inspectSnapshotUnlocked(appContext, prefs),
                )
            }

            var freedBytes = 0L
            var deletedFiles = 0

            val cacheRoots = collectProtectedRootDirs(appContext)
            val cleanableTargets = buildCleanableTargets(appContext)

            // 1. Delete expired temporary/WebView/AdMob files and stale zero-byte temp files
            val remainingEntries = mutableListOf<CachedFileEntry>()
            for ((dir, ttlMs) in cleanableTargets) {
                if (!dir.exists() || !dir.isDirectory) continue
                collectFilesRecursively(dir).forEach { file ->
                    val size = file.length()
                    val ageMs = (nowMs - file.lastModified()).coerceAtLeast(0L)
                    val isTempJunk = (file.name.endsWith(".tmp", ignoreCase = true) ||
                        file.name.endsWith(".part", ignoreCase = true)) && ageMs > 60L * 60L * 1000L
                    val isExpired = ageMs > ttlMs

                    if (force || isExpired || isTempJunk) {
                        if (safeDeleteFile(file, cacheRoots)) {
                            freedBytes += size
                            deletedFiles += 1
                        }
                    } else {
                        remainingEntries.add(
                            CachedFileEntry(
                                file = file,
                                sizeBytes = size,
                                lastModifiedMs = file.lastModified(),
                            )
                        )
                    }
                }
            }

            // 2. LRU eviction if remaining cache still exceeds maxCacheBytes
            var remainingTotal = remainingEntries.sumOf { it.sizeBytes }
            if (remainingTotal > maxCacheBytes) {
                val lruSorted = remainingEntries.sortedBy { it.lastModifiedMs }
                for (entry in lruSorted) {
                    if (remainingTotal <= maxCacheBytes) break
                    if (safeDeleteFile(entry.file, cacheRoots)) {
                        remainingTotal -= entry.sizeBytes
                        freedBytes += entry.sizeBytes
                        deletedFiles += 1
                    }
                }
            }

            // 3. Prune empty child directories inside cache folders (never delete root cache dirs)
            for ((dir, _) in cleanableTargets) {
                pruneEmptySubdirectories(dir, preserveRoot = dir !in collectRemovableAdSubdirs(appContext))
            }

            // 4. Safe SQLite WAL checkpoint (truncates bloated WAL without losing committed rows)
            val walCheckpointed = checkpointDatabaseSafely(database)

            prefs.edit()
                .putLong(KEY_LAST_RUN_MS, nowMs)
                .putLong(KEY_LAST_FREED_BYTES, freedBytes)
                .apply()

            val afterSnapshot = inspectSnapshotUnlocked(appContext, prefs)
            Log.d(
                TAG,
                "Maintenance finished: freed=${freedBytes / 1024}KB, files=$deletedFiles, walCheckpointed=$walCheckpointed, cleanableAfter=${afterSnapshot.cleanableCacheBytes / 1024}KB",
            )
            StorageMaintenanceReport(
                ranCleanup = true,
                freedBytes = freedBytes,
                deletedFilesCount = deletedFiles,
                walCheckpointed = walCheckpointed,
                snapshotAfter = afterSnapshot,
            )
        }
    }

    suspend fun checkpointDatabaseSafely(database: AppDatabase?): Boolean = withContext(Dispatchers.IO) {
        if (database == null) return@withContext false
        runCatching {
            val db = database.openHelper.writableDatabase
            if (db.isOpen) {
                db.query("PRAGMA wal_checkpoint(TRUNCATE)").use { cursor ->
                    cursor.moveToFirst()
                }
                true
            } else {
                false
            }
        }.getOrElse { err ->
            Log.w(TAG, "WAL checkpoint skipped: ${err.message}")
            false
        }
    }

    private fun inspectSnapshotUnlocked(
        appContext: Context,
        prefs: android.content.SharedPreferences,
    ): StorageUsageSnapshot {
        return StorageUsageSnapshot(
            userDatabaseBytes = measureDatabaseBytes(appContext),
            appCacheBytes = measureAppCacheDirs(appContext),
            adWebViewCacheBytes = measureAdWebViewCacheDirs(appContext),
            userPrefsBytes = measureSharedPrefsBytes(appContext),
            lastCleanedAtMs = prefs.getLong(KEY_LAST_RUN_MS, 0L),
            lastFreedBytes = prefs.getLong(KEY_LAST_FREED_BYTES, 0L),
        )
    }

    private fun buildCleanableTargets(context: Context): List<Pair<File, Long>> {
        val list = mutableListOf<Pair<File, Long>>()
        list.add(context.cacheDir to GENERAL_CACHE_TTL_MS)
        context.codeCacheDir?.let { list.add(it to WEBVIEW_TEMP_TTL_MS) }
        context.externalCacheDir?.let { list.add(it to GENERAL_CACHE_TTL_MS) }
        collectRemovableAdSubdirs(context).forEach { dir ->
            list.add(dir to WEBVIEW_TEMP_TTL_MS)
        }
        return list.distinctBy { it.first.absolutePath }
    }

    private fun collectRemovableAdSubdirs(context: Context): List<File> {
        val dataRoot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.dataDir
        } else {
            context.filesDir.parentFile
        }
        val targets = mutableListOf<File>()
        if (dataRoot != null) {
            val webViewDirs = listOf(
                File(dataRoot, "app_webview/Cache"),
                File(dataRoot, "app_webview/Code Cache"),
                File(dataRoot, "app_webview/GPUCache"),
                File(dataRoot, "app_webview/ShaderCache"),
                File(dataRoot, "app_webview/Default/Cache"),
                File(dataRoot, "app_webview/Default/Code Cache"),
                File(dataRoot, "app_webview/Default/GPUCache"),
                File(dataRoot, "app_webview/Service Worker/CacheStorage"),
                File(dataRoot, "app_webview/Service Worker/ScriptCache"),
            )
            targets.addAll(webViewDirs)
        }
        // Only transient AdMob / telemetry cache folders under filesDir (never user DB/prefs)
        val transientFilesDirs = listOf(
            File(context.filesDir, "admob"),
            File(context.filesDir, "gms_ads"),
            File(context.filesDir, "webview_cache"),
        )
        targets.addAll(transientFilesDirs)
        return targets
    }

    private fun collectProtectedRootDirs(context: Context): Set<String> {
        val protected = mutableSetOf<String>()
        protected.add(context.getDatabasePath(AppDatabase.DATABASE_NAME).parentFile?.absolutePath ?: "")
        protected.add(File(context.filesDir.parentFile ?: context.filesDir, "shared_prefs").absolutePath)
        return protected.filter { it.isNotBlank() }.toSet()
    }

    private fun safeDeleteFile(file: File, protectedRoots: Set<String>): Boolean {
        val path = file.absolutePath
        if (protectedRoots.any { root -> path == root || path.startsWith("$root${File.separator}") }) {
            return false
        }
        return runCatching { file.delete() }.getOrDefault(false)
    }

    private fun collectFilesRecursively(dir: File): List<File> {
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        val result = mutableListOf<File>()
        val stack = ArrayDeque<File>()
        stack.addLast(dir)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            val children = current.listFiles() ?: continue
            for (child in children) {
                if (child.isDirectory) {
                    stack.addLast(child)
                } else if (child.isFile) {
                    result.add(child)
                }
            }
        }
        return result
    }

    private fun pruneEmptySubdirectories(dir: File, preserveRoot: Boolean) {
        if (!dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                pruneEmptySubdirectories(child, preserveRoot = false)
            }
        }
        if (!preserveRoot && (dir.listFiles()?.isEmpty() == true)) {
            runCatching { dir.delete() }
        }
    }

    private fun measureDatabaseBytes(context: Context): Long {
        val dbMain = context.getDatabasePath(AppDatabase.DATABASE_NAME)
        val dbWal = File("${dbMain.absolutePath}-wal")
        val dbShm = File("${dbMain.absolutePath}-shm")
        return listOf(dbMain, dbWal, dbShm).sumOf { if (it.exists()) it.length() else 0L }
    }

    private fun measureAppCacheDirs(context: Context): Long {
        return directoryBytes(context.cacheDir) +
            (context.codeCacheDir?.let { directoryBytes(it) } ?: 0L) +
            (context.externalCacheDir?.let { directoryBytes(it) } ?: 0L)
    }

    private fun measureAdWebViewCacheDirs(context: Context): Long {
        return collectRemovableAdSubdirs(context).sumOf { directoryBytes(it) }
    }

    private fun measureSharedPrefsBytes(context: Context): Long {
        val dataRoot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.dataDir
        } else {
            context.filesDir.parentFile
        } ?: return 0L
        return directoryBytes(File(dataRoot, "shared_prefs"))
    }

    private fun directoryBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return collectFilesRecursively(dir).sumOf { it.length() }
    }

    fun formatSizeReadable(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe < 1024L -> "$safe B"
            safe < 1024L * 1024L -> String.format("%.1f KB", safe / 1024.0)
            else -> String.format("%.2f MB", safe / (1024.0 * 1024.0))
        }
    }

    private data class CachedFileEntry(
        val file: File,
        val sizeBytes: Long,
        val lastModifiedMs: Long,
    )
}
