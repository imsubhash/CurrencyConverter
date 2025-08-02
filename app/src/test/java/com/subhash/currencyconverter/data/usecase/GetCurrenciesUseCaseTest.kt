package com.subhash.currencyconverter.data.usecase

import com.google.common.truth.Truth.assertThat
import com.subhash.currencyconverter.data.local.entity.CurrencyEntity
import com.subhash.currencyconverter.data.repository.CurrencyRepositoryImpl
import com.subhash.currencyconverter.domain.model.Currency
import com.subhash.currencyconverter.domain.repository.CurrencyRepository
import com.subhash.currencyconverter.domain.usecase.GetCurrenciesUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class GetCurrenciesUseCaseTest {

    @Mock
    private lateinit var repository: CurrencyRepository

    private lateinit var useCase: GetCurrenciesUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        useCase = GetCurrenciesUseCase(repository)
    }

    @Test
    fun `invoke should return mapped currencies from repository`() = runTest {
        // Given
        val currencyEntities = listOf(
            CurrencyEntity("USD", "United States Dollar"),
            CurrencyEntity("EUR", "Euro"),
            CurrencyEntity("GBP", "British Pound Sterling")
        )
        whenever(repository.getCurrencies()).thenReturn(currencyEntities)

        // When
        val result = useCase()

        // Then
        val expected = listOf(
            Currency("USD", "United States Dollar"),
            Currency("EUR", "Euro"),
            Currency("GBP", "British Pound Sterling")
        )
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `invoke should return empty list when repository returns empty list`() = runTest {
        // Given
        whenever(repository.getCurrencies()).thenReturn(emptyList())

        // When
        val result = useCase()

        // Then
        assertThat(result).isEmpty()
    }

    @Test
    fun `invoke should propagate exception from repository`() = runTest {
        // Given
        val exception = RuntimeException("Network error")
        whenever(repository.getCurrencies()).thenThrow(exception)

        // When & Then
        try {
            useCase()
            assert(false) { "Should have thrown exception" }
        } catch (e: Exception) {
            assertThat(e).isEqualTo(exception)
        }
    }
}