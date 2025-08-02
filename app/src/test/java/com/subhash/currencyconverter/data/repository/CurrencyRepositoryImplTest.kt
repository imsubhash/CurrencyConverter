package com.subhash.currencyconverter.data.repository

import com.google.common.truth.Truth.assertThat
import com.subhash.currencyconverter.data.local.dao.CurrencyDao
import com.subhash.currencyconverter.data.local.dao.ExchangeRateDao
import com.subhash.currencyconverter.data.local.entity.CurrencyEntity
import com.subhash.currencyconverter.data.local.entity.ExchangeRateEntity
import com.subhash.currencyconverter.data.remote.api.OpenExchangeRatesService
import com.subhash.currencyconverter.data.remote.model.ExchangeRatesResponse
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class CurrencyRepositoryImplTest {

    @Mock
    private lateinit var apiService: OpenExchangeRatesService

    @Mock
    private lateinit var exchangeRateDao: ExchangeRateDao

    @Mock
    private lateinit var currencyDao: CurrencyDao

    private lateinit var repository: CurrencyRepositoryImpl

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = CurrencyRepositoryImpl(apiService, exchangeRateDao, currencyDao)
    }

    @Test
    fun `getCurrencies should return cached currencies when available`() = runTest {
        // Given
        val cachedCurrencies = listOf(
            CurrencyEntity("USD", "United States Dollar"),
            CurrencyEntity("EUR", "Euro")
        )
        whenever(currencyDao.getAllCurrencies()).thenReturn(cachedCurrencies)

        // When
        val result = repository.getCurrencies()

        // Then
        assertThat(result).isEqualTo(cachedCurrencies)
        verify(apiService, never()).getCurrencies(any())
    }

    @Test
    fun `getCurrencies should fetch from API when cache is empty`() = runTest {
        // Given
        val apiResponse = mapOf(
            "USD" to "United States Dollar",
            "EUR" to "Euro"
        )
        whenever(currencyDao.getAllCurrencies()).thenReturn(emptyList())
        whenever(apiService.getCurrencies(any())).thenReturn(apiResponse)

        // When
        val result = repository.getCurrencies()

        // Then
        verify(apiService).getCurrencies(any())
        verify(currencyDao).insertCurrencies(any())
        assertThat(result).hasSize(2)
    }

    @Test
    fun `getExchangeRates should return cached rates when less than 30 minutes old`() = runTest {
        // Given
        val currentTime = System.currentTimeMillis()
        val cachedRates = listOf(
            ExchangeRateEntity("USD", 1.0, currentTime - 1000) // 1 second ago
        )
        whenever(exchangeRateDao.getLastUpdateTime()).thenReturn(currentTime - 1000)
        whenever(exchangeRateDao.getAllRates()).thenReturn(cachedRates)

        // When
        val result = repository.getExchangeRates()

        // Then
        assertThat(result).isEqualTo(cachedRates)
        verify(apiService, never()).getLatestRates(any())
    }

    @Test
    fun `getExchangeRates should fetch from API when cache is older than 30 minutes`() = runTest {
        // Given
        val currentTime = System.currentTimeMillis()
        val oldTime = currentTime - (31 * 60 * 1000) // 31 minutes ago
        val apiResponse = ExchangeRatesResponse(
            disclaimer = "test",
            license = "test",
            timestamp = currentTime,
            base = "USD",
            rates = mapOf("EUR" to 0.85, "GBP" to 0.75)
        )
        whenever(exchangeRateDao.getLastUpdateTime()).thenReturn(oldTime)
        whenever(apiService.getLatestRates(any())).thenReturn(apiResponse)

        // When
        val result = repository.getExchangeRates()

        // Then
        verify(apiService).getLatestRates(any())
        verify(exchangeRateDao).deleteAll()
        verify(exchangeRateDao).insertRates(any())
        assertThat(result).hasSize(2)
    }

    @Test
    fun `getExchangeRates should return cached data when API fails`() = runTest {
        // Given
        val currentTime = System.currentTimeMillis()
        val oldTime = currentTime - (31 * 60 * 1000)
        val cachedRates = listOf(ExchangeRateEntity("USD", 1.0, oldTime))
        whenever(exchangeRateDao.getLastUpdateTime()).thenReturn(oldTime)
        whenever(apiService.getLatestRates(any())).thenThrow(RuntimeException("Network error"))
        whenever(exchangeRateDao.getAllRates()).thenReturn(cachedRates)

        // When
        val result = repository.getExchangeRates()

        // Then
        assertThat(result).isEqualTo(cachedRates)
    }
}
