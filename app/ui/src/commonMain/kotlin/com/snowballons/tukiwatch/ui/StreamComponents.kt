package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.EngineResult
import com.snowballons.tukiwatch.ErrorDetails
import com.snowballons.tukiwatch.net.isOfflineError
import com.snowballons.tukiwatch.net.technicalText
import com.snowballons.tukiwatch.net.userMessage
import com.snowballons.tukiwatch.net.userTitle
import com.snowballons.tukiwatch.liveness.LiveStream
import com.snowballons.tukiwatch.liveness.STATUS_ERROR
import com.snowballons.tukiwatch.liveness.STATUS_OFFLINE
import com.snowballons.tukiwatch.liveness.STATUS_ONLINE
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette

/** Small status chip shared by the player, My List and the desktop harness. */
@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier,
) {
    val liveColor = LocalTukiPalette.current.live
    val (label, color) = when (status) {
        STATUS_ONLINE -> stringResource(Res.string.status_live) to liveColor
        STATUS_OFFLINE -> stringResource(Res.string.status_offline_short) to
            MaterialTheme.colorScheme.onSurfaceVariant
        STATUS_ERROR -> stringResource(Res.string.status_error_short) to MaterialTheme.colorScheme.error
        else -> status.take(3).uppercase().ifEmpty { "?" } to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

/**
 * Single-select platform filter chip.
 *
 * Material3's [androidx.compose.material3.FilterChip] is 32 dp tall and sits
 * inside a 48 dp minimum touch target, which on a phone reads as a second
 * toolbar under the search field. This draws the same affordance at 30 dp with
 * a 12 sp label and no leading/trailing slots, so the filter row costs less
 * vertical space while keeping selectable semantics for TalkBack.
 */
@Composable
fun TukiFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    // The painted pill stays 30 dp, but the touch target is the standard 48 dp:
    // the outer box owns the click and the inner box draws the pill.
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .selectable(
                selected = selected,
                role = Role.Checkbox,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(30.dp)
                .clip(shape)
                .background(
                    if (selected) colors.primaryContainer
                    else colors.surfaceVariant.copy(alpha = 0.5f)
                )
                .border(
                    width = 1.dp,
                    color = if (selected) Color.Transparent else colors.outline.copy(alpha = 0.4f),
                    shape = shape,
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact search field used by Home, My List and the platform picker.
 *
 * A Material3 `OutlinedTextField` is 56 dp tall and keeps 16 dp of vertical
 * padding the caller cannot change, which is why the search row ate a whole
 * line of the screen. This is the same affordance at 42 dp on a pill-less
 * rounded box, with a real placeholder, a search IME action and a clear button.
 */
@Composable
fun TukiSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    TukiCompactField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        leadingIcon = TukiIcons.Search,
        focusRequester = focusRequester,
    )
}

/**
 * Search row opened from a header search icon on Home, My List and Discover.
 *
 * The collapsed state is just the icon in the header, so the list keeps that
 * vertical space. This row sits below the header when open, focuses the field
 * on first frame, and gives a close button that clears the query.
 */
@Composable
fun TukiSearchRow(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        focusRequester.requestFocus()
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TukiSearchField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            focusRequester = focusRequester,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = TukiIcons.Close,
                contentDescription = stringResource(Res.string.common_close_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Single-line compact text field.
 *
 * Shared by the search boxes and Add Stream's identifier input, so the whole
 * app agrees on one field height. The caller owns its label/caption text — a
 * floating label would put the 56 dp box straight back.
 */
@Composable
fun TukiCompactField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    clearContentDescription: String? = null,
    focusRequester: FocusRequester? = null,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(shape)
            .background(colors.surfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, colors.outline.copy(alpha = 0.4f), shape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        leadingIcon?.let { icon ->
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier,
                    ),
            )
        }

        if (value.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = TukiIcons.Close,
                    contentDescription = clearContentDescription
                        ?: stringResource(Res.string.common_clear_search),
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Metadata for a resolved stream.
 *
 * [showStreamId] and [showThumbnailUrl] are diagnostics the desktop harness
 * turns on; the product surface leaves them off.
 */
@Composable
fun StreamMetadataCard(
    result: EngineResult,
    modifier: Modifier = Modifier,
    showStreamId: Boolean = false,
    showThumbnailUrl: Boolean = false,
) {
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                result.status?.takeIf { it.isNotBlank() }?.let { StatusPill(it) }
                Spacer(Modifier.weight(1f))
                result.platform?.let {
                    Text(
                        it.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                result.title ?: stringResource(Res.string.stream_untitled),
                style = MaterialTheme.typography.titleMedium,
            )
            result.author
                ?.takeIf { StreamUtils.isMeaningfulAuthor(it) }
?.let { Text(stringResource(Res.string.stream_by_author, it), style = MaterialTheme.typography.bodyMedium) }
            val details = listOfNotNull(
                result.category,
                result.streamTypes?.takeIf { it.isNotEmpty() }?.joinToString(" + "),
                result.viewerCount?.let {
                    pluralStringResource(Res.plurals.viewers_count, it, it)
                },
            )
            if (details.isNotEmpty()) {
                Text(
                    details.joinToString("  ·  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (showStreamId) {
                result.streamId?.let {
                    Text(
                        stringResource(Res.string.stream_id_debug, it),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (showThumbnailUrl) {
                result.thumbnail?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Structured error payload. [elapsedMs] is optional so the product surface can
 * omit timing while the harness shows it.
 */
@Composable
fun StreamErrorCard(
    details: ErrorDetails,
    modifier: Modifier = Modifier,
    elapsedMs: Long? = null,
    deviceOffline: Boolean = false,
    onRetry: (() -> Unit)? = null,
) {
    var showDetails by remember(details) { mutableStateOf(false) }
    val offline = details.isOfflineError(deviceOffline)
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                details.userTitle(deviceOffline),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            val message = details.userMessage(deviceOffline)
            if (message.isNotBlank()) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            if (!offline) {
                details.reason?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                details.alternative?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium)
                }
            }
            elapsedMs?.let {
                Text(stringResource(Res.string.stream_failed_after, it), style = MaterialTheme.typography.labelSmall)
            }
            if (onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text(
                        text = stringResource(Res.string.retry),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            val raw = details.technicalText()
            if (raw.isNotBlank()) {
                TextButton(onClick = { showDetails = !showDetails }) {
                    Text(
                        text = if (showDetails) stringResource(Res.string.stream_hide_details)
                        else stringResource(Res.string.stream_details),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
                if (showDetails) {
                    Text(
                        raw,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
    }
}

/**
 * One My List row. [onClick] is optional (Android's Phase 2 panel is display
 * only); [trailing] lets the desktop harness add its remove button.
 */
@Composable
fun FavoriteRow(
    row: LiveStream,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatusPill(row.status)
        Column(Modifier.weight(1f)) {
            Text(row.streamerName, style = MaterialTheme.typography.bodyMedium)
            // `error` is only meaningful for STATUS_ERROR; an offline row must
            // not read like a failure.
            val subtitle = row.title.ifBlank {
                if (row.status == STATUS_ERROR) {
                    row.errorDetails?.userMessage() ?: row.error.orEmpty()
                } else {
                    ""
                }
            }
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val meta = listOfNotNull(
                row.platform,
                row.category,
                row.viewerCount?.let {
                    pluralStringResource(Res.plurals.viewers_count, it, it)
                },
            )
            if (meta.isNotEmpty()) {
                Text(
                    meta.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing?.invoke()
    }
}
