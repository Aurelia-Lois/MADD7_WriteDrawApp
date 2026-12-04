package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: AppViewModel? = null,
    onBell: () -> Unit = {},
    onProfile: () -> Unit = {},
    onChip: (String) -> Unit = {},
    onStartPrompt: () -> Unit = {},
    onWrite: () -> Unit = {},
    onDraw: () -> Unit = {},
    onViewAll: () -> Unit = {},
    onRecentWork: (String) -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val currentUser = viewModel?.currentUser?.collectAsState()?.value
    val userName = currentUser?.displayName?.ifEmpty { "Creator" } ?: "Creator"
    val avatarLetter = currentUser?.avatarLetter?.ifEmpty { "C" } ?: (userName.firstOrNull()?.uppercase() ?: "C")

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val todayFormatted = remember {
        SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date())
    }

    val defaultWorks = remember {
        listOf(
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
                ratingCount = 10
            )
        )
    }
    val worksList = if (viewModel != null) {
        val w by viewModel.works.collectAsState()
        w
    } else {
        defaultWorks
    }
    val recentPublicWork = remember(worksList, selectedFilter) {
        FeedFilter.filterAndSort(worksList, query = "", category = selectedFilter).firstOrNull()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // greeting row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clickable(onClick = onProfile)) {
                Avatar(avatarLetter, Amber, 44.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).clickable(onClick = onProfile)) {
                Heading("$greeting, $userName")
                MutedText(todayFormatted)
            }
            CircleIconButton("🔔", onBell)
        }
        Gap(16)
        ChipRow { category ->
            selectedFilter = category
            onChip(category)
        }
        Gap(16)

        // daily prompt card
        if (selectedFilter == "All" || selectedFilter == "Writing") {
            Column(Modifier.fillMaxWidth().panel(CardDark).padding(14.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BannerBrush)
                ) {
                    Text(
                        "DAILY PROMPT / 015",
                        modifier = Modifier
                            .padding(12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold
                    )
                }
                Gap(14)
                Heading(Sample.DAILY_PROMPT, 24.sp)
                Gap(12)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "30 MIN",
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(10.dp))
                    MutedText("Beginner  ·  Writing", 12.sp)
                }
                Gap(16)
                AmberButton("Start prompt ↗", onStartPrompt)
            }
            Gap(20)
        }

        LinkText("Make a little space", 12.sp, color = Muted)
        Gap(8)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (selectedFilter == "All" || selectedFilter == "Writing") {
                ActionCard("✏️", "Write", "Let the words out.", onWrite, Modifier.weight(1f))
            }
            if (selectedFilter == "All" || selectedFilter == "Drawing") {
                ActionCard("🎨", "Draw", "Follow your instinct.", onDraw, Modifier.weight(1f))
            }
        }

        Gap(22)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading("Recent works", modifier = Modifier.weight(1f))
            LinkText("View all", modifier = Modifier.clickable(onClick = onViewAll).padding(4.dp))
        }
        Gap(10)

        if (recentPublicWork == null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 20.dp, bordered = true)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MutedText("No recent public works in this category yet.", 13.sp)
            }
        } else {
            val isDrawing = recentPublicWork.drawingData != null || recentPublicWork.promptCategory == "Drawing"
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 20.dp, bordered = true)
                    .clickable { onRecentWork(recentPublicWork.id) }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MutedText("${recentPublicWork.author}  ·  ${recentPublicWork.timestamp}", 12.sp, Modifier.weight(1f))
                    RatingBadge(recentPublicWork.ratingDisplay)
                }
                Gap(8)
                if (isDrawing) {
                    DrawingPreviewCanvas(
                        drawingData = recentPublicWork.drawingData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Gap(8)
                }
                Heading(recentPublicWork.title, 22.sp)
                Gap(8)
                Text(recentPublicWork.body, color = Muted, fontSize = 15.sp, lineHeight = 20.sp)
                if (!recentPublicWork.promptTitle.isNullOrBlank()) {
                    Gap(12)
                    LinkText("✎  ${recentPublicWork.promptTitle}", 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ActionCard(icon: String, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier
            .panel(CardDark)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(icon, fontSize = 22.sp)
        Gap(6)
        Heading(title)
        MutedText(subtitle, 12.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun HomePreview() {
    MADD7_WriteDrawAppTheme { HomeScreen() }
}
