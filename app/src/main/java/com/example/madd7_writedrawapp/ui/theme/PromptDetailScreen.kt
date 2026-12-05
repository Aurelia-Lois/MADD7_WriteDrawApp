package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.Amber
import com.example.madd7_writedrawapp.AmberSoft
import com.example.madd7_writedrawapp.CardDark
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.StrokeC
import com.example.madd7_writedrawapp.WriteDrawTheme

@Composable
fun PromptDetailScreen(
    promptId: String = "prompt_daily",
    viewModel: AppViewModel? = null,
    onBack: () -> Unit = {},
    onStart: (category: String, title: String) -> Unit = { _, _ -> }
) {
    val defaultPrompts = listOf(
        Prompt(
            id = "prompt_daily",
            title = Sample.DAILY_PROMPT,
            category = "Writing",
            durationMinutes = 30,
            difficulty = "Beginner",
            instructions = "Take a moment to sit quietly. Write freely without editing yourself.",
            isSaved = false,
            activeEntriesCount = 123
        )
    )
    val prompts = if (viewModel != null) {
        val p by viewModel.prompts.collectAsState()
        p
    } else {
        defaultPrompts
    }
    val prompt = prompts.find { it.id == promptId } ?: defaultPrompts.first()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Top Bar
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton("←", onBack)
            Text(
                "Prompt details", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            Box(
                Modifier
                    .width(40.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (prompt.isSaved) AmberSoft else CardWhite)
                    .border(1.dp, if (prompt.isSaved) AmberSoft else StrokeC, RoundedCornerShape(12.dp))
                    .clickable { viewModel?.toggleSavePrompt(prompt.id) },
                contentAlignment = Alignment.Center
            ) {
                Text("🔖", fontSize = 18.sp)
            }
        }

        Gap(16)

        // Banner Card
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardDark)
                .padding(16.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = prompt.coverResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    "${prompt.category.uppercase()} PROMPT",
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold
                )
            }

            Gap(16)
            Heading(prompt.title, 24.sp)
            Gap(12)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    practiceCountdown(prompt.durationMinutes),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(10.dp))
                MutedText("${prompt.difficulty}  ·  ${prompt.category}", 12.sp)
                Spacer(Modifier.weight(1f))
                RatingBadge("${prompt.activeEntriesCount} entries")
            }
        }

        Gap(16)

        // Instructions Card
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .padding(18.dp)
        ) {
            Heading("Practice Guide", 18.sp)
            Gap(8)
            Text(prompt.instructions, color = Ink, fontSize = 15.sp, lineHeight = 22.sp)
            Gap(14)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💡", fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                MutedText("Write without judgment. You can save privately to Vault or share publicly later.", 12.sp)
            }
        }

        Gap(24)

        AmberButton(
            text = "Start ${prompt.category} prompt ↗",
            onClick = { onStart(prompt.category, prompt.title) }
        )

        Gap(8)

        OutlineButton(
            text = if (prompt.isSaved) "Saved to bookmarks 🔖" else "Save prompt for later 🔖",
            onClick = { viewModel?.toggleSavePrompt(prompt.id) }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun PromptDetailPreview() {
    WriteDrawTheme { PromptDetailScreen() }
}
