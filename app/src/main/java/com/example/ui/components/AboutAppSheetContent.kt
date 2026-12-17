package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AboutAppSheetContent(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header Brand Card
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_lingoblom),
                        contentDescription = "LingoBloom",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(36.dp)
                            .widthIn(max = 150.dp),
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            text = "Versi ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Text(
                    text = "Tentang Aplikasi LingoBloom",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = "LingoBloom adalah aplikasi pembelajaran bahasa asing (Bahasa Inggris, Jepang, dan Mandarin) berbasis jalur modul bertahap, cerita dialog interaktif, flashcard visual, serta latihan pelafalan audio langsung dari perangkat Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp,
                )
            }
        }

        AboutMechanismCard(
            icon = Icons.Rounded.Shield,
            iconTint = extended.success,
            title = "Privasi & Penyimpanan Data Lokal",
            points = listOf(
                "Tidak menyimpan data pribadi ke server: LingoBloom tidak meminta email, nomor telepon, kata sandi, ataupun pendaftaran akun online.",
                "Seluruh data Anda—seperti username, progres pelajaran, riwayat cerita, penguasaan kosakata, koin, dan nama sertifikat—disimpan 100% secara lokal di database internal perangkat Android (SQLite/Room).",
                "Pengembang tidak mengumpulkan, membaca, atau membagikan data aktivitas belajar Anda ke server eksternal mana pun.",
                "Begitu Anda pernah membuat username, aplikasi langsung membawa Anda ke halaman belajar utama saat dibuka kembali pada hari berikutnya.",
            ),
        )

        AboutMechanismCard(
            icon = Icons.Rounded.School,
            iconTint = MaterialTheme.colorScheme.primary,
            title = "Mekanisme Belajar, Cerita & Ulasan",
            points = listOf(
                "Setiap kursus bahasa menyediakan 100 unit terstruktur dengan 6 sesi per unit (masing-masing 5 sub-soal = 30 sub-soal per unit, total 600 sesi), 100 tugas cerita percakapan nyata, 100 kuis modul, dan 100 kartu flashcard visual beserta kamus.",
                "Materi pelajaran terbuka bertahap setelah Anda menuntaskan pelajaran sebelumnya, atau dapat dibuka lebih cepat dengan menonton iklan berhadiah.",
                "Latihan pelafalan memakai mesin Text-to-Speech (TTS) bawaan sistem Android dengan kecepatan suara yang dapat disesuaikan (Adaptif, Lambat, atau Normal).",
            ),
        )

        AboutMechanismCard(
            icon = Icons.Rounded.WorkspacePremium,
            iconTint = extended.goldAccent,
            title = "Mekanisme Sertifikat Kelulusan",
            points = listOf(
                "Sertifikat Kelulusan baru terbuka apabila Anda telah menyelesaikan seluruh 600/600 sesi pelajaran (100 unit) sekaligus menuntaskan seluruh 100/100 tugas cerita pada kursus tersebut.",
                "Kartu sertifikat otomatis menyesuaikan isi capaian nyata Anda: total XP, level, rata-rata skor belajar, kosakata yang dikuasai, kuis modul lulus, streak, serta predikat kelulusan.",
                "Setelah terbuka, Anda dapat memasukkan nama lengkap penerima sertifikat sendiri (terpisah dari username) dengan batas pergantian nama maksimal 1 kali sebelum menjadi permanen.",
            ),
        )

        AboutMechanismCard(
            icon = Icons.Rounded.Backup,
            iconTint = MaterialTheme.colorScheme.primary,
            title = "Mekanisme Backup & Pemulihan (JSON)",
            points = listOf(
                "Karena semua data tersimpan lokal di perangkat, Anda dapat mengekspor seluruh progres ke file cadangan (.json) kapan saja lewat menu Backup & Restore Data.",
                "File cadangan JSON dapat dipulihkan (Restore) jika Anda mengganti ponsel atau menginstal ulang aplikasi agar progres dan sertifikat Anda tidak hilang.",
            ),
        )

        AboutMechanismCard(
            icon = Icons.Rounded.MonetizationOn,
            iconTint = extended.goldAccent,
            title = "Koin Virtual & Iklan Berhadiah",
            points = listOf(
                "Koin, nyawa belajar, Streak Freeze, dan Boost 2× XP adalah mekanisme gamifikasi lokal di dalam aplikasi dan tidak melibatkan uang asli.",
                "Iklan berhadiah bersifat opsional untuk membuka materi terkunci lebih cepat atau mengklaim +25 Koin gratis. Penayangan iklan diproses melalui SDK Google AdMob sesuai kebijakan perangkat.",
            ),
        )

        AboutMechanismCard(
            icon = Icons.Rounded.DeleteOutline,
            iconTint = MaterialTheme.colorScheme.error,
            title = "Kendali & Penghapusan Data",
            points = listOf(
                "Anda memegang kendali penuh terhadap data lokal Anda: progres dapat diatur ulang melalui Pengaturan Belajar & Tampilan, atau dihapus sepenuhnya lewat pengaturan sistem Android (Hapus Data / Uninstall).",
            ),
        )

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = onClose,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("close_about_sheet_btn"),
        ) {
            Text(
                text = "Tutup",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun AboutMechanismCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    points: List<String>,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                points.forEach { point ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = iconTint,
                        )
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
