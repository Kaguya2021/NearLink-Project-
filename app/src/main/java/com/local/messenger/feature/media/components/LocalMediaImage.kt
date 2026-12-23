package com.local.messenger.feature.media.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.core.designsystem.components.PhotoIcon
import com.local.messenger.core.designsystem.components.VideoIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType

@Composable
fun LocalMediaImage(
    attachment: Attachment,
    modifier: Modifier = Modifier,
    maxDimensionPx: Int = 720,
    contentScale: ContentScale = ContentScale.Crop,
    showDemoLabel: Boolean = true,
) {
    val context = LocalContext.current.applicationContext
    val storage = remember(context) { LocalMediaStorage(context) }
    val uriToLoad = attachment.thumbnailUri?.takeIf { it.isNotBlank() } ?: attachment.uriString
    var bitmap by remember(uriToLoad, maxDimensionPx) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(uriToLoad, maxDimensionPx) {
        if (uriToLoad.isNotBlank()) {
            bitmap = storage.loadBitmap(uriToLoad, maxDimensionPx)
        } else {
            bitmap = null
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded.asImageBitmap(),
            contentDescription = attachment.name,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        val gradient = if (attachment.type == AttachmentType.VIDEO) {
            listOf(Color(0xFF0F2544), Color(0xFF0A3A52))
        } else {
            listOf(Color(0xFF12274F), Color(0xFF0D3048))
        }
        Box(
            modifier = modifier.background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (attachment.type == AttachmentType.VIDEO) {
                    VideoIcon(tint = LocalColors.CyanSoft.copy(alpha = 0.85f), modifier = Modifier.size(30.dp))
                } else {
                    PhotoIcon(tint = LocalColors.BlueSoft.copy(alpha = 0.85f), modifier = Modifier.size(30.dp))
                }
                if (showDemoLabel) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (attachment.isDemo) "Демо-превью" else attachment.name,
                        color = LocalColors.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

fun documentBadgeColor(fileName: String): Color {
    return when (fileName.substringAfterLast('.', "").lowercase()) {
        "pdf" -> Color(0xFFEF4444)
        "doc", "docx" -> Color(0xFF3B82F6)
        "xls", "xlsx", "csv" -> Color(0xFF10B981)
        "zip", "rar", "7z" -> Color(0xFFF59E0B)
        "apk" -> Color(0xFF22D3EE)
        "txt", "md", "json" -> Color(0xFF94A3B8)
        else -> LocalColors.BlueSoft
    }
}

fun documentExtensionLabel(fileName: String): String {
    return fileName.substringAfterLast('.', "FILE").uppercase().take(4)
}
