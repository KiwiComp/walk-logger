package com.example.walklogger.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.walklogger.core.ui.theme.AppSize
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

private val IconSize = 16.dp

/** Rounded pill, ticked while selected; the caller supplies the selection behaviour through [modifier]. */
@Composable
fun PillChip(
    text: String,
    isSelected: Boolean,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    showPlus: Boolean = false,
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .height(AppSize.chipHeight)
            .clip(CircleShape)
            .background(if (isSelected) colors.action else colors.card)
            .border(1.dp, if (isSelected) colors.action else colors.outlineStrong, CircleShape)
            .then(modifier)
            .padding(horizontal = AppSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        val content = if (isSelected) colors.onAction else colors.content
        val icon = when {
            isSelected -> Icons.Filled.Check
            showPlus -> Icons.Filled.Add
            else -> null
        }
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(IconSize),
            )
        }
        Text(text = text, style = textStyle, color = content)
    }
}

@Preview(showBackground = true)
@Composable
private fun PillChipPreview() {
    WalkLoggerTheme {
        Row(
            modifier = Modifier.padding(AppSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            listOf(true, false).forEach {
                PillChip(
                    text = "Last 7 days",
                    isSelected = it,
                    textStyle = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
