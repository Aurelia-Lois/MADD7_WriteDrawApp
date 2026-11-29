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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.StrokeC
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun MyStudioScreen(
    initialTab: Int = 0,
    viewModel: AppViewModel? = null,
    onBack: () -> Unit = {},
    onSettings: () -> Unit = {},
    onResumeDraft: (DraftItem) -> Unit = {},
    onViewWork: (WorkItem) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    val defaultDrafts = listOf(
        DraftItem(
            id = "draft_sample_1",
            promptTitle = "Draw the quiet in an ordinary object",
            promptCategory = "Drawing",
            title = "Morning Coffee Sketch",
            description = "Quick observational drawing of my favorite mug.",
            body = "",
            drawingData = null,
            durationMinutes = 20,
            elapsedSeconds = 180,
            updatedAt = "Today, 09:30 AM"
        )
    )
    val defaultWorks = listOf(
        WorkItem(
            id = "work_maya",
            author = "@joy",
            authorAvatarLetter = "J",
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
    )

    val drafts = if (viewModel != null) {
        val list by viewModel.drafts.collectAsState()
        list
    } else {
        defaultDrafts
    }

    val works = if (viewModel != null) {
        val list by viewModel.works.collectAsState()
        list
    } else {
        defaultWorks
    }

    val currentUser = viewModel?.currentUser?.collectAsState()?.value
    val userHandle = currentUser?.handle ?: "@creator"
    val displayName = currentUser?.displayName ?: "Creator"
    val avatarLetter = currentUser?.avatarLetter ?: (displayName.firstOrNull()?.uppercase() ?: "C")

    val myWorks = works.filter { it.author == userHandle || it.author == "@joy" }
    val privateVaultWorks = myWorks.filter { it.visibility == "PRIVATE" }
    val publishedWorks = myWorks.filter { it.visibility == "PUBLIC" }

    var draftToDelete by remember { mutableStateOf<DraftItem?>(null) }
    var workToDelete by remember { mutableStateOf<WorkItem?>(null) }

    val tabTitles = listOf("Drafts (${drafts.size})", "Private Vault (${privateVaultWorks.size})", "Published (${publishedWorks.size})")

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
                "My Studio", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            CircleIconButton("⚙️", onSettings)
        }

        Gap(16)

        // Profile Hero Card
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardDark)
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(avatarLetter, Amber, 52.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Heading(displayName, 22.sp)
                    MutedText("$userHandle  ·  Creative Explorer", 13.sp)
                }
            }
            Gap(14)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .panel(CardWhite, 14.dp, bordered = true)
                        .padding(10.dp)
                ) {
                    Column {
                        Text("${drafts.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                        MutedText("Drafts in progress", 11.sp)
                    }
                }
                Box(
                    Modifier
                        .weight(1f)
                        .panel(CardWhite, 14.dp, bordered = true)
                        .padding(10.dp)
                ) {
                    Column {
                        Text("${myWorks.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                        MutedText("Total works created", 11.sp)
                    }
                }
            }
        }

        Gap(16)

        // Tabs Selector Row
        Row(
            Modifier
                .fillMaxWidth()
                .panel(ChipBg, 16.dp)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabTitles.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) CardWhite else ChipBg)
                        .clickable { selectedTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        title,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Ink else Muted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Gap(16)

        // Tab Content
        when (selectedTab) {
            0 -> {
                // Drafts Tab
                if (drafts.isEmpty()) {
                    EmptyStudioCard("✏️", "No drafts in progress", "Start a writing or drawing prompt to create your first draft.")
                } else {
                    drafts.forEach { draft ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .panel(CardWhite, 16.dp, bordered = true)
                                .clickable { onResumeDraft(draft) }
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (draft.promptCategory == "Drawing") "🎨 Drawing Draft" else "✏️ Writing Draft",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber
                                )
                                Spacer(Modifier.weight(1f))
                                MutedText(draft.updatedAt, 11.sp)
                            }
                            Gap(6)
                            Heading(draft.title.ifBlank { "Untitled Draft" }, 18.sp)
                            Gap(4)
                            MutedText("Prompt: ${draft.promptTitle}", 12.sp)
                            Gap(12)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinkText("Resume draft →", modifier = Modifier.weight(1f))
                                Text(
                                    "🗑️",
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .clickable { draftToDelete = draft }
                                        .padding(4.dp)
                                )
                            }
                        }
                        Gap(10)
                    }
                }
            }
            1 -> {
                // Private Vault Tab
                if (privateVaultWorks.isEmpty()) {
                    EmptyStudioCard("🔒", "Your Vault is empty", "Save works privately to keep them stored securely in your personal vault.")
                } else {
                    privateVaultWorks.forEach { work ->
                        WorkCardItem(
                            work = work,
                            onViewWork = onViewWork,
                            onChangeVis = {
                                viewModel?.updateWorkVisibility(work.id, "PUBLIC")
                                Toast.makeText(context, "Moved to Public Feed", Toast.LENGTH_SHORT).show()
                            },
                            onDelete = { workToDelete = work }
                        )
                        Gap(10)
                    }
                }
            }
            else -> {
                // Published Tab
                if (publishedWorks.isEmpty()) {
                    EmptyStudioCard("🌐", "No published works yet", "Publish your creations to the community feed to receive feedback.")
                } else {
                    publishedWorks.forEach { work ->
                        WorkCardItem(
                            work = work,
                            onViewWork = onViewWork,
                            onChangeVis = {
                                viewModel?.updateWorkVisibility(work.id, "PRIVATE")
                                Toast.makeText(context, "Moved to Private Vault", Toast.LENGTH_SHORT).show()
                            },
                            onDelete = { workToDelete = work }
                        )
                        Gap(10)
                    }
                }
            }
        }
    }

    // Delete Draft Dialog
    draftToDelete?.let { draft ->
        ConfirmationDialog(
            title = "Delete draft?",
            message = "Are you sure you want to remove this draft? This cannot be undone.",
            confirmLabel = "Delete Draft",
            onConfirm = {
                viewModel?.deleteDraft(draft.id)
                draftToDelete = null
                Toast.makeText(context, "Draft deleted", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { draftToDelete = null }
        )
    }

    // Delete Work Dialog
    workToDelete?.let { work ->
        ConfirmationDialog(
            title = "Delete work?",
            message = "Are you sure you want to permanently delete '${work.title}'?",
            confirmLabel = "Delete Work",
            onConfirm = {
                viewModel?.deleteWork(work.id)
                workToDelete = null
                Toast.makeText(context, "Work deleted", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { workToDelete = null }
        )
    }
}

@Composable
private fun WorkCardItem(
    work: WorkItem,
    onViewWork: (WorkItem) -> Unit,
    onChangeVis: () -> Unit,
    onDelete: () -> Unit
) {
    val isPrivate = work.visibility == "PRIVATE"
    Column(
        Modifier
            .fillMaxWidth()
            .panel(CardWhite, 16.dp, bordered = true)
            .clickable { onViewWork(work) }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (isPrivate) "🔒 Vault" else "🌐 Public",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isPrivate) Ink else Amber
            )
            Spacer(Modifier.weight(1f))
            RatingBadge(work.ratingDisplay)
        }
        Gap(6)
        Heading(work.title, 18.sp)
        Gap(4)
        MutedText(work.body, 13.sp)
        Gap(12)
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinkText(
                if (isPrivate) "Make Public 🌐" else "Make Private 🔒",
                modifier = Modifier
                    .clickable(onClick = onChangeVis)
                    .padding(vertical = 4.dp, horizontal = 6.dp),
                color = Ink
            )
            Spacer(Modifier.weight(1f))
            Text(
                "🗑️",
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable(onClick = onDelete)
                    .padding(4.dp)
            )
        }
    }
}

@Composable
private fun EmptyStudioCard(icon: String, title: String, subtitle: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .panel(CardWhite, 20.dp, bordered = true)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 32.sp)
        Gap(8)
        Heading(title, 18.sp)
        Gap(4)
        MutedText(subtitle, 13.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun MyStudioPreview() {
    WriteDrawTheme {
        MyStudioScreen()
    }
}
