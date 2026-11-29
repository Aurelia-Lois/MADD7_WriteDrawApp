package com.example.madd7_writedrawapp.ui.theme

import kotlinx.coroutines.delay
import java.util.UUID

interface AuthApiService {
    suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult
    suspend fun login(email: String, password: String): AuthResult
    suspend fun signInWithGoogle(idToken: String): AuthResult
    suspend fun sendPasswordResetEmail(email: String): AuthResult
    suspend fun getUserProfile(userId: String): User?
    suspend fun updateUserProfile(user: User): Boolean
}

class MockAuthApiService(private val sessionManager: SessionManager) : AuthApiService {
    private var mockUserStore = mutableMapOf<String, User>()

    override suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult {
        delay(600) // Simulate network latency
        if (email.isBlank() || password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters.")
        }
        val normalizedEmail = email.trim().lowercase()
        if (mockUserStore.containsKey(normalizedEmail)) {
            return AuthResult.Error("An account with this email already exists.")
        }

        val formattedHandle = if (handle.startsWith("@")) handle.trim() else "@${handle.trim()}"
        val newUser = User(
            id = "user_" + UUID.randomUUID().toString().take(8),
            email = normalizedEmail,
            handle = formattedHandle.ifBlank { "@user" },
            displayName = displayName.ifBlank { "Creator" },
            avatarLetter = displayName.firstOrNull()?.uppercase() ?: "C",
            streakCount = 1
        )
        mockUserStore[normalizedEmail] = newUser

        val token = AuthToken(
            accessToken = "mock_jwt_access_token_" + UUID.randomUUID().toString(),
            refreshToken = "mock_jwt_refresh_token_" + UUID.randomUUID().toString()
        )
        sessionManager.saveSession(newUser, token)
        return AuthResult.Success(newUser, token)
    }

    override suspend fun login(email: String, password: String): AuthResult {
        delay(600) // Simulate network latency
        val normalizedEmail = email.trim().lowercase()
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Email and password are required.")
        }

        val user = mockUserStore[normalizedEmail] ?: User(
            id = "user_" + UUID.randomUUID().toString().take(8),
            email = normalizedEmail,
            handle = "@" + normalizedEmail.substringBefore("@"),
            displayName = normalizedEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
            avatarLetter = normalizedEmail.firstOrNull()?.uppercase() ?: "U",
            streakCount = 7
        ).also { mockUserStore[normalizedEmail] = it }

        val token = AuthToken(
            accessToken = "mock_jwt_access_token_" + UUID.randomUUID().toString(),
            refreshToken = "mock_jwt_refresh_token_" + UUID.randomUUID().toString()
        )
        sessionManager.saveSession(user, token)
        return AuthResult.Success(user, token)
    }

    override suspend fun signInWithGoogle(idToken: String): AuthResult {
        delay(400)
        val user = User(
            id = "google_user_01",
            email = "googleuser@writedraw.app",
            handle = "@googleuser",
            displayName = "Google User",
            avatarLetter = "G",
            streakCount = 5
        )
        val token = AuthToken("mock_google_token", "mock_google_refresh")
        sessionManager.saveSession(user, token)
        return AuthResult.Success(user, token)
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthResult {
        delay(400)
        if (email.isBlank()) return AuthResult.Error("Please enter your email address.")
        return AuthResult.PasswordResetSent("Password reset email sent to $email. Please check your inbox.")
    }

    override suspend fun getUserProfile(userId: String): User? {
        delay(300)
        return mockUserStore.values.firstOrNull { it.id == userId } ?: sessionManager.getSavedUser()
    }

    override suspend fun updateUserProfile(user: User): Boolean {
        delay(300)
        mockUserStore[user.email] = user
        return true
    }
}
