package com.example.lab3

import java.time.LocalDate

enum class Category(val label: String, val emoji: String) {
    FOOD("Food", "🍜"),
    COFFEE("Coffee", "☕"),
    TRANSPORT("Transport", "🛵"),
    SHOPPING("Shopping", "🛍️"),
    BILLS("Bills", "💡"),
}

data class Expense(
    val id: Int,
    val amount: Double,
    val currency: String,
    val category: Category,
    val date: LocalDate,
    val remark: String? = null,
)

private val today: LocalDate = LocalDate.now()

// Days before today, but never earlier than the 1st, so these always count as "this month".
private fun thisMonth(daysAgo: Long): LocalDate =
    maxOf(today.minusDays(daysAgo), today.withDayOfMonth(1))

private fun lastMonth(day: Int): LocalDate = today.minusMonths(1).withDayOfMonth(day)

val sampleExpenses = listOf(
    Expense(1, 2.50, "USD", Category.COFFEE, thisMonth(0), "Iced latte before class"),
    Expense(2, 4.75, "USD", Category.FOOD, thisMonth(0), "Bai sach chrouk"),
    Expense(3, 1.50, "USD", Category.TRANSPORT, thisMonth(0), "PassApp to campus"),
    Expense(4, 18.00, "USD", Category.SHOPPING, thisMonth(1), "New notebook and pens"),
    Expense(5, 3.25, "USD", Category.FOOD, thisMonth(1)),
    Expense(6, 25.00, "USD", Category.BILLS, thisMonth(2), "Phone top-up"),
    Expense(7, 2.00, "USD", Category.COFFEE, thisMonth(2)),
    Expense(8, 6.50, "USD", Category.FOOD, thisMonth(3), "Lunch with friends"),
    Expense(9, 3.00, "USD", Category.TRANSPORT, thisMonth(3)),
    Expense(10, 12.00, "USD", Category.BILLS, thisMonth(4), "Internet share"),
    Expense(11, 5.50, "USD", Category.FOOD, thisMonth(4), null),
    Expense(12, 30.00, "USD", Category.SHOPPING, lastMonth(20), "Shoes"),
    Expense(13, 8.00, "USD", Category.FOOD, lastMonth(15), "Hot pot"),
)
