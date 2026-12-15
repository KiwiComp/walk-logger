package com.example.walklogger.feature.patterns

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walklogger.core.data.DogRepository
import com.example.walklogger.core.model.Dog
import com.example.walklogger.core.model.Walk
import com.example.walklogger.core.model.WalkFilter
import com.example.walklogger.domain.ObserveWalkHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class PatternsViewModel @Inject constructor(
    observeWalkHistory: ObserveWalkHistoryUseCase,
    dogRepository: DogRepository,
    private val clock: Clock,
) : ViewModel() {

    private val filter = MutableStateFlow(WalkFilter())

    val uiState: StateFlow<PatternsUiState> =
        combine(
            filter,
            observeWalkHistory(),
            dogRepository.observeActiveDog(),
            ::buildState,
        )
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = PatternsUiState(),
            )

    fun setFilter(filter: WalkFilter) {
        this.filter.value = filter
    }

    private fun buildState(filter: WalkFilter, walks: List<Walk>, dog: Dog?) = PatternsUiState(
        filter = filter,
        overview = walks.toOverview(filter.period, LocalDate.now(clock), clock.zone),
        hasWalks = walks.isNotEmpty(),
        activeDogName = dog?.name,
        isActiveDogDeleted = dog?.isDeleted == true,
    )
}
