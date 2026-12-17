package com.example.pddquiz.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pddquiz.ui.theme.PddColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image as SkiaImage
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
@Composable
fun QuestionImage(
    imageData: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    var imageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var loadImageError by remember { mutableStateOf(false) }

    LaunchedEffect(imageData) {
        if (imageData != null && !loadImageError) {
            imageBitmap = withContext(Dispatchers.IO) {
                try {
                    val bytes = Base64.Default.decode(imageData)
                    val skiaImage = SkiaImage.makeFromEncoded(bytes)
                    skiaImage.toComposeImageBitmap()
                } catch (e: Exception) {
                    println("Ошибка загрузки изображения: ${e.message}")
                    null
                }
            }
            if (imageBitmap == null) loadImageError = true
        }
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = PddColors.CardSecondary),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                imageBitmap != null -> {
                    key(imageBitmap) {
                        Image(
                            bitmap = imageBitmap!!,
                            contentDescription = contentDescription,
                            contentScale = contentScale,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                loadImageError -> {
                    Text(
                        text = "Изображение недоступно",
                        fontSize = 14.sp,
                        color = PddColors.TextTertiary
                    )
                }
                else -> {
                    CircularProgressIndicator(
                        color = PddColors.PrimaryGreen,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}
