package com.snowballons.tukiwatch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.ui.StatusPill
import com.snowballons.tukiwatch.ui.StreamErrorCard
import com.snowballons.tukiwatch.ui.TukiIcons
import com.snowballons.tukiwatch.ui.state.StreamController

/**
 * Header row shared by the normal and immersive layouts.
 *
 * [onBack] collapses (or leaves immersive fullscreen); only [onClose] stops the
 * stream, so leaving the player never silently kills playback.
 */
@Composable
internal fun PlayerHeader(
    streamerName: String,
    platform: String?,
    platformColor: Color,
    isFavorite: Boolean?,
    isFullscreen: Boolean,
    showInfo: Boolean,
    infoHasError: Boolean = false,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleInfo: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = if (isFullscreen) TukiIcons.ArrowBack else TukiIcons.Minimize,
                contentDescription = if (isFullscreen) "Exit fullscreen" else "Minimize player",
                tint = contentColor,
            )
        }

        Spacer(Modifier.width(8.dp))

        Text(
            text = streamerName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        platform?.let {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(platformColor.copy(alpha = 0.2f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = it.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = platformColor,
                )
            }
            Spacer(Modifier.width(4.dp))
        }

        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite == true) TukiIcons.Star else TukiIcons.StarOutline,
                contentDescription = if (isFavorite == true) "Favorited" else "Favorite",
                tint = if (isFavorite == true) MaterialTheme.colorScheme.primary else contentColor,
            )
        }

        if (isFullscreen) {
            IconButton(onClick = onToggleInfo) {
                Icon(
                    imageVector = TukiIcons.Info,
                    contentDescription = if (showInfo) "Hide stream info" else "Show stream info",
                    tint = when {
                        infoHasError -> MaterialTheme.colorScheme.error
                        showInfo -> MaterialTheme.colorScheme.primary
                        else -> contentColor
                    },
                )
            }
        }

        IconButton(onClick = onToggleFullscreen) {
            Icon(
                imageVector = if (isFullscreen) TukiIcons.FullscreenExit else TukiIcons.Fullscreen,
                contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                tint = contentColor,
            )
        }

        IconButton(onClick = onClose) {
            Icon(
                imageVector = TukiIcons.Close,
                contentDescription = "Stop playback",
                tint = contentColor,
            )
        }
    }
}

/** Title, status, metadata, errors, quality switcher and actions. */
@Composable
internal fun StreamInfoContent(
    controller: StreamController,
    streamMetadata: EngineResult?,
    streamerName: String,
    platform: String?,
    platformColor: Color,
    isFavorite: Boolean?,
    onToggleFavorite: () -> Unit,
    onOpenQuality: () -> Unit,
    onOpenOfficialApp: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Stream title
        val displayTitle = streamMetadata?.title
            ?.takeIf { it.isNotBlank() && it.lowercase() != "live" }
            ?: if (controller.extracting) "Loading stream…" else "Live Stream"
        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            // The player is not wrapped in a Surface, so LocalContentColor is
            // the default black and would vanish against the dark chrome.
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Author & Live status row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusPill(streamMetadata?.status ?: "live")
            Text(
                text = streamerName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        // Category & Viewer count
        val metaDetails = listOfNotNull(
            streamMetadata?.category?.takeIf { it.isNotBlank() },
            streamMetadata?.viewerCount?.let { "$it viewers" }
        )
        if (metaDetails.isNotEmpty()) {
            Text(
                text = metaDetails.joinToString("  •  "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Player error or structured bridge error
        controller.playerError?.let { err ->
            Text(
                text = err,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        controller.errorDetails?.let { details ->
            StreamErrorCard(
                details = details,
                onRetry = { controller.resolveAndPlay(controller.url, forceRefresh = true) },
            )
        }

        // Quality switcher with bottom-sheet trigger
        val directQualities = controller.orderedQualities()
        if (directQualities.isNotEmpty()) {
            val currentQualityName = controller.selected?.quality ?: directQualities.firstOrNull()?.quality ?: "Auto"

            // Clickable Stream Quality card that triggers the modal bottom sheet
            OutlinedCard(
                onClick = onOpenQuality,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Stream Quality",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = currentQualityName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Change (${directQualities.size}) ▾",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        // Action row: Save to My List + Open in Official App
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Only offer the action while it can still do something: once the
            // stream is in My List, a static "★ Saved" button is dead weight on
            // a screen that should be showing the stream. The header star still
            // reflects and toggles the same state, so un-saving stays reachable.
            if (isFavorite != true) {
                OutlinedButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isFavorite == false) "+ Save" else "Save", maxLines = 1)
                }
            }

            val targetPlatformName = platform?.replaceFirstChar { it.uppercase() } ?: "App"
            OutlinedButton(
                onClick = onOpenOfficialApp,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = platformColor
                ),
                border = BorderStroke(1.dp, platformColor.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "Open in $targetPlatformName ↗",
                    maxLines = 1,
                    fontWeight = FontWeight.SemiBold,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Nudge shown after the configured watch time. Offers to hand the stream to
 * the platform's official app, where chat and the rest of the live experience
 * live.
 */
@Composable
internal fun JoinReminderDialog(
    streamerName: String,
    onJoin: () -> Unit,
    onDismiss: () -> Unit,
    onDisableJoinReminder: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Join the live stream?") },
        text = {
            Column {
                Text(
                    text = "You've been watching $streamerName for a while. " +
                        "Open the official app to join chat and take part while the stream is live."
                )
                TextButton(
                    onClick = onDisableJoinReminder,
                ) {
                    Text(
                        text = "Don't remind me again",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onJoin) {
                Text("Join live")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        },
    )
}
