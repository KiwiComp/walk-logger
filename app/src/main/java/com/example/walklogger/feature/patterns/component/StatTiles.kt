package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.WalkStats
import com.example.walklogger.core.ui.component.RatingFace
import com.example.walklogger.core.ui.component.formatDuration
import com.example.walklogger.core.ui.theme.AppRadius
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.StatsComparison
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.DurationUnit

private val FaceSize = 20.dp

/** Just wide enough for the longest time, "99 h 59 min", on one line on a 360dp screen. */
private const val TIME_WEIGHT = 1.25f

private const val TENTHS = 10

private val WholeHoursFrom = 100.hours

/** The walks in three numbers, held against [comparison]. */
@Composable
internal fun StatTiles(
    stats: WalkStats,
    comparison: StatsComparison?,
    modifier: Modifier = Modifier,
) {
    if (isLargeText()) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            WalksTile(stats, comparison, Modifier.fillMaxWidth())
            TimeTile(stats, comparison, Modifier.fillMaxWidth())
            RatingTile(stats, comparison, Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            WalksTile(stats, comparison, Modifier.weight(1f).fillMaxHeight())
            TimeTile(stats, comparison, Modifier.weight(TIME_WEIGHT).fillMaxHeight())
            RatingTile(stats, comparison, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun WalksTile(
    stats: WalkStats,
    comparison: StatsComparison?,
    modifier: Modifier = Modifier,
) {
    StatTile(
        label = stringResource(R.string.patterns_stat_walks),
        value = stats.walkCount.toString(),
        caption = when (comparison) {
            is StatsComparison.PreviousPeriod -> {
                val change = stats.walkCount - comparison.stats.walkCount
                changeLabel(direction = change, amount = abs(change).toString())
            }

            is StatsComparison.AllInPeriod ->
                stringResource(R.string.patterns_stat_of_all, comparison.stats.walkCount)

            null -> null
        },
        modifier = modifier,
    )
}

@Composable
private fun TimeTile(
    stats: WalkStats,
    comparison: StatsComparison?,
    modifier: Modifier = Modifier,
) {
    StatTile(
        label = stringResource(R.string.patterns_stat_time),
        value = totalDurationLabel(stats.totalDuration),
        caption = if (comparison is StatsComparison.AllInPeriod) {
            stringResource(
                R.string.patterns_stat_all,
                totalDurationLabel(comparison.stats.totalDuration),
            )
        } else {
            stringResource(
                R.string.patterns_stat_average_duration,
                formatDuration(stats.averageDuration),
            )
        },
        modifier = modifier,
    )
}

@Composable
private fun RatingTile(
    stats: WalkStats,
    comparison: StatsComparison?,
    modifier: Modifier = Modifier,
) {
    StatTile(
        label = stringResource(R.string.patterns_stat_rating),
        value = stats.averageRating?.let { ratingLabel(it) }
            ?: stringResource(R.string.patterns_stat_no_rating),
        caption = when (comparison) {
            is StatsComparison.PreviousPeriod ->
                ratingChangeLabel(stats.averageRating, comparison.stats.averageRating)

            is StatsComparison.AllInPeriod -> comparison.stats.averageRating?.let {
                stringResource(R.string.patterns_stat_all, ratingLabel(it))
            }

            null -> null
        },
        face = stats.averageRating?.roundToInt(),
        modifier = modifier,
    )
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    caption: String?,
    modifier: Modifier = Modifier,
    face: Int? = null,
) {
    val shape = RoundedCornerShape(AppRadius.lg)
    Column(
        modifier = modifier
            .background(AppTheme.colors.card, shape)
            .border(1.dp, AppTheme.colors.outline, shape)
            .padding(AppSpacing.md)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = AppTheme.colors.contentSecondary,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            face?.let { RatingFace(rating = it, size = FaceSize) }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = AppTheme.colors.content,
            )
        }
        if (caption != null) {
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = AppTheme.colors.contentMuted,
            )
        }
    }
}

/** Whole hours once the minutes stop mattering, which keeps the total short however many walks there are. */
@Composable
private fun totalDurationLabel(duration: Duration): String = if (duration >= WholeHoursFrom) {
    stringResource(
        R.string.patterns_stat_hours,
        duration.toDouble(DurationUnit.HOURS).roundToInt(),
    )
} else {
    formatDuration(duration)
}

/** Compares the values as they are shown, so the change never disagrees with the two numbers. */
@Composable
private fun ratingChangeLabel(rating: Double?, previous: Double?): String? {
    if (rating == null || previous == null) return null
    val change = (rating * TENTHS).roundToInt() - (previous * TENTHS).roundToInt()
    return changeLabel(direction = change, amount = ratingLabel(abs(change).toDouble() / TENTHS))
}

@Composable
private fun changeLabel(direction: Int, amount: String): String = when {
    direction > 0 -> stringResource(R.string.patterns_stat_up, amount)
    direction < 0 -> stringResource(R.string.patterns_stat_down, amount)
    else -> stringResource(R.string.patterns_stat_unchanged)
}

@Composable
private fun ratingLabel(rating: Double): String =
    stringResource(R.string.patterns_rating_value, rating)

@PreviewLightDark
@Composable
private fun StatTilesPreview() {
    val overview = checkNotNull(PatternsPreviewData.uiState.overview)
    WalkLoggerTheme {
        StatTiles(
            stats = overview.stats,
            comparison = overview.comparison,
            modifier = Modifier
                .background(AppTheme.colors.background)
                .padding(AppSpacing.lg),
        )
    }
}
