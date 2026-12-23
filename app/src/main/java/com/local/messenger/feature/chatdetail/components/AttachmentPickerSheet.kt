package com.local.messenger.feature.chatdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.ChevronRightIcon
import com.local.messenger.core.designsystem.components.DocumentIcon
import com.local.messenger.core.designsystem.components.PhotoIcon
import com.local.messenger.core.designsystem.components.VideoIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentPickerSheet(
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickVideo: () -> Unit,
    onPickDocument: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = LocalColors.SurfaceElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.attach_sheet_title),
                color = LocalColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp),
            )

            AttachOptionRow(
                title = stringResource(R.string.attach_photo),
                subtitle = stringResource(R.string.attach_photo_sub),
                accent = LocalColors.BlueSoft,
                icon = { PhotoIcon(tint = LocalColors.BlueSoft, modifier = Modifier.size(22.dp)) },
                onClick = {
                    onDismiss()
                    onPickPhoto()
                },
            )

            AttachOptionRow(
                title = stringResource(R.string.attach_video),
                subtitle = stringResource(R.string.attach_video_sub),
                accent = LocalColors.CyanAccent,
                icon = { VideoIcon(tint = LocalColors.CyanAccent, modifier = Modifier.size(22.dp)) },
                onClick = {
                    onDismiss()
                    onPickVideo()
                },
            )

            AttachOptionRow(
                title = stringResource(R.string.attach_document),
                subtitle = stringResource(R.string.attach_document_sub),
                accent = Color(0xFF93C5FD),
                icon = { DocumentIcon(tint = Color(0xFF93C5FD), modifier = Modifier.size(22.dp)) },
                onClick = {
                    onDismiss()
                    onPickDocument()
                },
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = stringResource(R.string.attach_demo_note),
                color = LocalColors.TextMuted,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun AttachOptionRow(
    title: String,
    subtitle: String,
    accent: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LocalRadii.Md))
            .background(LocalColors.SurfaceCard)
            .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(LocalRadii.Sm))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = LocalColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                color = LocalColors.TextSecondary,
                fontSize = 12.5.sp,
            )
        }
        ChevronRightIcon(tint = LocalColors.TextMuted, modifier = Modifier.size(16.dp))
    }
}
