package com.example.madd7_writedrawapp.ui.theme

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madd7_writedrawapp.Amber
import com.example.madd7_writedrawapp.AmberSoft
import com.example.madd7_writedrawapp.AmberText
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.ChipBg
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.StrokeC

val LocalHighContrast = compositionLocalOf { false }

// ---------- shapes / brushes ----------
@Composable
fun Modifier.panel(color: Color, radius: Dp = 24.dp, bordered: Boolean = false): Modifier {
    val highContrast = LocalHighContrast.current
    val shape = RoundedCornerShape(radius)
    var m = this.clip(shape).background(color)
    if (bordered || highContrast) {
        m = m.border(
            width = if (highContrast) 1.5.dp else 1.dp,
            color = if (highContrast) Ink else StrokeC,
            shape = shape
        )
    }
    return m
}

/** Stand-ins for the painted artwork in the design. */
val BannerBrush = Brush.verticalGradient(listOf(Color(0xFFF3E6C4), Color(0xFFB8542C)))
val ArtBrush = Brush.verticalGradient(listOf(Color(0xFFE9E4D2), Color(0xFFB9A77F)))

@Composable
fun Gap(height: Int) = Spacer(Modifier.height(height.dp))

// ---------- text ----------
@Composable
fun Heading(text: String, size: TextUnit = 20.sp, modifier: Modifier = Modifier) =
    Text(text, modifier, color = Ink, fontSize = size, fontWeight = FontWeight.Bold, lineHeight = size * 1.2f)

@Composable
fun MutedText(text: String, size: TextUnit = 13.sp, modifier: Modifier = Modifier) {
    val highContrast = LocalHighContrast.current
    Text(text, modifier, color = if (highContrast) Ink else Muted, fontSize = size)
}

@Composable
fun LinkText(text: String, size: TextUnit = 13.sp, modifier: Modifier = Modifier, color: Color = AmberText) =
    Text(text, modifier, color = color, fontSize = size, fontWeight = FontWeight.Bold)

/**
 * Renders serialized vector strokes (`DRAW_V1|...`) or falls back to the decorative ArtBrush
 * for sample/legacy placeholder entries.
 */
@Composable
fun DrawingPreviewCanvas(drawingData: String?, modifier: Modifier = Modifier) {
    val strokes = remember(drawingData) { DrawingSerializer.deserialize(drawingData) }
    if (strokes.isEmpty()) {
        Box(
            modifier = modifier.background(ArtBrush),
            contentAlignment = Alignment.Center
        ) {
            Text("🎨 Artwork Canvas", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    } else {
        Canvas(
            modifier = modifier
                .background(CardWhite)
        ) {
            val w = size.width
            val h = size.height
            strokes.forEach { stroke ->
                val path = Path().apply {
                    stroke.points.forEachIndexed { idx, (nx, ny) ->
                        val px = nx * w
                        val py = ny * h
                        if (idx == 0) moveTo(px, py) else lineTo(px, py)
                    }
                }
                drawPath(
                    path = path,
                    color = if (stroke.isEraser) CardWhite else Color(stroke.colorArgb.toInt()),
                    style = Stroke(
                        width = (stroke.strokeWidth * (w / 350f)).coerceAtLeast(1.5f),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

// ---------- chips ----------
@Composable
fun PillChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) Ink else ChipBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        color = if (selected) Color.White else Muted,
        fontSize = 14.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
    )
}

/** All / Writing / Drawing. Keeps its own selected state; reports changes through onSelected. */
@Composable
fun ChipRow(onSelected: (String) -> Unit = {}) {
    val options = listOf("All", "Writing", "Drawing")
    var selected by remember { mutableStateOf("All") }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            PillChip(option, option == selected) {
                selected = option
                onSelected(option)
            }
        }
    }
}

// ---------- buttons ----------
@Composable
fun AmberButton(text: String, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Amber)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(CardWhite)
            .border(1.5.dp, Ink, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CircleIconButton(icon: String, onClick: () -> Unit = {}) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(CardWhite)
            .border(1.dp, StrokeC, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(icon, fontSize = 16.sp, color = Ink)
    }
}

@Composable
fun RatingBadge(text: String) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AmberSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold
    )
}

@Composable
fun Avatar(letter: String, color: Color, size: Dp = 40.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(letter, color = Ink, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun transparentFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    focusedTextColor = Ink,
    unfocusedTextColor = Ink,
    cursorColor = Amber
)

// ---------- bottom navigation ----------
private val tabs = listOf("🏠" to "Home", "✨" to "Prompts", "🗂️" to "Feed", "📊" to "Streak")

@Composable
fun BottomNavBar(selected: Int, onSelect: (Int) -> Unit = {}) {
    Row(
        Modifier
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
            .fillMaxWidth()
            .panel(CardWhite, 30.dp, bordered = true)
            .padding(4.dp)
    ) {
        tabs.forEachIndexed { index, (icon, label) ->
            Column(
                Modifier
                    .weight(1f)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (index == selected) AmberSoft else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(icon, fontSize = 20.sp)
                Text(label, fontSize = 11.sp, color = Ink)
            }
        }
    }
}

// ---------- dialogs & modals ----------
@Composable
fun SaveVisibilityDialog(
    initialVisibility: String = "PRIVATE",
    onConfirm: (visibility: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedVisibility by remember { mutableStateOf(initialVisibility) }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 24.dp, bordered = true)
                .padding(20.dp)
        ) {
            Heading("Save & Publish Options", 20.sp)
            Gap(6)
            MutedText("Choose how you'd like to store your work.", 13.sp)
            Gap(16)

            // Private Option
            Row(
                Modifier
                    .fillMaxWidth()
                    .panel(if (selectedVisibility == "PRIVATE") AmberSoft else ChipBg, 16.dp, bordered = true)
                    .clickable { selectedVisibility = "PRIVATE" }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔒", fontSize = 22.sp)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Private (Vault)", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                    MutedText("Saved to your personal vault only. Excluded from community feed.", 12.sp)
                }
            }

            Gap(10)

            // Public Option
            Row(
                Modifier
                    .fillMaxWidth()
                    .panel(if (selectedVisibility == "PUBLIC") AmberSoft else ChipBg, 16.dp, bordered = true)
                    .clickable { selectedVisibility = "PUBLIC" }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🌐", fontSize = 22.sp)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Public (Community Feed)", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                    MutedText("Shared with the community. Everyone can discover and rate it.", 12.sp)
                }
            }

            Gap(20)

            AmberButton(
                text = if (selectedVisibility == "PRIVATE") "Save to Vault" else "Publish to Feed",
                onClick = { onConfirm(selectedVisibility) }
            )
            Gap(8)
            OutlineButton("Cancel", onClick = onDismiss)
        }
    }
}

@Composable
fun SuccessConfirmationModal(
    visibility: String,
    onViewWork: () -> Unit,
    onDone: () -> Unit
) {
    val isPrivate = visibility == "PRIVATE"
    androidx.compose.ui.window.Dialog(onDismissRequest = onDone) {
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 24.dp, bordered = true)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AmberSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(if (isPrivate) "🔒" else "✨", fontSize = 28.sp)
            }
            Gap(14)
            Heading(if (isPrivate) "Saved to Vault!" else "Published to Community!", 20.sp)
            Gap(6)
            MutedText(
                if (isPrivate) "Your work has been saved privately to your Vault."
                else "Your work is now live on the community feed!",
                13.sp
            )
            Gap(20)
            AmberButton("View work", onClick = onViewWork)
            Gap(8)
            OutlineButton("Done", onClick = onDone)
        }
    }
}

@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String = "Confirm",
    cancelLabel: String = "Cancel",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardWhite, 24.dp, bordered = true)
                .padding(20.dp)
        ) {
            Heading(title, 20.sp)
            Gap(6)
            MutedText(message, 13.sp)
            Gap(20)
            AmberButton(confirmLabel, onClick = onConfirm)
            Gap(8)
            OutlineButton(cancelLabel, onClick = onDismiss)
        }
    }
}
