package com.example.madd7_writedrawapp.ui.theme

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AppViewModel(
    application: Application,
    context: Context = application,
    private val repository: WriteDrawRepository = AppRepository(context)
) : AndroidViewModel(application) {

    private val savedUser = repository.getSavedUser()

    private val _currentUser = MutableStateFlow<User?>(if (repository.isLoggedIn()) savedUser else null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(
        if (repository.isLoggedIn() && savedUser != null) AuthState.LoggedIn(savedUser) else AuthState.LoggedOut
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _userPreferences = MutableStateFlow(repository.loadPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    private val _prompts = MutableStateFlow(repository.loadPrompts())
    val prompts: StateFlow<List<Prompt>> = _prompts.asStateFlow()

    private val _works = MutableStateFlow(repository.loadWorks())
    val works: StateFlow<List<WorkItem>> = _works.asStateFlow()

    private val _drafts = MutableStateFlow(repository.loadDrafts())
    val drafts: StateFlow<List<DraftItem>> = _drafts.asStateFlow()

    private val _notifications = MutableStateFlow(repository.loadNotifications())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    // Navigation Stack
    private val _navStack = MutableStateFlow<List<Screen>>(
        if (repository.isLoggedIn() && savedUser != null) listOf(Screen.Home) else listOf(Screen.Login)
    )
    val navStack: StateFlow<List<Screen>> = _navStack.asStateFlow()

    val currentScreen: Screen
        get() = _navStack.value.lastOrNull() ?: Screen.Home

    val selectedBottomTab: Int
        get() = when (currentScreen) {
            is Screen.Home -> 0
            is Screen.Prompts -> 1
            is Screen.Feed -> 2
            is Screen.Streak -> 3
            is Screen.MyStudio -> 0
            else -> 0
        }

    // Navigation Actions
    fun navigateTo(screen: Screen) {
        _navStack.value = _navStack.value + screen
    }

    fun replaceRoot(screen: Screen) {
        _navStack.value = listOf(screen)
    }

    fun popBack(): Boolean {
        if (_navStack.value.size > 1) {
            _navStack.value = _navStack.value.dropLast(1)
            return true
        }
        return false
    }

    fun selectTab(tabIndex: Int) {
        val targetScreen: Screen = when (tabIndex) {
            0 -> Screen.Home
            1 -> Screen.Prompts
            2 -> Screen.Feed
            else -> Screen.Streak
        }
        // Switch top-level tab without building endless stack
        _navStack.value = listOf(targetScreen)
    }

    fun clearAuthError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = if (_currentUser.value != null) {
                AuthState.LoggedIn(_currentUser.value!!)
            } else {
                AuthState.LoggedOut
            }
        }
    }

    fun setAuthError(message: String) {
        _authState.value = AuthState.Error(message)
    }

    // Preferences
    fun updatePreferences(newPrefs: UserPreferences) {
        val normalized = newPrefs.copy(
            reminderTime = ReminderTimeNormalizer.normalize(newPrefs.reminderTime),
            defaultVisibility = if (newPrefs.defaultVisibility == "PUBLIC") "PUBLIC" else "PRIVATE"
        )
        _userPreferences.value = normalized
        repository.savePreferences(normalized)
    }

    // Prompts
    fun toggleSavePrompt(promptId: String) {
        val updated = _prompts.value.map {
            if (it.id == promptId) it.copy(isSaved = !it.isSaved) else it
        }
        _prompts.value = updated
        repository.savePrompts(updated)
    }

    // Drafts
    fun saveDraft(draft: DraftItem) {
        val existingIndex = _drafts.value.indexOfFirst { it.id == draft.id }
        val nowStr = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date())
        val updatedDraft = draft.copy(updatedAt = nowStr)

        val newList = if (existingIndex >= 0) {
            _drafts.value.toMutableList().apply { set(existingIndex, updatedDraft) }
        } else {
            listOf(updatedDraft) + _drafts.value
        }
        _drafts.value = newList
        repository.saveDrafts(newList)
    }

    fun deleteDraft(draftId: String) {
        val newList = _drafts.value.filter { it.id != draftId }
        _drafts.value = newList
        repository.saveDrafts(newList)
    }

    // Works
    fun submitWork(
        title: String,
        body: String,
        drawingData: String?,
        promptTitle: String?,
        promptCategory: String?,
        visibility: String,
        attachments: List<String>
    ): WorkItem {
        val todayStr = SimpleDateFormat("MMMM dd", Locale.getDefault()).format(Date())
        val user = _currentUser.value
        val authorHandle = user?.handle ?: "@creator"
        val avatarLetter = user?.avatarLetter?.ifBlank { null }
            ?: AuthValidator.avatarLetterFor(user?.displayName ?: "Creator")
        val normalizedVisibility = if (visibility == "PUBLIC") "PUBLIC" else "PRIVATE"
        val newWork = WorkItem(
            id = "work_" + UUID.randomUUID().toString().take(8),
            author = authorHandle,
            authorAvatarLetter = avatarLetter,
            title = title.trim().ifBlank { "Untitled Work" },
            body = body,
            drawingData = drawingData,
            promptTitle = promptTitle,
            promptCategory = promptCategory,
            timestamp = todayStr,
            visibility = normalizedVisibility,
            ratingSum = 0,
            ratingCount = 0,
            userRating = 0,
            attachments = attachments
        )

        val newList = listOf(newWork) + _works.value
        _works.value = newList
        repository.saveWorks(newList)

        // Increment streak count on entry submission (Private or Public)
        if (user != null) {
            val previousUserWorks = _works.value.filter { it.author == user.handle && it.id != newWork.id }
            val alreadySubmittedToday = previousUserWorks.any { it.timestamp.equals(todayStr, ignoreCase = true) }
            val newStreakCount = if (alreadySubmittedToday) user.streakCount else (if (user.streakCount == 0) 1 else user.streakCount + 1)

            val updatedUser = user.copy(streakCount = newStreakCount)
            _currentUser.value = updatedUser
            _authState.value = AuthState.LoggedIn(updatedUser)
            viewModelScope.launch {
                repository.updateUserProfile(updatedUser)
            }
        }

        return newWork
    }

    fun updateWorkVisibility(workId: String, newVisibility: String) {
        if (newVisibility != "PRIVATE" && newVisibility != "PUBLIC") return
        val newList = _works.value.map {
            if (it.id == workId) it.copy(visibility = newVisibility) else it
        }
        _works.value = newList
        repository.saveWorks(newList)
    }

    fun deleteWork(workId: String) {
        val newList = _works.value.filter { it.id != workId }
        _works.value = newList
        repository.saveWorks(newList)
    }

    fun submitRating(workId: String, stars: Int) {
        if (stars !in 1..5) return
        val newList = _works.value.map { work ->
            if (work.id == workId) {
                val previousUserRating = work.userRating
                if (previousUserRating == 0) {
                    work.copy(
                        ratingSum = work.ratingSum + stars,
                        ratingCount = work.ratingCount + 1,
                        userRating = stars
                    )
                } else {
                    val diff = stars - previousUserRating
                    work.copy(
                        ratingSum = (work.ratingSum + diff).coerceAtLeast(0),
                        userRating = stars
                    )
                }
            } else work
        }
        _works.value = newList
        repository.saveWorks(newList)
    }

    // Notifications
    fun markAllNotificationsRead() {
        val newList = _notifications.value.map { it.copy(isRead = true) }
        _notifications.value = newList
        repository.saveNotifications(newList)
    }

    fun markNotificationRead(id: String) {
        val newList = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
        _notifications.value = newList
        repository.saveNotifications(newList)
    }

    // Authentication Actions
    fun login(email: String, password: String, onSuccess: () -> Unit = {}) {
        _authState.value = AuthState.LoggingIn
        viewModelScope.launch {
            when (val result = repository.login(email, password)) {
                is AuthResult.Success -> {
                    _currentUser.value = result.user
                    _authState.value = AuthState.LoggedIn(result.user)
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(result.message)
                }
                is AuthResult.Loading -> {
                    _authState.value = AuthState.LoggingIn
                }
                else -> {}
            }
        }
    }

    fun register(email: String, password: String, handle: String, displayName: String, onSuccess: () -> Unit = {}) {
        _authState.value = AuthState.LoggingIn
        viewModelScope.launch {
            when (val result = repository.register(email, password, handle, displayName)) {
                is AuthResult.Success -> {
                    _currentUser.value = result.user
                    _authState.value = AuthState.LoggedIn(result.user)
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(result.message)
                }
                is AuthResult.Loading -> {
                    _authState.value = AuthState.LoggingIn
                }
                else -> {}
            }
        }
    }

    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit = {}) {
        _authState.value = AuthState.LoggingIn
        viewModelScope.launch {
            when (val result = repository.signInWithGoogle(idToken)) {
                is AuthResult.Success -> {
                    _currentUser.value = result.user
                    _authState.value = AuthState.LoggedIn(result.user)
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(result.message)
                }
                is AuthResult.Loading -> {
                    _authState.value = AuthState.LoggingIn
                }
                else -> {}
            }
        }
    }

    fun sendPasswordResetEmail(email: String, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        _authState.value = AuthState.LoggingIn
        viewModelScope.launch {
            when (val result = repository.sendPasswordResetEmail(email)) {
                is AuthResult.PasswordResetSent -> {
                    _authState.value = AuthState.LoggedOut
                    onResult(true, result.message)
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(result.message)
                    onResult(false, result.message)
                }
                else -> {
                    _authState.value = AuthState.LoggedOut
                    onResult(false, "Password reset email sent.")
                }
            }
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
        _authState.value = AuthState.LoggedOut
        _navStack.value = listOf(Screen.Login)
    }

    fun updateProfile(displayName: String, handle: String) {
        val current = _currentUser.value ?: return
        val normalizedName = AuthValidator.normalizeDisplayName(displayName, fallback = current.displayName)
        val normalizedHandle = AuthValidator.normalizeHandle(handle, fallback = current.handle)
        val updated = current.copy(
            displayName = normalizedName,
            handle = normalizedHandle,
            avatarLetter = AuthValidator.avatarLetterFor(normalizedName, fallback = current.avatarLetter)
        )
        _currentUser.value = updated
        _authState.value = AuthState.LoggedIn(updated)
        viewModelScope.launch {
            repository.updateUserProfile(updated)
        }
    }
}
