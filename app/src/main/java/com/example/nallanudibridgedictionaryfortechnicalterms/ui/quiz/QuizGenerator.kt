package com.example.nallanudibridgedictionaryfortechnicalterms.ui.quiz

import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.TermDao
import com.example.nallanudibridgedictionaryfortechnicalterms.data.local.QuizQuestion

enum class QuizType {
    EN_TO_KN,
    KN_TO_EN,
    EXPLANATION_TO_WORD,
    EXAMPLE_TO_WORD   // 🔥 NEW TYPE
}

suspend fun generateQuizQuestions(
    dao: TermDao,
    numberOfQuestions: Int = 5
): List<QuizQuestion> {

    val allTerms = dao.getAllTerms()

    if (allTerms.size < 4) return emptyList()

    val questions = mutableListOf<QuizQuestion>()
    val selectedTerms = allTerms.shuffled().take(numberOfQuestions)

    for (term in selectedTerms) {

        val quizType = QuizType.values()[questions.size % QuizType.values().size]

        val wrongTerms = allTerms
            .filter { it.englishWord != term.englishWord }
            .shuffled()
            .take(3)

        when (quizType) {

            // 🔹 1. English → Kannada
            QuizType.EN_TO_KN -> {
                val options = (wrongTerms.map { it.kannadaMeaning } + term.kannadaMeaning).shuffled()

                questions.add(
                    QuizQuestion(
                        question = "What is the meaning of:\n\n${term.englishWord}",
                        correctAnswer = term.kannadaMeaning,
                        options = options
                    )
                )
            }

            // 🔹 2. Kannada → English
            QuizType.KN_TO_EN -> {
                val options = (wrongTerms.map { it.englishWord } + term.englishWord).shuffled()

                questions.add(
                    QuizQuestion(
                        question = "What is the English word for:\n\n${term.kannadaMeaning}",
                        correctAnswer = term.englishWord,
                        options = options
                    )
                )
            }

            // 🔹 3. Explanation → Word
            QuizType.EXPLANATION_TO_WORD -> {
                val options = (wrongTerms.map { it.englishWord } + term.englishWord).shuffled()

                questions.add(
                    QuizQuestion(
                        question = "Which term matches this explanation:\n\n${term.englishExplanation}",
                        correctAnswer = term.englishWord,
                        options = options
                    )
                )
            }

            // 🔥 4. Example → Word (NEW)
            QuizType.EXAMPLE_TO_WORD -> {
                val options = (wrongTerms.map { it.englishWord } + term.englishWord).shuffled()

                questions.add(
                    QuizQuestion(
                        question = """
Identify the correct term from the examples:

EN: ${term.englishExample}

KN: ${term.kannadaExample}
                        """.trimIndent(),
                        correctAnswer = term.englishWord,
                        options = options
                    )
                )
            }
        }
    }

    return questions
}