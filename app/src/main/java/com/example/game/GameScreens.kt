package com.example.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

// --- Colors & Gradients ---
val GreenField = Color(0xFF2E7D32)
val GreenLight = Color(0xFF4CAF50)
val GlassWhite = Color.White.copy(alpha = 0.2f)
val GlassBorder = Color.White.copy(alpha = 0.4f)
val GoldStar = Color(0xFFFFC107)

val FieldGradient = Brush.verticalGradient(
    colors = listOf(GreenLight, GreenField)
)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun MainGameScreen() {
    var currentScreen by remember { mutableStateOf("start") }
    val viewModel: GameViewModel = viewModel()
    val state by viewModel.state.collectAsState()
    
    val soundManager = remember { SoundManager() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FieldGradient)
    ) {
        Crossfade(targetState = currentScreen, label = "screens") { screen ->
            when (screen) {
                "start" -> StartScreen(
                    onStart = { name ->
                        viewModel.startGame(name)
                        currentScreen = "play"
                    }
                )
                "play" -> PlayScreen(
                    state = state,
                    viewModel = viewModel,
                    soundManager = soundManager,
                    onGameOver = { currentScreen = "end" }
                )
                "end" -> EndScreen(
                    state = state,
                    onRestart = { 
                        viewModel.startGame(state.playerName)
                        currentScreen = "play"
                    }
                )
            }
        }
        
        // Auto-navigate to end screen if game over
        LaunchedEffect(state.isGameOver) {
            if (state.isGameOver && currentScreen == "play") {
                delay(2000) // Wait to show feedback
                currentScreen = "end"
            }
        }
    }
}

@Composable
fun StartScreen(onStart: (String) -> Unit) {
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.SportsSoccer,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "SÚT PHẠT ĐỀN",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "WORLD CUP",
            style = MaterialTheme.typography.headlineMedium,
            color = GoldStar,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(48.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nhập tên cầu thủ", color = Color.White) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = GlassBorder
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onStart(if (name.isBlank()) "Cầu thủ ẩn danh" else name) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldStar, contentColor = Color.Black)
                ) {
                    Text("VÀO SÂN", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PlayScreen(
    state: GameState,
    viewModel: GameViewModel,
    soundManager: SoundManager,
    onGameOver: () -> Unit
) {
    var answer by remember { mutableStateOf("") }
    
    // Trigger sounds on feedback
    LaunchedEffect(state.showFeedback) {
        if (state.showFeedback) {
            if (state.lastAnswerCorrect) {
                soundManager.playGoalSound()
            } else {
                soundManager.playWrongSound()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Lives
            Row {
                repeat(3) { index ->
                    Icon(
                        imageVector = if (index < state.lives) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Mạng",
                        tint = if (index < state.lives) Color.Red else Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(32.dp).padding(4.dp)
                    )
                }
            }
            
            // Score
            GlassCard {
                Text(
                    text = "ĐIỂM: ${state.score}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Timer & Combo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "⏳ ${state.timeLeft}s",
                color = if (state.timeLeft <= 5) Color.Red else Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            
            if (state.combo > 1) {
                Text(
                    text = "🔥 COMBO x${state.combo}!",
                    color = GoldStar,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Help Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            HelpButton(
                icon = Icons.Default.MoreTime,
                text = "+10s",
                used = state.helpTimeUsed,
                onClick = { viewModel.useTimeHelp() }
            )
            HelpButton(
                icon = Icons.Default.Lightbulb,
                text = "Gợi ý",
                used = state.help5050Used,
                onClick = { viewModel.useHint() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Question Area
        if (!state.isGameOver && state.questions.isNotEmpty()) {
            val currentQuestion = state.questions[state.currentQuestionIndex]
            
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.showFeedback) {
                        if (state.lastAnswerCorrect) {
                            Text("VÀOOOOO!", color = GoldStar, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.SportsSoccer, null, tint = Color.White, modifier = Modifier.size(64.dp))
                        } else {
                            Text("TRƯỢT RỒI!", color = Color.Red, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Đáp án: ${currentQuestion.correctAnswer}", color = Color.White, fontSize = 18.sp)
                            Text(currentQuestion.explanation, color = Color.LightGray, fontSize = 14.sp, textAlign = TextAlign.Center)
                        }
                    } else {
                        Text(
                            text = "Câu ${state.currentQuestionIndex + 1}/${state.questions.size}",
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = currentQuestion.question,
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        if (state.help5050Used) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Gợi ý: Bắt đầu bằng '${currentQuestion.correctAnswer.first()}'",
                                color = GoldStar
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input Area
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it },
                enabled = !state.showFeedback,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color.Gray,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = GlassBorder,
                    disabledBorderColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        viewModel.submitAnswer(answer)
                        answer = ""
                    }
                ),
                label = { Text("Nhập kết quả", color = Color.LightGray) },
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { 
                    viewModel.submitAnswer(answer)
                    answer = ""
                },
                enabled = !state.showFeedback && answer.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldStar, contentColor = Color.Black)
            ) {
                Text("SÚT!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun HelpButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, used: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !used,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (used) Color.Gray else GlassWhite,
            contentColor = Color.White
        ),
        modifier = Modifier.width(120.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null)
            Text(text)
        }
    }
}

@Composable
fun EndScreen(state: GameState, onRestart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "HẾT GIỜ!",
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.playerName.uppercase(),
                    color = GoldStar,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(horizontalArrangement = Arrangement.Center) {
                    val stars = when {
                        state.correctCount == state.questions.size -> 3
                        state.correctCount >= state.questions.size / 2 -> 2
                        state.correctCount > 0 -> 1
                        else -> 0
                    }
                    repeat(3) { index ->
                        Icon(
                            imageVector = if (index < stars) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = GoldStar,
                            modifier = Modifier.size(48.dp).padding(4.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Text("Tổng điểm: ${state.score}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Số câu đúng: ${state.correctCount}", color = GreenLight, fontSize = 18.sp)
                Text("Số câu sai: ${state.wrongCount}", color = Color.Red, fontSize = 18.sp)
                Text("Combo cao nhất: x${state.maxCombo}", color = GoldStar, fontSize = 18.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GoldStar, contentColor = Color.Black)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("CHƠI LẠI", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
