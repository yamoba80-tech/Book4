package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.QuestionStyle
import com.example.model.QuizQuestion
import com.example.ui.ActiveQuizState
import com.example.ui.theme.LocalQuizSemanticColors

@Composable
fun QuizScreen(
    quizState: ActiveQuizState,
    showIpa: Boolean,
    onSelectOption: (Int) -> Unit,
    onAdvance: () -> Unit,
    onSpeakWord: (String) -> Unit,
    onConfirmExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = quizState.currentQuestion ?: return
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (quizState.answers.isEmpty()) {
            onConfirmExit()
        } else {
            showExitDialog = true
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(stringResource(R.string.exit_dialog_title)) },
            text = { Text(stringResource(R.string.exit_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onConfirmExit()
                    },
                    modifier = Modifier.testTag("confirm_exit_quiz_button"),
                ) {
                    Text(
                        text = stringResource(R.string.exit_dialog_confirm),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(stringResource(R.string.exit_dialog_cancel))
                }
            },
        )
    }

    val progressTarget = (quizState.currentIndex + if (quizState.isAnswered) 1 else 0)
        .toFloat() / quizState.questions.size.coerceAtLeast(1)
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "quiz_progress",
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            QuizTopHeader(
                deckTitle = quizState.deckTitle,
                currentNumber = quizState.currentIndex + 1,
                totalCount = quizState.questions.size,
                score = quizState.score,
                streak = quizState.currentStreak,
                progress = animatedProgress,
                onCloseClick = {
                    if (quizState.answers.isEmpty()) {
                        onConfirmExit()
                    } else {
                        showExitDialog = true
                    }
                },
            )

            QuestionPromptCard(
                question = question,
                showIpa = showIpa,
                onSpeakWord = { onSpeakWord(question.targetWord.word) },
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val optionLetters = listOf("A", "B", "C", "D")
                question.options.forEachIndexed { index, option ->
                    QuizOptionCard(
                        letter = optionLetters.getOrElse(index) { "${index + 1}" },
                        text = option.label,
                        isAnswered = quizState.isAnswered,
                        isSelected = quizState.selectedOptionIndex == index,
                        isCorrectOption = question.correctOptionIndex == index,
                        onClick = { onSelectOption(index) },
                        modifier = Modifier.testTag("quiz_option_$index"),
                    )
                }
            }

            AnimatedVisibility(
                visible = quizState.isAnswered,
                enter = fadeIn() + expandVertically(animationSpec = spring()),
            ) {
                val isCorrect = quizState.selectedOptionIndex == question.correctOptionIndex
                AnswerInsightCard(
                    question = question,
                    isCorrect = isCorrect,
                    isLastQuestion = quizState.isLastQuestion,
                    showIpa = showIpa,
                    onSpeakWord = { onSpeakWord(question.targetWord.word) },
                    onNextClick = onAdvance,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuizTopHeader(
    deckTitle: String,
    currentNumber: Int,
    totalCount: Int,
    score: Int,
    streak: Int,
    progress: Float,
    onCloseClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onCloseClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("close_quiz_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_quiz),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = deckTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = String.format("%02d / %02d", currentNumber, totalCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (streak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${streak}x",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            strokeCap = StrokeCap.Round,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Composable
private fun QuestionPromptCard(
    question: QuizQuestion,
    showIpa: Boolean,
    onSpeakWord: () -> Unit,
) {
    val semanticColors = LocalQuizSemanticColors.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semanticColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        text = question.style.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                if (question.style == QuestionStyle.MEANING_MATCH) {
                    FilledTonalIconButton(
                        onClick = onSpeakWord,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pronounce_prompt_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_pronounce_word),
                        )
                    }
                }
            }

            when (question.style) {
                QuestionStyle.MEANING_MATCH -> {
                    Text(
                        text = question.promptText,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("question_prompt_text"),
                    )
                    if (showIpa && !question.secondaryHint.isNullOrBlank()) {
                        Text(
                            text = "/${question.secondaryHint}/",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "Select the matching definition below:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                QuestionStyle.WORD_RECALL -> {
                    Text(
                        text = question.promptText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("question_prompt_text"),
                    )
                    if (!question.secondaryHint.isNullOrBlank()) {
                        Text(
                            text = question.secondaryHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                QuestionStyle.CONTEXT_CLOZE -> {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val annotatedSentence = remember(question.promptText, primaryColor) {
                        buildAnnotatedString {
                            val blankToken = "________"
                            val idx = question.promptText.indexOf(blankToken)
                            if (idx >= 0) {
                                append(question.promptText.substring(0, idx))
                                withStyle(
                                    SpanStyle(
                                        color = primaryColor,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline,
                                    )
                                ) {
                                    append("  $blankToken  ")
                                }
                                append(question.promptText.substring(idx + blankToken.length))
                            } else {
                                append(question.promptText)
                            }
                        }
                    }
                    Text(
                        text = annotatedSentence,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("question_prompt_text"),
                    )
                    Text(
                        text = "Choose the word that completes the sentence:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizOptionCard(
    letter: String,
    text: String,
    isAnswered: Boolean,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semanticColors = LocalQuizSemanticColors.current

    val targetContainer = when {
        !isAnswered -> MaterialTheme.colorScheme.surface
        isCorrectOption -> semanticColors.correctContainer
        isSelected && !isCorrectOption -> semanticColors.incorrectContainer
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
    }

    val targetBorder = when {
        !isAnswered -> semanticColors.cardBorder
        isCorrectOption -> semanticColors.correct
        isSelected && !isCorrectOption -> semanticColors.incorrect
        else -> semanticColors.cardBorder.copy(alpha = 0.5f)
    }

    val containerColor by animateColorAsState(targetValue = targetContainer, label = "opt_bg")
    val borderColor by animateColorAsState(targetValue = targetBorder, label = "opt_border")

    Card(
        onClick = { if (!isAnswered) onClick() },
        enabled = !isAnswered,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            disabledContainerColor = containerColor,
        ),
        border = BorderStroke(
            width = if (isAnswered && (isCorrectOption || isSelected)) 2.dp else 1.dp,
            color = borderColor,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    isAnswered && isCorrectOption -> semanticColors.correct
                    isAnswered && isSelected && !isCorrectOption -> semanticColors.incorrect
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            isAnswered && (isCorrectOption || isSelected) -> MaterialTheme.colorScheme.surface
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isAnswered && isCorrectOption) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )

            if (isAnswered) {
                when {
                    isCorrectOption -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = semanticColors.correct,
                        modifier = Modifier.size(22.dp),
                    )
                    isSelected -> Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = semanticColors.incorrect,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnswerInsightCard(
    question: QuizQuestion,
    isCorrect: Boolean,
    isLastQuestion: Boolean,
    showIpa: Boolean,
    onSpeakWord: () -> Unit,
    onNextClick: () -> Unit,
) {
    val semanticColors = LocalQuizSemanticColors.current
    val accentColor = if (isCorrect) semanticColors.correct else semanticColors.incorrect
    val containerBg = if (isCorrect) {
        semanticColors.correctContainer.copy(alpha = 0.45f)
    } else {
        semanticColors.incorrectContainer.copy(alpha = 0.45f)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (isCorrect) "Correct! Well done" else "Not quite — review this word",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor,
                    )
                }

                IconButton(
                    onClick = onSpeakWord,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_pronounce_word),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = question.targetWord.word,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (showIpa) {
                    Text(
                        text = "/${question.targetWord.ipa}/",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Text(
                text = question.targetWord.definition,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "\"${question.targetWord.example}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }

            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("next_question_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(
                    text = if (isLastQuestion) {
                        stringResource(R.string.view_results)
                    } else {
                        stringResource(R.string.next_question)
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
