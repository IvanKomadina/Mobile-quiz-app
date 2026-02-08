package com.example.quiz

data class QuizResult(
    val userId: String = "",
    val score: Int = 0,
    val timeTaken: Long = 0,
    val timestamp: Long = 0
)
