package com.example.nallanudibridgedictionaryfortechnicalterms.ui.quiz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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

    var history by remember {
        mutableStateOf<List<QuizHistory>>(emptyList())
    }

    // 🔥 Load quiz history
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
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

            // 🔥 Top spacing
            Spacer(modifier = Modifier.height(30.dp))

            // 🔥 Title
            Text(
                text = "Quiz History",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 🔥 Empty history
            if (history.isEmpty()) {

                Box(
                    modifier = Modifier.weight(1f),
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

                    // 🔥 Quiz cards
                    items(history) { item ->

                        HistoryCard(
                            item = item,
                            onDelete = {

                                // 🔥 remove from UI
                                history = history.filter {
                                    it.id != item.id
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // 🔥 Analytics section
                    item {

                        val avgScore =
                            history.map {
                                (it.score * 100) / it.total
                            }.average()

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {

                                Text(
                                    text = "Quiz Analytics",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFE65100)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Total Attempts: ${history.size}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "Average Performance: ${avgScore.toInt()}%",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // 🔥 Average performance progress
                                LinearProgressIndicator(
                                    progress = { (avgScore / 100).toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp),
                                    color = Color(0xFFE65100),
                                    trackColor = Color.LightGray
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // 🔥 Graph title
                                Text(
                                    text = "Performance Graph",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // 🔥 Graph Card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(0xFFFFF8E1)
                                    )
                                ) {

                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp)
                                    ) {

                                        val graphData = history.takeLast(6)

                                        if (graphData.isNotEmpty()) {

                                            val maxHeight = size.height

                                            val spacing = 30f

                                            val totalBars = graphData.size

                                            val barWidth =
                                                (size.width - (spacing * totalBars))/ totalBars

                                            graphData.forEachIndexed { index, item ->

                                                val percentage =
                                                    item.score.toFloat() /
                                                            item.total.toFloat()

                                                val barHeight =
                                                    maxHeight * percentage

                                                val barColor = when {
                                                    percentage >= 0.8f ->
                                                        Color(0xFF2E7D32)

                                                    percentage >= 0.5f ->
                                                        Color(0xFFF9A825)

                                                    else ->
                                                        Color(0xFFC62828)
                                                }

                                                drawRoundRect(
                                                    color = barColor,

                                                    topLeft = Offset(
                                                        x = index *
                                                                (barWidth + spacing),

                                                        y = maxHeight - barHeight
                                                    ),

                                                    size = Size(
                                                        width = barWidth,
                                                        height = barHeight
                                                    ),

                                                    cornerRadius = CornerRadius(
                                                        18f,
                                                        18f
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            // 🔥 Back button
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Text(
                    text = "Back",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun HistoryCard(
    item: QuizHistory,
    onDelete: () -> Unit
) {

    val percentage = (item.score * 100) / item.total

    val performanceColor = when {
        percentage >= 80 -> Color(0xFF2E7D32)
        percentage >= 50 -> Color(0xFFF9A825)
        else -> Color(0xFFC62828)
    }

    val formattedDate = remember(item.date) {

        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(Date(item.date))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1)
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            // 🔥 Score
            Text(
                text = "Score: ${item.score} / ${item.total}",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 🔥 Performance
            Text(
                text = "Performance: $percentage%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = performanceColor
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 🔥 Progress bar
            LinearProgressIndicator(
                progress = { percentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = performanceColor,
                trackColor = Color.LightGray
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 🔥 Date
            Text(
                text = "Date: $formattedDate",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 🔥 Remove button
            Button(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD84315)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {

                Text(
                    text = "Remove",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}