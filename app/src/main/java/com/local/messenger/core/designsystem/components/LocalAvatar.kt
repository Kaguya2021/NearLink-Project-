package com.local.messenger.core.designsystem.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.core.designsystem.theme.LocalColors

@Composable
fun LocalAvatar(
    initials: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    isOnline: Boolean = false,
    isGroup: Boolean = false,
    avatarUri: String? = null,
) {
    val palette = LocalColors.AvatarPalettes[colorIndex.mod(LocalColors.AvatarPalettes.size)]
    val context = LocalContext.current

    val localBitmap = remember(avatarUri) {
        if (avatarUri.isNullOrBlank()) null
        else runCatching {
            context.contentResolver.openInputStream(Uri.parse(avatarUri))?.use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    Box(modifier = modifier.size(size)) {
        if (localBitmap != null) {
            Image(
                bitmap = localBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .border(1.dp, LocalColors.CyanAccent.copy(alpha = 0.35f), CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(palette.first, palette.second)))
                    .border(1.dp, LocalColors.TextPrimary.copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials.take(2).uppercase(),
                    color = LocalColors.TextPrimary,
                    fontSize = (size.value * 0.34f).sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                )
            }
        }

        if (isGroup) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(LocalColors.SurfaceItem)
                    .border(1.5.dp, LocalColors.Background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                GroupBadgeIcon(
                    tint = LocalColors.CyanSoft,
                    modifier = Modifier.size(11.dp),
                )
            }
        } else if (isOnline) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(LocalColors.OnlineDot)
                    .border(2.dp, LocalColors.Background, CircleShape),
            )
        }
    }
}
