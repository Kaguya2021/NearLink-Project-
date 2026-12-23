package com.local.messenger.feature.chatdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.local.messenger.core.designsystem.components.DocumentIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.feature.media.components.LocalMediaImage
import com.local.messenger.feature.media.components.documentBadgeColor

@Composable
fun PendingAttachmentsBar(
    attachments: List<Attachment>,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .background(LocalColors.SurfaceTopBar)
            .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(attachments, key = { it.id }) { att ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(LocalRadii.Sm))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.BlueAccent.copy(alpha = 0.28f), RoundedCornerShape(LocalRadii.Sm))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (att.type == AttachmentType.DOCUMENT) {
                    val badgeColor = documentBadgeColor(att.name)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        DocumentIcon(tint = badgeColor, modifier = Modifier.size(18.dp))
                    }
                } else {
                    LocalMediaImage(
                        attachment = att,
                        maxDimensionPx = 180,
                        showDemoLabel = false,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.width(110.dp)) {
                    Text(
                        text = att.name,
                        color = LocalColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = LocalMediaStorage.formatSize(att.sizeBytes),
                        color = LocalColors.CyanSoft,
                        fontSize = 10.5.sp,
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(LocalColors.SurfaceInput)
                        .clickable { onRemove(att.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    CloseIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(11.dp))
                }
            }
        }
    }
}
