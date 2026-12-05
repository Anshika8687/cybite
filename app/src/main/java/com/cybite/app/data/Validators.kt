package com.cybite.app.data

object Validators {
    fun isValidEmail(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    fun isValidPhone(phone: String): Boolean =
        Regex("^\\d{10}$").matches(phone.trim())

    fun isValidPassword(password: String): Boolean = password.length >= 6
}