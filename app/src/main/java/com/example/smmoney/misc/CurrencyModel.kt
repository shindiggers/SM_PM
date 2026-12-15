package com.example.smmoney.misc

import java.util.Currency
import java.util.Locale

data class CurrencyInfo(
    val code: String,
    val countryName: String,
    val symbol: String,
    val displayText: String
)

object CurrencyModel {

    // Overrides for currencies that are transnational or need clearer country naming
    private val countryOverrides = mapOf(
        "EUR" to "European Union",
        "XAF" to "Central African CFA",
        "XOF" to "West African CFA",
        "XCD" to "East Caribbean",
        "XPF" to "CFP Franc (Pacific)",
        "ANG" to "Netherlands Antilles",
        "USD" to "United States",
        "GBP" to "United Kingdom",
        "AUD" to "Australia",
        "CAD" to "Canada",
        "NZD" to "New Zealand",
        "CHF" to "Switzerland",
        "CNY" to "China",
        "JPY" to "Japan",
        "INR" to "India",
        "HKD" to "Hong Kong",
        "SGD" to "Singapore",
        "KRW" to "South Korea",
        "BRL" to "Brazil",
        "MXN" to "Mexico",
        "ZAR" to "South Africa",
        "RUB" to "Russia",
        "TRY" to "Turkey",
        "SEK" to "Sweden",
        "NOK" to "Norway",
        "DKK" to "Denmark",
        "PLN" to "Poland",
        "AED" to "United Arab Emirates",
        "SAR" to "Saudi Arabia",
        "THB" to "Thailand",
        "IDR" to "Indonesia",
        "MYR" to "Malaysia",
        "PHP" to "Philippines",
        "VND" to "Vietnam",
        "EGP" to "Egypt",
        "ILS" to "Israel",
        "CLP" to "Chile",
        "COP" to "Colombia",
        "ARS" to "Argentina",
        "PEN" to "Peru",
        "CZK" to "Czech Republic",
        "HUF" to "Hungary",
        "RON" to "Romania",
        "BGN" to "Bulgaria",
        "HRK" to "Croatia",
        "ISK" to "Iceland",
        "UAH" to "Ukraine",
        "KZT" to "Kazakhstan",
        "QAR" to "Qatar",
        "KWD" to "Kuwait",
        "OMR" to "Oman",
        "BHD" to "Bahrain",
        "JOD" to "Jordan",
        "LBP" to "Lebanon",
        "MAD" to "Morocco",
        "DZD" to "Algeria",
        "TND" to "Tunisia",
        "NGN" to "Nigeria",
        "KES" to "Kenya",
        "GHS" to "Ghana",
        "PKR" to "Pakistan",
        "BDT" to "Bangladesh",
        "LKR" to "Sri Lanka",
        "NPR" to "Nepal",
        "TWD" to "Taiwan"
    )

    // Pre-computed map of currency code to best matching Locale
    private val currencyToLocaleMap: Map<String, Locale> by lazy {
        val map = mutableMapOf<String, Locale>()
        val locales = Locale.getAvailableLocales()
        for (locale in locales) {
            val country = locale.country
            if (country.isNullOrEmpty()) continue
            try {
                val currency = Currency.getInstance(locale)
                if (currency != null && !map.containsKey(currency.currencyCode)) {
                    map[currency.currencyCode] = locale
                }
            } catch (_: Exception) {
            }
        }
        map
    }

    /**
     * Resolves metadata for a specific 3-letter currency code.
     */
    fun getCurrencyInfo(code: String): CurrencyInfo {
        val trimmedCode = code.trim().uppercase()
        val currency = try {
            Currency.getInstance(trimmedCode)
        } catch (_: Exception) {
            null
        }

        val matchingLocale = currencyToLocaleMap[trimmedCode]

        // Country name: check explicit override, then locale display country, then currency display name
        val countryName = countryOverrides[trimmedCode]
            ?: matchingLocale?.getDisplayCountry(Locale.getDefault())?.takeIf { it.isNotBlank() }
            ?: currency?.getDisplayName(Locale.getDefault())?.takeIf { it.isNotBlank() }
            ?: trimmedCode

        // Symbol resolution: get symbol for matching locale or default
        val symbol = try {
            when {
                matchingLocale != null -> currency?.getSymbol(matchingLocale) ?: currency?.symbol ?: trimmedCode
                else -> currency?.symbol ?: trimmedCode
            }
        } catch (_: Exception) {
            trimmedCode
        }

        // Format: CODE - Country (Symbol)
        val displayText = if (symbol.isNotBlank() && symbol != trimmedCode) {
            "$trimmedCode - $countryName ($symbol)"
        } else {
            "$trimmedCode - $countryName"
        }

        return CurrencyInfo(
            code = trimmedCode,
            countryName = countryName,
            symbol = symbol,
            displayText = displayText
        )
    }

    /**
     * Returns the full list of all available currencies defined in the app.
     */
    val allCurrencies: List<CurrencyInfo> by lazy {
        CurrencyExt.getCurrencies().map { getCurrencyInfo(it) }
    }

    /**
     * Returns the recent currencies based on preferences.
     */
    fun getRecentCurrencies(): List<CurrencyInfo> {
        val recentCodes = CurrencyExt.getRecentCurrencies()
        return recentCodes.map { getCurrencyInfo(it) }
    }

    /**
     * Formats an amount with the native symbol (or code if symbol matches code)
     */
    @JvmStatic
    fun formatAmount(amount: Double, currencyCode: String?, showCents: Boolean = true): String {
        var code = currencyCode
        if (!Prefs.getBooleanPref(Prefs.MULTIPLECURRENCIES) || code.isNullOrBlank() || code == "Blue") {
            code = Prefs.getStringPref(Prefs.HOMECURRENCYCODE)
        }
        if (code.isNullOrBlank() || code == "Blue") {
            code = "USD"
        }
        val trimmedCode = code.trim().uppercase()
        val info = getCurrencyInfo(trimmedCode)

        val numberFormat = java.text.NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            if (showCents) {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            } else {
                maximumFractionDigits = 0
            }
        }

        val formattedNumber = numberFormat.format(kotlin.math.abs(amount))
        val prefix = if (amount < 0) "-" else ""
        val symbolOrCode = if (info.symbol.isNotBlank() && info.symbol != trimmedCode) {
            info.symbol
        } else {
            "$trimmedCode "
        }

        return "$prefix$symbolOrCode$formattedNumber"
    }
}
