package com.example.lab6

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

// Labels, icons and number/date formats shared by the Dashboard, Detail and Form screens.

@StringRes
fun categoryLabelRes(category: String): Int? = when (category) {
    Categories.FOOD -> R.string.category_food
    Categories.COFFEE -> R.string.category_coffee
    Categories.TRANSPORT -> R.string.category_transport
    Categories.SHOPPING -> R.string.category_shopping
    Categories.BILLS -> R.string.category_bills
    else -> null
}

// Known categories are translated; anything else is shown as stored.
@Composable
fun categoryLabel(category: String): String =
    categoryLabelRes(category)?.let { stringResource(it) } ?: category

fun categoryEmoji(category: String): String = when (category) {
    Categories.FOOD -> "🍜"
    Categories.COFFEE -> "☕"
    Categories.TRANSPORT -> "🛵"
    Categories.SHOPPING -> "🛍️"
    Categories.BILLS -> "💡"
    else -> "🧾"
}

@Composable
fun categoryContainerColor(category: String): Color = when (category) {
    Categories.FOOD, Categories.SHOPPING -> MaterialTheme.colorScheme.tertiaryContainer
    Categories.COFFEE, Categories.BILLS -> MaterialTheme.colorScheme.secondaryContainer
    else -> MaterialTheme.colorScheme.primaryContainer
}

@StringRes
fun currencyNameRes(currency: String): Int =
    if (currency == Currencies.USD) R.string.currency_usd_name else R.string.currency_khr_name

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/** KHR has no cents: "35,000 ៛". USD keeps two decimals: "$4.75". */
fun formatMoney(amount: Double, currency: String): String =
    if (currency == Currencies.KHR) {
        formatKhr(amount)
    } else {
        NumberFormat.getCurrencyInstance(Locale.US)
            .apply { this.currency = Currency.getInstance(currency) }
            .format(amount)
    }

fun formatKhr(amount: Double): String =
    NumberFormat.getNumberInstance(Locale.US)
        .apply { maximumFractionDigits = 0 }
        .format(amount) + " ៛"

/** "Today", "Yesterday", or a short date such as "Sat, Nov 21". */
@Composable
fun formatDate(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> stringResource(R.string.date_today)
        today.minusDays(1) -> stringResource(R.string.date_yesterday)
        else -> date.format(
            DateTimeFormatter.ofPattern(stringResource(R.string.date_pattern), currentLocale())
        )
    }
}

/** The whole date, for the Detail screen and the Form: "Saturday, 21 November 2026". */
@Composable
fun formatFullDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(stringResource(R.string.date_full_pattern), currentLocale()))
