package com.local.messenger.feature.chatdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.core.designsystem.components.CloseIcon
import com.local.messenger.core.designsystem.components.ReplyIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.Message

@Composable
fun ReplyPreviewBar(
    replyTo: Message,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewBody = replyTo.text.ifBlank {
        replyTo.attachments.firstOrNull()?.let { LocalMediaStorage.shortPreviewLabel(it) }.orEmpty()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(LocalColors.SurfaceTopBar)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReplyIcon(
            tint = LocalColors.CyanAccent,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(LocalRadii.Pill))
                .background(LocalColors.CyanAccent),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = replyTo.senderName,
                color = LocalColors.CyanSoft,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = previewBody,
                color = LocalColors.TextSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable(onClick = onCancelClick),
            contentAlignment = Alignment.Center,
        ) {
            CloseIcon(
                tint = LocalColors.TextSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
