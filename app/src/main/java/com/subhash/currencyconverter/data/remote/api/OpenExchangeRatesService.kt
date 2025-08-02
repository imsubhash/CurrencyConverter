package com.subhash.currencyconverter.data.remote.api

import com.subhash.currencyconverter.data.remote.model.ExchangeRatesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenExchangeRatesService {

    @GET("latest.json")
    suspend fun getLatestRates(
        @Query("app_id") appId: String
    ): ExchangeRatesResponse

    @GET("currencies.json")
    suspend fun getCurrencies(
        @Query("app_id") appId: String
    ): Map<String, String>
}