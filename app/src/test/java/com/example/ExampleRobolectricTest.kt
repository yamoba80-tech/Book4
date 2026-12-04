package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.VocabRepository
import com.example.model.DeckScope
import com.example.model.QuestionStyle
import com.example.model.QuizMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LexiQuiz", appName)
    }

    @Test
    fun `repository loads all 402 vocabulary words`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = VocabRepository(context)
        assertEquals(402, repository.allWords.size)
        assertEquals(176, repository.wordsForScope(DeckScope.PartOnly(1)).size)
        assertEquals(226, repository.wordsForScope(DeckScope.PartOnly(2)).size)
    }

    @Test
    fun `quiz generator produces four distinct options per question`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = VocabRepository(context)
        val questions = repository.generateQuizQuestions(
            scope = DeckScope.AllWords,
            mode = QuizMode.MIXED,
            requestedCount = 12,
            random = Random(42),
        )
        assertEquals(12, questions.size)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.map { it.wordId }.distinct().size)
            assertTrue(q.correctOptionIndex in 0..3)
            assertEquals(q.targetWord.id, q.options[q.correctOptionIndex].wordId)
            if (q.style == QuestionStyle.CONTEXT_CLOZE) {
                assertTrue(q.promptText.contains("________"))
            }
        }
    }
}
