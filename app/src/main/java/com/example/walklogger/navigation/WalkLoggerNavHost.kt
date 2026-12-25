package com.example.walklogger.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.walklogger.R
import com.example.walklogger.feature.calendar.navigation.calendarScreen
import com.example.walklogger.feature.dog.navigation.dogScreen
import com.example.walklogger.feature.dog.navigation.navigateToEditDog
import com.example.walklogger.feature.dog.navigation.navigateToRegisterDog
import com.example.walklogger.feature.dog.navigation.registerDogScreen
import com.example.walklogger.feature.log.navigation.logScreen
import com.example.walklogger.feature.logwalk.navigation.activeWalkScreen
import com.example.walklogger.feature.logwalk.navigation.finishWalkScreen
import com.example.walklogger.feature.logwalk.navigation.logPastWalkScreen
import com.example.walklogger.feature.logwalk.navigation.navigateToActiveWalk
import com.example.walklogger.feature.logwalk.navigation.navigateToEditWalk
import com.example.walklogger.feature.logwalk.navigation.navigateToFinishWalk
import com.example.walklogger.feature.logwalk.navigation.navigateToLogPastWalk
import com.example.walklogger.feature.logwalk.navigation.navigateToNewWalk
import com.example.walklogger.feature.logwalk.navigation.newWalkScreen
import com.example.walklogger.feature.patterns.navigation.closePatternWalks
import com.example.walklogger.feature.patterns.navigation.navigateToPatternWalks
import com.example.walklogger.feature.patterns.navigation.patternWalksScreen
import com.example.walklogger.feature.patterns.navigation.patternsScreen
import com.example.walklogger.feature.settings.navigation.navigateToSettings
import com.example.walklogger.feature.settings.navigation.settingsScreen
import com.example.walklogger.feature.walkdetail.navigation.closeWalkDetail
import com.example.walklogger.feature.walkdetail.navigation.navigateToWalkDetail
import com.example.walklogger.feature.walkdetail.navigation.walkDetailScreen

/**
 * App-level graph. Features contribute their destinations via extension functions.
 * [snackbarHeight] is how much the snackbar showing right now covers, so floating actions can move above it.
 * [onShowMessage] is for messages that outlive the screen that caused them, such as a missing record closing it.
 */
@Composable
fun WalkLoggerNavHost(
    navigationState: WalkLoggerNavigationState,
    snackbarHostState: SnackbarHostState,
    snackbarHeight: () -> Dp,
    onShowMessage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entryProvider = entryProvider<NavKey> {
        logScreen(
            onAddWalk = { navigationState.currentStack.navigateToNewWalk(it) },
            onLogPastWalk = { navigationState.currentStack.navigateToLogPastWalk(it) },
            onOpenWalk = { navigationState.currentStack.navigateToWalkDetail(it) },
            onGoToDogs = { navigationState.selectTab(TopLevelDestination.DOG) },
            onOpenSettings = { navigationState.currentStack.navigateToSettings() },
            snackbarHostState = snackbarHostState,
            snackbarHeight = snackbarHeight,
        )
        settingsScreen(
            onBack = navigationState::goBack,
            snackbarHostState = snackbarHostState,
        )
        calendarScreen(
            onAddWalk = { navigationState.currentStack.navigateToNewWalk(it) },
            onLogPastWalk = { navigationState.currentStack.navigateToLogPastWalk(it) },
            onOpenWalk = { navigationState.currentStack.navigateToWalkDetail(it) },
            onGoToDogs = { navigationState.selectTab(TopLevelDestination.DOG) },
            snackbarHostState = snackbarHostState,
            snackbarHeight = snackbarHeight,
        )
        patternsScreen(
            onOpenWalks = { filter, criterion ->
                navigationState.currentStack.navigateToPatternWalks(filter, criterion)
            },
        )
        patternWalksScreen(
            onBack = { navigationState.currentStack.closePatternWalks() },
            onOpenWalk = { navigationState.currentStack.navigateToWalkDetail(it) },
        )
        dogScreen(
            onAddDog = { navigationState.currentStack.navigateToRegisterDog() },
            onEditDog = { navigationState.currentStack.navigateToEditDog(it) },
            snackbarHostState = snackbarHostState,
        )
        registerDogScreen(
            onDone = navigationState::goBack,
            onNotFound = {
                navigationState.popToTopLevel()
                onShowMessage(R.string.error_dog_not_found)
            },
            snackbarHostState = snackbarHostState,
        )
        newWalkScreen(
            onBack = navigationState::goBack,
            onWalkStarted = { navigationState.currentStack.navigateToActiveWalk(it) },
            onLogPastWalk = { navigationState.currentStack.navigateToLogPastWalk(it) },
            snackbarHostState = snackbarHostState,
        )
        // Walk flows can start from the Log or Calendar tab; finishing one returns to whichever it was.
        activeWalkScreen(
            onWalkEnded = { navigationState.currentStack.navigateToFinishWalk(it) },
            onWalkDiscarded = navigationState::popToTopLevel,
            onNotFound = {
                navigationState.popToTopLevel()
                onShowMessage(R.string.error_walk_not_found)
            },
            snackbarHostState = snackbarHostState,
        )
        finishWalkScreen(
            onSaved = navigationState::popToTopLevel,
            onDiscarded = navigationState::popToTopLevel,
            onNotFound = {
                navigationState.popToTopLevel()
                onShowMessage(R.string.error_walk_not_found)
            },
            snackbarHostState = snackbarHostState,
        )
        // Editing is pushed on top of the walk's detail screen, so every way out of the form lands back there.
        logPastWalkScreen(
            onClose = navigationState::goBack,
            onLogged = navigationState::popToTopLevel,
            onUpdated = navigationState::goBack,
            onNotFound = {
                navigationState.popToTopLevel()
                onShowMessage(R.string.error_walk_not_found)
            },
            snackbarHostState = snackbarHostState,
        )
        // Opened from a tab or from the walks behind a pattern, and leaving it returns to whichever it was.
        walkDetailScreen(
            onBack = { navigationState.currentStack.closeWalkDetail() },
            onEdit = { date, walkId ->
                navigationState.currentStack.navigateToEditWalk(date, walkId)
            },
            onDiscarded = { navigationState.currentStack.closeWalkDetail() },
            onNotFound = {
                navigationState.popToTopLevel()
                onShowMessage(R.string.error_walk_not_found)
            },
            snackbarHostState = snackbarHostState,
        )
    }
    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = navigationState::goBack,
        modifier = modifier,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        popTransitionSpec = { fadeIn() togetherWith fadeOut() },
        predictivePopTransitionSpec = { fadeIn() togetherWith fadeOut() },
    )
}
