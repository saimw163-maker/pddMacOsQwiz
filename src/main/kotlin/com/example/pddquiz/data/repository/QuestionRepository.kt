package com.example.pddquiz.data.repository

import com.example.pddquiz.model.Question

interface QuestionRepository {
    suspend fun getQuestions(): List<Question>
    suspend fun getQuestionsByCategory(category: String): List<Question>
}
