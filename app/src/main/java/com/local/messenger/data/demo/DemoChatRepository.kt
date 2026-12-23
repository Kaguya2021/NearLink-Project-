package com.local.messenger.data.demo

import com.local.messenger.domain.model.Chat
import com.local.messenger.domain.model.ChatType
import com.local.messenger.domain.model.Message
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.domain.model.User
import com.local.messenger.domain.repository.ChatRepository

/**
 * ИСКЛЮЧИТЕЛЬНО демонстрационные данные для предпросмотра интерфейса частей 2–4.
 * Не представляют реальные переписки и не используют сеть.
 */
class DemoChatRepository : ChatRepository {

    private val demoUsers = listOf(
        User(
            id = "demo_user_1",
            displayName = "Алина Смирнова",
            roleLabel = "Рядом · Wi-Fi",
            initials = "АС",
            avatarColorIndex = 0,
            isOnline = true,
            nickname = "@alina_s",
            localId = "LCL-8A2F-14",
            role = RoomRole.ADMIN,
        ),
        User(
            id = "demo_user_2",
            displayName = "Дамир Токтогулов",
            roleLabel = "Рядом · Wi-Fi",
            initials = "ДТ",
            avatarColorIndex = 1,
            isOnline = true,
            nickname = "@damir_t",
            localId = "LCL-3C91-07",
            role = RoomRole.MEMBER,
        ),
        User(
            id = "demo_user_3",
            displayName = "Тимур Беков",
            roleLabel = "В комнате",
            initials = "ТБ",
            avatarColorIndex = 2,
            isOnline = false,
            nickname = "@timur_b",
            localId = "LCL-7E44-29",
            role = RoomRole.MEMBER,
        ),
        User(
            id = "demo_user_4",
            displayName = "Марина Ким",
            roleLabel = "Рядом · Wi-Fi",
            initials = "МК",
            avatarColorIndex = 3,
            isOnline = true,
            nickname = "@marina_k",
            localId = "LCL-5B10-63",
            role = RoomRole.MEMBER,
        ),
        User(
            id = "demo_user_5",
            displayName = "Арслан Исаев",
            roleLabel = "В комнате",
            initials = "АИ",
            avatarColorIndex = 4,
            isOnline = false,
            nickname = "@arslan_i",
            localId = "LCL-9D08-52",
            role = RoomRole.MEMBER,
        ),
        User(
            id = "demo_user_6",
            displayName = "София Лебедева",
            roleLabel = "Рядом · Wi-Fi",
            initials = "СЛ",
            avatarColorIndex = 5,
            isOnline = true,
            nickname = "@sofia_l",
            localId = "LCL-2F77-81",
            role = RoomRole.MEMBER,
        ),
    )

    override fun getAvailableUsers(): List<User> = demoUsers

    override fun getInitialMessages(): Map<String, List<Message>> =
        DemoMessagesDataSource.buildDemoMessages(demoUsers)

    override fun getInitialChats(): List<Chat> {
        val alina = demoUsers[0]
        val damir = demoUsers[1]
        val timur = demoUsers[2]
        val marina = demoUsers[3]
        val arslan = demoUsers[4]
        val sofia = demoUsers[5]

        return listOf(
            Chat(
                id = "demo_chat_1",
                title = "Команда на выезде",
                type = ChatType.GROUP,
                participants = listOf(alina, damir, marina, sofia),
                lastMessage = Message("dm_1", alina.id, "Алина", "Карта маршрута сохранена локально, связь без сети отличная", "12:41", isDemo = true),
                unreadCount = 4,
                avatarInitials = "КВ",
                avatarColorIndex = 1,
                isDemoPreview = true,
            ),
            Chat(
                id = "demo_chat_2",
                title = alina.displayName,
                type = ChatType.DIRECT,
                participants = listOf(alina),
                lastMessage = Message("dm_2", alina.id, alina.displayName, "Я закину схему встречи прямо через NearLink чуть позже", "12:34", isDemo = true),
                unreadCount = 2,
                avatarInitials = alina.initials,
                avatarColorIndex = alina.avatarColorIndex,
                isDemoPreview = true,
            ),
            Chat(
                id = "demo_chat_3",
                title = damir.displayName,
                type = ChatType.DIRECT,
                participants = listOf(damir),
                lastMessage = Message("dm_3", "me", "Вы", "Договорились, встречаемся у входа в 14:00", "11:58", isFromCurrentUser = true, status = MessageStatus.DELIVERED, isDemo = true),
                unreadCount = 0,
                avatarInitials = damir.initials,
                avatarColorIndex = damir.avatarColorIndex,
                isDemoPreview = true,
            ),
            Chat(
                id = "demo_chat_4",
                title = "Учебная аудитория 304",
                type = ChatType.GROUP,
                participants = listOf(timur, marina, arslan),
                lastMessage = Message("dm_4", marina.id, "Марина", "Конспект по лабораторной готов, могу передать всем по Wi-Fi", "10:15", isDemo = true),
                unreadCount = 7,
                avatarInitials = "А3",
                avatarColorIndex = 2,
                isDemoPreview = true,
            ),
            Chat(
                id = "demo_chat_5",
                title = "Марина Ким — координация очень длинного названия чата",
                type = ChatType.DIRECT,
                participants = listOf(marina),
                lastMessage = Message("dm_5", marina.id, marina.displayName, "Проверяем перенос длинных сообщений и аккуратное обрезание текста в списке", "Вчера", isDemo = true),
                unreadCount = 0,
                avatarInitials = marina.initials,
                avatarColorIndex = marina.avatarColorIndex,
                isDemoPreview = true,
            ),
            Chat(
                id = "demo_chat_6",
                title = timur.displayName,
                type = ChatType.DIRECT,
                participants = listOf(timur),
                lastMessage = Message("dm_6", timur.id, timur.displayName, "Ок, я перезапущу точку доступа через пару минут", "Вчера", isDemo = true),
                unreadCount = 0,
                avatarInitials = timur.initials,
                avatarColorIndex = timur.avatarColorIndex,
                isDemoPreview = true,
            ),
            Chat(
                id = "demo_chat_7",
                title = sofia.displayName,
                type = ChatType.DIRECT,
                participants = listOf(sofia),
                lastMessage = Message("dm_7", sofia.id, sofia.displayName, "Спасибо за помощь с настройкой!", "Пн", isDemo = true),
                unreadCount = 1,
                avatarInitials = sofia.initials,
                avatarColorIndex = sofia.avatarColorIndex,
                isDemoPreview = true,
            ),
        )
    }
}
