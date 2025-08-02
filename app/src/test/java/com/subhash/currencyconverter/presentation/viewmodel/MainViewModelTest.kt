package com.subhash.currencyconverter.presentation.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.subhash.currencyconverter.domain.usecase.ConvertCurrencyUseCase
import com.subhash.currencyconverter.domain.usecase.GetCurrenciesUseCase
import com.subhash.currencyconverter.domain.model.ConversionResult
import com.subhash.currencyconverter.domain.model.Currency
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import kotlinx.coroutines.test.StandardTestDispatcher

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var testScope: TestScope

    @Mock
    private lateinit var getCurrenciesUseCase: GetCurrenciesUseCase

    @Mock
    private lateinit var convertCurrencyUseCase: ConvertCurrencyUseCase

    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)

        val dispatcher = StandardTestDispatcher()
        testScope = TestScope(dispatcher)

        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init should load currencies successfully`() = testScope.runTest {
        // Given
        val currencies = listOf(
            Currency("USD", "United States Dollar"),
            Currency("EUR", "Euro")
        )
        whenever(getCurrenciesUseCase()).thenReturn(currencies)

        // When
        viewModel = MainViewModel(getCurrenciesUseCase, convertCurrencyUseCase)
        advanceUntilIdle()

        // Then
        assertThat(viewModel.currencies.value).isEqualTo(currencies)
        assertThat(viewModel.loading.value).isFalse()
    }

    @Test
    fun `init should handle error when loading currencies fails`() = testScope.runTest {
        // Given
        val errorMessage = "Network error"
        whenever(getCurrenciesUseCase()).thenThrow(RuntimeException(errorMessage))

        // When
        viewModel = MainViewModel(getCurrenciesUseCase, convertCurrencyUseCase)
        advanceUntilIdle()

        // Then
        assertThat(viewModel.error.value).contains(errorMessage)
        assertThat(viewModel.loading.value).isFalse()
    }

    @Test
    fun `convertCurrency should update conversion results successfully`() = testScope.runTest {
        // Given
        val currencies = listOf(Currency("USD", "United States Dollar"))
        val conversionResults = listOf(
            ConversionResult(Currency("EUR", "Euro"), 85.0)
        )
        whenever(getCurrenciesUseCase()).thenReturn(currencies)
        whenever(convertCurrencyUseCase(100.0, "USD", currencies)).thenReturn(conversionResults)

        viewModel = MainViewModel(getCurrenciesUseCase, convertCurrencyUseCase)
        advanceUntilIdle()

        // When
        viewModel.convertCurrency(100.0, "USD")
        advanceUntilIdle()

        // Then
        assertThat(viewModel.conversionResults.value).isEqualTo(conversionResults)
        assertThat(viewModel.loading.value).isFalse()
    }

    @Test
    fun `convertCurrency should handle error when conversion fails`() = testScope.runTest {
        // Given
        val currencies = listOf(Currency("USD", "United States Dollar"))
        val errorMessage = "Conversion failed"
        whenever(getCurrenciesUseCase()).thenReturn(currencies)
        whenever(convertCurrencyUseCase(100.0, "USD", currencies)).thenThrow(RuntimeException(errorMessage))

        viewModel = MainViewModel(getCurrenciesUseCase, convertCurrencyUseCase)
        advanceUntilIdle()

        // When
        viewModel.convertCurrency(100.0, "USD")
        advanceUntilIdle()

        // Then
        assertThat(viewModel.error.value).contains(errorMessage)
        assertThat(viewModel.loading.value).isFalse()
    }

    @Test
    fun `convertCurrency should not proceed when currencies are null`() = testScope.runTest {
        // Given
        whenever(getCurrenciesUseCase()).thenReturn(emptyList())
        viewModel = MainViewModel(getCurrenciesUseCase, convertCurrencyUseCase)
        advanceUntilIdle()

        // When
        viewModel.convertCurrency(100.0, "USD")
        advanceUntilIdle()

        // Then
        assertThat(viewModel.conversionResults.value).isNull()
    }
}
