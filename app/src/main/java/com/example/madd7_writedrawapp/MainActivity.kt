package com.example.madd7_writedrawapp

import android.app.Application
import android.os.Bundle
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
            WriteDrawTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val viewModel: AppViewModel = remember {
        val app = (context.applicationContext as? Application) ?: Application()
        AppViewModel(app, context)
    }

    val navStack by viewModel.navStack.collectAsState()
    val currentScreen = navStack.lastOrNull() ?: Screen.Home
    val selectedTab = viewModel.selectedBottomTab

    BackHandler(enabled = navStack.size > 1) {
        viewModel.popBack()
    }

    val showBottomBar = when (currentScreen) {
        is Screen.Home, is Screen.Prompts, is Screen.Feed, is Screen.Streak, is Screen.MyStudio -> true
        else -> false
    }

    Column(Modifier.fillMaxSize().background(Bg).systemBarsPadding()) {
        Box(Modifier.weight(1f)) {
            when (currentScreen) {
                is Screen.Login -> LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = { viewModel.navigateTo(Screen.Register) },
                    onNavigateToForgotPassword = { viewModel.navigateTo(Screen.ForgotPassword) },
                    onLoginSuccess = { viewModel.selectTab(0) }
                )
                is Screen.Register -> RegisterScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { viewModel.navigateTo(Screen.Login) },
                    onRegisterSuccess = { viewModel.navigateTo(Screen.WelcomeSetup) }
                )
                is Screen.ForgotPassword -> ForgotPasswordScreen(
                    viewModel = viewModel,
                    onBackToLogin = { viewModel.popBack() }
                )
                is Screen.Home -> HomeScreen(
                    viewModel = viewModel,
                    onBell = { viewModel.navigateTo(Screen.Notifications) },
                    onProfile = { viewModel.navigateTo(Screen.MyStudio(0)) },
                    onChip = { /* Filter */ },
                    onStartPrompt = { viewModel.navigateTo(Screen.PromptDetail("prompt_daily")) },
                    onWrite = { viewModel.navigateTo(Screen.WriteWorkspace(initialPrompt = Sample.DAILY_PROMPT)) },
                    onDraw = { viewModel.navigateTo(Screen.DrawWorkspace(initialPrompt = "Draw the quiet in an ordinary object")) },
                    onViewAll = { viewModel.selectTab(1) },
                    onRecentWork = { viewModel.navigateTo(Screen.WorkDetail("work_maya")) }
                )
                is Screen.Prompts -> PromptsScreen(
                    viewModel = viewModel,
                    onSearch = { /* search */ },
                    onChip = { /* chip */ },
                    onFilter = { /* filter */ },
                    onSavedLink = { /* saved link */ },
                    onStartPrompt = { viewModel.navigateTo(Screen.PromptDetail("prompt_daily")) },
                    onViewPrompt = { mode, promptId ->
                        viewModel.navigateTo(Screen.PromptDetail(promptId))
                    },
                    onToggleSave = { promptId, saved ->
                        viewModel.toggleSavePrompt(promptId)
                    }
                )
                is Screen.Feed -> FeedScreen(
                    viewModel = viewModel,
                    onSearch = { /* search */ },
                    onChip = { /* chip */ },
                    onRead = { work -> viewModel.navigateTo(Screen.WorkDetail(work.id)) },
                    onShare = { /* share */ }
                )
                is Screen.Streak -> StreakScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() },
                    onCalendar = { /* calendar action */ }
                )
                is Screen.WelcomeSetup -> WelcomeSetupScreen(
                    onComplete = { newPrefs ->
                        viewModel.updatePreferences(newPrefs)
                        viewModel.selectTab(0)
                    }
                )
                is Screen.PromptDetail -> PromptDetailScreen(
                    promptId = (currentScreen as Screen.PromptDetail).promptId,
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() },
                    onStart = { category, title ->
                        if (category == "Drawing") {
                            viewModel.navigateTo(Screen.DrawWorkspace(initialPrompt = title))
                        } else {
                            viewModel.navigateTo(Screen.WriteWorkspace(initialPrompt = title))
                        }
                    }
                )
                is Screen.WriteWorkspace -> WriteScreen(
                    draftId = (currentScreen as Screen.WriteWorkspace).draftId,
                    initialPrompt = (currentScreen as Screen.WriteWorkspace).initialPrompt ?: Sample.DAILY_PROMPT,
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() }
                )
                is Screen.DrawWorkspace -> DrawScreen(
                    draftId = (currentScreen as Screen.DrawWorkspace).draftId,
                    initialPrompt = (currentScreen as Screen.DrawWorkspace).initialPrompt ?: "Draw the quiet in an ordinary object",
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() }
                )
                is Screen.MyStudio -> MyStudioScreen(
                    initialTab = (currentScreen as Screen.MyStudio).initialTab,
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() },
                    onSettings = { viewModel.navigateTo(Screen.Settings) },
                    onResumeDraft = { draft ->
                        if (draft.promptCategory == "Drawing") {
                            viewModel.navigateTo(Screen.DrawWorkspace(draftId = draft.id))
                        } else {
                            viewModel.navigateTo(Screen.WriteWorkspace(draftId = draft.id))
                        }
                    },
                    onViewWork = { work -> viewModel.navigateTo(Screen.WorkDetail(work.id)) }
                )
                is Screen.Notifications -> NotificationsScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() },
                    onItemClick = { notif ->
                        when (notif.targetScreen) {
                            "STREAK" -> viewModel.navigateTo(Screen.Streak)
                            "WORK" -> notif.targetId?.let { viewModel.navigateTo(Screen.WorkDetail(it)) }
                            "PROMPT" -> notif.targetId?.let { viewModel.navigateTo(Screen.PromptDetail(it)) }
                            "DRAFT" -> notif.targetId?.let { viewModel.navigateTo(Screen.WriteWorkspace(draftId = it)) }
                            else -> viewModel.navigateTo(Screen.Home)
                        }
                    }
                )
                is Screen.Settings -> SettingsScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() }
                )
                is Screen.WorkDetail -> ReadScreen(
                    workId = (currentScreen as Screen.WorkDetail).workId,
                    viewModel = viewModel,
                    onBack = { viewModel.popBack() }
                )
            }
        }
        if (showBottomBar) {
            BottomNavBar(selected = selectedTab, onSelect = { viewModel.selectTab(it) })
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppRootPreview() {
    WriteDrawTheme { AppRoot() }
}
