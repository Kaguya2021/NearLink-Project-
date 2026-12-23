package com.local.messenger.core.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.local.messenger.LocalApplication
import com.local.messenger.data.local.LocalProfileStorage
import com.local.messenger.feature.chatdetail.ChatDetailScreen
import com.local.messenger.feature.chatdetail.ChatInfoScreen
import com.local.messenger.feature.chats.ChatsViewModel
import com.local.messenger.feature.home.HomeScreen
import com.local.messenger.feature.host.HostScreen
import com.local.messenger.feature.host.HostViewModel
import com.local.messenger.feature.main.MainMessengerScreen
import com.local.messenger.feature.media.MediaViewerScreen
import com.local.messenger.feature.media.SharedMediaScreen
import com.local.messenger.feature.newchat.NewChatScreen
import com.local.messenger.feature.people.PeopleScreen
import com.local.messenger.feature.people.PeopleViewModel
import com.local.messenger.feature.profile.MyProfileScreen
import com.local.messenger.feature.profile.UserProfileScreen
import com.local.messenger.feature.settings.AboutScreen
import com.local.messenger.feature.settings.AppearanceSettingsScreen
import com.local.messenger.feature.settings.NetworkSettingsScreen
import com.local.messenger.feature.settings.NotificationsPrivacyScreen
import com.local.messenger.feature.settings.SettingsViewModel
import com.local.messenger.feature.settings.StorageSettingsScreen

object LocalRoutes {
    const val HOME = "home"
    const val HOST = "host"
    const val PEOPLE = "people"
    const val MAIN = "main"
    const val NEW_CHAT = "new_chat"
    const val CHAT_DETAIL = "chat/{chatId}"
    const val CHAT_INFO = "chat/{chatId}/info"
    const val SHARED_MEDIA = "media/shared/{scopeType}/{scopeId}"
    const val MEDIA_VIEWER = "media/viewer/{scopeType}/{scopeId}/{attachmentId}"
    const val MY_PROFILE = "profile/me"
    const val USER_PROFILE = "profile/user/{userId}"
    const val SETTINGS_APPEARANCE = "settings/appearance"
    const val SETTINGS_STORAGE = "settings/storage"
    const val SETTINGS_NOTIFICATIONS = "settings/notifications"
    const val SETTINGS_NETWORK = "settings/network"
    const val SETTINGS_ABOUT = "settings/about"

    fun chatDetail(chatId: String): String = "chat/${Uri.encode(chatId)}"
    fun chatInfo(chatId: String): String = "chat/${Uri.encode(chatId)}/info"
    fun sharedMedia(scopeType: String, scopeId: String): String =
        "media/shared/${Uri.encode(scopeType)}/${Uri.encode(scopeId)}"
    fun mediaViewer(scopeType: String, scopeId: String, attachmentId: String): String =
        "media/viewer/${Uri.encode(scopeType)}/${Uri.encode(scopeId)}/${Uri.encode(attachmentId)}"
    fun userProfile(userId: String): String = "profile/user/${Uri.encode(userId)}"
}

@Composable
fun LocalNavHost(
    settingsViewModel: SettingsViewModel,
    navController: NavHostController = rememberNavController(),
) {
    val app = LocalContext.current.applicationContext as LocalApplication
    val chatsViewModel: ChatsViewModel = viewModel(
        factory = ChatsViewModel.Factory(
            profileStorage = app.profileStorage,
            fileTransferGateway = app.fileTransferGateway,
            networkGateway = app.networkGateway,
            settingsStorage = app.settingsStorage,
            notificationHelper = app.notificationHelper,
        ),
    )
    val chatsState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val networkSnapshot by app.networkGateway.sessionSnapshot.collectAsStateWithLifecycle()
    val transitionMs = 300

    NavHost(
        navController = navController,
        startDestination = LocalRoutes.HOME,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(transitionMs, easing = FastOutSlowInEasing),
                initialOffset = { it / 6 },
            ) + fadeIn(animationSpec = tween(transitionMs))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(transitionMs, easing = FastOutSlowInEasing),
                targetOffset = { it / 8 },
            ) + fadeOut(animationSpec = tween(transitionMs / 2))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(transitionMs, easing = FastOutSlowInEasing),
                initialOffset = { it / 8 },
            ) + fadeIn(animationSpec = tween(transitionMs))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(transitionMs, easing = FastOutSlowInEasing),
                targetOffset = { it / 6 },
            ) + fadeOut(animationSpec = tween(transitionMs / 2))
        },
    ) {
        composable(LocalRoutes.HOME) {
            HomeScreen(
                onHostClick = { navController.navigate(LocalRoutes.HOST) { launchSingleTop = true } },
                onPeopleClick = { navController.navigate(LocalRoutes.PEOPLE) { launchSingleTop = true } },
            )
        }

        composable(LocalRoutes.HOST) {
            val hostViewModel: HostViewModel = viewModel(
                factory = HostViewModel.Factory(
                    networkGateway = app.networkGateway,
                    profileStorage = app.profileStorage,
                    settingsStorage = app.settingsStorage,
                ),
            )
            HostScreen(
                viewModel = hostViewModel,
                onBackClick = { navController.popBackStack() },
                onOpenChatsClick = { navController.navigate(LocalRoutes.MAIN) { launchSingleTop = true } },
            )
        }

        composable(LocalRoutes.PEOPLE) {
            val peopleViewModel: PeopleViewModel = viewModel(
                factory = PeopleViewModel.Factory(
                    networkGateway = app.networkGateway,
                    profileStorage = app.profileStorage,
                    settingsStorage = app.settingsStorage,
                ),
            )
            PeopleScreen(
                viewModel = peopleViewModel,
                onBackClick = { navController.popBackStack() },
                onOpenChatsClick = { navController.navigate(LocalRoutes.MAIN) { launchSingleTop = true } },
            )
        }

        composable(LocalRoutes.MAIN) {
            MainMessengerScreen(
                chatsViewModel = chatsViewModel,
                settingsViewModel = settingsViewModel,
                onOpenChat = { chatId ->
                    navController.navigate(LocalRoutes.chatDetail(chatId)) { launchSingleTop = true }
                },
                onOpenNewChat = {
                    navController.navigate(LocalRoutes.NEW_CHAT) { launchSingleTop = true }
                },
                onOpenUserProfile = { userId ->
                    if (userId == LocalProfileStorage.MY_USER_ID || userId == networkSnapshot.myUserId) {
                        navController.navigate(LocalRoutes.MY_PROFILE) { launchSingleTop = true }
                    } else {
                        navController.navigate(LocalRoutes.userProfile(userId)) { launchSingleTop = true }
                    }
                },
                onOpenMyProfile = {
                    navController.navigate(LocalRoutes.MY_PROFILE) { launchSingleTop = true }
                },
                onOpenMediaViewerFromTransfer = { attachmentId ->
                    navController.navigate(LocalRoutes.mediaViewer("all", "all", attachmentId)) {
                        launchSingleTop = true
                    }
                },
                onOpenAppearance = {
                    navController.navigate(LocalRoutes.SETTINGS_APPEARANCE) { launchSingleTop = true }
                },
                onOpenStorage = {
                    navController.navigate(LocalRoutes.SETTINGS_STORAGE) { launchSingleTop = true }
                },
                onOpenNotifications = {
                    navController.navigate(LocalRoutes.SETTINGS_NOTIFICATIONS) { launchSingleTop = true }
                },
                onOpenNetwork = {
                    navController.navigate(LocalRoutes.SETTINGS_NETWORK) { launchSingleTop = true }
                },
                onOpenAbout = {
                    navController.navigate(LocalRoutes.SETTINGS_ABOUT) { launchSingleTop = true }
                },
                onBackToHome = {
                    navController.popBackStack(LocalRoutes.HOME, inclusive = false)
                },
            )
        }

        composable(LocalRoutes.NEW_CHAT) {
            NewChatScreen(
                chatsViewModel = chatsViewModel,
                onBackClick = { navController.popBackStack() },
                onOpenChat = { chatId ->
                    navController.navigate(LocalRoutes.chatDetail(chatId)) {
                        popUpTo(LocalRoutes.MAIN)
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = LocalRoutes.CHAT_DETAIL,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val chatId = Uri.decode(backStackEntry.arguments?.getString("chatId").orEmpty())
            ChatDetailScreen(
                chatId = chatId,
                chatsViewModel = chatsViewModel,
                settingsViewModel = settingsViewModel,
                onBackClick = { navController.popBackStack() },
                onInfoClick = {
                    navController.navigate(LocalRoutes.chatInfo(chatId)) { launchSingleTop = true }
                },
                onOpenMediaViewer = { attachmentId ->
                    navController.navigate(LocalRoutes.mediaViewer("chat", chatId, attachmentId)) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = LocalRoutes.CHAT_INFO,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val chatId = Uri.decode(backStackEntry.arguments?.getString("chatId").orEmpty())
            ChatInfoScreen(
                chatId = chatId,
                chatsViewModel = chatsViewModel,
                onBackClick = { navController.popBackStack() },
                onOpenSharedMedia = {
                    navController.navigate(LocalRoutes.sharedMedia("chat", chatId)) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = LocalRoutes.SHARED_MEDIA,
            arguments = listOf(
                navArgument("scopeType") { type = NavType.StringType },
                navArgument("scopeId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val scopeType = Uri.decode(backStackEntry.arguments?.getString("scopeType").orEmpty())
            val scopeId = Uri.decode(backStackEntry.arguments?.getString("scopeId").orEmpty())
            SharedMediaScreen(
                scopeType = scopeType,
                scopeId = scopeId,
                chatsViewModel = chatsViewModel,
                onBackClick = { navController.popBackStack() },
                onOpenMediaViewer = { attachmentId ->
                    navController.navigate(LocalRoutes.mediaViewer(scopeType, scopeId, attachmentId)) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = LocalRoutes.MEDIA_VIEWER,
            arguments = listOf(
                navArgument("scopeType") { type = NavType.StringType },
                navArgument("scopeId") { type = NavType.StringType },
                navArgument("attachmentId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val scopeType = Uri.decode(backStackEntry.arguments?.getString("scopeType").orEmpty())
            val scopeId = Uri.decode(backStackEntry.arguments?.getString("scopeId").orEmpty())
            val attachmentId = Uri.decode(backStackEntry.arguments?.getString("attachmentId").orEmpty())
            MediaViewerScreen(
                scopeType = scopeType,
                scopeId = scopeId,
                initialAttachmentId = attachmentId,
                chatsViewModel = chatsViewModel,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(LocalRoutes.MY_PROFILE) {
            MyProfileScreen(
                chatsViewModel = chatsViewModel,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(
            route = LocalRoutes.USER_PROFILE,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val userId = Uri.decode(backStackEntry.arguments?.getString("userId").orEmpty())
            UserProfileScreen(
                userId = userId,
                chatsViewModel = chatsViewModel,
                onBackClick = { navController.popBackStack() },
                onMessageClick = { chatId ->
                    navController.navigate(LocalRoutes.chatDetail(chatId)) {
                        popUpTo(LocalRoutes.MAIN)
                        launchSingleTop = true
                    }
                },
                onOpenSharedMedia = {
                    navController.navigate(LocalRoutes.sharedMedia("user", userId)) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(LocalRoutes.SETTINGS_APPEARANCE) {
            AppearanceSettingsScreen(
                settingsViewModel = settingsViewModel,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(LocalRoutes.SETTINGS_STORAGE) {
            StorageSettingsScreen(
                settingsViewModel = settingsViewModel,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(LocalRoutes.SETTINGS_NOTIFICATIONS) {
            NotificationsPrivacyScreen(
                settingsViewModel = settingsViewModel,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(LocalRoutes.SETTINGS_NETWORK) {
            NetworkSettingsScreen(
                settingsViewModel = settingsViewModel,
                networkSnapshot = networkSnapshot,
                profileDisplayName = chatsState.myProfile.displayName,
                onBackClick = { navController.popBackStack() },
                onReturnHomeClick = {
                    navController.popBackStack(LocalRoutes.HOME, inclusive = false)
                },
                onDisconnectClick = {
                    app.networkGateway.leaveOrStop()
                },
            )
        }

        composable(LocalRoutes.SETTINGS_ABOUT) {
            AboutScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
