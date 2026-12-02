package com.example.expensetracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.expensetracker.Personal
import com.example.expensetracker.R
import com.example.expensetracker.data.Expense
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    state: ExpenseUiState,
    snackbarHostState: SnackbarHostState,
    onAdd: () -> Unit,
    onEdit: (Expense) -> Unit,
    onDelete: (Expense) -> Unit,
    onFilter: (String?) -> Unit,
    onSetRange: (Long, Long) -> Unit,
    onShowAll: () -> Unit,
    onResetRange: () -> Unit
) {
    var showRangeDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.expenses_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add))
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                stringResource(R.string.this_month, DateUtils.formatMoney(state.totalForMonth)),
                style = MaterialTheme.typography.headlineSmall
            )
            // Exercise 2.1: filtered total shown alongside the monthly total.
            Text(
                stringResource(R.string.range_total, DateUtils.formatMoney(state.rangeTotal), state.items.size),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(8.dp))

            RangeCard(
                range = state.dateRange,
                isDefault = state.isDefaultRange,
                onChange = { showRangeDialog = true },
                onShowAll = onShowAll,
                onReset = onResetRange
            )
            Spacer(Modifier.height(8.dp))

            CategoryChips(selected = state.filterCategory, onSelect = onFilter)
            Spacer(Modifier.height(12.dp))

            if (!state.isLoading && state.items.isEmpty()) {
                Text(stringResource(R.string.no_expenses))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.items, key = { it.id }) { expense ->
                    ExpenseRow(
                        expense,
                        onEdit = { onEdit(expense) },
                        onDelete = { onDelete(expense) }
                    )
                }
            }
        }
    }

    if (showRangeDialog) {
        DateRangeDialog(
            initial = state.dateRange,
            onConfirm = { from, to -> onSetRange(from, to); showRangeDialog = false },
            onDismiss = { showRangeDialog = false }
        )
    }
}

@Composable
private fun RangeCard(
    range: DateRange?,
    isDefault: Boolean,
    onChange: () -> Unit,
    onShowAll: () -> Unit,
    onReset: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                if (range == null) stringResource(R.string.all_dates)
                else stringResource(R.string.range_label, DateUtils.format(range.from), DateUtils.format(range.to))
            )
            if (isDefault) {
                Text(
                    stringResource(R.string.default_range_hint, Personal.K),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row {
                TextButton(onClick = onChange) { Text(stringResource(R.string.change_range)) }
                if (range != null) {
                    TextButton(onClick = onShowAll) { Text(stringResource(R.string.show_all)) }
                }
                if (!isDefault) {
                    TextButton(onClick = onReset) { Text(stringResource(R.string.reset_range, Personal.K)) }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ExpenseListPreview() {
    val now = System.currentTimeMillis()
    val items = listOf(
        Expense(1, 2500.0, "Food", now, "Lunch"),
        Expense(2, 1200.0, "Transport", DateUtils.daysAgoNoon(3), "Bus fare")
    )
    ExpenseTrackerTheme {
        ExpenseListScreen(
            state = ExpenseUiState(
                items = items,
                totalForMonth = 3700.0,
                rangeTotal = 3700.0,
                dateRange = DateRange(DateUtils.monthsAgo(Personal.K), DateUtils.endOfDay(now)),
                isDefaultRange = true,
                isLoading = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAdd = {}, onEdit = {}, onDelete = {}, onFilter = {},
            onSetRange = { _, _ -> }, onShowAll = {}, onResetRange = {}
        )
    }
}
