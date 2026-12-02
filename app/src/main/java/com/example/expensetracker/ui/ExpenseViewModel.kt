package com.example.expensetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.Personal
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseRepository
import com.example.expensetracker.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(private val repo: ExpenseRepository) : ViewModel() {

    private val _filter = MutableStateFlow<String?>(null)

    /**
     * Exercise 2.1 (personalised): at launch the list is pre-filtered to the
     * last K = 1 + (N mod 6) = 4 months, ending today.
     */
    private val defaultRange = DateRange(
        from = DateUtils.monthsAgo(Personal.K),
        to = DateUtils.endOfDay(System.currentTimeMillis())
    )
    private val _range = MutableStateFlow<DateRange?>(defaultRange)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ExpenseUiState> = combine(_filter, _range) { cat, range -> cat to range }
        .flatMapLatest { (cat, range) ->
            // When a range is set, the list comes from repo.observeBetween (Exercise 2.1).
            val ranged = if (range == null) repo.observeAll()
                         else repo.observeBetween(range.from, range.to)

            combine(repo.observeAll(), ranged) { all, inRange ->
                val matches: (Expense) -> Boolean = { cat == null || it.category == cat }
                val monthStart = DateUtils.startOfCurrentMonth()
                val shown = inRange.filter(matches)
                ExpenseUiState(
                    items = shown,
                    totalForMonth = all.filter { matches(it) && it.dateMillis >= monthStart }
                        .sumOf { it.amount },
                    rangeTotal = shown.sumOf { it.amount },
                    filterCategory = cat,
                    dateRange = range,
                    isDefaultRange = range == defaultRange,
                    isLoading = false
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseUiState())

    fun setFilter(category: String?) { _filter.value = category }

    /** Exercise 2.1: filter by a from/to date pair. */
    fun setDateRange(from: Long, to: Long) { _range.value = DateRange(from, to) }

    fun clearDateRange() { _range.value = null }

    fun resetDateRange() { _range.value = defaultRange }

    fun save(expense: Expense) = viewModelScope.launch { repo.save(expense) }

    fun delete(expense: Expense) = viewModelScope.launch { repo.delete(expense) }
}
