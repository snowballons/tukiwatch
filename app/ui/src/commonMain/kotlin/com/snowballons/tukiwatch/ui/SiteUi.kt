package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.catalog.SupportedSite
import com.snowballons.tukiwatch.ui.theme.PlatformColors

/** Stable fallback accents for catalog sites without a curated quick preset. */
private val SITE_ACCENT_FALLBACKS = listOf(
    Color(0xFFB18CFF),
    Color(0xFFFB7299),
    Color(0xFF00D7FF),
    Color(0xFF4680C2),
    Color(0xFFFF7F00),
    Color(0xFFFFD700),
    Color(0xFF2ED573),
    Color(0xFF9146FF),
)

/** Brand colour for a catalog site; stable per plugin id. */
fun siteAccent(site: SupportedSite): Color {
    site.curatedPreset?.let { preset -> return PlatformColors.platformColor(preset) }
    return SITE_ACCENT_FALLBACKS[(site.id.hashCode() and 0x7fffffff) % SITE_ACCENT_FALLBACKS.size]
}

/** Brand colour for an Add Stream quick preset key. */
fun presetAccent(presetKey: String): Color = PlatformColors.platformColor(presetKey)

/** Deterministic 1-2 letter monogram used instead of logo assets. */
fun siteInitials(name: String): String {
    val cleaned = name.replace("(", " ").replace(")", " ").trim()
    val words = cleaned.split(' ', '/').filter { word -> word.any { it.isLetterOrDigit() } }
    val letters: List<Char> = if (words.size >= 2) {
        listOf(
            words[0].firstOrNull { it.isLetterOrDigit() } ?: ' ',
            words[1].firstOrNull { it.isLetterOrDigit() } ?: ' ',
        )
    } else {
        (words.firstOrNull() ?: cleaned)
            .filter { it.isLetterOrDigit() }
            .take(2)
            .map { it }
    }
    return letters.joinToString("").uppercase().ifEmpty { "?" }
}

/** Tinted monogram tile for a supported site. */
@Composable
fun SiteMonogram(
    site: SupportedSite,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val accent = siteAccent(site)
    val ink = if (accent.luminance() < 0.34f) lerp(accent, Color.White, 0.55f) else accent
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(accent.copy(alpha = 0.15f))
            .border(1.dp, accent.copy(alpha = 0.30f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = siteInitials(site.name),
            style = if (size >= 36.dp) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.labelMedium
            },
            fontWeight = FontWeight.Bold,
            color = ink,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Honest Streamlink constraint warnings for browser/account/region metadata.
 * Shared by Add Stream and the Discover detail sheet; these are informational
 * labels, not blocks on Preview.
 */
@Composable
fun SiteConstraintCallouts(
    site: SupportedSite?,
    modifier: Modifier = Modifier,
) {
    if (site == null) return
    val hasAny = site.requiresBrowser || site.requiresSignIn || site.isRegional
    if (!hasAny) return
    val scheme = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    val siteUrl = site.primaryDomain.takeIf { it.isNotBlank() }?.let { "https://$it" }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        site.browser?.let { requirement ->
            SiteCallout(
                icon = TukiIcons.Warning,
                title = stringResource(Res.string.site_browser_required_title),
                body = stringResource(Res.string.site_browser_required_body, requirement),
                container = scheme.errorContainer.copy(alpha = 0.55f),
                content = scheme.onErrorContainer,
                actionLabel = siteUrl?.let {
                    stringResource(Res.string.site_open_domain, site.primaryDomain)
                },
                onAction = siteUrl?.let { url ->
                    { runCatching { uriHandler.openUri(url) } }
                },
            )
        }
        site.account?.let { requirement ->
            SiteCallout(
                icon = TukiIcons.Warning,
                title = stringResource(Res.string.site_account_title),
                body = requirement,
                container = scheme.errorContainer.copy(alpha = 0.55f),
                content = scheme.onErrorContainer,
            )
        }
        site.region?.let { region ->
            SiteCallout(
                icon = TukiIcons.Globe,
                title = stringResource(Res.string.site_region_title),
                body = region,
                container = scheme.primaryContainer.copy(alpha = 0.55f),
                content = scheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun SiteCallout(
    icon: ImageVector,
    title: String,
    body: String,
    container: Color,
    content: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(container)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(18.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = content,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = content,
            )
            if (actionLabel != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
