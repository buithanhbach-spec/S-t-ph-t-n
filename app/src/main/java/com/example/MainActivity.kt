package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.QuizViewModel
import com.example.ui.ScreenState
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StartScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        QuizApp()
                    }
                }
            }
        }
    }
}

@Composable
fun QuizApp(viewModel: QuizViewModel = viewModel()) {
    val screenState by viewModel.screenState.collectAsState()

    when (screenState) {
        ScreenState.START -> {
            StartScreen(
                viewModel = viewModel,
                onStartGame = { viewModel.startGame() }
            )
        }
        ScreenState.PLAYING, ScreenState.ANSWERED -> {
            GameplayScreen(
                viewModel = viewModel,
                onFinish = { viewModel.restartToStartScreen() }
            )
        }
        ScreenState.GAME_OVER -> {
            ResultScreen(
                viewModel = viewModel,
                onPlayAgain = { viewModel.startGame() },
                onGoHome = { viewModel.restartToStartScreen() }
            )
        }
    }
}
