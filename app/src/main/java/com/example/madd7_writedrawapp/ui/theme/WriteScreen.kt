package com.example.madd7_writedrawapp.ui.theme

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.madd7_writedrawapp.CardDark
import com.example.madd7_writedrawapp.CardWhite
import com.example.madd7_writedrawapp.ChipBg
import com.example.madd7_writedrawapp.Ink
import com.example.madd7_writedrawapp.Muted
import com.example.madd7_writedrawapp.AmberSoft
import com.example.madd7_writedrawapp.WriteDrawTheme
import kotlinx.coroutines.delay
import java.util.UUID

@Composable
fun WriteScreen(
    draftId: String? = null,
    initialPrompt: String = Sample.DAILY_PROMPT,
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
    val prompts = if (viewModel != null) {
        val p by viewModel.prompts.collectAsState()
        p
    } else {
        emptyList()
    }
    val existingDraft = remember(draftId) { drafts.find { it.id == draftId } }

    var draftKey by remember { mutableStateOf(existingDraft?.id ?: UUID.randomUUID().toString()) }
    var promptTitle by remember { mutableStateOf(existingDraft?.promptTitle ?: initialPrompt) }
    var title by remember { mutableStateOf(existingDraft?.title ?: "") }
    var description by remember { mutableStateOf(existingDraft?.description ?: "") }
    var body by remember { mutableStateOf(existingDraft?.body ?: "") }
    var attachments by remember { mutableStateOf(existingDraft?.attachments ?: emptyList()) }

    val matchedPrompt = prompts.find { it.title == (existingDraft?.promptTitle ?: initialPrompt) }
    val totalDurationMinutes = resolvePracticeDurationMinutes(
        draftDurationMinutes = existingDraft?.durationMinutes,
        promptDurationMinutes = matchedPrompt?.durationMinutes
    )
    val totalDurationSeconds = totalDurationMinutes * 60
    var remainingSeconds by remember {
        mutableIntStateOf((totalDurationSeconds - (existingDraft?.elapsedSeconds ?: 0)).coerceAtLeast(0))
    }
    var isTimerRunning by remember { mutableStateOf(true) }
    var timerFinishedAlertShown by remember { mutableStateOf(remainingSeconds == 0) }

    // Modals state
    var showUnsavedDialog by remember { mutableStateOf(false) }
    var showVisibilityDialog by remember { mutableStateOf(false) }
    var savedWorkVisibility by remember { mutableStateOf<String?>(null) }
    var createdWorkId by remember { mutableStateOf<String?>(null) }
    var lastSavedState by remember { mutableStateOf("$title|$description|$body|${attachments.size}") }
    var isAutoSaved by remember { mutableStateOf(true) }

    val wordCount = remember(body) {
        if (body.isBlank()) 0 else body.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }.size
    }

    val charCount = body.length

    // Timer countdown effect
    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            if (remainingSeconds == 0 && !timerFinishedAlertShown) {
                isTimerRunning = false
                timerFinishedAlertShown = true
                Toast.makeText(context, "⏰ Time's up! Practice goal reached.", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Auto-save effect
    LaunchedEffect(title, description, body, attachments) {
        val currentState = "$title|$description|$body|${attachments.size}"
        if (currentState != lastSavedState) {
            isAutoSaved = false
            delay(5000L)
            viewModel?.saveDraft(
                DraftItem(
                    id = draftKey,
                    promptTitle = promptTitle,
                    promptCategory = "Writing",
                    title = title,
                    description = description,
                    body = body,
                    attachments = attachments,
                    durationMinutes = totalDurationMinutes,
                    elapsedSeconds = (totalDurationSeconds - remainingSeconds).coerceAtLeast(0)
                )
            )
            lastSavedState = currentState
            isAutoSaved = true
        }
    }

    // Attachment Picker
    val attachmentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            var fileName = "attachment"
            var fileSize = 0L
            val mimeType = context.contentResolver.getType(uri)

            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: "attachment"
                    if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
                }
            }

            if (!AttachmentValidator.isSupportedMimeOrExtension(mimeType, fileName)) {
                Toast.makeText(context, "Please select a JPG, PNG, or PDF file.", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }

            if (!AttachmentValidator.isWithinSizeLimit(fileSize)) {
                Toast.makeText(context, "File size exceeds 10 MB limit.", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }

            val isPdf = (mimeType?.contains("pdf", ignoreCase = true) == true) ||
                fileName.endsWith(".pdf", ignoreCase = true)
            val prefix = if (isPdf) "📄 " else "🖼️ "
            attachments = attachments + "$prefix$fileName"
        }
    }

    val timeFormatted = formatPracticeCountdown(remainingSeconds)

    fun handleBack() {
        val currentState = "$title|$description|$body|${attachments.size}"
        if (currentState != lastSavedState) {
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
                "Writing Workspace", Modifier.weight(1f),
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

        Gap(12)

        // Prompt Bar
        Column(Modifier.fillMaxWidth().panel(CardDark).padding(14.dp)) {
            LinkText("TODAY'S PROMPT", 10.sp, color = Muted)
            Gap(2)
            Heading(promptTitle, 16.sp)
        }

        Gap(12)

        // Title Input
        TextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("Title of your piece…", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Muted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = transparentFieldColors()
        )

        // Optional Description Input
        TextField(
            value = description,
            onValueChange = { description = it },
            placeholder = { Text("Short description or reflection (optional)", fontSize = 13.sp, color = Muted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = transparentFieldColors()
        )

        Gap(8)

        // Body Text Area
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .panel(CardWhite, 16.dp, bordered = true)
                .padding(8.dp)
        ) {
            TextField(
                value = body,
                onValueChange = { body = it },
                placeholder = { Text("Start here — let the words out…", color = Muted, fontSize = 15.sp) },
                modifier = Modifier.fillMaxSize(),
                colors = transparentFieldColors()
            )
        }

        Gap(8)

        // Counter & Auto-save Status Bar
        Row(verticalAlignment = Alignment.CenterVertically) {
            MutedText("$wordCount words  ·  $charCount characters", 12.sp)
            Spacer(Modifier.weight(1f))
            MutedText(
                if (isAutoSaved) "✓ Saved as draft" else "Unsaved changes…",
                12.sp
            )
        }

        // Attachments List
        if (attachments.isNotEmpty()) {
            Gap(8)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                attachments.forEachIndexed { idx, name ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .panel(ChipBg, 12.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, fontSize = 12.sp, color = Ink, modifier = Modifier.weight(1f))
                        Text(
                            "❌",
                            fontSize = 12.sp,
                            modifier = Modifier.clickable {
                                attachments = attachments.filterIndexed { i, _ -> i != idx }
                            }.padding(4.dp)
                        )
                    }
                }
            }
        }

        Gap(12)

        // Controls Row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Add Attachment Button
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(CardWhite)
                    .border(1.5.dp, Ink, CircleShape)
                    .clickable { attachmentPicker.launch("*/*") },
                contentAlignment = Alignment.Center
            ) {
                Text("📎", fontSize = 20.sp)
            }

            // Save Draft Action
            OutlineButton(
                text = "Save draft",
                onClick = {
                    viewModel?.saveDraft(
                        DraftItem(
                            id = draftKey,
                            promptTitle = promptTitle,
                            promptCategory = "Writing",
                            title = title,
                            description = description,
                            body = body,
                            attachments = attachments,
                            durationMinutes = totalDurationMinutes,
                            elapsedSeconds = (totalDurationSeconds - remainingSeconds).coerceAtLeast(0)
                        )
                    )
                    lastSavedState = "$title|$description|$body|${attachments.size}"
                    isAutoSaved = true
                    Toast.makeText(context, "Draft saved!", Toast.LENGTH_SHORT).show()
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
            title = "Discard unsaved changes?",
            message = "You have unsaved edits in this workspace. Are you sure you want to leave?",
            confirmLabel = "Discard & Leave",
            cancelLabel = "Keep Editing",
            onConfirm = {
                showUnsavedDialog = false
                onBack()
            },
            onDismiss = { showUnsavedDialog = false }
        )
    }

    val prefs = if (viewModel != null) {
        val p by viewModel.userPreferences.collectAsState()
        p
    } else {
        UserPreferences()
    }

    if (showVisibilityDialog) {
        SaveVisibilityDialog(
            initialVisibility = prefs.defaultVisibility,
            onConfirm = { visibility ->
                showVisibilityDialog = false
                val newWork = viewModel?.submitWork(
                    title = title.ifBlank { "Untitled Writing" },
                    body = body,
                    drawingData = null,
                    promptTitle = promptTitle,
                    promptCategory = "Writing",
                    visibility = visibility,
                    attachments = attachments
                ) ?: WorkItem(
                    id = "work_temp",
                    author = "@creator",
                    title = title.ifBlank { "Untitled Writing" },
                    body = body,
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
private fun WritePreview() {
    WriteDrawTheme { WriteScreen() }
}
