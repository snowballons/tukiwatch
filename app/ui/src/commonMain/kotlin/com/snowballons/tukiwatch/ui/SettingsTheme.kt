package com.snowballons.tukiwatch.ui

import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.ui.theme.LocalTukiPalette
import com.snowballons.tukiwatch.ui.theme.ThemeOption
import com.snowballons.tukiwatch.ui.theme.TukiShapes
import com.snowballons.tukiwatch.ui.theme.TukiThemes

@Composable
internal fun ThemeSwatch(
    swatch: ThemeOption?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTukiPalette.current
    val chipBackground = swatch?.palette?.background ?: palette.surface
    val chipBorder = swatch?.palette?.outline ?: palette.outline
    val dots = swatch?.palette?.let { listOf(it.primary, it.live, it.onBackground) }
        ?: listOf(palette.primary, palette.onBackground, palette.onSurfaceVariant)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(chipBackground)
            .border(1.dp, chipBorder, RoundedCornerShape(6.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        dots.forEach { dot ->
            Box(
                Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(dot),
            )
        }
    }
}

@Composable
internal fun ThemeDropdown(
    currentThemeId: String,
    onThemeChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val palette = LocalTukiPalette.current
    val currentTheme = TukiThemes.find { it.key == currentThemeId }
    val followSystem = stringResource(Res.string.settings_follow_system)
    val currentLabel = if (currentThemeId == "system") followSystem else (currentTheme?.label ?: followSystem)
    val currentSubtitle = if (currentThemeId == "system") stringResource(Res.string.settings_matches_device)
    else if (currentTheme?.dark == true) stringResource(Res.string.common_dark)
    else stringResource(Res.string.common_light)

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ThemeSwatch(swatch = currentTheme)

            Column(Modifier.weight(1f)) {
                Text(
                    text = currentLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = currentSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = if (expanded) "▲" else "▼",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(palette.surfaceRaised)
                .border(1.dp, palette.outline.copy(alpha = 0.5f), TukiShapes.medium),
        ) {
            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = followSystem,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (currentThemeId == "system") FontWeight.Bold else FontWeight.Medium,
                            color = if (currentThemeId == "system") palette.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.settings_matches_device),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                leadingIcon = {
                    ThemeSwatch(swatch = null)
                },
                trailingIcon = if (currentThemeId == "system") {
                    {
                        Text(
                            text = "✓",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary,
                        )
                    }
                } else null,
                onClick = {
                    onThemeChange("system")
                    expanded = false
                },
            )

            TukiThemes.forEach { theme ->
                val isSelected = currentThemeId == theme.key
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) palette.primary else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (theme.dark) stringResource(Res.string.common_dark)
                                else stringResource(Res.string.common_light),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    leadingIcon = {
                        ThemeSwatch(swatch = theme)
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Text(
                                text = "✓",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary,
                            )
                        }
                    } else null,
                    onClick = {
                        onThemeChange(theme.key)
                        expanded = false
                    },
                )
            }
        }
    }
}
