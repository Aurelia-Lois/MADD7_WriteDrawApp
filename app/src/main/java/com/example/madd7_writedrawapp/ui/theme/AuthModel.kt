package com.example.madd7_writedrawapp.ui.theme

data class User(
    val id: String,
    val email: String,
    val handle: String,
    val displayName: String,
    val avatarLetter: String = handle.trimStart('@').firstOrNull()?.uppercase() ?: "J",
    val streakCount: Int = 1,
    val preferences: UserPreferences = UserPreferences()
)

data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long = 3600
)

sealed class AuthResult {
    data class Success(val user: User, val token: AuthToken) : AuthResult()
    data class PasswordResetSent(val message: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
    object Loading : AuthResult()
}

sealed class AuthState {
    object LoggedOut : AuthState()
    object LoggingIn : AuthState()
    data class LoggedIn(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}
