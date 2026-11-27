package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.ChipBg
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun NotificationsScreen(
    viewModel: AppViewModel? = null,
    onBack: () -> Unit = {},
    onItemClick: (NotificationItem) -> Unit = {}
) {
    val defaultNotifications = listOf(
        NotificationItem(
            id = "notif_1",
            title = "7-Day Streak Achieved!",
            subtitle = "You're showing up for yourself. Keep going!",
            timestamp = "2h ago",
            type = "STREAK",
            isRead = false,
            targetScreen = "STREAK"
        )
    )
    val notifications = if (viewModel != null) {
        val list by viewModel.notifications.collectAsState()
        list
    } else {
        defaultNotifications
    }
    val unreadCount = notifications.count { !it.isRead }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Top Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton("←", onBack)
            Text(
                "Notifications", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            if (unreadCount > 0) {
                LinkText(
                    "Mark all read",
                    12.sp,
                    modifier = Modifier.clickable { viewModel?.markAllNotificationsRead() }
                )
            } else {
                Spacer(Modifier.width(40.dp))
            }
        }

        Gap(16)

        if (notifications.isEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 20.dp, bordered = true)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🔔", fontSize = 32.sp)
                Gap(8)
                Heading("No notifications", 18.sp)
                Gap(4)
                MutedText("You're all caught up! Updates and reminders will appear here.", 13.sp)
            }
        } else {
            notifications.forEach { item ->
                val icon = when (item.type) {
                    "STREAK" -> "🔥"
                    "FEED" -> "✨"
                    "PROMPT" -> "✏️"
                    else -> "🔔"
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .panel(if (!item.isRead) AmberSoft else CardWhite, 16.dp, bordered = true)
                        .clickable {
                            viewModel?.markNotificationRead(item.id)
                            onItemClick(item)
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (!item.isRead) Amber else ChipBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(icon, fontSize = 20.sp)
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            MutedText(item.timestamp, 11.sp)
                        }
                        Gap(2)
                        MutedText(item.subtitle, 12.sp)
                    }

                    if (!item.isRead) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Amber)
                        )
                    }
                }
                Gap(10)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun NotificationsPreview() {
    WriteDrawTheme {
        NotificationsScreen()
    }
}
