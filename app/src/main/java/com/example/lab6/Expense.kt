package com.example.lab6

import java.time.LocalDate
import java.util.UUID

data class Expense(
    val id: String,           // UUID.randomUUID().toString()
    val amount: Double,
    val currency: String,     // "KHR" or "USD"
    val category: String,
    val date: LocalDate,
    val remark: String? = null,
)

object Currencies {
    const val KHR = "KHR"
    const val USD = "USD"
    val all = listOf(KHR, USD)
}

// The one fixed exchange rate used for every total: 1 USD = 4,000 KHR.
const val KHR_PER_USD = 4_000.0

/** This expense in KHR, so KHR and USD expenses can be added together. */
fun Expense.amountInKhr(): Double =
    if (currency == Currencies.USD) amount * KHR_PER_USD else amount

// The category is stored as a plain String; these are the keys the app knows about.
object Categories {
    const val FOOD = "Food"
    const val COFFEE = "Coffee"
    const val TRANSPORT = "Transport"
    const val SHOPPING = "Shopping"
    const val BILLS = "Bills"

    // The order used by the form picker and the dashboard filter.
    val all = listOf(FOOD, COFFEE, TRANSPORT, SHOPPING, BILLS)
}

fun newExpenseId(): String = UUID.randomUUID().toString()

private val today: LocalDate = LocalDate.now()

// Days before today, but never earlier than the 1st, so these always count as "this month".
private fun thisMonth(daysAgo: Long): LocalDate =
    maxOf(today.minusDays(daysAgo), today.withDayOfMonth(1))

private fun lastMonth(day: Int): LocalDate = today.minusMonths(1).withDayOfMonth(day)

val sampleExpenses = listOf(
    Expense(newExpenseId(), 10_000.0, Currencies.KHR, Categories.COFFEE, thisMonth(0), "Iced latte before class"),
    Expense(newExpenseId(), 4.75, Currencies.USD, Categories.FOOD, thisMonth(0), "Bai sach chrouk"),
    Expense(newExpenseId(), 6_000.0, Currencies.KHR, Categories.TRANSPORT, thisMonth(0), "PassApp to campus"),
    Expense(newExpenseId(), 18.00, Currencies.USD, Categories.SHOPPING, thisMonth(1), "New notebook and pens"),
    Expense(newExpenseId(), 12_000.0, Currencies.KHR, Categories.FOOD, thisMonth(1)),
    Expense(newExpenseId(), 25.00, Currencies.USD, Categories.BILLS, thisMonth(2), "Phone top-up"),
    Expense(newExpenseId(), 8_000.0, Currencies.KHR, Categories.COFFEE, thisMonth(2)),
    Expense(newExpenseId(), 6.50, Currencies.USD, Categories.FOOD, thisMonth(3), "Lunch with friends"),
    Expense(newExpenseId(), 3.00, Currencies.USD, Categories.TRANSPORT, thisMonth(3)),
    Expense(newExpenseId(), 12.00, Currencies.USD, Categories.BILLS, thisMonth(4), "Internet share"),
    Expense(newExpenseId(), 20_000.0, Currencies.KHR, Categories.FOOD, thisMonth(4)),
    Expense(newExpenseId(), 30.00, Currencies.USD, Categories.SHOPPING, lastMonth(20), "Shoes"),
    Expense(newExpenseId(), 8.00, Currencies.USD, Categories.FOOD, lastMonth(15), "Hot pot"),
)
