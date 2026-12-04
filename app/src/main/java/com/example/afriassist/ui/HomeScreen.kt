package com.example.afriassist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afriassist.actions.ActionExecutor
import com.example.afriassist.commands.CommandParser

private const val START_HINT = "Type a command, for example: open WhatsApp"
private const val VOICE_HINT = "Voice is coming soon."

/** Home screen: a text box, a Send button, a microphone button and the answer. */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val parser = remember { CommandParser() }
    val executor = remember { ActionExecutor(context) }
    var input by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf(START_HINT) }

    fun send() {
        answer = executor.execute(parser.parse(input)).message
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "AfriAssist AI", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Your command") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { send() },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(text = "Send", fontSize = 20.sp)
        }
        Button(
            onClick = { answer = VOICE_HINT },
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        ) {
            Text(text = "Microphone", fontSize = 20.sp)
        }
        Text(text = answer, fontSize = 20.sp)
    }
}
