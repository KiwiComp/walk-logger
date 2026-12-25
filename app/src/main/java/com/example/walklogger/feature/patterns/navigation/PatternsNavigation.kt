package com.example.walklogger.feature.patterns.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.walklogger.core.model.WalkCriterion
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.feature.patterns.PatternsRoute
import com.example.walklogger.feature.patterns.walks.PatternWalksRoute
import kotlinx.serialization.Serializable

@Serializable
data object PatternsDestination : NavKey

/** The walks behind one number on Patterns: those within [filter] that also match [criterion]. */
@Serializable
data class PatternWalksDestination(val filter: WalkFilter, val criterion: WalkCriterion) : NavKey

fun MutableList<NavKey>.navigateToPatternWalks(filter: WalkFilter, criterion: WalkCriterion) {
    add(PatternWalksDestination(filter, criterion))
}

/** Never closes the screen underneath, however many times back is tapped while this one fades out. */
fun MutableList<NavKey>.closePatternWalks() {
    while (lastOrNull() is PatternWalksDestination) removeAt(lastIndex)
}

fun EntryProviderScope<NavKey>.patternsScreen(onOpenWalks: (WalkFilter, WalkCriterion) -> Unit) {
    entry<PatternsDestination> { PatternsRoute(onOpenWalks = onOpenWalks) }
}

fun EntryProviderScope<NavKey>.patternWalksScreen(onBack: () -> Unit, onOpenWalk: (Long) -> Unit) {
    entry<PatternWalksDestination> { key ->
        PatternWalksRoute(
            filter = key.filter,
            criterion = key.criterion,
            onBack = onBack,
            onOpenWalk = onOpenWalk,
        )
    }
}
