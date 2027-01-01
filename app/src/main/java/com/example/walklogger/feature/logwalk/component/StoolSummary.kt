package com.example.walklogger.feature.logwalk.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.example.walklogger.R
import com.example.walklogger.core.model.Stool
import com.example.walklogger.core.model.StoolColour
import com.example.walklogger.core.model.StoolQuantity
import com.example.walklogger.core.model.StoolSpecialCase
import com.example.walklogger.core.model.StoolTexture
import com.example.walklogger.core.ui.component.labelRes
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

/** The description of one [Stool] as one line, "Normal · Firm · Medium brown"; tapping it opens the stools again. */
@Composable
internal fun StoolSummary(stool: Stool, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = stool.summaryText(),
        style = MaterialTheme.typography.bodyMedium,
        color = AppTheme.colors.content,
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = AppSpacing.xs),
    )
}

/** "No details" before any is picked. */
@Composable
internal fun Stool.summaryText(): String {
    val parts = listOfNotNull(quantity?.labelRes)
        .plus(textures.map { it.labelRes })
        .plus(colours.map { it.labelRes })
        .plus(specialCases.map { it.labelRes })
        .map { stringResource(it) }
    return if (parts.isEmpty()) {
        stringResource(R.string.stool_no_details)
    } else {
        parts.joinToString(" · ")
    }
}

@Preview(showBackground = true)
@Composable
private fun StoolSummaryPreview() {
    WalkLoggerTheme {
        StoolSummary(
            stool = Stool(
                quantity = StoolQuantity.NORMAL_LARGE,
                textures = listOf(StoolTexture.FIRM),
                colours = listOf(StoolColour.MEDIUM_BROWN, StoolColour.DARK_BROWN),
                specialCases = listOf(StoolSpecialCase.MUCUS),
            ),
            onClick = {},
            modifier = Modifier.padding(AppSpacing.lg),
        )
    }
}
