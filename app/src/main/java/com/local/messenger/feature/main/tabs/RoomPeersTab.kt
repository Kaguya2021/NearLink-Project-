package com.local.messenger.feature.main.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.StatusPill
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.domain.model.User
import com.local.messenger.feature.people.components.PeopleList
import com.local.messenger.feature.people.components.UserSearchBar

@Composable
fun RoomPeersTab(
    members: List<User>,
    myUserId: String,
    canManage: Boolean,
    connectionStatus: String,
    onUserClick: (User) -> Unit,
    onPromoteAdmin: (User) -> Unit,
    onDemoteAdmin: (User) -> Unit,
    onRemoveMember: (User) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var pendingRemoval by remember { mutableStateOf<User?>(null) }

    val filteredMembers = remember(members, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) members
        else members.filter { user ->
            user.displayName.contains(q, ignoreCase = true) ||
                user.nickname.contains(q, ignoreCase = true) ||
                user.localId.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LocalColors.Background)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalColors.SurfaceTopBar)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.peers_tab_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.peers_tab_subtitle, members.size),
                        color = LocalColors.TextSecondary,
                        fontSize = 13.sp,
                    )
                }

                StatusPill(
                    label = connectionStatus,
                    dotColor = LocalColors.CyanAccent,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            UserSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
            )
        }

        HorizontalDivider(color = LocalColors.Divider)

        PeopleList(
            members = filteredMembers,
            myUserId = myUserId,
            canManage = canManage,
            onUserClick = onUserClick,
            onPromoteAdmin = onPromoteAdmin,
            onDemoteAdmin = onDemoteAdmin,
            onRequestRemove = { pendingRemoval = it },
            modifier = Modifier.weight(1f),
        )
    }

    pendingRemoval?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            containerColor = LocalColors.SurfaceElevated,
            title = {
                Text(
                    text = stringResource(R.string.member_remove_confirm_title),
                    color = LocalColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.member_remove_confirm_body, target.displayName),
                    color = LocalColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveMember(target)
                        pendingRemoval = null
                    },
                ) {
                    Text(stringResource(R.string.confirm_action), color = LocalColors.Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoval = null }) {
                    Text(stringResource(R.string.cancel_action), color = LocalColors.TextSecondary)
                }
            },
        )
    }
}
