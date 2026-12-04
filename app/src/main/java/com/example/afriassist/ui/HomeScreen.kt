package com.example.afriassist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afriassist.actions.ActionExecutor
import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandParser
import com.example.afriassist.commands.CommandType

private const val YES_GREEN = 0xFF2E7D32
private const val NO_RED = 0xFFC62828

/** Commands that must get a YES before they run, because they call or write to a person. */
private val needsConfirmation = setOf(CommandType.CALL_CONTACT, CommandType.WHATSAPP_CHAT)

/** Home screen: language choice, text box, Send, microphone, YES / NO question and the answer. */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val parser = remember { CommandParser() }
    val executor = remember { ActionExecutor(context) }
    val store = remember { LanguageStore(context) }
    var language by remember { mutableStateOf(store.load()) }
    var input by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<Command?>(null) }
    val text = uiTextFor(language)

    fun send() {
        if (pending != null) return
        val command = parser.parse(input)
        if (command.type in needsConfirmation && command.argument.isNotBlank()) {
            pending = command
        } else {
            answer = executor.execute(command).message
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = text.title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        LanguagePicker(
            selected = language,
            onSelect = { chosen ->
                language = chosen
                store.save(chosen)
            }
        )
        CommandInputSection(
            input = input,
            onInputChange = { input = it },
            sendEnabled = pending == null,
            text = text,
            onSend = { send() },
            onMicClick = { answer = text.voiceHint }
        )
        pending?.let { command ->
            PendingConfirmation(
                command = command,
                text = text,
                onYes = {
                    answer = executor.execute(command).message
                    pending = null
                },
                onNo = {
                    answer = text.cancelled
                    pending = null
                }
            )
        }
        Text(text = answer ?: text.startHint, fontSize = 20.sp)
    }
}

@Composable
private fun CommandInputSection(
    input: String,
    onInputChange: (String) -> Unit,
    sendEnabled: Boolean,
    text: UiText,
    onSend: () -> Unit,
    onMicClick: () -> Unit
) {
    OutlinedTextField(
        value = input,
        onValueChange = onInputChange,
        label = { Text(text.commandLabel) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { onSend() }),
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = onSend,
        enabled = sendEnabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Text(text = text.send, fontSize = 20.sp)
    }
    Button(
        onClick = onMicClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
    ) {
        Text(text = text.microphone, fontSize = 20.sp)
    }
}

@Composable
private fun PendingConfirmation(
    command: Command,
    text: UiText,
    onYes: () -> Unit,
    onNo: () -> Unit
) {
    val name = command.argument.replaceFirstChar { it.uppercase() }
    val template = if (command.type == CommandType.CALL_CONTACT) {
        text.askCall
    } else {
        text.askChat
    }
    ConfirmBox(
        question = template.replace("%s", name),
        text = text,
        onYes = onYes,
        onNo = onNo
    )
}

@Composable
private fun LanguagePicker(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        AppLanguage.entries.forEach { option ->
            val buttonModifier = Modifier
                .weight(1f)
                .height(48.dp)
            val padding = PaddingValues(horizontal = 4.dp)
            if (option == selected) {
                Button(
                    onClick = { onSelect(option) },
                    contentPadding = padding,
                    modifier = buttonModifier
                ) {
                    Text(text = option.label, fontSize = 16.sp)
                }
            } else {
                OutlinedButton(
                    onClick = { onSelect(option) },
                    contentPadding = padding,
                    modifier = buttonModifier
                ) {
                    Text(text = option.label, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun ConfirmBox(question: String, text: UiText, onYes: () -> Unit, onNo: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = question, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onYes,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(YES_GREEN),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            ) {
                Text(text = text.yes, fontSize = 22.sp)
            }
            Button(
                onClick = onNo,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(NO_RED),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            ) {
                Text(text = text.no, fontSize = 22.sp)
            }
        }
    }
}
