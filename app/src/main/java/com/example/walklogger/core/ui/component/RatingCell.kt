package com.example.walklogger.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.ui.theme.AppRadius
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

private val SelectedBorderWidth = 2.dp

/** A rating's face, framed while selected; the caller supplies the selection behaviour through [modifier]. */
@Composable
fun RatingCell(rating: Int, isSelected: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(AppRadius.md)
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(if (isSelected) AppTheme.colors.actionLight else Color.Transparent)
            .border(
                SelectedBorderWidth,
                if (isSelected) AppTheme.colors.action else Color.Transparent,
                shape,
            )
            .then(modifier)
            .padding(AppSpacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        RatingFace(rating = rating)
    }
}

@PreviewLightDark
@Composable
private fun RatingCellPreview() {
    WalkLoggerTheme {
        Row {
            Walk.RATING_RANGE.forEach {
                RatingCell(
                    rating = it,
                    isSelected = it > 5,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
