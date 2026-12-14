package com.example.lab5

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab5.ui.DashboardUiState
import com.example.lab5.ui.theme.Lab5Theme
import java.time.YearMonth

// How long the total takes to count to a new value (Part 5: about half a second).
private const val TOTAL_COUNT_MILLIS = 500

/**
 * Stateless: the UI state, the chosen filter and the events come in as parameters; the state lives in
 * the ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    selectedCategory: String?,
    onSelectCategory: (String?) -> Unit,
    onOpenExpense: (Expense) -> Unit,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    totalCountReady: Boolean = true,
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
        // D5: the floating action button opens the empty Form.
        floatingActionButton = {
            if (uiState is DashboardUiState.Success) {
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
            }
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (uiState) {
            is DashboardUiState.Loading -> {
                LoadingView(Modifier.padding(innerPadding))
            }
            is DashboardUiState.Error -> {
                ErrorView(
                    message = uiState.message,
                    onRetry = onRetry,
                    modifier = Modifier.padding(innerPadding),
                )
            }
            is DashboardUiState.Success -> {
                ExpenseDashboard(
                    expenses = uiState.expenses,
                    selectedCategory = selectedCategory,
                    onSelectCategory = onSelectCategory,
                    onOpenExpense = onOpenExpense,
                    onDeleteExpense = onDeleteExpense,
                    totalCountReady = totalCountReady,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

// D10: Loading View while list loads
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.loading_expenses),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// D11: Error View with Retry button when loading fails
@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.hero_card_padding)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
            ) {
                Text(
                    text = "⚠️",
                    style = MaterialTheme.typography.displayMedium,
                )
                Text(
                    text = stringResource(R.string.error_loading_title),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}

@Composable
fun ExpenseDashboard(
    expenses: List<Expense>,
    selectedCategory: String?,
    onSelectCategory: (String?) -> Unit,
    onOpenExpense: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier,
    totalCountReady: Boolean = true,
) {
    // Part 4: the filtered list is a plain val worked out from the list and the filter
    // on every recomposition — no second copy of the list in state.
    val visibleExpenses =
        if (selectedCategory == null) expenses else expenses.filter { it.category == selectedCategory }

    // Part 5: the total adds up only what the list shows, in KHR.
    val totalKhr = visibleExpenses.sumOf { it.amountInKhr() }

    // Spending by category stays a this-month overview of every category.
    val currentMonth = YearMonth.now()
    val categoryTotals = expenses
        .filter { YearMonth.from(it.date) == currentMonth }
        .groupBy { it.category }
        .map { (category, items) -> category to items.sumOf { it.amountInKhr() } }
        .sortedByDescending { it.second }

    // Newest date first; within the same day, the most recently added first.
    val recent = visibleExpenses.asReversed().sortedByDescending { it.date }

    val spacing = dimensionResource(R.dimen.spacing_l)
    val screenPadding = dimensionResource(R.dimen.screen_padding)

    val filter: @Composable () -> Unit = {
        CategoryFilterRow(selected = selectedCategory, onSelect = onSelectCategory)
    }
    val total: @Composable () -> Unit = {
        TotalCard(
            totalKhr = totalKhr,
            count = visibleExpenses.size,
            category = selectedCategory,
            countReady = totalCountReady,
        )
    }
    // Shown instead of the list when there is nothing to show.
    val emptyMessage: @Composable (Modifier) -> Unit = { messageModifier ->
        if (expenses.isEmpty()) {
            EmptyMessage(
                title = stringResource(R.string.empty_title),
                hint = stringResource(R.string.empty_hint),
                modifier = messageModifier,
            )
        } else {
            EmptyMessage(
                title = stringResource(R.string.filter_empty_title, categoryLabel(selectedCategory.orEmpty())),
                hint = stringResource(R.string.filter_empty_hint),
                modifier = messageModifier,
            )
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            // Landscape: filter and summary on the left, list on the right.
            Row(
                modifier = Modifier.padding(screenPadding),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    filter()
                    total()
                    CategorySpending(categoryTotals)
                }
                if (recent.isEmpty()) {
                    emptyMessage(Modifier.weight(1f))
                } else {
                    RecentExpensesList(recent, onOpenExpense, onDeleteExpense, Modifier.weight(1f))
                }
            }
        } else {
            // Portrait: the whole screen scrolls as one list, so the expenses get all the room
            // once the summary cards scroll away.
            val cardColor = MaterialTheme.colorScheme.surfaceContainerHighest
            val cardShape = MaterialTheme.shapes.medium
            val rowPadding = dimensionResource(R.dimen.card_padding)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = screenPadding,
                    end = screenPadding,
                    top = screenPadding,
                    bottom = dimensionResource(R.dimen.list_bottom_padding),
                ),
            ) {
                item(key = "filter") {
                    filter()
                    Spacer(Modifier.height(spacing))
                }
                item(key = "total") {
                    total()
                    Spacer(Modifier.height(spacing))
                }
                item(key = "categories") {
                    CategorySpending(categoryTotals)
                    Spacer(Modifier.height(spacing))
                }
                if (recent.isEmpty()) {
                    item(key = "empty") { emptyMessage(Modifier) }
                } else {
                    // The rows below are drawn as one card: rounded on top, rows, rounded on the bottom.
                    item(key = "recent_header") {
                        Text(
                            text = stringResource(R.string.recent_title),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    cardColor,
                                    cardShape.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
                                )
                                .padding(start = rowPadding, end = rowPadding, top = rowPadding, bottom = dimensionResource(R.dimen.spacing_s)),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    items(recent, key = { it.id }) { expense ->
                        ExpenseRow(
                            expense = expense,
                            onOpen = { onOpenExpense(expense) },
                            onDelete = { onDeleteExpense(expense) },
                            modifier = Modifier.background(cardColor),
                        )
                    }
                    item(key = "recent_footer") {
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.spacing_s))
                                .background(
                                    cardColor,
                                    cardShape.copy(topStart = CornerSize(0), topEnd = CornerSize(0)),
                                )
                        )
                    }
                }
            }
        }
    }
}

// D9: a row of filter chips — "All" and each of my categories. Exactly one is selected.
@Composable
fun CategoryFilterRow(
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
    ) {
        item {
            FilterChoiceChip(
                label = stringResource(R.string.filter_all),
                selected = selected == null,
                onClick = { onSelect(null) },
            )
        }
        items(Categories.all) { category ->
            FilterChoiceChip(
                label = "${categoryEmoji(category)} ${categoryLabel(category)}",
                selected = selected == category,
                onClick = { onSelect(category) },
            )
        }
    }
}

@Composable
private fun FilterChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}

// D1: summary card with a hero number. Part 5: the number counts to each new total.
@Composable
fun TotalCard(
    totalKhr: Double,
    count: Int,
    category: String?,
    modifier: Modifier = Modifier,
    countReady: Boolean = true,
) {
    // The total the number is heading for. rememberSaveable keeps it while the Dashboard sits
    // under the Detail or the Form, so after a save or a delete it counts from the old total.
    var target by rememberSaveable { mutableFloatStateOf(totalKhr.toFloat()) }
    LaunchedEffect(totalKhr, countReady) {
        // Wait until the screen has finished sliding in, so the count can be seen.
        if (countReady) target = totalKhr.toFloat()
    }
    // With "Remove animations" on, the animation has no duration and the total changes at once.
    val shownTotal by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = TOTAL_COUNT_MILLIS),
        label = "total",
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
                text = if (category == null) {
                    stringResource(R.string.total_title_all)
                } else {
                    stringResource(R.string.total_title_category, categoryLabel(category))
                },
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = formatKhr(shownTotal.toDouble()),
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = pluralStringResource(R.plurals.total_count, count, count) +
                    stringResource(R.string.row_separator) +
                    stringResource(R.string.rate_note, formatKhr(KHR_PER_USD)),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

// D2: horizontal bars, the longest bar is the biggest spending (this month, in KHR).
@Composable
fun CategorySpending(
    totals: List<Pair<String, Double>>,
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
                    amountKhr = amount,
                    fraction = if (max > 0) (amount / max).toFloat() else 0f,
                )
            }
        }
    }
}

@Composable
private fun CategoryBar(category: String, amountKhr: Double, fraction: Float) {
    val corner = RoundedCornerShape(dimensionResource(R.dimen.category_bar_corner))
    Column {
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = "${categoryEmoji(category)}  ${categoryLabel(category)}",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = formatKhr(amountKhr),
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
    onOpenExpense: (Expense) -> Unit,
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
                ExpenseRow(
                    expense = expense,
                    onOpen = { onOpenExpense(expense) },
                    onDelete = { onDeleteExpense(expense) },
                )
            }
        }
    }
}

// Replaces the recent expenses list when there is nothing to show.
@Composable
fun EmptyMessage(title: String, hint: String, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.hero_card_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// D3: leading emoji icon, two lines (category / date · remark), amount, then delete on the right.
// Tapping the row opens the Detail screen.
@Composable
fun ExpenseRow(
    expense: Expense,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = stringResource(R.string.open_expense), onClick = onOpen)
            .padding(
                start = dimensionResource(R.dimen.spacing_l),
                end = dimensionResource(R.dimen.spacing_xs),
                top = dimensionResource(R.dimen.row_padding_vertical),
                bottom = dimensionResource(R.dimen.row_padding_vertical),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIcon(expense.category)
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

@Composable
fun CategoryIcon(category: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(dimensionResource(R.dimen.category_icon_size))
            .clip(CircleShape)
            .background(categoryContainerColor(category)),
        contentAlignment = Alignment.Center,
    ) {
        Text(categoryEmoji(category), style = MaterialTheme.typography.titleLarge)
    }
}

// One snackbar host shared by every screen: "Expense saved" and "… deleted / Undo".
@Composable
fun AppSnackbarHost(hostState: SnackbarHostState) {
    SnackbarHost(hostState) { data ->
        Snackbar(data, modifier = Modifier.padding(dimensionResource(R.dimen.spacing_l)))
    }
}

// Previews turn dynamic color off so they show the D4 brand colors.

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    Lab5Theme(dynamicColor = false) {
        DashboardScreen(DashboardUiState.Success(sampleExpenses), null, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DashboardDarkPreview() {
    Lab5Theme(dynamicColor = false) {
        DashboardScreen(DashboardUiState.Success(sampleExpenses), Categories.FOOD, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, locale = "km")
@Composable
fun DashboardKhmerPreview() {
    Lab5Theme(dynamicColor = false) {
        DashboardScreen(DashboardUiState.Success(sampleExpenses), null, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardEmptyPreview() {
    Lab5Theme(dynamicColor = false) {
        DashboardScreen(DashboardUiState.Success(emptyList()), null, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 380)
@Composable
fun DashboardLandscapePreview() {
    Lab5Theme(dynamicColor = false) {
        DashboardScreen(DashboardUiState.Success(sampleExpenses), Categories.COFFEE, {}, {}, {}, {}, {})
    }
}
