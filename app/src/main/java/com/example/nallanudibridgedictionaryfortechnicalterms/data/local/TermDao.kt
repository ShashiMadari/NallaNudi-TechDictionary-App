package com.example.nallanudibridgedictionaryfortechnicalterms.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TermDao {

    // ✅ 1. Exact search (for result display)
    @Query("""
        SELECT * FROM terms 
        WHERE LOWER(englishWord) = LOWER(:query) 
        LIMIT 1
    """)
    suspend fun searchExact(query: String): Term?


    // ✅ 2. Suggestions (Google-like dropdown)
    @Query("""
        SELECT DISTINCT * FROM terms 
        WHERE LOWER(englishWord) LIKE LOWER(:query)
        ORDER BY englishWord ASC
        LIMIT 10
    """)
    suspend fun searchSuggestions(query: String): List<Term>


    // ✅ Insert data
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(terms: List<Term>)


    // ✅ Save term
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTerm(term: SavedTerm)


    // ✅ Get all saved
    @Query("SELECT * FROM saved_terms")
    suspend fun getSavedTerms(): List<SavedTerm>


    // ✅ Delete saved
    @Query("DELETE FROM saved_terms WHERE englishWord = :word")
    suspend fun deleteSavedTerm(word: String)


    // ==============================
    // 🔥 QUIZ FEATURES (ADDED ONLY)
    // ==============================

    // ✅ Get all terms (for quiz generation)
    @Query("SELECT * FROM terms")
    suspend fun getAllTerms(): List<Term>


    // ✅ Insert quiz history
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizHistory(history: QuizHistory)


    // ✅ Get quiz history
    @Query("SELECT * FROM quiz_history ORDER BY date DESC")
    suspend fun getQuizHistory(): List<QuizHistory>
}