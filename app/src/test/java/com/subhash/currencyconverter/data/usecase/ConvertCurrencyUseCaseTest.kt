package com.subhash.currencyconverter.data.usecase

import com.google.common.truth.Truth.assertThat
import com.subhash.currencyconverter.data.local.entity.ExchangeRateEntity
import com.subhash.currencyconverter.data.repository.CurrencyRepositoryImpl
import com.subhash.currencyconverter.domain.model.Currency
import com.subhash.currencyconverter.domain.usecase.ConvertCurrencyUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class ConvertCurrencyUseCaseTest {

    @Mock
    private lateinit var repository: CurrencyRepositoryImpl

    private lateinit var useCase: ConvertCurrencyUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        useCase = ConvertCurrencyUseCase(repository)
    }

    @Test
    fun `invoke should convert USD to other currencies correctly`() = runTest {
        // Given
        val amount = 100.0
        val fromCurrency = "USD"
        val toCurrencies = listOf(
            Currency("EUR", "Euro"),
            Currency("GBP", "British Pound Sterling")
        )
        val rates = listOf(
            ExchangeRateEntity("USD", 1.0, System.currentTimeMillis()),
            ExchangeRateEntity("EUR", 0.85, System.currentTimeMillis()),
            ExchangeRateEntity("GBP", 0.75, System.currentTimeMillis())
        )
        whenever(repository.getExchangeRates()).thenReturn(rates)

        // When
        val result = useCase(amount, fromCurrency, toCurrencies)

        // Then
        assertThat(result).hasSize(2)
        assertThat(result[0].currency.code).isEqualTo("EUR")
        assertThat(result[0].amount).isWithin(0.01).of(85.0)
        assertThat(result[1].currency.code).isEqualTo("GBP")
        assertThat(result[1].amount).isWithin(0.01).of(75.0)
    }

    @Test
    fun `invoke should convert non-USD to other currencies correctly`() = runTest {
        // Given
        val amount = 100.0
        val fromCurrency = "EUR"
        val toCurrencies = listOf(
            Currency("USD", "United States Dollar"),
            Currency("GBP", "British Pound Sterling")
        )
        val rates = listOf(
            ExchangeRateEntity("USD", 1.0, System.currentTimeMillis()),
            ExchangeRateEntity("EUR", 0.85, System.currentTimeMillis()),
            ExchangeRateEntity("GBP", 0.75, System.currentTimeMillis())
        )
        whenever(repository.getExchangeRates()).thenReturn(rates)

        // When
        val result = useCase(amount, fromCurrency, toCurrencies)

        // Then
        assertThat(result).hasSize(2)
        // EUR to USD: 100 / 0.85 = 117.65
        assertThat(result[0].amount).isWithin(0.01).of(117.65)
        // EUR to GBP: (100 / 0.85) * 0.75 = 88.24
        assertThat(result[1].amount).isWithin(0.01).of(88.24)
    }

    @Test
    fun `invoke should return same amount for same currency conversion`() = runTest {
        // Given
        val amount = 100.0
        val fromCurrency = "USD"
        val toCurrencies = listOf(Currency("USD", "United States Dollar"))
        val rates = listOf(ExchangeRateEntity("USD", 1.0, System.currentTimeMillis()))
        whenever(repository.getExchangeRates()).thenReturn(rates)

        // When
        val result = useCase(amount, fromCurrency, toCurrencies)

        // Then
        assertThat(result).hasSize(1)
        assertThat(result[0].amount).isEqualTo(100.0)
    }

    @Test
    fun `invoke should handle missing exchange rates with default rate of 1_0`() = runTest {
        // Given
        val amount = 100.0
        val fromCurrency = "USD"
        val toCurrencies = listOf(Currency("XYZ", "Unknown Currency"))
        val rates = listOf(ExchangeRateEntity("USD", 1.0, System.currentTimeMillis()))
        whenever(repository.getExchangeRates()).thenReturn(rates)

        // When
        val result = useCase(amount, fromCurrency, toCurrencies)

        // Then
        assertThat(result).hasSize(1)
        assertThat(result[0].amount).isEqualTo(100.0) // Default rate of 1.0
    }
}