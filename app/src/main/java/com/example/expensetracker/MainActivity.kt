package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.expensetracker.data.AppDatabase
import com.example.expensetracker.data.ExpenseRepository
import com.example.expensetracker.ui.AppNavHost
import com.example.expensetracker.ui.ExpenseViewModel
import com.example.expensetracker.ui.ExpenseViewModelFactory
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ExpenseViewModel by viewModels(
        factoryProducer = {
            ExpenseViewModelFactory(ExpenseRepository(AppDatabase.get(applicationContext).expenseDao()))
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                AppNavHost(viewModel)
            }
        }
    }
}
