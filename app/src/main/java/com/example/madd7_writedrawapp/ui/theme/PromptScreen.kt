package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.*

@Composable
fun PromptsScreen(
    viewModel: AppViewModel? = null,
    onSearch: (String) -> Unit = {},
    onChip: (String) -> Unit = {},
    onFilter: (String) -> Unit = {},
    onSavedLink: () -> Unit = {},
    onStartPrompt: () -> Unit = {},
    onViewPrompt: (mode: String, promptId: String) -> Unit = { _, _ -> },
    onToggleSave: (promptId: String, saved: Boolean) -> Unit = { _, _ -> }
) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedTimeFilter by remember { mutableStateOf("Any time") }
    var selectedLevelFilter by remember { mutableStateOf("Any level") }
    var onlySavedFilter by remember { mutableStateOf(false) }

    val defaultPrompts = remember {
        listOf(
            Prompt("prompt_daily", Sample.DAILY_PROMPT, "Writing", 720, "Beginner", "Writing guide...", false, 123),
            Prompt("prompt_quiet", "Draw the quiet in an ordinary object", "Drawing", 1440, "Beginner", "Drawing guide...", true, 84),
            Prompt("prompt_letter", "A letter to your future self", "Writing", 720, "Intermediate", "Letter guide...", false, 42),
            Prompt("prompt_window", "Capture the light coming through a window", "Drawing", 1440, "Beginner", "Light guide...", false, 95),
            Prompt("prompt_sound", "Describe a sound from your childhood", "Writing", 720, "Beginner", "Sound guide...", true, 67)
        )
    }

    val promptsList = if (viewModel != null) {
        val stateList by viewModel.prompts.collectAsState()
        stateList
    } else {
        defaultPrompts
    }

    val savedCount = promptsList.count { it.isSaved }

    val filteredPrompts = remember(promptsList, query, selectedCategory, selectedTimeFilter, selectedLevelFilter, onlySavedFilter) {
        PromptFilter.filter(
            prompts = promptsList,
            query = query,
            category = selectedCategory,
            timeFilter = selectedTimeFilter,
            levelFilter = selectedLevelFilter,
            onlySaved = onlySavedFilter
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
                "Prompt library", Modifier.weight(1f),
                color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold
            )
            CircleIconButton("🔍") { focus.requestFocus() }
        }
        Gap(16)

        // Search box
        Row(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 16.dp, bordered = true)
                .padding(start = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔍")
            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).focusRequester(focus),
                placeholder = { Text("Search a feeling, subject or idea", fontSize = 14.sp, color = Muted) },
                singleLine = true,
                colors = transparentFieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onSearch(query)
                })
            )
            if (query.isNotEmpty()) {
                Text(
                    "✕",
                    color = Muted,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clickable { query = "" }
                        .padding(8.dp)
                )
            }
        }
        Gap(14)
        ChipRow { category ->
            selectedCategory = category
            onChip(category)
        }
        Gap(12)

        // Filters row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            PillChip(
                if (selectedTimeFilter == "Any time") "⌄ Any time" else selectedTimeFilter,
                selectedTimeFilter != "Any time"
            ) {
                selectedTimeFilter = when (selectedTimeFilter) {
                    "Any time" -> "12:00"
                    "12:00" -> "24:00"
                    else -> "Any time"
                }
                onFilter(selectedTimeFilter)
            }

            PillChip(
                if (selectedLevelFilter == "Any level") "⌄ Any level" else selectedLevelFilter,
                selectedLevelFilter != "Any level"
            ) {
                selectedLevelFilter = when (selectedLevelFilter) {
                    "Any level" -> "Beginner"
                    "Beginner" -> "Intermediate"
                    else -> "Any level"
                }
                onFilter(selectedLevelFilter)
            }

            LinkText(
                "🔖 Saved · $savedCount",
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (onlySavedFilter) AmberSoft else ChipBg)
                    .clickable {
                        onlySavedFilter = !onlySavedFilter
                        onSavedLink()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                color = if (onlySavedFilter) Ink else Muted
            )
        }
        Gap(16)

        // Featured Daily Prompt (hidden when any search or filter is active)
        val noFiltersActive = !onlySavedFilter &&
            query.isBlank() &&
            selectedCategory == "All" &&
            selectedTimeFilter == "Any time" &&
            selectedLevelFilter == "Any level"
        if (noFiltersActive) {
            val dailyPrompt = if (viewModel != null) {
                val prompts by viewModel.prompts.collectAsState()
                prompts.find { it.id == "prompt_daily" }
            } else null
            val dailyCoverResId = dailyPrompt?.coverResId ?: com.example.madd7_writedrawapp.R.drawable.cover_feeling
            val dailyDuration = dailyPrompt?.durationMinutes ?: 720

            Column(Modifier.fillMaxWidth().panel(CardDark).padding(14.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Image(
                        painter = painterResource(id = dailyCoverResId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Gap(12)
                LinkText("THE DAILY PRACTICE", 10.sp, color = Muted)
                Gap(4)
                Heading(Sample.DAILY_PROMPT, 22.sp)
                Gap(6)
                MutedText("Writing  ·  ${practiceCountdown(dailyDuration)}  ·  Beginner  ·  123 active entries", 12.sp)
                Gap(14)
                AmberButton("Start prompt ↗", onStartPrompt)
            }
            Gap(22)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading("A little inspiration", 18.sp, Modifier.weight(1f))
            MutedText("${filteredPrompts.size} prompts", 12.sp)
        }
        Gap(10)

        if (filteredPrompts.isEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .panel(CardWhite, 20.dp, bordered = true)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🔍", fontSize = 32.sp)
                Gap(10)
                Heading("No prompts found", 18.sp)
                Gap(4)
                MutedText(
                    "Try adjusting your search terms or filters to find more inspiration.",
                    13.sp
                )
                Gap(14)
                OutlineButton(
                    text = "Clear filters",
                    onClick = {
                        query = ""
                        selectedCategory = "All"
                        selectedTimeFilter = "Any time"
                        selectedLevelFilter = "Any level"
                        onlySavedFilter = false
                    }
                )
            }
        } else {
            filteredPrompts.forEach { prompt ->
                PromptItem(
                    prompt = prompt,
                    onView = { onViewPrompt(prompt.category, prompt.id) },
                    onToggle = { isSaved ->
                        if (viewModel != null) {
                            viewModel.toggleSavePrompt(prompt.id)
                        } else {
                            onToggleSave(prompt.id, isSaved)
                        }
                    }
                )
                Gap(10)
            }
        }
    }
}

@Composable
private fun PromptItem(
    prompt: Prompt,
    onView: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .panel(CardWhite, 20.dp, bordered = true)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(id = prompt.coverResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Heading(prompt.title, 16.sp)
            Gap(4)
            MutedText("${prompt.category}  ·  ${practiceCountdown(prompt.durationMinutes)}  ·  ${prompt.difficulty}", 12.sp)
            Gap(6)
            LinkText("View prompt →", modifier = Modifier.clickable(onClick = onView))
        }
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (prompt.isSaved) AmberSoft else Bg)
                .border(1.dp, if (prompt.isSaved) AmberSoft else StrokeC, RoundedCornerShape(14.dp))
                .clickable { onToggle(!prompt.isSaved) },
            contentAlignment = Alignment.Center
        ) { Text("🔖", fontSize = 18.sp) }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun PromptsPreview() {
    MADD7_WriteDrawAppTheme { PromptsScreen() }
}
