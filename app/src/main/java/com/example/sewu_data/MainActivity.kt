package com.example.sewu_data

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import com.example.sewu_data.data.auth.LocalAuthManager
import com.example.sewu_data.ui.navigation.MainScaffold
import com.example.sewu_data.ui.screens.auth.InitialPasswordSetupScreen
import com.example.sewu_data.ui.screens.auth.LoginScreen
import com.example.sewu_data.ui.theme.SEWU_DATATheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val authManager = LocalAuthManager(applicationContext)
        val authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        setContent {
            SEWU_DATATheme {
                var isConfigured by remember { mutableStateOf(authManager.isConfigured()) }
                var isSaving by remember { mutableStateOf(false) }
                var authError by remember { mutableStateOf<String?>(null) }
                val context = LocalContext.current
                val scope = rememberCoroutineScope()

                when {
                    authViewModel.isLoggedIn -> {
                        MainScaffold(
                            onLogout = { authViewModel.logout() },
                            currentUser = authViewModel.loggedInUsername,
                            currentRole = authViewModel.loggedInRole
                        )
                    }

                    !isConfigured -> {
                        InitialPasswordSetupScreen(
                            saving = isSaving,
                            errorMessage = authError,
                            onSave = { adminPassword, managerPassword ->
                                if (!isSaving) {
                                    isSaving = true
                                    authError = null
                                    scope.launch {
                                        try {
                                            authManager.configureInitialPasswords(
                                                adminPassword,
                                                managerPassword
                                            )
                                            isConfigured = true
                                            Toast.makeText(
                                                context,
                                                "Password awal berhasil disimpan. Silakan login.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } catch (e: Exception) {
                                            authError = e.message ?: "Gagal menyimpan password."
                                        } finally {
                                            isSaving = false
                                        }
                                    }
                                }
                            }
                        )
                    }

                    else -> {
                        LoginScreen(
                            isLoading = authViewModel.isAuthenticating,
                            onLoginClick = { username, password ->
                                if (authViewModel.beginAuthentication()) {
                                    scope.launch {
                                        val role = try {
                                            authManager.authenticate(username, password)
                                        } catch (_: Exception) {
                                            null
                                        }

                                        if (role != null) {
                                            authViewModel.completeLogin(username, role)
                                            Toast.makeText(
                                                context,
                                                "Login berhasil sebagai $role",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            authViewModel.failLogin()
                                            Toast.makeText(
                                                context,
                                                "Username atau password salah",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
