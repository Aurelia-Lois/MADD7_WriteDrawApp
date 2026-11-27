package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.Amber
import com.example.madd7_writedrawapp.AmberSoft
import com.example.madd7_writedrawapp.CardDark
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.ChipBg
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.StrokeC
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun WelcomeSetupScreen(
    currentPreferences: UserPreferences = UserPreferences(),
    onComplete: (UserPreferences) -> Unit = {}
) {
    var selectedInterest by remember { mutableStateOf("Both") }
    var selectedGoalMinutes by remember { mutableIntStateOf(currentPreferences.dailyGoalMinutes) }
    var reminderEnabled by remember { mutableStateOf(currentPreferences.reminderEnabled) }
    var reminderTime by remember { mutableStateOf(currentPreferences.reminderTime) }

    val interestOptions = listOf("Writing", "Drawing", "Both")
    val goalOptions = listOf(15, 30, 45, 60)
    val timeOptions = listOf("08:00 AM", "12:30 PM", "08:00 PM", "09:30 PM")

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            LinkText(
                "Skip for now",
                14.sp,
                modifier = Modifier
                    .clickable {
                        onComplete(
                            currentPreferences.copy(
                                onboardingCompleted = true
                            )
                        )
                    }
                    .padding(8.dp)
            )
        }

        Gap(8)

        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardDark)
                .padding(20.dp)
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(AmberSoft),
                contentAlignment = Alignment.Center
            ) {
                Text("✨", fontSize = 26.sp)
            }
            Gap(12)
            Heading("Welcome to WriteDraw", 26.sp)
            Gap(6)
            MutedText("Let's personalize your daily creative practice. You can change these preferences anytime in Settings.", 14.sp)
        }

        Gap(20)

        // Interest Selection
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Heading("What would you like to create?", 18.sp)
            Gap(4)
            MutedText("Choose your focus area.", 12.sp)
            Gap(14)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                interestOptions.forEach { option ->
                    val selected = selectedInterest == option
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) Ink else ChipBg)
                            .clickable { selectedInterest = option }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            option,
                            color = if (selected) CardWhite else Ink,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Gap(16)

        // Daily Time Goal
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Heading("Daily practice goal", 18.sp)
            Gap(4)
            MutedText("How much time would you like to dedicate daily?", 12.sp)
            Gap(14)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                goalOptions.forEach { minutes ->
                    val selected = selectedGoalMinutes == minutes
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) AmberSoft else ChipBg)
                            .border(1.dp, if (selected) Amber else StrokeC, RoundedCornerShape(16.dp))
                            .clickable { selectedGoalMinutes = minutes }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${minutes}m",
                            color = Ink,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Gap(16)

        // Reminder Preferences
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Heading("Daily reminder", 18.sp)
                    MutedText("Gentle nudge to show up for yourself.", 12.sp)
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Ink, checkedTrackColor = Amber)
                )
            }

            if (reminderEnabled) {
                Gap(12)
                MutedText("Preferred time:", 12.sp)
                Gap(8)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    timeOptions.forEach { time ->
                        val selected = reminderTime == time
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Ink else ChipBg)
                                .clickable { reminderTime = time }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                time,
                                color = if (selected) CardWhite else Muted,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Gap(24)

        AmberButton(
            text = "Save & Continue ↗",
            onClick = {
                val interestsList = when (selectedInterest) {
                    "Writing" -> listOf("Writing")
                    "Drawing" -> listOf("Drawing")
                    else -> listOf("Writing", "Drawing")
                }
                onComplete(
                    currentPreferences.copy(
                        onboardingCompleted = true,
                        interests = interestsList,
                        dailyGoalMinutes = selectedGoalMinutes,
                        reminderEnabled = reminderEnabled,
                        reminderTime = reminderTime
                    )
                )
            }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun WelcomeSetupPreview() {
    WriteDrawTheme { WelcomeSetupScreen() }
}
