package com.example.afriassist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.runtime.remember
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
import com.example.afriassist.commands.Suggestion

private const val YES_GREEN = 0xFF2E7D32
private const val NO_RED = 0xFFC62828

/** Home screen: language choice, text box, Send, microphone, YES / NO question and the answer. */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state = remember {
        HomeState(CommandParser(), ActionExecutor(context), LanguageStore(context))
    }
    val text = uiTextFor(state.language)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = text.title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        LanguagePicker(selected = state.language, onSelect = state::chooseLanguage)
        CommandInput(
            text = text,
            input = state.input,
            onInputChange = { state.input = it },
            onSend = state::send
        )
        ActionButtons(
            text = text,
            sendEnabled = state.pending == null && state.suggestion == null,
            onSend = state::send,
            onMic = { state.say(text.voiceHint) }
        )
        state.pending?.let { command ->
            ConfirmBox(
                question = questionFor(command, text),
                text = text,
                onYes = state::confirm,
                onNo = { state.finish(text.cancelled) }
            )
        }
        state.suggestion?.let { found ->
            ConfirmBox(
                question = suggestionQuestion(found, text),
                text = text,
                onYes = state::acceptSuggestion,
                onNo = { state.finish(text.cancelled) }
            )
        }
        Text(text = state.answer ?: text.startHint, fontSize = 20.sp)
    }
}

private fun suggestionQuestion(suggestion: Suggestion, text: UiText): String {
    val shown = suggestion.sentence.replaceFirstChar { it.uppercase() }
    return text.askSuggestion.replace("%s", shown)
}

private fun questionFor(command: Command, text: UiText): String {
    val name = command.argument.replaceFirstChar { it.uppercase() }
    val template = if (command.type == CommandType.CALL_CONTACT) text.askCall else text.askChat
    return template.replace("%s", name)
}

@Composable
private fun CommandInput(
    text: UiText,
    input: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit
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
}

@Composable
private fun ActionButtons(
    text: UiText,
    sendEnabled: Boolean,
    onSend: () -> Unit,
    onMic: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
            onClick = onMic,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        ) {
            Text(text = text.microphone, fontSize = 20.sp)
        }
    }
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
            ConfirmButton(label = text.yes, color = Color(YES_GREEN), onClick = onYes)
            ConfirmButton(label = text.no, color = Color(NO_RED), onClick = onNo)
        }
    }
}

@Composable
private fun RowScope.ConfirmButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        modifier = Modifier
            .weight(1f)
            .height(72.dp)
    ) {
        Text(text = label, fontSize = 22.sp)
    }
}
