package com.example.madd7_writedrawapp.ui.theme

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun ReadScreen(
    workId: String = "work_maya",
    viewModel: AppViewModel? = null,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current

    val defaultWork = remember {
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
        )
    }

    val worksList = if (viewModel != null) {
        val list by viewModel.works.collectAsState()
        list
    } else {
        listOf(defaultWork)
    }

    val work = if (viewModel != null) {
        worksList.find { it.id == workId }
    } else {
        worksList.find { it.id == workId } ?: defaultWork
    }

    if (work == null) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleIconButton("←", onBack)
                Text(
                    "Work detail", Modifier.weight(1f),
                    color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(40.dp))
            }
            Gap(32)
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 20.dp, bordered = true)
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🗂️", fontSize = 36.sp)
                Gap(12)
                Heading("Work not found", 20.sp)
                Gap(6)
                MutedText("This piece may have been deleted or is no longer available.", 13.sp)
                Gap(18)
                AmberButton("Go back", onClick = onBack)
            }
        }
        return
    }

    val currentUser = viewModel?.currentUser?.collectAsState()?.value
    val userHandle = currentUser?.handle
    val isOwner = userHandle != null && work.author == userHandle

    var selectedStars by remember(work.id, work.userRating) { mutableIntStateOf(work.userRating) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isDrawing = work.drawingData != null || work.promptCategory == "Drawing"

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
                if (isDrawing) "Artwork detail" else "Read & rate", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            // Visibility status pill
            Box(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (work.visibility == "PRIVATE") ChipBg else AmberSoft)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    if (work.visibility == "PRIVATE") "🔒 Vault" else "🌐 Public",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
            }
        }
        Gap(16)

        // Work Content Panel
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(work.authorAvatarLetter, if (work.authorAvatarLetter == "M") Amber else AmberSoft)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(work.author, color = Ink, fontWeight = FontWeight.Bold)
                    MutedText("${work.timestamp}  ·  ${work.promptCategory ?: "Practice"}", 12.sp)
                }
                RatingBadge(work.ratingDisplay)
            }

            Gap(14)

            if (work.imageResId != null) {
                Image(
                    painter = painterResource(id = work.imageResId),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Gap(14)
            } else if (isDrawing) {
                DrawingPreviewCanvas(
                    drawingData = work.drawingData,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Gap(14)
            }

            Text(work.title, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.padding(top = 8.dp).width(40.dp).height(3.dp).background(Amber))
            Gap(14)
            Text(work.body, color = Ink, fontSize = 15.sp, lineHeight = 22.sp)

            if (work.attachments.isNotEmpty()) {
                Gap(14)
                MutedText("Attachments", 12.sp)
                Gap(6)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    work.attachments.forEach { attachment ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .panel(ChipBg, 10.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(attachment, fontSize = 13.sp, color = Ink)
                        }
                    }
                }
            }

            if (!work.promptTitle.isNullOrBlank()) {
                Gap(14)
                LinkText("Inspired by: ${work.promptTitle}", 12.sp)
            }
        }

        Gap(16)

        // Rating Section (Public works)
        if (work.visibility == "PUBLIC") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardDark)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Heading("Rate this work", 18.sp)
                Gap(4)
                MutedText(
                    if (selectedStars > 0) "Your rating: $selectedStars ★"
                    else "Tap stars to submit your feedback (1–5 scale)",
                    12.sp
                )
                Gap(8)
                Row {
                    (1..5).forEach { i ->
                        Text(
                            "★",
                            modifier = Modifier
                                .clickable { selectedStars = i }
                                .padding(6.dp),
                            color = if (i <= selectedStars) Amber else Color(0xFFCFC9BC),
                            fontSize = 36.sp
                        )
                    }
                }
                Gap(10)
                AmberButton(
                    text = if (work.userRating > 0) "Update rating" else "Submit rating",
                    onClick = {
                        if (selectedStars in 1..5) {
                            viewModel?.submitRating(work.id, selectedStars)
                            Toast.makeText(context, "Rating submitted! Thank you.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please select at least 1 star.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
            Gap(16)
        }

        // Actions (Share, Visibility Toggle, Delete)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineButton(
                text = "Share & Export ↗",
                onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "${work.title}\n\n${work.body}\n\n- via WriteDraw App")
                        type = "text/plain"
                    }
                    try {
                        context.startActivity(Intent.createChooser(sendIntent, "Export work"))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "No share app available on this device.", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            if (isOwner) {
                OutlineButton(
                    text = if (work.visibility == "PRIVATE") "Publish to Community Feed 🌐" else "Move to Private Vault 🔒",
                    onClick = {
                        val newVis = if (work.visibility == "PRIVATE") "PUBLIC" else "PRIVATE"
                        viewModel.updateWorkVisibility(work.id, newVis)
                        Toast.makeText(context, "Visibility changed to $newVis", Toast.LENGTH_SHORT).show()
                    }
                )

                OutlineButton(
                    text = "Delete work 🗑️",
                    onClick = { showDeleteConfirm = true }
                )
            }
        }
    }

    if (showDeleteConfirm) {
        ConfirmationDialog(
            title = "Delete work?",
            message = "Are you sure you want to permanently remove this piece?",
            confirmLabel = "Delete",
            cancelLabel = "Cancel",
            onConfirm = {
                showDeleteConfirm = false
                viewModel?.deleteWork(work.id)
                onBack()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun ReadPreview() {
    WriteDrawTheme { ReadScreen() }
}
