package com.example.lab6.data

import com.example.lab6.Expense

class ExpenseRepository(
    private val api: ExpenseApi = NetworkModule.api
) {
    suspend fun getExpenses(): List<Expense> {
        return api.getExpenses().map { it.toExpense() }
    }

    suspend fun getExpense(id: String): Expense {
        return api.getExpense(id).toExpense()
    }

    suspend fun createExpense(expense: Expense): Expense {
        return api.createExpense(expense.toDto()).toExpense()
    }

    suspend fun updateExpense(expense: Expense): Expense {
        return api.updateExpense(expense.id, expense.toDto()).toExpense()
    }

    suspend fun deleteExpense(id: String) {
        api.deleteExpense(id)
    }
}
