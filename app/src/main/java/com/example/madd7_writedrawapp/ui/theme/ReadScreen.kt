package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.*

@Composable
fun ReadScreen(
    work: Work = Sample.maya,
    onBack: () -> Unit = {},
    onSubmitRating: (Int) -> Unit = {},
    onShare: () -> Unit = {}
) {
    var stars by remember { mutableStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton("←", onBack)
            Text(
                "Read & rate", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(40.dp))
        }
        Gap(16)

        Column(Modifier.fillMaxWidth().panel(CardWhite, 20.dp, bordered = true).padding(18.dp)) {
            MutedText(work.author)
            Gap(6)
            Text(work.title, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.padding(top = 8.dp).width(40.dp).height(3.dp).background(Amber))
            Gap(14)
            Text(work.body, color = Ink, fontSize = 15.sp, lineHeight = 22.sp)
        }
        Gap(16)

        Column(
            Modifier.fillMaxWidth().panel(CardDark).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Heading("Rate this work", 18.sp)
            Gap(8)
            Row {
                (1..5).forEach { i ->
                    Text(
                        "★",
                        modifier = Modifier.clickable { stars = i }.padding(4.dp),
                        color = if (i <= stars) Amber else Color(0xFFCFC9BC),
                        fontSize = 36.sp
                    )
                }
            }
            Gap(10)
            AmberButton("Submit rating", { onSubmitRating(stars) })
            Gap(8)
            OutlineButton("Share", onShare)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun ReadPreview() {
    MADD7_WriteDrawAppTheme { ReadScreen() }
}