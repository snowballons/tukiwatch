package com.snowballons.tukiwatch.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Streaming-platform brand colours. These are semantic, not themed: Twitch is
 * purple and YouTube is red in every palette, so they live outside
 * [TukiPalette] on purpose.
 *
 * The 20 quick presets use their brand accents; catalog sites without a preset
 * get a stable accent from the UI palette in `SiteUi.kt`.
 */
object PlatformColors {
    val Twitch = Color(0xFF9146FF)
    val YouTube = Color(0xFFFF0000)
    val TikTok = Color(0xFFEE1D52)
    val Kick = Color(0xFF53FC18)
    val Facebook = Color(0xFF1877F2)
    val Instagram = Color(0xFFE4405F)
    val Bigo = Color(0xFFFF6B35)
    val Dailymotion = Color(0xFF0066DC)
    val Vimeo = Color(0xFF1AB7EA)
    val Steam = Color(0xFF4B6A8F)
    val Bilibili = Color(0xFFFB7299)
    val Huya = Color(0xFFFF7F00)
    val Picarto = Color(0xFF1DA1F2)
    val Trovo = Color(0xFF00D7FF)
    val VK = Color(0xFF4680C2)
    val DLive = Color(0xFFFFD700)
    val GoodGame = Color(0xFF00AA00)
    val AbemaTV = Color(0xFF00D4AA)
    val Aloula = Color(0xFFFF6B6B)
    val Unknown = Color(0xFFB18CFF)

    fun platformColor(platform: String?): Color = when (platform?.lowercase()) {
        "twitch" -> Twitch
        "youtube", "youtu-be", "youtu.be" -> YouTube
        "tiktok" -> TikTok
        "kick" -> Kick
        "facebook" -> Facebook
        "instagram" -> Instagram
        "bigo" -> Bigo
        "dailymotion" -> Dailymotion
        "vimeo" -> Vimeo
        "steam" -> Steam
        "bilibili" -> Bilibili
        "huya" -> Huya
        "picarto" -> Picarto
        "trovo" -> Trovo
        "vk" -> VK
        "dlive" -> DLive
        "goodgame" -> GoodGame
        "abematv" -> AbemaTV
        "aloula" -> Aloula
        else -> Unknown
    }
}
