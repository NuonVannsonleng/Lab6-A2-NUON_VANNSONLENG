package com.example.lab3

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab3.ui.theme.Lab3Theme
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

private val Indigo = Color(0xFF3949AB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(expenses: List<Expense>, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(APP_NAME, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Indigo,
                    titleContentColor = Color.White,
                ),
            )
        },
    ) { innerPadding ->
        ExpenseDashboard(expenses, Modifier.padding(innerPadding))
    }
}

@Composable
fun ExpenseDashboard(expenses: List<Expense>, modifier: Modifier = Modifier) {
    val currentMonth = YearMonth.now()
    val monthExpenses = expenses.filter { YearMonth.from(it.date) == currentMonth }
    val currency = expenses.firstOrNull()?.currency ?: "USD"

    // D1: added up from the list, never typed in.
    val monthTotal = monthExpenses.sumOf { it.amount }
    val categoryTotals = monthExpenses
        .groupBy { it.category }
        .map { (category, items) -> category to items.sumOf { it.amount } }
        .sortedByDescending { it.second }
    val recent = expenses.sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.id })

    BoxWithConstraints(modifier.fillMaxSize().padding(16.dp)) {
        if (maxWidth > maxHeight) {
            // Landscape: summary on the left, list on the right.
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MonthTotalCard(monthTotal, currency, monthExpenses.size, currentMonth)
                    CategorySpending(categoryTotals, currency)
                }
                RecentExpensesList(recent, Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                MonthTotalCard(monthTotal, currency, monthExpenses.size, currentMonth)
                CategorySpending(categoryTotals, currency)
                RecentExpensesList(recent, Modifier.weight(1f))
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
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Indigo),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "This month's total",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = formatMoney(total, currency),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "$count expenses in ${month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))}",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

// D2: horizontal bars, the longest bar is the biggest spending.
@Composable
fun CategorySpending(
    totals: List<Pair<Category, Double>>,
    currency: String,
    modifier: Modifier = Modifier,
) {
    val max = totals.maxOfOrNull { it.second } ?: 0.0
    Card(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Spending by category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (totals.isEmpty()) {
                Text("No spending yet this month", style = MaterialTheme.typography.bodyMedium)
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
private fun CategoryBar(category: Category, amount: Double, fraction: Float, currency: String) {
    Column {
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = "${category.emoji}  ${category.label}",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = formatMoney(amount, currency),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFFE8EAF6))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(categoryColor(category))
            )
        }
    }
}

@Composable
fun RecentExpensesList(expenses: List<Expense>, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Text(
            text = "Recent expenses",
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(expense)
            }
        }
    }
}

// D3: leading emoji icon, two lines (category / date · remark), amount on the right.
@Composable
fun ExpenseRow(expense: Expense, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(categoryColor(expense.category).copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(expense.category.emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = expense.category.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = listOfNotNull(formatDate(expense.date), expense.remark).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "-${formatMoney(expense.amount, expense.currency)}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFC62828),
        )
    }
}

private fun categoryColor(category: Category): Color = when (category) {
    Category.FOOD -> Color(0xFFEF6C00)
    Category.COFFEE -> Color(0xFF6D4C41)
    Category.TRANSPORT -> Color(0xFF1E88E5)
    Category.SHOPPING -> Color(0xFF8E24AA)
    Category.BILLS -> Color(0xFF43A047)
}

private fun formatMoney(amount: Double, currency: String): String =
    NumberFormat.getCurrencyInstance(Locale.US)
        .apply { this.currency = Currency.getInstance(currency) }
        .format(amount)

private fun formatDate(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseRowPreview() {
    Lab3Theme {
        ExpenseRow(sampleExpenses.first())
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    Lab3Theme {
        DashboardScreen(sampleExpenses)
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 380)
@Composable
fun DashboardLandscapePreview() {
    Lab3Theme {
        DashboardScreen(sampleExpenses)
    }
}
