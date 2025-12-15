package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab1_navigation.view.SettingsPage
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(this)
        val repository = DataRepository(db)

        setContent {
            MyApplicationTheme() {
                Lab1NavigationApp(repository)
                enableEdgeToEdge()
            }
        }
    }

    @Composable
    fun Lab1NavigationApp(repository: DataRepository) {
        var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.PROFILE) }

        NavigationSuiteScaffold(
            navigationSuiteItems = {
                AppDestinations.entries.forEach { destination ->
                    item(
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                        selected = destination == currentDestination,
                        onClick = { currentDestination = destination }
                    )
                }
            }
        ) {
            // content
            when (currentDestination) {
                AppDestinations.PROFILE -> ProfileScreen(repository = repository)
                AppDestinations.SETTINGS -> SettingsScreen()
            }
        }
    }

    @Composable
    fun ProfileScreen(modifier: Modifier = Modifier, repository: DataRepository) {
        val viewModel: ProfileViewModel = viewModel(
            factory = ProfileViewModelFactory(repository)
        )
        ProfilePage(viewModel)
    }

    @Composable
    fun SettingsScreen(modifier: Modifier = Modifier) {
        val settingsViewModel: SettingsViewModel by viewModels()
        SettingsPage(modifier, settingsViewModel)
    }
}
