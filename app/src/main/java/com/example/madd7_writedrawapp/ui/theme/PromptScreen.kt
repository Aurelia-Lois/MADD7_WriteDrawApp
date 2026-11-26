package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.*

@Composable
fun PromptsScreen(
    onSearch: (String) -> Unit = {},
    onChip: (String) -> Unit = {},
    onFilter: (String) -> Unit = {},
    onSavedLink: () -> Unit = {},
    onStartPrompt: () -> Unit = {},
    onViewPrompt: (mode: String, prompt: String) -> Unit = { _, _ -> },
    onToggleSave: (prompt: String, saved: Boolean) -> Unit = { _, _ -> }
) {
    val focus = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }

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

        // search box
        Row(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 16.dp, bordered = true)
                .padding(start = 14.dp),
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
                keyboardActions = KeyboardActions(onSearch = { onSearch(query) })
            )
        }
        Gap(14)
        ChipRow(onChip)
        Gap(12)

        // filters
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            PillChip("⌄  Any time", false) { onFilter("Any time") }
            PillChip("⌄  Any level", false) { onFilter("Any level") }
            LinkText("🔖 Saved · 8", modifier = Modifier.clickable(onClick = onSavedLink).padding(6.dp))
        }
        Gap(16)

        // featured prompt
        Column(Modifier.fillMaxWidth().panel(CardDark).padding(14.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BannerBrush)
            )
            Gap(12)
            LinkText("THE DAILY PRACTICE", 10.sp, color = Muted)
            Gap(4)
            Heading(Sample.DAILY_PROMPT, 22.sp)
            Gap(6)
            MutedText("Writing  ·  30 MIN  ·  Beginner  ·  123 active entries", 12.sp)
            Gap(14)
            AmberButton("Start prompt ↗", onStartPrompt)
        }

        Gap(22)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading("A little inspiration", 18.sp, Modifier.weight(1f))
            MutedText("32 prompts", 12.sp)
        }
        Gap(10)
        PromptItem(
            "Draw the quiet in an ordinary object", "Drawing  ·  20 MIN  ·  Beginner",
            initiallySaved = true,
            onView = { onViewPrompt("Draw", "Draw the quiet in an ordinary object") },
            onToggle = { onToggleSave("Draw the quiet in an ordinary object", it) }
        )
        Gap(10)
        PromptItem(
            "A letter to your future self", "Writing  ·  15 MIN  ·  Intermediate",
            initiallySaved = false,
            onView = { onViewPrompt("Write", "A letter to your future self") },
            onToggle = { onToggleSave("A letter to your future self", it) }
        )
    }
}

@Composable
private fun PromptItem(
    title: String,
    meta: String,
    initiallySaved: Boolean,
    onView: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    var saved by remember { mutableStateOf(initiallySaved) }
    Row(
        Modifier.fillMaxWidth().panel(CardWhite, 20.dp, bordered = true).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Heading(title, 16.sp)
            Gap(4)
            MutedText(meta, 12.sp)
            Gap(6)
            LinkText("View prompt →", modifier = Modifier.clickable(onClick = onView))
        }
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (saved) AmberSoft else Bg)
                .border(1.dp, if (saved) AmberSoft else StrokeC, RoundedCornerShape(14.dp))
                .clickable {
                    saved = !saved
                    onToggle(saved)
                },
            contentAlignment = Alignment.Center
        ) { Text("🔖", fontSize = 20.sp) }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun PromptsPreview() {
    MADD7_WriteDrawAppTheme { PromptsScreen() }
}