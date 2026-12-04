package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.*

private enum class Day { Done, Missed, Streak, Today }

private val calendar = listOf(
    "16" to Day.Done, "17" to Day.Done, "18" to Day.Missed, "19" to Day.Done, "20" to Day.Missed, "21" to Day.Done,
    "22" to Day.Done, "23" to Day.Missed, "24" to Day.Missed, "25" to Day.Done, "26" to Day.Done, "27" to Day.Missed,
    "28" to Day.Done, "29" to Day.Missed, "30" to Day.Done, "01" to Day.Done, "02" to Day.Done, "03" to Day.Missed,
    "04" to Day.Done, "05" to Day.Missed, "06" to Day.Done, "07" to Day.Missed, "08" to Day.Missed, "09" to Day.Streak,
    "10" to Day.Streak, "11" to Day.Streak, "12" to Day.Streak, "13" to Day.Streak, "14" to Day.Streak, "15" to Day.Today
)

@Composable
fun StreakScreen(
    viewModel: AppViewModel? = null,
    onBack: () -> Unit = {},
    onCalendar: () -> Unit = {}
) {
    val worksList = if (viewModel != null) {
        val works by viewModel.works.collectAsState()
        works
    } else {
        emptyList()
    }
    val prefs = if (viewModel != null) {
        val p by viewModel.userPreferences.collectAsState()
        p
    } else {
        UserPreferences()
    }

    val currentUser = viewModel?.currentUser?.collectAsState()?.value
    val userHandle = currentUser?.handle ?: "@creator"
    val streakDays = currentUser?.streakCount ?: 1
    val nextMilestone = StreakCalculator.nextMilestone(streakDays)
    val progress = StreakCalculator.milestoneProgress(streakDays)

    val stats = remember(worksList, userHandle) {
        StreakCalculator.statsForUser(worksList, userHandle)
    }

    var showSummaryDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        // top bar
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton("←", onBack)
            Text(
                "Streak calendar", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            CircleIconButton("📅") {
                showSummaryDialog = true
                onCalendar()
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            // hero
            Column(Modifier.fillMaxWidth().panel(CardDark).padding(18.dp)) {
                LinkText("You’re showing up for yourself", 13.sp, color = Muted)
                Gap(6)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (streakDays == 1) "1 Day" else "$streakDays Days",
                            color = Ink,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold
                        )
                        MutedText("of making something, every day.")
                    }
                    Box(
                        Modifier.size(60.dp).clip(CircleShape).background(Amber),
                        contentAlignment = Alignment.Center
                    ) { Text("🔥", fontSize = 26.sp) }
                }
                Gap(14)
                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color(0xFFE0DACE))) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Amber))
                }
                Gap(8)
                Row {
                    MutedText("Next milestone: $nextMilestone days", 12.sp, Modifier.weight(1f))
                    Text("$streakDays / $nextMilestone", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Gap(16)

            // last 30 days
            Column(Modifier.fillMaxWidth().panel(CardWhite, 20.dp, bordered = true).padding(16.dp)) {
                Heading("Your last 30 days", 22.sp)
                Gap(2)
                MutedText("Practice history overview", 12.sp)
                Gap(12)
                calendar.chunked(6).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { (number, state) -> DayCell(number, state, Modifier.weight(1f)) }
                    }
                }
                Gap(10)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(Color(0xFFF6F4EE), withBorder = true)
                    MutedText("Missed", 12.sp, Modifier.padding(start = 6.dp))
                    Spacer(Modifier.width(14.dp))
                    LegendDot(AmberSoft)
                    MutedText("Completed", 12.sp, Modifier.padding(start = 6.dp))
                    Spacer(Modifier.width(14.dp))
                    LegendDot(Amber)
                    MutedText("Streak", 12.sp, Modifier.padding(start = 6.dp))
                }
            }

            Gap(16)

            // stats
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("✏️", "${stats.totalCompletedWorks}", "Works completed", Modifier.weight(1f))
                StatCard("✨", "${stats.totalPromptsCompleted}", "Prompts completed", Modifier.weight(1f))
                StatCard("🌐", "${stats.totalPublicWorks}", "Public works", Modifier.weight(1f))
            }

            Gap(18)
            Text(
                "A little practice. A little closer to yourself.",
                modifier = Modifier.fillMaxWidth(),
                color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center
            )
        }
    }

    if (showSummaryDialog) {
        ConfirmationDialog(
            title = "Practice Summary",
            message = "Current streak: $streakDays day(s) • Daily goal: ${prefs.dailyGoalMinutes} min • Reminder: ${if (prefs.reminderEnabled) prefs.reminderTime else "Off"}.",
            confirmLabel = "Got it",
            cancelLabel = "Close",
            onConfirm = { showSummaryDialog = false },
            onDismiss = { showSummaryDialog = false }
        )
    }
}

@Composable
private fun DayCell(number: String, state: Day, modifier: Modifier) {
    Column(modifier.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val base = Modifier.size(34.dp).clip(CircleShape)
        val circle = when (state) {
            Day.Done -> base.background(AmberSoft)
            Day.Missed -> base.background(Color(0xFFF6F4EE)).border(1.dp, StrokeC, CircleShape)
            Day.Streak -> base.background(Amber)
            Day.Today -> base.background(Amber).border(2.dp, Ink, CircleShape)
        }
        Box(circle, contentAlignment = Alignment.Center) {
            if (state != Day.Missed) {
                Text(
                    "✓",
                    color = if (state == Day.Done) AmberText else Ink,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold
                )
            }
        }
        Text(number, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun LegendDot(color: Color, withBorder: Boolean = false) {
    var m = Modifier.size(12.dp).clip(CircleShape).background(color)
    if (withBorder) m = m.border(1.dp, StrokeC, CircleShape)
    Box(m)
}

@Composable
private fun StatCard(icon: String, value: String, label: String, modifier: Modifier) {
    Column(modifier.panel(CardDark).padding(14.dp)) {
        Text(icon, fontSize = 18.sp)
        Gap(10)
        Text(value, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        MutedText(label, 12.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun StreakPreview() {
    MADD7_WriteDrawAppTheme { StreakScreen() }
}
