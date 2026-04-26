package com.moneyflow.ui.screens

sealed class Screen(val route: String, val title: String) {
    data object Welcome : Screen("welcome", "Welcome")
    data object Register : Screen("register", "Register")
    data object Login : Screen("login", "Login")
    data object Home : Screen("home", "Home")
    data object AddTransaction : Screen("add_transaction", "Add")
    data object Stats : Screen("stats", "Stats")
    data object Profile : Screen("profile", "Profile")
}
