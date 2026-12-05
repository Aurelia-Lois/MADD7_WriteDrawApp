package com.example.madd7_writedrawapp

import com.example.madd7_writedrawapp.ui.theme.AttachmentValidator
import com.example.madd7_writedrawapp.ui.theme.AuthValidator
import com.example.madd7_writedrawapp.ui.theme.DrawingSerializer
import com.example.madd7_writedrawapp.ui.theme.FeedFilter
import com.example.madd7_writedrawapp.ui.theme.Prompt
import com.example.madd7_writedrawapp.ui.theme.PromptFilter
import com.example.madd7_writedrawapp.ui.theme.migratedPromptDuration
import com.example.madd7_writedrawapp.ui.theme.practiceCountdown
import com.example.madd7_writedrawapp.ui.theme.resolvePracticeDurationMinutes
import com.example.madd7_writedrawapp.ui.theme.ReminderTimeNormalizer
import com.example.madd7_writedrawapp.ui.theme.SerializedStroke
import com.example.madd7_writedrawapp.ui.theme.StreakCalculator
import com.example.madd7_writedrawapp.ui.theme.WorkItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDomainHelpersTest {

    // ---- AuthValidator ----
    @Test
    fun authValidator_emailValidation() {
        assertTrue(AuthValidator.isValidEmail("maya@example.com"))
        assertTrue(AuthValidator.isValidEmail("  user.name+tag@sub.domain.org "))
        assertFalse(AuthValidator.isValidEmail(""))
        assertFalse(AuthValidator.isValidEmail("not-an-email"))
        assertFalse(AuthValidator.isValidEmail("user@domain"))
        assertFalse(AuthValidator.isValidEmail("@domain.com"))
    }

    @Test
    fun authValidator_handleAndDisplayNameNormalization() {
        assertEquals("@alex", AuthValidator.normalizeHandle("alex"))
        assertEquals("@alex", AuthValidator.normalizeHandle("  @alex  "))
        assertEquals("@alex", AuthValidator.normalizeHandle("@@alex"))
        assertEquals("@user", AuthValidator.normalizeHandle(""))
        assertEquals("@user", AuthValidator.normalizeHandle("   "))
        assertEquals("@user", AuthValidator.normalizeHandle("@"))
        assertEquals("@fallback", AuthValidator.normalizeHandle("   ", fallback = "@fallback"))

        assertEquals("Maya", AuthValidator.normalizeDisplayName("  Maya  "))
        assertEquals("Creator", AuthValidator.normalizeDisplayName("   "))
        assertEquals("M", AuthValidator.avatarLetterFor("  maya"))
        assertEquals("C", AuthValidator.avatarLetterFor("   ", fallback = "C"))
    }

    @Test
    fun authValidator_loginRegisterAndResetErrors() {
        assertNotNull(AuthValidator.validateLogin("", "secret"))
        assertNotNull(AuthValidator.validateLogin("bad-email", "secret"))
        assertNotNull(AuthValidator.validateLogin("a@b.com", ""))
        assertNull(AuthValidator.validateLogin("a@b.com", "123456"))

        assertNotNull(AuthValidator.validateRegister("a@b.com", "123456", "@a", "   "))
        assertNotNull(AuthValidator.validateRegister("a@b.com", "123456", "@", "Alex"))
        assertNotNull(AuthValidator.validateRegister("invalid", "123456", "@a", "Alex"))
        assertNotNull(AuthValidator.validateRegister("a@b.com", "12345", "@a", "Alex"))
        assertNull(AuthValidator.validateRegister("a@b.com", "123456", "alex", "Alex"))

        assertNotNull(AuthValidator.validatePasswordReset(""))
        assertNotNull(AuthValidator.validatePasswordReset("invalid"))
        assertNull(AuthValidator.validatePasswordReset("alex@example.com"))
    }

    // ---- ReminderTimeNormalizer ----
    @Test
    fun reminderTimeNormalizer_mapsLegacy24HourTimes() {
        assertEquals("08:00 AM", ReminderTimeNormalizer.normalize("08:00"))
        assertEquals("12:30 PM", ReminderTimeNormalizer.normalize("12:30"))
        assertEquals("08:00 PM", ReminderTimeNormalizer.normalize("20:00"))
        assertEquals("09:30 PM", ReminderTimeNormalizer.normalize("21:30"))
        assertEquals("08:00 PM", ReminderTimeNormalizer.normalize(""))
        assertEquals("08:00 PM", ReminderTimeNormalizer.normalize("08:00 PM"))
    }

    // ---- PromptFilter ----
    @Test
    fun promptFilter_filtersByQueryCategoryTimeLevelAndSaved() {
        val prompts = listOf(
            Prompt("p1", "Morning Poem", "Writing", 720, "Beginner", "Write about dew", isSaved = true),
            Prompt("p2", "Window Light", "Drawing", 1440, "Beginner", "Sketch shadows", isSaved = false),
            Prompt("p3", "Future Letter", "Writing", 720, "Intermediate", "Address future self", isSaved = true)
        )

        assertEquals(3, PromptFilter.filter(prompts, "", "All", "Any time", "Any level", false).size)
        assertEquals(listOf("p2"), PromptFilter.filter(prompts, "shadows", "All", "Any time", "Any level", false).map { it.id })
        assertEquals(listOf("p1", "p3"), PromptFilter.filter(prompts, "", "Writing", "Any time", "Any level", false).map { it.id })
        assertEquals(listOf("p1", "p3"), PromptFilter.filter(prompts, "", "All", "12:00", "Any level", false).map { it.id })
        assertEquals(listOf("p2"), PromptFilter.filter(prompts, "", "All", "24:00", "Any level", false).map { it.id })
        assertEquals(listOf("p3"), PromptFilter.filter(prompts, "", "All", "Any time", "Intermediate", false).map { it.id })
        assertEquals(listOf("p1", "p3"), PromptFilter.filter(prompts, "", "All", "Any time", "Any level", true).map { it.id })
        assertTrue(PromptFilter.filter(prompts, "nonexistent", "All", "Any time", "Any level", false).isEmpty())
    }

    // ---- FeedFilter ----
    @Test
    fun feedFilter_excludesPrivateAndSortsTopRated() {
        val works = listOf(
            WorkItem("w1", "@maya", "M", "Blue Cup", "Poem", promptCategory = "Writing", timestamp = "Oct 1", visibility = "PUBLIC", ratingSum = 40, ratingCount = 10),
            WorkItem("w2", "@ari", "A", "Mug Sketch", "Charcoal", drawingData = "DRAW_V1|...", promptCategory = "Drawing", timestamp = "Oct 2", visibility = "PUBLIC", ratingSum = 49, ratingCount = 10),
            WorkItem("w3", "@maya", "M", "Secret Note", "Private", promptCategory = "Writing", timestamp = "Oct 3", visibility = "PRIVATE", ratingSum = 50, ratingCount = 10)
        )

        val allPublic = FeedFilter.filterAndSort(works, query = "", category = "All", sortOrder = "For you")
        assertEquals(listOf("w1", "w2"), allPublic.map { it.id })

        val topRated = FeedFilter.filterAndSort(works, query = "", category = "All", sortOrder = "Top rated")
        assertEquals(listOf("w2", "w1"), topRated.map { it.id })

        val drawingOnly = FeedFilter.filterAndSort(works, query = "", category = "Drawing")
        assertEquals(listOf("w2"), drawingOnly.map { it.id })

        val authorSearch = FeedFilter.filterAndSort(works, query = "@maya", category = "All")
        assertEquals(listOf("w1"), authorSearch.map { it.id })
    }

    // ---- StreakCalculator ----
    @Test
    fun streakCalculator_milestonesProgressAndUserStats() {
        assertEquals(7, StreakCalculator.nextMilestone(0))
        assertEquals(7, StreakCalculator.nextMilestone(1))
        assertEquals(14, StreakCalculator.nextMilestone(7))
        assertEquals(30, StreakCalculator.nextMilestone(14))
        assertEquals(150, StreakCalculator.nextMilestone(120))

        assertEquals(0.5f, StreakCalculator.milestoneProgress(7), 0.001f)
        assertEquals(0f, StreakCalculator.milestoneProgress(-2), 0.001f)

        val works = listOf(
            WorkItem("1", "@alex", "A", "T1", "B1", promptTitle = "P1", timestamp = "Today", visibility = "PUBLIC"),
            WorkItem("2", "@alex", "A", "T2", "B2", promptTitle = null, timestamp = "Today", visibility = "PRIVATE"),
            WorkItem("3", "@joy", "J", "T3", "B3", promptTitle = "P2", timestamp = "Today", visibility = "PUBLIC")
        )
        val stats = StreakCalculator.statsForUser(works, "@alex")
        assertEquals(2, stats.totalCompletedWorks)
        assertEquals(1, stats.totalPromptsCompleted)
        assertEquals(1, stats.totalPublicWorks)
    }

    // ---- AttachmentValidator ----
    @Test
    fun attachmentValidator_mimeExtensionAndSizeBoundaries() {
        assertTrue(AttachmentValidator.isSupportedMimeOrExtension("image/jpeg", "photo.jpg"))
        assertTrue(AttachmentValidator.isSupportedMimeOrExtension("image/jpg", "photo.jpg"))
        assertTrue(AttachmentValidator.isSupportedMimeOrExtension("image/png", "sketch.png"))
        assertTrue(AttachmentValidator.isSupportedMimeOrExtension("application/pdf", "notes.pdf"))
        assertTrue(AttachmentValidator.isSupportedMimeOrExtension(null, "scan.PDF"))
        assertTrue(AttachmentValidator.isSupportedMimeOrExtension("application/octet-stream", "img.jpeg"))
        assertFalse(AttachmentValidator.isSupportedMimeOrExtension("video/mp4", "clip.mp4"))
        assertFalse(AttachmentValidator.isSupportedMimeOrExtension(null, "script.exe"))

        assertTrue(AttachmentValidator.isWithinSizeLimit(0L))
        assertTrue(AttachmentValidator.isWithinSizeLimit(AttachmentValidator.MAX_SIZE_BYTES))
        assertFalse(AttachmentValidator.isWithinSizeLimit(AttachmentValidator.MAX_SIZE_BYTES + 1))
        assertFalse(AttachmentValidator.isWithinSizeLimit(-1L))
    }

    // ---- DrawingSerializer ----
    @Test
    fun drawingSerializer_roundTripAndInvalidInputs() {
        val strokes = listOf(
            SerializedStroke(
                points = listOf(0.1f to 0.2f, 0.5f to 0.6f),
                colorArgb = 0xFF1C1B19L,
                strokeWidth = 8.5f,
                isEraser = false
            ),
            SerializedStroke(
                points = listOf(0.3f to 0.3f, 0.4f to 0.4f),
                colorArgb = 0xFFFFFFFFL,
                strokeWidth = 12f,
                isEraser = true
            )
        )

        val encoded = DrawingSerializer.serialize(strokes)
        assertTrue(encoded.startsWith("DRAW_V1|"))

        val decoded = DrawingSerializer.deserialize(encoded)
        assertEquals(2, decoded.size)
        assertEquals(0xFF1C1B19L, decoded[0].colorArgb)
        assertEquals(8.5f, decoded[0].strokeWidth, 0.01f)
        assertFalse(decoded[0].isEraser)
        assertEquals(2, decoded[0].points.size)
        assertEquals(0.1f, decoded[0].points[0].first, 0.001f)
        assertEquals(0.6f, decoded[0].points[1].second, 0.001f)

        assertTrue(decoded[1].isEraser)
        assertEquals("", DrawingSerializer.serialize(emptyList()))
        assertTrue(DrawingSerializer.deserialize(null).isEmpty())
        assertTrue(DrawingSerializer.deserialize("SAMPLE_ART_ARI").isEmpty())
        assertTrue(DrawingSerializer.deserialize("DRAW_V1|corrupted").isEmpty())
    }

    // ---- Practice timer ----
    @Test
    fun practiceCountdown_matchesWritingWorkspaceClock() {
        assertEquals("12:00:00", practiceCountdown(720))
        assertEquals("24:00:00", practiceCountdown(1440))
        assertEquals("11:57:00", practiceCountdown(720, elapsedSeconds = 180))
    }

    @Test
    fun practiceCountdown_keepsSubHourPromptLengths() {
        assertEquals("00:30:00", practiceCountdown(30))
        assertEquals("00:20:00", practiceCountdown(20))
        assertEquals("00:15:00", practiceCountdown(15))
        assertEquals("00:10:00", practiceCountdown(10))
    }

    @Test
    fun migratedPromptDuration_replacesLegacyShortLengths() {
        assertEquals(720, migratedPromptDuration("prompt_daily", 30, 720))
        assertEquals(1440, migratedPromptDuration("prompt_letter", 15, 1440))
        assertEquals(720, migratedPromptDuration("prompt_daily", 720, 1440))
        assertEquals(10, migratedPromptDuration("custom_prompt", 10, 720))
    }

    @Test
    fun resolvePracticeDurationMinutes_prefersDraftThenPrompt() {
        assertEquals(20, resolvePracticeDurationMinutes(draftDurationMinutes = 20, promptDurationMinutes = 720))
        assertEquals(1440, resolvePracticeDurationMinutes(draftDurationMinutes = null, promptDurationMinutes = 1440))
        assertEquals(720, resolvePracticeDurationMinutes(draftDurationMinutes = null, promptDurationMinutes = null))
    }
}
