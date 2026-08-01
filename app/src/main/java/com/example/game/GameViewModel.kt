package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameState(
    val playerName: String = "",
    val lives: Int = 3,
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val timeLeft: Int = 20,
    val currentQuestionIndex: Int = 0,
    val isGameOver: Boolean = false,
    val help5050Used: Boolean = false,
    val helpTimeUsed: Boolean = false,
    val showFeedback: Boolean = false,
    val lastAnswerCorrect: Boolean = false,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val questions: List<QuizQuestion> = emptyList()
)

class GameViewModel : ViewModel() {
    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var timerJob: Job? = null

    init {
        startGame("")
    }

    fun startGame(name: String) {
        _state.update {
            GameState(
                playerName = name,
                questions = QUIZ_DATA.shuffled().take(10) // Take 10 random questions
            )
        }
        startTimer()
    }

    fun submitAnswer(answer: String) {
        val currentState = _state.value
        if (currentState.isGameOver || currentState.showFeedback) return

        timerJob?.cancel()
        
        val currentQuestion = currentState.questions[currentState.currentQuestionIndex]
        val isCorrect = answer.trim().equals(currentQuestion.correctAnswer, ignoreCase = true)

        if (isCorrect) {
            val newCombo = currentState.combo + 1
            _state.update {
                it.copy(
                    score = it.score + 100 * newCombo,
                    combo = newCombo,
                    maxCombo = maxOf(it.maxCombo, newCombo),
                    showFeedback = true,
                    lastAnswerCorrect = true,
                    correctCount = it.correctCount + 1
                )
            }
        } else {
            val newLives = currentState.lives - 1
            _state.update {
                it.copy(
                    lives = newLives,
                    combo = 0,
                    showFeedback = true,
                    lastAnswerCorrect = false,
                    wrongCount = it.wrongCount + 1,
                    isGameOver = newLives <= 0
                )
            }
        }
        
        // Wait a bit, then move to next question
        viewModelScope.launch {
            delay(2500)
            nextQuestion()
        }
    }

    private fun nextQuestion() {
        val currentState = _state.value
        if (currentState.lives <= 0 || currentState.currentQuestionIndex >= currentState.questions.size - 1) {
             _state.update { it.copy(isGameOver = true, showFeedback = false) }
             return
        }

        _state.update {
            it.copy(
                currentQuestionIndex = it.currentQuestionIndex + 1,
                timeLeft = 20,
                showFeedback = false
            )
        }
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_state.value.timeLeft > 0 && !_state.value.isGameOver) {
                delay(1000)
                _state.update { it.copy(timeLeft = it.timeLeft - 1) }
            }
            if (_state.value.timeLeft <= 0) {
                // Time up is treated as wrong answer
                submitAnswer("") 
            }
        }
    }

    fun useTimeHelp() {
        if (!_state.value.helpTimeUsed) {
            _state.update { 
                it.copy(
                    timeLeft = it.timeLeft + 10,
                    helpTimeUsed = true
                )
            }
        }
    }

    fun useHint() {
        if (!_state.value.help5050Used) {
            _state.update { it.copy(help5050Used = true) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
