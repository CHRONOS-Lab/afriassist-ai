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
import androidx.compose.ui.Modifier
import com.example.afriassist.actions.ContactFinder
import com.example.afriassist.ui.HomeScreen
import com.example.afriassist.ui.theme.AfriAssistTheme

class MainActivity : ComponentActivity() {
    // Asks once for the contacts, so "call my mother" can find the number.
    private val askForContacts =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        if (!ContactFinder(this).hasPermission()) {
            askForContacts.launch(Manifest.permission.READ_CONTACTS)
        }
        setContent {
            AfriAssistTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
