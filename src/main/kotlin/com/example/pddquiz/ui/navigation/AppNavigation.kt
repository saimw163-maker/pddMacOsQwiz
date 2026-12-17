package com.example.pddquiz.ui.navigation

import androidx.compose.runtime.Composable
import com.example.pddquiz.model.Question
import com.example.pddquiz.ui.screens.CategoryScreen
import com.example.pddquiz.ui.screens.EmptyScreen
import com.example.pddquiz.ui.screens.ErrorScreen
import com.example.pddquiz.ui.screens.LoadingScreen
import com.example.pddquiz.ui.screens.QuizScreen
import com.example.pddquiz.ui.screens.ResultsScreen

sealed class AppScreen {
    object Category : AppScreen()
    object Loading : AppScreen()
    object Error : AppScreen()
    object Empty : AppScreen()
    object Quiz : AppScreen()
    object Results : AppScreen()
}

@Composable
fun AppNavigation(
    screen: AppScreen,
    questions: List<Question>,
    currentQuestionIndex: Int,
    score: Int,
    selectedAnswer: Int?,
    onAnswerSelected: (Int) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onRetry: () -> Unit,
    errorMessage: String? = null
) {
    when (screen) {
        AppScreen.Category -> CategoryScreen(
            onCategorySelected = onCategorySelected
        )
        AppScreen.Loading -> LoadingScreen()
        AppScreen.Error -> ErrorScreen(
            error = errorMessage ?: "Произошла ошибка при загрузке",
            onRetry = onRetry
        )
        AppScreen.Empty -> EmptyScreen()
        AppScreen.Quiz -> QuizScreen(
            questions = questions,
            currentQuestionIndex = currentQuestionIndex,
            selectedAnswer = selectedAnswer,
            onAnswerSelected = onAnswerSelected,
            onNext = onNext
        )
        AppScreen.Results -> ResultsScreen(
            score = score,
            total = questions.size,
            onRestart = onRestart
        )
    }
}
