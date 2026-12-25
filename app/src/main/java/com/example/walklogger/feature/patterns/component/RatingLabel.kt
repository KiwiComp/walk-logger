package com.example.walklogger.feature.patterns.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.walklogger.R
import kotlin.math.roundToInt

private const val TENTHS = 10

@Composable
internal fun ratingLabel(rating: Double): String =
    stringResource(R.string.patterns_rating_value, rating)

/** Compares the values as [ratingLabel] shows them, so the change never disagrees with the two numbers. */
internal fun shownRatingChange(rating: Double, other: Double): Double =
    ((rating * TENTHS).roundToInt() - (other * TENTHS).roundToInt()).toDouble() / TENTHS
