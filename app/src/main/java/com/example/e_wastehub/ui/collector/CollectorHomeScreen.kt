package com.example.e_wastehub.ui.collector

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CollectorHomeScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Collector Dashboard", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Next: View nearby pickup requests.")
    }
}
