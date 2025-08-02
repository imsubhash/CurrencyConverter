package com.subhash.currencyconverter.domain.repository

import com.subhash.currencyconverter.data.local.entity.CurrencyEntity
import com.subhash.currencyconverter.data.local.entity.ExchangeRateEntity

interface CurrencyRepository {
    suspend fun getCurrencies(): List<CurrencyEntity>
    suspend fun getExchangeRates(): List<ExchangeRateEntity>
}