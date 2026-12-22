package com.example.afriassist.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.afriassist.ui.theme.RelayNoRed

private val lockCardShape = RoundedCornerShape(20.dp)
private val lockButtonShape = RoundedCornerShape(16.dp)

@Composable
fun VoiceLockPanel(state: HomeState) {
    var phrase by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Voice Security Lock",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = lockCardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Mobile Money protection active. " +
                        "Speak or enter your enrolled owner passphrase:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = phrase,
                    onValueChange = { phrase = it },
                    placeholder = { Text("Speak or type passphrase") },
                    singleLine = true,
                    shape = lockButtonShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        LockActionButtons(
            onVerify = { state.unlockAndRun(phrase) },
            onCancel = state::cancelSecurityLock
        )
    }
}

@Composable
private fun LockActionButtons(onVerify: () -> Unit, onCancel: () -> Unit) {
    Button(
        onClick = onVerify,
        shape = lockButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Text(text = "Verify Owner Voice", style = MaterialTheme.typography.labelLarge)
    }
    Button(
        onClick = onCancel,
        shape = lockButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = RelayNoRed,
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Text(text = "Cancel", style = MaterialTheme.typography.labelLarge)
    }
}
