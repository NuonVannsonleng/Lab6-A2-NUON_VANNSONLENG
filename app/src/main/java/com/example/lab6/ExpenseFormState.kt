package com.example.lab6

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.util.UUID

const val REMARK_MAX_LENGTH = 60

/** What the form fields hold, as the user sees them. */
data class FormValues(
    val amountText: String,
    val currency: String,
    val category: String?,
    val date: LocalDate,
    val remark: String,
)

/**
 * Part 3: the one state holder for the add / edit form. It keeps the field values, remembers
 * which fields the user has touched (errors only show after that), and checks every rule.
 */
class ExpenseFormState(
    /** null when adding a new expense; the id being edited otherwise. */
    val expenseId: String?,
    private val initial: FormValues,
    current: FormValues = initial,
    amountTouched: Boolean = false,
    categoryTouched: Boolean = false,
    remarkTouched: Boolean = false,
) {
    var amountText by mutableStateOf(current.amountText)
        private set
    var currency by mutableStateOf(current.currency)
        private set
    var category by mutableStateOf(current.category)
        private set
    var date by mutableStateOf(current.date)
        private set
    var remark by mutableStateOf(current.remark)
        private set

    private var amountTouched by mutableStateOf(amountTouched)
    private var categoryTouched by mutableStateOf(categoryTouched)
    private var remarkTouched by mutableStateOf(remarkTouched)

    val isEditing: Boolean get() = expenseId != null

    // The rules.
    private val amount: Double? get() = amountText.toDoubleOrNull()
    val amountValid: Boolean get() = (amount ?: 0.0) > 0.0
    val categoryValid: Boolean get() = category != null
    val remarkValid: Boolean get() = remark.length <= REMARK_MAX_LENGTH

    // An error only shows once the user has typed in (or picked from) that field.
    val showAmountError: Boolean get() = amountTouched && !amountValid
    val showCategoryError: Boolean get() = categoryTouched && !categoryValid
    val showRemarkError: Boolean get() = remarkTouched && !remarkValid

    /** Save stays disabled until every field passes its rule. */
    val canSave: Boolean get() = amountValid && categoryValid && remarkValid

    /** True once any field differs from how the form opened; Back then asks "Discard changes?". */
    val hasChanges: Boolean get() = values() != initial

    fun onAmountChange(text: String) {
        // Digits and one decimal point only, at most two decimals.
        if (!AMOUNT_PATTERN.matches(text)) return
        amountText = text
        amountTouched = true
    }

    fun onCurrencyChange(newCurrency: String) {
        currency = newCurrency
    }

    fun onCategoryPicked(newCategory: String) {
        category = newCategory
        categoryTouched = true
    }

    /** The picker closed; if nothing was picked, "Choose a category" can now show. */
    fun onCategoryPickerClosed() {
        categoryTouched = true
    }

    fun onDateChange(newDate: LocalDate) {
        date = newDate
    }

    fun onRemarkChange(text: String) {
        remark = text
        remarkTouched = true
    }

    /** A new expense gets a new id; an edit keeps its id. Only call when [canSave]. */
    fun toExpense(): Expense = Expense(
        id = expenseId ?: UUID.randomUUID().toString(),
        amount = requireNotNull(amount),
        currency = currency,
        category = requireNotNull(category),
        date = date,
        remark = remark.trim().ifEmpty { null },
    )

    private fun values() = FormValues(amountText, currency, category, date, remark)

    companion object {
        private val AMOUNT_PATTERN = Regex("""^\d{0,9}(\.\d{0,2})?$""")

        /** An empty form for a new expense, or one filled in with [expense] to edit it. */
        fun from(expense: Expense?): ExpenseFormState = ExpenseFormState(
            expenseId = expense?.id,
            initial = FormValues(
                amountText = expense?.amount?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: "",
                currency = expense?.currency ?: Currencies.KHR,
                category = expense?.category,
                date = expense?.date ?: LocalDate.now(),
                remark = expense?.remark ?: "",
            ),
        )

        // Lets rememberSaveable keep what the user typed through a rotation.
        val Saver = listSaver<ExpenseFormState, Any>(
            save = { form ->
                listOf(
                    form.expenseId.orEmpty(),
                    form.initial.amountText, form.initial.currency, form.initial.category.orEmpty(),
                    form.initial.date, form.initial.remark,
                    form.amountText, form.currency, form.category.orEmpty(), form.date, form.remark,
                    form.amountTouched, form.categoryTouched, form.remarkTouched,
                )
            },
            restore = { saved ->
                fun values(start: Int) = FormValues(
                    amountText = saved[start] as String,
                    currency = saved[start + 1] as String,
                    category = (saved[start + 2] as String).ifEmpty { null },
                    date = saved[start + 3] as LocalDate,
                    remark = saved[start + 4] as String,
                )
                ExpenseFormState(
                    expenseId = (saved[0] as String).ifEmpty { null },
                    initial = values(1),
                    current = values(6),
                    amountTouched = saved[11] as Boolean,
                    categoryTouched = saved[12] as Boolean,
                    remarkTouched = saved[13] as Boolean,
                )
            },
        )
    }
}
