package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.Amber
import com.example.madd7_writedrawapp.AmberSoft
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun FeedScreen(
    viewModel: AppViewModel? = null,
    onSearch: () -> Unit = {},
    onChip: (String) -> Unit = {},
    onRead: (WorkItem) -> Unit = {},
    onShare: (WorkItem) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf("For you") }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val defaultPublicWorks = remember {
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
            ),
            WorkItem(
                id = "work_ari",
                author = "@ari",
                authorAvatarLetter = "A",
                title = Sample.ari.title,
                body = "A sketch exploring shadows on a porcelain coffee mug.",
                drawingData = "SAMPLE_ART_ARI",
                promptTitle = "Draw the quiet in an ordinary object",
                promptCategory = "Drawing",
                timestamp = "October 15",
                visibility = "PUBLIC",
                ratingSum = 47,
                ratingCount = 10
            )
        )
    }

    val worksList = if (viewModel != null) {
        val allWorks by viewModel.works.collectAsState()
        allWorks
    } else {
        defaultPublicWorks
    }

    val publicWorks = remember(worksList, searchQuery, selectedCategory, sortOrder) {
        FeedFilter.filterAndSort(
            works = worksList,
            query = searchQuery,
            category = selectedCategory,
            sortOrder = sortOrder
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Made & shared", Modifier.weight(1f),
                color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold
            )
            CircleIconButton("🔍") {
                showSearchBar = !showSearchBar
                if (!showSearchBar) {
                    searchQuery = ""
                }
                onSearch()
            }
        }
        Gap(2)
        MutedText("Small moments. Different ways of seeing.")

        if (showSearchBar) {
            Gap(12)
            Row(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 16.dp, bordered = true)
                    .padding(start = 14.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔍")
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search works, authors, or prompts", fontSize = 14.sp, color = Muted) },
                    singleLine = true,
                    colors = transparentFieldColors(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    })
                )
                if (searchQuery.isNotEmpty()) {
                    Text(
                        "✕",
                        color = Muted,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .clickable { searchQuery = "" }
                            .padding(8.dp)
                    )
                }
            }
        }

        Gap(14)
        ChipRow { category ->
            selectedCategory = category
            onChip(category)
        }
        Gap(16)
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinkText("DISCOVER PUBLIC WORK", 11.sp, Modifier.weight(1f), Muted)
            LinkText(
                "$sortOrder ⌄",
                12.sp,
                color = Ink,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        sortOrder = if (sortOrder == "For you") "Top rated" else "For you"
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        Gap(10)

        if (publicWorks.isEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 20.dp, bordered = true)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🗂️", fontSize = 32.sp)
                Gap(10)
                Heading("No public works found", 18.sp)
                Gap(4)
                MutedText(
                    if (searchQuery.isNotBlank()) "No public works matched \"$searchQuery\"."
                    else "Be the first to share a piece with the community feed!",
                    13.sp
                )
            }
        } else {
            publicWorks.forEach { work ->
                val isDrawing = work.drawingData != null || work.promptCategory == "Drawing"

                Column(
                    Modifier
                        .fillMaxWidth()
                        .panel(CardWhite, 20.dp, bordered = true)
                        .clickable { onRead(work) }
                        .padding(16.dp)
                ) {
                    PostHeader(
                        letter = work.authorAvatarLetter,
                        color = if (work.authorAvatarLetter == "M") Amber else AmberSoft,
                        name = work.author,
                        meta = "${work.timestamp}  ·  ${work.promptCategory ?: if (isDrawing) "Drawing" else "Writing"}",
                        rating = work.ratingDisplay
                    ) { onShare(work) }

                    Gap(14)

                    if (work.imageResId != null) {
                        Image(
                            painter = painterResource(id = work.imageResId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Gap(12)
                    } else if (isDrawing) {
                        DrawingPreviewCanvas(
                            drawingData = work.drawingData,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Gap(12)
                    }

                    Heading(work.title, 22.sp)

                    if (!isDrawing) {
                        Box(Modifier.padding(top = 6.dp).width(40.dp).height(3.dp).background(Amber))
                        Gap(12)
                        Text(work.body, color = Ink, fontSize = 15.sp, lineHeight = 21.sp)
                    }

                    if (!work.promptTitle.isNullOrBlank()) {
                        Gap(12)
                        LinkText("Inspired by: ${work.promptTitle}", 12.sp)
                    }

                    Gap(10)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinkText(
                            if (isDrawing) "View & rate artwork →" else "Read & rate →",
                            modifier = Modifier.weight(1f).padding(4.dp),
                            color = Ink
                        )
                        LinkText("↗", 16.sp)
                    }
                }
                Gap(12)
            }
        }
    }
}

@Composable
private fun PostHeader(
    letter: String,
    color: androidx.compose.ui.graphics.Color,
    name: String,
    meta: String,
    rating: String,
    onMore: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(letter, color)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = Ink, fontWeight = FontWeight.Bold)
            MutedText(meta, 12.sp)
        }
        RatingBadge(rating)
        Box(
            Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onMore),
            contentAlignment = Alignment.Center
        ) { Text("•••", color = Ink) }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun FeedPreview() {
    WriteDrawTheme { FeedScreen() }
}
