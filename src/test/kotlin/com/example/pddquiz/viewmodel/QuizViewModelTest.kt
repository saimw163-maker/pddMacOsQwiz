package com.example.pddquiz.viewmodel

import com.example.pddquiz.data.repository.QuestionRepository
import com.example.pddquiz.model.Question
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private fun question(
    id: Long = 1,
    options: List<String> = listOf("A", "B", "C", "D"),
    correctAnswer: Int = 0
): Question = Question(
    id = id,
    title = "title",
    text = "question text",
    ticketNumber = 1,
    ticketCategory = "A,B",
    options = options,
    correctAnswer = correctAnswer,
    explanation = null,
    image = null,
    imageMediaType = null
)

private class FakeRepository : QuestionRepository {
    var questions: List<Question> = emptyList()
    var exception: Exception? = null
    val calls = mutableListOf<String>()

    /** Когда включено — вызов блокируется до complete() соответствующего гейта. */
    var blockUntilGate = false
    val gates = mutableListOf<CompletableDeferred<Unit>>()

    override suspend fun getQuestions(): List<Question> {
        calls.add("all")
        exception?.let { throw it }
        if (blockUntilGate) {
            val gate = CompletableDeferred<Unit>()
            gates.add(gate)
            gate.await()
        }
        return questions
    }

    override suspend fun getQuestionsByCategory(category: String): List<Question> {
        calls.add("category:$category")
        exception?.let { throw it }
        if (blockUntilGate) {
            val gate = CompletableDeferred<Unit>()
            gates.add(gate)
            gate.await()
        }
        return questions
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    @Test
    fun loadQuestionsWithoutCategoryCallsGetQuestions() = runTest {
        val repo = FakeRepository().apply { questions = listOf(question()) }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))

        vm.loadQuestions()
        advanceUntilIdle()

        assertEquals(listOf("all"), repo.calls)
        assertIs<QuizState.QuizReady>(vm.state)
    }

    @Test
    fun loadQuestionsByCategoryCallsRepository() = runTest {
        val repo = FakeRepository().apply { questions = listOf(question()) }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))

        vm.loadQuestions("C,D")
        advanceUntilIdle()

        assertEquals(listOf("category:C,D"), repo.calls)
        val state = assertIs<QuizState.QuizReady>(vm.state)
        assertEquals(1, state.questions.size)
        assertEquals(0, state.currentQuestionIndex)
        assertEquals(0, state.score)
        assertEquals(null, state.selectedAnswer)
    }

    @Test
    fun loadQuestionsEmptyResultGivesEmptyReadyState() = runTest {
        val vm = QuizViewModel(FakeRepository(), this, StandardTestDispatcher(testScheduler))

        vm.loadQuestions()
        advanceUntilIdle()

        val state = assertIs<QuizState.QuizReady>(vm.state)
        assertTrue(state.questions.isEmpty())
    }

    @Test
    fun loadQuestionsFailureGivesErrorWithMessage() = runTest {
        val repo = FakeRepository().apply { exception = RuntimeException("БД недоступна") }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))

        vm.loadQuestions()
        advanceUntilIdle()

        val state = assertIs<QuizState.Error>(vm.state)
        assertEquals("БД недоступна", state.message)
    }

    @Test
    fun loadQuestionsFailureWithoutMessageGivesFallback() = runTest {
        val repo = FakeRepository().apply { exception = RuntimeException() }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))

        vm.loadQuestions()
        advanceUntilIdle()

        val state = assertIs<QuizState.Error>(vm.state)
        assertEquals("Неизвестная ошибка", state.message)
    }

    @Test
    fun selectAnswerCorrectIncrementsScoreAndShowsExplanation() = runTest {
        val repo = FakeRepository().apply { questions = listOf(question()) }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))
        vm.loadQuestions()
        advanceUntilIdle()

        vm.selectAnswer(question(), 0)

        val state = assertIs<QuizState.QuizReady>(vm.state)
        assertEquals(1, state.score)
        assertEquals(0, state.selectedAnswer)
        assertTrue(state.showExplanation)
    }

    @Test
    fun selectAnswerWrongKeepsScore() = runTest {
        val repo = FakeRepository().apply { questions = listOf(question()) }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))
        vm.loadQuestions()
        advanceUntilIdle()

        vm.selectAnswer(question(), 2)

        val state = assertIs<QuizState.QuizReady>(vm.state)
        assertEquals(0, state.score)
        assertEquals(2, state.selectedAnswer)
        assertTrue(state.showExplanation)
    }

    @Test
    fun selectAnswerIgnoredOutsideQuizReady() = runTest {
        val vm = QuizViewModel(FakeRepository(), this, StandardTestDispatcher(testScheduler))

        vm.selectAnswer(question(), 0)

        assertIs<QuizState.Loading>(vm.state)
    }

    @Test
    fun nextQuestionAdvancesIndexAndResetsSelection() = runTest {
        val repo = FakeRepository().apply {
            questions = listOf(question(id = 1), question(id = 2))
        }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))
        vm.loadQuestions()
        advanceUntilIdle()

        vm.selectAnswer(question(id = 1), 0)
        vm.nextQuestion()

        val state = assertIs<QuizState.QuizReady>(vm.state)
        assertEquals(1, state.currentQuestionIndex)
        assertEquals(null, state.selectedAnswer)
        assertEquals(false, state.showExplanation)
        assertEquals(false, state.showResults)
    }

    @Test
    fun nextQuestionOnLastShowsResults() = runTest {
        val repo = FakeRepository().apply {
            questions = listOf(question(id = 1), question(id = 2))
        }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))
        vm.loadQuestions()
        advanceUntilIdle()

        vm.nextQuestion()
        vm.nextQuestion()

        val state = assertIs<QuizState.QuizReady>(vm.state)
        assertEquals(1, state.currentQuestionIndex)
        assertTrue(state.showResults)
    }

    @Test
    fun getCurrentQuestionReturnsNullBeforeLoad() = runTest {
        val vm = QuizViewModel(FakeRepository(), this, StandardTestDispatcher(testScheduler))

        assertEquals(null, vm.getCurrentQuestion())
    }

    @Test
    fun secondLoadCancelsFirstOne() = runTest {
        val repo = FakeRepository().apply {
            questions = listOf(question())
            blockUntilGate = true
        }
        val vm = QuizViewModel(repo, this, StandardTestDispatcher(testScheduler))

        vm.loadQuestions()
        advanceUntilIdle() // первая загрузка заблокирована на гейте
        vm.loadQuestions() // отменяет первую, вторая блокируется на новом гейте
        advanceUntilIdle()

        assertEquals(2, repo.gates.size)

        // Доводим до конца только самую свежую загрузку
        repo.gates.last().complete(Unit)
        advanceUntilIdle()
        assertIs<QuizState.QuizReady>(vm.state)

        // Завершение отменённой загрузки не должно менять состояние
        repo.gates.first().complete(Unit)
        advanceUntilIdle()
        val state = assertIs<QuizState.QuizReady>(vm.state)
        assertEquals(1, state.questions.size)
        assertEquals(2, repo.calls.size)
    }
}
