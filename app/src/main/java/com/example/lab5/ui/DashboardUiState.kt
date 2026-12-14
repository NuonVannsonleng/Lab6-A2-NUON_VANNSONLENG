package com.example.lab5.ui

import com.example.lab5.Expense

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(val expenses: List<Expense>) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}
