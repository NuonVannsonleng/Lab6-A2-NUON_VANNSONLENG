package com.example.lab5

import android.util.Log
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.LocalDate

// Part 1: one NavKey per screen. They are @Serializable so the back stack survives a rotation.

@Serializable
data object DashboardKey : NavKey

@Serializable
data class DetailKey(val expenseId: String) : NavKey

/** [expenseId] is null for a new expense, or the id of the expense being edited. */
@Serializable
data class FormKey(val expenseId: String? = null) : NavKey

/** Where a deleted expense was, so Undo can put it back in the same place. */
private data class DeletedExpense(val expense: Expense, val index: Int)

// The Detail screen slides in from the right and slides out to the right.
private val slideFromRight: Map<String, Any> =
    NavDisplay.transitionSpec {
        slideInHorizontally(initialOffsetX = { it }) togetherWith ExitTransition.KeepUntilTransitionsFinished
    } + NavDisplay.popTransitionSpec {
        EnterTransition.None togetherWith slideOutHorizontally(targetOffsetX = { it })
    } + NavDisplay.predictivePopTransitionSpec { _ ->
        EnterTransition.None togetherWith slideOutHorizontally(targetOffsetX = { it })
    }

// The Form rises from the bottom and drops back down when it closes.
private val slideFromBottom: Map<String, Any> =
    NavDisplay.transitionSpec {
        (slideInVertically(initialOffsetY = { it / 4 }) + fadeIn()) togetherWith
            ExitTransition.KeepUntilTransitionsFinished
    } + NavDisplay.popTransitionSpec {
        EnterTransition.None togetherWith (slideOutVertically(targetOffsetY = { it / 4 }) + fadeOut())
    } + NavDisplay.predictivePopTransitionSpec { _ ->
        EnterTransition.None togetherWith (slideOutVertically(targetOffsetY = { it / 4 }) + fadeOut())
    }

// Lets rememberSaveable keep the expense list (with adds, edits and deletes) through a rotation.
private val ExpenseListSaver = listSaver<SnapshotStateList<Expense>, ArrayList<Any?>>(
    save = { list ->
        list.map { arrayListOf(it.id, it.amount, it.currency, it.category, it.date, it.remark) }
    },
    restore = { saved ->
        saved.map {
            Expense(
                id = it[0] as String,
                amount = it[1] as Double,
                currency = it[2] as String,
                category = it[3] as String,
                date = it[4] as LocalDate,
                remark = it[5] as String?,
            )
        }.toMutableStateList()
    },
)

/**
 * The stateful caller: owns the expense list, the filter, the back stack and the snackbar,
 * and hands them to the stateless screens together with the events.
 */
@Composable
fun ExpenseApp() {
    val expenses = rememberSaveable(saver = ExpenseListSaver) { sampleExpenses.toMutableStateList() }
    var recentlyDeleted by remember { mutableStateOf<DeletedExpense?>(null) }
    // Part 4: the chosen category (null = "All") survives a rotation.
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }

    val backStack = rememberNavBackStack(DashboardKey)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    fun findExpense(id: String?): Expense? = id?.let { expenses.find { e -> e.id == id } }

    // Only navigate from the screen on top, so a quick double tap cannot open a screen twice.
    fun navigate(from: NavKey, to: NavKey) {
        if (backStack.lastOrNull() == from) backStack.add(to)
    }

    fun closeScreen(key: NavKey) {
        if (backStack.size > 1 && backStack.lastOrNull() == key) backStack.removeAt(backStack.lastIndex)
    }

    fun showMessage(message: String, actionLabel: String? = null, onAction: () -> Unit = {}) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) onAction()
        }
    }

    fun undoDelete() {
        recentlyDeleted?.let { (expense, index) ->
            expenses.add(index.coerceAtMost(expenses.size), expense)
            Log.d(APP_NAME, "Undo: restored ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
        }
        recentlyDeleted = null
    }

    fun deleteExpense(expense: Expense) {
        val index = expenses.indexOfFirst { it.id == expense.id }
        if (index < 0) return
        expenses.removeAt(index)
        recentlyDeleted = DeletedExpense(expense, index)
        Log.d(APP_NAME, "Deleted ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
        val category = categoryLabelRes(expense.category)?.let { resources.getString(it) } ?: expense.category
        showMessage(
            message = resources.getString(R.string.expense_deleted, category),
            actionLabel = resources.getString(R.string.undo),
            onAction = ::undoDelete,
        )
    }

    fun saveExpense(expense: Expense) {
        val index = expenses.indexOfFirst { it.id == expense.id }
        if (index >= 0) {
            expenses[index] = expense // an edit keeps its id and replaces the old values
            Log.d(APP_NAME, "Edited ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
        } else {
            expenses.add(expense)
            Log.d(APP_NAME, "Added ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
        }
        showMessage(resources.getString(R.string.expense_saved))
    }

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
        entryProvider = entryProvider {
            entry<DashboardKey> {
                // The total starts counting once the Dashboard has finished coming back into view.
                val transition = LocalNavAnimatedContentScope.current.transition
                DashboardScreen(
                    expenses = expenses,
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    onOpenExpense = { navigate(DashboardKey, DetailKey(it.id)) },
                    onAddExpense = { navigate(DashboardKey, FormKey()) },
                    onDeleteExpense = ::deleteExpense,
                    snackbarHostState = snackbarHostState,
                    totalCountReady = transition.currentState == transition.targetState,
                )
            }

            entry<DetailKey>(metadata = slideFromRight) { key ->
                val expense = keepWhileLeaving(findExpense(key.expenseId), leaving = key !in backStack)
                DetailScreen(
                    expense = expense,
                    onBack = { closeScreen(key) },
                    onEdit = { navigate(key, FormKey(it.id)) },
                    onDelete = {
                        // Leave the Detail screen first, so Back can never show this expense again.
                        closeScreen(key)
                        deleteExpense(it)
                    },
                    snackbarHostState = snackbarHostState,
                )
            }

            entry<FormKey>(metadata = slideFromBottom) { key ->
                val existing = findExpense(key.expenseId)
                if (key.expenseId != null && existing == null && key in backStack) {
                    // Editing an expense that is gone: say so instead of crashing.
                    NotFoundFormScreen(onBack = { closeScreen(key) })
                } else {
                    val form = rememberSaveable(saver = ExpenseFormState.Saver) {
                        ExpenseFormState.from(existing)
                    }
                    ExpenseFormScreen(
                        form = form,
                        onSave = { expense ->
                            // Close the Form first, so Back never shows it again.
                            closeScreen(key)
                            saveExpense(expense)
                        },
                        onClose = { closeScreen(key) },
                    )
                }
            }
        },
    )
}

/**
 * After a delete, the Detail screen still slides out for a moment. While it leaves, keep showing
 * the values it had instead of flashing "Expense not found".
 */
@Composable
private fun keepWhileLeaving(found: Expense?, leaving: Boolean): Expense? {
    val lastFound = remember { mutableStateOf(found) }
    SideEffect { if (found != null) lastFound.value = found }
    return found ?: if (leaving) lastFound.value else null
}

@Composable
private fun NotFoundFormScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            BackTopBar(
                title = stringResource(R.string.edit_expense),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        ExpenseNotFound(Modifier.padding(innerPadding))
    }
}
