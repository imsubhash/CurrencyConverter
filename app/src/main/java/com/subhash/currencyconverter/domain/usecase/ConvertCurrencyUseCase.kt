package com.subhash.currencyconverter.domain.usecase

import com.subhash.currencyconverter.data.local.entity.ExchangeRateEntity
import com.subhash.currencyconverter.domain.model.ConversionResult
import com.subhash.currencyconverter.domain.model.Currency
import com.subhash.currencyconverter.domain.repository.CurrencyRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConvertCurrencyUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    suspend operator fun invoke(
        amount: Double,
        fromCurrency: String,
        toCurrencies: List<Currency>
    ): List<ConversionResult> {
        val rates = repository.getExchangeRates().associateBy { it.currency }

        return toCurrencies.map { currency ->
            val convertedAmount = convertAmount(amount, fromCurrency, currency.code, rates)
            ConversionResult(currency, convertedAmount)
        }
    }

    private fun convertAmount(
        amount: Double,
        fromCurrency: String,
        toCurrency: String,
        rates: Map<String, ExchangeRateEntity>
    ): Double {
        if (fromCurrency == toCurrency) return amount

        val fromRate = rates[fromCurrency]?.rate ?: 1.0
        val toRate = rates[toCurrency]?.rate ?: 1.0

        val usdAmount = if (fromCurrency == "USD") amount else amount / fromRate
        return if (toCurrency == "USD") usdAmount else usdAmount * toRate
    }
}