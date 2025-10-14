package com.codewithfk.bookemonGo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: String
)

@Composable
fun QuizScreen(navController: NavController) {
    val questions = remember {
        listOf(
            QuizQuestion(
                question = "What is the capital of France?",
                options = listOf("London", "Paris", "Berlin", "Madrid"),
                correctAnswer = "Paris"
            ),
            QuizQuestion(
                question = "Which planet is known as the Red Planet?",
                options = listOf("Venus", "Mars", "Jupiter", "Saturn"),
                correctAnswer = "Mars"
            ),
            QuizQuestion(
                question = "What is 2 + 2?",
                options = listOf("3", "4", "5", "6"),
                correctAnswer = "4"
            ),
            QuizQuestion(
                question = "Who wrote 'Romeo and Juliet'?",
                options = listOf("Charles Dickens", "William Shakespeare", "Jane Austen", "Mark Twain"),
                correctAnswer = "William Shakespeare"
            ),
            QuizQuestion(
                question = "What is the largest ocean on Earth?",
                options = listOf("Atlantic Ocean", "Indian Ocean", "Arctic Ocean", "Pacific Ocean"),
                correctAnswer = "Pacific Ocean"
            ),
            QuizQuestion(
                question = "How many continents are there?",
                options = listOf("5", "6", "7", "8"),
                correctAnswer = "7"
            ),
            QuizQuestion(
                question = "What is the smallest prime number?",
                options = listOf("0", "1", "2", "3"),
                correctAnswer = "2"
            ),
            QuizQuestion(
                question = "Which animal is known as the 'King of the Jungle'?",
                options = listOf("Tiger", "Elephant", "Lion", "Bear"),
                correctAnswer = "Lion"
            ),
            QuizQuestion(
                question = "What is the boiling point of water?",
                options = listOf("90°C", "100°C", "110°C", "120°C"),
                correctAnswer = "100°C"
            ),
            QuizQuestion(
                question = "How many colors are in a rainbow?",
                options = listOf("5", "6", "7", "8"),
                correctAnswer = "7"
            )
        )
    }

    val score = remember { mutableStateOf(0) }
    val currentQuestionIndex = remember { mutableStateOf(0) }
    val selectedAnswer = remember { mutableStateOf<String?>(null) }
    val showFeedback = remember { mutableStateOf(false) }
    val quizCompleted = remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (quizCompleted.value) {
            // Quiz completed screen
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Quiz Completed!",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6200EE)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Your Score",
                    fontSize = 20.sp,
                    color = Color.Gray
                )
                Text(
                    text = "${score.value} / ${questions.size}",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6200EE)
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        // Reset quiz
                        score.value = 0
                        currentQuestionIndex.value = 0
                        selectedAnswer.value = null
                        showFeedback.value = false
                        quizCompleted.value = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6200EE)
                    )
                ) {
                    Text("Restart Quiz", fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { navController.navigateUp() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Gray
                    )
                ) {
                    Text("Back to Home", fontSize = 18.sp)
                }
            }
        } else {
            // Quiz question screen
            val currentQuestion = questions[currentQuestionIndex.value]

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header with score and progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentQuestionIndex.value + 1}/${questions.size}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Score: ${score.value}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6200EE)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Question card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = currentQuestion.question,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Answer options
                currentQuestion.options.forEach { option ->
                    val isSelected = selectedAnswer.value == option
                    val isCorrect = option == currentQuestion.correctAnswer
                    val backgroundColor = when {
                        !showFeedback.value && isSelected -> Color(0xFF6200EE)
                        showFeedback.value && isCorrect -> Color(0xFF4CAF50)
                        showFeedback.value && isSelected && !isCorrect -> Color(0xFFF44336)
                        else -> Color.White
                    }
                    val textColor = when {
                        !showFeedback.value && isSelected -> Color.White
                        showFeedback.value && (isCorrect || (isSelected && !isCorrect)) -> Color.White
                        else -> Color.Black
                    }

                    Button(
                        onClick = {
                            if (!showFeedback.value) {
                                selectedAnswer.value = option
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = backgroundColor
                        ),
                        border = if (!showFeedback.value && !isSelected) {
                            androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF6200EE))
                        } else null,
                        enabled = !showFeedback.value
                    ) {
                        Text(
                            text = option,
                            fontSize = 18.sp,
                            color = textColor,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Submit/Next button
                if (selectedAnswer.value != null) {
                    Button(
                        onClick = {
                            if (!showFeedback.value) {
                                // Show feedback
                                showFeedback.value = true
                                if (selectedAnswer.value == currentQuestion.correctAnswer) {
                                    score.value += 1
                                }
                            } else {
                                // Move to next question
                                if (currentQuestionIndex.value < questions.size - 1) {
                                    currentQuestionIndex.value += 1
                                    selectedAnswer.value = null
                                    showFeedback.value = false
                                } else {
                                    quizCompleted.value = true
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6200EE)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (!showFeedback.value) "Submit" else if (currentQuestionIndex.value < questions.size - 1) "Next Question" else "Finish Quiz",
                            fontSize = 18.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}