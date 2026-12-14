package com.example.lab6.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab6.Expense
import com.example.lab6.data.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val repository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadExpenses()
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            try {
                val expenses = repository.getExpenses()
                _uiState.value = DashboardUiState.Success(expenses)
            } catch (e: Exception) {
                _uiState.value = DashboardUiState.Error(
                    e.localizedMessage ?: "Failed to load expenses. Please check your network connection."
                )
            }
        }
    }

    fun addExpense(expense: Expense, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.createExpense(expense)
                loadExpenses()
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to save expense")
            }
        }
    }

    fun updateExpense(expense: Expense, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.updateExpense(expense)
                loadExpenses()
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to update expense")
            }
        }
    }

    fun deleteExpense(expense: Expense, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.deleteExpense(expense.id)
                loadExpenses()
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to delete expense")
            }
        }
    }

    fun undoDelete(expense: Expense, onSuccess: () -> Unit = {}, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.createExpense(expense)
                loadExpenses()
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to undo delete")
            }
        }
    }
}
