package com.example.afriassist.ui

/** The languages the app can show. The label is always written in that language. */
enum class AppLanguage(val label: String, val code: String) {
    ENGLISH("English", "EN"),
    FRENCH("Français", "FR"),
    FULFULDE("Fulfulde", "FF")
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
    val askChat: String,
    val askSuggestion: String,
    val notUnderstood: String,
    val headline: String,
    val requestPlaceholder: String,
    val speakTitle: String,
    val speakHint: String,
    val answerTitle: String,
    val confirmTitle: String,
    val suggestTitle: String,
    val languageTitle: String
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
    askChat = "Open the WhatsApp chat with %s?",
    askSuggestion = "Did you mean: %s?",
    notUnderstood = "I did not understand. Type help to see what you can say.",
    headline = "How can I help you?",
    requestPlaceholder = "What would you like to do?",
    speakTitle = "Tap to speak",
    speakHint = "Use your microphone",
    answerTitle = "Answer",
    confirmTitle = "Please confirm",
    suggestTitle = "Did you mean?",
    languageTitle = "Choose your language"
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
    askChat = "Ouvrir la discussion WhatsApp avec %s ?",
    askSuggestion = "Vous vouliez dire : %s ?",
    notUnderstood = "Je n'ai pas compris. Écrivez aide pour voir ce que vous pouvez dire.",
    headline = "Comment puis-je vous aider ?",
    requestPlaceholder = "Que voulez-vous faire ?",
    speakTitle = "Appuyez pour parler",
    speakHint = "Utilisez votre micro",
    answerTitle = "Réponse",
    confirmTitle = "Veuillez confirmer",
    suggestTitle = "Vous vouliez dire ?",
    languageTitle = "Choisissez votre langue"
)

/**
 * Fulfulde texts must come from the Language/Test team and be checked by native speakers.
 * Until they are ready, Fulfulde shows the English texts.
 */
fun uiTextFor(language: AppLanguage): UiText = when (language) {
    AppLanguage.FRENCH -> frenchText
    AppLanguage.ENGLISH, AppLanguage.FULFULDE -> englishText
}
