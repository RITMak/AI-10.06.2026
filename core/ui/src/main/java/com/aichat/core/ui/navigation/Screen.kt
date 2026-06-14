package com.aichat.core.ui.navigation

sealed class Screen(val route: String) {
    data object Chats : Screen("chats")
    data object Chat : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chat/$chatId"
    }
    data object Models : Screen("models")
    data object Settings : Screen("settings")
}