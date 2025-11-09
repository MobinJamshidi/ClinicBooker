package com.example.patient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.patient.ui.theme.PatientTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PatientTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    var showSplash by remember { mutableStateOf(true) }
    var showLogin by remember { mutableStateOf(false) }
    var showMainScreen by remember { mutableStateOf(false) }
    
    if (showSplash) {
        SplashScreen(
            onSplashFinished = {
                showSplash = false
                showLogin = true
            }
        )
    } else if (showLogin) {
        LoginScreen(
            onLoginSuccess = {
                showLogin = false
                showMainScreen = true
            }
        )
    } else if (showMainScreen) {
        MainScreen()
    }
}