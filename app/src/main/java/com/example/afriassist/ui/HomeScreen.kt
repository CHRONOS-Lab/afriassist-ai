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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.afriassist.ui.theme.RelayNoRed
import com.example.afriassist.ui.theme.RelayYesGreen

private val cardShape = RoundedCornerShape(20.dp)
private val buttonShape = RoundedCornerShape(16.dp)

@Composable
fun HomeScreen(
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val speaker = remember { VoiceFeedbackSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    val state = remember {
        HomeState(
            parser = CommandParser(),
            executor = ActionExecutor(context),
            store = LanguageStore(context),
            themeStore = ThemeStore(context),
            securityStore = VoiceSecurityStore(context),
            speaker = speaker
        )
    }
    val text = uiTextFor(state.language)
    val confirmation = confirmationOf(state, text)
    var showLanguages by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TopBar(text.title, state.language.code, { showLanguages = true }, { showSettings = true })
        when {
            state.lockedCommand != null -> VoiceLockPanel(state)
            confirmation != null -> ConfirmationPanel(confirmation, text)
            else -> HomePanel(state, text)
        }
    }
    HomeDialogs(
        state = state,
        text = text,
        isDarkTheme = isDarkTheme,
        onDarkThemeChange = onDarkThemeChange,
        showSettings = showSettings,
        onDismissSettings = { showSettings = false },
        showLanguages = showLanguages,
        onOpenLanguages = { showLanguages = true },
        onDismissLanguages = { showLanguages = false }
    )
}

@Composable
private fun HomeDialogs(
    state: HomeState,
    text: UiText,
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    showSettings: Boolean,
    onDismissSettings: () -> Unit,
    showLanguages: Boolean,
    onOpenLanguages: () -> Unit,
    onDismissLanguages: () -> Unit
) {
    if (showSettings) {
        SettingsDialog(
            isDarkTheme = isDarkTheme,
            onDarkThemeChange = onDarkThemeChange,
            confirmBeforeActions = state.confirmRequired,
            onConfirmBeforeActionsChange = state::setConfirmBeforeActions,
            spokenFeedback = state.spokenFeedbackEnabled,
            onSpokenFeedbackChange = { state.spokenFeedbackEnabled = it },
            voiceLockEnabled = state.voiceLockEnabled,
            ownerEnrolled = state.ownerEnrolled,
            onEnrollOwnerVoice = { phrase ->
                state.securityStore?.enrollOwner(phrase)
                state.ownerEnrolled = state.securityStore?.isOwnerEnrolled() ?: false
                state.voiceLockEnabled = state.securityStore?.isVoiceLockEnabled() ?: false
                state.say("Owner voice profile enrolled for Mobile Money security.")
            },
            onToggleVoiceLock = { enabled ->
                state.securityStore?.setVoiceLockEnabled(enabled)
                state.voiceLockEnabled = enabled
            },
            currentLanguageLabel = state.language.label,
            onOpenLanguagePicker = {
                onDismissSettings()
                onOpenLanguages()
            },
            onDismiss = onDismissSettings
        )
    }
    if (showLanguages) {
        LanguageDialog(
            selected = state.language,
            title = text.languageTitle,
            onSelect = { chosen ->
                state.chooseLanguage(chosen)
                onDismissLanguages()
            },
            onDismiss = onDismissLanguages
        )
    }
}

@Composable
private fun TopBar(
    title: String,
    code: String,
    onLanguageClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onLanguageClick),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            IconButton(onClick = onSettingsClick, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_open_app),
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun HomePanel(state: HomeState, text: UiText) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text.headline,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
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
        SpeakCard(text) {
// TODO(Dev 3): Pass transcribed speech to state.input / state.unlockAndRun
            state.say(text.voiceHint)
        }
        AnswerCard(title = text.answerTitle, answer = state.answer ?: text.startHint)
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = text.speakTitle,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column {
                Text(
                    text.speakTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text.speakHint,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                answer,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ConfirmationPanel(confirmation: ConfirmUi, text: UiText) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            confirmation.title,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        WhiteCard {
            Text(
                text = confirmation.question,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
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
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {}
    )
}
