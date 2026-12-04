package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeckScope
import com.example.model.QuizMode
import com.example.ui.LexiQuizUiState
import com.example.ui.theme.LocalQuizSemanticColors

@Composable
fun HomeScreen(
    uiState: LexiQuizUiState,
    onQuickChallenge: () -> Unit,
    onStartCustomQuiz: () -> Unit,
    onSelectMode: (QuizMode) -> Unit,
    onSelectScope: (DeckScope) -> Unit,
    onSelectQuestionCount: (Int) -> Unit,
    onToggleShowIpa: (Boolean) -> Unit,
    onToggleAutoPronounce: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                HeroBannerCard(
                    totalWords = uiState.allWords.size,
                    totalUnits = uiState.availableUnits.size,
                    onQuickChallenge = onQuickChallenge,
                )
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.section_quiz_mode),
                    subtitle = "Choose how you want to be tested",
                )
                Spacer(modifier = Modifier.height(10.dp))
                QuizModeGrid(
                    selectedMode = uiState.preferences.selectedMode,
                    onSelectMode = onSelectMode,
                )
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.section_deck_scope),
                    subtitle = "${uiState.scopedWordCount} words ready in selection",
                )
                Spacer(modifier = Modifier.height(10.dp))
                DeckScopeSelector(
                    selectedScope = uiState.selectedScope,
                    availableUnits = uiState.availableUnits,
                    onSelectScope = onSelectScope,
                )
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.section_session_settings),
                    subtitle = "Customize round length & study aids",
                )
                Spacer(modifier = Modifier.height(10.dp))
                SessionSettingsCard(
                    questionCount = uiState.preferences.questionCount,
                    scopedWordCount = uiState.scopedWordCount,
                    showIpa = uiState.preferences.showIpa,
                    autoPronounce = uiState.preferences.autoPronounce,
                    onSelectQuestionCount = onSelectQuestionCount,
                    onToggleShowIpa = onToggleShowIpa,
                    onToggleAutoPronounce = onToggleAutoPronounce,
                )
            }

            item {
                Button(
                    onClick = onStartCustomQuiz,
                    enabled = uiState.scopedWordCount > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("start_custom_quiz_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val targetCount = if (uiState.preferences.questionCount <= 0) {
                        uiState.scopedWordCount
                    } else {
                        uiState.preferences.questionCount.coerceAtMost(uiState.scopedWordCount)
                    }
                    Text(
                        text = "${stringResource(R.string.start_custom_quiz)} ($targetCount)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    totalWords: Int,
    totalUnits: Int,
    onQuickChallenge: () -> Unit,
) {
    val semanticColors = LocalQuizSemanticColors.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semanticColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_vocab_banner),
                    contentDescription = stringResource(R.string.cd_hero_illustration),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                ),
                                startY = 80f,
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BOOK 4 • $totalWords WORDS • $totalUnits UNITS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onQuickChallenge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("quick_challenge_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.quick_start_cta),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun QuizModeGrid(
    selectedMode: QuizMode,
    onSelectMode: (QuizMode) -> Unit,
) {
    val modes = QuizMode.entries
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        modes.chunked(2).forEach { rowModes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowModes.forEach { mode ->
                    QuizModeCard(
                        mode = mode,
                        selected = mode == selectedMode,
                        onClick = { onSelectMode(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizModeCard(
    mode: QuizMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semanticColors = LocalQuizSemanticColors.current
    val icon: ImageVector = when (mode) {
        QuizMode.MIXED -> Icons.Rounded.Shuffle
        QuizMode.MEANING_MATCH -> Icons.AutoMirrored.Rounded.MenuBook
        QuizMode.WORD_RECALL -> Icons.Rounded.Psychology
        QuizMode.CONTEXT_CLOZE -> Icons.Rounded.EditNote
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .height(118.dp)
            .testTag("mode_card_${mode.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else semanticColors.cardBorder,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DeckScopeSelector(
    selectedScope: DeckScope,
    availableUnits: List<Int>,
    onSelectScope: (DeckScope) -> Unit,
) {
    val semanticColors = LocalQuizSemanticColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semanticColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val primaryScopes = listOf(
                    DeckScope.AllWords to "All (402)",
                    DeckScope.PartOnly(1) to "Part 1 (176)",
                    DeckScope.PartOnly(2) to "Part 2 (226)",
                )
                primaryScopes.forEach { (scope, label) ->
                    val isSelected = selectedScope == scope
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectScope(scope) },
                        label = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scope_chip_${label.lowercase().replace(" ", "_")}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Or focus on a single unit:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(availableUnits) { unit ->
                        val isSelected = selectedScope == DeckScope.SingleUnit(unit)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectScope(DeckScope.SingleUnit(unit)) },
                            label = {
                                Text(
                                    text = "Unit $unit",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            modifier = Modifier.testTag("unit_chip_$unit"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionSettingsCard(
    questionCount: Int,
    scopedWordCount: Int,
    showIpa: Boolean,
    autoPronounce: Boolean,
    onSelectQuestionCount: (Int) -> Unit,
    onToggleShowIpa: (Boolean) -> Unit,
    onToggleAutoPronounce: (Boolean) -> Unit,
) {
    val semanticColors = LocalQuizSemanticColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semanticColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.label_question_count),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val options = listOf(10 to "10", 15 to "15", 20 to "20", 0 to "All ($scopedWordCount)")
                options.forEach { (count, label) ->
                    FilterChip(
                        selected = questionCount == count,
                        onClick = { onSelectQuestionCount(count) },
                        label = {
                            Text(
                                text = label,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("count_chip_$count"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.label_show_ipa),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Switch(
                    checked = showIpa,
                    onCheckedChange = onToggleShowIpa,
                    modifier = Modifier.testTag("toggle_show_ipa"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.label_auto_pronounce),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Switch(
                    checked = autoPronounce,
                    onCheckedChange = onToggleAutoPronounce,
                    modifier = Modifier.testTag("toggle_auto_pronounce"),
                )
            }
        }
    }
}
