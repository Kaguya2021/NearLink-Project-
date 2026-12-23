package com.local.messenger

import android.app.Application
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.data.local.LocalProfileStorage
import com.local.messenger.data.local.LocalSettingsStorage
import com.local.messenger.data.network.LocalNotificationHelper
import com.local.messenger.data.network.RealFileTransferGateway
import com.local.messenger.data.network.RealLocalNetworkGateway

class LocalApplication : Application() {

    lateinit var settingsStorage: LocalSettingsStorage
        private set
    lateinit var profileStorage: LocalProfileStorage
        private set
    lateinit var mediaStorage: LocalMediaStorage
        private set
    lateinit var notificationHelper: LocalNotificationHelper
        private set
    lateinit var networkGateway: RealLocalNetworkGateway
        private set
    lateinit var fileTransferGateway: RealFileTransferGateway
        private set

    override fun onCreate() {
        super.onCreate()
        settingsStorage = LocalSettingsStorage(this)
        profileStorage = LocalProfileStorage(this)
        mediaStorage = LocalMediaStorage(this)
        notificationHelper = LocalNotificationHelper(this)
        networkGateway = RealLocalNetworkGateway(this)
        fileTransferGateway = RealFileTransferGateway(
            networkGateway = networkGateway,
            mediaStorage = mediaStorage,
            settingsStorage = settingsStorage,
        )
    }

    fun shutdownNetwork() {
        if (::networkGateway.isInitialized) {
            networkGateway.leaveOrStop()
        }
    }

    override fun onTerminate() {
        shutdownNetwork()
        super.onTerminate()
    }
}
