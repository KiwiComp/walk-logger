package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.WalkPeriod
import com.example.walklogger.core.ui.component.SegmentedToggle
import com.example.walklogger.core.ui.component.SegmentedToggleSize
import com.example.walklogger.core.ui.theme.AppRadius
import com.example.walklogger.core.ui.theme.AppSize
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

private val FilterIconSize = 18.dp
private val BadgeSize = 20.dp
private val BadgePadding = 2.dp

/** The period to look at, beside the button for every other filter. */
@Composable
internal fun PatternsToolbar(
    period: WalkPeriod,
    filterCount: Int,
    onPeriodSelect: (WalkPeriod) -> Unit,
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isLargeText()) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            PeriodToggle(period = period, onPeriodSelect = onPeriodSelect)
            FilterButton(count = filterCount, onClick = onOpenFilters)
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            PeriodToggle(
                period = period,
                onPeriodSelect = onPeriodSelect,
                modifier = Modifier.weight(1f),
            )
            FilterButton(count = filterCount, onClick = onOpenFilters)
        }
    }
}

@Composable
private fun PeriodToggle(
    period: WalkPeriod,
    onPeriodSelect: (WalkPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedToggle(
        options = WalkPeriod.entries,
        selected = period,
        onSelect = onPeriodSelect,
        label = { it.label() },
        modifier = modifier,
        size = SegmentedToggleSize.Compact,
    )
}

@Composable
private fun FilterButton(count: Int, onClick: () -> Unit) {
    val shape = RoundedCornerShape(AppRadius.md)
    Row(
        modifier = Modifier
            .height(AppSize.chipHeight)
            .clip(shape)
            .background(AppTheme.colors.card)
            .border(1.dp, AppTheme.colors.outline, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_filter),
            contentDescription = null,
            tint = AppTheme.colors.content,
            modifier = Modifier.size(FilterIconSize),
        )
        Text(
            text = stringResource(R.string.patterns_filter),
            style = MaterialTheme.typography.titleSmall,
            color = AppTheme.colors.content,
        )
        if (count > 0) CountBadge(count)
    }
}

@Composable
private fun CountBadge(count: Int) {
    val description = stringResource(R.string.patterns_filter_count, count)
    Text(
        text = count.toString(),
        style = MaterialTheme.typography.bodySmall,
        color = AppTheme.colors.onAction,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .background(AppTheme.colors.action, CircleShape)
            .widthIn(min = BadgeSize)
            .padding(horizontal = AppSpacing.xs, vertical = BadgePadding)
            .semantics { contentDescription = description },
    )
}

@Composable
internal fun WalkPeriod.label(): String = stringResource(
    when (this) {
        WalkPeriod.LAST_7_DAYS -> R.string.patterns_period_7_days
        WalkPeriod.LAST_30_DAYS -> R.string.patterns_period_30_days
        WalkPeriod.LAST_90_DAYS -> R.string.patterns_period_90_days
        WalkPeriod.ALL -> R.string.patterns_period_all
    },
)

@PreviewLightDark
@Composable
private fun PatternsToolbarPreview() {
    WalkLoggerTheme {
        PatternsToolbar(
            period = WalkPeriod.LAST_30_DAYS,
            filterCount = 2,
            onPeriodSelect = {},
            onOpenFilters = {},
            modifier = Modifier
                .background(AppTheme.colors.background)
                .padding(AppSpacing.lg),
        )
    }
}
