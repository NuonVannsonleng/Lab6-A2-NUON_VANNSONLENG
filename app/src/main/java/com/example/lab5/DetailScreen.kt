package com.example.lab5

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab5.ui.theme.Lab5Theme

/**
 * Part 2: one expense. Stateless apart from whether the delete dialog is open;
 * [expense] is null when the expense could not be found.
 */
@Composable
fun DetailScreen(
    expense: Expense?,
    onBack: () -> Unit,
    onEdit: (Expense) -> Unit,
    onDelete: (Expense) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { BackTopBar(title = stringResource(R.string.detail_title), onBack = onBack) },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (expense == null) {
            ExpenseNotFound(Modifier.padding(innerPadding))
        } else {
            ExpenseDetail(
                expense = expense,
                onEdit = { onEdit(expense) },
                onDelete = { confirmDelete = true },
                modifier = Modifier.padding(innerPadding),
            )
        }
    }

    if (confirmDelete && expense != null) {
        DeleteDialog(
            expense = expense,
            onConfirm = {
                confirmDelete = false
                onDelete(expense)
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

// D6: a hero amount on top, then one info row per field, then Edit and Delete.
@Composable
fun ExpenseDetail(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l)),
    ) {
        HeroAmountCard(expense)
        InfoRowsCard(expense)
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m))) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.weight(1f),
                border = BorderStroke(
                    dimensionResource(R.dimen.outline_width),
                    MaterialTheme.colorScheme.error,
                ),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                ButtonContent(R.drawable.ic_delete, stringResource(R.string.delete))
            }
            Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                ButtonContent(R.drawable.ic_edit, stringResource(R.string.edit))
            }
        }
    }
}

@Composable
private fun ButtonContent(icon: Int, label: String) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(ButtonDefaults.IconSize),
    )
    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
    Text(label)
}

@Composable
private fun HeroAmountCard(expense: Expense, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.hero_card_padding)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
        ) {
            CategoryIcon(expense.category)
            Text(
                text = categoryLabel(expense.category),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = formatMoney(expense.amount, expense.currency),
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
            )
            if (expense.currency == Currencies.USD) {
                Text(
                    text = stringResource(R.string.khr_equivalent, formatKhr(expense.amountInKhr())),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun InfoRowsCard(expense: Expense, modifier: Modifier = Modifier) {
    val rows = listOf(
        stringResource(R.string.field_currency) to
            "${expense.currency}${stringResource(R.string.row_separator)}${stringResource(currencyNameRes(expense.currency))}",
        stringResource(R.string.field_category) to
            "${categoryEmoji(expense.category)} ${categoryLabel(expense.category)}",
        stringResource(R.string.field_date) to formatFullDate(expense.date),
        stringResource(R.string.field_remark) to (expense.remark ?: stringResource(R.string.no_remark)),
    )
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = dimensionResource(R.dimen.card_padding))) {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) HorizontalDivider()
                InfoRow(label, value)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spacing_m)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,
        )
    }
}

// Asks first; Cancel changes nothing.
@Composable
private fun DeleteDialog(expense: Expense, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null) },
        title = { Text(stringResource(R.string.delete_dialog_title)) },
        text = {
            Text(
                stringResource(
                    R.string.delete_dialog_text,
                    categoryLabel(expense.category),
                    formatMoney(expense.amount, expense.currency),
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DetailPreview() {
    Lab5Theme(dynamicColor = false) {
        DetailScreen(sampleExpenses[1], {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "km")
@Composable
fun DetailDarkKhmerPreview() {
    Lab5Theme(dynamicColor = false) {
        DetailScreen(sampleExpenses[0], {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DetailNotFoundPreview() {
    Lab5Theme(dynamicColor = false) {
        DetailScreen(null, {}, {}, {})
    }
}
