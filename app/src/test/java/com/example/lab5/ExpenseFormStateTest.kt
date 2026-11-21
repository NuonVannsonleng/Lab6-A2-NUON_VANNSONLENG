package com.example.lab5

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExpenseFormStateTest {

    @Test
    fun newForm_startsEmptyInKhrTodayWithNoErrors() {
        val form = ExpenseFormState.from(null)
        assertEquals("", form.amountText)
        assertEquals(Currencies.KHR, form.currency)
        assertEquals(LocalDate.now(), form.date)
        assertFalse(form.showAmountError)
        assertFalse(form.showCategoryError)
        assertFalse(form.showRemarkError)
        assertFalse(form.canSave)
        assertFalse(form.hasChanges)
    }

    @Test
    fun amount_mustBeMoreThanZero_andErrorShowsOnlyAfterTyping() {
        val form = ExpenseFormState.from(null)
        form.onAmountChange("0")
        assertTrue(form.showAmountError)
        form.onAmountChange("12.5")
        assertFalse(form.showAmountError)
        form.onAmountChange("abc") // not a number: ignored
        assertEquals("12.5", form.amountText)
    }

    @Test
    fun remark_over60Characters_blocksSave() {
        val form = ExpenseFormState.from(null)
        form.onAmountChange("5")
        form.onCategoryPicked(Categories.FOOD)
        assertTrue(form.canSave)
        form.onRemarkChange("x".repeat(61))
        assertTrue(form.showRemarkError)
        assertFalse(form.canSave)
    }

    @Test
    fun closingThePickerWithoutAChoice_showsCategoryError() {
        val form = ExpenseFormState.from(null)
        form.onCategoryPickerClosed()
        assertTrue(form.showCategoryError)
    }

    @Test
    fun newExpense_getsNewId_editKeepsItsId() {
        val added = ExpenseFormState.from(null).apply {
            onAmountChange("5")
            onCategoryPicked(Categories.COFFEE)
        }.toExpense()
        val original = sampleExpenses.first()
        assertNotEquals(original.id, added.id)

        val edit = ExpenseFormState.from(original)
        assertFalse(edit.hasChanges)
        edit.onAmountChange("15000")
        assertTrue(edit.hasChanges)
        val edited = edit.toExpense()
        assertEquals(original.id, edited.id)
        assertEquals(15_000.0, edited.amount, 0.0)
    }

    @Test
    fun usd_countsAtOneFixedRate() {
        val fiveDollars = Expense("id", 5.0, Currencies.USD, Categories.FOOD, LocalDate.now())
        assertEquals(20_000.0, fiveDollars.amountInKhr(), 0.0)
        assertEquals("35,000 ៛", formatKhr(35_000.0))
    }
}
