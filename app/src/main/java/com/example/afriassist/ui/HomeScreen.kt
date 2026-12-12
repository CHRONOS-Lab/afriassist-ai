package com.example.afriassist.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.afriassist.R
import com.example.afriassist.actions.ActionExecutor
import com.example.afriassist.commands.CommandParser
import com.example.afriassist.ui.theme.RelayBorderGray
import com.example.afriassist.ui.theme.RelayCardWhite
import com.example.afriassist.ui.theme.RelayNavy
import com.example.afriassist.ui.theme.RelayNoRed
import com.example.afriassist.ui.theme.RelayPrimaryBlue
import com.example.afriassist.ui.theme.RelayTextMuted
import com.example.afriassist.ui.theme.RelayTintBlue
import com.example.afriassist.ui.theme.RelayYesGreen

private val cardShape = RoundedCornerShape(20.dp)
private val buttonShape = RoundedCornerShape(16.dp)

/** Home screen in the Relay style: top bar, request, microphone, answer or confirmation. */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state = remember {
        HomeState(
            parser = CommandParser(),
            executor = ActionExecutor(context),
            store = LanguageStore(context)
        )
    }
    val text = uiTextFor(state.language)
    val confirmation = confirmationOf(state, text)
    var showLanguages by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TopBar(text.title, state.language.code) { showLanguages = true }
        if (confirmation == null) {
            HomePanel(state, text)
        } else {
            ConfirmationPanel(confirmation, text)
        }
    }
    if (showLanguages) {
        LanguageDialog(
            selected = state.language,
            title = text.languageTitle,
            onSelect = { chosen ->
                state.chooseLanguage(chosen)
                showLanguages = false
            },
            onDismiss = { showLanguages = false }
        )
    }
}

@Composable
private fun TopBar(title: String, code: String, onLanguageClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = RelayNavy)
        Surface(
            modifier = Modifier
                .height(48.dp)
                .clickable(onClick = onLanguageClick),
            shape = RoundedCornerShape(24.dp),
            color = RelayTintBlue,
            border = BorderStroke(1.dp, RelayBorderGray)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = RelayNavy
                )
            }
        }
    }
}

@Composable
private fun HomePanel(state: HomeState, text: UiText) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = text.headline, style = MaterialTheme.typography.displayLarge, color = RelayNavy)
        OutlinedTextField(
            value = state.input,
            onValueChange = { state.input = it },
            placeholder = { Text(text.requestPlaceholder) },
            singleLine = true,
            shape = buttonShape,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { state.send() }),
            modifier = Modifier.fillMaxWidth()
        )
        PrimaryButton(label = text.send, onClick = state::send)
        SpeakCard(text) { state.say(text.voiceHint) }
        AnswerCard(title = text.answerTitle, answer = state.answer ?: text.startHint)
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(containerColor = RelayPrimaryBlue),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun SpeakCard(text: UiText, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = RelayTintBlue)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(RelayPrimaryBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = text.speakTitle,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column {
                Text(
                    text = text.speakTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = RelayNavy
                )
                Text(
                    text = text.speakHint,
                    style = MaterialTheme.typography.bodyLarge,
                    color = RelayTextMuted
                )
            }
        }
    }
}

@Composable
private fun WhiteCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = RelayCardWhite),
        border = BorderStroke(1.dp, RelayBorderGray),
        content = content
    )
}

@Composable
private fun AnswerCard(title: String, answer: String) {
    WhiteCard {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = RelayTextMuted
            )
            Text(text = answer, style = MaterialTheme.typography.bodyLarge, color = RelayNavy)
        }
    }
}

@Composable
private fun ConfirmationPanel(confirmation: ConfirmUi, text: UiText) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = confirmation.title,
            style = MaterialTheme.typography.displayLarge,
            color = RelayNavy
        )
        WhiteCard {
            Text(
                text = confirmation.question,
                style = MaterialTheme.typography.headlineMedium,
                color = RelayNavy,
                modifier = Modifier.padding(20.dp)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ChoiceButton(label = text.yes, color = RelayYesGreen, onClick = confirmation.onYes)
            ChoiceButton(label = text.no, color = RelayNoRed, onClick = confirmation.onNo)
        }
    }
}

@Composable
private fun RowScope.ChoiceButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        modifier = Modifier
            .weight(1f)
            .height(76.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun LanguageDialog(
    selected: AppLanguage,
    title: String,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                AppLanguage.entries.forEach { option ->
                    val mark = if (option == selected) "✓ " else ""
                    TextButton(
                        onClick = { onSelect(option) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(
                            text = "$mark${option.label} (${option.code})",
                            style = MaterialTheme.typography.bodyLarge,
                            color = RelayNavy
                        )
                    }
                }
            }
        },
        confirmButton = {}
    )
}
