package com.example.e_wastehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.e_wastehub.ui.auth.AuthScreen
import com.example.e_wastehub.ui.collector.CollectorHomeScreen
import com.example.e_wastehub.ui.theme.EwastehubTheme
import com.example.e_wastehub.ui.user.UserHomeScreen
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        setContent {
            EwastehubTheme {
                var role by remember { mutableStateOf<String?>(null) }

                if (role == null) {
                    AuthScreen(onAuthSuccess = { r -> role = r })
                } else {
                    if (role == "COLLECTOR") CollectorHomeScreen()
                    else UserHomeScreen()
                }
            }
        }
    }
}
