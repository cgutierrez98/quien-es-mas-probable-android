package com.quienesmasprobable.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quienesmasprobable.app.ui.GameViewModel
import com.quienesmasprobable.app.ui.components.SettingsSheet
import com.quienesmasprobable.app.ui.components.UpdateDialog
import com.quienesmasprobable.app.ui.navigation.AppScreen
import com.quienesmasprobable.app.ui.screens.GameScreen
import com.quienesmasprobable.app.ui.screens.HomeScreen
import com.quienesmasprobable.app.ui.screens.LibraryScreen
import com.quienesmasprobable.app.ui.theme.QuienEsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuienEsTheme {
                val vm: GameViewModel = viewModel()
                val uiState by vm.uiState.collectAsState()
                val lifecycleOwner = LocalLifecycleOwner.current

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            vm.refreshInstallPermission()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                BackHandler(enabled = uiState.screen != AppScreen.Home) {
                    vm.navigateHome()
                }

                AnimatedContent(
                    targetState = uiState.screen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screenTransition"
                ) { screen ->
                    when (screen) {
                        AppScreen.Home -> HomeScreen(
                            uiState = uiState,
                            onSelectDeck = vm::startSingleDeck,
                            onToggleMixMode = vm::toggleMixMode,
                            onToggleDeckInMix = vm::toggleDeckInMix,
                            onStartMix = vm::startMixSession,
                            onOpenLibrary = vm::navigateLibrary,
                            onOpenSettings = vm::openSettings
                        )

                        AppScreen.Game -> {
                            val session = uiState.session
                            if (session != null) {
                                GameScreen(
                                    session = session,
                                    favoriteIds = uiState.favoriteIds,
                                    soundEnabled = uiState.settings.soundEnabled,
                                    countdownValue = uiState.countdownValue,
                                    onBack = vm::navigateHome,
                                    onNext = vm::nextCard,
                                    onPrevious = vm::previousCard,
                                    onToggleFavorite = vm::toggleFavorite,
                                    onStartCountdown = vm::startCountdown,
                                    onDismissCountdown = vm::cancelCountdown,
                                    onToggleSound = {
                                        vm.updateSettings { it.copy(soundEnabled = !it.soundEnabled) }
                                    },
                                    onRestart = vm::restartCurrentSession
                                )
                            } else {
                                HomeScreen(
                                    uiState = uiState,
                                    onSelectDeck = vm::startSingleDeck,
                                    onToggleMixMode = vm::toggleMixMode,
                                    onToggleDeckInMix = vm::toggleDeckInMix,
                                    onStartMix = vm::startMixSession,
                                    onOpenLibrary = vm::navigateLibrary,
                                    onOpenSettings = vm::openSettings
                                )
                            }
                        }

                        AppScreen.Library -> LibraryScreen(
                            library = uiState.library,
                            adultEnabled = uiState.settings.adultEnabled,
                            onBack = vm::navigateHome,
                            onPlayFavorites = { vm.startLibrarySession(favoritesOnly = true) },
                            onPlayCustom = { vm.startLibrarySession(favoritesOnly = false) },
                            onToggleFavorite = vm::toggleFavorite,
                            onAddPrompt = vm::addCustomPrompt,
                            onUpdatePrompt = vm::updateCustomPrompt,
                            onDeletePrompt = vm::deleteCustomPrompt
                        )
                    }
                }

                if (uiState.showSettingsSheet) {
                    SettingsSheet(
                        settings = uiState.settings,
                        appVersionName = uiState.appVersionName,
                        updateStatus = uiState.updateStatus,
                        onUpdateSettings = vm::updateSettings,
                        onCheckForUpdates = { vm.checkForUpdates(manual = true) },
                        onResetProgress = vm::resetAllProgress,
                        onDismiss = vm::closeSettings
                    )
                }

                if (uiState.showUpdateDialog) {
                    UpdateDialog(
                        status = uiState.updateStatus,
                        currentVersion = uiState.appVersionName,
                        canInstallPackages = uiState.canInstallPackages,
                        onStartDownload = vm::startUpdateDownload,
                        onRetry = vm::retryUpdateAction,
                        onInstallNow = vm::installDownloadedUpdate,
                        onOpenInstallPermission = vm::openInstallPermissionSettings,
                        onDismiss = vm::dismissUpdateDialog
                    )
                }
            }
        }
    }
}
