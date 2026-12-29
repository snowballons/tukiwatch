package com.snowballons.tukiwatch

import androidx.compose.ui.graphics.vector.ImageVector
import com.snowballons.tukiwatch.ui.TukiIcons

enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Home", TukiIcons.Home),
    MY_LIST("My List", TukiIcons.Star),
    ADD("Add", TukiIcons.Add),
    DISCOVER("Discover", TukiIcons.Compass),
    SETTINGS("Settings", TukiIcons.Settings),
}

enum class OverlayScreen {
    PLAYER,
    PRIVACY,
    TERMS,
}
