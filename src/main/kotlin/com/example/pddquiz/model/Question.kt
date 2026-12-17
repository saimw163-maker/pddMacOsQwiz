package com.example.pddquiz.model

data class Question(
    val id: Long,
    val title: String?,
    val text: String,
    val ticketNumber: Int?,
    val ticketCategory: String?,
    val options: List<String>,
    val correctAnswer: Int,
    val explanation: String?,
    val image: String?,
    val imageMediaType: String?
)
