package com.example.walklogger.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.example.walklogger.core.ui.theme.WalkLoggerTheme

/** Centered [message] for a tab with nothing to show; [actionLabel] adds a button that can change that. */
@Composable
fun EmptyTabContent(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = AppSpacing.xxxl),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.lg, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = AppTheme.colors.contentMuted,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null) {
            PillButton(text = actionLabel, onClick = onAction, style = PillButtonStyle.Outlined)
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyTabContentPreview() {
    WalkLoggerTheme {
        EmptyTabContent(
            message = "No walks match the filter",
            actionLabel = "Reset",
            onAction = {},
        )
    }
}
