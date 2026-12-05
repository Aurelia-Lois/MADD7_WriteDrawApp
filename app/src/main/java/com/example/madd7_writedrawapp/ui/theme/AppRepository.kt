package com.example.madd7_writedrawapp.ui.theme

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

interface WriteDrawRepository {
    fun loadPreferences(): UserPreferences
    fun savePreferences(prefsObj: UserPreferences)
    fun loadPrompts(): List<Prompt>
    fun savePrompts(list: List<Prompt>)
    fun loadWorks(): List<WorkItem>
    fun saveWorks(list: List<WorkItem>)
    fun loadDrafts(): List<DraftItem>
    fun saveDrafts(list: List<DraftItem>)
    fun loadNotifications(): List<NotificationItem>
    fun saveNotifications(list: List<NotificationItem>)
    fun getSavedUser(): User?
    fun isLoggedIn(): Boolean
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult
    suspend fun signInWithGoogle(idToken: String): AuthResult
    suspend fun sendPasswordResetEmail(email: String): AuthResult
    fun logout()
    suspend fun updateUserProfile(user: User): Boolean
}

class AppRepository(context: Context) : WriteDrawRepository {
    private val prefs: SharedPreferences = context.getSharedPreferences("writedraw_prefs", Context.MODE_PRIVATE)
    val sessionManager = SessionManager(context)
    val authApiService: AuthApiService = try {
        FirebaseAuthApiService(sessionManager)
    } catch (e: Throwable) {
        UnavailableAuthApiService("Authentication service is not initialized.")
    }

    companion object {
        const val KEY_PREFS = "user_preferences"
        const val KEY_PROMPTS = "prompts_list"
        const val KEY_WORKS = "works_list"
        const val KEY_DRAFTS = "drafts_list"
        const val KEY_NOTIFS = "notifications_list"
    }

    // Default Initial Data
    private val initialPrompts = listOf(
        Prompt(
            id = "prompt_daily",
            title = Sample.DAILY_PROMPT,
            category = "Writing",
            durationMinutes = listOf(720, 1440).random(),
            difficulty = "Beginner",
            instructions = "Take a moment to sit quietly. Think of a subtle emotion or place that feels familiar yet distant. Write freely without editing yourself.",
            isSaved = false,
            activeEntriesCount = 123,
            coverResId = com.example.madd7_writedrawapp.R.drawable.cover_feeling
        ),
        Prompt(
            id = "prompt_quiet",
            title = "Draw the quiet in an ordinary object",
            category = "Drawing",
            durationMinutes = listOf(720, 1440).random(),
            difficulty = "Beginner",
            instructions = "Look around your space and choose an everyday item. Focus on negative space and light shadows rather than fine outlines.",
            isSaved = true,
            activeEntriesCount = 84,
            coverResId = com.example.madd7_writedrawapp.R.drawable.cover_quiet
        ),
        Prompt(
            id = "prompt_letter",
            title = "A letter to your future self",
            category = "Writing",
            durationMinutes = listOf(720, 1440).random(),
            difficulty = "Intermediate",
            instructions = "Address yourself 5 years from now. What hopes, fears, or gentle reminders do you want them to hold onto?",
            isSaved = false,
            activeEntriesCount = 42,
            coverResId = com.example.madd7_writedrawapp.R.drawable.cover_letter
        ),
        Prompt(
            id = "prompt_window",
            title = "Capture the light coming through a window",
            category = "Drawing",
            durationMinutes = listOf(720, 1440).random(),
            difficulty = "Beginner",
            instructions = "Notice how natural light falls on a surface near a window. Draw the contrast between warm light and soft shadows.",
            isSaved = false,
            activeEntriesCount = 95,
            coverResId = com.example.madd7_writedrawapp.R.drawable.cover_window
        ),
        Prompt(
            id = "prompt_sound",
            title = "Describe a sound from your childhood",
            category = "Writing",
            durationMinutes = listOf(720, 1440).random(),
            difficulty = "Beginner",
            instructions = "Focus on sensory details—rain on a tin roof, crickets on a summer evening, or distant footsteps.",
            isSaved = true,
            activeEntriesCount = 67,
            coverResId = com.example.madd7_writedrawapp.R.drawable.cover_childhood
        )
    )

    private val initialWorks = listOf(
        WorkItem(
            id = "work_maya",
            author = "@maya",
            authorAvatarLetter = "M",
            title = Sample.maya.title,
            body = Sample.maya.body,
            promptTitle = Sample.DAILY_PROMPT,
            promptCategory = "Writing",
            timestamp = "October 14",
            visibility = "PUBLIC",
            ratingSum = 43,
            ratingCount = 10,
            userRating = 0
        ),
        WorkItem(
            id = "work_ari",
            author = "@ari",
            authorAvatarLetter = "A",
            title = Sample.ari.title,
            body = "A sketch exploring shadows on a porcelain coffee mug.",
            drawingData = "SAMPLE_ART_ARI",
            imageResId = com.example.madd7_writedrawapp.R.drawable.work_ari_cover,
            promptTitle = "Draw the quiet in an ordinary object",
            promptCategory = "Drawing",
            timestamp = "October 15",
            visibility = "PUBLIC",
            ratingSum = 47,
            ratingCount = 10,
            userRating = 0
        )
    )

    private val initialNotifications = listOf(
        NotificationItem(
            id = "notif_1",
            title = "7-Day Streak Achieved!",
            subtitle = "You're showing up for yourself. Keep going!",
            timestamp = "2h ago",
            type = "STREAK",
            isRead = false,
            targetScreen = "STREAK"
        ),
        NotificationItem(
            id = "notif_2",
            title = "Maya shared a new piece",
            subtitle = "Things I Never Said inspired by daily prompt.",
            timestamp = "1d ago",
            type = "FEED",
            isRead = false,
            targetScreen = "WORK",
            targetId = "work_maya"
        ),
        NotificationItem(
            id = "notif_3",
            title = "New Daily Prompt Available",
            subtitle = "Write about a feeling you long for yet already experience",
            timestamp = "2d ago",
            type = "PROMPT",
            isRead = true,
            targetScreen = "PROMPT",
            targetId = "prompt_daily"
        )
    )

    private val initialDrafts = listOf(
        DraftItem(
            id = "draft_sample_1",
            promptTitle = "Draw the quiet in an ordinary object",
            promptCategory = "Drawing",
            title = "Morning Coffee Sketch",
            description = "Quick observational drawing of my favorite mug.",
            body = "",
            drawingData = null,
            durationMinutes = 20,
            elapsedSeconds = 180,
            updatedAt = "Today, 09:30 AM"
        )
    )

    // Load Preferences
    override fun loadPreferences(): UserPreferences {
        val jsonStr = prefs.getString(KEY_PREFS, null) ?: return UserPreferences()
        return try {
            val obj = JSONObject(jsonStr)
            val interestsArray = obj.optJSONArray("interests")
            val interestsList = mutableListOf<String>()
            if (interestsArray != null) {
                for (i in 0 until interestsArray.length()) {
                    interestsList.add(interestsArray.getString(i))
                }
            } else {
                interestsList.addAll(listOf("Writing", "Drawing"))
            }
            UserPreferences(
                onboardingCompleted = obj.optBoolean("onboardingCompleted", true),
                interests = interestsList,
                dailyGoalMinutes = obj.optInt("dailyGoalMinutes", 30),
                reminderEnabled = obj.optBoolean("reminderEnabled", true),
                reminderTime = ReminderTimeNormalizer.normalize(obj.optString("reminderTime", "08:00 PM")),
                defaultVisibility = obj.optString("defaultVisibility", "PRIVATE"),
                highContrast = obj.optBoolean("highContrast", false),
                reducedMotion = obj.optBoolean("reducedMotion", false)
            )
        } catch (e: Exception) {
            UserPreferences()
        }
    }

    override fun savePreferences(prefsObj: UserPreferences) {
        val obj = JSONObject().apply {
            put("onboardingCompleted", prefsObj.onboardingCompleted)
            put("interests", JSONArray(prefsObj.interests))
            put("dailyGoalMinutes", prefsObj.dailyGoalMinutes)
            put("reminderEnabled", prefsObj.reminderEnabled)
            put("reminderTime", ReminderTimeNormalizer.normalize(prefsObj.reminderTime))
            put("defaultVisibility", prefsObj.defaultVisibility)
            put("highContrast", prefsObj.highContrast)
            put("reducedMotion", prefsObj.reducedMotion)
        }
        prefs.edit().putString(KEY_PREFS, obj.toString()).apply()
    }

    private fun coverForPromptId(id: String): Int {
        return when (id) {
            "prompt_daily" -> com.example.madd7_writedrawapp.R.drawable.cover_feeling
            "prompt_quiet" -> com.example.madd7_writedrawapp.R.drawable.cover_quiet
            "prompt_letter" -> com.example.madd7_writedrawapp.R.drawable.cover_letter
            "prompt_window" -> com.example.madd7_writedrawapp.R.drawable.cover_window
            "prompt_sound" -> com.example.madd7_writedrawapp.R.drawable.cover_childhood
            else -> com.example.madd7_writedrawapp.R.drawable.cover_feeling
        }
    }

    // Load Prompts
    override fun loadPrompts(): List<Prompt> {
        val jsonStr = prefs.getString(KEY_PROMPTS, null) ?: return initialPrompts
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<Prompt>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                list.add(
                    Prompt(
                        id = id,
                        title = obj.getString("title"),
                        category = obj.getString("category"),
                        durationMinutes = obj.getInt("durationMinutes"),
                        difficulty = obj.getString("difficulty"),
                        instructions = obj.optString("instructions", ""),
                        isSaved = obj.optBoolean("isSaved", false),
                        activeEntriesCount = obj.optInt("activeEntriesCount", 0),
                        coverResId = coverForPromptId(id)
                    )
                )
            }
            list
        } catch (e: Exception) {
            initialPrompts
        }
    }

    override fun savePrompts(list: List<Prompt>) {
        val arr = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("category", item.category)
                put("durationMinutes", item.durationMinutes)
                put("difficulty", item.difficulty)
                put("instructions", item.instructions)
                put("isSaved", item.isSaved)
                put("activeEntriesCount", item.activeEntriesCount)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_PROMPTS, arr.toString()).apply()
    }

    // Load Works
    override fun loadWorks(): List<WorkItem> {
        val jsonStr = prefs.getString(KEY_WORKS, null) ?: return initialWorks
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<WorkItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val attachArr = obj.optJSONArray("attachments")
                val attachList = mutableListOf<String>()
                if (attachArr != null) {
                    for (j in 0 until attachArr.length()) attachList.add(attachArr.getString(j))
                }
                val id = obj.getString("id")
                list.add(
                    WorkItem(
                        id = id,
                        author = obj.getString("author"),
                        authorAvatarLetter = obj.optString("authorAvatarLetter", "J"),
                        title = obj.getString("title"),
                        body = obj.getString("body"),
                        drawingData = if (obj.has("drawingData") && !obj.isNull("drawingData")) obj.getString("drawingData") else null,
                        imageResId = if (id == "work_ari") com.example.madd7_writedrawapp.R.drawable.work_ari_cover else null,
                        promptTitle = if (obj.has("promptTitle") && !obj.isNull("promptTitle")) obj.getString("promptTitle") else null,
                        promptCategory = if (obj.has("promptCategory") && !obj.isNull("promptCategory")) obj.getString("promptCategory") else null,
                        timestamp = obj.getString("timestamp"),
                        visibility = obj.getString("visibility"),
                        ratingSum = obj.optInt("ratingSum", 0),
                        ratingCount = obj.optInt("ratingCount", 0),
                        userRating = obj.optInt("userRating", 0),
                        attachments = attachList
                    )
                )
            }
            list
        } catch (e: Exception) {
            initialWorks
        }
    }

    override fun saveWorks(list: List<WorkItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("author", item.author)
                put("authorAvatarLetter", item.authorAvatarLetter)
                put("title", item.title)
                put("body", item.body)
                put("drawingData", item.drawingData)
                put("promptTitle", item.promptTitle)
                put("promptCategory", item.promptCategory)
                put("timestamp", item.timestamp)
                put("visibility", item.visibility)
                put("ratingSum", item.ratingSum)
                put("ratingCount", item.ratingCount)
                put("userRating", item.userRating)
                put("attachments", JSONArray(item.attachments))
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_WORKS, arr.toString()).apply()
    }

    // Load Drafts
    override fun loadDrafts(): List<DraftItem> {
        val jsonStr = prefs.getString(KEY_DRAFTS, null) ?: return initialDrafts
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<DraftItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val attachArr = obj.optJSONArray("attachments")
                val attachList = mutableListOf<String>()
                if (attachArr != null) {
                    for (j in 0 until attachArr.length()) attachList.add(attachArr.getString(j))
                }
                list.add(
                    DraftItem(
                        id = obj.getString("id"),
                        promptTitle = obj.optString("promptTitle", Sample.DAILY_PROMPT),
                        promptCategory = obj.optString("promptCategory", "Writing"),
                        title = obj.optString("title", ""),
                        description = obj.optString("description", ""),
                        body = obj.optString("body", ""),
                        drawingData = if (obj.has("drawingData") && !obj.isNull("drawingData")) obj.getString("drawingData") else null,
                        attachments = attachList,
                        durationMinutes = obj.optInt("durationMinutes", 30),
                        elapsedSeconds = obj.optInt("elapsedSeconds", 0),
                        updatedAt = obj.optString("updatedAt", "Just now")
                    )
                )
            }
            list
        } catch (e: Exception) {
            initialDrafts
        }
    }

    override fun saveDrafts(list: List<DraftItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("promptTitle", item.promptTitle)
                put("promptCategory", item.promptCategory)
                put("title", item.title)
                put("description", item.description)
                put("body", item.body)
                put("drawingData", item.drawingData)
                put("attachments", JSONArray(item.attachments))
                put("durationMinutes", item.durationMinutes)
                put("elapsedSeconds", item.elapsedSeconds)
                put("updatedAt", item.updatedAt)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_DRAFTS, arr.toString()).apply()
    }

    // Load Notifications
    override fun loadNotifications(): List<NotificationItem> {
        val jsonStr = prefs.getString(KEY_NOTIFS, null) ?: return initialNotifications
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<NotificationItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    NotificationItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        subtitle = obj.getString("subtitle"),
                        timestamp = obj.getString("timestamp"),
                        type = obj.getString("type"),
                        isRead = obj.optBoolean("isRead", false),
                        targetScreen = if (obj.has("targetScreen") && !obj.isNull("targetScreen")) obj.getString("targetScreen") else null,
                        targetId = if (obj.has("targetId") && !obj.isNull("targetId")) obj.getString("targetId") else null
                    )
                )
            }
            list
        } catch (e: Exception) {
            initialNotifications
        }
    }

    override fun saveNotifications(list: List<NotificationItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("subtitle", item.subtitle)
                put("timestamp", item.timestamp)
                put("type", item.type)
                put("isRead", item.isRead)
                if (item.targetScreen != null) put("targetScreen", item.targetScreen)
                if (item.targetId != null) put("targetId", item.targetId)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_NOTIFS, arr.toString()).apply()
    }

    // Auth & Session
    override fun getSavedUser(): User? = sessionManager.getSavedUser()
    override fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    override suspend fun login(email: String, password: String): AuthResult =
        authApiService.login(email, password)

    override suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult =
        authApiService.register(email, password, handle, displayName)

    override suspend fun signInWithGoogle(idToken: String): AuthResult =
        authApiService.signInWithGoogle(idToken)

    override suspend fun sendPasswordResetEmail(email: String): AuthResult =
        authApiService.sendPasswordResetEmail(email)

    override fun logout() {
        authApiService.logout()
        sessionManager.clearSession()
    }

    override suspend fun updateUserProfile(user: User): Boolean =
        authApiService.updateUserProfile(user)
}
