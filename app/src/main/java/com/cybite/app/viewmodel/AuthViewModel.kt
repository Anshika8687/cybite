package com.cybite.app.viewmodel

import androidx.lifecycle.ViewModel
import com.cybite.app.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {

    private data class Account(val user: User, val password: String)

    private val accounts = mutableMapOf(
        "demo@cybite.com" to Account(User("Anshika Mishra", "demo@cybite.com", "9876543210"), "123456")
    )

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    /** Returns an error message, or null on success. */
    fun login(email: String, password: String): String? {
        val account = accounts[email.trim().lowercase()] ?: return "No account found with this email"
        if (account.password != password) return "Incorrect password"
        _user.value = account.user
        return null
    }

    /** Returns an error message, or null on success (user is logged in automatically). */
    fun register(name: String, email: String, phone: String, password: String): String? {
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) return "An account with this email already exists"
        val user = User(name.trim(), key, phone.trim())
        accounts[key] = Account(user, password)
        _user.value = user
        return null
    }

    fun logout() {
        _user.value = null
    }
}