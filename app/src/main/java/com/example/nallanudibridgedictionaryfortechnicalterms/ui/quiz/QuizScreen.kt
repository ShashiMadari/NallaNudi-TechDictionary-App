package com.example.nallanudibridgedictionaryfortechnicalterms.ui.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.AppDatabase
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.QuizHistory
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.QuizQuestion
import kotlinx.coroutines.launch

@Composable
fun QuizScreen(
    db: AppDatabase,
    onBack: () -> Unit
) {

    val scope = rememberCoroutineScope()

    var questions by remember { mutableStateOf(emptyList<QuizQuestion>()) }
    var currentIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }

    var showResult by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) } // 🔥 NEW

    // 🔥 NAVIGATION TO HISTORY
    if (showHistory) {
        QuizHistoryScreen(
            db = db,
            onBack = { showHistory = false }
        )
        return
    }

    // Load quiz
    LaunchedEffect(Unit) {
        questions = generateQuizQuestions(db.termDao())
    }

    // 🔄 Loading
    if (questions.isEmpty()) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                CircularProgressIndicator(color = Color(0xFFFF9800))

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Preparing Quiz...",
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        return   // 🔥 THIS LINE IS CRITICAL
    }

    // 🎉 RESULT SCREEN (UPDATED)
    if (showResult) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Quiz Completed 🎉",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Score: $score / ${questions.size}",
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 🔥 VIEW HISTORY BUTTON
            Button(
                onClick = { showHistory = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800)
                )
            ) {
                Text("View History", color = Color.White)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = onBack) {
                Text("Back")
            }
        }

        return
    }

    val current = questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // 🔥 Progress
        Text(
            text = "Question ${currentIndex + 1} / ${questions.size}",
            color = Color(0xFFE65100),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 🔥 Question
        Text(
            text = current.question,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 🔥 OPTIONS
        current.options.forEachIndexed { index, option ->

            val isCorrect = option == current.correctAnswer
            val isSelected = option == selectedAnswer

            val backgroundColor = when {
                selectedAnswer == null -> Color(0xFFFFF3E0)
                isCorrect -> Color(0xFFC8E6C9)     // ✅ green correct
                isSelected -> Color(0xFFFFCDD2)    // ❌ red wrong
                else -> Color(0xFFFFF3E0)
            }

            val optionLabel = ('A' + index)

            Button(
                onClick = {
                    if (selectedAnswer == null) {
                        selectedAnswer = option
                        if (option == current.correctAnswer) score++
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = backgroundColor)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // 🔥 Circle A/B/C/D
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = Color(0xFFE65100)
                    ) {
                        Text(
                            text = optionLabel.toString(),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // 🔥 LEFT ALIGNED TEXT
                    Text(
                        text = option,
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 🔥 NEXT BUTTON
        Button(
            onClick = {

                if (selectedAnswer == null) return@Button

                if (currentIndex < questions.lastIndex) {
                    currentIndex++
                    selectedAnswer = null
                } else {
                    showResult = true

                    // 🔥 SAVE HISTORY
                    scope.launch {
                        db.termDao().insertQuizHistory(
                            QuizHistory(
                                score = score,
                                total = questions.size
                            )
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF9800)
            )
        ) {
            Text("Next", color = Color.White)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}