package com.local.messenger.feature.people.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.SearchIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.domain.model.User

@Composable
fun PeopleList(
    members: List<User>,
    myUserId: String,
    canManage: Boolean,
    onUserClick: (User) -> Unit,
    onPromoteAdmin: (User) -> Unit,
    onDemoteAdmin: (User) -> Unit,
    onRequestRemove: (User) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (members.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(LocalColors.SurfaceCard)
                        .border(1.dp, LocalColors.HairlineBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    SearchIcon(
                        tint = LocalColors.CyanSoft.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.peers_empty_title),
                    color = LocalColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.peers_empty_subtitle),
                    color = LocalColors.TextSecondary,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    val owners = members.filter { it.role == RoomRole.OWNER }
    val online = members.filter { it.role != RoomRole.OWNER && it.isOnline }
    val others = members.filter { it.role != RoomRole.OWNER && !it.isOnline }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (owners.isNotEmpty()) {
            item(key = "section_owner") {
                SectionLabel(title = stringResource(R.string.peers_section_owner), count = owners.size)
            }
            items(owners, key = { it.id }) { user ->
                MemberCardRow(
                    user = user,
                    isCurrentUser = user.id == myUserId,
                    canManage = canManage,
                    onClick = { onUserClick(user) },
                    onPromoteAdmin = { onPromoteAdmin(user) },
                    onDemoteAdmin = { onDemoteAdmin(user) },
                    onRemoveClick = { onRequestRemove(user) },
                )
            }
        }

        if (online.isNotEmpty()) {
            item(key = "section_online") {
                SectionLabel(title = stringResource(R.string.peers_section_online), count = online.size)
            }
            items(online, key = { it.id }) { user ->
                MemberCardRow(
                    user = user,
                    isCurrentUser = user.id == myUserId,
                    canManage = canManage,
                    onClick = { onUserClick(user) },
                    onPromoteAdmin = { onPromoteAdmin(user) },
                    onDemoteAdmin = { onDemoteAdmin(user) },
                    onRemoveClick = { onRequestRemove(user) },
                )
            }
        }

        if (others.isNotEmpty()) {
            item(key = "section_others") {
                SectionLabel(title = stringResource(R.string.peers_section_others), count = others.size)
            }
            items(others, key = { it.id }) { user ->
                MemberCardRow(
                    user = user,
                    isCurrentUser = user.id == myUserId,
                    canManage = canManage,
                    onClick = { onUserClick(user) },
                    onPromoteAdmin = { onPromoteAdmin(user) },
                    onDemoteAdmin = { onDemoteAdmin(user) },
                    onRemoveClick = { onRequestRemove(user) },
                )
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
