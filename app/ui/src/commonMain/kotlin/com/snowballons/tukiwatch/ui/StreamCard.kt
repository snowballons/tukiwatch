package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.snowballons.tukiwatch.liveness.LiveStream
import com.snowballons.tukiwatch.liveness.STATUS_ERROR
import com.snowballons.tukiwatch.liveness.STATUS_ONLINE
import com.snowballons.tukiwatch.net.userMessage
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette
import com.snowballons.tukiwatch.ui.theme.PlatformColors

@Composable
private fun LiveStream.titleText(): String =
    if (status == STATUS_ONLINE && title.isNotBlank()) {
        title
    } else if (status == STATUS_ERROR) {
        errorDetails?.userMessage() ?: error ?: stringResource(Res.string.stream_error)
    } else {
        stringResource(Res.string.stream_offline)
    }

/**
 * Visual card for streams matching the original mobile design.
 * Features a 16:9 thumbnail preview with floating live badge, platform pill,
 * cache freshness tag, streamer name, title, category, and viewer count.
 *
 * [thumbnailHeight] and [compact] let Home's cards / grid modes share one
 * composable instead of forking the layout.
 */
@Composable
fun StreamCard(
    stream: LiveStream,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    thumbnailHeight: Dp = 150.dp,
    compact: Boolean = false,
) {
    val platformColor = PlatformColors.platformColor(stream.platform)
    val liveColor = LocalTukiPalette.current.live
    val titleText = stream.titleText()
    // Avoid printing the same words twice when the title and name match.
    val showTitle = titleText.isNotBlank() && !titleText.equals(stream.streamerName, ignoreCase = true)
    val contentPad = if (compact) 8.dp else 12.dp
    val badgePad = if (compact) 6.dp else 8.dp

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(thumbnailHeight)
                    .background(Color.Black)
            ) {
                val thumbnailUri = stream.thumbnail.takeIf { it.isNotBlank() }
                    ?: "https://images.unsplash.com/photo-1516280440614-37939bbacd81?q=80&w=600&h=338&fit=crop"

                AsyncImage(
                    model = thumbnailUri,
                    contentDescription = stream.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.85f),
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(badgePad)
                ) {
                    StatusPill(stream.status)
                }

                stream.platform?.let { platform ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(badgePad)
                            .clip(RoundedCornerShape(4.dp))
                            .background(platformColor.copy(alpha = 0.9f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = platform.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }

                if (stream.status == STATUS_ONLINE && !compact) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(badgePad)
                            .clip(RoundedCornerShape(12.dp))
                            .background(liveColor.copy(alpha = 0.9f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.stream_play),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPad)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stream.streamerName,
                            style = if (compact) {
                                MaterialTheme.typography.titleSmall
                            } else {
                                MaterialTheme.typography.titleMedium
                            },
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (showTitle) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (stream.status == STATUS_ERROR) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = if (compact) 1 else 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    trailing?.let {
                        Spacer(Modifier.width(8.dp))
                        it()
                    }
                }

                if (!compact) {
                    val metaParts = listOfNotNull(
                        stream.category?.takeIf { it.isNotBlank() },
                        stream.viewerCount?.let {
                            pluralStringResource(Res.plurals.viewers_count, it, it)
                        }
                    )

                    if (metaParts.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = metaParts.joinToString("  •  "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dense list row: 96×54 thumb beside title/meta. Used by Home's compact layout.
 */
@Composable
fun StreamRowCard(
    stream: LiveStream,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val platformColor = PlatformColors.platformColor(stream.platform)
    val titleText = stream.titleText()
    val showTitle = titleText.isNotBlank() && !titleText.equals(stream.streamerName, ignoreCase = true)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black)
            ) {
                val thumbnailUri = stream.thumbnail.takeIf { it.isNotBlank() }
                    ?: "https://images.unsplash.com/photo-1516280440614-37939bbacd81?q=80&w=600&h=338&fit=crop"

                AsyncImage(
                    model = thumbnailUri,
                    contentDescription = stream.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.85f),
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    StatusPill(stream.status)
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stream.streamerName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showTitle) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (stream.status == STATUS_ERROR) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val metaParts = listOfNotNull(
                    stream.platform?.uppercase(),
                    stream.category?.takeIf { it.isNotBlank() },
                    stream.viewerCount?.let {
                        pluralStringResource(Res.plurals.viewers_count, it, it)
                    },
                )
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = platformColor.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
