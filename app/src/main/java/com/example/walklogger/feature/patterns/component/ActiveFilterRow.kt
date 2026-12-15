package com.example.walklogger.feature.patterns.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.ui.component.RatingFace
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme
import com.example.walklogger.feature.patterns.preview.PatternsPreviewData

private val ChipHeight = 36.dp
private val IconSize = 16.dp
private val FaceSize = 20.dp

/** The filters in use, each removed with a tap. */
@Composable
internal fun ActiveFilterRow(
    criteria: Set<WalkCriterion>,
    onRemove: (WalkCriterion) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        criteria.forEach { FilterChip(criterion = it, onRemove = { onRemove(it) }) }
        Text(
            text = stringResource(R.string.patterns_filter_clear_all),
            style = MaterialTheme.typography.bodyMedium,
            color = AppTheme.colors.action,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onClear)
                .padding(AppSpacing.sm),
        )
    }
}

@Composable
private fun FilterChip(criterion: WalkCriterion, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = ChipHeight)
            .clip(CircleShape)
            .background(AppTheme.colors.actionLight)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.patterns_filter_remove),
                onClick = onRemove,
            )
            .padding(horizontal = AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        if (criterion is WalkCriterion.Rated) {
            RatingFace(rating = criterion.rating, size = FaceSize)
        } else {
            Text(
                text = criterion.label(),
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.colors.onActionLight,
            )
        }
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = null,
            tint = AppTheme.colors.onActionLight,
            modifier = Modifier.size(IconSize),
        )
    }
}

@PreviewLightDark
@Composable
private fun ActiveFilterRowPreview() {
    WalkLoggerTheme {
        ActiveFilterRow(
            criteria = PatternsPreviewData.filteredUiState.filter.criteria,
            onRemove = {},
            onClear = {},
            modifier = Modifier
                .background(AppTheme.colors.background)
                .padding(AppSpacing.lg),
        )
    }
}
