package com.example.madd7_writedrawapp.ui.theme

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.madd7_writedrawapp.WriteDrawTheme
import androidx.compose.ui.text.style.TextAlign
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
import kotlinx.coroutines.delay
import java.io.InputStream
import java.util.UUID

data class StrokeLine(
    val path: Path,
    val color: Color,
    val strokeWidth: Float,
    val isEraser: Boolean = false
)

@Composable
fun DrawScreen(
    draftId: String? = null,
    initialPrompt: String = "Draw the quiet in an ordinary object",
    viewModel: AppViewModel? = null,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val drafts = if (viewModel != null) {
        val d by viewModel.drafts.collectAsState()
        d
    } else {
        emptyList()
    }
    val prefs = if (viewModel != null) {
        val p by viewModel.userPreferences.collectAsState()
        p
    } else {
        UserPreferences()
    }
    val existingDraft = remember(draftId) { drafts.find { it.id == draftId } }

    var draftKey by remember { mutableStateOf(existingDraft?.id ?: UUID.randomUUID().toString()) }
    var promptTitle by remember { mutableStateOf(existingDraft?.promptTitle ?: initialPrompt) }
    var title by remember { mutableStateOf(existingDraft?.title ?: "") }
    var description by remember { mutableStateOf(existingDraft?.description ?: "") }

    // Canvas Stroke State
    val pathsStack = remember { mutableStateListOf<StrokeLine>() }
    val redoStack = remember { mutableStateListOf<StrokeLine>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }

    // Drawing Tools
    var isEraser by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf(Ink) }
    var strokeWidth by remember { mutableFloatStateOf(8f) }
    var bgBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    // Color Palette
    val colorsList = listOf(
        Ink, Amber, Color(0xFFC84B31), Color(0xFF2D6A4F), Color(0xFF1D3557), Muted, Color.White
    )

    // Timer State
    var remainingSeconds by remember { mutableIntStateOf(1200) } // 20 minutes
    var isTimerRunning by remember { mutableStateOf(false) }
    var timerFinishedAlertShown by remember { mutableStateOf(false) }

    // Modals & Save State
    var showUnsavedDialog by remember { mutableStateOf(false) }
    var showVisibilityDialog by remember { mutableStateOf(false) }
    var savedWorkVisibility by remember { mutableStateOf<String?>(null) }
    var createdWorkId by remember { mutableStateOf<String?>(null) }
    var initialStrokesCount by remember { mutableIntStateOf(pathsStack.size) }

    // Image Import Launcher
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap: Bitmap? = BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    bgBitmap = bitmap.asImageBitmap()
                    Toast.makeText(context, "Image imported to canvas!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Timer countdown effect
    LaunchedEffect(isTimerRunning, remainingSeconds) {
        if (isTimerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0 && !timerFinishedAlertShown) {
                isTimerRunning = false
                timerFinishedAlertShown = true
                Toast.makeText(context, "⏰ Time's up! Drawing practice goal reached.", Toast.LENGTH_LONG).show()
            }
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    fun serializeDrawingData(): String {
        return "DRAWING_STROKES_COUNT_${pathsStack.size}"
    }

    fun handleBack() {
        if (pathsStack.size != initialStrokesCount || title.isNotBlank() || description.isNotBlank()) {
            showUnsavedDialog = true
        } else {
            onBack()
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        // Top Navigation Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton("←", onClick = { handleBack() })
            Text(
                "Drawing Workspace", Modifier.weight(1f),
                color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )

            // Timer Display
            Box(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isTimerRunning) AmberSoft else ChipBg)
                    .clickable { isTimerRunning = !isTimerRunning }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isTimerRunning) "⏸" else "▶", fontSize = 12.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(timeFormatted, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
            }
        }

        Gap(10)

        // Prompt Bar
        Column(Modifier.fillMaxWidth().panel(CardDark).padding(12.dp)) {
            LinkText("DRAWING PROMPT", 10.sp, color = Muted)
            Gap(2)
            Heading(promptTitle, 15.sp)
        }

        Gap(8)

        // Title Input
        TextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("Title of your artwork…", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Muted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = transparentFieldColors()
        )

        Gap(6)

        // Drawing Canvas View
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .panel(CardWhite, 20.dp, bordered = true)
                .clip(RoundedCornerShape(20.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isEraser, selectedColor, strokeWidth) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                redoStack.clear()
                                val newPath = Path().apply { moveTo(offset.x, offset.y) }
                                currentPath = newPath
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                currentPath?.let { p ->
                                    val currentPos = change.position
                                    p.lineTo(currentPos.x, currentPos.y)
                                }
                            },
                            onDragEnd = {
                                currentPath?.let { p ->
                                    pathsStack.add(
                                        StrokeLine(
                                            path = p,
                                            color = if (isEraser) CardWhite else selectedColor,
                                            strokeWidth = strokeWidth,
                                            isEraser = isEraser
                                        )
                                    )
                                }
                                currentPath = null
                            }
                        )
                    }
            ) {
                // Background image if loaded
                bgBitmap?.let { bitmap ->
                    drawImage(bitmap)
                }

                // Render existing stroke lines
                pathsStack.forEach { line ->
                    drawPath(
                        path = line.path,
                        color = line.color,
                        style = Stroke(
                            width = line.strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Render current active stroke line
                currentPath?.let { p ->
                    drawPath(
                        path = p,
                        color = if (isEraser) CardWhite else selectedColor,
                        style = Stroke(
                            width = strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }

        Gap(10)

        // Tools Controls Bar
        Column(
            Modifier
                .fillMaxWidth()
                .panel(CardDark, 16.dp)
                .padding(10.dp)
        ) {
            // Row 1: Tool toggles, Undo/Redo, Image Import
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Brush Toggle
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (!isEraser) AmberSoft else CardWhite)
                        .border(1.dp, if (!isEraser) Amber else StrokeC, CircleShape)
                        .clickable { isEraser = false },
                    contentAlignment = Alignment.Center
                ) { Text("🖌️", fontSize = 16.sp) }

                // Eraser Toggle
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isEraser) AmberSoft else CardWhite)
                        .border(1.dp, if (isEraser) Amber else StrokeC, CircleShape)
                        .clickable { isEraser = true },
                    contentAlignment = Alignment.Center
                ) { Text("🧽", fontSize = 16.sp) }

                // Image Import
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CardWhite)
                        .border(1.dp, StrokeC, CircleShape)
                        .clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) { Text("🖼️", fontSize = 16.sp) }

                Spacer(Modifier.weight(1f))

                // Undo
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (pathsStack.isNotEmpty()) CardWhite else ChipBg)
                        .border(1.dp, StrokeC, CircleShape)
                        .clickable(enabled = pathsStack.isNotEmpty()) {
                            val last = pathsStack.removeLastOrNull()
                            if (last != null) redoStack.add(last)
                        },
                    contentAlignment = Alignment.Center
                ) { Text("↩️", fontSize = 14.sp) }

                // Redo
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (redoStack.isNotEmpty()) CardWhite else ChipBg)
                        .border(1.dp, StrokeC, CircleShape)
                        .clickable(enabled = redoStack.isNotEmpty()) {
                            val next = redoStack.removeLastOrNull()
                            if (next != null) pathsStack.add(next)
                        },
                    contentAlignment = Alignment.Center
                ) { Text("↪️", fontSize = 14.sp) }
            }

            Gap(8)

            // Row 2: Color Palette
            if (!isEraser) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colorsList.forEach { color ->
                        val selected = selectedColor == color
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Amber else StrokeC,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }
                Gap(6)
            }

            // Row 3: Brush Size Slider
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Size:", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = strokeWidth,
                    onValueChange = { strokeWidth = it },
                    valueRange = 2f..40f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = Ink,
                        activeTrackColor = Amber,
                        inactiveTrackColor = StrokeC
                    )
                )
            }
        }

        Gap(12)

        // Actions Row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Save Draft Action
            OutlineButton(
                text = "Save draft",
                onClick = {
                    viewModel?.saveDraft(
                        DraftItem(
                            id = draftKey,
                            promptTitle = promptTitle,
                            promptCategory = "Drawing",
                            title = title,
                            description = description,
                            body = "",
                            drawingData = serializeDrawingData(),
                            durationMinutes = 20,
                            elapsedSeconds = 1200 - remainingSeconds
                        )
                    )
                    initialStrokesCount = pathsStack.size
                    Toast.makeText(context, "Drawing draft saved!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f)
            )

            // Submit / Publish Action
            AmberButton(
                text = "Submit work ↗",
                onClick = { showVisibilityDialog = true },
                modifier = Modifier.weight(1.2f)
            )
        }
    }

    // Modal Dialogs
    if (showUnsavedDialog) {
        ConfirmationDialog(
            title = "Discard unsaved drawing?",
            message = "You have unsaved strokes on your canvas. Are you sure you want to leave?",
            confirmLabel = "Discard & Leave",
            cancelLabel = "Keep Drawing",
            onConfirm = {
                showUnsavedDialog = false
                onBack()
            },
            onDismiss = { showUnsavedDialog = false }
        )
    }

    if (showVisibilityDialog) {
        SaveVisibilityDialog(
            initialVisibility = prefs.defaultVisibility,
            onConfirm = { visibility ->
                showVisibilityDialog = false
                val newWork = viewModel?.submitWork(
                    title = title.ifBlank { "Untitled Artwork" },
                    body = description.ifBlank { "Drawing practice item." },
                    drawingData = serializeDrawingData(),
                    promptTitle = promptTitle,
                    promptCategory = "Drawing",
                    visibility = visibility,
                    attachments = emptyList()
                ) ?: WorkItem(
                    id = "work_temp",
                    author = "@joy",
                    title = title.ifBlank { "Untitled Artwork" },
                    body = description.ifBlank { "Drawing practice item." },
                    timestamp = "Today",
                    visibility = visibility
                )
                viewModel?.deleteDraft(draftKey)
                createdWorkId = newWork.id
                savedWorkVisibility = visibility
            },
            onDismiss = { showVisibilityDialog = false }
        )
    }

    savedWorkVisibility?.let { visibility ->
        SuccessConfirmationModal(
            visibility = visibility,
            onViewWork = {
                val workId = createdWorkId ?: ""
                savedWorkVisibility = null
                viewModel?.navigateTo(Screen.WorkDetail(workId))
            },
            onDone = {
                savedWorkVisibility = null
                viewModel?.selectTab(0)
            }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0, widthDp = 390, heightDp = 844)
@Composable
private fun DrawPreview() {
    WriteDrawTheme { DrawScreen() }
}
