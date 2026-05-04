package com.example.nallanudibridgedictionaryfortechnicalterms.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Term::class,
        SavedTerm::class,
        QuizHistory::class   // 🔥 ADD THIS
    ],
    version = 3
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun termDao(): TermDao
}