package com.quienesmasprobable.app.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quienesmasprobable.app.BuildConfig
import com.quienesmasprobable.app.data.ActiveSession
import com.quienesmasprobable.app.data.DeckId
import com.quienesmasprobable.app.data.LibraryState
import com.quienesmasprobable.app.data.LocalGameRepository
import com.quienesmasprobable.app.data.PlaySource
import com.quienesmasprobable.app.data.PromptCard
import com.quienesmasprobable.app.data.PromptCatalog
import com.quienesmasprobable.app.data.UserSettings
import com.quienesmasprobable.app.domain.DeckEngine
import com.quienesmasprobable.app.feedback.FeedbackManager
import com.quienesmasprobable.app.ui.navigation.AppScreen
import com.quienesmasprobable.app.update.GitHubUpdateManager
import com.quienesmasprobable.app.update.UpdateStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val screen: AppScreen = AppScreen.Home,
    val settings: UserSettings = UserSettings(),
    val deckProgress: Map<DeckId, Pair<Int, Int>> = emptyMap(),
    val mixModeEnabled: Boolean = false,
    val mixSelectedDecks: Set<DeckId> = setOf(DeckId.CLASICO, DeckId.FIESTA),
    val favoriteIds: Set<String> = emptySet(),
    val customPrompts: List<PromptCard> = emptyList(),
    val session: ActiveSession? = null,
    val countdownValue: Int? = null, // 3, 2, 1, 0 (GO)
    val showSettingsSheet: Boolean = false,
    val updateStatus: UpdateStatus = UpdateStatus.Idle,
    val showUpdateDialog: Boolean = false,
    val canInstallPackages: Boolean = true,
    val appVersionName: String = BuildConfig.VERSION_NAME
) {
    val library: LibraryState
        get() {
            val all = PromptCatalog.allBuiltInPrompts + customPrompts
            val favs = all.filter { it.id in favoriteIds }
            return LibraryState(favorites = favs, customPrompts = customPrompts)
        }

    val visibleDecks: List<DeckId>
        get() = DeckId.entries.filter { settings.adultEnabled || !it.isAdult }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocalGameRepository(application)
    private val feedback = FeedbackManager(application)
    private val updateManager = GitHubUpdateManager(application)
    private val engine = DeckEngine()

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null

    init {
        val settings = repository.loadSettings()
        val favoriteIds = repository.loadFavoriteIds()
        val customPrompts = repository.loadCustomPrompts()
        feedback.soundEnabled = settings.soundEnabled
        feedback.hapticsEnabled = settings.hapticsEnabled

        _uiState.value = AppUiState(
            settings = settings,
            favoriteIds = favoriteIds,
            customPrompts = customPrompts,
            deckProgress = computeDeckProgress(customPrompts),
            mixSelectedDecks = setOf(DeckId.CLASICO, DeckId.FIESTA),
            canInstallPackages = updateManager.canRequestPackageInstalls()
        )

        checkForUpdates(manual = false)
    }

    private fun computeDeckProgress(customPrompts: List<PromptCard>): Map<DeckId, Pair<Int, Int>> {
        return DeckId.entries.associateWith { deckId ->
            val total = PromptCatalog.promptsFor(deckId).size + customPrompts.count { it.deckId == deckId }
            val seen = repository.loadSeenIds(deckId).size.coerceAtMost(total)
            seen to total
        }
    }

    private fun cardsForDeck(deckId: DeckId): List<PromptCard> {
        val builtIn = PromptCatalog.promptsFor(deckId)
        val custom = _uiState.value.customPrompts.filter { it.deckId == deckId }
        return builtIn + custom
    }

    fun startSingleDeck(deckId: DeckId) {
        feedback.onTap()
        val cards = cardsForDeck(deckId)
        val savedSeen = repository.loadSeenIds(deckId)
        val effectiveSeen = if (savedSeen.size >= cards.size) {
            repository.saveSeenIds(deckId, emptySet())
            emptySet()
        } else {
            savedSeen
        }

        engine.start(cards = cards, alreadySeenIds = effectiveSeen, shuffle = true)
        persistEngineProgress(setOf(deckId), PlaySource.SINGLE_DECK)

        _uiState.update {
            it.copy(
                screen = AppScreen.Game,
                session = ActiveSession(
                    source = PlaySource.SINGLE_DECK,
                    title = "${deckId.emoji}  ${deckId.title}",
                    subtitle = deckId.subtitle,
                    selectedDecks = setOf(deckId),
                    gradientStart = deckId.gradientStart,
                    gradientEnd = deckId.gradientEnd,
                    accent = deckId.accent,
                    currentCard = engine.currentCard,
                    upcomingCards = engine.upcoming(2),
                    seenCount = engine.seenCount,
                    totalCount = engine.totalCount,
                    canGoBack = engine.canGoBack,
                    isCompleted = engine.isCompleted
                ),
                deckProgress = computeDeckProgress(it.customPrompts)
            )
        }
        maybeAutoCountdown()
    }

    fun startMixSession() {
        val selected = _uiState.value.mixSelectedDecks.filter {
            _uiState.value.settings.adultEnabled || !it.isAdult
        }.toSet()
        if (selected.isEmpty()) return

        feedback.onTap()
        val cards = selected.flatMap { cardsForDeck(it) }
        val seenAcross = selected.flatMap { repository.loadSeenIds(it) }.toSet()
        val effectiveSeen = if (seenAcross.size >= cards.size) {
            selected.forEach { repository.saveSeenIds(it, emptySet()) }
            emptySet()
        } else {
            seenAcross
        }

        engine.start(cards = cards, alreadySeenIds = effectiveSeen, shuffle = true)
        persistEngineProgress(selected, PlaySource.MIX)

        _uiState.update {
            it.copy(
                screen = AppScreen.Game,
                mixModeEnabled = false,
                session = ActiveSession(
                    source = PlaySource.MIX,
                    title = "🎲  Mezcla (${selected.size})",
                    subtitle = selected.joinToString(" · ") { d -> d.title },
                    selectedDecks = selected,
                    gradientStart = Color(0xFF6D28D9),
                    gradientEnd = Color(0xFFDB2777),
                    accent = Color(0xFFC4B5FD),
                    currentCard = engine.currentCard,
                    upcomingCards = engine.upcoming(2),
                    seenCount = engine.seenCount,
                    totalCount = engine.totalCount,
                    canGoBack = engine.canGoBack,
                    isCompleted = engine.isCompleted
                ),
                deckProgress = computeDeckProgress(it.customPrompts)
            )
        }
        maybeAutoCountdown()
    }

    fun startLibrarySession(favoritesOnly: Boolean) {
        val cards = if (favoritesOnly) {
            _uiState.value.library.favorites
        } else {
            _uiState.value.customPrompts
        }
        if (cards.isEmpty()) return

        feedback.onTap()
        engine.start(cards = cards, alreadySeenIds = emptySet(), shuffle = true)

        _uiState.update {
            it.copy(
                screen = AppScreen.Game,
                session = ActiveSession(
                    source = if (favoritesOnly) PlaySource.FAVORITES else PlaySource.CUSTOM,
                    title = if (favoritesOnly) "❤️  Favoritos" else "✍️  Mis frases",
                    subtitle = if (favoritesOnly) "Tus cartas guardadas" else "Creadas por ti",
                    selectedDecks = emptySet(),
                    gradientStart = if (favoritesOnly) Color(0xFFBE123C) else Color(0xFF0F766E),
                    gradientEnd = if (favoritesOnly) Color(0xFF7E22CE) else Color(0xFF1D4ED8),
                    accent = if (favoritesOnly) Color(0xFFFDA4AF) else Color(0xFF5EEAD4),
                    currentCard = engine.currentCard,
                    upcomingCards = engine.upcoming(2),
                    seenCount = engine.seenCount,
                    totalCount = engine.totalCount,
                    canGoBack = engine.canGoBack,
                    isCompleted = engine.isCompleted
                )
            )
        }
        maybeAutoCountdown()
    }

    fun nextCard() {
        val currentSession = _uiState.value.session ?: return
        cancelCountdown()
        val next = engine.next()
        persistEngineProgress(currentSession.selectedDecks, currentSession.source)

        if (next == null && engine.isCompleted) {
            feedback.onDeckCompleted()
        } else {
            feedback.onCardSwipe()
        }

        _uiState.update {
            it.copy(
                session = currentSession.copy(
                    currentCard = engine.currentCard,
                    upcomingCards = engine.upcoming(2),
                    seenCount = engine.seenCount,
                    totalCount = engine.totalCount,
                    canGoBack = engine.canGoBack,
                    isCompleted = engine.isCompleted
                ),
                deckProgress = computeDeckProgress(it.customPrompts)
            )
        }
        if (next != null) maybeAutoCountdown()
    }

    fun previousCard() {
        val currentSession = _uiState.value.session ?: return
        if (!engine.canGoBack) return
        cancelCountdown()
        engine.previous()
        feedback.onCardBack()
        _uiState.update {
            it.copy(
                session = currentSession.copy(
                    currentCard = engine.currentCard,
                    upcomingCards = engine.upcoming(2),
                    seenCount = engine.seenCount,
                    totalCount = engine.totalCount,
                    canGoBack = engine.canGoBack,
                    isCompleted = engine.isCompleted
                )
            )
        }
    }

    fun restartCurrentSession() {
        val currentSession = _uiState.value.session ?: return
        cancelCountdown()
        feedback.onTap()
        engine.resetAndReshuffle()
        if (currentSession.source == PlaySource.SINGLE_DECK || currentSession.source == PlaySource.MIX) {
            currentSession.selectedDecks.forEach { deckId ->
                repository.saveSeenIds(deckId, engine.seenIdsFor(deckId))
            }
        }
        _uiState.update {
            it.copy(
                session = currentSession.copy(
                    currentCard = engine.currentCard,
                    upcomingCards = engine.upcoming(2),
                    seenCount = engine.seenCount,
                    totalCount = engine.totalCount,
                    canGoBack = engine.canGoBack,
                    isCompleted = engine.isCompleted
                ),
                deckProgress = computeDeckProgress(it.customPrompts)
            )
        }
        maybeAutoCountdown()
    }

    private fun persistEngineProgress(selectedDecks: Set<DeckId>, source: PlaySource) {
        if (source == PlaySource.SINGLE_DECK || source == PlaySource.MIX) {
            selectedDecks.forEach { deckId ->
                repository.saveSeenIds(deckId, engine.seenIdsFor(deckId))
            }
        }
    }

    fun toggleFavorite(cardId: String) {
        val current = _uiState.value.favoriteIds
        val adding = cardId !in current
        val updated = if (adding) current + cardId else current - cardId
        repository.saveFavoriteIds(updated)
        feedback.onFavorite(adding)
        _uiState.update { it.copy(favoriteIds = updated) }
    }

    fun startCountdown() {
        if (countdownJob?.isActive == true) {
            cancelCountdown()
            return
        }
        countdownJob = viewModelScope.launch {
            for (n in 3 downTo 1) {
                _uiState.update { it.copy(countdownValue = n) }
                feedback.onCountdownTick(n)
                delay(780)
            }
            _uiState.update { it.copy(countdownValue = 0) }
            feedback.onCountdownGo()
            delay(1100)
            _uiState.update { it.copy(countdownValue = null) }
        }
    }

    private fun maybeAutoCountdown() {
        if (_uiState.value.settings.autoCountdown && _uiState.value.session?.currentCard != null) {
            startCountdown()
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _uiState.update { it.copy(countdownValue = null) }
    }

    fun toggleMixMode() {
        feedback.onTap()
        _uiState.update { it.copy(mixModeEnabled = !it.mixModeEnabled) }
    }

    fun toggleDeckInMix(deckId: DeckId) {
        feedback.onTap()
        _uiState.update {
            val updated = if (deckId in it.mixSelectedDecks) {
                it.mixSelectedDecks - deckId
            } else {
                it.mixSelectedDecks + deckId
            }
            it.copy(mixSelectedDecks = updated)
        }
    }

    fun navigateHome() {
        cancelCountdown()
        feedback.onTap()
        _uiState.update { it.copy(screen = AppScreen.Home, session = null) }
    }

    fun navigateLibrary() {
        cancelCountdown()
        feedback.onTap()
        _uiState.update { it.copy(screen = AppScreen.Library, mixModeEnabled = false) }
    }

    fun openSettings() {
        feedback.onTap()
        _uiState.update { it.copy(showSettingsSheet = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsSheet = false) }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val updated = transform(_uiState.value.settings)
        repository.saveSettings(updated)
        feedback.soundEnabled = updated.soundEnabled
        feedback.hapticsEnabled = updated.hapticsEnabled
        feedback.onTap()
        _uiState.update { state ->
            val sanitizedMix = if (updated.adultEnabled) {
                state.mixSelectedDecks
            } else {
                state.mixSelectedDecks.filterNot { it.isAdult }.toSet()
            }
            state.copy(settings = updated, mixSelectedDecks = sanitizedMix)
        }
    }

    fun resetAllProgress() {
        repository.clearAllProgress()
        feedback.onDeckCompleted()
        _uiState.update { it.copy(deckProgress = computeDeckProgress(it.customPrompts)) }
    }

    fun checkForUpdates(manual: Boolean) {
        val currentStatus = _uiState.value.updateStatus
        if (currentStatus is UpdateStatus.Checking || currentStatus is UpdateStatus.Downloading) return

        // If a newer release is already known or ready to install, open its dialog directly
        if (manual && (currentStatus is UpdateStatus.Available || currentStatus is UpdateStatus.ReadyToInstall)) {
            feedback.onTap()
            _uiState.update {
                it.copy(
                    showSettingsSheet = false,
                    showUpdateDialog = true,
                    canInstallPackages = updateManager.canRequestPackageInstalls()
                )
            }
            return
        }

        if (manual) {
            feedback.onTap()
            _uiState.update { it.copy(updateStatus = UpdateStatus.Checking) }
        }

        viewModelScope.launch {
            val result = updateManager.checkLatestRelease(BuildConfig.VERSION_NAME)
            result.onSuccess { release ->
                if (release != null) {
                    _uiState.update {
                        it.copy(
                            updateStatus = UpdateStatus.Available(release),
                            showSettingsSheet = false,
                            showUpdateDialog = true,
                            canInstallPackages = updateManager.canRequestPackageInstalls()
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            updateStatus = if (manual) UpdateStatus.UpToDate else UpdateStatus.Idle
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updateStatus = if (manual) {
                            UpdateStatus.Error(err.message ?: "No se pudo conectar con GitHub")
                        } else {
                            UpdateStatus.Idle
                        }
                    )
                }
            }
        }
    }

    fun startUpdateDownload() {
        val current = _uiState.value.updateStatus
        val release = when (current) {
            is UpdateStatus.Available -> current.release
            is UpdateStatus.Error -> current.release
            else -> null
        } ?: return

        feedback.onTap()
        _uiState.update {
            it.copy(
                updateStatus = UpdateStatus.Downloading(release, 0f),
                showUpdateDialog = true
            )
        }

        viewModelScope.launch {
            val result = updateManager.downloadApk(release) { progress ->
                _uiState.update { it.copy(updateStatus = UpdateStatus.Downloading(release, progress)) }
            }
            result.onSuccess { file ->
                val canInstall = updateManager.canRequestPackageInstalls()
                _uiState.update {
                    it.copy(
                        updateStatus = UpdateStatus.ReadyToInstall(release, file),
                        showUpdateDialog = true,
                        canInstallPackages = canInstall
                    )
                }
                if (canInstall) {
                    val launched = updateManager.launchInstaller(file)
                    if (!launched) {
                        _uiState.update {
                            it.copy(
                                updateStatus = UpdateStatus.Error(
                                    message = "No se pudo abrir el instalador de Android.",
                                    release = release
                                ),
                                showUpdateDialog = true
                            )
                        }
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updateStatus = UpdateStatus.Error(
                            message = err.message ?: "Error al descargar la actualización",
                            release = release
                        ),
                        showUpdateDialog = true
                    )
                }
            }
        }
    }

    fun retryUpdateAction() {
        val current = _uiState.value.updateStatus
        if (current is UpdateStatus.Error && current.release != null) {
            startUpdateDownload()
        } else {
            checkForUpdates(manual = true)
        }
    }

    fun installDownloadedUpdate() {
        val ready = _uiState.value.updateStatus as? UpdateStatus.ReadyToInstall ?: return
        val canInstall = updateManager.canRequestPackageInstalls()
        _uiState.update { it.copy(canInstallPackages = canInstall) }
        if (canInstall) {
            val launched = updateManager.launchInstaller(ready.apkFile)
            if (!launched) {
                _uiState.update {
                    it.copy(
                        updateStatus = UpdateStatus.Error(
                            message = "No se pudo abrir el instalador de Android.",
                            release = ready.release
                        ),
                        showUpdateDialog = true
                    )
                }
            }
        } else {
            updateManager.openInstallPermissionSettings()
        }
    }

    fun refreshInstallPermission() {
        val canInstall = updateManager.canRequestPackageInstalls()
        _uiState.update { it.copy(canInstallPackages = canInstall) }
    }

    fun canRequestPackageInstalls(): Boolean = updateManager.canRequestPackageInstalls()

    fun openInstallPermissionSettings() {
        updateManager.openInstallPermissionSettings()
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(showUpdateDialog = false) }
    }

    fun addCustomPrompt(deckId: DeckId, rawText: String) {
        val cleaned = normalizePromptText(rawText)
        if (cleaned.isBlank()) return
        val newCard = PromptCard(
            id = repository.newCustomPromptId(),
            deckId = deckId,
            text = cleaned,
            isCustom = true
        )
        val updated = listOf(newCard) + _uiState.value.customPrompts
        repository.saveCustomPrompts(updated)
        feedback.onFavorite(true)
        _uiState.update {
            it.copy(
                customPrompts = updated,
                deckProgress = computeDeckProgress(updated)
            )
        }
    }

    fun updateCustomPrompt(id: String, deckId: DeckId, rawText: String) {
        val cleaned = normalizePromptText(rawText)
        if (cleaned.isBlank()) return
        val updated = _uiState.value.customPrompts.map {
            if (it.id == id) it.copy(deckId = deckId, text = cleaned) else it
        }
        repository.saveCustomPrompts(updated)
        feedback.onTap()
        _uiState.update {
            it.copy(
                customPrompts = updated,
                deckProgress = computeDeckProgress(updated)
            )
        }
    }

    fun deleteCustomPrompt(id: String) {
        val updated = _uiState.value.customPrompts.filterNot { it.id == id }
        val updatedFavs = _uiState.value.favoriteIds - id
        repository.saveCustomPrompts(updated)
        repository.saveFavoriteIds(updatedFavs)
        feedback.onTap()
        _uiState.update {
            it.copy(
                customPrompts = updated,
                favoriteIds = updatedFavs,
                deckProgress = computeDeckProgress(updated)
            )
        }
    }

    private fun normalizePromptText(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("¿Quién es más probable que")
            .removePrefix("quien es mas probable que")
            .trim()
        if (trimmed.isBlank()) return ""
        val withFirstLower = if (trimmed.length > 1 && trimmed[0].isUpperCase() && trimmed[1].isLowerCase()) {
            trimmed.replaceFirstChar { it.lowercaseChar() }
        } else {
            trimmed
        }
        return if (withFirstLower.endsWith(".") || withFirstLower.endsWith("?") || withFirstLower.endsWith("!")) {
            withFirstLower
        } else {
            "$withFirstLower."
        }
    }

    override fun onCleared() {
        super.onCleared()
        cancelCountdown()
    }
}
