package com.utb.subscriptionmanager.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {

    @Query("SELECT * FROM predplatna ORDER BY nextBillingEpochDay ASC")
    fun observeAll(): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM predplatna ORDER BY nextBillingEpochDay ASC")
    suspend fun getAllOnce(): List<SubscriptionEntity>

    @Query("SELECT * FROM predplatna WHERE id = :id")
    suspend fun getById(id: Long): SubscriptionEntity?

    @Upsert
    suspend fun upsert(entity: SubscriptionEntity): Long

    @Query("DELETE FROM predplatna WHERE id = :id")
    suspend fun deleteById(id: Long)
}
