package com.example.madd7_writedrawapp

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.madd7_writedrawapp.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val viewModel: AppViewModel = remember {
                val app = (context.applicationContext as? Application) ?: Application()
                AppViewModel(app, context)
            }
            val prefs by viewModel.userPreferences.collectAsState()
            WriteDrawTheme(highContrast = prefs.highContrast) {
                AppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AppRoot(viewModel: AppViewModel? = null) {
    val context = LocalContext.current
    val resolvedViewModel = viewModel ?: remember {
        val app = (context.applicationContext as? Application) ?: Application()
        AppViewModel(app, context)
    }

    val navStack by resolvedViewModel.navStack.collectAsState()
    val drafts by resolvedViewModel.drafts.collectAsState()
    val currentScreen = navStack.lastOrNull() ?: Screen.Home
    val selectedTab = resolvedViewModel.selectedBottomTab

    BackHandler(enabled = navStack.size > 1) {
        resolvedViewModel.popBack()
    }

    val showBottomBar = when (currentScreen) {
        is Screen.Home, is Screen.Prompts, is Screen.Feed, is Screen.Streak, is Screen.MyStudio -> true
        else -> false
    }

    Column(Modifier.fillMaxSize().background(Bg).systemBarsPadding()) {
        Box(Modifier.weight(1f)) {
            when (currentScreen) {
                is Screen.Login -> LoginScreen(
                    viewModel = resolvedViewModel,
                    onNavigateToRegister = { resolvedViewModel.navigateTo(Screen.Register) },
                    onNavigateToForgotPassword = { resolvedViewModel.navigateTo(Screen.ForgotPassword) },
                    onLoginSuccess = { resolvedViewModel.selectTab(0) }
                )
                is Screen.Register -> RegisterScreen(
                    viewModel = resolvedViewModel,
                    onNavigateToLogin = {
                        if (!resolvedViewModel.popBack()) {
                            resolvedViewModel.replaceRoot(Screen.Login)
                        }
                    },
                    onRegisterSuccess = { resolvedViewModel.replaceRoot(Screen.WelcomeSetup) }
                )
                is Screen.ForgotPassword -> ForgotPasswordScreen(
                    viewModel = resolvedViewModel,
                    onBackToLogin = { resolvedViewModel.popBack() }
                )
                is Screen.Home -> HomeScreen(
                    viewModel = resolvedViewModel,
                    onBell = { resolvedViewModel.navigateTo(Screen.Notifications) },
                    onProfile = { resolvedViewModel.navigateTo(Screen.MyStudio(0)) },
                    onStartPrompt = { resolvedViewModel.navigateTo(Screen.PromptDetail("prompt_daily")) },
                    onWrite = { resolvedViewModel.navigateTo(Screen.WriteWorkspace(initialPrompt = Sample.DAILY_PROMPT)) },
                    onDraw = { resolvedViewModel.navigateTo(Screen.DrawWorkspace(initialPrompt = "Draw the quiet in an ordinary object")) },
                    onViewAll = { resolvedViewModel.selectTab(2) },
                    onRecentWork = { workId -> resolvedViewModel.navigateTo(Screen.WorkDetail(workId)) }
                )
                is Screen.Prompts -> PromptsScreen(
                    viewModel = resolvedViewModel,
                    onStartPrompt = { resolvedViewModel.navigateTo(Screen.PromptDetail("prompt_daily")) },
                    onViewPrompt = { _, promptId ->
                        resolvedViewModel.navigateTo(Screen.PromptDetail(promptId))
                    },
                    onToggleSave = { promptId, _ ->
                        resolvedViewModel.toggleSavePrompt(promptId)
                    }
                )
                is Screen.Feed -> FeedScreen(
                    viewModel = resolvedViewModel,
                    onRead = { work -> resolvedViewModel.navigateTo(Screen.WorkDetail(work.id)) },
                    onShare = { work ->
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "${work.title} by ${work.author}\n\n${work.body}\n\n- via Inkawaa")
                            type = "text/plain"
                        }
                        try {
                            context.startActivity(Intent.createChooser(sendIntent, "Share work"))
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(context, "No share app available.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                is Screen.Streak -> StreakScreen(
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() }
                )
                is Screen.WelcomeSetup -> WelcomeSetupScreen(
                    onComplete = { newPrefs ->
                        resolvedViewModel.updatePreferences(newPrefs)
                        resolvedViewModel.selectTab(0)
                    }
                )
                is Screen.PromptDetail -> PromptDetailScreen(
                    promptId = currentScreen.promptId,
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() },
                    onStart = { category, title ->
                        if (category == "Drawing") {
                            resolvedViewModel.navigateTo(Screen.DrawWorkspace(initialPrompt = title))
                        } else {
                            resolvedViewModel.navigateTo(Screen.WriteWorkspace(initialPrompt = title))
                        }
                    }
                )
                is Screen.WriteWorkspace -> WriteScreen(
                    draftId = currentScreen.draftId,
                    initialPrompt = currentScreen.initialPrompt ?: Sample.DAILY_PROMPT,
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() }
                )
                is Screen.DrawWorkspace -> DrawScreen(
                    draftId = currentScreen.draftId,
                    initialPrompt = currentScreen.initialPrompt ?: "Draw the quiet in an ordinary object",
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() }
                )
                is Screen.MyStudio -> MyStudioScreen(
                    initialTab = currentScreen.initialTab,
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() },
                    onSettings = { resolvedViewModel.navigateTo(Screen.Settings) },
                    onResumeDraft = { draft ->
                        if (draft.promptCategory == "Drawing") {
                            resolvedViewModel.navigateTo(Screen.DrawWorkspace(draftId = draft.id))
                        } else {
                            resolvedViewModel.navigateTo(Screen.WriteWorkspace(draftId = draft.id))
                        }
                    },
                    onViewWork = { work -> resolvedViewModel.navigateTo(Screen.WorkDetail(work.id)) }
                )
                is Screen.Notifications -> NotificationsScreen(
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() },
                    onItemClick = { notif ->
                        when (notif.targetScreen) {
                            "STREAK" -> resolvedViewModel.navigateTo(Screen.Streak)
                            "WORK" -> notif.targetId?.let { resolvedViewModel.navigateTo(Screen.WorkDetail(it)) }
                            "PROMPT" -> notif.targetId?.let { resolvedViewModel.navigateTo(Screen.PromptDetail(it)) }
                            "DRAFT" -> notif.targetId?.let { id ->
                                val draft = drafts.find { it.id == id }
                                if (draft?.promptCategory == "Drawing") {
                                    resolvedViewModel.navigateTo(Screen.DrawWorkspace(draftId = id))
                                } else {
                                    resolvedViewModel.navigateTo(Screen.WriteWorkspace(draftId = id))
                                }
                            }
                            else -> resolvedViewModel.navigateTo(Screen.Home)
                        }
                    }
                )
                is Screen.Settings -> SettingsScreen(
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() }
                )
                is Screen.WorkDetail -> ReadScreen(
                    workId = currentScreen.workId,
                    viewModel = resolvedViewModel,
                    onBack = { resolvedViewModel.popBack() }
                )
            }
        }
        if (showBottomBar) {
            BottomNavBar(selected = selectedTab, onSelect = { resolvedViewModel.selectTab(it) })
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppRootPreview() {
    WriteDrawTheme { AppRoot() }
}
