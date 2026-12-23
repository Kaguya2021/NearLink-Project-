package com.local.messenger.feature.main

import androidx.annotation.StringRes
import com.local.messenger.R

enum class MainTab(
    @StringRes val labelRes: Int,
) {
    CHATS(R.string.nav_chats),
    PEERS(R.string.nav_people),
    TRANSFER(R.string.nav_transfer),
    SETTINGS(R.string.nav_settings),
}
