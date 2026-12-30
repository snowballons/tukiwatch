package com.snowballons.tukiwatch

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.snowballons.tukiwatch.ui.TukiIcons

enum class MainTab(@param:StringRes val labelRes: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, TukiIcons.Home),
    MY_LIST(R.string.tab_my_list, TukiIcons.Star),
    ADD(R.string.tab_add, TukiIcons.Add),
    DISCOVER(R.string.tab_discover, TukiIcons.Compass),
    SETTINGS(R.string.tab_settings, TukiIcons.Settings),
}

enum class OverlayScreen {
    PLAYER,
    PRIVACY,
    TERMS,
}
