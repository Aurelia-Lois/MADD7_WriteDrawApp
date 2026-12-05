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
    fun logout() {}
}

/**
 * Fallback auth service used only when Firebase initialization fails in runtime environments.
 * Fails closed instead of allowing mock passwordless sign-ins in production.
 */
class UnavailableAuthApiService(private val reason: String = "Authentication service is unavailable.") : AuthApiService {
    override suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult =
        AuthResult.Error(reason)

    override suspend fun login(email: String, password: String): AuthResult =
        AuthResult.Error(reason)

    override suspend fun signInWithGoogle(idToken: String): AuthResult =
        AuthResult.Error(reason)

    override suspend fun sendPasswordResetEmail(email: String): AuthResult =
        AuthResult.Error(reason)

    override suspend fun getUserProfile(userId: String): User? = null

    override suspend fun updateUserProfile(user: User): Boolean = false
}

class MockAuthApiService(private val sessionManager: SessionManager) : AuthApiService {
    private var mockUserStore = mutableMapOf<String, User>()

    override suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult {
        delay(600) // Simulate network latency
        val validationError = AuthValidator.validateRegister(email, password, handle, displayName)
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }
        val normalizedEmail = email.trim().lowercase()
        if (mockUserStore.containsKey(normalizedEmail)) {
            return AuthResult.Error("An account with this email already exists.")
        }

        val name = AuthValidator.normalizeDisplayName(displayName)
        val formattedHandle = AuthValidator.normalizeHandle(handle)
        val newUser = User(
            id = "user_" + UUID.randomUUID().toString().take(8),
            email = normalizedEmail,
            handle = formattedHandle,
            displayName = name,
            avatarLetter = AuthValidator.avatarLetterFor(name),
            streakCount = 0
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
        val validationError = AuthValidator.validateLogin(email, password)
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }
        val normalizedEmail = email.trim().lowercase()

        val user = mockUserStore[normalizedEmail] ?: User(
            id = "user_" + UUID.randomUUID().toString().take(8),
            email = normalizedEmail,
            handle = AuthValidator.normalizeHandle(normalizedEmail.substringBefore("@")),
            displayName = normalizedEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
            avatarLetter = AuthValidator.avatarLetterFor(normalizedEmail, fallback = "U"),
            streakCount = 0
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
        if (idToken.isBlank()) return AuthResult.Error("Google ID token is missing.")
        val user = User(
            id = "google_user_01",
            email = "googleuser@writedraw.app",
            handle = "@googleuser",
            displayName = "Google User",
            avatarLetter = "G",
            streakCount = 0
        )
        val token = AuthToken("mock_google_token", "mock_google_refresh")
        sessionManager.saveSession(user, token)
        return AuthResult.Success(user, token)
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthResult {
        delay(400)
        val validationError = AuthValidator.validatePasswordReset(email)
        if (validationError != null) return AuthResult.Error(validationError)
        val normalizedEmail = email.trim().lowercase()
        return AuthResult.PasswordResetSent("Password reset email sent to $normalizedEmail. Please check your inbox.")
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

    override fun logout() {
        sessionManager.clearSession()
    }
}
