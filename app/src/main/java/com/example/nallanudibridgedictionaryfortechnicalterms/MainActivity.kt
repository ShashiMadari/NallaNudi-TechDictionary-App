package com.example.nallanudibridgedictionaryfortechnicalterms

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.nallanudibridgedictionaryfortechnicalterms.data.loadTermsFromJson
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.AppDatabase
import com.example.nallanudibridgedictionaryfortechnicalterms.ui.home.HomeScreen
import com.example.nallanudibridgedictionaryfortechnicalterms.ui.home.SavedScreen
import com.example.nallanudibridgedictionaryfortechnicalterms.ui.theme.NallaNudiBridgeDictionaryForTechnicalTermsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "terms_db"
        )
            .fallbackToDestructiveMigration()
            .build()

        // ✅ FIX: Insert only if DB is empty
        lifecycleScope.launch {
            try {
                Log.d("DB_DEBUG", "Step 1: Coroutine started")

                val existing = db.termDao().getAllTerms()   // 🔥 ADD THIS

                if (existing.isEmpty()) {                   // 🔥 ADD THIS

                    val terms = loadTermsFromJson(applicationContext)

                    Log.d("DB_DEBUG", "Step 2: Loaded size = ${terms.size}")

                    db.termDao().insertAll(terms)

                    Log.d("DB_DEBUG", "Step 3: Inserted into DB")
                } else {
                    Log.d("DB_DEBUG", "DB already has data, skipping insert")
                }

            } catch (e: Exception) {
                Log.e("DB_ERROR", "FAILED", e)
            }
        }

        setContent {
            NallaNudiBridgeDictionaryForTechnicalTermsTheme {

                var showSaved by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    if (showSaved) {
                        SavedScreen(
                            db = db,
                            onBack = { showSaved = false },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        HomeScreen(
                            db = db,
                            modifier = Modifier.padding(innerPadding),
                            onViewSaved = { showSaved = true }
                        )
                    }
                }
            }
        }
    }
}