package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.LexiQuizViewModel
import com.example.ui.navigation.LexiQuizRoutes
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.WordBankScreen
import com.example.ui.theme.LexiQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LexiQuizTheme {
                LexiQuizApp()
            }
        }
    }
}

@Composable
fun LexiQuizApp(
    viewModel: LexiQuizViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: LexiQuizRoutes.ROUTE_HOME

    val showTopLevelNav = currentRoute == LexiQuizRoutes.ROUTE_HOME ||
        currentRoute == LexiQuizRoutes.ROUTE_WORD_BANK

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showTopLevelNav && useNavRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    NavigationRailItem(
                        selected = currentRoute == LexiQuizRoutes.ROUTE_HOME,
                        onClick = {
                            navController.navigate(LexiQuizRoutes.ROUTE_HOME) {
                                popUpTo(LexiQuizRoutes.ROUTE_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == LexiQuizRoutes.ROUTE_HOME) {
                                    Icons.Rounded.Quiz
                                } else {
                                    Icons.Outlined.Quiz
                                },
                                contentDescription = stringResource(R.string.nav_quiz_hub),
                            )
                        },
                        label = { Text(stringResource(R.string.nav_quiz_hub)) },
                        modifier = Modifier.testTag("nav_quiz_hub"),
                    )
                    NavigationRailItem(
                        selected = currentRoute == LexiQuizRoutes.ROUTE_WORD_BANK,
                        onClick = {
                            navController.navigate(LexiQuizRoutes.ROUTE_WORD_BANK) {
                                popUpTo(LexiQuizRoutes.ROUTE_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == LexiQuizRoutes.ROUTE_WORD_BANK) {
                                    Icons.AutoMirrored.Rounded.LibraryBooks
                                } else {
                                    Icons.AutoMirrored.Outlined.LibraryBooks
                                },
                                contentDescription = stringResource(R.string.nav_word_bank),
                            )
                        },
                        label = { Text(stringResource(R.string.nav_word_bank)) },
                        modifier = Modifier.testTag("nav_word_bank"),
                    )
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showTopLevelNav && !useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == LexiQuizRoutes.ROUTE_HOME,
                                onClick = {
                                    navController.navigate(LexiQuizRoutes.ROUTE_HOME) {
                                        popUpTo(LexiQuizRoutes.ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == LexiQuizRoutes.ROUTE_HOME) {
                                            Icons.Rounded.Quiz
                                        } else {
                                            Icons.Outlined.Quiz
                                        },
                                        contentDescription = stringResource(R.string.nav_quiz_hub),
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_quiz_hub)) },
                                modifier = Modifier.testTag("nav_quiz_hub"),
                            )
                            NavigationBarItem(
                                selected = currentRoute == LexiQuizRoutes.ROUTE_WORD_BANK,
                                onClick = {
                                    navController.navigate(LexiQuizRoutes.ROUTE_WORD_BANK) {
                                        popUpTo(LexiQuizRoutes.ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == LexiQuizRoutes.ROUTE_WORD_BANK) {
                                            Icons.AutoMirrored.Rounded.LibraryBooks
                                        } else {
                                            Icons.AutoMirrored.Outlined.LibraryBooks
                                        },
                                        contentDescription = stringResource(R.string.nav_word_bank),
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_word_bank)) },
                                modifier = Modifier.testTag("nav_word_bank"),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = LexiQuizRoutes.ROUTE_HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    composable(LexiQuizRoutes.ROUTE_HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onQuickChallenge = {
                                viewModel.startQuickChallenge()
                                navController.navigate(LexiQuizRoutes.ROUTE_QUIZ)
                            },
                            onStartCustomQuiz = {
                                viewModel.startConfiguredQuiz()
                                navController.navigate(LexiQuizRoutes.ROUTE_QUIZ)
                            },
                            onSelectMode = viewModel::selectMode,
                            onSelectScope = viewModel::selectScope,
                            onSelectQuestionCount = viewModel::selectQuestionCount,
                            onToggleShowIpa = viewModel::toggleShowIpa,
                            onToggleAutoPronounce = viewModel::toggleAutoPronounce,
                        )
                    }

                    composable(LexiQuizRoutes.ROUTE_WORD_BANK) {
                        WordBankScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onPartFilterChange = viewModel::updatePartFilter,
                            onUnitFilterChange = viewModel::updateUnitFilter,
                            onSpeakWord = viewModel::speakWord,
                            onQuizUnit = { unit ->
                                viewModel.startUnitQuiz(unit)
                                navController.navigate(LexiQuizRoutes.ROUTE_QUIZ)
                            },
                        )
                    }

                    composable(LexiQuizRoutes.ROUTE_QUIZ) {
                        val activeQuiz = uiState.activeQuiz
                        if (activeQuiz != null) {
                            QuizScreen(
                                quizState = activeQuiz,
                                showIpa = uiState.preferences.showIpa,
                                onSelectOption = viewModel::submitAnswer,
                                onAdvance = {
                                    val finished = viewModel.advanceQuestion()
                                    if (finished) {
                                        navController.navigate(LexiQuizRoutes.ROUTE_RESULTS) {
                                            popUpTo(LexiQuizRoutes.ROUTE_QUIZ) { inclusive = true }
                                        }
                                    }
                                },
                                onSpeakWord = viewModel::speakWord,
                                onConfirmExit = {
                                    viewModel.quitQuiz()
                                    navController.popBackStack(
                                        LexiQuizRoutes.ROUTE_HOME,
                                        inclusive = false,
                                    )
                                },
                            )
                        }
                    }

                    composable(LexiQuizRoutes.ROUTE_RESULTS) {
                        val activeQuiz = uiState.activeQuiz
                        if (activeQuiz != null) {
                            ResultsScreen(
                                quizState = activeQuiz,
                                showIpa = uiState.preferences.showIpa,
                                onPracticeMissed = {
                                    viewModel.practiceMissedWords()
                                    navController.navigate(LexiQuizRoutes.ROUTE_QUIZ) {
                                        popUpTo(LexiQuizRoutes.ROUTE_RESULTS) { inclusive = true }
                                    }
                                },
                                onPlayAgain = {
                                    viewModel.replayCurrentQuiz()
                                    navController.navigate(LexiQuizRoutes.ROUTE_QUIZ) {
                                        popUpTo(LexiQuizRoutes.ROUTE_RESULTS) { inclusive = true }
                                    }
                                },
                                onBackToHub = {
                                    viewModel.quitQuiz()
                                    navController.popBackStack(
                                        LexiQuizRoutes.ROUTE_HOME,
                                        inclusive = false,
                                    )
                                },
                                onSpeakWord = viewModel::speakWord,
                            )
                        }
                    }
                }
            }
        }
    }
}
