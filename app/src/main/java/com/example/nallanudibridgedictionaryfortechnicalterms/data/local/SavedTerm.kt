package com.example.nallanudibridgedictionaryfortechnicalterms.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_terms")
data class SavedTerm(
    @PrimaryKey val englishWord: String, // unique
    val kannadaMeaning: String,
    val englishExplanation: String,
    val kannadaExplanation: String,
    val englishExample: String,
    val kannadaExample: String
)