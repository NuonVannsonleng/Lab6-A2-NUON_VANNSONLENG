package com.example.lab4

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList

/** Where a deleted expense was, so Undo can put it back in the same place. */
private data class DeletedExpense(val expense: Expense, val index: Int)

/**
 * The stateful caller: owns the expense list and the last delete,
 * and hands both to the stateless [DashboardScreen] together with the events.
 */
@Composable
fun ExpenseApp() {
    val expenses = remember { sampleExpenses.toMutableStateList() }
    var recentlyDeleted by remember { mutableStateOf<DeletedExpense?>(null) }

    DashboardScreen(
        expenses = expenses,
        recentlyDeleted = recentlyDeleted?.expense,
        onAddExpense = {
            val expense = newSampleExpense()
            expenses.add(expense)
            Log.d(APP_NAME, "Added ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
        },
        onDeleteExpense = { expense ->
            val index = expenses.indexOf(expense)
            if (index >= 0) {
                expenses.removeAt(index)
                recentlyDeleted = DeletedExpense(expense, index)
                Log.d(APP_NAME, "Deleted ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
            }
        },
        onUndoDelete = {
            recentlyDeleted?.let { (expense, index) ->
                expenses.add(index.coerceAtMost(expenses.size), expense)
                Log.d(APP_NAME, "Undo: restored ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
            }
            recentlyDeleted = null
        },
    )
}
