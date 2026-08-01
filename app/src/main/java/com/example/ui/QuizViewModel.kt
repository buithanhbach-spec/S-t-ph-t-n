package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioSynthesizer
import com.example.data.GradeLevel
import com.example.data.GameRepository
import com.example.data.QUIZ_DATA
import com.example.data.QuizQuestion
import com.example.data.Subject
import com.example.data.db.AppDatabase
import com.example.data.db.GameScoreEntity
import com.example.ui.components.AVATAR_CHARACTERS
import com.example.ui.components.AvatarCharacter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class ScreenState {
    START,
    PLAYING,
    ANSWERED,
    GAME_OVER
}

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository
    val audioSynthesizer = AudioSynthesizer()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database.gameScoreDao())

        // Collect leaderboard
        viewModelScope.launch {
            repository.topScores.collectLatest { scores ->
                _topScores.value = scores
            }
        }
    }

    private val _screenState = MutableStateFlow(ScreenState.START)
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    // Profile & Filter State
    var studentName = MutableStateFlow("")
    var studentClass = MutableStateFlow("")
    var selectedAvatar = MutableStateFlow(AVATAR_CHARACTERS[0])
    var selectedSubject = MutableStateFlow(Subject.ALL)
    var selectedGrade = MutableStateFlow(GradeLevel.ALL)

    // Leaderboard
    private val _topScores = MutableStateFlow<List<GameScoreEntity>>(emptyList())
    val topScores: StateFlow<List<GameScoreEntity>> = _topScores.asStateFlow()

    // Gameplay State
    private val _questions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val questions: StateFlow<List<QuizQuestion>> = _questions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    val currentQuestion: QuizQuestion?
        get() = _questions.value.getOrNull(_currentQuestionIndex.value)

    private val _lives = MutableStateFlow(3)
    val lives: StateFlow<Int> = _lives.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _combo = MutableStateFlow(0)
    val combo: StateFlow<Int> = _combo.asStateFlow()

    private val _maxCombo = MutableStateFlow(0)
    val maxCombo: StateFlow<Int> = _maxCombo.asStateFlow()

    private val _correctCount = MutableStateFlow(0)
    val correctCount: StateFlow<Int> = _correctCount.asStateFlow()

    private val _timeRemaining = MutableStateFlow(20)
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex: StateFlow<Int?> = _selectedAnswerIndex.asStateFlow()

    // Lifelines
    private val _disabledOptionIndices = MutableStateFlow<Set<Int>>(emptySet())
    val disabledOptionIndices: StateFlow<Set<Int>> = _disabledOptionIndices.asStateFlow()

    private val _isHintVisible = MutableStateFlow(false)
    val isHintVisible: StateFlow<Boolean> = _isHintVisible.asStateFlow()

    private val _lifeline5050Used = MutableStateFlow(false)
    val lifeline5050Used: StateFlow<Boolean> = _lifeline5050Used.asStateFlow()

    private val _lifelineTimeAddedUsed = MutableStateFlow(false)
    val lifelineTimeAddedUsed: StateFlow<Boolean> = _lifelineTimeAddedUsed.asStateFlow()

    private val _lifelineHintUsed = MutableStateFlow(false)
    val lifelineHintUsed: StateFlow<Boolean> = _lifelineHintUsed.asStateFlow()

    private var totalTimeSpentSeconds = 0
    private var timerJob: Job? = null

    fun startGame() {
        // Filter questions by subject & grade
        val filtered = QUIZ_DATA.filter { q ->
            (selectedSubject.value == Subject.ALL || q.subject == selectedSubject.value) &&
                    (selectedGrade.value == GradeLevel.ALL || q.gradeLevel == selectedGrade.value)
        }.shuffled()

        val finalQuestions = if (filtered.isNotEmpty()) filtered else QUIZ_DATA.shuffled()

        _questions.value = finalQuestions
        _currentQuestionIndex.value = 0
        _lives.value = 3
        _score.value = 0
        _combo.value = 0
        _maxCombo.value = 0
        _correctCount.value = 0
        totalTimeSpentSeconds = 0

        _lifeline5050Used.value = false
        _lifelineTimeAddedUsed.value = false
        _lifelineHintUsed.value = false

        loadQuestion(_currentQuestionIndex.value)
        _screenState.value = ScreenState.PLAYING
    }

    private fun loadQuestion(index: Int) {
        audioSynthesizer.stopMelody()
        _selectedAnswerIndex.value = null
        _disabledOptionIndices.value = emptySet()
        _isHintVisible.value = false
        _timeRemaining.value = 20

        val q = _questions.value.getOrNull(index)
        if (q != null) {
            playMelody()
            startTimer()
        } else {
            finishGame()
        }
    }

    fun playMelody() {
        currentQuestion?.let { q ->
            audioSynthesizer.playMelody(q.notes)
        }
    }

    fun stopMelody() {
        audioSynthesizer.stopMelody()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timeRemaining.value > 0 && _screenState.value == ScreenState.PLAYING) {
                delay(1000L)
                _timeRemaining.value -= 1
                totalTimeSpentSeconds += 1
                if (_timeRemaining.value <= 5 && _timeRemaining.value > 0) {
                    audioSynthesizer.playTickSound()
                }
            }

            if (_timeRemaining.value <= 0 && _screenState.value == ScreenState.PLAYING) {
                // Time's up! Handle as wrong answer
                handleWrongAnswer(-1)
            }
        }
    }

    fun use5050Lifeline() {
        if (_lifeline5050Used.value || _screenState.value != ScreenState.PLAYING) return
        val q = currentQuestion ?: return

        val wrongIndices = q.options.indices.filter { it != q.correctIndex }
        val toDisable = wrongIndices.shuffled().take(2).toSet()

        _disabledOptionIndices.value = toDisable
        _lifeline5050Used.value = true
    }

    fun useTimeAddedLifeline() {
        if (_lifelineTimeAddedUsed.value || _screenState.value != ScreenState.PLAYING) return
        _timeRemaining.value += 10
        _lifelineTimeAddedUsed.value = true
    }

    fun useHintLifeline() {
        if (_lifelineHintUsed.value || _screenState.value != ScreenState.PLAYING) return
        _isHintVisible.value = true
        _lifelineHintUsed.value = true
    }

    fun submitAnswer(selectedIndex: Int) {
        if (_screenState.value != ScreenState.PLAYING) return
        timerJob?.cancel()
        audioSynthesizer.stopMelody()
        _selectedAnswerIndex.value = selectedIndex

        val q = currentQuestion ?: return

        if (selectedIndex == q.correctIndex) {
            // Correct Answer
            val newCombo = _combo.value + 1
            _combo.value = newCombo
            if (newCombo > _maxCombo.value) {
                _maxCombo.value = newCombo
            }

            val baseScore = 100
            val comboBonus = (newCombo - 1) * 30
            _score.value += baseScore + comboBonus
            _correctCount.value += 1

            if (newCombo >= 2) {
                audioSynthesizer.playComboSound(newCombo)
            } else {
                audioSynthesizer.playCorrectSound()
            }

            _screenState.value = ScreenState.ANSWERED
        } else {
            // Wrong Answer
            handleWrongAnswer(selectedIndex)
        }
    }

    private fun handleWrongAnswer(selectedIndex: Int) {
        _combo.value = 0
        audioSynthesizer.playWrongSound()
        _lives.value -= 1
        _selectedAnswerIndex.value = selectedIndex
        _screenState.value = ScreenState.ANSWERED
    }

    fun nextQuestion() {
        if (_lives.value <= 0 || _currentQuestionIndex.value >= _questions.value.size - 1) {
            finishGame()
        } else {
            _currentQuestionIndex.value += 1
            _screenState.value = ScreenState.PLAYING
            loadQuestion(_currentQuestionIndex.value)
        }
    }

    private fun finishGame() {
        timerJob?.cancel()
        audioSynthesizer.stopMelody()
        _screenState.value = ScreenState.GAME_OVER

        val total = _questions.value.size
        val correct = _correctCount.value
        val ratio = if (total > 0) correct.toFloat() / total else 0f

        val stars = when {
            ratio >= 0.8f -> 3
            ratio >= 0.5f -> 2
            else -> 1
        }

        // Save score to Room DB
        viewModelScope.launch {
            val scoreEntity = GameScoreEntity(
                studentName = studentName.value.ifBlank { "Học Sinh" },
                studentClass = studentClass.value.ifBlank { "Chưa điền" },
                avatarId = selectedAvatar.value.id,
                subjectName = selectedSubject.value.displayName,
                score = _score.value,
                maxCombo = _maxCombo.value,
                correctCount = correct,
                totalQuestions = total,
                stars = stars,
                timeSpentSeconds = totalTimeSpentSeconds
            )
            repository.saveScore(scoreEntity)
        }
    }

    fun restartToStartScreen() {
        timerJob?.cancel()
        audioSynthesizer.stopMelody()
        _screenState.value = ScreenState.START
    }

    override fun onCleared() {
        super.onCleared()
        audioSynthesizer.stopMelody()
    }
}
