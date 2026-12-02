package com.example.expensetracker.ui

import com.example.expensetracker.data.Expense

/** An inclusive date range in local-time millis. */
data class DateRange(val from: Long, val to: Long)

data class ExpenseUiState(
    val items: List<Expense> = emptyList(),
    val totalForMonth: Double = 0.0,
    /** Exercise 2.1: total of the items currently shown (category + date range applied). */
    val rangeTotal: Double = 0.0,
    val filterCategory: String? = null,
    /** Exercise 2.1: null means "all dates". */
    val dateRange: DateRange? = null,
    val isDefaultRange: Boolean = false,
    val isLoading: Boolean = true
)
