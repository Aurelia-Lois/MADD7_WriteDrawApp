package com.example.madd7_writedrawapp.ui.theme

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AppViewModel(application: Application, context: Context = application) : AndroidViewModel(application) {
    private val repository = AppRepository(context)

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
    private val _navStack = MutableStateFlow<List<Screen>>(listOf(Screen.Home))
    val navStack: StateFlow<List<Screen>> = _navStack.asStateFlow()

    val currentScreen: Screen
        get() = _navStack.value.lastOrNull() ?: Screen.Home

    val selectedBottomTab: Int
        get() = when (currentScreen) {
            is Screen.Home -> 0
            is Screen.Prompts -> 1
            is Screen.Feed -> 2
            is Screen.Streak -> 3
            is Screen.MyStudio -> 0 // Or keep prior tab highlight
            else -> 0
        }

    // Navigation Actions
    fun navigateTo(screen: Screen) {
        _navStack.value = _navStack.value + screen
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

    // Preferences
    fun updatePreferences(newPrefs: UserPreferences) {
        _userPreferences.value = newPrefs
        repository.savePreferences(newPrefs)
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
        val newWork = WorkItem(
            id = "work_" + UUID.randomUUID().toString().take(8),
            author = "@joy",
            authorAvatarLetter = "J",
            title = title.ifBlank { "Untitled Work" },
            body = body,
            drawingData = drawingData,
            promptTitle = promptTitle,
            promptCategory = promptCategory,
            timestamp = todayStr,
            visibility = visibility,
            ratingSum = 0,
            ratingCount = 0,
            userRating = 0,
            attachments = attachments
        )

        val newList = listOf(newWork) + _works.value
        _works.value = newList
        repository.saveWorks(newList)
        return newWork
    }

    fun updateWorkVisibility(workId: String, newVisibility: String) {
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
        val newList = _works.value.map { work ->
            if (work.id == workId) {
                val previousUserRating = work.userRating
                if (previousUserRating == 0) {
                    // First time rating by this user
                    work.copy(
                        ratingSum = work.ratingSum + stars,
                        ratingCount = work.ratingCount + 1,
                        userRating = stars
                    )
                } else {
                    // Updating rating
                    val diff = stars - previousUserRating
                    work.copy(
                        ratingSum = work.ratingSum + diff,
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
}
