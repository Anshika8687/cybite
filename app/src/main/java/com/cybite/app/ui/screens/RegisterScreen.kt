package com.cybite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.Validators
import com.cybite.app.ui.components.AnimatedEntrance
import com.cybite.app.ui.components.CybiteLogo
import com.cybite.app.ui.components.CybiteTextField
import com.cybite.app.ui.components.LoadingButton
import com.cybite.app.ui.components.RoundIconButton
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    authVm: AuthViewModel,
    onRegistered: () -> Unit,
    onLoginClick: () -> Unit,
    onBack: () -> Unit,
    showMessage: (String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var accepted by rememberSaveable { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }
    var termsError by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        nameError = if (name.trim().length >= 2) null else "Enter your full name"
        emailError = if (Validators.isValidEmail(email)) null else "Enter a valid email address"
        phoneError = if (Validators.isValidPhone(phone)) null else "Enter a 10-digit mobile number"
        passwordError = if (Validators.isValidPassword(password)) null else "Password must be at least 6 characters"
        confirmError = if (confirm.isNotEmpty() && confirm == password) null else "Passwords do not match"
        termsError = !accepted

        val hasError = listOf(nameError, emailError, phoneError, passwordError, confirmError).any { it != null } ||
                termsError
        if (hasError) return

        loading = true
        scope.launch {
            delay(900) // pretend to contact a server
            val error = authVm.register(name, email, phone, password)
            loading = false
            if (error == null) {
                showMessage("Account created. Welcome to Cybite!")
                onRegistered()
            } else {
                emailError = error
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CybiteBlush, Color.White)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth()) {
                RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
            }

            Spacer(Modifier.height(4.dp))
            AnimatedEntrance(0) { CybiteLogo(markSize = 56.dp, showTagline = false) }

            Spacer(Modifier.height(16.dp))
            AnimatedEntrance(100) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Create Account", style = MaterialTheme.typography.headlineMedium)
                    Text("Join Cybite and start shopping", color = CybiteGrey)
                }
            }

            Spacer(Modifier.height(20.dp))
            AnimatedEntrance(150) {
                CybiteTextField(
                    value = name,
                    onValueChange = { name = it; nameError = null },
                    label = "Full name",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Person,
                    error = nameError
                )
            }
            Spacer(Modifier.height(10.dp))
            AnimatedEntrance(200) {
                CybiteTextField(
                    value = email,
                    onValueChange = { email = it; emailError = null },
                    label = "Email",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Email,
                    keyboardType = KeyboardType.Email,
                    error = emailError
                )
            }
            Spacer(Modifier.height(10.dp))
            AnimatedEntrance(250) {
                CybiteTextField(
                    value = phone,
                    onValueChange = { phone = it; phoneError = null },
                    label = "Mobile number",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Phone,
                    keyboardType = KeyboardType.Phone,
                    error = phoneError
                )
            }
            Spacer(Modifier.height(10.dp))
            AnimatedEntrance(300) {
                CybiteTextField(
                    value = password,
                    onValueChange = { password = it; passwordError = null },
                    label = "Password",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    error = passwordError
                )
            }
            Spacer(Modifier.height(10.dp))
            AnimatedEntrance(350) {
                CybiteTextField(
                    value = confirm,
                    onValueChange = { confirm = it; confirmError = null },
                    label = "Confirm password",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    onDone = { submit() },
                    error = confirmError
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it; termsError = false },
                    colors = CheckboxDefaults.colors(checkedColor = CybiteRed)
                )
                Text("I agree to the Terms & Conditions", fontSize = 13.sp)
            }
            if (termsError) {
                Text(
                    "Please accept the terms to continue",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            LoadingButton("Create Account", loading, { submit() }, Modifier.fillMaxWidth())

            Spacer(Modifier.height(20.dp))
            Row {
                Text("Already have an account? ", color = CybiteGrey)
                Text(
                    "Login",
                    color = CybiteRed,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onLoginClick)
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}