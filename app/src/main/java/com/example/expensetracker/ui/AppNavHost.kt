package com.example.expensetracker.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.expensetracker.Personal
import com.example.expensetracker.R
import com.example.expensetracker.data.Expense
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun AppNavHost(vm: ExpenseViewModel) {
    val nav = rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()

    // Exercise 2.3: undo delete.
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var lastDeleted by remember { mutableStateOf<Expense?>(null) }
    var undoJob by remember { mutableStateOf<Job?>(null) }
    val deletedMessage = stringResource(R.string.deleted_undo, Personal.W)
    val undoLabel = stringResource(R.string.undo)

    NavHost(navController = nav, startDestination = "list") {
        composable("list") {
            ExpenseListScreen(
                state = state,
                snackbarHostState = snackbarHostState,
                onAdd = { nav.navigate("edit/0") },
                onEdit = { nav.navigate("edit/${it.id}") },
                onDelete = { expense ->
                    vm.delete(expense)
                    lastDeleted = expense
                    undoJob?.cancel()
                    undoJob = scope.launch {
                        // Personalised undo window: W = 3 + (N mod 6) = 6 seconds.
                        // The snackbar is Indefinite and is dismissed by the timeout.
                        val result = withTimeoutOrNull(Personal.W * 1000L) {
                            snackbarHostState.showSnackbar(
                                message = deletedMessage,
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Indefinite
                            )
                        }
                        if (result == SnackbarResult.ActionPerformed) {
                            lastDeleted?.let { vm.save(it) }
                        }
                        lastDeleted = null
                    }
                },
                onFilter = { vm.setFilter(it) },
                onSetRange = { from, to -> vm.setDateRange(from, to) },
                onShowAll = { vm.clearDateRange() },
                onResetRange = { vm.resetDateRange() }
            )
        }
        composable("edit/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
            val existing = state.items.firstOrNull { it.id == id }
            AddEditExpenseScreen(
                existing = existing,
                onSave = { vm.save(it); nav.popBackStack() },
                onBack = { nav.popBackStack() }
            )
        }
    }
}
