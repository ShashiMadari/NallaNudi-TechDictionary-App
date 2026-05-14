package com.example.nallanudibridgedictionaryfortechnicalterms.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.statusBarsPadding

import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.AppDatabase
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.SavedTerm

import kotlinx.coroutines.launch
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
@Composable
fun SavedScreen(
    db: AppDatabase,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var savedList by remember { mutableStateOf<List<SavedTerm>>(emptyList()) }
    var expandedWord by remember { mutableStateOf<String?>(null) }


    val context = LocalContext.current

    val tts = remember { TextToSpeech(context, null) }

    LaunchedEffect(Unit) {
        tts.language = Locale.US
        tts.setSpeechRate(0.9f)
    }
    LaunchedEffect(Unit) {
        savedList = db.termDao().getSavedTerms()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF3E0),
                        Color(0xFFFFCC80),
                        Color(0xFFFFE0B2),
                        Color(0xFFFFFFFF)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()) // ✅ scrollable
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            // 🔥 Title (LEFT aligned like you asked)
            Text(
                text = "My Saved Words",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start // ✅ left justified
            )

            Spacer(modifier = Modifier.height(16.dp))

            savedList.forEach { term ->

                val isExpanded = expandedWord == term.englishWord

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clickable {
                            expandedWord =
                                if (isExpanded) null else term.englishWord
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    ),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        // 🔥 English word
                        Text(
                            term.englishWord,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // 🔥 Kannada bigger
                        Text(
                            term.kannadaMeaning,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )

                        if (isExpanded) {

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()

                            Spacer(modifier = Modifier.height(10.dp))

                            // 🔥 Explanation
                            Text(
                                text = "Explanation",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "EN: ${term.englishExplanation}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF4E342E)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "KN: ${term.kannadaExplanation}",
                                fontSize = 17.sp, // slightly bigger
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF6D4C41)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // 🔥 Example
                            Text(
                                text = "Example",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "EN: ${term.englishExample}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF4E342E)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "KN: ${term.kannadaExample}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF6D4C41)
                            )
                        }
                        // 🔥 Buttons row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Button(
                                onClick = {
                                    tts.speak(
                                        term.englishWord,
                                        TextToSpeech.QUEUE_FLUSH,
                                        null,
                                        null
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF9800)
                                )
                            ) {
                                Text("Pronounce", color = Color.White)
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        db.termDao().deleteSavedTerm(term.englishWord)
                                        savedList = db.termDao().getSavedTerms()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD84315)
                                )
                            ) {
                                Text("Remove", color = Color.White)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800)
                )
            ) {
                Text("Back", color = Color.White)
            }
        }
    }
}