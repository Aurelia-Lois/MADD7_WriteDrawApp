package com.example.madd7_writedrawapp.ui.theme


import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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

/** Write / Draw screen. onSave returns true when the entry was accepted (then the box is cleared). */
@Composable
fun WriteScreen(
    mode: String = "Write",
    prompt: String = Sample.DAILY_PROMPT,
    onBack: () -> Unit = {},
    onSave: (String) -> Boolean = { false },
    onShare: (String) -> Unit = {}
) {
    var entry by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton("←", onBack)
            Text(
                mode, Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(40.dp))
        }
        Gap(16)

        Column(Modifier.fillMaxWidth().panel(CardDark).padding(16.dp)) {
            LinkText("TODAY’S PROMPT", 10.sp, color = Muted)
            Gap(4)
            Heading(prompt, 20.sp)
        }
        Gap(14)

        TextField(
            value = entry,
            onValueChange = { entry = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, StrokeC, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    if (mode == "Draw") "Describe the drawing you’re making…"
                    else "Start here — let the words out…",
                    color = Muted
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink,
                cursorColor = Amber
            )
        )
        Gap(14)
        AmberButton("Save entry", { if (onSave(entry)) entry = "" })
        Gap(8)
        OutlineButton("Share", { onShare(entry) })
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun WritePreview() {
    MADD7_WriteDrawAppTheme { WriteScreen() }
}