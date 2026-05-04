package com.example.nallanudibridgedictionaryfortechnicalterms.data

import android.content.Context
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.Term
import org.json.JSONArray

fun loadTermsFromJson(context: Context): List<Term> {

    val jsonString = context.assets.open("terms.json")
        .bufferedReader()
        .use { it.readText() }

    val jsonArray = JSONArray(jsonString)

    val list = mutableListOf<Term>()

    for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.getJSONObject(i)

        list.add(
            Term(
                englishWord = obj.optString("englishWord", ""),
                kannadaMeaning = obj.optString("kannadaMeaning", ""),
                englishExplanation = obj.optString("englishExplanation", ""),
                kannadaExplanation = obj.optString("kannadaExplanation", ""),
                englishExample = obj.optString("englishExample", ""),
                kannadaExample = obj.optString("kannadaExample", "")
            )
        )
    }

    return list
}