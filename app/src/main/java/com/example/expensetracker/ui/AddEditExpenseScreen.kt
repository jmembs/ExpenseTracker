package com.example.expensetracker.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.Personal
import com.example.expensetracker.R
import com.example.expensetracker.data.Expense
import com.example.expensetracker.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseScreen(
    existing: Expense?,
    onSave: (Expense) -> Unit,
    onBack: () -> Unit
) {
    var amount by rememberSaveable { mutableStateOf(existing?.amount?.toString() ?: "") }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: "Food") }
    var note by rememberSaveable { mutableStateOf(existing?.note ?: "") }

    // Exercise 2.2 (personalised): a new expense starts D = 1 + (N mod 28) = 26 days before today,
    // so both the form's date field and the picker's initial selection show that date.
    var dateMillis by rememberSaveable {
        mutableStateOf(existing?.dateMillis ?: DateUtils.daysAgoNoon(Personal.D))
    }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    // Tapping anywhere on the read-only date field opens the picker.
    val dateFieldInteraction = remember { MutableInteractionSource() }
    LaunchedEffect(dateFieldInteraction) {
        dateFieldInteraction.interactions.collect {
            if (it is PressInteraction.Release) showPicker = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (existing == null) R.string.add_expense else R.string.edit_expense))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it; showError = false },
                label = { Text(stringResource(R.string.amount)) },
                isError = showError,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            if (showError) {
                Text(stringResource(R.string.enter_positive), color = MaterialTheme.colorScheme.error)
            }

            CategoryDropdown(selected = category, onSelect = { category = it })

            // Exercise 2.2: date field showing the picked date.
            OutlinedTextField(
                value = DateUtils.format(dateMillis),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.date)) },
                trailingIcon = {
                    IconButton(onClick = { showPicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.pick_date))
                    }
                },
                supportingText = if (existing == null) {
                    { Text(stringResource(R.string.default_date_hint, Personal.D)) }
                } else null,
                interactionSource = dateFieldInteraction,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.note)) },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onBack) { Text(stringResource(R.string.cancel)) }
                Button(onClick = {
                    val value = amount.toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        showError = true
                    } else {
                        onSave(
                            (existing ?: Expense(0, 0.0, category, dateMillis)).copy(
                                amount = value,
                                category = category,
                                dateMillis = dateMillis,
                                note = note
                            )
                        )
                    }
                }) { Text(stringResource(R.string.save)) }
            }
        }
    }

    if (showPicker) {
        // The picker state is explicitly initialised to the form's date, which for a new
        // expense is D days before today (Exercise 2.2).
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localToPickerUtc(dateMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = DateUtils.pickerUtcToLocalNoon(it) }
                    showPicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
