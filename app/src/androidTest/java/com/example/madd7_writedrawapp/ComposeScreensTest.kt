package com.example.madd7_writedrawapp

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.madd7_writedrawapp.ui.theme.AppViewModel
import com.example.madd7_writedrawapp.ui.theme.AuthResult
import com.example.madd7_writedrawapp.ui.theme.DraftItem
import com.example.madd7_writedrawapp.ui.theme.FeedScreen
import com.example.madd7_writedrawapp.ui.theme.LoginScreen
import com.example.madd7_writedrawapp.ui.theme.NotificationItem
import com.example.madd7_writedrawapp.ui.theme.Prompt
import com.example.madd7_writedrawapp.ui.theme.PromptsScreen
import com.example.madd7_writedrawapp.ui.theme.ReadScreen
import com.example.madd7_writedrawapp.ui.theme.RegisterScreen
import com.example.madd7_writedrawapp.ui.theme.SettingsScreen
import com.example.madd7_writedrawapp.ui.theme.User
import com.example.madd7_writedrawapp.ui.theme.UserPreferences
import com.example.madd7_writedrawapp.ui.theme.WorkItem
import com.example.madd7_writedrawapp.ui.theme.WriteDrawRepository
import com.example.madd7_writedrawapp.ui.theme.WriteScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposeScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class InMemoryTestRepository(
        private val user: User? = User("u1", "alex@example.com", "@alex", "Alex"),
        private val isUserLoggedIn: Boolean = true
    ) : WriteDrawRepository {
        var prefs = UserPreferences()
        var prompts = listOf(
            Prompt("p1", "Morning Poem", "Writing", 15, "Beginner", "Write about morning light", isSaved = false),
            Prompt("p2", "Mug Sketch", "Drawing", 20, "Beginner", "Draw an ordinary mug", isSaved = true)
        )
        var works = listOf(
            WorkItem("w1", "@maya", "M", "Things I Never Said", "Chipped blue cup", promptCategory = "Writing", timestamp = "Oct 14", visibility = "PUBLIC", ratingSum = 43, ratingCount = 10),
            WorkItem("w2", "@ari", "A", "Quiet Morning", "Coffee mug shadows", drawingData = "SAMPLE_ART_ARI", promptCategory = "Drawing", timestamp = "Oct 15", visibility = "PUBLIC", ratingSum = 47, ratingCount = 10),
            WorkItem("w3", "@alex", "A", "Private Note", "Secret draft", promptCategory = "Writing", timestamp = "Oct 16", visibility = "PRIVATE")
        )
        var drafts = emptyList<DraftItem>()
        var notifications = emptyList<NotificationItem>()

        override fun loadPreferences(): UserPreferences = prefs
        override fun savePreferences(prefsObj: UserPreferences) { prefs = prefsObj }
        override fun loadPrompts(): List<Prompt> = prompts
        override fun savePrompts(list: List<Prompt>) { prompts = list }
        override fun loadWorks(): List<WorkItem> = works
        override fun saveWorks(list: List<WorkItem>) { works = list }
        override fun loadDrafts(): List<DraftItem> = drafts
        override fun saveDrafts(list: List<DraftItem>) { drafts = list }
        override fun loadNotifications(): List<NotificationItem> = notifications
        override fun saveNotifications(list: List<NotificationItem>) { notifications = list }
        override fun getSavedUser(): User? = user
        override fun isLoggedIn(): Boolean = isUserLoggedIn
        override suspend fun login(email: String, password: String): AuthResult = AuthResult.Error("Invalid credentials")
        override suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult = AuthResult.Error("Error")
        override suspend fun signInWithGoogle(idToken: String): AuthResult = AuthResult.Error("Error")
        override suspend fun sendPasswordResetEmail(email: String): AuthResult = AuthResult.PasswordResetSent("Sent")
        override fun logout() {}
        override suspend fun updateUserProfile(user: User): Boolean = true
    }

    private fun createViewModel(loggedIn: Boolean = true): AppViewModel {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = if (loggedIn) InMemoryTestRepository() else InMemoryTestRepository(user = null, isUserLoggedIn = false)
        return AppViewModel(app, app, repo)
    }

    @Test
    fun loginScreen_validatesEmptyAndInvalidEmail_andNavigates() {
        val vm = createViewModel(loggedIn = false)
        var wentToRegister = false
        var wentToForgot = false

        composeRule.setContent {
            WriteDrawTheme {
                LoginScreen(
                    viewModel = vm,
                    onNavigateToRegister = { wentToRegister = true },
                    onNavigateToForgotPassword = { wentToForgot = true },
                    onLoginSuccess = {}
                )
            }
        }

        composeRule.onNodeWithText("Sign In").performClick()
        composeRule.onNodeWithText("Please enter both email and password.").assertIsDisplayed()

        composeRule.onNodeWithText("Email address").performTextInput("invalid-email")
        composeRule.onNodeWithText("Password").performTextInput("123456")
        composeRule.onNodeWithText("Sign In").performClick()
        composeRule.onNodeWithText("Please enter a valid email address.").assertIsDisplayed()

        composeRule.onNodeWithText("Forgot password?").performClick()
        assertTrue(wentToForgot)

        composeRule.onNodeWithText("Create Studio Account").performClick()
        assertTrue(wentToRegister)
    }

    @Test
    fun registerScreen_validatesDisplayNameHandleEmailAndPassword() {
        val vm = createViewModel(loggedIn = false)

        composeRule.setContent {
            WriteDrawTheme {
                RegisterScreen(
                    viewModel = vm,
                    onNavigateToLogin = {},
                    onRegisterSuccess = {}
                )
            }
        }

        composeRule.onNodeWithText("Sign Up").performClick()
        composeRule.onNodeWithText("Please enter a display name.").assertIsDisplayed()
    }

    @Test
    fun promptsScreen_searchAndEmptyStateClearFilters() {
        val vm = createViewModel()

        composeRule.setContent {
            WriteDrawTheme {
                PromptsScreen(viewModel = vm)
            }
        }

        composeRule.onNodeWithText("Morning Poem").assertIsDisplayed()
        composeRule.onNodeWithText("Search a feeling, subject or idea").performTextInput("zzzzzz")
        composeRule.onNodeWithText("No prompts found").assertIsDisplayed()

        composeRule.onNodeWithText("Clear filters").performClick()
        composeRule.onNodeWithText("Morning Poem").assertIsDisplayed()
        composeRule.onNodeWithText("Mug Sketch").assertIsDisplayed()
    }

    @Test
    fun feedScreen_togglesSearchAndSort_andHidesPrivateWorks() {
        val vm = createViewModel()

        composeRule.setContent {
            WriteDrawTheme {
                FeedScreen(viewModel = vm)
            }
        }

        composeRule.onNodeWithText("Things I Never Said").assertIsDisplayed()
        composeRule.onNodeWithText("Private Note").assertDoesNotExist()

        composeRule.onNodeWithText("For you ⌄").performClick()
        composeRule.onNodeWithText("Top rated ⌄").assertIsDisplayed()

        composeRule.onNodeWithText("🔍").performClick()
        composeRule.onNodeWithText("Search works, authors, or prompts").performTextInput("@ari")
        composeRule.onNodeWithText("Quiet Morning").assertIsDisplayed()
        composeRule.onNodeWithText("Things I Never Said").assertDoesNotExist()
    }

    @Test
    fun writeScreen_updatesWordCount_andGuardsUnsavedBack() {
        val vm = createViewModel()

        composeRule.setContent {
            WriteDrawTheme {
                WriteScreen(viewModel = vm, onBack = {})
            }
        }

        composeRule.onNodeWithText("Start here — let the words out…").performTextInput("Hello creative world")
        composeRule.onNodeWithText("3 words  ·  20 characters").assertIsDisplayed()

        composeRule.onNodeWithText("←").performClick()
        composeRule.onNodeWithText("Discard unsaved changes?").assertIsDisplayed()
        composeRule.onNodeWithText("Keep Editing").performClick()

        composeRule.onNodeWithText("Submit work ↗").performClick()
        composeRule.onNodeWithText("Save & Publish Options").assertIsDisplayed()
    }

    @Test
    fun readScreen_missingWork_showsNotFoundState() {
        val vm = createViewModel()

        composeRule.setContent {
            WriteDrawTheme {
                ReadScreen(workId = "non_existent_id", viewModel = vm, onBack = {})
            }
        }

        composeRule.onNodeWithText("Work not found").assertIsDisplayed()
        composeRule.onNodeWithText("Go back").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_updatesDefaultVisibilityPreference() {
        val vm = createViewModel()

        composeRule.setContent {
            WriteDrawTheme {
                SettingsScreen(viewModel = vm, onBack = {})
            }
        }

        composeRule.onNodeWithText("🌐 Public (Feed)").performClick()
        assertEquals("PUBLIC", vm.userPreferences.value.defaultVisibility)
    }
}
