package com.example.pddquiz

import androidx.compose.runtime.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.pddquiz.di.AppContainer
import com.example.pddquiz.ui.navigation.AppNavigation
import com.example.pddquiz.ui.navigation.AppScreen
import com.example.pddquiz.ui.theme.PddTheme
import com.example.pddquiz.viewmodel.QuizState

fun main() {
    application {
        val container = remember { AppContainer() }
        DisposableEffect(Unit) {
            onDispose {
                container.shutdown()
            }
        }

        Window(
            onCloseRequest = {
                exitApplication()
            },
            state = rememberWindowState(),
            title = "Викторина ПДД"
        ) {
            val viewModel = container.quizViewModel
            var selectedCategory by remember { mutableStateOf<String?>(null) }

            PddTheme {
                val state = viewModel.state
                val quizReady = state as? QuizState.QuizReady

                val appScreen = when (state) {
                    is QuizState.Loading ->
                        if (selectedCategory != null) AppScreen.Loading else AppScreen.Category
                    is QuizState.Error -> AppScreen.Error
                    is QuizState.QuizReady -> when {
                        state.questions.isEmpty() -> AppScreen.Empty
                        state.showResults -> AppScreen.Results
                        else -> AppScreen.Quiz
                    }
                }

                AppNavigation(
                    screen = appScreen,
                    questions = quizReady?.questions ?: emptyList(),
                    currentQuestionIndex = quizReady?.currentQuestionIndex ?: 0,
                    score = quizReady?.score ?: 0,
                    selectedAnswer = quizReady?.selectedAnswer,
                    onAnswerSelected = { answerIndex ->
                        viewModel.getCurrentQuestion()?.let { question ->
                            viewModel.selectAnswer(question, answerIndex)
                        }
                    },
                    onNext = {
                        viewModel.nextQuestion()
                    },
                    onRestart = {
                        viewModel.loadQuestions(selectedCategory)
                    },
                    onCategorySelected = { category ->
                        selectedCategory = category
                        viewModel.loadQuestions(category)
                    },
                    onRetry = {
                        viewModel.loadQuestions(selectedCategory)
                    },
                    errorMessage = (state as? QuizState.Error)?.message
                )
            }
        }
    }
}
