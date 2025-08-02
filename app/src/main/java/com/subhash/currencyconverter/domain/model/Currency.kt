package com.subhash.currencyconverter.domain.model

data class Currency(
    val code: String,
    val name: String
) {
    override fun toString(): String = "$code - $name"
}

data class ConversionResult(
    val currency: Currency,
    val amount: Double
)