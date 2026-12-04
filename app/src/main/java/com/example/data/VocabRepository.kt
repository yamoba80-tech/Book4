package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.model.DeckScope
import com.example.model.QuestionStyle
import com.example.model.QuizMode
import com.example.model.QuizOption
import com.example.model.QuizPreferences
import com.example.model.QuizQuestion
import com.example.model.VocabWord
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

private val Context.quizPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lexiquiz_prefs"
)

class VocabRepository(
    private val context: Context,
) {
    private val moshi: Moshi = Moshi.Builder().build()

    val allWords: List<VocabWord> by lazy { loadWordsFromRaw() }

    private fun loadWordsFromRaw(): List<VocabWord> {
        val json = context.resources.openRawResource(R.raw.vocabulary_bank)
            .bufferedReader()
            .use { it.readText() }
        val listType = Types.newParameterizedType(List::class.java, VocabWord::class.java)
        val adapter = moshi.adapter<List<VocabWord>>(listType)
        return adapter.fromJson(json).orEmpty()
    }

    val preferencesFlow: Flow<QuizPreferences> = context.quizPrefsDataStore.data.map { prefs ->
        val modeName = prefs[KEY_MODE] ?: QuizMode.MIXED.name
        val mode = QuizMode.entries.firstOrNull { it.name == modeName } ?: QuizMode.MIXED
        val count = prefs[KEY_QUESTION_COUNT] ?: 10
        val showIpa = prefs[KEY_SHOW_IPA] ?: true
        val autoPronounce = prefs[KEY_AUTO_PRONOUNCE] ?: false
        QuizPreferences(
            selectedMode = mode,
            questionCount = count,
            showIpa = showIpa,
            autoPronounce = autoPronounce,
        )
    }

    suspend fun saveSelectedMode(mode: QuizMode) {
        context.quizPrefsDataStore.edit { it[KEY_MODE] = mode.name }
    }

    suspend fun saveQuestionCount(count: Int) {
        context.quizPrefsDataStore.edit { it[KEY_QUESTION_COUNT] = count }
    }

    suspend fun saveShowIpa(show: Boolean) {
        context.quizPrefsDataStore.edit { it[KEY_SHOW_IPA] = show }
    }

    suspend fun saveAutoPronounce(auto: Boolean) {
        context.quizPrefsDataStore.edit { it[KEY_AUTO_PRONOUNCE] = auto }
    }

    fun wordsForScope(scope: DeckScope): List<VocabWord> = when (scope) {
        DeckScope.AllWords -> allWords
        is DeckScope.PartOnly -> allWords.filter { it.part == scope.part }
        is DeckScope.SingleUnit -> allWords.filter { it.unit == scope.unit }
    }

    fun generateQuizQuestions(
        scope: DeckScope,
        mode: QuizMode,
        requestedCount: Int,
        specificWordIds: List<Int>? = null,
        random: Random = Random.Default,
    ): List<QuizQuestion> {
        val pool = if (!specificWordIds.isNullOrEmpty()) {
            val idSet = specificWordIds.toSet()
            allWords.filter { it.id in idSet }
        } else {
            wordsForScope(scope)
        }

        if (pool.isEmpty()) return emptyList()

        val selectedTargets = pool.shuffled(random).take(requestedCount.coerceAtLeast(1))
        val mixedStyles = listOf(
            QuestionStyle.MEANING_MATCH,
            QuestionStyle.WORD_RECALL,
            QuestionStyle.CONTEXT_CLOZE,
        )

        return selectedTargets.mapIndexed { index, target ->
            val style = when (mode) {
                QuizMode.MEANING_MATCH -> QuestionStyle.MEANING_MATCH
                QuizMode.WORD_RECALL -> QuestionStyle.WORD_RECALL
                QuizMode.CONTEXT_CLOZE -> QuestionStyle.CONTEXT_CLOZE
                QuizMode.MIXED -> mixedStyles[index % mixedStyles.size]
            }
            buildQuestion(
                index = index,
                target = target,
                style = style,
                distractorPool = allWords,
                random = random,
            )
        }
    }

    companion object {
        private val KEY_MODE = stringPreferencesKey("quiz_mode")
        private val KEY_QUESTION_COUNT = intPreferencesKey("question_count")
        private val KEY_SHOW_IPA = booleanPreferencesKey("show_ipa")
        private val KEY_AUTO_PRONOUNCE = booleanPreferencesKey("auto_pronounce")

        fun buildQuestion(
            index: Int,
            target: VocabWord,
            style: QuestionStyle,
            distractorPool: List<VocabWord>,
            random: Random = Random.Default,
        ): QuizQuestion {
            val distractors = distractorPool
                .asSequence()
                .filter { it.id != target.id }
                .filter { candidate ->
                    when (style) {
                        QuestionStyle.MEANING_MATCH -> candidate.definition != target.definition
                        QuestionStyle.WORD_RECALL,
                        QuestionStyle.CONTEXT_CLOZE -> !candidate.word.equals(target.word, ignoreCase = true)
                    }
                }
                .toList()
                .shuffled(random)
                .take(3)

            val combined = (distractors + target).shuffled(random)
            val correctIndex = combined.indexOfFirst { it.id == target.id }

            val options = combined.map { entry ->
                val text = when (style) {
                    QuestionStyle.MEANING_MATCH -> entry.definition
                    QuestionStyle.WORD_RECALL,
                    QuestionStyle.CONTEXT_CLOZE -> entry.word
                }
                QuizOption(wordId = entry.id, label = text)
            }

            val promptText = when (style) {
                QuestionStyle.MEANING_MATCH -> target.word
                QuestionStyle.WORD_RECALL -> target.definition
                QuestionStyle.CONTEXT_CLOZE -> blankOutWord(target.example, target.word)
            }

            val secondaryHint = when (style) {
                QuestionStyle.MEANING_MATCH -> target.ipa
                QuestionStyle.WORD_RECALL -> "Unit ${target.unit} • Book 4 Part ${target.part}"
                QuestionStyle.CONTEXT_CLOZE -> "Hint: ${target.definition}"
            }

            return QuizQuestion(
                id = "${target.id}_${style.name}_$index",
                targetWord = target,
                style = style,
                promptText = promptText,
                secondaryHint = secondaryHint,
                options = options,
                correctOptionIndex = correctIndex,
            )
        }

        fun blankOutWord(sentence: String, word: String): String {
            val escaped = Regex.escape(word)
            val exactOrInflected = Regex(
                """\b$escaped(?:s|es|ed|d|ing|ly|er|est)?\b""",
                RegexOption.IGNORE_CASE,
            )
            if (exactOrInflected.containsMatchIn(sentence)) {
                return exactOrInflected.replaceFirst(sentence, "________")
            }

            val stem = if (word.length > 4) {
                val dropped = if (word.endsWith("e", ignoreCase = true) || word.endsWith("y", ignoreCase = true)) {
                    word.dropLast(1)
                } else {
                    word
                }
                Regex.escape(dropped)
            } else {
                escaped
            }
            val stemRegex = Regex("""\b$stem[a-zA-Z]*\b""", RegexOption.IGNORE_CASE)
            return if (stemRegex.containsMatchIn(sentence)) {
                stemRegex.replaceFirst(sentence, "________")
            } else {
                "$sentence (________)"
            }
        }
    }
}
