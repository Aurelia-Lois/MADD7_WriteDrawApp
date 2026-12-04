package com.example.madd7_writedrawapp

import android.app.Application
import com.example.madd7_writedrawapp.ui.theme.AppViewModel
import com.example.madd7_writedrawapp.ui.theme.AuthResult
import com.example.madd7_writedrawapp.ui.theme.AuthState
import com.example.madd7_writedrawapp.ui.theme.AuthToken
import com.example.madd7_writedrawapp.ui.theme.DraftItem
import com.example.madd7_writedrawapp.ui.theme.NotificationItem
import com.example.madd7_writedrawapp.ui.theme.Prompt
import com.example.madd7_writedrawapp.ui.theme.Screen
import com.example.madd7_writedrawapp.ui.theme.User
import com.example.madd7_writedrawapp.ui.theme.UserPreferences
import com.example.madd7_writedrawapp.ui.theme.WorkItem
import com.example.madd7_writedrawapp.ui.theme.WriteDrawRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeWriteDrawRepository(
        var currentSavedUser: User? = null,
        var loggedIn: Boolean = false
    ) : WriteDrawRepository {
        var storedPrefs = UserPreferences()
        var storedPrompts = mutableListOf(
            Prompt("p1", "Prompt 1", "Writing", 15, "Beginner", "Instructions", isSaved = false),
            Prompt("p2", "Prompt 2", "Drawing", 20, "Beginner", "Instructions", isSaved = true)
        )
        var storedWorks = mutableListOf(
            WorkItem("w1", "@maya", "M", "Title 1", "Body 1", timestamp = "Oct 1", visibility = "PUBLIC", ratingSum = 40, ratingCount = 10)
        )
        var storedDrafts = mutableListOf(
            DraftItem("d1", title = "Draft 1", body = "Hello")
        )
        var storedNotifications = mutableListOf(
            NotificationItem("n1", "N1", "Sub1", "1h", "STREAK", isRead = false, targetScreen = "STREAK"),
            NotificationItem("n2", "N2", "Sub2", "2h", "FEED", isRead = false, targetScreen = "WORK", targetId = "w1")
        )
        var logoutCalled = false
        var nextLoginResult: AuthResult = AuthResult.Error("Invalid credentials")
        var nextRegisterResult: AuthResult = AuthResult.Error("Registration failed")
        var nextGoogleResult: AuthResult = AuthResult.Error("Google failed")
        var nextResetResult: AuthResult = AuthResult.PasswordResetSent("Reset email sent")

        override fun loadPreferences(): UserPreferences = storedPrefs
        override fun savePreferences(prefsObj: UserPreferences) { storedPrefs = prefsObj }
        override fun loadPrompts(): List<Prompt> = storedPrompts.toList()
        override fun savePrompts(list: List<Prompt>) { storedPrompts = list.toMutableList() }
        override fun loadWorks(): List<WorkItem> = storedWorks.toList()
        override fun saveWorks(list: List<WorkItem>) { storedWorks = list.toMutableList() }
        override fun loadDrafts(): List<DraftItem> = storedDrafts.toList()
        override fun saveDrafts(list: List<DraftItem>) { storedDrafts = list.toMutableList() }
        override fun loadNotifications(): List<NotificationItem> = storedNotifications.toList()
        override fun saveNotifications(list: List<NotificationItem>) { storedNotifications = list.toMutableList() }
        override fun getSavedUser(): User? = currentSavedUser
        override fun isLoggedIn(): Boolean = loggedIn

        override suspend fun login(email: String, password: String): AuthResult = nextLoginResult
        override suspend fun register(email: String, password: String, handle: String, displayName: String): AuthResult = nextRegisterResult
        override suspend fun signInWithGoogle(idToken: String): AuthResult = nextGoogleResult
        override suspend fun sendPasswordResetEmail(email: String): AuthResult = nextResetResult
        override fun logout() {
            logoutCalled = true
            currentSavedUser = null
            loggedIn = false
        }
        override suspend fun updateUserProfile(user: User): Boolean {
            currentSavedUser = user
            return true
        }
    }

    @Test
    fun initialNavigation_loggedOutStartsOnLogin_loggedInStartsOnHome() {
        val loggedOutVm = AppViewModel(Application(), repository = FakeWriteDrawRepository(currentSavedUser = null, loggedIn = false))
        assertEquals(listOf(Screen.Login), loggedOutVm.navStack.value)
        assertTrue(loggedOutVm.authState.value is AuthState.LoggedOut)
        assertNull(loggedOutVm.currentUser.value)

        val user = User("u1", "alex@example.com", "@alex", "Alex")
        val loggedInVm = AppViewModel(Application(), repository = FakeWriteDrawRepository(currentSavedUser = user, loggedIn = true))
        assertEquals(listOf(Screen.Home), loggedInVm.navStack.value)
        assertEquals(AuthState.LoggedIn(user), loggedInVm.authState.value)
        assertEquals(user, loggedInVm.currentUser.value)
    }

    @Test
    fun authenticationFlows_loginRegisterGoogleResetErrorAndLogout() {
        val repo = FakeWriteDrawRepository()
        val vm = AppViewModel(Application(), repository = repo)
        val user = User("u1", "alex@example.com", "@alex", "Alex", streakCount = 5)
        val token = AuthToken("access", "refresh")

        // Login error -> clearAuthError -> Login success
        vm.login("alex@example.com", "wrong")
        assertTrue(vm.authState.value is AuthState.Error)
        vm.clearAuthError()
        assertTrue(vm.authState.value is AuthState.LoggedOut)

        repo.nextLoginResult = AuthResult.Success(user, token)
        var loginCallbackInvoked = false
        vm.login("alex@example.com", "secret123") { loginCallbackInvoked = true }
        assertTrue(loginCallbackInvoked)
        assertEquals(user, vm.currentUser.value)
        assertEquals(AuthState.LoggedIn(user), vm.authState.value)

        // Logout clears user, auth state, and resets navStack to Login
        vm.navigateTo(Screen.Settings)
        vm.logout()
        assertTrue(repo.logoutCalled)
        assertNull(vm.currentUser.value)
        assertTrue(vm.authState.value is AuthState.LoggedOut)
        assertEquals(listOf(Screen.Login), vm.navStack.value)

        // Register success
        repo.nextRegisterResult = AuthResult.Success(user, token)
        var regCallback = false
        vm.register("alex@example.com", "secret123", "@alex", "Alex") { regCallback = true }
        assertTrue(regCallback)
        assertEquals(user, vm.currentUser.value)

        // Google sign in error & success
        vm.logout()
        vm.setAuthError("Google failed")
        assertEquals(AuthState.Error("Google failed"), vm.authState.value)
        repo.nextGoogleResult = AuthResult.Success(user, token)
        vm.signInWithGoogle("valid_id_token")
        assertEquals(AuthState.LoggedIn(user), vm.authState.value)

        // Password reset
        vm.logout()
        var resetOk = false
        var resetMsg = ""
        vm.sendPasswordResetEmail("alex@example.com") { ok, msg ->
            resetOk = ok
            resetMsg = msg
        }
        assertTrue(resetOk)
        assertEquals("Reset email sent", resetMsg)
        assertTrue(vm.authState.value is AuthState.LoggedOut)
    }

    @Test
    fun updateProfile_normalizesHandleAndPreventsBlankCorruption() {
        val user = User("u1", "alex@example.com", "@alex", "Alex", avatarLetter = "A")
        val repo = FakeWriteDrawRepository(currentSavedUser = user, loggedIn = true)
        val vm = AppViewModel(Application(), repository = repo)

        vm.updateProfile("  Maya Lin  ", "mayalin")
        assertEquals("Maya Lin", vm.currentUser.value?.displayName)
        assertEquals("@mayalin", vm.currentUser.value?.handle)
        assertEquals("M", vm.currentUser.value?.avatarLetter)

        // Blank / whitespace inputs fall back safely instead of producing "@" or " "
        vm.updateProfile("   ", "@")
        assertEquals("Maya Lin", vm.currentUser.value?.displayName)
        assertEquals("@mayalin", vm.currentUser.value?.handle)
        assertEquals("M", vm.currentUser.value?.avatarLetter)
    }

    @Test
    fun navigationStack_pushPopReplaceAndTabs() {
        val user = User("u1", "a@b.com", "@a", "A")
        val vm = AppViewModel(Application(), repository = FakeWriteDrawRepository(currentSavedUser = user, loggedIn = true))

        assertFalse(vm.popBack())
        vm.navigateTo(Screen.Prompts)
        vm.navigateTo(Screen.PromptDetail("p1"))
        assertEquals(3, vm.navStack.value.size)
        assertTrue(vm.popBack())
        assertEquals(Screen.Prompts, vm.currentScreen)

        vm.selectTab(2)
        assertEquals(listOf(Screen.Feed), vm.navStack.value)
        assertEquals(2, vm.selectedBottomTab)

        vm.replaceRoot(Screen.WelcomeSetup)
        assertEquals(listOf(Screen.WelcomeSetup), vm.navStack.value)
        assertFalse(vm.popBack())
    }

    @Test
    fun promptsDraftsWorksRatingsNotificationsAndPreferences() {
        val user = User("u1", "alex@example.com", "@alex", "Alex", avatarLetter = "A")
        val repo = FakeWriteDrawRepository(currentSavedUser = user, loggedIn = true)
        val vm = AppViewModel(Application(), repository = repo)

        // Prompts save toggle
        assertFalse(vm.prompts.value.first { it.id == "p1" }.isSaved)
        vm.toggleSavePrompt("p1")
        assertTrue(vm.prompts.value.first { it.id == "p1" }.isSaved)

        // Draft create, update, delete
        val newDraft = DraftItem("d2", title = "Poem", body = "Line 1")
        vm.saveDraft(newDraft)
        assertEquals("d2", vm.drafts.value.first().id)
        vm.saveDraft(newDraft.copy(body = "Line 1\nLine 2"))
        assertEquals(2, vm.drafts.value.size)
        assertEquals("Line 1\nLine 2", vm.drafts.value.first { it.id == "d2" }.body)
        vm.deleteDraft("d2")
        assertNull(vm.drafts.value.find { it.id == "d2" })

        // Work submit, visibility validation, rating boundaries, delete
        val work = vm.submitWork(
            title = "   ",
            body = "Story body",
            drawingData = null,
            promptTitle = "Prompt 1",
            promptCategory = "Writing",
            visibility = "INVALID_VIS",
            attachments = listOf("🖼️ photo.png")
        )
        assertEquals("Untitled Work", work.title)
        assertEquals("PRIVATE", work.visibility)
        assertEquals("@alex", work.author)

        vm.updateWorkVisibility(work.id, "BOGUS")
        assertEquals("PRIVATE", vm.works.value.first { it.id == work.id }.visibility)
        vm.updateWorkVisibility(work.id, "PUBLIC")
        assertEquals("PUBLIC", vm.works.value.first { it.id == work.id }.visibility)

        // Rating: invalid stars ignored, first rating increments count, update adjusts sum
        vm.submitRating(work.id, 0)
        vm.submitRating(work.id, 6)
        assertEquals(0, vm.works.value.first { it.id == work.id }.ratingCount)

        vm.submitRating(work.id, 4)
        var rated = vm.works.value.first { it.id == work.id }
        assertEquals(1, rated.ratingCount)
        assertEquals(4, rated.ratingSum)
        assertEquals(4, rated.userRating)

        vm.submitRating(work.id, 5)
        rated = vm.works.value.first { it.id == work.id }
        assertEquals(1, rated.ratingCount)
        assertEquals(5, rated.ratingSum)
        assertEquals(5, rated.userRating)

        vm.deleteWork(work.id)
        assertNull(vm.works.value.find { it.id == work.id })

        // Notifications
        vm.markNotificationRead("n1")
        assertTrue(vm.notifications.value.first { it.id == "n1" }.isRead)
        assertFalse(vm.notifications.value.first { it.id == "n2" }.isRead)
        vm.markAllNotificationsRead()
        assertTrue(vm.notifications.value.all { it.isRead })

        // Preferences normalization
        vm.updatePreferences(UserPreferences(reminderTime = "20:00", defaultVisibility = "INVALID", highContrast = true))
        assertEquals("08:00 PM", vm.userPreferences.value.reminderTime)
        assertEquals("PRIVATE", vm.userPreferences.value.defaultVisibility)
        assertTrue(vm.userPreferences.value.highContrast)
    }
}
