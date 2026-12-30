package com.snowballons.tukiwatch

import androidx.compose.ui.res.stringResource
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.ui.TukiIcons
import com.snowballons.tukiwatch.ui.rememberHaptics
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette

/**
 * Detached capsule navigation bar.
 *
 * Floats above the system navigation inset with side and bottom margins so the
 * content scrolls underneath it instead of ending at a hard edge. Selection is
 * carried by a tinted pill behind the icon plus a colour/weight change on the
 * label; the Add action is a raised primary circle so it reads as the one
 * create-style action in the set.
 */
@Composable
internal fun FloatingBottomBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTukiPalette.current
    val haptic = rememberHaptics()
    val navigationInset = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            // Consume the horizontal system-bar / display-cutout insets so
            // Scaffold excludes them from `innerPadding`. The old NavigationBar
            // did this via NavigationBarDefaults.windowInsets; without it the
            // start/end insets leak into the content Box and show up as a gap
            // (most visible on the right on cutout / gesture-nav devices).
            // consumeWindowInsets (rather than windowInsetsPadding) keeps the
            // bar's own 20.dp side margins and floating position unchanged.
            .consumeWindowInsets(
                WindowInsets.systemBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal)
            )
            .padding(
                start = 20.dp,
                end = 20.dp,
                bottom = navigationInset + 10.dp,
            )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = RoundedCornerShape(24.dp),
            color = palette.surfaceRaised.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.45f)),
            shadowElevation = 14.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MainTab.entries.forEach { tab ->
                    val select = {
                        if (selected != tab) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSelect(tab)
                    }
                    if (tab == MainTab.ADD) {
                        FloatingAddItem(selected = selected == tab, onClick = select)
                    } else {
                        FloatingTabItem(tab = tab, selected = selected == tab, onClick = select)
                    }
                }
            }
        }
    }
}

/** Icon + label tab with an animated selection pill. */
@Composable
private fun RowScope.FloatingTabItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val tint by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 220),
        label = "tabTint",
    )
    val pillColor by animateColorAsState(
        targetValue = if (selected) scheme.primaryContainer.copy(alpha = 0.75f) else Color.Transparent,
        animationSpec = tween(durationMillis = 220),
        label = "tabPill",
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 34.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(pillColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = stringResource(tab.labelRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = tint,
                maxLines = 1,
            )
        }
    }
}

/** The raised primary circle used for the Add tab. */
@Composable
private fun RowScope.FloatingAddItem(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.94f,
        animationSpec = tween(durationMillis = 220),
        label = "addScale",
    )
    val elevation by animateDpAsState(
        targetValue = if (selected) 14.dp else 8.dp,
        animationSpec = tween(durationMillis = 220),
        label = "addElevation",
    )
    val ringColor by animateColorAsState(
        targetValue = if (selected) scheme.primary.copy(alpha = 0.4f) else Color.Transparent,
        animationSpec = tween(durationMillis = 220),
        label = "addRing",
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 36.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(elevation = elevation, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            scheme.primary,
                            lerp(scheme.primary, scheme.background, 0.22f),
                        )
                    )
                )
                .border(2.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = TukiIcons.Add,
                contentDescription = stringResource(R.string.tab_add),
                tint = scheme.onPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
