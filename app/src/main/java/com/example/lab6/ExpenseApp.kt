package com.example.lab6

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.example.lab6.ui.DashboardUiState
import com.example.lab6.ui.ExpenseViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object DashboardKey : NavKey

@Serializable
data class DetailKey(val expenseId: String) : NavKey

/** [expenseId] is null for a new expense, or the id of the expense being edited. */
@Serializable
data class FormKey(val expenseId: String? = null) : NavKey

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

/**
 * The stateful caller: connects ViewModel to screens, owns navigation back stack and snackbar.
 */
@Composable
fun ExpenseApp(
    viewModel: ExpenseViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val expenses = (uiState as? DashboardUiState.Success)?.expenses ?: emptyList()
    var recentlyDeleted by remember { mutableStateOf<Expense?>(null) }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }

    val backStack = rememberNavBackStack(DashboardKey)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    fun findExpense(id: String?): Expense? = id?.let { expenses.find { e -> e.id == id } }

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

    fun undoDelete(expense: Expense) {
        viewModel.undoDelete(
            expense = expense,
            onSuccess = {
                Log.d(APP_NAME, "Undo API success: restored ${expense.category} ${expense.amount} ${expense.currency}")
            },
            onError = { err ->
                showMessage(err)
            }
        )
    }

    fun deleteExpense(expense: Expense) {
        recentlyDeleted = expense
        viewModel.deleteExpense(
            expense = expense,
            onSuccess = {
                Log.d(APP_NAME, "Deleted API success ${expense.category} ${expense.amount} ${expense.currency} (id=${expense.id})")
                val category = categoryLabelRes(expense.category)?.let { resources.getString(it) } ?: expense.category
                showMessage(
                    message = resources.getString(R.string.expense_deleted, category),
                    actionLabel = resources.getString(R.string.undo),
                    onAction = { undoDelete(expense) },
                )
            },
            onError = { err ->
                showMessage(err)
            }
        )
    }

    fun saveExpense(expense: Expense) {
        val isEdit = expenses.any { it.id == expense.id }
        if (isEdit) {
            viewModel.updateExpense(
                expense = expense,
                onSuccess = {
                    showMessage(resources.getString(R.string.expense_saved))
                },
                onError = { err ->
                    showMessage(err)
                }
            )
        } else {
            viewModel.addExpense(
                expense = expense,
                onSuccess = {
                    showMessage(resources.getString(R.string.expense_saved))
                },
                onError = { err ->
                    showMessage(err)
                }
            )
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
        entryProvider = entryProvider {
            entry<DashboardKey> {
                val transition = LocalNavAnimatedContentScope.current.transition
                DashboardScreen(
                    uiState = uiState,
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    onOpenExpense = { navigate(DashboardKey, DetailKey(it.id)) },
                    onAddExpense = { navigate(DashboardKey, FormKey()) },
                    onDeleteExpense = ::deleteExpense,
                    onRetry = { viewModel.loadExpenses() },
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
                        closeScreen(key)
                        deleteExpense(it)
                    },
                    snackbarHostState = snackbarHostState,
                )
            }

            entry<FormKey>(metadata = slideFromBottom) { key ->
                val existing = findExpense(key.expenseId)
                if (key.expenseId != null && existing == null && key in backStack) {
                    NotFoundFormScreen(onBack = { closeScreen(key) })
                } else {
                    val form = rememberSaveable(saver = ExpenseFormState.Saver) {
                        ExpenseFormState.from(existing)
                    }
                    ExpenseFormScreen(
                        form = form,
                        onSave = { expense ->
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
