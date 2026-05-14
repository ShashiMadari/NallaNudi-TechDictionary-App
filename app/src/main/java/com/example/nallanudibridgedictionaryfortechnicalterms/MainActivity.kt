package com.example.nallanudibridgedictionaryfortechnicalterms

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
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

    @OptIn(ExperimentalAnimationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // 🔥 Edge-to-edge UI
        enableEdgeToEdge()

        // 🔥 Room Database
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "terms_db"
        )
            .fallbackToDestructiveMigration()
            .build()

        // 🔥 Insert JSON only once
        lifecycleScope.launch {

            try {

                Log.d(
                    "DB_DEBUG",
                    "Step 1: Coroutine started"
                )

                val existing =
                    db.termDao().getAllTerms()

                // 🔥 Insert only if DB empty
                if (existing.isEmpty()) {

                    val terms =
                        loadTermsFromJson(applicationContext)

                    Log.d(
                        "DB_DEBUG",
                        "Step 2: Loaded size = ${terms.size}"
                    )

                    db.termDao().insertAll(terms)

                    Log.d(
                        "DB_DEBUG",
                        "Step 3: Inserted into DB"
                    )

                } else {

                    Log.d(
                        "DB_DEBUG",
                        "DB already has data, skipping insert"
                    )
                }

            } catch (e: Exception) {

                Log.e(
                    "DB_ERROR",
                    "FAILED",
                    e
                )
            }
        }

        setContent {

            NallaNudiBridgeDictionaryForTechnicalTermsTheme {

                var showSaved by remember {
                    mutableStateOf(false)
                }

                // 🔥 Handle system back gesture
                BackHandler(enabled = showSaved) {
                    showSaved = false
                }

                // 🔥 Animated Screen Transition
                AnimatedContent(
                    targetState = showSaved,

                    transitionSpec = {

                        if (targetState) {

                            // 👉 Home → Saved
                            slideInHorizontally(
                                animationSpec = tween(350),
                                initialOffsetX = { it }
                            ) togetherWith

                                    slideOutHorizontally(
                                        animationSpec = tween(350),
                                        targetOffsetX = { -it / 3 }
                                    )

                        } else {

                            // 👉 Saved → Home
                            slideInHorizontally(
                                animationSpec = tween(350),
                                initialOffsetX = { -it }
                            ) togetherWith

                                    slideOutHorizontally(
                                        animationSpec = tween(350),
                                        targetOffsetX = { it / 3 }
                                    )
                        }
                    },

                    label = "screen_animation"
                ) { isSavedScreen ->

                    if (isSavedScreen) {

                        SavedScreen(
                            db = db,
                            onBack = {
                                showSaved = false
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                    } else {

                        HomeScreen(
                            db = db,
                            modifier = Modifier.fillMaxSize(),
                            onViewSaved = {
                                showSaved = true
                            }
                        )
                    }
                }
            }
        }
    }
}