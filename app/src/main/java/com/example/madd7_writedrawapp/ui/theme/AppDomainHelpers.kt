package com.example.madd7_writedrawapp.ui.theme

import kotlin.math.roundToInt
import java.util.Locale

/**
 * Shared validation and normalization helpers for authentication and profile data.
 */
object AuthValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun normalizeDisplayName(displayName: String, fallback: String = "Creator"): String {
        return displayName.trim().ifEmpty { fallback }
    }

    fun normalizeHandle(handle: String, fallback: String = "@user"): String {
        val stripped = handle.trim().trimStart('@').trim()
        if (stripped.isEmpty()) {
            val fb = fallback.trim().trimStart('@').trim()
            return if (fb.isEmpty()) "@user" else "@$fb"
        }
        return "@$stripped"
    }

    fun avatarLetterFor(displayName: String, fallback: String = "C"): String {
        val trimmed = displayName.trim()
        val first = trimmed.firstOrNull { !it.isWhitespace() }
        return first?.uppercase() ?: fallback
    }

    fun validateLogin(email: String, password: String): String? {
        if (email.isBlank() || password.isBlank()) {
            return "Please enter both email and password."
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address."
        }
        return null
    }

    fun validateRegister(
        email: String,
        password: String,
        handle: String,
        displayName: String
    ): String? {
        if (displayName.isBlank()) {
            return "Please enter a display name."
        }
        if (handle.trim().trimStart('@').isBlank()) {
            return "Please enter a handle (e.g. @alex)."
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address."
        }
        if (password.length < 6) {
            return "Password must be at least 6 characters."
        }
        return null
    }

    fun validatePasswordReset(email: String): String? {
        if (email.isBlank()) {
            return "Please enter your email address."
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address."
        }
        return null
    }
}

/**
 * Normalizes legacy 24-hour reminder time values to match UI option labels.
 */
object ReminderTimeNormalizer {
    private val legacyMap = mapOf(
        "08:00" to "08:00 AM",
        "12:30" to "12:30 PM",
        "20:00" to "08:00 PM",
        "21:30" to "09:30 PM"
    )

    val supportedOptions = listOf("08:00 AM", "12:30 PM", "08:00 PM", "09:30 PM")

    fun normalize(time: String): String {
        val trimmed = time.trim()
        if (trimmed.isEmpty()) return "08:00 PM"
        return legacyMap[trimmed] ?: trimmed
    }
}

fun formatDuration24h(minutes: Int): String {
    return when {
        minutes >= 1440 -> "24:00"
        minutes >= 720 -> "12:00"
        else -> String.format(Locale.getDefault(), "%02d:00", minutes / 60)
    }
}

/** Draft duration wins when resuming; otherwise use the prompt, then 12 hours. */
fun resolvePracticeDurationMinutes(
    draftDurationMinutes: Int?,
    promptDurationMinutes: Int?,
    fallbackMinutes: Int = 720
): Int = draftDurationMinutes ?: promptDurationMinutes ?: fallbackMinutes

fun formatPracticeCountdown(remainingSeconds: Int): String {
    val safe = remainingSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

/** Countdown string the writing workspace shows for this practice length. */
fun practiceCountdown(durationMinutes: Int, elapsedSeconds: Int = 0): String {
    val remaining = (durationMinutes * 60 - elapsedSeconds).coerceAtLeast(0)
    return formatPracticeCountdown(remaining)
}

private val legacyPromptMinutes = mapOf(
    "prompt_daily" to 30,
    "prompt_quiet" to 20,
    "prompt_letter" to 15,
    "prompt_window" to 30,
    "prompt_sound" to 10
)

/**
 * Older saved prompts stored 10–30 minute lengths. Those render as 00:00 in the
 * library and no longer match the 12-hour or 24-hour practice clock.
 */
fun migratedPromptDuration(promptId: String, durationMinutes: Int, seedMinutes: Int?): Int {
    if (seedMinutes == null) return durationMinutes
    return if (legacyPromptMinutes[promptId] == durationMinutes) seedMinutes else durationMinutes
}

/**
 * Filtering logic for the Prompt Library screen.
 */
object PromptFilter {
    fun filter(
        prompts: List<Prompt>,
        query: String,
        category: String,
        timeFilter: String,
        levelFilter: String,
        onlySaved: Boolean
    ): List<Prompt> {
        val trimmedQuery = query.trim()
        return prompts.filter { prompt ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                prompt.title.contains(trimmedQuery, ignoreCase = true) ||
                prompt.instructions.contains(trimmedQuery, ignoreCase = true)

            val matchesCategory = category == "All" || prompt.category.equals(category, ignoreCase = true)

            val matchesTime = when (timeFilter) {
                "12:00" -> prompt.durationMinutes == 720
                "24:00" -> prompt.durationMinutes == 1440
                else -> true
            }

            val matchesLevel = when (levelFilter) {
                "Beginner" -> prompt.difficulty.equals("Beginner", ignoreCase = true)
                "Intermediate" -> prompt.difficulty.equals("Intermediate", ignoreCase = true)
                else -> true
            }

            val matchesSaved = !onlySaved || prompt.isSaved

            matchesQuery && matchesCategory && matchesTime && matchesLevel && matchesSaved
        }
    }
}

/**
 * Filtering and sorting logic for the Community Feed screen.
 */
object FeedFilter {
    fun filterAndSort(
        works: List<WorkItem>,
        query: String,
        category: String,
        sortOrder: String = "For you"
    ): List<WorkItem> {
        val trimmedQuery = query.trim()
        val filtered = works.filter { work ->
            val isPublic = work.visibility == "PUBLIC"
            val effectiveCategory = work.promptCategory
                ?: if (work.drawingData != null) "Drawing" else "Writing"
            val matchesCategory = category == "All" || effectiveCategory.equals(category, ignoreCase = true)
            val matchesQuery = trimmedQuery.isEmpty() ||
                work.title.contains(trimmedQuery, ignoreCase = true) ||
                work.body.contains(trimmedQuery, ignoreCase = true) ||
                work.author.contains(trimmedQuery, ignoreCase = true) ||
                (work.promptTitle?.contains(trimmedQuery, ignoreCase = true) == true)

            isPublic && matchesCategory && matchesQuery
        }

        return when (sortOrder) {
            "Top rated" -> filtered.sortedByDescending { it.averageRating }
            else -> filtered
        }
    }
}

enum class StreakDayState { Done, Missed, Streak, Today }

data class StreakDayItem(val dayNumber: String, val state: StreakDayState)

/**
 * Streak milestone and user work statistics calculations.
 */
object StreakCalculator {
    private val milestones = listOf(7, 14, 30, 60, 100)

    fun nextMilestone(streakDays: Int): Int {
        val safeDays = streakDays.coerceAtLeast(0)
        return milestones.firstOrNull { safeDays < it } ?: (((safeDays / 50) + 1) * 50)
    }

    fun milestoneProgress(streakDays: Int): Float {
        val safeDays = streakDays.coerceAtLeast(0)
        val target = nextMilestone(safeDays)
        return if (target > 0) (safeDays.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f
    }

    data class UserStats(
        val totalCompletedWorks: Int,
        val totalPromptsCompleted: Int,
        val totalPublicWorks: Int
    )

    fun statsForUser(works: List<WorkItem>, userHandle: String): UserStats {
        val userWorks = works.filter { it.author == userHandle }
        return UserStats(
            totalCompletedWorks = userWorks.size,
            totalPromptsCompleted = userWorks.count { !it.promptTitle.isNullOrBlank() },
            totalPublicWorks = userWorks.count { it.visibility == "PUBLIC" }
        )
    }

    fun generate30DayHistory(works: List<WorkItem>, userHandle: String, streakDays: Int): List<StreakDayItem> {
        val todayCalendar = java.util.Calendar.getInstance()
        val history = mutableListOf<StreakDayItem>()
        val todayStr = java.text.SimpleDateFormat("MMMM dd", java.util.Locale.getDefault()).format(todayCalendar.time)
        val userWorks = works.filter { it.author == userHandle }
        val hasCompletedToday = userWorks.any { it.timestamp.equals(todayStr, ignoreCase = true) }

        val formatDay = java.text.SimpleDateFormat("dd", java.util.Locale.getDefault())

        for (i in 29 downTo 0) {
            val cal = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DAY_OF_YEAR, -i)
            }
            val dayNumber = formatDay.format(cal.time)
            val dateStr = java.text.SimpleDateFormat("MMMM dd", java.util.Locale.getDefault()).format(cal.time)
            val isToday = (i == 0)

            val state = when {
                isToday -> if (hasCompletedToday || streakDays > 0) StreakDayState.Today else StreakDayState.Missed
                i < streakDays || userWorks.any { it.timestamp.equals(dateStr, ignoreCase = true) } -> StreakDayState.Streak
                else -> StreakDayState.Missed
            }
            history.add(StreakDayItem(dayNumber, state))
        }
        return history
    }
}

/**
 * Attachment MIME type / extension and file size validation.
 */
object AttachmentValidator {
    const val MAX_SIZE_BYTES = 10L * 1024L * 1024L

    private val allowedMimes = setOf("image/jpeg", "image/jpg", "image/png", "application/pdf")
    private val allowedExtensions = setOf("jpg", "jpeg", "png", "pdf")

    fun isSupportedMimeOrExtension(mimeType: String?, fileName: String?): Boolean {
        val mime = mimeType?.trim()?.lowercase().orEmpty()
        if (mime in allowedMimes || mime.contains("image/jpeg") || mime.contains("image/png") || mime.contains("pdf")) {
            return true
        }
        if (mime.isEmpty() || mime == "application/octet-stream") {
            val ext = fileName?.substringAfterLast('.', "")?.trim()?.lowercase().orEmpty()
            return ext in allowedExtensions
        }
        return false
    }

    fun isWithinSizeLimit(sizeBytes: Long, maxBytes: Long = MAX_SIZE_BYTES): Boolean {
        return sizeBytes in 0L..maxBytes
    }
}

/**
 * Pure-Kotlin representation and compact serializer for canvas vector strokes.
 * Points are stored in normalized [0..1] canvas coordinates so strokes scale across
 * preview cards, read views, and workspaces.
 */
data class SerializedStroke(
    val points: List<Pair<Float, Float>>,
    val colorArgb: Long,
    val strokeWidth: Float,
    val isEraser: Boolean = false
)

object DrawingSerializer {
    private const val PREFIX = "DRAW_V1"

    fun serialize(strokes: List<SerializedStroke>): String {
        if (strokes.isEmpty()) return ""
        val encodedStrokes = strokes.joinToString("|") { stroke ->
            val pts = stroke.points.joinToString(";") { (x, y) ->
                "${formatFloat(x)},${formatFloat(y)}"
            }
            "${stroke.colorArgb};${formatFloat(stroke.strokeWidth)};${if (stroke.isEraser) 1 else 0};$pts"
        }
        return "$PREFIX|$encodedStrokes"
    }

    fun deserialize(data: String?): List<SerializedStroke> {
        if (data.isNullOrBlank() || !data.startsWith("$PREFIX|")) return emptyList()
        val payload = data.removePrefix("$PREFIX|")
        if (payload.isBlank()) return emptyList()
        return payload.split("|").mapNotNull { token ->
            val parts = token.split(";")
            if (parts.size < 4) return@mapNotNull null
            val colorArgb = parts[0].toLongOrNull() ?: return@mapNotNull null
            val strokeWidth = parts[1].toFloatOrNull() ?: return@mapNotNull null
            val isEraser = parts[2] == "1"
            val points = parts.drop(3).mapNotNull { pt ->
                val coords = pt.split(",")
                if (coords.size != 2) return@mapNotNull null
                val x = coords[0].toFloatOrNull() ?: return@mapNotNull null
                val y = coords[1].toFloatOrNull() ?: return@mapNotNull null
                x to y
            }
            if (points.isEmpty()) null
            else SerializedStroke(points = points, colorArgb = colorArgb, strokeWidth = strokeWidth, isEraser = isEraser)
        }
    }

    private fun formatFloat(v: Float): String {
        val scaled = (v * 10000f).roundToInt() / 10000f
        return scaled.toString()
    }
}
