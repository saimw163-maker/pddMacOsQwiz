package com.example.pddquiz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pddquiz.model.Question
import com.example.pddquiz.ui.components.QuestionImage
import com.example.pddquiz.ui.theme.PddColors
import com.example.pddquiz.ui.theme.PddTypography

@Composable
fun QuizScreen(
    questions: List<Question>,
    currentQuestionIndex: Int,
    selectedAnswer: Int?,
    onAnswerSelected: (Int) -> Unit,
    onNext: () -> Unit
) {
    val currentQuestion = questions[currentQuestionIndex]
    val progress = (currentQuestionIndex + 1).toFloat() / questions.size
    val answered = selectedAnswer != null
    val isCorrect = answered && selectedAnswer == currentQuestion.correctAnswer
    val isLastQuestion = currentQuestionIndex == questions.size - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PddColors.Background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = PddColors.PrimaryGreen,
                trackColor = PddColors.ProgressTrack
            )

            Text(
                text = "Вопрос ${currentQuestionIndex + 1} из ${questions.size}",
                fontSize = PddTypography.BodyMedium.fontSize,
                color = PddColors.TextSecondary
            )

            Text(
                text = currentQuestion.text,
                fontSize = PddTypography.TitleSmall.fontSize,
                fontWeight = FontWeight.Bold,
                color = PddColors.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            currentQuestion.image?.let { imageUrl ->
                QuestionImage(
                    imageData = imageUrl,
                    contentDescription = "Изображение к вопросу",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            }

            currentQuestion.options.forEachIndexed { index, option ->
                val isSelected = selectedAnswer == index
                val optionIsCorrect = index == currentQuestion.correctAnswer

                val backgroundColor = when {
                    answered && optionIsCorrect -> PddColors.PrimaryGreen
                    answered && isSelected && !optionIsCorrect -> PddColors.ErrorRed
                    isSelected -> PddColors.SelectionBlue
                    else -> PddColors.CardTertiary
                }

                val borderColor = when {
                    answered && optionIsCorrect -> PddColors.PrimaryGreenLight
                    answered && isSelected && !optionIsCorrect -> PddColors.ErrorRedLight
                    isSelected -> PddColors.SelectionBlueLight
                    else -> PddColors.BorderTransparent
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clickable(enabled = !answered) {
                            onAnswerSelected(index)
                        }
                        .border(
                            width = 2.dp,
                            color = borderColor,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = backgroundColor),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${index + 1}. $option",
                        modifier = Modifier.padding(12.dp),
                        fontSize = PddTypography.BodyLarge.fontSize,
                        color = PddColors.TextPrimary
                    )
                }
            }

            if (answered) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) PddColors.PrimaryGreenDark else PddColors.ErrorRedDark
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isCorrect) "✅" else "❌",
                            fontSize = 20.sp,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (isCorrect) "Правильно!" else "Неправильно!",
                            fontSize = PddTypography.TitleSmall.fontSize,
                            fontWeight = FontWeight.Bold,
                            color = PddColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (!isCorrect) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PddColors.PrimaryGreenAnswer),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚠️",
                                fontSize = 20.sp,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Правильный ответ",
                                    fontSize = PddTypography.Caption.fontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = PddColors.PrimaryGreenLight
                                )
                                Text(
                                    text = currentQuestion.options[currentQuestion.correctAnswer],
                                    fontSize = PddTypography.BodyMedium.fontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = PddColors.TextPrimary
                                )
                            }
                        }
                    }
                }

                currentQuestion.explanation?.let { tip ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PddColors.CardSecondary),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "💡",
                                fontSize = 20.sp,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Объяснение",
                                    fontSize = PddTypography.Caption.fontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = PddColors.PrimaryGreen
                                )
                                Text(
                                    text = tip,
                                    fontSize = PddTypography.BodyMedium.fontSize,
                                    color = PddColors.TextPrimary,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (answered) {
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PddColors.PrimaryGreen),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (isLastQuestion) "Результаты" else "Далее →",
                    fontSize = PddTypography.BodyLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    color = PddColors.TextPrimary
                )
            }
        }
    }
}
