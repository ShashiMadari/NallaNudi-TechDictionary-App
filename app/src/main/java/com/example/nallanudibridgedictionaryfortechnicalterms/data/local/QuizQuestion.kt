package com.example.nallanudibridgedictionaryfortechnicalterms.data.local

data class QuizQuestion(
    val question: String,
    val correctAnswer: String,
    val options: List<String>
)