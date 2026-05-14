package com.example.nallanudibridgedictionaryfortechnicalterms.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.AppDatabase
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.QuizHistory
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.QuizQuestion
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
@Composable
fun QuizScreen(
    db: AppDatabase,
    onBack: () -> Unit,

){

    val scope = rememberCoroutineScope()

    var questions by remember { mutableStateOf(emptyList<QuizQuestion>()) }

    var currentIndex by remember { mutableStateOf(0) }

    var score by remember { mutableStateOf(0) }

    var selectedAnswer by remember { mutableStateOf<String?>(null) }

    var showResult by remember { mutableStateOf(false) }

    var showHistory by remember { mutableStateOf(false) }

    // 🔥 Quiz History Screen
    if (showHistory) {

        QuizHistoryScreen(
            db = db,
            onBack = { showHistory = false }
        )

        return
    }

    // 🔥 Load Quiz
    LaunchedEffect(Unit) {

        val dao = db.termDao()

        var list = dao.getAllTerms()

        while (list.size < 4) {
            kotlinx.coroutines.delay(300)
            list = dao.getAllTerms()
        }

        questions = generateQuizQuestions(dao)
    }

    // 🔥 Loading Screen
    if (questions.isEmpty()) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                CircularProgressIndicator(
                    color = Color(0xFFFF9800)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Preparing Quiz...",
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        return
    }

    // 🔥 Result Screen
    if (showResult) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF3E0),
                            Color(0xFFFFE0B2),
                            Color.White
                        )
                    )
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Quiz Completed 🎉",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE65100)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Your Score",
                            fontSize = 20.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "$score / ${questions.size}",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = { showHistory = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800)
                    )
                ) {

                    Text(
                        "View Quiz History",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF90CAF9)
                    )
                ) {

                    Text(
                        "Back",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        return
    }

    val current = questions[currentIndex]

    // 🔥 Main Quiz UI
    Box(
        modifier = Modifier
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
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            // 🔥 Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Question ${currentIndex + 1} / ${questions.size}",
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )

                OutlinedButton(
                    onClick = { showHistory = true }
                ) {

                    Text(
                        "Quiz History",
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔥 Question Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        text = current.question,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🔥 Options
            current.options.forEachIndexed { index, option ->

                val isCorrect = option == current.correctAnswer

                val isSelected = option == selectedAnswer

                val backgroundColor = when {

                    selectedAnswer == null ->
                        Color(0xFFFFF8E1)

                    isCorrect ->
                        Color(0xFFA5D6A7) // ✅ darker green

                    isSelected ->
                        Color(0xFFEF9A9A) // ❌ soft red

                    else ->
                        Color(0xFFFFF8E1)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = backgroundColor
                    ),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.Top
                    ) {

                        // 🔥 Radio Button
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                if (selectedAnswer == null) {

                                    selectedAnswer = option

                                    if (option == current.correctAnswer) {
                                        score++
                                    }
                                }
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Color(0xFFE65100),
                                unselectedColor = Color.DarkGray
                            )
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        // 🔥 OPTION CONTENT
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {

                            // 🔥 OPTION LABEL
                            Text(
                                text = "${('A' + index)}.",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE65100),
                                fontSize = 20.sp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            // 🔥 OPTION TEXT
                            Text(
                                text = option,
                                modifier = Modifier.weight(1f),
                                fontSize = 20.sp,
                                lineHeight = 32.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🔥 Next Button
            Button(
                onClick = {

                    if (selectedAnswer == null) return@Button

                    if (currentIndex < questions.lastIndex) {

                        currentIndex++

                        selectedAnswer = null

                    } else {

                        showResult = true

                        // 🔥 Save Quiz History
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

                Text(
                    "Next",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔥 Back Button
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF90CAF9)
                )
            ) {

                Text(
                    "Back",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}