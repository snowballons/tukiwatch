package com.snowballons.tukiwatch.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.ui.res.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

data class OnboardingSlide(
    val title: StringResource,
    val description: StringResource,
    val badge: StringResource,
    val glyph: String,
)

private val SLIDES = listOf(
    OnboardingSlide(
        title = Res.string.onboarding_title_1,
        description = Res.string.onboarding_desc_1,
        badge = Res.string.onboarding_badge_1,
        glyph = "📺",
    ),
    OnboardingSlide(
        title = Res.string.onboarding_title_2,
        description = Res.string.onboarding_desc_2,
        badge = Res.string.onboarding_badge_2,
        glyph = "⚡",
    ),
    OnboardingSlide(
        title = Res.string.onboarding_title_3,
        description = Res.string.onboarding_desc_3,
        badge = Res.string.onboarding_badge_3,
        glyph = "🎧",
    ),
    OnboardingSlide(
        title = Res.string.onboarding_title_4,
        description = Res.string.onboarding_desc_4,
        badge = Res.string.onboarding_badge_4,
        glyph = "🔒",
    ),
)

/**
 * Welcome tour.
 *
 * Four pages in a horizontal pager: swiping is the primary way through, the
 * button and the indicators are just shortcuts for people who would rather tap.
 * Each page scrolls vertically on its own so large fonts and short screens
 * cannot clip the copy.
 */
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { SLIDES.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == SLIDES.lastIndex

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Onboarding sits outside the main Scaffold, so it must apply
                // safe-drawing insets itself once the activity is edge-to-edge.
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar. The slot keeps its height on the last page so the pager
            // below does not jump when Skip disappears.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!isLast) {
                    TextButton(onClick = onComplete) {
                        Text(
                            text = stringResource(Res.string.onboarding_skip),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                // A page can be peeked at from either side without blanking.
                beyondViewportPageCount = 1,
            ) { page ->
                OnboardingPage(SLIDES[page])
            }

            PageIndicator(
                pageCount = SLIDES.size,
                currentPage = pagerState.currentPage,
                onSelect = { index -> scope.launch { pagerState.animateScrollToPage(index) } },
            )

            Button(
                onClick = {
                    if (isLast) {
                        onComplete()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    text = if (isLast) stringResource(Res.string.onboarding_get_started)
                    else stringResource(Res.string.onboarding_continue),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** One page of the tour: tinted glyph, badge, headline and body copy. */
@Composable
private fun OnboardingPage(
    slide: OnboardingSlide,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = slide.glyph,
                style = MaterialTheme.typography.displayLarge,
            )
        }

        Spacer(Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(slide.badge),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(slide.title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(slide.description),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Pill row: the selected indicator widens; any indicator can be tapped. */
@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(top = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 8.dp,
                animationSpec = tween(250),
                label = "indicator_dot_width",
            )
            val goToPage = stringResource(Res.string.onboarding_go_to_page, index + 1)
            val pageDescription = stringResource(
                Res.string.onboarding_page_of,
                index + 1,
                pageCount,
            )
            // The dot stays small, but the touch target around it is 24dp so a
            // jump to a page never needs pixel-perfect aim.
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 24.dp)
                    .clickable(
                        onClickLabel = goToPage,
                        onClick = { onSelect(index) },
                    )
                    .semantics {
                        contentDescription = pageDescription
                        selected = isSelected
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(width)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                        )
                )
            }
        }
    }
}
