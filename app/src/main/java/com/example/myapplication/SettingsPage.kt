package com.example.lab1_navigation.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.systemBars
import com.example.myapplication.SettingsViewModel

@Composable
fun SettingsPage(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel
) {
    val status by viewModel.status.observeAsState("")
    val isDarkMode by viewModel.isDarkMode.observeAsState(false)
    val language by viewModel.language.observeAsState("Українська")

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars) // динамічні відступи під статусбар/навігацію
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Статус: $status", style = MaterialTheme.typography.titleMedium)

        Divider()

        Button(onClick = { viewModel.toggleTheme() }) {
            Text("Змінити тему")
        }

        Button(onClick = { viewModel.changeLanguage() }) {
            Text("Змінити мову")
        }

        Button(onClick = { viewModel.resetSettings() }) {
            Text("Скинути налаштування")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Темна тема: ${if (isDarkMode) "Включена" else "Вимкнена"}")
        Text("Мова: $language")
    }
}
