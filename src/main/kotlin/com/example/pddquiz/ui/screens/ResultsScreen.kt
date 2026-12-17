package com.example.pddquiz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pddquiz.ui.theme.PddColors
import com.example.pddquiz.ui.theme.PddTypography

@Composable
fun ResultsScreen(
    score: Int,
    total: Int,
    onRestart: () -> Unit
) {
    val percentage = if (total > 0) (score * 100) / total else 0
    val message = when {
        percentage >= 90 -> "Отлично!"
        percentage >= 70 -> "Хорошо!"
        percentage >= 50 -> "Неплохо!"
        else -> "Попробуйте еще!"
    }

    val color = when {
        percentage >= 90 -> PddColors.PrimaryGreen
        percentage >= 70 -> PddColors.PrimaryGreenLight
        percentage >= 50 -> androidx.compose.ui.graphics.Color(0xFFFFC107)
        else -> androidx.compose.ui.graphics.Color(0xFFFF5722)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PddColors.Background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(0.6f),
            colors = CardDefaults.cardColors(containerColor = PddColors.CardPrimary),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Результаты",
                    fontSize = PddTypography.TitleLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    color = PddColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "$score из $total",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )

                Text(
                    text = "$percentage%",
                    fontSize = PddTypography.TitleLarge.fontSize,
                    color = color
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = message,
                    fontSize = PddTypography.TitleMedium.fontSize,
                    color = PddColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PddColors.PrimaryGreen),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Начать заново",
                        fontSize = PddTypography.BodyLarge.fontSize,
                        fontWeight = FontWeight.Bold,
                        color = PddColors.TextPrimary
                    )
                }
            }
        }
    }
}
