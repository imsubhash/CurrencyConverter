package com.subhash.currencyconverter.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subhash.currencyconverter.domain.usecase.ConvertCurrencyUseCase
import com.subhash.currencyconverter.domain.usecase.GetCurrenciesUseCase
import com.subhash.currencyconverter.domain.model.ConversionResult
import com.subhash.currencyconverter.domain.model.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getCurrenciesUseCase: GetCurrenciesUseCase,
    private val convertCurrencyUseCase: ConvertCurrencyUseCase
) : ViewModel() {

    private val _currencies = MutableLiveData<List<Currency>>()
    val currencies: LiveData<List<Currency>> = _currencies

    private val _conversionResults = MutableLiveData<List<ConversionResult>>()
    val conversionResults: LiveData<List<ConversionResult>> = _conversionResults

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    init {
        loadCurrencies()
    }

    private fun loadCurrencies() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val currencies = getCurrenciesUseCase()
                _currencies.value = currencies
            } catch (e: Exception) {
                _error.value = "Failed to load currencies: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun convertCurrency(amount: Double, fromCurrency: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val currencies = _currencies.value ?: return@launch
                val results = convertCurrencyUseCase(amount, fromCurrency, currencies)
                _conversionResults.value = results
            } catch (e: Exception) {
                _error.value = "Failed to convert currency: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }
}