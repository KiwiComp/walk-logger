package com.example.walklogger.feature.logwalk.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.example.walklogger.R
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.ui.component.RatingCell
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

/** One face per value in [Walk.RATING_RANGE], worst to best; [rating] is null until the user picks. */
@Composable
internal fun RatingScale(
    rating: Int?,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Walk.RATING_RANGE.forEach { value ->
                RatingCell(
                    rating = value,
                    isSelected = value == rating,
                    modifier = Modifier.weight(1f).selectable(
                        selected = value == rating,
                        role = Role.RadioButton,
                        onClick = { onRatingChange(value) },
                    ),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            ScaleEnd(stringResource(R.string.rating_rough))
            Box(Modifier.weight(1f))
            ScaleEnd(stringResource(R.string.rating_great))
        }
    }
}

@Composable
private fun ScaleEnd(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = AppTheme.colors.contentMuted,
    )
}

@Preview(showBackground = true)
@Composable
private fun RatingScalePreview() {
    WalkLoggerTheme {
        RatingScale(rating = 5, onRatingChange = {}, modifier = Modifier.padding(AppSpacing.lg))
    }
}

@Preview(showBackground = true)
@Composable
private fun RatingScaleUnsetPreview() {
    WalkLoggerTheme {
        RatingScale(rating = null, onRatingChange = {}, modifier = Modifier.padding(AppSpacing.lg))
    }
}
