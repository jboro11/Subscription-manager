package com.utb.subscriptionmanager.di

import android.content.Context
import androidx.room.Room
import com.utb.subscriptionmanager.data.local.AppDatabase
import com.utb.subscriptionmanager.data.local.ExchangeRateDao
import com.utb.subscriptionmanager.data.local.SubscriptionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "subscription_manager.db"
        ).build()

    @Provides
    fun provideSubscriptionDao(database: AppDatabase): SubscriptionDao =
        database.subscriptionDao()

    @Provides
    fun provideExchangeRateDao(database: AppDatabase): ExchangeRateDao =
        database.exchangeRateDao()
}
