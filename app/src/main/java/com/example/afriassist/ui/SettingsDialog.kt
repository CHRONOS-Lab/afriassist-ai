package com.example.afriassist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsDialog(
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    confirmBeforeActions: Boolean,
    onConfirmBeforeActionsChange: (Boolean) -> Unit,
    spokenFeedback: Boolean,
    onSpokenFeedbackChange: (Boolean) -> Unit,
    voiceLockEnabled: Boolean,
    ownerEnrolled: Boolean,
    onEnrollOwnerVoice: (String) -> Unit,
    onToggleVoiceLock: (Boolean) -> Unit,
    currentLanguageLabel: String,
    onOpenLanguagePicker: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToggleSettingRow(
                    "Dark Theme",
                    "Relay Navy dark appearance",
                    isDarkTheme,
                    onDarkThemeChange
                )
                HorizontalDivider()
                ToggleSettingRow(
                    "Spoken Audio Feedback",
                    "Read answers aloud offline",
                    spokenFeedback,
                    onSpokenFeedbackChange
                )
                HorizontalDivider()
                ToggleSettingRow(
                    "Confirm Calls & MoMo",
                    "Ask YES/NO before running",
                    confirmBeforeActions,
                    onConfirmBeforeActionsChange
                )
                HorizontalDivider()
                VoiceLockSection(
                    voiceLockEnabled,
                    ownerEnrolled,
                    onEnrollOwnerVoice,
                    onToggleVoiceLock
                )
                HorizontalDivider()
                LanguageSettingRow(currentLanguageLabel, onOpenLanguagePicker)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", style = MaterialTheme.typography.bodyLarge)
            }
        }
    )
}

@Composable
private fun VoiceLockSection(
    voiceLockEnabled: Boolean,
    ownerEnrolled: Boolean,
    onEnrollOwnerVoice: (String) -> Unit,
    onToggleVoiceLock: (Boolean) -> Unit
) {
    var phraseInput by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ToggleSettingRow(
            title = "Owner Voice Lock (MoMo)",
            subtitle = if (ownerEnrolled) "Enrolled & active" else "Enroll secret phrase below",
            checked = voiceLockEnabled && ownerEnrolled,
            onToggle = { enabled -> if (ownerEnrolled) onToggleVoiceLock(enabled) }
        )
        OutlinedTextField(
            value = phraseInput,
            onValueChange = { phraseInput = it },
            placeholder = { Text("Secret voice passphrase") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (phraseInput.isNotBlank()) {
                    onEnrollOwnerVoice(phraseInput)
                    phraseInput = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (ownerEnrolled) "Update Owner Voice Phrase" else "Enroll Owner Voice")
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun LanguageSettingRow(languageLabel: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Language",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = languageLabel,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
