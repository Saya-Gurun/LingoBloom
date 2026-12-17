package com.example.service

import android.content.Context
import com.example.data.local.AppDatabase

object LaunchSessionPrefs {
    private const val PREFS_NAME = "lingobloom_launch_prefs"
    private const val KEY_ACCOUNT_CREATED = "has_completed_account"
    private const val KEY_DARK_MODE = "dark_mode_enabled"
    private const val KEY_SELECTED_COURSE = "selected_course_id"

    enum class InitialRouteDecision {
        CREATE_ACCOUNT,
        MAIN_LEARN,
        UNKNOWN_CHECK_DB,
    }

    fun resolveInitialDecision(context: Context?): InitialRouteDecision {
        if (context == null) return InitialRouteDecision.UNKNOWN_CHECK_DB
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_ACCOUNT_CREATED)) {
            return if (prefs.getBoolean(KEY_ACCOUNT_CREATED, false)) {
                InitialRouteDecision.MAIN_LEARN
            } else {
                InitialRouteDecision.CREATE_ACCOUNT
            }
        }
        val dbExists = appCtx.getDatabasePath(AppDatabase.DATABASE_NAME).exists()
        return if (!dbExists) {
            prefs.edit().putBoolean(KEY_ACCOUNT_CREATED, false).apply()
            InitialRouteDecision.CREATE_ACCOUNT
        } else {
            InitialRouteDecision.UNKNOWN_CHECK_DB
        }
    }

    fun isDarkModeEnabled(context: Context?): Boolean {
        val appCtx = context?.applicationContext ?: return false
        return appCtx
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DARK_MODE, false)
    }

    fun getSelectedCourseId(context: Context?): String {
        val appCtx = context?.applicationContext ?: return "en"
        return appCtx
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SELECTED_COURSE, "en")
            ?: "en"
    }

    fun updateAccountCreated(context: Context?, created: Boolean) {
        val appCtx = context?.applicationContext ?: return
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ACCOUNT_CREATED, created)
            .apply()
    }

    fun updateDarkMode(context: Context?, enabled: Boolean) {
        val appCtx = context?.applicationContext ?: return
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .apply()
    }

    fun updateSelectedCourseId(context: Context?, courseId: String) {
        val appCtx = context?.applicationContext ?: return
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SELECTED_COURSE, courseId)
            .apply()
    }
}
