package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import com.example.walklogger.R
import com.example.walklogger.core.model.AspectRating
import com.example.walklogger.core.model.OptionalRating
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.core.model.WalkStats
import com.example.walklogger.core.ui.component.ShareBar
import com.example.walklogger.core.ui.component.labelRes
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.StatsComparison
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData
import kotlin.math.abs

/** The average of each rated aspect. Changes have no colour, since more reactivity isn't better, for example. */
@Composable
internal fun MoodCard(
    stats: WalkStats,
    comparison: StatsComparison?,
    period: WalkPeriod,
    modifier: Modifier = Modifier,
) {
    val ratings = stats.optionalRatings
    val ratingsToCompare = when (comparison) {
        is StatsComparison.PreviousPeriod -> comparison.stats.optionalRatings
        is StatsComparison.AllInPeriod -> comparison.stats.optionalRatings
        null -> emptyMap()
    }
    val periodDays = period.days
    PatternsCard(
        title = stringResource(R.string.walk_form_mood_focus),
        description = when {
            ratings.isEmpty() -> stringResource(R.string.patterns_mood_empty)

            comparison is StatsComparison.AllInPeriod ->
                stringResource(R.string.patterns_mood_filtered)

            periodDays != null && ratings.keys.any { it in ratingsToCompare } ->
                pluralStringResource(
                    R.plurals.patterns_mood_vs_previous,
                    periodDays.toInt(),
                    periodDays,
                )

            else -> stringResource(R.string.patterns_mood_description)
        },
        modifier = modifier,
    ) {
        if (ratings.isNotEmpty()) {
            val labelWidth = widestText(
                ratings.keys.map { stringResource(it.labelRes) },
                MaterialTheme.typography.titleSmall,
            )
            val changes = ratings.mapValues { (aspect, rating) ->
                ratingsToCompare[aspect]?.let { shownRatingChange(rating.average, it.average) }
            }
            val changeWidth = widestText(
                changes.values.filterNotNull().map { changeLabel(it) },
                MaterialTheme.typography.bodySmall,
            )
            Column(
                modifier = Modifier.padding(top = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                ratings.forEach { (aspect, rating) ->
                    AspectRow(
                        aspect = aspect,
                        rating = rating,
                        walkCount = stats.walkCount,
                        change = changes[aspect],
                        labelWidth = labelWidth,
                        changeWidth = changeWidth,
                    )
                }
            }
        }
    }
}

/** A column as wide as its longest text lines the bars up without breaking a word, whatever the text size. */
@Composable
private fun widestText(texts: List<String>, style: TextStyle): Dp {
    val textMeasurer = rememberTextMeasurer()
    val width = texts.maxOfOrNull { textMeasurer.measure(it, style).size.width } ?: 0
    return with(LocalDensity.current) { width.toDp() }
}

@Composable
private fun AspectRow(
    aspect: OptionalRating,
    rating: AspectRating,
    walkCount: Int,
    change: Double?,
    labelWidth: Dp,
    changeWidth: Dp,
) {
    val range = Walk.RATING_RANGE
    val share = (rating.average.toFloat() - range.first) / (range.last - range.first)
    val rowModifier = Modifier.semantics(mergeDescendants = true) {}
    if (isLargeText()) {
        Column(modifier = rowModifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            AspectLabel(aspect, rating.walkCount, walkCount)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                AverageLabel(rating.average)
                change?.let { ChangeLabel(it) }
            }
            ShareBar(share = share)
        }
    } else {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            AspectLabel(aspect, rating.walkCount, walkCount, Modifier.width(labelWidth))
            ShareBar(share = share, modifier = Modifier.weight(1f))
            AverageLabel(rating.average)
            Box(modifier = Modifier.width(changeWidth), contentAlignment = Alignment.CenterEnd) {
                change?.let { ChangeLabel(it) }
            }
        }
    }
}

/** The aspect over "29 of 39", since an average of only a few walks says less. */
@Composable
private fun AspectLabel(
    aspect: OptionalRating,
    ratedCount: Int,
    walkCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(aspect.labelRes),
            style = MaterialTheme.typography.titleSmall,
            color = AppTheme.colors.content,
        )
        Text(
            text = stringResource(R.string.patterns_count_of, ratedCount, walkCount),
            style = MaterialTheme.typography.bodySmall,
            color = AppTheme.colors.contentMuted,
        )
    }
}

@Composable
private fun AverageLabel(average: Double) {
    Text(
        text = ratingLabel(average),
        style = MaterialTheme.typography.titleSmall,
        color = AppTheme.colors.content,
    )
}

/** The arrow is put into words for TalkBack. */
@Composable
private fun ChangeLabel(change: Double) {
    val amount = ratingLabel(abs(change))
    val description = when {
        change > 0 -> stringResource(R.string.patterns_change_up_description, amount)
        change < 0 -> stringResource(R.string.patterns_change_down_description, amount)
        else -> stringResource(R.string.patterns_change_none_description)
    }
    Text(
        text = changeLabel(change),
        style = MaterialTheme.typography.bodySmall,
        color = AppTheme.colors.contentMuted,
        modifier = Modifier.semantics { contentDescription = description },
    )
}

/** "↑ 0.4" */
@Composable
private fun changeLabel(change: Double): String = stringResource(
    when {
        change > 0 -> R.string.patterns_change_up
        change < 0 -> R.string.patterns_change_down
        else -> R.string.patterns_change_none
    },
    ratingLabel(abs(change)),
)

@PreviewLightDark
@Composable
private fun MoodCardPreview() {
    WalkLoggerTheme {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            listOf(PatternsPreviewData.uiState, PatternsPreviewData.filteredUiState).forEach {
                val overview = checkNotNull(it.overview)
                MoodCard(
                    stats = overview.stats,
                    comparison = overview.comparison,
                    period = it.filter.period,
                )
            }
        }
    }
}
