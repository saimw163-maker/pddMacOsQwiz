package com.example.pddquiz.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.pddquiz.data.repository.QuestionRepository
import com.example.pddquiz.model.Question
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface QuizState {
    object Loading : QuizState
    data class Error(val message: String) : QuizState
    data class QuizReady(
        val questions: List<Question>,
        val currentQuestionIndex: Int = 0,
        val score: Int = 0,
        val selectedAnswer: Int? = null,
        val showExplanation: Boolean = false,
        val showResults: Boolean = false
    ) : QuizState
}

class QuizViewModel(
    private val questionRepository: QuestionRepository,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    var state by mutableStateOf<QuizState>(QuizState.Loading)
        private set

    private var loadJob: Job? = null

    /**
     * Загружает вопросы (по категории или все). Отменяет предыдущую незавершённую загрузку.
     */
    fun loadQuestions(category: String? = null) {
        loadJob?.cancel()
        state = QuizState.Loading
        loadJob = scope.launch {
            val result = withContext(ioDispatcher) {
                runCatching {
                    if (category != null) {
                        questionRepository.getQuestionsByCategory(category)
                    } else {
                        questionRepository.getQuestions()
                    }
                }
            }
            if (coroutineContext.isActive) {
                result.fold(
                    onSuccess = { questions ->
                        state = QuizState.QuizReady(questions = questions)
                    },
                    onFailure = { e ->
                        state = QuizState.Error(e.message ?: "Неизвестная ошибка")
                    }
                )
            }
        }
    }

    fun selectAnswer(question: Question, answerIndex: Int) {
        if (state !is QuizState.QuizReady) return
        val quizState = state as QuizState.QuizReady
        val isCorrect = answerIndex == question.correctAnswer
        state = QuizState.QuizReady(
            questions = quizState.questions,
            currentQuestionIndex = quizState.currentQuestionIndex,
            score = if (isCorrect) quizState.score + 1 else quizState.score,
            selectedAnswer = answerIndex,
            showExplanation = true,
            showResults = quizState.showResults
        )
    }

    fun nextQuestion() {
        if (state !is QuizState.QuizReady) return
        val quizState = state as QuizState.QuizReady
        val isLastQuestion = quizState.currentQuestionIndex == quizState.questions.size - 1
        state = if (isLastQuestion) {
            QuizState.QuizReady(
                questions = quizState.questions,
                currentQuestionIndex = quizState.currentQuestionIndex,
                score = quizState.score,
                selectedAnswer = null,
                showExplanation = false,
                showResults = true
            )
        } else {
            QuizState.QuizReady(
                questions = quizState.questions,
                currentQuestionIndex = quizState.currentQuestionIndex + 1,
                score = quizState.score,
                selectedAnswer = null,
                showExplanation = false,
                showResults = false
            )
        }
    }

    fun getCurrentQuestion(): Question? {
        val quizState = state as? QuizState.QuizReady ?: return null
        return quizState.questions.getOrNull(quizState.currentQuestionIndex)
    }

    fun getCurrentQuestionIndex(): Int {
        return (state as? QuizState.QuizReady)?.currentQuestionIndex ?: 0
    }

    fun getTotalQuestions(): Int {
        return (state as? QuizState.QuizReady)?.questions?.size ?: 0
    }

    fun getScore(): Int {
        return (state as? QuizState.QuizReady)?.score ?: 0
    }

    fun isAnswered(): Boolean {
        return (state as? QuizState.QuizReady)?.selectedAnswer != null
    }

    fun isShowResults(): Boolean {
        return (state as? QuizState.QuizReady)?.showResults == true
    }

    fun isShowExplanation(): Boolean {
        return (state as? QuizState.QuizReady)?.showExplanation == true
    }
}
