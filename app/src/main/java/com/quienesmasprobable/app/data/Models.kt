package com.quienesmasprobable.app.data

import androidx.compose.ui.graphics.Color

enum class DeckId(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val isAdult: Boolean = false,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accent: Color
) {
    CLASICO(
        title = "Clásico",
        subtitle = "Para cualquier grupo",
        emoji = "🎯",
        gradientStart = Color(0xFF5B21B6),
        gradientEnd = Color(0xFF2563EB),
        accent = Color(0xFF818CF8)
    ),
    FIESTA(
        title = "Fiesta",
        subtitle = "Noches, risas y líos",
        emoji = "🎉",
        gradientStart = Color(0xFFBE185D),
        gradientEnd = Color(0xFF7C3AED),
        accent = Color(0xFFF472B6)
    ),
    PICANTE(
        title = "Picante +18",
        subtitle = "Salseo y verdades",
        emoji = "🔥",
        isAdult = true,
        gradientStart = Color(0xFFB91C1C),
        gradientEnd = Color(0xFFEA580C),
        accent = Color(0xFFFB923C)
    ),
    PAREJAS(
        title = "Parejas",
        subtitle = "Amor, manías y celos",
        emoji = "💘",
        gradientStart = Color(0xFFDB2777),
        gradientEnd = Color(0xFFE11D48),
        accent = Color(0xFFFB7185)
    ),
    FAMILIA(
        title = "Familia",
        subtitle = "Apto para todos",
        emoji = "🏡",
        gradientStart = Color(0xFF047857),
        gradientEnd = Color(0xFF0D9488),
        accent = Color(0xFF34D399)
    ),
    LOCURA(
        title = "Locura",
        subtitle = "Situaciones absurdas",
        emoji = "🤯",
        gradientStart = Color(0xFFD97706),
        gradientEnd = Color(0xFFCA8A04),
        accent = Color(0xFFFBBF24)
    ),
    TRABAJO(
        title = "Curro y clase",
        subtitle = "Oficina, apuntes y café",
        emoji = "💼",
        gradientStart = Color(0xFF0369A1),
        gradientEnd = Color(0xFF4338CA),
        accent = Color(0xFF38BDF8)
    )
}

data class PromptCard(
    val id: String,
    val deckId: DeckId,
    val text: String,
    val isCustom: Boolean = false
)

enum class PlaySource {
    SINGLE_DECK,
    MIX,
    FAVORITES,
    CUSTOM
}

data class UserSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val adultEnabled: Boolean = true,
    val autoCountdown: Boolean = false
)

data class ActiveSession(
    val source: PlaySource,
    val title: String,
    val subtitle: String,
    val selectedDecks: Set<DeckId>,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accent: Color,
    val currentCard: PromptCard? = null,
    val upcomingCards: List<PromptCard> = emptyList(),
    val seenCount: Int = 0,
    val totalCount: Int = 0,
    val canGoBack: Boolean = false,
    val isCompleted: Boolean = false
)

data class LibraryState(
    val favorites: List<PromptCard> = emptyList(),
    val customPrompts: List<PromptCard> = emptyList()
)
