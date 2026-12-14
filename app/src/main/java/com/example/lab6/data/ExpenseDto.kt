package com.example.lab6.data

import com.example.lab6.Expense
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Serializable
data class ExpenseDto(
    val id: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val remark: String? = null,
    val createdDate: String,
)

fun ExpenseDto.toExpense(): Expense {
    val parsedDate = try {
        OffsetDateTime.parse(createdDate).toLocalDate()
    } catch (e: Exception) {
        try {
            LocalDate.parse(createdDate.take(10))
        } catch (e2: Exception) {
            LocalDate.now()
        }
    }
    return Expense(
        id = id,
        amount = amount,
        currency = currency,
        category = category,
        date = parsedDate,
        remark = remark,
    )
}

fun Expense.toDto(): ExpenseDto {
    val isoDate = date.atStartOfDay(ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
    return ExpenseDto(
        id = id,
        amount = amount,
        currency = currency,
        category = category,
        remark = remark,
        createdDate = isoDate,
    )
}
