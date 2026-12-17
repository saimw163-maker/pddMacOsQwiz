package com.example.pddquiz.data.repository

import com.example.pddquiz.data.datasource.DbQuestionDataSource
import com.example.pddquiz.model.Question

class QuestionRepositoryImpl(
    private val dataSource: DbQuestionDataSource
) : QuestionRepository {
    override suspend fun getQuestions(): List<Question> {
        return dataSource.fetchQuestions()
    }
    override suspend fun getQuestionsByCategory(category: String): List<Question> {
        return dataSource.fetchQuestionsByCategory(category)
    }
}
