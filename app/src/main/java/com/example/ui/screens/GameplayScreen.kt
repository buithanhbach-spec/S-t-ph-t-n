package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.QuizViewModel
import com.example.ui.ScreenState
import com.example.ui.components.ConfettiEffect
import com.example.ui.components.EqualizerVisualizer
import com.example.ui.components.PianoKeyboard
import kotlin.math.roundToInt

@Composable
fun GameplayScreen(
    viewModel: QuizViewModel,
    onFinish: () -> Unit
) {
    val screenState by viewModel.screenState.collectAsState()
    val questions by viewModel.questions.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val question = viewModel.currentQuestion

    val lives by viewModel.lives.collectAsState()
    val score by viewModel.score.collectAsState()
    val combo by viewModel.combo.collectAsState()
    val timeRemaining by viewModel.timeRemaining.collectAsState()

    val isPlayingMelody by viewModel.audioSynthesizer.isPlayingMelody.collectAsState()
    val currentFrequency by viewModel.audioSynthesizer.currentFrequency.collectAsState()

    val selectedAnswerIndex by viewModel.selectedAnswerIndex.collectAsState()
    val disabledOptionIndices by viewModel.disabledOptionIndices.collectAsState()
    val isHintVisible by viewModel.isHintVisible.collectAsState()

    val lifeline5050Used by viewModel.lifeline5050Used.collectAsState()
    val lifelineTimeAddedUsed by viewModel.lifelineTimeAddedUsed.collectAsState()
    val lifelineHintUsed by viewModel.lifelineHintUsed.collectAsState()

    // Shake animation for wrong answer
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(selectedAnswerIndex, screenState) {
        if (screenState == ScreenState.ANSWERED && question != null) {
            if (selectedAnswerIndex != question.correctIndex) {
                // Trigger shake
                repeat(4) {
                    shakeOffset.animateTo(20f, animationSpec = tween(50))
                    shakeOffset.animateTo(-20f, animationSpec = tween(50))
                }
                shakeOffset.animateTo(0f)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF101B3B),
                        Color(0xFF1A237E),
                        Color(0xFF0D47A1)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Bar (Lives, Score & Combo, Timer)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hearts Lives
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { index ->
                        val isAlive = index < lives
                        Icon(
                            imageVector = if (isAlive) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Heart",
                            tint = if (isAlive) Color(0xFFFF1744) else Color.Gray,
                            modifier = Modifier
                                .size(28.dp)
                                .padding(horizontal = 2.dp)
                        )
                    }
                }

                // Score & Glowing Combo Badge
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$score điểm",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFFFFD54F)
                    )

                    if (combo >= 2) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFFFF3D00),
                                            Color(0xFFFF9100)
                                        )
                                    )
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🔥 COMBO x$combo!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Timer Progress Bar
            val timerFraction = (timeRemaining / 20f).coerceIn(0f, 1f)
            val timerColor = when {
                timeRemaining > 10 -> Color(0xFF00E676)
                timeRemaining > 5 -> Color(0xFFFFEA00)
                else -> Color(0xFFFF1744)
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = timerColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Thời gian:",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                    Text(
                        text = "${timeRemaining}s",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = timerColor
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { timerFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = timerColor,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Question Header & Title
            question?.let { q ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Câu ${currentQuestionIndex + 1}/${questions.size} • ${q.subject.displayName}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = q.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Audio Player & Visualizer Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF263238),
                                            Color(0xFF37474F)
                                        )
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (isPlayingMelody) {
                                                viewModel.stopMelody()
                                            } else {
                                                viewModel.playMelody()
                                            }
                                        },
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingMelody) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play/Pause Melody",
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    IconButton(
                                        onClick = { viewModel.playMelody() },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Replay,
                                            contentDescription = "Replay",
                                            tint = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = if (isPlayingMelody) "Đang phát giai điệu..." else "Nhấn để nghe giai điệu",
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Equalizer Frequency Visualizer
                                EqualizerVisualizer(isPlaying = isPlayingMelody)

                                Spacer(modifier = Modifier.height(8.dp))

                                // Mini Piano Keyboard Visualizer
                                PianoKeyboard(
                                    currentFrequency = currentFrequency,
                                    onKeyClick = { freq ->
                                        viewModel.audioSynthesizer.playTone(freq, 300)
                                    }
                                )
                            }
                        }

                        // Hint Card
                        if (isHintVisible) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFFF8E1))
                                    .border(1.dp, Color(0xFFFFB300), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = Color(0xFFFF8F00)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = q.hint,
                                        fontSize = 12.sp,
                                        color = Color(0xFF5D4037)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Lifelines Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LifelineChip(
                        title = "50:50",
                        subtitle = "Bỏ 2 đáp án sai",
                        isUsed = lifeline5050Used,
                        onClick = { viewModel.use5050Lifeline() }
                    )

                    LifelineChip(
                        title = "+10s",
                        subtitle = "Thêm thời gian",
                        isUsed = lifelineTimeAddedUsed,
                        onClick = { viewModel.useTimeAddedLifeline() }
                    )

                    LifelineChip(
                        title = "Gợi Ý",
                        subtitle = "Manh mối",
                        isUsed = lifelineHintUsed,
                        onClick = { viewModel.useHintLifeline() }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Options Choice Grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    q.options.forEachIndexed { index, optionText ->
                        val isDisabled = disabledOptionIndices.contains(index)
                        val isSelected = selectedAnswerIndex == index
                        val isCorrect = index == q.correctIndex

                        val cardBg = when {
                            screenState == ScreenState.ANSWERED && isCorrect -> Color(0xFF2E7D32)
                            screenState == ScreenState.ANSWERED && isSelected && !isCorrect -> Color(0xFFC62828)
                            isDisabled -> Color.Gray.copy(alpha = 0.3f)
                            else -> Color.White.copy(alpha = 0.95f)
                        }

                        val textColor = when {
                            screenState == ScreenState.ANSWERED && (isCorrect || isSelected) -> Color.White
                            isDisabled -> Color.Gray
                            else -> Color.Black
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = screenState == ScreenState.PLAYING && !isDisabled) {
                                    viewModel.submitAnswer(index)
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (screenState == ScreenState.ANSWERED && (isCorrect || isSelected)) Color.White.copy(
                                                alpha = 0.2f
                                            )
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = listOf("A", "B", "C", "D")[index],
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (screenState == ScreenState.ANSWERED && (isCorrect || isSelected)) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = optionText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )

                                if (screenState == ScreenState.ANSWERED && isCorrect) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Explanation & Next Question Sheet
                if (screenState == ScreenState.ANSWERED) {
                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2A3A))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (selectedAnswerIndex == q.correctIndex) "🎉 CHÍNH XÁC! TỐT LẮM!" else "❌ CHƯA CHÍNH XÁC!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (selectedAnswerIndex == q.correctIndex) Color(0xFF00E676) else Color(0xFFFF5252)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = q.explanation,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = { viewModel.nextQuestion() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(25.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9100))
                                ) {
                                    Text(
                                        text = "CÂU TIẾP THEO",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Particle Confetti Overlay on Correct Answer
        ConfettiEffect(
            isVisible = screenState == ScreenState.ANSWERED && selectedAnswerIndex == question?.correctIndex
        )
    }
}

@Composable
fun LifelineChip(
    title: String,
    subtitle: String,
    isUsed: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isUsed) Color.Gray.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.9f))
            .clickable(enabled = !isUsed) { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isUsed) Color.DarkGray else MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isUsed) "Đã Dùng" else subtitle,
                fontSize = 9.sp,
                color = Color.Gray
            )
        }
    }
}
