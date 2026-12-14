package com.example.lab6

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab6.ui.theme.Lab6Theme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Part 3: the add / edit form. All field state lives in [form]; this screen only shows it
 * and owns whether the "Discard changes?" dialog is open.
 */
@Composable
fun ExpenseFormScreen(
    form: ExpenseFormState,
    onSave: (Expense) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val onBack: () -> Unit = {
        if (form.hasChanges) {
            confirmDiscard = true
        } else {
            onClose()
        }
    }

    // With changes, the phone's Back asks first. With no changes, Back is left to
    // the navigation, which closes the Form at once.
    BackHandler(enabled = form.hasChanges) { confirmDiscard = true }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BackTopBar(
                title = stringResource(if (form.isEditing) R.string.edit_expense else R.string.add_expense),
                onBack = onBack,
            )
        },
        // D8: one wide Save button fixed at the bottom, above the keyboard.
        bottomBar = { SaveBar(enabled = form.canSave, onSave = { onSave(form.toExpense()) }) },
    ) { innerPadding ->
        ExpenseFormFields(form, Modifier.padding(innerPadding))
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text(stringResource(R.string.discard_title)) },
            text = { Text(stringResource(R.string.discard_text)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDiscard = false
                        onClose()
                    },
                ) { Text(stringResource(R.string.discard)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) {
                    Text(stringResource(R.string.keep_editing))
                }
            },
        )
    }
}

@Composable
fun ExpenseFormFields(form: ExpenseFormState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l)),
    ) {
        // Each field sits in a column with its error, so the error grows the column smoothly.
        Column {
            AmountField(
                amountText = form.amountText,
                currency = form.currency,
                isError = form.showAmountError,
                onAmountChange = form::onAmountChange,
                onCurrencyChange = form::onCurrencyChange,
            )
            FieldError(visible = form.showAmountError, message = stringResource(R.string.error_amount))
        }
        Column {
            CategoryPicker(
                selected = form.category,
                isError = form.showCategoryError,
                onPick = form::onCategoryPicked,
                onClosed = form::onCategoryPickerClosed,
            )
            FieldError(visible = form.showCategoryError, message = stringResource(R.string.error_category))
        }
        DateField(date = form.date, onDateChange = form::onDateChange)
        Column {
            RemarkField(
                remark = form.remark,
                isError = form.showRemarkError,
                onRemarkChange = form::onRemarkChange,
            )
            FieldError(visible = form.showRemarkError, message = stringResource(R.string.error_remark))
        }
    }
}

/**
 * The error under a field. It slides in from under the field, and because it also grows
 * from zero height, the fields below move down smoothly instead of jumping.
 */
@Composable
private fun FieldError(visible: Boolean, message: String, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(expandFrom = Alignment.Top) +
            slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = shrinkVertically(shrinkTowards = Alignment.Top) +
            slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.spacing_l),
                end = dimensionResource(R.dimen.spacing_l),
                top = dimensionResource(R.dimen.spacing_xs),
            ),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

// Amount: a number keyboard only, with the KHR / USD choice right next to it.
@Composable
private fun AmountField(
    amountText: String,
    currency: String,
    isError: Boolean,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
    ) {
        OutlinedTextField(
            value = amountText,
            onValueChange = onAmountChange,
            modifier = Modifier.weight(1f),
            label = { Text(stringResource(R.string.field_amount)) },
            isError = isError,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            ),
        )
        CurrencyToggle(selected = currency, onSelect = onCurrencyChange)
    }
}

@Composable
private fun CurrencyToggle(selected: String, onSelect: (String) -> Unit) {
    SingleChoiceSegmentedButtonRow {
        Currencies.all.forEachIndexed { index, currency ->
            SegmentedButton(
                selected = selected == currency,
                onClick = { onSelect(currency) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = Currencies.all.size),
                icon = {},
            ) {
                Text(currency)
            }
        }
    }
}

// D7: a dropdown menu under a read-only field.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPicker(
    selected: String?,
    isError: Boolean,
    onPick: (String) -> Unit,
    onClosed: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val close = {
        expanded = false
        onClosed()
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { open -> if (open) expanded = true else close() },
    ) {
        OutlinedTextField(
            value = selected?.let { "${categoryEmoji(it)}  ${categoryLabel(it)}" } ?: "",
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            label = { Text(stringResource(R.string.field_category)) },
            placeholder = { Text(stringResource(R.string.category_placeholder)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = isError,
            singleLine = true,
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = close) {
            Categories.all.forEach { category ->
                DropdownMenuItem(
                    text = { Text(categoryLabel(category)) },
                    leadingIcon = { Text(categoryEmoji(category)) },
                    onClick = {
                        onPick(category)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

// Date: from a calendar, never typed. Tapping the field or the icon opens the Material picker.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(date: LocalDate, onDateChange: (LocalDate) -> Unit) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) showPicker = true
        }
    }

    OutlinedTextField(
        value = formatFullDate(date),
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = { Text(stringResource(R.string.field_date)) },
        trailingIcon = {
            IconButton(onClick = { showPicker = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = stringResource(R.string.choose_date),
                )
            }
        },
        singleLine = true,
        interactionSource = interactionSource,
    )

    if (showPicker) {
        // The picker works in UTC milliseconds at the start of the day.
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onDateChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// Remark: optional, at most 60 characters. The counter sits in the supporting text.
@Composable
private fun RemarkField(remark: String, isError: Boolean, onRemarkChange: (String) -> Unit) {
    OutlinedTextField(
        value = remark,
        onValueChange = onRemarkChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.field_remark_optional)) },
        isError = isError,
        supportingText = {
            Text(
                text = stringResource(R.string.remark_counter, remark.length, REMARK_MAX_LENGTH),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
            )
        },
        minLines = 2,
        maxLines = 4,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    )
}

// D8: a full-width Save button in the bottom bar. Gray (disabled) until the form is valid.
@Composable
private fun SaveBar(enabled: Boolean, onSave: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Box(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(dimensionResource(R.dimen.spacing_l)),
        ) {
            Button(
                onClick = onSave,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.save_button_height)),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.save))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddFormPreview() {
    Lab6Theme(dynamicColor = false) {
        ExpenseFormScreen(ExpenseFormState.from(null), {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun EditFormPreview() {
    Lab6Theme(dynamicColor = false) {
        ExpenseFormScreen(ExpenseFormState.from(sampleExpenses[1]), {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, locale = "km")
@Composable
fun FormErrorsKhmerPreview() {
    val form = ExpenseFormState.from(null).apply {
        onAmountChange("0")
        onCategoryPickerClosed()
    }
    Lab6Theme(dynamicColor = false) {
        ExpenseFormScreen(form, {}, {})
    }
}
