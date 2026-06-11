package com.example.mob_kv.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mob_kv.ui.components.HudText
import com.example.mob_kv.ui.components.RetroButton
import com.example.mob_kv.ui.components.RetroPanel
import com.example.mob_kv.ui.components.StarfieldBackground
import com.example.mob_kv.ui.components.RetroAuthTextField
import com.example.mob_kv.ui.theme.CRTGreen
import com.example.mob_kv.ui.theme.DimStar
import com.example.mob_kv.ui.theme.LaserRed
import com.example.mob_kv.ui.theme.WarnAmber
import com.example.mob_kv.viewmodel.AuthUiState
import com.example.mob_kv.viewmodel.AuthViewModel

@Composable
fun LoginScreen(navController: NavController) {
    val viewModel: AuthViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigate to main menu on successful auth
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.SUCCESS) {
            navController.navigate("main_menu_screen") {
                popUpTo("login_screen") { inclusive = true }
            }
        }
    }

    StarfieldBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            val flicker = rememberInfiniteTransition()
            val titleAlpha by flicker.animateFloat(
                initialValue = 0.75f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(tween(150), RepeatMode.Reverse),
                label = "titleAlpha"
            )
            Text(
                text = "RETRO\nALIEN\nSHOOTER",
                modifier = Modifier.alpha(titleAlpha),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 48.sp,
                    letterSpacing = 6.sp,
                    color = CRTGreen,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "▸ IDENTIFY YOURSELF ◂",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    letterSpacing = 3.sp,
                    color = DimStar
                )
            )

            Spacer(Modifier.height(40.dp))

            // Panel with tab switcher
            var mode by remember { mutableStateOf(AuthMode.LOGIN) }

            RetroPanel(padding = 24.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    // Tab switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RetroButton(
                            text = "LOGIN",
                            onClick = { mode = AuthMode.LOGIN; viewModel.clearError() },
                            modifier = Modifier.weight(1f),
                            glowColor = if (mode == AuthMode.LOGIN) CRTGreen else DimStar
                        )
                        RetroButton(
                            text = "REGISTER",
                            onClick = { mode = AuthMode.REGISTER; viewModel.clearError() },
                            modifier = Modifier.weight(1f),
                            glowColor = if (mode == AuthMode.REGISTER) WarnAmber else DimStar
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // Animated form swap
                    AnimatedContent(
                        targetState = mode,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                        },
                    ) { currentMode ->
                        when (currentMode) {
                            AuthMode.LOGIN -> LoginForm(uiState, viewModel::login)
                            AuthMode.REGISTER -> RegisterForm(uiState, viewModel::register)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginForm(
    uiState : AuthUiState,
    onLogin : (email: String, password: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RetroAuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = "EMAIL",
            isError = uiState is AuthUiState.ERROR
        )
        RetroAuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "PASSWORD",
            isPassword = true,
            isError = uiState is AuthUiState.ERROR
        )

        ErrorMessage(uiState)

        Spacer(Modifier.height(4.dp))

        if (uiState is AuthUiState.LOADING) {
            CircularProgressIndicator(color = CRTGreen, modifier = Modifier.size(28.dp))
        } else {
            RetroButton(
                text = "▶  ENGAGE",
                onClick = { onLogin(email, password) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RegisterForm(
    uiState    : AuthUiState,
    onRegister : (email: String, username: String, password: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Local validation
    var emailError by remember { mutableStateOf(false) }
    var usernameError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RetroAuthTextField(
            value = email,
            onValueChange = { email = it; emailError = false },
            placeholder = "EMAIL",
            isError = emailError || uiState is AuthUiState.ERROR
        )
        RetroAuthTextField(
            value = username,
            onValueChange = { username = it.take(16); usernameError = false },
            placeholder = "USERNAME  (3–16 CHARS)",
            isError = usernameError
        )
        RetroAuthTextField(
            value = password,
            onValueChange = { password = it; passwordError = false },
            placeholder = "PASSWORD  (MIN 6 CHARS)",
            isPassword = true,
            isError = passwordError || uiState is AuthUiState.ERROR
        )

        // Local validation errors shown inline
        if (emailError) HudText(text = "! EMAIL MUST CONTAIN @", size = 11, color = LaserRed)
        if (usernameError) HudText(text = "! USERNAME NEEDS ≥ 3 CHARS", size = 11, color = LaserRed)
        if (passwordError) HudText(text = "! PASSWORD NEEDS ≥ 6 CHARS", size = 11, color = LaserRed)

        // Firebase errors
        ErrorMessage(uiState)

        Spacer(Modifier.height(4.dp))

        if (uiState is AuthUiState.LOADING) {
            CircularProgressIndicator(color = CRTGreen, modifier = Modifier.size(28.dp))
        } else {
            RetroButton(
                text = "★  CREATE ACCOUNT",
                onClick = {
                    emailError = !email.contains("@")
                    usernameError = username.trim().length < 3
                    passwordError = password.length < 6
                    if (!emailError && !usernameError && !passwordError) {
                        onRegister(email, username, password)
                    }
                },
                glowColor = WarnAmber,
                modifier  = Modifier.fillMaxWidth()
            )
        }
    }
}

// Shared helpers

private enum class AuthMode { LOGIN, REGISTER }

@Composable
private fun ErrorMessage(uiState: AuthUiState) {
    if (uiState is AuthUiState.ERROR) {
        HudText(
            text = "! ${uiState.message.uppercase()}",
            size = 11,
            color = LaserRed
        )
    }
}
