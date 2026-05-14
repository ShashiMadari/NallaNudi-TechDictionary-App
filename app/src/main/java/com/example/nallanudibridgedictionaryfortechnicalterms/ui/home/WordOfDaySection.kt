package com.example.nallanudibridgedictionaryfortechnicalterms.ui.home

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.AppDatabase
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.SavedTerm
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.Term
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

@Composable
fun WordOfDaySection(
    db: AppDatabase
) {

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    var wordOfDay by remember {
        mutableStateOf<Term?>(null)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    // 🔥 TTS
    val tts = remember {
        TextToSpeech(context, null).apply {
            language = Locale.US
            setSpeechRate(0.75f)
        }
    }

    // 🔥 Load word
    LaunchedEffect(Unit) {

        val allTerms = db.termDao().getAllTerms()

        if (allTerms.isNotEmpty()) {

            val day =
                Calendar.getInstance()
                    .get(Calendar.DAY_OF_YEAR)

            val index = day % allTerms.size

            wordOfDay = allTerms[index]
        }
    }

    val word = wordOfDay ?: return

    Spacer(modifier = Modifier.height(24.dp))

    // 🔥 TITLE
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Color(0xFFFF9800)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "Word of the Day",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFE65100)
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 🔥 MAIN CARD
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                expanded = !expanded
            },

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        border = BorderStroke(
            1.dp,
            Color(0xFFFFCC80)
        ),

        elevation = CardDefaults.cardElevation(8.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF8E1),
                            Color.White
                        )
                    )
                )
                .padding(20.dp)
        ) {

            // 🔥 ENGLISH WORD
            Text(
                text = word.englishWord,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 🔥 KANNADA
            Text(
                text = word.kannadaMeaning,
                fontSize = 24.sp,
                color = Color(0xFF5D4037),
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 🔥 BUTTONS
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                // 🔥 Pronounce
                Button(
                    onClick = {

                        tts.speak(
                            word.englishWord,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            null
                        )
                    },

                    modifier = Modifier.weight(1f),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800)
                    )
                ) {

                    Text(
                        "Pronounce",
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 🔥 Save
                Button(
                    onClick = {

                        scope.launch {

                            db.termDao().saveTerm(
                                SavedTerm(
                                    englishWord = word.englishWord,
                                    kannadaMeaning = word.kannadaMeaning,
                                    englishExplanation = word.englishExplanation,
                                    kannadaExplanation = word.kannadaExplanation,
                                    englishExample = word.englishExample,
                                    kannadaExample = word.kannadaExample
                                )
                            )

                            Toast.makeText(
                                context,
                                "Saved successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },

                    modifier = Modifier.weight(1f),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800)
                    )
                ) {

                    Text(
                        "Save",
                        color = Color.White
                    )
                }
            }

            // 🔥 EXPAND SECTION
            if (expanded) {

                Spacer(modifier = Modifier.height(20.dp))

                Divider(
                    color = Color(0xFFFFCC80)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // ================= EXPLANATION =================

                Text(
                    text = "Explanation",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE65100)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "EN:",
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = word.englishExplanation,
                    color = Color(0xFF3E2723),
                    fontSize = 17.sp,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "KN:",
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = word.kannadaExplanation,
                    color = Color(0xFF3E2723),
                    fontSize = 17.sp,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ================= EXAMPLE =================

                Text(
                    text = "Example Usage",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE65100)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "EN:",
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = word.englishExample,
                    color = Color(0xFF3E2723),
                    fontSize = 17.sp,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "KN:",
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = word.kannadaExample,
                    color = Color(0xFF3E2723),
                    fontSize = 17.sp,
                    lineHeight = 28.sp
                )
            }
        }
    }
}