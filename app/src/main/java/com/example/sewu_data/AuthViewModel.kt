package com.example.sewu_data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Menyimpan status sesi hanya selama proses Activity hidup.
 * Kredensial dan status autentikasi tidak ditulis ke database.
 */
class AuthViewModel : ViewModel() {
    var isLoggedIn by mutableStateOf(false)
        private set

    var loggedInUsername by mutableStateOf("")
        private set

    var loggedInRole by mutableStateOf("")
        private set

    var isAuthenticating by mutableStateOf(false)
        private set

    fun beginAuthentication(): Boolean {
        if (isAuthenticating || isLoggedIn) return false
        isAuthenticating = true
        return true
    }

    fun completeLogin(username: String, role: String) {
        loggedInUsername = username.trim()
        loggedInRole = role
        isLoggedIn = true
        isAuthenticating = false
    }

    fun failLogin() {
        isAuthenticating = false
    }

    fun logout() {
        isLoggedIn = false
        loggedInUsername = ""
        loggedInRole = ""
        isAuthenticating = false
    }
}
