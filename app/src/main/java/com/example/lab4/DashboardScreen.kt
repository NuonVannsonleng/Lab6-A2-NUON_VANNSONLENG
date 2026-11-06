package com.example.lab4

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab4.ui.theme.Lab4Theme
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

/**
 * Stateless: the list and the events come in as parameters; the state lives in the caller
 * ([ExpenseApp]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenses: List<Expense>,
    recentlyDeleted: Expense?,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onUndoDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            // D4: app name and my name on the brand color.
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(
                                R.string.app_bar_subtitle,
                                stringResource(R.string.student_name),
                            ),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        // D5: a floating action button adds one sample expense per press.
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.add_expense),
                )
            }
        },
        snackbarHost = {
            if (recentlyDeleted != null) {
                UndoSnackbar(deleted = recentlyDeleted, onUndo = onUndoDelete)
            }
        },
    ) { innerPadding ->
        ExpenseDashboard(
            expenses = expenses,
            onDeleteExpense = onDeleteExpense,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun ExpenseDashboard(
    expenses: List<Expense>,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The empty message only flips when the list goes empty / non-empty,
    // so it is derived and does not change on every add or delete.
    val showEmptyMessage by remember(expenses) { derivedStateOf { expenses.isEmpty() } }

    // Totals are plain vals worked out from the list on every recomposition — no second state.
    val currentMonth = YearMonth.now()
    val monthExpenses = expenses.filter { YearMonth.from(it.date) == currentMonth }
    val currency = expenses.firstOrNull()?.currency ?: "USD"
    val monthTotal = monthExpenses.sumOf { it.amount }
    val categoryTotals = monthExpenses
        .groupBy { it.category }
        .map { (category, items) -> category to items.sumOf { it.amount } }
        .sortedByDescending { it.second }
    // Newest date first; within the same day, the most recently added first.
    val recent = expenses.asReversed().sortedByDescending { it.date }

    val spacing = dimensionResource(R.dimen.spacing_l)

    BoxWithConstraints(modifier.fillMaxSize().padding(dimensionResource(R.dimen.screen_padding))) {
        val recentSection: @Composable (Modifier) -> Unit = { sectionModifier ->
            if (showEmptyMessage) {
                EmptyMessage(sectionModifier)
            } else {
                RecentExpensesList(recent, onDeleteExpense, sectionModifier)
            }
        }

        if (maxWidth > maxHeight) {
            // Landscape: summary on the left, list on the right.
            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    MonthTotalCard(monthTotal, currency, monthExpenses.size, currentMonth)
                    CategorySpending(categoryTotals, currency)
                }
                recentSection(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                MonthTotalCard(monthTotal, currency, monthExpenses.size, currentMonth)
                CategorySpending(categoryTotals, currency)
                recentSection(if (showEmptyMessage) Modifier else Modifier.weight(1f))
            }
        }
    }
}

// D1: summary card with a hero number.
@Composable
fun MonthTotalCard(
    total: Double,
    currency: String,
    count: Int,
    month: YearMonth,
    modifier: Modifier = Modifier,
) {
    val monthLabel = month.format(
        DateTimeFormatter.ofPattern(stringResource(R.string.month_pattern), currentLocale())
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.hero_card_padding))) {
            Text(
                text = stringResource(R.string.month_total_title),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = formatMoney(total, currency),
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = pluralStringResource(R.plurals.month_total_count, count, count, monthLabel),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

// D2: horizontal bars, the longest bar is the biggest spending.
@Composable
fun CategorySpending(
    totals: List<Pair<String, Double>>,
    currency: String,
    modifier: Modifier = Modifier,
) {
    val max = totals.maxOfOrNull { it.second } ?: 0.0
    Card(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
        ) {
            Text(
                text = stringResource(R.string.category_title),
                style = MaterialTheme.typography.titleMedium,
            )
            if (totals.isEmpty()) {
                Text(
                    text = stringResource(R.string.category_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            totals.forEach { (category, amount) ->
                CategoryBar(
                    category = category,
                    amount = amount,
                    fraction = if (max > 0) (amount / max).toFloat() else 0f,
                    currency = currency,
                )
            }
        }
    }
}

@Composable
private fun CategoryBar(category: String, amount: Double, fraction: Float, currency: String) {
    val corner = RoundedCornerShape(dimensionResource(R.dimen.category_bar_corner))
    Column {
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = "${categoryEmoji(category)}  ${categoryLabel(category)}",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = formatMoney(amount, currency),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xs)))
        Box(
            Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.category_bar_height))
                .clip(corner)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(corner)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
fun RecentExpensesList(
    expenses: List<Expense>,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier,
) {
    val padding = dimensionResource(R.dimen.card_padding)
    Card(modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.recent_title),
            modifier = Modifier.padding(start = padding, end = padding, top = padding),
            style = MaterialTheme.typography.titleMedium,
        )
        LazyColumn(
            contentPadding = PaddingValues(
                top = dimensionResource(R.dimen.spacing_s),
                bottom = dimensionResource(R.dimen.list_bottom_padding),
            ),
        ) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(expense, onDelete = { onDeleteExpense(expense) })
            }
        }
    }
}

// Replaces the recent expenses list when the list is empty.
@Composable
fun EmptyMessage(modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.hero_card_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
        ) {
            Text(
                text = stringResource(R.string.empty_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// D3: leading emoji icon, two lines (category / date · remark), amount, then delete on the right.
@Composable
fun ExpenseRow(expense: Expense, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_l),
                end = dimensionResource(R.dimen.spacing_xs),
                top = dimensionResource(R.dimen.row_padding_vertical),
                bottom = dimensionResource(R.dimen.row_padding_vertical),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.category_icon_size))
                .clip(CircleShape)
                .background(categoryContainerColor(expense.category)),
            contentAlignment = Alignment.Center,
        ) {
            Text(categoryEmoji(expense.category), style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.width(dimensionResource(R.dimen.spacing_m)))
        Column(Modifier.weight(1f)) {
            Text(
                text = categoryLabel(expense.category),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = listOfNotNull(formatDate(expense.date), expense.remark)
                    .joinToString(stringResource(R.string.row_separator)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(dimensionResource(R.dimen.spacing_s)))
        Text(
            text = stringResource(R.string.negative_amount, formatMoney(expense.amount, expense.currency)),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error,
        )
        IconButton(onClick = onDelete) {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.delete_expense),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// After a delete: a message with an Undo button.
@Composable
fun UndoSnackbar(deleted: Expense, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Snackbar(
        modifier = modifier.padding(dimensionResource(R.dimen.spacing_l)),
        action = {
            TextButton(
                onClick = onUndo,
                colors = ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionColor),
            ) {
                Text(stringResource(R.string.undo))
            }
        },
    ) {
        Text(stringResource(R.string.expense_deleted, categoryLabel(deleted.category)))
    }
}

@StringRes
private fun categoryLabelRes(category: String): Int? = when (category) {
    Categories.FOOD -> R.string.category_food
    Categories.COFFEE -> R.string.category_coffee
    Categories.TRANSPORT -> R.string.category_transport
    Categories.SHOPPING -> R.string.category_shopping
    Categories.BILLS -> R.string.category_bills
    else -> null
}

// Known categories are translated; anything else is shown as stored.
@Composable
private fun categoryLabel(category: String): String =
    categoryLabelRes(category)?.let { stringResource(it) } ?: category

private fun categoryEmoji(category: String): String = when (category) {
    Categories.FOOD -> "🍜"
    Categories.COFFEE -> "☕"
    Categories.TRANSPORT -> "🛵"
    Categories.SHOPPING -> "🛍️"
    Categories.BILLS -> "💡"
    else -> "🧾"
}

@Composable
private fun categoryContainerColor(category: String): Color = when (category) {
    Categories.FOOD, Categories.SHOPPING -> MaterialTheme.colorScheme.tertiaryContainer
    Categories.COFFEE, Categories.BILLS -> MaterialTheme.colorScheme.secondaryContainer
    else -> MaterialTheme.colorScheme.primaryContainer
}

@Composable
private fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

private fun formatMoney(amount: Double, currency: String): String =
    NumberFormat.getCurrencyInstance(Locale.US)
        .apply { this.currency = Currency.getInstance(currency) }
        .format(amount)

@Composable
private fun formatDate(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> stringResource(R.string.date_today)
        today.minusDays(1) -> stringResource(R.string.date_yesterday)
        else -> date.format(
            DateTimeFormatter.ofPattern(stringResource(R.string.date_pattern), currentLocale())
        )
    }
}

// Previews turn dynamic color off so they show the D4 brand colors.

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    Lab4Theme(dynamicColor = false) {
        DashboardScreen(sampleExpenses, null, {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DashboardDarkPreview() {
    Lab4Theme(dynamicColor = false) {
        DashboardScreen(sampleExpenses, sampleExpenses.first(), {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, locale = "km")
@Composable
fun DashboardKhmerPreview() {
    Lab4Theme(dynamicColor = false) {
        DashboardScreen(sampleExpenses, null, {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardEmptyPreview() {
    Lab4Theme(dynamicColor = false) {
        DashboardScreen(emptyList(), null, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 380)
@Composable
fun DashboardLandscapePreview() {
    Lab4Theme(dynamicColor = false) {
        DashboardScreen(sampleExpenses, null, {}, {}, {})
    }
}
