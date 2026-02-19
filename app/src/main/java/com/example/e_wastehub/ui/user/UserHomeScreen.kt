package com.example.e_wastehub.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun UserHomeScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("User Dashboard", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Next: Create Pickup Request (without image for now).")
    }
}
