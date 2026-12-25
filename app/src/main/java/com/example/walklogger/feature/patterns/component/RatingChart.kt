package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.RatingPoint
import com.example.walklogger.core.model.RatingTrend
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.needsYear
import com.example.walklogger.core.ui.component.dayMonthPattern
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private val PlotHeight = 140.dp
private val DotRadius = 4.dp
private val LineWidth = 2.dp
private val LineEdgeWidth = 1.dp
private val GridWidth = 1.dp
private val GridRatings = listOf(7, 4, 1)

/**
 * Every rated walk as a dot in its rating's colour, with a line through the weekly averages. While
 * [isFiltered], the walks the filter leaves out are the pale [otherRatings].
 */
@Composable
internal fun RatingChart(
    trend: RatingTrend,
    otherRatings: List<RatingPoint>,
    isFiltered: Boolean,
    modifier: Modifier = Modifier,
) {
    val hasLine = trend.weeklyAverages.size > 1
    PatternsCard(
        title = stringResource(R.string.patterns_rating_chart),
        description = stringResource(
            when {
                trend.walks.isEmpty() && isFiltered ->
                    R.string.patterns_rating_chart_filtered_empty

                trend.walks.isEmpty() -> R.string.patterns_rating_chart_empty

                isFiltered && hasLine -> R.string.patterns_rating_chart_filtered

                isFiltered -> R.string.patterns_rating_chart_filtered_no_line

                hasLine -> R.string.patterns_rating_chart_description

                else -> R.string.patterns_rating_chart_description_no_line
            },
        ),
        modifier = modifier,
    ) {
        if (trend.walks.isNotEmpty()) {
            Plot(
                trend = trend,
                otherRatings = otherRatings,
                hasLine = hasLine,
                modifier = Modifier.padding(top = AppSpacing.lg),
            )
            DateAxis(
                firstDay = trend.firstDay,
                lastDay = trend.lastDay,
                modifier = Modifier.padding(top = AppSpacing.xs),
            )
        }
    }
}

@Composable
private fun Plot(
    trend: RatingTrend,
    otherRatings: List<RatingPoint>,
    hasLine: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.bodySmall.copy(color = colors.contentMuted)
    val description = stringResource(
        R.string.patterns_rating_chart_summary,
        trend.walks.size,
        trend.walks.map { it.rating }.average(),
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(PlotHeight)
            .semantics { contentDescription = description },
    ) {
        val labels = GridRatings.associateWith { textMeasurer.measure(it.toString(), labelStyle) }
        val inset = maxOf(DotRadius.toPx(), labels.values.maxOf { it.size.height } / 2f)
        val plotLeft = labels.values.maxOf { it.size.width } + AppSpacing.sm.toPx()
        val ratings = Walk.RATING_RANGE

        fun yOf(rating: Float): Float {
            val share = (rating - ratings.first) / (ratings.last - ratings.first)
            return size.height - inset - share * (size.height - 2 * inset)
        }

        fun offsetOf(point: RatingPoint): Offset {
            val start = plotLeft + DotRadius.toPx()
            val end = size.width - DotRadius.toPx()
            return Offset(start + point.position * (end - start), yOf(point.rating))
        }

        labels.forEach { (rating, label) ->
            val y = yOf(rating.toFloat())
            drawText(label, topLeft = Offset(0f, y - label.size.height / 2f))
            drawLine(
                color = colors.outline,
                start = Offset(plotLeft, y),
                end = Offset(size.width, y),
                strokeWidth = GridWidth.toPx(),
            )
        }
        otherRatings.forEach {
            drawCircle(
                color = colors.outlineStrong,
                radius = DotRadius.toPx(),
                center = offsetOf(it),
            )
        }
        trend.walks.forEach { walk ->
            drawCircle(
                color = colors.ratingTints[walk.rating.roundToInt() - 1],
                radius = DotRadius.toPx(),
                center = offsetOf(walk),
            )
        }
        if (hasLine) {
            val line = Path().apply {
                trend.weeklyAverages.map(::offsetOf).forEachIndexed { index, (x, y) ->
                    if (index == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            fun drawLine(color: Color, width: Dp) = drawPath(
                path = line,
                color = color,
                style = Stroke(
                    width = width.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
            // The edge separates the line from dots of a similar brightness, as in the dark theme.
            drawLine(color = colors.card, width = LineWidth + LineEdgeWidth * 2)
            drawLine(color = colors.content, width = LineWidth)
        }
    }
}

@Composable
private fun DateAxis(firstDay: LocalDate, lastDay: LocalDate, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val pattern = dayMonthPattern(showsYear = firstDay.needsYear(lastDay))
    val formatter = remember(locale, pattern) { DateTimeFormatter.ofPattern(pattern, locale) }
    val middleDay = firstDay.plusDays(ChronoUnit.DAYS.between(firstDay, lastDay) / 2)
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf(firstDay, middleDay, lastDay).distinct().forEach { day ->
            Text(
                text = day.format(formatter),
                style = MaterialTheme.typography.bodySmall,
                color = AppTheme.colors.contentMuted,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun RatingChartPreview() {
    WalkLoggerTheme {
        Column(modifier = Modifier.padding(AppSpacing.lg)) {
            listOf(PatternsPreviewData.uiState, PatternsPreviewData.filteredUiState).forEach {
                val overview = checkNotNull(it.overview)
                RatingChart(
                    trend = overview.ratingTrend,
                    otherRatings = overview.otherRatings,
                    isFiltered = it.filter.criteria.isNotEmpty(),
                )
            }
        }
    }
}
