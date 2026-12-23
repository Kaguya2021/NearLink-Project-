package com.local.messenger.feature.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.LocalPrimaryButton
import com.local.messenger.core.designsystem.components.LocalSecondaryButton
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.feature.chats.ChatsViewModel

@Composable
fun MyProfileScreen(
    chatsViewModel: ChatsViewModel,
    onBackClick: () -> Unit,
    profileViewModel: UserProfileViewModel = viewModel(),
) {
    val chatsState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val myProfile = chatsState.myProfile
    val editorState by profileViewModel.editorState.collectAsStateWithLifecycle()

    LaunchedEffect(myProfile.id) {
        profileViewModel.initIfNeeded(
            name = myProfile.displayName,
            nickname = myProfile.nickname,
            avatarUri = myProfile.avatarUri,
        )
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            profileViewModel.onAvatarSelected(uri.toString())
        }
    }

    val previewInitials = editorState.displayName.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "ВЫ" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalColors.SurfaceTopBar)
                .padding(horizontal = 16.dp),
        ) {
            LocalTopBar(
                title = stringResource(R.string.my_profile_title),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = onBackClick,
            )
        }
        HorizontalDivider(color = LocalColors.Divider)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LocalAvatar(
                initials = previewInitials,
                colorIndex = myProfile.avatarColorIndex,
                size = 96.dp,
                isOnline = true,
                avatarUri = editorState.avatarUri,
            )

            Spacer(modifier = Modifier.height(12.dp))

            LocalSecondaryButton(
                text = stringResource(R.string.my_profile_pick_avatar),
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
            )

            if (!editorState.avatarUri.isNullOrBlank()) {
                TextButton(onClick = profileViewModel::onRemoveAvatar) {
                    Text(
                        text = stringResource(R.string.my_profile_remove_avatar),
                        color = LocalColors.Danger,
                        fontSize = 13.5.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ProfileInputField(
                label = stringResource(R.string.my_profile_name_label),
                value = editorState.displayName,
                onValueChange = profileViewModel::onNameChange,
            )

            Spacer(modifier = Modifier.height(14.dp))

            ProfileInputField(
                label = stringResource(R.string.my_profile_nickname_label),
                value = editorState.nickname,
                onValueChange = profileViewModel::onNicknameChange,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                    .padding(14.dp),
            ) {
                Text(
                    text = stringResource(R.string.profile_local_id),
                    color = LocalColors.TextMuted,
                    fontSize = 12.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = myProfile.localId,
                    color = LocalColors.CyanSoft,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.my_profile_no_reg_note),
                color = LocalColors.TextMuted,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            LocalPrimaryButton(
                text = stringResource(R.string.my_profile_save),
                accentStart = LocalColors.BlueDeep,
                accentEnd = LocalColors.CyanDeep,
                onClick = {
                    chatsViewModel.updateMyProfile(
                        displayName = editorState.displayName,
                        nickname = editorState.nickname,
                        avatarUri = editorState.avatarUri,
                    )
                    onBackClick()
                },
            )
        }
    }
}

@Composable
private fun ProfileInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = LocalColors.TextSecondary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(LocalRadii.Sm))
                .background(LocalColors.SurfaceInput)
                .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Sm))
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 15.sp),
                cursorBrush = SolidColor(LocalColors.CyanAccent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
