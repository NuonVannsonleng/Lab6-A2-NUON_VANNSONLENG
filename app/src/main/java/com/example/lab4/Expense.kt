package com.example.lab4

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

// The category is stored as a plain String; these are the keys the app knows about.
object Categories {
    const val FOOD = "Food"
    const val COFFEE = "Coffee"
    const val TRANSPORT = "Transport"
    const val SHOPPING = "Shopping"
    const val BILLS = "Bills"
}

private fun newId(): String = UUID.randomUUID().toString()

private val today: LocalDate = LocalDate.now()

// Days before today, but never earlier than the 1st, so these always count as "this month".
private fun thisMonth(daysAgo: Long): LocalDate =
    maxOf(today.minusDays(daysAgo), today.withDayOfMonth(1))

private fun lastMonth(day: Int): LocalDate = today.minusMonths(1).withDayOfMonth(day)

val sampleExpenses = listOf(
    Expense(newId(), 2.50, "USD", Categories.COFFEE, thisMonth(0), "Iced latte before class"),
    Expense(newId(), 4.75, "USD", Categories.FOOD, thisMonth(0), "Bai sach chrouk"),
    Expense(newId(), 1.50, "USD", Categories.TRANSPORT, thisMonth(0), "PassApp to campus"),
    Expense(newId(), 18.00, "USD", Categories.SHOPPING, thisMonth(1), "New notebook and pens"),
    Expense(newId(), 3.25, "USD", Categories.FOOD, thisMonth(1)),
    Expense(newId(), 25.00, "USD", Categories.BILLS, thisMonth(2), "Phone top-up"),
    Expense(newId(), 2.00, "USD", Categories.COFFEE, thisMonth(2)),
    Expense(newId(), 6.50, "USD", Categories.FOOD, thisMonth(3), "Lunch with friends"),
    Expense(newId(), 3.00, "USD", Categories.TRANSPORT, thisMonth(3)),
    Expense(newId(), 12.00, "USD", Categories.BILLS, thisMonth(4), "Internet share"),
    Expense(newId(), 5.50, "USD", Categories.FOOD, thisMonth(4)),
    Expense(newId(), 30.00, "USD", Categories.SHOPPING, lastMonth(20), "Shoes"),
    Expense(newId(), 8.00, "USD", Categories.FOOD, lastMonth(15), "Hot pot"),
)

private val quickAddTemplates = listOf(
    Categories.COFFEE to 1.75,
    Categories.FOOD to 3.50,
    Categories.TRANSPORT to 2.00,
    Categories.SHOPPING to 9.90,
    Categories.BILLS to 5.00,
)

// D5: each press of the add button creates one sample expense, dated today.
fun newSampleExpense(): Expense {
    val (category, amount) = quickAddTemplates.random()
    return Expense(
        id = newId(),
        amount = amount,
        currency = "USD",
        category = category,
        date = LocalDate.now(),
    )
}
