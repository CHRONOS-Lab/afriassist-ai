package com.example.afriassist

import android.Manifest
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.afriassist.actions.ContactFinder
import com.example.afriassist.ui.HomeScreen
import com.example.afriassist.ui.HomeViewModel
import com.example.afriassist.ui.SplashScreen
import com.example.afriassist.ui.ThemeStore
import com.example.afriassist.ui.theme.AfriAssistTheme

class MainActivity : ComponentActivity() {
    private val askForContacts =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!ContactFinder(this).hasPermission()) {
            askForContacts.launch(Manifest.permission.READ_CONTACTS)
        }
        val themeStore = ThemeStore(this)
        val homeState = ViewModelProvider(this)[HomeViewModel::class.java].state
        setContent {
            var isDarkTheme by remember { mutableStateOf(themeStore.isDarkTheme()) }
            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(isDarkTheme, showSplash) {
                val style = if (isDarkTheme || showSplash) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style)
            }

            AfriAssistTheme(darkTheme = isDarkTheme) {
                if (showSplash) {
                    SplashScreen(onFinished = { showSplash = false })
                } else {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        HomeScreen(
                            state = homeState,
                            isDarkTheme = isDarkTheme,
                            onDarkThemeChange = { enabled ->
                                isDarkTheme = enabled
                                themeStore.setDarkTheme(enabled)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
