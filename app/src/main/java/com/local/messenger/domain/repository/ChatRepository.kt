package com.local.messenger.domain.repository

import com.local.messenger.domain.model.Chat
import com.local.messenger.domain.model.Message
import com.local.messenger.domain.model.User

/**
 * Контракт доступа к чатам, участникам и сообщениям комнаты.
 * В этапах 2–3 реализован через DemoChatRepository (предпросмотр интерфейса).
 * В следующем этапе сюда подключается локальная БД и транспорт Wi-Fi/LAN.
 */
interface ChatRepository {
    fun getInitialChats(): List<Chat>
    fun getAvailableUsers(): List<User>
    fun getInitialMessages(): Map<String, List<Message>>
}
