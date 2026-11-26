package com.example.madd7_writedrawapp.ui.theme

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.*

@Composable
fun FeedScreen(
    onSearch: () -> Unit = {},
    onChip: (String) -> Unit = {},
    onRead: (Work) -> Unit = {},
    onShare: (Work) -> Unit = {}
) {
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
            CircleIconButton("🔍", onSearch)
        }
        Gap(2)
        MutedText("Small moments. Different ways of seeing.")
        Gap(14)
        ChipRow(onChip)
        Gap(16)
        Row {
            LinkText("DISCOVER PUBLIC WORK", 11.sp, Modifier.weight(1f), Muted)
            LinkText("For you ⌄", 12.sp, color = Ink)
        }
        Gap(10)

        // card 1 : writing
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .clickable { onRead(Sample.maya) }
                .padding(16.dp)
        ) {
            PostHeader("M", Amber, "@maya", "October 14  ·  Writing", "4.3 ★") { onShare(Sample.maya) }
            Gap(14)
            Heading(Sample.maya.title, 24.sp)
            Box(Modifier.padding(top = 6.dp).width(40.dp).height(3.dp).background(Amber))
            Gap(12)
            Text(Sample.maya.body, color = Ink, fontSize = 15.sp, lineHeight = 21.sp)
            Gap(12)
            LinkText("Inspired by: Write about a feeling you long for yet already experience", 12.sp)
            Gap(10)
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinkText("Read & rate", modifier = Modifier.weight(1f).padding(4.dp), color = Ink)
                LinkText("↗", 16.sp)
            }
        }

        Gap(12)

        // card 2 : drawing
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 20.dp, bordered = true)
                .clickable { onRead(Sample.ari) }
                .padding(16.dp)
        ) {
            PostHeader("A", AmberSoft, "@ari", "October 15  ·  Drawing", "4.7 ★") { onShare(Sample.ari) }
            Gap(12)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ArtBrush)
            )
            Gap(12)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Heading(Sample.ari.title, 22.sp, Modifier.weight(1f))
                LinkText("↗", 16.sp)
            }
            Gap(6)
            LinkText("Prompt: Draw the quiet in an ordinary object", 12.sp)
            Gap(8)
            LinkText("View & rate artwork →", modifier = Modifier.padding(4.dp), color = Ink)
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
    MADD7_WriteDrawAppTheme { FeedScreen() }
}