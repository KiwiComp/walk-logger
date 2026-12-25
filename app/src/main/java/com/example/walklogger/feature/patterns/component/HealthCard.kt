package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.ConcernCount
import com.example.walklogger.core.model.HealthSummary
import com.example.walklogger.core.model.MedicalConcern
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.model.needsYear
import com.example.walklogger.core.ui.component.StatusTag
import com.example.walklogger.core.ui.component.StatusTagTone
import com.example.walklogger.core.ui.component.dayMonthPattern
import com.example.walklogger.core.ui.component.label
import com.example.walklogger.core.ui.component.labelRes
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val ChevronSize = 20.dp

/**
 * The concerns noted on the walks, each opening its walks, and how often and how the stool was.
 * While [isFiltered] the average per day is left out: it would only cover the matching walks, not the whole day.
 */
@Composable
internal fun HealthCard(
    health: HealthSummary,
    isFiltered: Boolean,
    today: LocalDate,
    onConcernClick: (MedicalConcern) -> Unit,
    modifier: Modifier = Modifier,
) {
    PatternsCard(
        title = stringResource(R.string.patterns_health),
        description = if (health.concerns.isEmpty()) {
            stringResource(R.string.patterns_health_empty)
        } else {
            null
        },
        modifier = modifier,
    ) {
        if (health.concerns.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = AppSpacing.sm)) {
                health.concerns.forEach {
                    ConcernRow(count = it, today = today, onClick = { onConcernClick(it.concern) })
                }
            }
        }
        val stoolLabel = when {
            health.averageStoolsPerDay == null ->
                stringResource(R.string.patterns_health_stool_empty)

            !isFiltered ->
                stringResource(R.string.patterns_health_stool, health.averageStoolsPerDay)

            health.stoolTextures.isNotEmpty() -> stringResource(R.string.stool_texture)

            else -> null
        }
        if (stoolLabel != null) {
            HorizontalDivider(
                color = AppTheme.colors.outline,
                modifier = Modifier.padding(vertical = AppSpacing.md),
            )
            StoolSection(label = stoolLabel, textures = health.stoolTextures)
        }
    }
}

@Composable
private fun ConcernRow(count: ConcernCount, today: LocalDate, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            StatusTag(text = count.concern.label(), tone = StatusTagTone.Warning)
            Text(
                text = countLabel(count, today),
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.colors.contentSecondary,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AppTheme.colors.contentMuted,
            modifier = Modifier.padding(start = AppSpacing.xs).size(ChevronSize),
        )
    }
}

/** "2 walks · last 4 Dec", or "1 walk · 28 Nov". The year is only there once the date could be mistaken. */
@Composable
private fun countLabel(count: ConcernCount, today: LocalDate): String {
    val pattern = dayMonthPattern(showsYear = count.lastDate.needsYear(today))
    val locale = LocalConfiguration.current.locales[0]
    val date = count.lastDate.format(DateTimeFormatter.ofPattern(pattern, locale))
    val walks = pluralStringResource(R.plurals.walk_count, count.walkCount, count.walkCount)
    val last = if (count.walkCount ==
        1
    ) {
        date
    } else {
        stringResource(R.string.patterns_health_last, date)
    }
    return "$walks · $last"
}

@Composable
private fun StoolSection(label: String, textures: Map<StoolTexture, Int>) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = AppTheme.colors.contentSecondary,
        )
        if (textures.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                textures.forEach { (texture, count) -> TextureTag(texture, count) }
            }
        }
    }
}

@Composable
private fun TextureTag(texture: StoolTexture, count: Int) {
    Text(
        text = stringResource(
            R.string.patterns_health_texture,
            stringResource(texture.labelRes),
            count,
        ),
        style = MaterialTheme.typography.titleSmall,
        color = AppTheme.colors.content,
        modifier = Modifier
            .background(AppTheme.colors.chip, CircleShape)
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
    )
}

@PreviewLightDark
@Composable
private fun HealthCardPreview() {
    WalkLoggerTheme {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            listOf(PatternsPreviewData.uiState, PatternsPreviewData.filteredUiState).forEach {
                val overview = checkNotNull(it.overview)
                HealthCard(
                    health = overview.health,
                    isFiltered = it.filter.criteria.isNotEmpty(),
                    today = overview.ratingTrend.lastDay,
                    onConcernClick = {},
                )
            }
        }
    }
}
