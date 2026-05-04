package com.example.nallanudibridgedictionaryfortechnicalterms.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "terms",
    indices = [Index(value = ["englishWord"], unique = true)]
)
data class Term(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    val englishWord: String,
    val kannadaMeaning: String,

    val englishExplanation: String,
    val kannadaExplanation: String,

    val englishExample: String,
    val kannadaExample: String
)