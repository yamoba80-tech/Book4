package com.example

import com.example.data.VocabRepository
import com.example.model.QuestionStyle
import com.example.model.VocabWord
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ExampleUnitTest {

    private fun loadVocabBank(): List<VocabWord> {
        val candidatePaths = listOf(
            "src/main/res/raw/vocabulary_bank.json",
            "app/src/main/res/raw/vocabulary_bank.json",
        )
        val file = candidatePaths.map { File(it) }.first { it.exists() }
        val moshi = Moshi.Builder().build()
        val listType = Types.newParameterizedType(List::class.java, VocabWord::class.java)
        val adapter = moshi.adapter<List<VocabWord>>(listType)
        return adapter.fromJson(file.readText()).orEmpty()
    }

    @Test
    fun vocabularyBank_loadsAll402WordsWithBothParts() {
        val words = loadVocabBank()
        assertEquals(402, words.size)
        assertEquals(176, words.count { it.part == 1 })
        assertEquals(226, words.count { it.part == 2 })
        assertTrue(words.all { it.word.isNotBlank() && it.definition.isNotBlank() && it.example.isNotBlank() && it.ipa.isNotBlank() })
    }

    @Test
    fun buildQuestion_generatesFourUniqueOptionsAcrossAllStyles() {
        val words = loadVocabBank()
        val random = Random(123)
        QuestionStyle.entries.forEach { style ->
            words.take(20).forEachIndexed { idx, target ->
                val q = VocabRepository.buildQuestion(
                    index = idx,
                    target = target,
                    style = style,
                    distractorPool = words,
                    random = random,
                )
                assertEquals(4, q.options.size)
                assertEquals(4, q.options.map { it.wordId }.distinct().size)
                assertTrue(q.correctOptionIndex in 0..3)
                assertEquals(target.id, q.options[q.correctOptionIndex].wordId)
                if (style == QuestionStyle.CONTEXT_CLOZE) {
                    assertTrue(
                        "Expected blank in '${q.promptText}' for word '${target.word}'",
                        q.promptText.contains("________"),
                    )
                }
            }
        }
    }

    @Test
    fun blankOutWord_handlesInflectedForms() {
        val blanked = VocabRepository.blankOutWord(
            sentence = "I was given a ticket because the policeman said I violated a traffic law.",
            word = "violate",
        )
        assertTrue(blanked.contains("________"))
        assertTrue(!blanked.contains("violated"))
    }
}
