package com.example.nallanudibridgedictionaryfortechnicalterms.data.local
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_history")
data class QuizHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val score: Int,
    val total: Int,
    val date: Long = System.currentTimeMillis()
)