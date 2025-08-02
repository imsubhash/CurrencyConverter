package com.subhash.currencyconverter.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.subhash.currencyconverter.data.local.dao.CurrencyDao
import com.subhash.currencyconverter.data.local.dao.ExchangeRateDao
import com.subhash.currencyconverter.data.local.entity.CurrencyEntity
import com.subhash.currencyconverter.data.local.entity.ExchangeRateEntity

@Database(
    entities = [ExchangeRateEntity::class, CurrencyEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exchangeRateDao(): ExchangeRateDao
    abstract fun currencyDao(): CurrencyDao
}
