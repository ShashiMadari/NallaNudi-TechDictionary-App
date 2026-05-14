package com.example.nallanudibridgedictionaryfortechnicalterms.ui.ai

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel

data class AIResult(
    val meaning: String,
    val explanation: String,
    val example: String
)

suspend fun getAIResult(word: String): AIResult {

    val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = "AIzaSyA1iCV14UjQupWecTJgmuTDH_7FtY8WVlE"
    )

    val prompt = """
Give meaning, explanation, and example of "$word".

STRICT FORMAT:

Meaning:
EN: <only English text>
KN: <only Kannada text>

Explanation:
EN: <only English text>
KN: <only Kannada text>

Example:
EN: <only English text>
KN: <only Kannada text>
""".trimIndent()

    return try {
        val response = model.generateContent(prompt)
        val text = response.text ?: throw Exception("Empty AI response")

        parseAIResponse(text)

    } catch (e: Exception) {
        Log.e("AI_ERROR", e.message ?: "Unknown error", e)

        AIResult(
            meaning = "Error fetching AI result",
            explanation = e.message ?: "Check API key / internet",
            example = ""
        )
    }
}

fun parseAIResponse(text: String): AIResult {

    return try {

        val meaningBlock = text.substringAfter("Meaning:")
            .substringBefore("Explanation:")
            .trim()

        val explanationBlock = text.substringAfter("Explanation:")
            .substringBefore("Example:")
            .trim()

        val exampleBlock = text.substringAfter("Example:")
            .trim()

        val meaning = formatENKN(meaningBlock)
        val explanation = formatENKN(explanationBlock)
        val example = formatENKN(exampleBlock)

        AIResult(meaning, explanation, example)

    } catch (e: Exception) {
        AIResult(
            meaning = "Parsing error",
            explanation = text.take(200),
            example = ""
        )
    }
}

fun formatENKN(text: String): String {

    val en = if (text.contains("EN:"))
        text.substringAfter("EN:").substringBefore("KN:").trim()
    else ""

    val kn = if (text.contains("KN:"))
        text.substringAfter("KN:").trim()
    else ""

    return "EN: $en\n\nKN: $kn"
}