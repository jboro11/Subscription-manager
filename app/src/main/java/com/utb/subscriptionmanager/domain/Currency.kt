package com.utb.subscriptionmanager.domain

enum class Currency(val symbol: String) {
    CZK("Kč"),
    EUR("€"),
    USD("$"),
    GBP("£");

    companion object {
        fun fromCode(code: String, fallback: Currency = CZK): Currency =
            entries.firstOrNull { it.name.equals(code, ignoreCase = true) } ?: fallback
    }
}
