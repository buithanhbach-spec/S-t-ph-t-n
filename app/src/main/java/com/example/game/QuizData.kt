package com.example.game

data class QuizQuestion(
    val question: String,
    val correctAnswer: String,
    val explanation: String
)

val QUIZ_DATA = listOf(
    QuizQuestion("8 x 7 = ?", "56", "Phép nhân cơ bản: 8 nhân 7 bằng 56."),
    QuizQuestion("15 + 27 = ?", "42", "15 + 27 = 42."),
    QuizQuestion("64 / 8 = ?", "8", "64 chia 8 bằng 8."),
    QuizQuestion("9 x 9 = ?", "81", "9 nhân 9 bằng 81."),
    QuizQuestion("120 - 45 = ?", "75", "120 trừ 45 bằng 75."),
    QuizQuestion("13 x 4 = ?", "52", "13 nhân 4 bằng 52."),
    QuizQuestion("50 % của 200 = ?", "100", "50% là một nửa, một nửa của 200 là 100."),
    QuizQuestion("2^3 = ?", "8", "2 mũ 3 là 2 x 2 x 2 = 8."),
    QuizQuestion("Căn bậc hai của 144 = ?", "12", "12 x 12 = 144."),
    QuizQuestion("7 x 12 = ?", "84", "7 nhân 12 bằng 84.")
)
