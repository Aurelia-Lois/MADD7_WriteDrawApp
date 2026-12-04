package com.example.madd7_writedrawapp.ui.theme

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * FirebaseAuthApiService.kt
 *
 * LAB ACT 5: API INTEGRATION IN ANDROID STUDIO
 * --------------------------------------------
 * This service implements external cloud API integration using Firebase Authentication
 * and Cloud Firestore. It connects the Android application to Google's backend infrastructure
 * to perform user registration, authentication, Google Sign-In, password recovery, and
 * remote database persistence.
 *
 * API Configuration:
 * - Credentials & Project Identifier: Configured via `app/google-services.json` (Project ID: inkawaa).
 * - Authentication API: `com.google.firebase:firebase-auth`
 * - Database API: `com.google.firebase:firebase-firestore-ktx`
 * - Credential Manager API: Android Jetpack Credential Manager for Google Identity tokens.
 */
class FirebaseAuthApiService(
    private val sessionManager: SessionManager,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthApiService {

    /**
     * API Integration Process: Register new user
     * 1. Calls Firebase Auth `createUserWithEmailAndPassword()` REST API.
     * 2. Updates user profile display name in Firebase Auth.
     * 3. Sends user profile data (ID, email, handle, display name) to Cloud Firestore `users/{uid}` collection.
     * 4. Retrieves Firebase ID Token and saves user session locally via SessionManager.
     */
    override suspend fun register(
        email: String,
        password: String,
        handle: String,
        displayName: String
    ): AuthResult {
        val validationError = AuthValidator.validateRegister(email, password, handle, displayName)
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }
        val normalizedEmail = email.trim().lowercase()
        val formattedHandle = AuthValidator.normalizeHandle(
            handle,
            fallback = "@" + normalizedEmail.substringBefore("@")
        )
        val name = AuthValidator.normalizeDisplayName(displayName)
        val letter = AuthValidator.avatarLetterFor(name)

        return suspendCancellableCoroutine { continuation ->
            auth.createUserWithEmailAndPassword(normalizedEmail, password)
                .addOnSuccessListener { authResult ->
                    val firebaseUser = authResult.user
                    if (firebaseUser != null) {
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build()
                        firebaseUser.updateProfile(profileUpdates)

                        val newUser = User(
                            id = firebaseUser.uid,
                            email = normalizedEmail,
                            handle = formattedHandle,
                            displayName = name,
                            avatarLetter = letter,
                            streakCount = 1
                        )

                        val userMap = hashMapOf(
                            "id" to newUser.id,
                            "email" to newUser.email,
                            "handle" to newUser.handle,
                            "displayName" to newUser.displayName,
                            "avatarLetter" to newUser.avatarLetter,
                            "streakCount" to newUser.streakCount
                        )
                        firestore.collection("users").document(firebaseUser.uid).set(userMap)

                        firebaseUser.getIdToken(true).addOnCompleteListener { tokenTask ->
                            val idToken = tokenTask.result?.token ?: "fb_token_${firebaseUser.uid}"
                            val token = AuthToken(accessToken = idToken, refreshToken = idToken)
                            sessionManager.saveSession(newUser, token)
                            if (continuation.isActive) {
                                continuation.resume(AuthResult.Success(newUser, token))
                            }
                        }
                    } else {
                        if (continuation.isActive) {
                            continuation.resume(AuthResult.Error("Failed to create Firebase user."))
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resume(AuthResult.Error(exception.localizedMessage ?: "Registration failed."))
                    }
                }
        }
    }

    /**
     * API Integration Process: Authenticate existing user
     * 1. Calls Firebase Auth `signInWithEmailAndPassword()` API.
     * 2. Queries Cloud Firestore `users/{uid}` document to fetch user profile data.
     * 3. Retrieves fresh ID Token and persists session.
     */
    override suspend fun login(email: String, password: String): AuthResult {
        val validationError = AuthValidator.validateLogin(email, password)
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }
        val normalizedEmail = email.trim().lowercase()

        return suspendCancellableCoroutine { continuation ->
            auth.signInWithEmailAndPassword(normalizedEmail, password)
                .addOnSuccessListener { authResult ->
                    val firebaseUser = authResult.user
                    if (firebaseUser != null) {
                        firestore.collection("users").document(firebaseUser.uid).get()
                            .addOnSuccessListener { doc ->
                                val fallbackHandle = AuthValidator.normalizeHandle(normalizedEmail.substringBefore("@"))
                                val handle = AuthValidator.normalizeHandle(
                                    doc.getString("handle") ?: fallbackHandle,
                                    fallback = fallbackHandle
                                )
                                val displayName = AuthValidator.normalizeDisplayName(
                                    doc.getString("displayName")
                                        ?: firebaseUser.displayName
                                        ?: normalizedEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                                )
                                val avatarLetter = doc.getString("avatarLetter")
                                    ?: AuthValidator.avatarLetterFor(displayName, fallback = "U")
                                val streakCount = doc.getLong("streakCount")?.toInt() ?: 1

                                val user = User(
                                    id = firebaseUser.uid,
                                    email = normalizedEmail,
                                    handle = handle,
                                    displayName = displayName,
                                    avatarLetter = avatarLetter,
                                    streakCount = streakCount
                                )

                                firebaseUser.getIdToken(true).addOnCompleteListener { tokenTask ->
                                    val idToken = tokenTask.result?.token ?: "fb_token_${firebaseUser.uid}"
                                    val token = AuthToken(accessToken = idToken, refreshToken = idToken)
                                    sessionManager.saveSession(user, token)
                                    if (continuation.isActive) {
                                        continuation.resume(AuthResult.Success(user, token))
                                    }
                                }
                            }
                            .addOnFailureListener {
                                val name = AuthValidator.normalizeDisplayName(
                                    firebaseUser.displayName
                                        ?: normalizedEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                                )
                                val user = User(
                                    id = firebaseUser.uid,
                                    email = normalizedEmail,
                                    handle = AuthValidator.normalizeHandle(normalizedEmail.substringBefore("@")),
                                    displayName = name,
                                    avatarLetter = AuthValidator.avatarLetterFor(name, fallback = "U"),
                                    streakCount = 1
                                )
                                val token = AuthToken(accessToken = "fb_token_${firebaseUser.uid}", refreshToken = "fb_token_${firebaseUser.uid}")
                                sessionManager.saveSession(user, token)
                                if (continuation.isActive) {
                                    continuation.resume(AuthResult.Success(user, token))
                                }
                            }
                    } else {
                        if (continuation.isActive) {
                            continuation.resume(AuthResult.Error("Authentication returned empty user."))
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resume(AuthResult.Error(exception.localizedMessage ?: "Invalid email or password."))
                    }
                }
        }
    }

    /**
     * API Integration Process: Google Sign-In with Credential Manager
     * 1. Receives Google ID Token from Android Credential Manager flow.
     * 2. Exchanges ID Token for Firebase Auth credential via `GoogleAuthProvider.getCredential()`.
     * 3. Fetches existing user document (preserving handle & streakCount) or creates a new profile in Firestore `users/{uid}`.
     */
    override suspend fun signInWithGoogle(idToken: String): AuthResult {
        if (idToken.isBlank()) {
            return AuthResult.Error("Google ID token is missing.")
        }
        return suspendCancellableCoroutine { continuation ->
            val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential)
                .addOnSuccessListener { authResult ->
                    val firebaseUser = authResult.user
                    if (firebaseUser != null) {
                        val email = firebaseUser.email ?: ""
                        val defaultName = AuthValidator.normalizeDisplayName(firebaseUser.displayName ?: "Google User")
                        val defaultHandle = AuthValidator.normalizeHandle(
                            email.substringBefore("@").lowercase(),
                            fallback = "@googleuser"
                        )
                        val defaultLetter = AuthValidator.avatarLetterFor(defaultName, fallback = "G")

                        val docRef = firestore.collection("users").document(firebaseUser.uid)
                        docRef.get()
                            .addOnSuccessListener { doc ->
                                val user = if (doc.exists()) {
                                    User(
                                        id = firebaseUser.uid,
                                        email = doc.getString("email") ?: email,
                                        handle = AuthValidator.normalizeHandle(doc.getString("handle") ?: defaultHandle, defaultHandle),
                                        displayName = AuthValidator.normalizeDisplayName(doc.getString("displayName") ?: defaultName),
                                        avatarLetter = doc.getString("avatarLetter") ?: defaultLetter,
                                        streakCount = doc.getLong("streakCount")?.toInt() ?: 1
                                    )
                                } else {
                                    val newUser = User(
                                        id = firebaseUser.uid,
                                        email = email,
                                        handle = defaultHandle,
                                        displayName = defaultName,
                                        avatarLetter = defaultLetter,
                                        streakCount = 1
                                    )
                                    val userMap = hashMapOf(
                                        "id" to newUser.id,
                                        "email" to newUser.email,
                                        "handle" to newUser.handle,
                                        "displayName" to newUser.displayName,
                                        "avatarLetter" to newUser.avatarLetter,
                                        "streakCount" to newUser.streakCount
                                    )
                                    docRef.set(userMap)
                                    newUser
                                }
                                val token = AuthToken(accessToken = idToken, refreshToken = idToken)
                                sessionManager.saveSession(user, token)
                                if (continuation.isActive) {
                                    continuation.resume(AuthResult.Success(user, token))
                                }
                            }
                            .addOnFailureListener {
                                val user = User(
                                    id = firebaseUser.uid,
                                    email = email,
                                    handle = defaultHandle,
                                    displayName = defaultName,
                                    avatarLetter = defaultLetter,
                                    streakCount = 1
                                )
                                val token = AuthToken(accessToken = idToken, refreshToken = idToken)
                                sessionManager.saveSession(user, token)
                                if (continuation.isActive) {
                                    continuation.resume(AuthResult.Success(user, token))
                                }
                            }
                    } else {
                        if (continuation.isActive) {
                            continuation.resume(AuthResult.Error("Google Sign-In returned null user."))
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resume(AuthResult.Error(exception.localizedMessage ?: "Google Sign-In failed."))
                    }
                }
        }
    }

    /**
     * API Integration Process: Password Reset
     * 1. Calls Firebase Auth `sendPasswordResetEmail()` API to send password recovery instructions.
     */
    override suspend fun sendPasswordResetEmail(email: String): AuthResult {
        val validationError = AuthValidator.validatePasswordReset(email)
        if (validationError != null) {
            return AuthResult.Error(validationError)
        }
        val normalizedEmail = email.trim().lowercase()
        return suspendCancellableCoroutine { continuation ->
            auth.sendPasswordResetEmail(normalizedEmail)
                .addOnSuccessListener {
                    if (continuation.isActive) {
                        continuation.resume(AuthResult.PasswordResetSent("Password reset email sent to $normalizedEmail. Please check your inbox."))
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resume(AuthResult.Error(exception.localizedMessage ?: "Failed to send password reset email."))
                    }
                }
        }
    }

    override suspend fun getUserProfile(userId: String): User? {
        val currentUser = auth.currentUser ?: return sessionManager.getSavedUser()
        return suspendCancellableCoroutine { continuation ->
            firestore.collection("users").document(userId).get()
                .addOnSuccessListener { doc ->
                    if (!continuation.isActive) return@addOnSuccessListener
                    if (doc.exists()) {
                        val user = User(
                            id = doc.getString("id") ?: userId,
                            email = doc.getString("email") ?: currentUser.email ?: "",
                            handle = doc.getString("handle") ?: "@user",
                            displayName = doc.getString("displayName") ?: "Creator",
                            avatarLetter = doc.getString("avatarLetter") ?: "C",
                            streakCount = doc.getLong("streakCount")?.toInt() ?: 1
                        )
                        continuation.resume(user)
                    } else {
                        continuation.resume(sessionManager.getSavedUser())
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume(sessionManager.getSavedUser())
                    }
                }
        }
    }

    override suspend fun updateUserProfile(user: User): Boolean {
        val firebaseUser = auth.currentUser
        val uid = firebaseUser?.uid ?: user.id
        return suspendCancellableCoroutine { continuation ->
            val userMap = hashMapOf(
                "id" to user.id,
                "email" to user.email,
                "handle" to user.handle,
                "displayName" to user.displayName,
                "avatarLetter" to user.avatarLetter,
                "streakCount" to user.streakCount
            )
            firestore.collection("users").document(uid).set(userMap)
                .addOnSuccessListener {
                    sessionManager.saveSession(
                        user,
                        AuthToken(
                            accessToken = sessionManager.getAccessToken() ?: "fb_token_$uid",
                            refreshToken = sessionManager.getAccessToken() ?: "fb_token_$uid"
                        )
                    )
                    if (firebaseUser != null && user.displayName.isNotBlank()) {
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(user.displayName)
                            .build()
                        firebaseUser.updateProfile(profileUpdates)
                    }
                    if (continuation.isActive) continuation.resume(true)
                }
                .addOnFailureListener {
                    if (continuation.isActive) continuation.resume(false)
                }
        }
    }

    override fun logout() {
        auth.signOut()
        sessionManager.clearSession()
    }
}
