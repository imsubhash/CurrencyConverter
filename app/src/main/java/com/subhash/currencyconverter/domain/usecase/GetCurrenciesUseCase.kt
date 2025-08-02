package com.subhash.currencyconverter.domain.usecase

import com.subhash.currencyconverter.domain.model.Currency
import com.subhash.currencyconverter.domain.repository.CurrencyRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetCurrenciesUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    suspend operator fun invoke(): List<Currency> {
        return repository.getCurrencies().map { entity ->
            Currency(entity.code, entity.name)
        }
    }
}