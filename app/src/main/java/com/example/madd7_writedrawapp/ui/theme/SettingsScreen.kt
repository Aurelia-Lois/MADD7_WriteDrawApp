package com.example.madd7_writedrawapp.ui.theme

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.madd7_writedrawapp.Amber
import com.example.madd7_writedrawapp.AmberSoft
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.ChipBg
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.StrokeC
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun SettingsScreen(
    viewModel: AppViewModel? = null,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val defaultPrefs = UserPreferences()
    val prefs = if (viewModel != null) {
        val p by viewModel.userPreferences.collectAsState()
        p
    } else {
        defaultPrefs
    }

    val timeOptions = ReminderTimeNormalizer.supportedOptions
    var showEditProfileDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton("←", onBack)
            Text(
                "Settings", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(40.dp))
        }

        Gap(16)

        // Practice Reminders
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Heading("Practice Reminders", 18.sp)
            Gap(4)
            MutedText("Receive gentle daily notifications to stay inspired.", 12.sp)
            Gap(12)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enable Reminders", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Switch(
                    checked = prefs.reminderEnabled,
                    onCheckedChange = {
                        viewModel?.updatePreferences(prefs.copy(reminderEnabled = it))
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Ink, checkedTrackColor = Amber)
                )
            }

            if (prefs.reminderEnabled) {
                Gap(12)
                MutedText("Scheduled Reminder Time:", 12.sp)
                Gap(8)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val normalizedTime = ReminderTimeNormalizer.normalize(prefs.reminderTime)
                    timeOptions.forEach { time ->
                        val selected = normalizedTime == time
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Ink else ChipBg)
                                .clickable {
                                    viewModel?.updatePreferences(prefs.copy(reminderTime = time))
                                }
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

        Gap(16)

        // Default Save Visibility
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Heading("Default Save Visibility", 18.sp)
            Gap(4)
            MutedText("Set the default privacy mode when completing new entries.", 12.sp)
            Gap(14)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("PRIVATE" to "🔒 Private (Vault)", "PUBLIC" to "🌐 Public (Feed)").forEach { (visKey, label) ->
                    val selected = prefs.defaultVisibility == visKey
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) AmberSoft else ChipBg)
                            .border(1.dp, if (selected) Amber else StrokeC, RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel?.updatePreferences(prefs.copy(defaultVisibility = visKey))
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = Ink,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Gap(16)

        // Accessibility Options
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Heading("Accessibility", 18.sp)
            Gap(12)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("High Contrast Colors", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    MutedText("Enhances visual contrast for text elements.", 12.sp)
                }
                Switch(
                    checked = prefs.highContrast,
                    onCheckedChange = {
                        viewModel?.updatePreferences(prefs.copy(highContrast = it))
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Ink, checkedTrackColor = Amber)
                )
            }

            Gap(12)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Reduced Motion", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    MutedText("Minimizes UI animations and transitions.", 12.sp)
                }
                Switch(
                    checked = prefs.reducedMotion,
                    onCheckedChange = {
                        viewModel?.updatePreferences(prefs.copy(reducedMotion = it))
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Ink, checkedTrackColor = Amber)
                )
            }
        }

        Gap(16)

        // Account & Profile Section
        val currentUser = viewModel?.currentUser?.collectAsState()?.value
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Heading("Account & Profile", 18.sp)
            Gap(4)
            if (currentUser != null) {
                MutedText("Logged in as ${currentUser.displayName} (${currentUser.handle})", 12.sp)
                Gap(12)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Amber),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(currentUser.avatarLetter, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(currentUser.displayName, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        MutedText("${currentUser.email}  •  ${currentUser.streakCount} Day Streak", 12.sp)
                    }
                }
                Gap(16)
                AmberButton(
                    text = "Edit Profile",
                    onClick = { showEditProfileDialog = true }
                )
                Gap(8)
                OutlineButton(
                    text = "Sign Out",
                    onClick = {
                        viewModel.logout()
                    }
                )
            } else {
                MutedText("Sign in to synchronize your writing & drawing drafts across devices.", 12.sp)
                Gap(12)
                AmberButton(
                    text = "Sign In to Studio Account",
                    onClick = {
                        viewModel?.navigateTo(Screen.Login)
                    }
                )
            }
        }
    }

    val currentUser = viewModel?.currentUser?.collectAsState()?.value
    if (showEditProfileDialog && currentUser != null) {
        var editName by remember(currentUser.displayName) { mutableStateOf(currentUser.displayName) }
        var editHandle by remember(currentUser.handle) { mutableStateOf(currentUser.handle) }
        var validationError by remember { mutableStateOf<String?>(null) }

        Dialog(onDismissRequest = { showEditProfileDialog = false }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 24.dp, bordered = true)
                    .padding(20.dp)
            ) {
                Heading("Edit Profile", 20.sp)
                Gap(12)
                if (validationError != null) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberSoft)
                            .padding(10.dp)
                    ) {
                        Text(validationError!!, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Gap(10)
                }
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it; validationError = null },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Ink,
                        unfocusedBorderColor = StrokeC
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                Gap(10)
                OutlinedTextField(
                    value = editHandle,
                    onValueChange = { editHandle = it; validationError = null },
                    label = { Text("Handle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Ink,
                        unfocusedBorderColor = StrokeC
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                Gap(18)
                AmberButton(
                    text = "Save Changes",
                    onClick = {
                        if (editName.isBlank()) {
                            validationError = "Display name cannot be empty."
                        } else if (editHandle.trim().trimStart('@').isBlank()) {
                            validationError = "Handle cannot be empty."
                        } else {
                            viewModel.updateProfile(editName, editHandle)
                            showEditProfileDialog = false
                            Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                Gap(8)
                OutlineButton("Cancel", onClick = { showEditProfileDialog = false })
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsPreview() {
    WriteDrawTheme {
        SettingsScreen()
    }
}
