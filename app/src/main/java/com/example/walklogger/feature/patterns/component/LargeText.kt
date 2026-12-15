package com.example.walklogger.feature.patterns.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

/** From here the labels side by side no longer fit a 360dp screen. */
private const val LARGE_FONT_SCALE = 1.3f

/** Whether content normally placed side by side should be stacked to leave room for its text. */
@Composable
internal fun isLargeText(): Boolean = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
