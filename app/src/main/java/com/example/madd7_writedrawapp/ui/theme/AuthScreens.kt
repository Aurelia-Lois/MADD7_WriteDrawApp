package com.example.madd7_writedrawapp.ui.theme

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.Amber
import com.example.madd7_writedrawapp.AmberSoft
import com.example.madd7_writedrawapp.AmberText
import com.example.madd7_writedrawapp.Bg
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.StrokeC
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun LoginScreen(
    viewModel: AppViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Logo / Title
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Amber),
            contentAlignment = Alignment.Center
        ) {
            Text("✏️", fontSize = 32.sp)
        }
        Gap(16)
        Heading("Welcome back to Inkawaa", size = 24.sp, modifier = Modifier.fillMaxWidth())
        Gap(6)
        MutedText(
            "Sign in to access your studio, synced drafts, and daily practice history.",
            size = 14.sp
        )

        Gap(32)

        // Error Banner
        val errorMessage = localError ?: (authState as? AuthState.Error)?.message
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberSoft)
                    .padding(12.dp)
            ) {
                Text(
                    text = errorMessage,
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Gap(16)
        }

        // Email Input
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; localError = null },
            label = { Text("Email address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = StrokeC,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Gap(16)

        // Password Input
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; localError = null },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = StrokeC,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Gap(8)
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = "Forgot password?",
                color = AmberText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable(onClick = onNavigateToForgotPassword)
            )
        }

        Gap(20)

        // Submit Button
        if (authState is AuthState.LoggingIn) {
            CircularProgressIndicator(color = Ink, modifier = Modifier.size(36.dp))
        } else {
            AmberButton(
                text = "Sign In",
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        localError = "Please enter both email and password."
                    } else {
                        viewModel.login(email, password, onSuccess = onLoginSuccess)
                    }
                }
            )
            GoogleSignInButton(viewModel = viewModel, onSuccess = onLoginSuccess)
        }

        Gap(24)

        // Footer / Register link
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MutedText("Don't have an account? ")
            Text(
                text = "Create Studio Account",
                color = AmberText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onNavigateToRegister)
            )
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: AppViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Amber),
            contentAlignment = Alignment.Center
        ) {
            Text("✨", fontSize = 32.sp)
        }
        Gap(16)
        Heading("Create Studio Account", size = 24.sp, modifier = Modifier.fillMaxWidth())
        Gap(6)
        MutedText(
            "Join the community to save drafts, track daily creative streaks, and publish works.",
            size = 14.sp
        )

        Gap(24)

        // Error Banner
        val errorMessage = localError ?: (authState as? AuthState.Error)?.message
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberSoft)
                    .padding(12.dp)
            ) {
                Text(
                    text = errorMessage,
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Gap(16)
        }

        // Display Name
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it; localError = null },
            label = { Text("Display Name (e.g. Alex)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = StrokeC,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Gap(12)

        // Handle
        OutlinedTextField(
            value = handle,
            onValueChange = { handle = it; localError = null },
            label = { Text("Handle (e.g. @alex)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = StrokeC,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Gap(12)

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; localError = null },
            label = { Text("Email address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = StrokeC,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Gap(12)

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; localError = null },
            label = { Text("Password (min 6 chars)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = StrokeC,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Gap(24)

        if (authState is AuthState.LoggingIn) {
            CircularProgressIndicator(color = Ink, modifier = Modifier.size(36.dp))
        } else {
            AmberButton(
                text = "Sign Up",
                onClick = {
                    if (email.isBlank() || password.length < 6) {
                        localError = "Please enter valid email and password (6+ chars)."
                    } else {
                        viewModel.register(email, password, handle, displayName, onSuccess = onRegisterSuccess)
                    }
                }
            )
            GoogleSignInButton(viewModel = viewModel, onSuccess = onRegisterSuccess)
        }

        Gap(20)

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MutedText("Already have an account? ")
            Text(
                text = "Sign In",
                color = AmberText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onNavigateToLogin)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginScreenPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel = androidx.compose.runtime.remember { AppViewModel(android.app.Application(), context) }
    WriteDrawTheme {
        LoginScreen(
            viewModel = viewModel,
            onNavigateToRegister = {},
            onNavigateToForgotPassword = {},
            onLoginSuccess = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun RegisterScreenPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel = androidx.compose.runtime.remember { AppViewModel(android.app.Application(), context) }
    WriteDrawTheme {
        RegisterScreen(
            viewModel = viewModel,
            onNavigateToLogin = {},
            onRegisterSuccess = {}
        )
    }
}

@Composable
fun ForgotPasswordScreen(
    viewModel: AppViewModel,
    onBackToLogin: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()
    var email by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Amber),
            contentAlignment = Alignment.Center
        ) {
            Text("🔒", fontSize = 32.sp)
        }
        Gap(16)
        Heading("Reset password", size = 24.sp, modifier = Modifier.fillMaxWidth())
        Gap(6)
        MutedText(
            "Enter the email address you registered with and we'll send you instructions to choose a new password.",
            size = 14.sp
        )

        Gap(32)

        val errorMessage = localError ?: (authState as? AuthState.Error)?.message
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberSoft)
                    .padding(12.dp)
            ) {
                Text(
                    text = errorMessage,
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Gap(16)
        }

        if (successMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberSoft)
                    .padding(12.dp)
            ) {
                Text(
                    text = successMessage!!,
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Gap(16)
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; localError = null; successMessage = null },
            label = { Text("Email address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = StrokeC,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Gap(28)

        if (authState is AuthState.LoggingIn) {
            CircularProgressIndicator(color = Ink, modifier = Modifier.size(36.dp))
        } else {
            AmberButton(
                text = "Send reset instructions",
                onClick = {
                    if (email.isBlank()) {
                        localError = "Please enter your email address."
                    } else {
                        viewModel.sendPasswordResetEmail(email) { success, msg ->
                            if (success) {
                                successMessage = msg
                            } else {
                                localError = msg
                            }
                        }
                    }
                }
            )
        }

        Gap(24)

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Back to log in",
                color = AmberText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onBackToLogin)
            )
        }
    }
}

@Composable
fun GoogleSignInButton(
    viewModel: AppViewModel,
    onSuccess: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Gap(12)
    OutlinedButton(
        onClick = {
            coroutineScope.launch {
                try {
                    val credentialManager = CredentialManager.create(context)
                    val requestData = android.os.Bundle().apply {
                        putString("com.google.android.libraries.identity.googleid.BUNDLE_KEY_SERVER_CLIENT_ID", "682200195603-xxxxxxxxxxxxxxxxxxxxxxxx.apps.googleusercontent.com")
                        putBoolean("com.google.android.libraries.identity.googleid.BUNDLE_KEY_FILTER_BY_AUTHORIZED_ACCOUNTS", false)
                    }
                    val googleIdOption = androidx.credentials.GetCustomCredentialOption(
                        type = "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
                        requestData = requestData,
                        candidateQueryData = android.os.Bundle(),
                        isSystemProviderRequired = false
                    )

                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()

                    val activity = context as? Activity
                    if (activity != null) {
                        val result = credentialManager.getCredential(activity, request)
                        val credential = result.credential
                        if (credential is CustomCredential && credential.type == "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL") {
                            val googleIdToken = credential.data.getString("google_id_token") ?: ""
                            if (googleIdToken.isNotBlank()) {
                                viewModel.signInWithGoogle(googleIdToken, onSuccess = onSuccess)
                            }
                        }
                    }
                } catch (ignored: Exception) {
                }
            }
        },
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, StrokeC)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("G", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AmberText)
            Spacer(Modifier.width(8.dp))
            Text("Continue with Google", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}

