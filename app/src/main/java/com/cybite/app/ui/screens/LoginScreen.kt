package com.cybite.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.cybite.app.ui.components.PrimaryButton
import com.cybite.app.ui.components.RoundIconButton
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.ui.theme.CybiteRedDark
import com.cybite.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    authVm: AuthViewModel,
    onLoggedIn: () -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit,
    showMessage: (String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        emailError = if (Validators.isValidEmail(email)) null else "Enter a valid email address"
        passwordError = if (Validators.isValidPassword(password)) null else "Password must be at least 6 characters"
        if (emailError != null || passwordError != null) return

        loading = true
        scope.launch {
            delay(900) // pretend to contact a server
            val error = authVm.login(email, password)
            loading = false
            if (error == null) {
                showMessage("Welcome back!")
                onLoggedIn()
            } else if (error.contains("email", ignoreCase = true)) {
                emailError = error
            } else {
                passwordError = error
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CybiteBlush, Color.White)))
    ) {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            val w = size.width
            val h = size.height
            val blob = Path().apply {
                moveTo(w * 0.55f, 0f)
                cubicTo(w * 0.70f, h * 0.55f, w * 0.90f, h * 0.15f, w, h * 0.90f)
                lineTo(w, 0f)
                close()
            }
            drawPath(blob, Brush.horizontalGradient(listOf(CybiteRedDark, CybiteRed)))
        }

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

            Spacer(Modifier.height(8.dp))
            AnimatedEntrance(0) { CybiteLogo(markSize = 72.dp) }

            Spacer(Modifier.height(24.dp))
            AnimatedEntrance(100) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Welcome Back!", style = MaterialTheme.typography.headlineMedium)
                    Text("Login to continue shopping", color = CybiteGrey)
                }
            }

            Spacer(Modifier.height(24.dp))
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

            Spacer(Modifier.height(12.dp))
            AnimatedEntrance(300) {
                CybiteTextField(
                    value = password,
                    onValueChange = { password = it; passwordError = null },
                    label = "Password",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    onDone = { submit() },
                    error = passwordError
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    "Forgot Password?",
                    color = CybiteRed,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { showMessage("Password reset link sent (demo)") }
                        .padding(4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            LoadingButton("Login", loading, { submit() }, Modifier.fillMaxWidth())

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(1.dp).background(CybiteBlush2))
                Text("  OR  ", color = CybiteGrey, fontSize = 12.sp)
                Box(Modifier.weight(1f).height(1.dp).background(CybiteBlush2))
            }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "Continue with Google",
                onClick = { showMessage("Google sign-in isn't available in this demo") },
                modifier = Modifier.fillMaxWidth(),
                outlined = true
            )

            Spacer(Modifier.height(20.dp))
            Row {
                Text("Don't have an account? ", color = CybiteGrey)
                Text(
                    "Register",
                    color = CybiteRed,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onRegisterClick)
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CybiteBlush2)
                    .clickable {
                        email = "demo@cybite.com"
                        password = "123456"
                        emailError = null
                        passwordError = null
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Info, null, tint = CybiteRed, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Demo account: demo@cybite.com / 123456\nTap here to fill it in",
                    fontSize = 12.sp
                )
            }
        }
    }
}