package com.example.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class VocabWord(
    val id: Int,
    val word: String,
    val ipa: String,
    val definition: String,
    val example: String,
    val part: Int,
    val unit: Int,
)

enum class QuizMode(
    val title: String,
    val subtitle: String,
) {
    MIXED(
        title = "Mixed Studio",
        subtitle = "Blend of meanings, recall & context",
    ),
    MEANING_MATCH(
        title = "Meaning Match",
        subtitle = "See a word, choose its definition",
    ),
    WORD_RECALL(
        title = "Word Recall",
        subtitle = "Read a definition, pick the word",
    ),
    CONTEXT_CLOZE(
        title = "Context Cloze",
        subtitle = "Complete the example sentence",
    ),
}

enum class QuestionStyle(val badgeLabel: String) {
    MEANING_MATCH("MEANING MATCH"),
    WORD_RECALL("WORD RECALL"),
    CONTEXT_CLOZE("CONTEXT CLOZE"),
}

sealed interface DeckScope {
    val label: String

    data object AllWords : DeckScope {
        override val label: String = "All Words (402)"
    }

    data class PartOnly(val part: Int) : DeckScope {
        override val label: String = if (part == 1) "Book 4 • Part 1" else "Book 4 • Part 2"
    }

    data class SingleUnit(val unit: Int) : DeckScope {
        override val label: String = "Unit $unit"
    }
}

data class QuizQuestion(
    val id: String,
    val targetWord: VocabWord,
    val style: QuestionStyle,
    val promptText: String,
    val secondaryHint: String?,
    val options: List<QuizOption>,
    val correctOptionIndex: Int,
)

data class QuizOption(
    val wordId: Int,
    val label: String,
)

data class AnsweredRecord(
    val question: QuizQuestion,
    val selectedOptionIndex: Int,
    val isCorrect: Boolean,
)

data class QuizPreferences(
    val selectedMode: QuizMode = QuizMode.MIXED,
    val questionCount: Int = 10,
    val showIpa: Boolean = true,
    val autoPronounce: Boolean = false,
)
