package com.quienesmasprobable.app.ui.navigation

sealed interface AppScreen {
    data object Home : AppScreen
    data object Game : AppScreen
    data object Library : AppScreen
}
