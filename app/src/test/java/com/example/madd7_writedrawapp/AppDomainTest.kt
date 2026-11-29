package com.example.madd7_writedrawapp

import com.example.madd7_writedrawapp.ui.theme.DraftItem
import com.example.madd7_writedrawapp.ui.theme.Prompt
import com.example.madd7_writedrawapp.ui.theme.UserPreferences
import com.example.madd7_writedrawapp.ui.theme.WorkItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDomainTest {
    @Test
    fun userPreferences_defaultValues() {
        val prefs = UserPreferences()
        assertTrue(prefs.onboardingCompleted)
        assertEquals(30, prefs.dailyGoalMinutes)
        assertEquals("PRIVATE", prefs.defaultVisibility)
    }

    @Test
    fun workItem_ratingCalculations() {
        val unratedWork = WorkItem(
            id = "w1",
            author = "@joy",
            title = "Test",
            body = "Body",
            timestamp = "Today",
            visibility = "PUBLIC",
            ratingSum = 0,
            ratingCount = 0
        )
        assertEquals("Not rated", unratedWork.ratingDisplay)
        assertEquals(0f, unratedWork.averageRating, 0.01f)

        val ratedWork = unratedWork.copy(
            ratingSum = 45,
            ratingCount = 10
        )
        assertEquals(4.5f, ratedWork.averageRating, 0.01f)
        assertEquals("4.5 ★", ratedWork.ratingDisplay)
    }

    @Test
    fun draftItem_defaultCreation() {
        val draft = DraftItem(
            id = "d1",
            promptTitle = "Daily Practice",
            title = "My Draft",
            body = "Draft text"
        )
        assertEquals("Writing", draft.promptCategory)
        assertEquals("My Draft", draft.title)
        assertFalse(draft.body.isEmpty())
    }

    @Test
    fun prompt_savedToggle() {
        val prompt = Prompt(
            id = "p1",
            title = "Title",
            category = "Writing",
            durationMinutes = 20,
            difficulty = "Beginner",
            instructions = "Instructions",
            isSaved = false
        )
        val toggled = prompt.copy(isSaved = !prompt.isSaved)
        assertTrue(toggled.isSaved)
    }

    @Test
    fun userModel_avatarLetterExtraction() {
        val user = com.example.madd7_writedrawapp.ui.theme.User(
            id = "u1",
            email = "maya@example.com",
            handle = "@maya",
            displayName = "Maya"
        )
        assertEquals("M", user.avatarLetter)
        assertEquals("@maya", user.handle)
    }

    @Test
    fun authState_sealedClassVariants() {
        val user = com.example.madd7_writedrawapp.ui.theme.User("u1", "a@b.com", "@a", "A")
        val loggedInState: com.example.madd7_writedrawapp.ui.theme.AuthState =
            com.example.madd7_writedrawapp.ui.theme.AuthState.LoggedIn(user)
        assertTrue(loggedInState is com.example.madd7_writedrawapp.ui.theme.AuthState.LoggedIn)
        assertEquals(user, (loggedInState as com.example.madd7_writedrawapp.ui.theme.AuthState.LoggedIn).user)
    }
}
