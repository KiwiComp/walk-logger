package com.example.walklogger.feature.walkdetail.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.walklogger.feature.walkdetail.WalkDetailRoute
import java.time.LocalDate
import kotlinx.serialization.Serializable

/** The read-only view of the logged walk [walkId]. */
@Serializable
data class WalkDetailDestination(val walkId: Long) : NavKey

fun MutableList<NavKey>.navigateToWalkDetail(walkId: Long) {
    add(WalkDetailDestination(walkId))
}

/** Never closes the screen underneath, however many times back is tapped while this one fades out. */
fun MutableList<NavKey>.closeWalkDetail() {
    while (lastOrNull() is WalkDetailDestination) removeAt(lastIndex)
}

fun EntryProviderScope<NavKey>.walkDetailScreen(
    onBack: () -> Unit,
    onEdit: (LocalDate, Long) -> Unit,
    onDiscarded: () -> Unit,
    onNotFound: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    entry<WalkDetailDestination> { key ->
        WalkDetailRoute(
            walkId = key.walkId,
            onBack = onBack,
            onEdit = onEdit,
            onDiscarded = onDiscarded,
            onNotFound = onNotFound,
            snackbarHostState = snackbarHostState,
        )
    }
}
