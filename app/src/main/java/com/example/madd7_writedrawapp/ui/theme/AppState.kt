package com.example.madd7_writedrawapp.ui.theme

data class UserPreferences(
    val onboardingCompleted: Boolean = true,
    val interests: List<String> = listOf("Writing", "Drawing"),
    val dailyGoalMinutes: Int = 30,
    val reminderEnabled: Boolean = true,
    val reminderTime: String = "08:00 PM",
    val defaultVisibility: String = "PRIVATE", // "PRIVATE" or "PUBLIC"
    val highContrast: Boolean = false,
    val reducedMotion: Boolean = false
)

data class Prompt(
    val id: String,
    val title: String,
    val category: String, // "Writing" or "Drawing"
    val durationMinutes: Int,
    val difficulty: String, // "Beginner", "Intermediate", "Advanced"
    val instructions: String,
    val isSaved: Boolean = false,
    val activeEntriesCount: Int = 0,
    val coverResId: Int = com.example.madd7_writedrawapp.R.drawable.cover_feeling
)

data class WorkItem(
    val id: String,
    val author: String,
    val authorAvatarLetter: String = "J",
    val title: String,
    val body: String,
    val drawingData: String? = null,
    val imageResId: Int? = null,
    val promptTitle: String? = null,
    val promptCategory: String? = null,
    val timestamp: String,
    val visibility: String, // "PRIVATE" or "PUBLIC"
    val ratingSum: Int = 0,
    val ratingCount: Int = 0,
    val userRating: Int = 0, // 0 = not rated by current user
    val attachments: List<String> = emptyList()
) {
    val averageRating: Float
        get() = if (ratingCount > 0) ratingSum.toFloat() / ratingCount else 0f

    val ratingDisplay: String
        get() = if (ratingCount > 0) String.format("%.1f ★", averageRating) else "Not rated"
}

data class DraftItem(
    val id: String,
    val promptTitle: String = Sample.DAILY_PROMPT,
    val promptCategory: String = "Writing",
    val title: String = "",
    val description: String = "",
    val body: String = "",
    val drawingData: String? = null,
    val attachments: List<String> = emptyList(),
    val durationMinutes: Int = 30,
    val elapsedSeconds: Int = 0,
    val updatedAt: String = "Just now"
)

data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val type: String, // "STREAK", "FEED", "PROMPT", "SYSTEM"
    val isRead: Boolean = false,
    val targetScreen: String? = null,
    val targetId: String? = null
)

sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    object ForgotPassword : Screen()
    object Home : Screen()
    object Prompts : Screen()
    object Feed : Screen()
    object Streak : Screen()
    object WelcomeSetup : Screen()
    data class PromptDetail(val promptId: String) : Screen()
    data class WriteWorkspace(val draftId: String? = null, val initialPrompt: String? = null) : Screen()
    data class DrawWorkspace(val draftId: String? = null, val initialPrompt: String? = null) : Screen()
    data class MyStudio(val initialTab: Int = 0) : Screen() // 0=Drafts, 1=Vault, 2=Published
    object Notifications : Screen()
    object Settings : Screen()
    data class WorkDetail(val workId: String) : Screen()
}
