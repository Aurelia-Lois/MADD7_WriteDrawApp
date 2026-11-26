package com.example.madd7_writedrawapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.madd7_writedrawapp.ui.theme.BottomNavBar
import com.example.madd7_writedrawapp.ui.theme.FeedScreen
import com.example.madd7_writedrawapp.ui.theme.HomeScreen
import com.example.madd7_writedrawapp.ui.theme.StreakScreen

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

/** LAB 4 (UI only): the bottom bar just switches between the four screens. */
@Composable
fun AppRoot() {
    var tab by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize().background(Bg).systemBarsPadding()) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> HomeScreen()
                1 -> PromptScreen()
                2 -> FeedScreen()
                else -> StreakScreen()
            }
        }
        BottomNavBar(selected = tab, onSelect = { tab = it })
    }
}

@Composable
fun PromptScreen() {
    TODO("Not yet implemented")
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppRootPreview() {
    WriteDrawTheme { AppRoot() }
}