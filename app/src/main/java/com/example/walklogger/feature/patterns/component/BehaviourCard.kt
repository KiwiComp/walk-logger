package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.BehaviourIssue
import com.example.walklogger.core.model.BehaviourShare
import com.example.walklogger.core.ui.component.ShareBar
import com.example.walklogger.core.ui.component.label
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData
import kotlin.math.roundToInt

private const val PERCENT = 100
private val ChevronSize = 20.dp

/**
 * How often each behaviour was noted on the [walkCount] walks. With a filter in use ([isFiltered]) each row
 * is also held against every walk in the period.
 */
@Composable
internal fun BehaviourCard(
    behaviours: List<BehaviourShare>,
    walkCount: Int,
    isFiltered: Boolean,
    onBehaviourClick: (BehaviourIssue) -> Unit,
    modifier: Modifier = Modifier,
) {
    PatternsCard(
        title = stringResource(R.string.patterns_behaviour),
        description = when {
            behaviours.isEmpty() -> stringResource(R.string.patterns_behaviour_empty)

            isFiltered -> pluralStringResource(
                R.plurals.patterns_behaviour_filtered,
                walkCount,
                walkCount,
            )

            else -> stringResource(R.string.patterns_behaviour_description)
        },
        modifier = modifier,
    ) {
        if (behaviours.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = AppSpacing.sm)) {
                behaviours.forEach { behaviour ->
                    BehaviourRow(
                        behaviour = behaviour,
                        walkCount = walkCount,
                        isFiltered = isFiltered,
                        onClick = { onBehaviourClick(behaviour.issue) },
                    )
                }
            }
        }
    }
}

/** A behaviour not noted on any of the walks has none to open, so its row can't be tapped. */
@Composable
private fun BehaviourRow(
    behaviour: BehaviourShare,
    walkCount: Int,
    isFiltered: Boolean,
    onClick: () -> Unit,
) {
    val hasWalks = behaviour.walkCount > 0
    val isLargeText = isLargeText()
    Column(
        modifier = Modifier
            .clickable(enabled = hasWalks, onClick = onClick)
            .padding(vertical = AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        if (isLargeText) IssueLabel(behaviour.issue)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLargeText) {
                ShareLabel(behaviour, walkCount, isFiltered, Modifier.weight(1f))
            } else {
                IssueLabel(
                    behaviour.issue,
                    Modifier.weight(1f).padding(end = AppSpacing.sm),
                )
                ShareLabel(behaviour, walkCount, isFiltered)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AppTheme.colors.contentMuted,
                modifier = Modifier
                    .padding(start = AppSpacing.xs)
                    .size(ChevronSize)
                    .alpha(if (hasWalks) 1f else 0f),
            )
        }
        ShareBar(
            share = behaviour.share.takeIf { hasWalks },
            color = AppTheme.colors.selection,
            marker = behaviour.shareOfAll.takeIf { isFiltered },
        )
    }
}

@Composable
private fun IssueLabel(issue: BehaviourIssue, modifier: Modifier = Modifier) {
    Text(
        text = issue.label(),
        style = MaterialTheme.typography.titleSmall,
        color = AppTheme.colors.content,
        modifier = modifier,
    )
}

/** "39% · 16", or "43% · 3 of 7 · all 13%" with a filter in use. */
@Composable
private fun ShareLabel(
    behaviour: BehaviourShare,
    walkCount: Int,
    isFiltered: Boolean,
    modifier: Modifier = Modifier,
) {
    val share = percentLabel(behaviour.share)
    val details = if (isFiltered) {
        listOf(
            stringResource(R.string.patterns_count_of, behaviour.walkCount, walkCount),
            stringResource(R.string.patterns_stat_all, percentLabel(behaviour.shareOfAll)),
        )
    } else {
        listOf(behaviour.walkCount.toString())
    }
    val walksLabel =
        pluralStringResource(R.plurals.walk_count, behaviour.walkCount, behaviour.walkCount)
    val description = (if (isFiltered) details else listOf(walksLabel))
        .joinToString(prefix = "$share, ")
    val detailStyle = MaterialTheme.typography.bodySmall.toSpanStyle()
        .copy(color = AppTheme.colors.contentMuted)
    Text(
        text = buildAnnotatedString {
            append(share)
            withStyle(detailStyle) {
                details.forEach { append(" · $it") }
            }
        },
        style = MaterialTheme.typography.titleSmall,
        color = AppTheme.colors.content,
        modifier = modifier.semantics { contentDescription = description },
    )
}

@Composable
private fun percentLabel(share: Float): String =
    stringResource(R.string.patterns_percent, (share * PERCENT).roundToInt())

@PreviewLightDark
@Composable
private fun BehaviourCardPreview() {
    WalkLoggerTheme {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            listOf(PatternsPreviewData.uiState, PatternsPreviewData.filteredUiState).forEach {
                BehaviourCard(
                    behaviours = checkNotNull(it.overview).behaviours,
                    walkCount = it.overview.stats.walkCount,
                    isFiltered = it.filter.criteria.isNotEmpty(),
                    onBehaviourClick = {},
                )
            }
        }
    }
}
