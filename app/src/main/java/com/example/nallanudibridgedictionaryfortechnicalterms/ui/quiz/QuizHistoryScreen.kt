package com.example.nallanudibridgedictionaryfortechnicalterms.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun QuizHistoryScreen(
    db: AppDatabase,
    onBack: () -> Unit
) {

    var history by remember { mutableStateOf<List<QuizHistory>>(emptyList()) }

    LaunchedEffect(Unit) {
        history = db.termDao().getQuizHistory()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF3E0),
                        Color(0xFFFFE0B2),
                        Color(0xFFFFFFFF)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Quiz History",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (history.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No quiz attempts yet 🚀",
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {

                    items(history) { item ->

                        HistoryCard(item)

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800)
                )
            ) {
                Text("Back", color = Color.White)
            }
        }
    }
}

@Composable
fun HistoryCard(item: QuizHistory) {

    val percentage = (item.score * 100) / item.total

    val performanceColor = when {
        percentage >= 80 -> Color(0xFF2E7D32)
        percentage >= 50 -> Color(0xFFF9A825)
        else -> Color(0xFFC62828)
    }

    val formattedDate = remember(item.date) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(item.date))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1)
        ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Score: ${item.score} / ${item.total}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Performance: $percentage%",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = performanceColor
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Date: $formattedDate",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}