package com.snowballons.tukiwatch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snowballons.tukiwatch.ui.res.*
import org.jetbrains.compose.resources.stringResource

@Composable
private fun LegalPage(
    title: String,
    sections: List<Pair<String, String>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = TukiIcons.ArrowBack,
                    contentDescription = stringResource(Res.string.common_back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(Res.string.legal_last_updated),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            sections.forEach { (heading, body) ->
                Text(
                    heading,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPage(
        title = stringResource(Res.string.legal_privacy_title),
        sections = listOf(
            stringResource(Res.string.privacy_heading_1) to stringResource(Res.string.privacy_body_1),
            stringResource(Res.string.privacy_heading_2) to stringResource(Res.string.privacy_body_2),
            stringResource(Res.string.privacy_heading_3) to stringResource(Res.string.privacy_body_3),
            stringResource(Res.string.privacy_heading_4) to stringResource(Res.string.privacy_body_4),
        ),
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun TermsOfServiceScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPage(
        title = stringResource(Res.string.legal_terms_title),
        sections = listOf(
            stringResource(Res.string.terms_heading_1) to stringResource(Res.string.terms_body_1),
            stringResource(Res.string.terms_heading_2) to stringResource(Res.string.terms_body_2),
            stringResource(Res.string.terms_heading_3) to stringResource(Res.string.terms_body_3),
            stringResource(Res.string.terms_heading_4) to stringResource(Res.string.terms_body_4),
        ),
        onBack = onBack,
        modifier = modifier,
    )
}
