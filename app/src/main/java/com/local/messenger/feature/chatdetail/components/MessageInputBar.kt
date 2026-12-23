package com.local.messenger.feature.chatdetail.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.AttachIcon
import com.local.messenger.core.designsystem.components.EmojiFaceIcon
import com.local.messenger.core.designsystem.components.SendIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii

private val QuickEmojiSet = listOf("👍", "❤️", "😂", "🔥", "👏", "🤝", "👌", "😊")

@Composable
fun MessageInputBar(
    text: String,
    hasPendingAttachments: Boolean = false,
    sendOnEnter: Boolean = false,
    showEmojiPanel: Boolean,
    onTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachClick: () -> Unit,
    onToggleEmojiClick: () -> Unit,
    onEmojiSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val canSend = text.trim().isNotEmpty() || hasPendingAttachments

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LocalColors.SurfaceBottomBar),
    ) {
        HorizontalDivider(color = LocalColors.Divider)

        AnimatedVisibility(
            visible = showEmojiPanel,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LocalColors.SurfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickEmojiSet.forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAttachClick),
                contentAlignment = Alignment.Center,
            ) {
                AttachIcon(
                    tint = LocalColors.TextSecondary,
                    modifier = Modifier.size(21.dp),
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(LocalRadii.Lg))
                    .background(LocalColors.SurfaceInput)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Lg))
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 30.dp, max = 120.dp)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.chat_input_hint),
                            color = LocalColors.TextMuted,
                            fontSize = 15.sp,
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        textStyle = TextStyle(
                            color = LocalColors.TextPrimary,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                        ),
                        cursorBrush = SolidColor(LocalColors.CyanAccent),
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(
                            imeAction = if (sendOnEnter) ImeAction.Send else ImeAction.Default,
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = { if (canSend) onSendClick() },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleEmojiClick),
                    contentAlignment = Alignment.Center,
                ) {
                    EmojiFaceIcon(
                        tint = if (showEmojiPanel) LocalColors.CyanAccent else LocalColors.TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (canSend) {
                            Brush.linearGradient(listOf(LocalColors.BlueAccent, LocalColors.CyanDeep))
                        } else {
                            Brush.linearGradient(listOf(LocalColors.SurfaceCard, LocalColors.SurfaceCard))
                        },
                    )
                    .border(
                        width = 1.dp,
                        color = if (canSend) LocalColors.CyanAccent.copy(alpha = 0.45f) else LocalColors.HairlineBorder,
                        shape = CircleShape,
                    )
                    .clickable(enabled = canSend, onClick = onSendClick),
                contentAlignment = Alignment.Center,
            ) {
                SendIcon(
                    tint = if (canSend) LocalColors.TextPrimary else LocalColors.TextMuted,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}
