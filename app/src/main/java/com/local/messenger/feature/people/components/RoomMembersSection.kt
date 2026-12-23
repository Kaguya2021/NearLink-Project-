package com.local.messenger.feature.people.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.MoreVerticalIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.domain.model.User

@Composable
fun SectionLabel(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 8.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title.uppercase(),
            color = LocalColors.CyanSoft.copy(alpha = 0.85f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.6.sp,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "· $count",
            color = LocalColors.TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun MemberCardRow(
    user: User,
    isCurrentUser: Boolean,
    canManage: Boolean,
    onClick: () -> Unit,
    onPromoteAdmin: () -> Unit,
    onDemoteAdmin: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val (roleText, roleColor) = when (user.role) {
        RoomRole.OWNER -> stringResource(R.string.role_owner) to LocalColors.CyanAccent
        RoomRole.ADMIN -> stringResource(R.string.role_admin) to LocalColors.BlueSoft
        RoomRole.MEMBER -> stringResource(R.string.role_member) to LocalColors.TextMuted
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LocalRadii.Md))
            .background(LocalColors.SurfaceCard)
            .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LocalAvatar(
            initials = user.initials,
            colorIndex = user.avatarColorIndex,
            size = 46.dp,
            isOnline = user.isOnline,
            avatarUri = user.avatarUri,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = user.displayName,
                    color = LocalColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                Text(
                    text = roleText,
                    color = roleColor,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(LocalRadii.Pill))
                        .background(roleColor.copy(alpha = 0.14f))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (user.nickname.isNotBlank()) {
                    Text(
                        text = user.nickname,
                        color = LocalColors.TextSecondary,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                    )
                }
                Text(
                    text = if (user.isOnline) "· В сети" else "· Не в сети",
                    color = if (user.isOnline) LocalColors.CyanSoft else LocalColors.TextMuted,
                    fontSize = 12.sp,
                )
            }
        }

        if (canManage && !isCurrentUser && user.role != RoomRole.OWNER) {
            Box {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { menuExpanded = true },
                    contentAlignment = Alignment.Center,
                ) {
                    MoreVerticalIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(18.dp))
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier
                        .background(LocalColors.SurfaceElevated)
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Sm)),
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.member_action_view_profile), color = LocalColors.TextPrimary) },
                        onClick = {
                            menuExpanded = false
                            onClick()
                        },
                    )
                    if (user.role == RoomRole.ADMIN) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.member_action_remove_admin), color = LocalColors.TextPrimary) },
                            onClick = {
                                menuExpanded = false
                                onDemoteAdmin()
                            },
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.member_action_make_admin), color = LocalColors.CyanSoft) },
                            onClick = {
                                menuExpanded = false
                                onPromoteAdmin()
                            },
                        )
                    }
                    HorizontalDivider(color = LocalColors.Divider)
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.member_action_remove), color = LocalColors.Danger) },
                        onClick = {
                            menuExpanded = false
                            onRemoveClick()
                        },
                    )
                }
            }
        }
    }
}
