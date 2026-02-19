package com.example.e_wastehub.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.e_wastehub.data.model.UserRole
import com.example.e_wastehub.viewmodel.AuthState
import com.example.e_wastehub.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    onAuthSuccess: suspend (role: String) -> Unit,
    vm: AuthViewModel = viewModel()
) {
    var isLogin by remember { mutableStateOf(true) }
    val state by vm.state.collectAsState()

    // When login/register success -> fetch role from Firestore -> navigate
    LaunchedEffect(state) {
        if (state is AuthState.Success) {
            val role = vm.getRole()
            vm.reset()
            onAuthSuccess(role)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (isLogin) "Login" else "Register",
            style = MaterialTheme.typography.headlineSmall
        )

        if (state is AuthState.Error) {
            Text(
                text = (state as AuthState.Error).msg,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (isLogin) {
            LoginForm(
                loading = state is AuthState.Loading,
                onLogin = { email, pass -> vm.login(email, pass) }
            )
        } else {
            RegisterForm(
                loading = state is AuthState.Loading,
                onRegister = { name, email, pass, role -> vm.register(name, email, pass, role) }
            )
        }

        TextButton(
            onClick = { if (state !is AuthState.Loading) isLogin = !isLogin }
        ) {
            Text(if (isLogin) "New user? Register" else "Already have account? Login")
        }
    }
}

@Composable
private fun LoginForm(
    loading: Boolean,
    onLogin: (String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = pass,
        onValueChange = { pass = it },
        label = { Text("Password") },
        modifier = Modifier.fillMaxWidth()
    )

    Button(
        onClick = { onLogin(email.trim(), pass) },
        enabled = !loading,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (loading) "Please wait..." else "Login")
    }
}

@Composable
private fun RegisterForm(
    loading: Boolean,
    onRegister: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.USER) }

    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Full name") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = pass,
        onValueChange = { pass = it },
        label = { Text("Password") },
        modifier = Modifier.fillMaxWidth()
    )

    Text("Select role")

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilterChip(
            selected = role == UserRole.USER,
            onClick = { role = UserRole.USER },
            label = { Text("User") }
        )
        FilterChip(
            selected = role == UserRole.COLLECTOR,
            onClick = { role = UserRole.COLLECTOR },
            label = { Text("Collector") }
        )
    }

    Button(
        onClick = { onRegister(name.trim(), email.trim(), pass, role.name) },
        enabled = !loading,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (loading) "Please wait..." else "Create account")
    }
}
