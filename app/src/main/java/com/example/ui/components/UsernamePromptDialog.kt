package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun UsernamePromptDialog(
    initialUsername: String,
    isFirstTime: Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var nameInput by remember(initialUsername) {
        mutableStateOf(if (isFirstTime && initialUsername == "Pembelajar") "" else initialUsername)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = if (isFirstTime) "Selamat Datang di LingoBloom" else "Ubah Username",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tanpa login atau kata sandi. Cukup buat username lokal yang bisa Anda ekspor & restore kapan saja dalam file JSON.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 24) nameInput = it },
                    label = { Text("Username") },
                    placeholder = { Text("Contoh: RinaBelajar") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null,
                        )
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_dialog_input"),
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        onSave(nameInput.ifBlank { "Pembelajar" })
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_username_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = if (isFirstTime) "Mulai Belajar" else "Simpan Username",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                if (isFirstTime) {
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Lewati dulu", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
