package com.moneyflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.moneyflow.ui.components.HeaderCard
import com.moneyflow.ui.components.LabeledField
import com.moneyflow.ui.components.PrimaryAction
import com.moneyflow.ui.components.StatRow
import com.moneyflow.ui.screens.Screen

@Composable
fun AppNavigator() {
    val navController = rememberNavController()
    val bottomScreens = listOf(Screen.Home, Screen.AddTransaction, Screen.Stats, Screen.Profile)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            if (currentRoute in bottomScreens.map { it.route }) {
                NavigationBar {
                    bottomScreens.forEach { screen ->
                        val icon = when (screen) {
                            Screen.Home -> Icons.Default.Home
                            Screen.AddTransaction -> Icons.Default.AddCircle
                            Screen.Stats -> Icons.AutoMirrored.Filled.ShowChart
                            Screen.Profile -> Icons.Default.Person
                            else -> Icons.Default.Home
                        }
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = screen.title) },
                            label = { Text(screen.title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onLogin = { navController.navigate(Screen.Login.route) },
                    onRegister = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(onDone = { navController.navigate(Screen.Home.route) })
            }
            composable(Screen.Login.route) {
                LoginScreen(onDone = { navController.navigate(Screen.Home.route) })
            }
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.AddTransaction.route) { AddTransactionScreen() }
            composable(Screen.Stats.route) { StatsScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }
        }
    }
}

@Composable
private fun WelcomeScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    ScreenContainer {
        HeaderCard("MoneyFlow", "Контролируй доходы и расходы без лишней суеты")
        Spacer(Modifier.height(24.dp))
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Простой старт", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Смотри баланс, добавляй операции и держи финансы под контролем.")
                PrimaryAction("Войти", onLogin)
                PrimaryAction("Регистрация", onRegister)
            }
        }
    }
}

@Composable
private fun LoginScreen(onDone: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    ScreenContainer {
        HeaderCard("С возвращением", "Войди и продолжай вести свой бюджет")
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LabeledField("Email", email) { email = it }
            LabeledField("Пароль", password) { password = it }
            PrimaryAction("Войти") { onDone() }
        }
    }
}

@Composable
private fun RegisterScreen(onDone: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    ScreenContainer {
        HeaderCard("Создай аккаунт", "Пара полей — и можно пользоваться")
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LabeledField("Имя", name) { name = it }
            LabeledField("Email", email) { email = it }
            LabeledField("Пароль", password) { password = it }
            PrimaryAction("Зарегистрироваться") { onDone() }
        }
    }
}

@Composable
private fun HomeScreen() {
    ScreenContainer {
        HeaderCard("Общий баланс", "₽ 208 450")
        Spacer(Modifier.height(20.dp))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Последние операции", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TransactionItem("Зарплата", "+ ₽ 180 000", true)
                TransactionItem("Кафе", "- ₽ 1 250", false)
                TransactionItem("Такси", "- ₽ 840", false)
                TransactionItem("Фриланс", "+ ₽ 30 000", true)
            }
        }
    }
}

@Composable
private fun AddTransactionScreen() {
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    ScreenContainer {
        HeaderCard("Новая операция", "Добавь доход или расход за пару секунд")
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LabeledField("Название", title) { title = it }
            LabeledField("Сумма", amount) { amount = it }
            LabeledField("Категория", category) { category = it }
            PrimaryAction("Сохранить") {}
        }
    }
}

@Composable
private fun StatsScreen() {
    ScreenContainer {
        HeaderCard("Статистика", "Смотри, куда уходят деньги")
        Spacer(Modifier.height(20.dp))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("За месяц", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatRow("Доходы", "₽ 210 000")
                StatRow("Расходы", "₽ 72 400")
                StatRow("Накопления", "₽ 137 600")
                Spacer(Modifier.height(8.dp))
                FakeBar("Еда", 0.65f, Color(0xFF52B788))
                FakeBar("Транспорт", 0.35f, Color(0xFF40916C))
                FakeBar("Подписки", 0.20f, Color(0xFF74C69D))
            }
        }
    }
}

@Composable
private fun ProfileScreen() {
    ScreenContainer {
        HeaderCard("Профиль", "Личный кабинет и настройки")
        Spacer(Modifier.height(20.dp))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Spacer(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFB7E4C7))
                    )
                    Column {
                        Text("Vlad", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("vladislav_privet2002@mail.ru")
                    }
                }
                StatRow("Валюта", "RUB")
                StatRow("План", "Free")
                StatRow("Уведомления", "Включены")
            }
        }
    }
}

@Composable
private fun ScreenContainer(content: @Composable () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        item { content() }
    }
}

@Composable
private fun TransactionItem(title: String, amount: String, positive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(
            amount,
            color = if (positive) Color(0xFF2D6A4F) else Color(0xFFD00000),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FakeBar(label: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label)
            Text("${(progress * 100).toInt()}%")
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFFE9F5EE))
        )
        Spacer(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(color)
        )
    }
}
