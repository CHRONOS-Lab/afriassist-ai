package com.example.afriassist.ui

/** The languages the app can show. The label is always written in that language. */
enum class AppLanguage(val label: String) {
    ENGLISH("English"),
    FRENCH("Français"),
    FULFULDE("Fulfulde")
}

/** Every text shown on the home screen, for one language. */
data class UiText(
    val title: String,
    val commandLabel: String,
    val send: String,
    val microphone: String,
    val startHint: String,
    val voiceHint: String,
    val yes: String,
    val no: String,
    val cancelled: String,
    val askCall: String,
    val askChat: String
)

private val englishText = UiText(
    title = "AfriAssist AI",
    commandLabel = "Your command",
    send = "Send",
    microphone = "Microphone",
    startHint = "Type a command, for example: open WhatsApp",
    voiceHint = "Voice is coming soon.",
    yes = "YES",
    no = "NO",
    cancelled = "Cancelled.",
    askCall = "Call %s?",
    askChat = "Open the WhatsApp chat with %s?"
)

private val frenchText = UiText(
    title = "AfriAssist AI",
    commandLabel = "Votre commande",
    send = "Envoyer",
    microphone = "Microphone",
    startHint = "Écrivez une commande, par exemple : ouvre WhatsApp",
    voiceHint = "La voix arrive bientôt.",
    yes = "OUI",
    no = "NON",
    cancelled = "Annulé.",
    askCall = "Appeler %s ?",
    askChat = "Ouvrir la discussion WhatsApp avec %s ?"
)

/**
 * Fulfulde texts must come from the Language/Test team and be checked by native speakers.
 * Until they are ready, Fulfulde shows the English texts.
 */
fun uiTextFor(language: AppLanguage): UiText = when (language) {
    AppLanguage.FRENCH -> frenchText
    AppLanguage.ENGLISH, AppLanguage.FULFULDE -> englishText
}
