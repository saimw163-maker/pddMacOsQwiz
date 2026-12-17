package com.example.pddquiz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pddquiz.ui.theme.PddColors
import com.example.pddquiz.ui.theme.PddTypography

data class Category(
    val id: String,
    val label: String,
    val description: String,
    val icon: String
)

val categories = listOf(
    Category("A,B", "A, B — Мотоциклы и Легковые", "Викторина по категориям A и B", "🏍️🚗"),
    Category("C,D", "C, D — Грузовые и Автобусы", "Викторина по категориям C и D", "🚛🚌")
)

@Composable
fun CategoryScreen(
    onCategorySelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PddColors.Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Выберите категорию",
            fontSize = PddTypography.TitleLarge.fontSize,
            fontWeight = FontWeight.Bold,
            color = PddColors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        categories.forEach { category ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clickable { onCategorySelected(category.id) }
                    .border(
                        width = 2.dp,
                        color = PddColors.PrimaryGreen,
                        shape = RoundedCornerShape(12.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = PddColors.CardPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.icon,
                        fontSize = 36.sp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = category.label,
                            fontSize = PddTypography.TitleSmall.fontSize,
                            fontWeight = FontWeight.Bold,
                            color = PddColors.TextPrimary
                        )
                        Text(
                            text = category.description,
                            fontSize = PddTypography.BodyMedium.fontSize,
                            color = PddColors.TextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
