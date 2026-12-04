package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PronunciationHelper
import com.example.data.VocabRepository
import com.example.model.AnsweredRecord
import com.example.model.DeckScope
import com.example.model.QuestionStyle
import com.example.model.QuizMode
import com.example.model.QuizPreferences
import com.example.model.QuizQuestion
import com.example.model.VocabWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveQuizState(
    val deckTitle: String,
    val mode: QuizMode,
    val scope: DeckScope,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val score: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val answers: List<AnsweredRecord> = emptyList(),
    val isFinished: Boolean = false,
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)

    val isAnswered: Boolean
        get() = selectedOptionIndex != null

    val isLastQuestion: Boolean
        get() = currentIndex >= questions.lastIndex

    val accuracyPercent: Int
        get() = if (questions.isEmpty()) 0 else ((score * 100f) / questions.size).toInt()
}

data class LexiQuizUiState(
    val allWords: List<VocabWord> = emptyList(),
    val availableUnits: List<Int> = emptyList(),
    val selectedScope: DeckScope = DeckScope.AllWords,
    val preferences: QuizPreferences = QuizPreferences(),
    val activeQuiz: ActiveQuizState? = null,
    val searchQuery: String = "",
    val partFilter: Int? = null,
    val unitFilter: Int? = null,
) {
    val scopedWordCount: Int
        get() = when (val scope = selectedScope) {
            DeckScope.AllWords -> allWords.size
            is DeckScope.PartOnly -> allWords.count { it.part == scope.part }
            is DeckScope.SingleUnit -> allWords.count { it.unit == scope.unit }
        }

    val filteredWordBank: List<VocabWord>
        get() = allWords.filter { word ->
            val matchesPart = partFilter == null || word.part == partFilter
            val matchesUnit = unitFilter == null || word.unit == unitFilter
            val query = searchQuery.trim()
            val matchesQuery = query.isEmpty() ||
                word.word.contains(query, ignoreCase = true) ||
                word.definition.contains(query, ignoreCase = true)
            matchesPart && matchesUnit && matchesQuery
        }
}

class LexiQuizViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = VocabRepository(application.applicationContext)
    private val pronunciationHelper = PronunciationHelper(application.applicationContext)

    private val _uiState = MutableStateFlow(LexiQuizUiState())
    val uiState: StateFlow<LexiQuizUiState> = _uiState.asStateFlow()

    init {
        val words = repository.allWords
        val units = words.map { it.unit }.distinct().sorted()
        _uiState.update {
            it.copy(
                allWords = words,
                availableUnits = units,
            )
        }
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
    }

    fun selectMode(mode: QuizMode) {
        viewModelScope.launch { repository.saveSelectedMode(mode) }
    }

    fun selectQuestionCount(count: Int) {
        viewModelScope.launch { repository.saveQuestionCount(count) }
    }

    fun toggleShowIpa(show: Boolean) {
        viewModelScope.launch { repository.saveShowIpa(show) }
    }

    fun toggleAutoPronounce(auto: Boolean) {
        viewModelScope.launch { repository.saveAutoPronounce(auto) }
    }

    fun selectScope(scope: DeckScope) {
        _uiState.update { it.copy(selectedScope = scope) }
    }

    fun startQuickChallenge() {
        val questions = repository.generateQuizQuestions(
            scope = DeckScope.AllWords,
            mode = QuizMode.MIXED,
            requestedCount = 10,
        )
        launchQuizSession(
            deckTitle = "Quick Challenge",
            mode = QuizMode.MIXED,
            scope = DeckScope.AllWords,
            questions = questions,
        )
    }

    fun startConfiguredQuiz() {
        val state = _uiState.value
        val count = if (state.preferences.questionCount <= 0) {
            state.scopedWordCount.coerceAtLeast(1)
        } else {
            state.preferences.questionCount.coerceAtMost(state.scopedWordCount.coerceAtLeast(1))
        }
        val questions = repository.generateQuizQuestions(
            scope = state.selectedScope,
            mode = state.preferences.selectedMode,
            requestedCount = count,
        )
        launchQuizSession(
            deckTitle = state.selectedScope.label,
            mode = state.preferences.selectedMode,
            scope = state.selectedScope,
            questions = questions,
        )
    }

    fun startUnitQuiz(unit: Int) {
        val scope = DeckScope.SingleUnit(unit)
        val mode = _uiState.value.preferences.selectedMode
        val unitWords = repository.wordsForScope(scope)
        val questions = repository.generateQuizQuestions(
            scope = scope,
            mode = mode,
            requestedCount = unitWords.size,
        )
        launchQuizSession(
            deckTitle = "Unit $unit",
            mode = mode,
            scope = scope,
            questions = questions,
        )
    }

    fun replayCurrentQuiz() {
        val current = _uiState.value.activeQuiz ?: return
        val questions = repository.generateQuizQuestions(
            scope = current.scope,
            mode = current.mode,
            requestedCount = current.questions.size,
        )
        launchQuizSession(
            deckTitle = current.deckTitle,
            mode = current.mode,
            scope = current.scope,
            questions = questions,
        )
    }

    fun practiceMissedWords() {
        val current = _uiState.value.activeQuiz ?: return
        val missedIds = current.answers.filter { !it.isCorrect }.map { it.question.targetWord.id }
        if (missedIds.isEmpty()) return
        val questions = repository.generateQuizQuestions(
            scope = current.scope,
            mode = current.mode,
            requestedCount = missedIds.size,
            specificWordIds = missedIds,
        )
        launchQuizSession(
            deckTitle = "Missed Words Review",
            mode = current.mode,
            scope = current.scope,
            questions = questions,
        )
    }

    private fun launchQuizSession(
        deckTitle: String,
        mode: QuizMode,
        scope: DeckScope,
        questions: List<QuizQuestion>,
    ) {
        if (questions.isEmpty()) return
        _uiState.update {
            it.copy(
                activeQuiz = ActiveQuizState(
                    deckTitle = deckTitle,
                    mode = mode,
                    scope = scope,
                    questions = questions,
                )
            )
        }
        maybeAutoPronounce(questions.first())
    }

    fun submitAnswer(optionIndex: Int) {
        val currentQuiz = _uiState.value.activeQuiz ?: return
        val question = currentQuiz.currentQuestion ?: return
        if (currentQuiz.isAnswered) return

        val isCorrect = optionIndex == question.correctOptionIndex
        val newScore = if (isCorrect) currentQuiz.score + 1 else currentQuiz.score
        val newStreak = if (isCorrect) currentQuiz.currentStreak + 1 else 0
        val newBestStreak = maxOf(currentQuiz.bestStreak, newStreak)
        val record = AnsweredRecord(
            question = question,
            selectedOptionIndex = optionIndex,
            isCorrect = isCorrect,
        )

        _uiState.update {
            it.copy(
                activeQuiz = currentQuiz.copy(
                    selectedOptionIndex = optionIndex,
                    score = newScore,
                    currentStreak = newStreak,
                    bestStreak = newBestStreak,
                    answers = currentQuiz.answers + record,
                )
            )
        }
    }

    fun advanceQuestion(): Boolean {
        val currentQuiz = _uiState.value.activeQuiz ?: return false
        if (!currentQuiz.isAnswered) return false

        return if (currentQuiz.isLastQuestion) {
            _uiState.update {
                it.copy(activeQuiz = currentQuiz.copy(isFinished = true))
            }
            true
        } else {
            val nextIndex = currentQuiz.currentIndex + 1
            val nextQuiz = currentQuiz.copy(
                currentIndex = nextIndex,
                selectedOptionIndex = null,
            )
            _uiState.update { it.copy(activeQuiz = nextQuiz) }
            nextQuiz.currentQuestion?.let { maybeAutoPronounce(it) }
            false
        }
    }

    fun quitQuiz() {
        _uiState.update { it.copy(activeQuiz = null) }
    }

    fun speakWord(word: String) {
        pronunciationHelper.speak(word)
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updatePartFilter(part: Int?) {
        _uiState.update { it.copy(partFilter = part, unitFilter = null) }
    }

    fun updateUnitFilter(unit: Int?) {
        _uiState.update { it.copy(unitFilter = unit) }
    }

    private fun maybeAutoPronounce(question: QuizQuestion) {
        if (_uiState.value.preferences.autoPronounce &&
            question.style == QuestionStyle.MEANING_MATCH
        ) {
            pronunciationHelper.speak(question.targetWord.word)
        }
    }

    override fun onCleared() {
        super.onCleared()
        pronunciationHelper.shutdown()
    }
}
