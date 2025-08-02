package com.subhash.currencyconverter.data.repository

import com.subhash.currencyconverter.data.local.dao.CurrencyDao
import com.subhash.currencyconverter.data.local.dao.ExchangeRateDao
import com.subhash.currencyconverter.data.local.entity.CurrencyEntity
import com.subhash.currencyconverter.data.local.entity.ExchangeRateEntity
import com.subhash.currencyconverter.data.remote.api.OpenExchangeRatesService
import com.subhash.currencyconverter.domain.repository.CurrencyRepository
import com.subhash.currencyconverter.util.APP_ID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrencyRepositoryImpl @Inject constructor(
    private val apiService: OpenExchangeRatesService,
    private val exchangeRateDao: ExchangeRateDao,
    private val currencyDao: CurrencyDao
) : CurrencyRepository {

    private val thirtyMinutesInMillis = 30 * 60 * 1000L

    override suspend fun getCurrencies(): List<CurrencyEntity> {
        val cachedCurrencies = currencyDao.getAllCurrencies()
        if (cachedCurrencies.isNotEmpty()) {
            return cachedCurrencies
        }

        return try {
            val response = apiService.getCurrencies(APP_ID)
            val currencies = response.map { (code, name) ->
                CurrencyEntity(code, name)
            }
            currencyDao.insertCurrencies(currencies)
            currencies
        } catch (e: Exception) {
            cachedCurrencies
        }
    }

    override suspend fun getExchangeRates(): List<ExchangeRateEntity> {
        val lastUpdateTime = exchangeRateDao.getLastUpdateTime()
        val currentTime = System.currentTimeMillis()

        if (lastUpdateTime != null && (currentTime - lastUpdateTime) < thirtyMinutesInMillis) {
            return exchangeRateDao.getAllRates().map { it.toDomain() }
        }

        return try {
            val response = apiService.getLatestRates(APP_ID)
            val rates = response.rates.map { (currency, rate) ->
                ExchangeRateEntity(currency, rate, currentTime)
            }
            exchangeRateDao.deleteAll()
            exchangeRateDao.insertRates(rates)
            rates.map { it.toDomain() }
        } catch (e: Exception) {
            exchangeRateDao.getAllRates().map { it.toDomain() }
        }
    }

    private fun ExchangeRateEntity.toDomain() = ExchangeRateEntity(
        currency = this.currency,
        rate = this.rate,
        timestamp = this.timestamp
    )
}
