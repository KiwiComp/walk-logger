package com.example.walklogger.feature.patterns.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.RatingGroup
import com.example.walklogger.core.model.RatingGroups
import com.example.walklogger.core.model.TimeOfDay
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkLength
import com.example.walklogger.core.ui.component.RatingFace
import com.example.walklogger.core.ui.component.SectionLabel
import com.example.walklogger.core.ui.component.ShareBar
import com.example.walklogger.core.ui.component.labelRes
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val FaceSize = 20.dp

private val HourFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH")

private data class GroupRowContent(
    val label: String,
    val hours: String?,
    val walkCount: Int,
    val averageRating: Double,
)

@Composable
internal fun BetterWalksCard(groups: RatingGroups, modifier: Modifier = Modifier) {
    val sections = groups.sections()
    PatternsCard(
        title = stringResource(R.string.patterns_better_walks),
        description = stringResource(
            if (sections.isEmpty()) {
                R.string.patterns_better_walks_empty
            } else {
                R.string.patterns_better_walks_description
            },
        ),
        modifier = modifier,
    ) {
        sections.forEach { (title, rows) ->
            Column(
                modifier = Modifier.padding(top = AppSpacing.xxxl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                SectionLabel(
                    text = title,
                    color = AppTheme.colors.contentMuted,
                    modifier = Modifier.semantics { heading() },
                )
                rows.forEach { GroupRow(it) }
            }
        }
    }
}

/** The comparisons there are enough walks for, under their headings. */
@Composable
private fun RatingGroups.sections(): List<Pair<String, List<GroupRowContent>>> = listOf(
    stringResource(R.string.new_walk_equipment) to equipment.toRows { it.labelRes },
    stringResource(R.string.patterns_filter_time_of_day) to
        timeOfDay.toRows(hours = { it.hours() }) { it.labelRes },
    stringResource(R.string.log_past_walk_weather) to precipitation.toRows { it.labelRes },
    stringResource(R.string.patterns_walk_length) to length.toRows { it.labelRes },
).filter { (_, groups) -> groups.isNotEmpty() }

@Composable
private fun <T> List<RatingGroup<T>>.toRows(
    hours: (T) -> String? = { null },
    labelRes: (T) -> Int,
): List<GroupRowContent> = map {
    GroupRowContent(
        label = stringResource(labelRes(it.value)),
        hours = hours(it.value),
        walkCount = it.walkCount,
        averageRating = it.averageRating,
    )
}

private fun TimeOfDay.hours() = "${HourFormatter.format(from)}–${HourFormatter.format(until)}"

@Composable
private fun GroupRow(group: GroupRowContent) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            GroupLabel(group, Modifier.weight(1f))
            RatingFace(rating = group.averageRating.roundToInt(), size = FaceSize)
            Text(
                text = stringResource(R.string.patterns_rating_value, group.averageRating),
                style = MaterialTheme.typography.titleSmall,
                color = AppTheme.colors.content,
            )
        }
        ShareBar(share = group.averageRating.toFloat() / Walk.RATING_RANGE.last)
    }
}

@Composable
private fun GroupLabel(group: GroupRowContent, modifier: Modifier = Modifier) {
    val count = pluralStringResource(R.plurals.walk_count, group.walkCount, group.walkCount)
    val detailStyle = MaterialTheme.typography.bodySmall.toSpanStyle()
        .copy(color = AppTheme.colors.contentMuted)
    Text(
        text = buildAnnotatedString {
            append(group.label)
            withStyle(detailStyle) {
                listOfNotNull(group.hours, count).forEach { append(" · $it") }
            }
        },
        style = MaterialTheme.typography.titleSmall,
        color = AppTheme.colors.content,
        modifier = modifier,
    )
}

private val WalkLength.labelRes: Int
    @StringRes get() = when (this) {
        WalkLength.UNDER_30_MINUTES -> R.string.walk_length_under_30_minutes
        WalkLength.UP_TO_AN_HOUR -> R.string.walk_length_up_to_an_hour
        WalkLength.OVER_AN_HOUR -> R.string.walk_length_over_an_hour
    }

@PreviewLightDark
@Composable
private fun BetterWalksCardPreview() {
    val overview = checkNotNull(PatternsPreviewData.uiState.overview)
    WalkLoggerTheme { BetterWalksCard(groups = checkNotNull(overview.ratingGroups)) }
}
