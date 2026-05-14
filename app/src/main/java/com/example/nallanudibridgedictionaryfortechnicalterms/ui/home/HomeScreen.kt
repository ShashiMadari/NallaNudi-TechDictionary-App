package com.example.nallanudibridgedictionaryfortechnicalterms.ui.home

import android.speech.tts.TextToSpeech
import android.os.Build
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.*
import androidx.compose.ui.draw.alpha
import androidx.compose.animation.core.animateFloatAsState
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import kotlinx.coroutines.launch
import java.util.Locale
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.Term
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.AppDatabase
import androidx.compose.material.icons.filled.Close
import com.example.nallanudibridgedictionaryfortechnicalterms.ui.ai.getAIResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import android.widget.Toast
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.content.Context
import com.example.nallanudibridgedictionaryfortechnicalterms.ui.home.WordOfDaySection
fun isInternetAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false

    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun HomeScreen(
    db: AppDatabase,
    modifier: Modifier = Modifier,
    onViewSaved: () -> Unit   // ✅ ADD THIS
) {

    var searchText by remember { mutableStateOf("") }

    var meaning by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var selectedMode by remember { mutableStateOf("NORMAL") }
    var suggestions by remember { mutableStateOf<List<Term>>(emptyList()) }
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var showPronounceMenu by remember { mutableStateOf(false) }
    var showQuiz by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context, null).apply {
            language = Locale.US
        }
    }
    if (showQuiz) {
        com.example.nallanudibridgedictionaryfortechnicalterms.ui.quiz.QuizScreen(
            db = db,
            onBack = { showQuiz = false }
        )
        return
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
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {

            Text(
                text = "Nalla Nudi",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                    val cleanText = searchText.trim()

                    if (selectedMode == "NORMAL") {

                        // ❌ cancel any running AI job
                        searchJob?.cancel()

                        if (cleanText.isNotEmpty()) {
                            scope.launch {

                                // 🔍 Suggestions (remove duplicates)
                                suggestions = db.termDao()
                                    .searchSuggestions("$cleanText%")
                                    .distinctBy { it.englishWord }

                                val result = db.termDao().searchExact(cleanText)

                                meaning =
                                    if (result != null)
                                        "EN: ${result.englishWord}\n\nKN: ${result.kannadaMeaning}"
                                    else "Not Found"

                                explanation =
                                    if (result != null)
                                        "EN: ${result.englishExplanation}\n\nKN: ${result.kannadaExplanation}"
                                    else "Not Found"

                                example =
                                    if (result != null)
                                        "EN: ${result.englishExample}\n\nKN: ${result.kannadaExample}"
                                    else ""
                            }
                        } else {
                            suggestions = emptyList()
                            meaning = ""
                            explanation = ""
                            example = ""
                        }

                    } else if (selectedMode == "AI") {

                        // 🔥 cancel previous AI request
                        searchJob?.cancel()

                        if (cleanText.isNotEmpty() && cleanText.length >= 3) {

                            searchJob = scope.launch {

                                delay(700) // ⏳ debounce

                                if (!isInternetAvailable(context)) {
                                    Toast.makeText(
                                        context,
                                        "Ensure you are connected to the Internet",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    isLoading = false
                                    return@launch
                                }
                                try {
                                    isLoading = true   // 🔥 START LOADING

                                    val ai = getAIResult(cleanText)

                                    // ✅ update only if latest input
                                    if (cleanText == searchText.trim()) {
                                        meaning = ai.meaning
                                        explanation = ai.explanation
                                        example = ai.example
                                        suggestions = emptyList()
                                    }

                                } catch (e: Exception) {
                                    meaning = "Error fetching AI result"
                                    explanation = e.message ?: "Check internet connection"
                                    example = ""
                                } finally {
                                    isLoading = false  // 🔥 STOP LOADING
                                }
                            }

                        } else {
                            // ❌ reset everything
                            isLoading = false
                            meaning = ""
                            explanation = ""
                            example = ""
                            suggestions = emptyList()
                        }
                    }
                },

                placeholder = {
                    Text(
                        "Search e.g. Gravity",
                        color = Color(0xFF8D6E63)
                    )
                },

                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFFFF9800)
                    )
                },

                // ⭐ NEW ADDITION
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.clickable {
                                searchText = ""
                                suggestions = emptyList()
                                meaning = ""
                                explanation = ""
                                example = ""
                            }
                        )
                    }
                },

                shape = RoundedCornerShape(30.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFF9800),
                    unfocusedBorderColor = Color(0xFFFFCC80),
                    cursorColor = Color(0xFFFF9800),
                    focusedTextColor = Color(0xFF3E2723),
                    unfocusedTextColor = Color(0xFF3E2723)
                ),

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            )
            Spacer(modifier = Modifier.height(5.dp))
            if (suggestions.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        suggestions.forEach { term ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchText = term.englishWord
                                        suggestions = emptyList()

                                        meaning = "EN: ${term.englishWord}\n\nKN: ${term.kannadaMeaning}"
                                        explanation = "EN: ${term.englishExplanation}\n\nKN: ${term.kannadaExplanation}"
                                        example = "EN: ${term.englishExample}\n\nKN: ${term.kannadaExample}"
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(text = term.englishWord, color = Color(0xFF3E2723))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {

                Button(
                    onClick = { selectedMode = "NORMAL" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedMode == "NORMAL")
                            Color(0xFFFF9800)
                        else Color(0xFFFFE0B2)
                    )
                ) {
                    Text("Normal Mode", color = Color.Black)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = { selectedMode = "AI" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedMode == "AI")
                            Color(0xFFFF9800)
                        else Color(0xFFFFE0B2)
                    )
                ) {
                    Text("AI Mode", color = Color(0xFF5D4037))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    CircularProgressIndicator(
                        color = Color(0xFFFF9800),
                        strokeWidth = 4.dp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "AI is thinking...",
                        color = Color(0xFFBF360C),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(13.dp))
            Text("Meaning", fontWeight = FontWeight.Bold, color = Color(0xFFBF360C))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                border = BorderStroke(1.dp, Color(0xFFFFCC80))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // EN
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFF9800))
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            val enText = if (meaning.isEmpty()) "" else meaning.split("\n\n")[0]
                            val label = if (enText.contains(":")) enText.substringBefore(":") + ":" else ""
                            val value = if (enText.contains(":")) enText.substringAfter(":").trim() else enText

                            Text(label, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            Text(value, color = Color(0xFF3E2723))
                        }
                    }

                    Divider(color = Color(0xFFFFE0B2), thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

                    // KN
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFF9800))
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            val knText = if (meaning.contains("\n\n")) meaning.split("\n\n")[1] else ""
                            val label = if (knText.contains(":")) knText.substringBefore(":") + ":" else ""
                            val value = if (knText.contains(":")) knText.substringAfter(":").trim() else knText

                            Text(label, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            Text(value, color = Color(0xFF3E2723))
                        }
                    }
                }
            }


// ================= EXPLANATION =================
            Spacer(modifier = Modifier.height(16.dp))
            Text("Explanation", fontWeight = FontWeight.Bold, color = Color(0xFFBF360C))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                border = BorderStroke(1.dp, Color(0xFFFFCC80))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // EN
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFF9800))
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            val enText = if (explanation.isEmpty()) "" else explanation.split("\n\n")[0]
                            val label = if (enText.contains(":")) enText.substringBefore(":") + ":" else ""
                            val value = if (enText.contains(":")) enText.substringAfter(":").trim() else enText

                            Text(label, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            Text(value, color = Color(0xFF3E2723))
                        }
                    }

                    Divider(color = Color(0xFFFFE0B2), thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

                    // KN
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFF9800))
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            val knText = if (explanation.contains("\n\n")) explanation.split("\n\n")[1] else ""
                            val label = if (knText.contains(":")) knText.substringBefore(":") + ":" else ""
                            val value = if (knText.contains(":")) knText.substringAfter(":").trim() else knText

                            Text(label, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            Text(value, color = Color(0xFF3E2723))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

// ================= EXAMPLE =================

            Text("Example Usage", fontWeight = FontWeight.Bold, color = Color(0xFFBF360C))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                border = BorderStroke(1.dp, Color(0xFFFFCC80))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // EN
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFF9800))
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            val enText = if (example.isEmpty()) "" else example.split("\n\n")[0]
                            val label = if (enText.contains(":")) enText.substringBefore(":") + ":" else ""
                            val value = if (enText.contains(":")) enText.substringAfter(":").trim() else enText

                            Text(label, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            Text(value, color = Color(0xFF3E2723))
                        }
                    }

                    Divider(color = Color(0xFFFFE0B2), thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

                    // KN
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFF9800))
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            val knText = if (example.contains("\n\n")) example.split("\n\n")[1] else ""
                            val label = if (knText.contains(":")) knText.substringBefore(":") + ":" else ""
                            val value = if (knText.contains(":")) knText.substringAfter(":").trim() else knText

                            Text(label, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            Text(value, color = Color(0xFF3E2723))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {

                Box(modifier = Modifier.weight(1f)) {

                    Button(
                        onClick = {
                            if (searchText.isNotEmpty()) {
                                showPronounceMenu = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) {
                        Text("Pronounce", color = Color.White)
                    }

                    // 🔥 DROPDOWN MENU
                    DropdownMenu(
                        expanded = showPronounceMenu,
                        onDismissRequest = { showPronounceMenu = false },
                        modifier = Modifier
                            .background(
                                color = Color(0xFFFFF3E0), // light orange background
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                Color(0xFFFFCC80),
                                RoundedCornerShape(12.dp)
                            )
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Word (Pronounce)",
                                    color = Color(0xFF3E2723)
                                )
                            },
                            onClick = {
                                tts.language = Locale.US
                                tts.setSpeechRate(0.7f)
                                tts.speak(searchText, TextToSpeech.QUEUE_FLUSH, null, null)
                                showPronounceMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    "English Explanation",
                                    color = Color(0xFF3E2723)
                                )
                            },
                            onClick = {

                                val enText = if (explanation.isEmpty()) "" else explanation.split("\n\n")[0]
                                val cleanText = if (enText.contains(":"))
                                    enText.substringAfter(":").trim()
                                else enText

                                tts.language = Locale.US
                                tts.setSpeechRate(0.75f)
                                tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, null)

                                showPronounceMenu = false
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        scope.launch {

                            val clean = searchText.trim()

                            if (clean.isNotEmpty()) {

                                val term = db.termDao().searchExact(clean)

                                if (term != null) {
                                    // ✅ NORMAL MODE SAVE
                                    db.termDao().saveTerm(
                                        com.example.nallanudibridgedictionaryfortechnicalterms.data.local.SavedTerm(
                                            englishWord = term.englishWord,
                                            kannadaMeaning = term.kannadaMeaning,
                                            englishExplanation = term.englishExplanation,
                                            kannadaExplanation = term.kannadaExplanation,
                                            englishExample = term.englishExample,
                                            kannadaExample = term.kannadaExample
                                        )
                                    )

                                } else {
                                    // 🔥 AI MODE SAVE

                                    val enMeaning = meaning.split("\n\n").getOrNull(0)?.substringAfter(":") ?: ""
                                    val knMeaning = meaning.split("\n\n").getOrNull(1)?.substringAfter(":") ?: ""

                                    val enExp = explanation.split("\n\n").getOrNull(0)?.substringAfter(":") ?: ""
                                    val knExp = explanation.split("\n\n").getOrNull(1)?.substringAfter(":") ?: ""

                                    val enEx = example.split("\n\n").getOrNull(0)?.substringAfter(":") ?: ""
                                    val knEx = example.split("\n\n").getOrNull(1)?.substringAfter(":") ?: ""

                                    // ✅ Avoid saving empty AI result
                                    if (enMeaning.isNotEmpty() || enExp.isNotEmpty()) {

                                        db.termDao().saveTerm(
                                            com.example.nallanudibridgedictionaryfortechnicalterms.data.local.SavedTerm(
                                                englishWord = clean,
                                                kannadaMeaning = knMeaning,
                                                englishExplanation = enExp,
                                                kannadaExplanation = knExp,
                                                englishExample = enEx,
                                                kannadaExample = knEx
                                            )
                                        )
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Nothing to save",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@launch
                                    }
                                }

                                // ✅ SUCCESS MESSAGE (for both modes)
                                Toast.makeText(
                                    context,
                                    "Saved successfully",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } else {
                                Toast.makeText(
                                    context,
                                    "Enter a word first",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("Save", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            QuizSection(
                onStartQuiz = {
                    showQuiz = true
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            WordOfDaySection(db = db)

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "View My List",
                    color = Color(0xFFFF9800),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    ),
                    modifier = Modifier.clickable { onViewSaved() }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun QuizSection(onStartQuiz: () -> Unit) {

    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            visible = true
            kotlinx.coroutines.delay(800)
            visible = false
            kotlinx.coroutines.delay(400)
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        label = ""
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .clickable { onStartQuiz() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0)
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("file:///android_asset/take_a_quiz.gif")
                    .crossfade(true)
                    .decoderFactory(
                        if (Build.VERSION.SDK_INT >= 28) {
                            ImageDecoderDecoder.Factory()
                        } else {
                            GifDecoder.Factory()
                        }
                    )
                    .build(),
                contentDescription = "Quiz",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Take a Quiz!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE65100),
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}