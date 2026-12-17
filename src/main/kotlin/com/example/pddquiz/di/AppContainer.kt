package com.example.pddquiz.di

import com.example.pddquiz.data.datasource.DbQuestionDataSource
import com.example.pddquiz.data.repository.QuestionRepository
import com.example.pddquiz.data.repository.QuestionRepositoryImpl
import com.example.pddquiz.db.DatabaseManager
import com.example.pddquiz.viewmodel.QuizViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class AppContainer {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val databaseManagerLazy = lazy { DatabaseManager() }
    val databaseManager: DatabaseManager by databaseManagerLazy
    val dataSource: DbQuestionDataSource by lazy {
        DbQuestionDataSource(databaseManager)
    }
    val questionRepository: QuestionRepository by lazy {
        QuestionRepositoryImpl(dataSource)
    }
    val quizViewModel: QuizViewModel by lazy {
        QuizViewModel(questionRepository, applicationScope)
    }

    fun shutdown() {
        applicationScope.cancel()
        if (databaseManagerLazy.isInitialized()) {
            databaseManager.close()
        }
    }
}
