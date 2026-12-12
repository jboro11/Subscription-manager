package com.utb.subscriptionmanager.data.local

import com.utb.subscriptionmanager.domain.Subscription
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepository @Inject constructor(
    private val subscriptionDao: SubscriptionDao
) {
    fun observeSubscriptions(): Flow<List<Subscription>> =
        subscriptionDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun getSubscriptionsOnce(): List<Subscription> =
        subscriptionDao.getAllOnce().map { it.toDomain() }

    suspend fun getSubscription(id: Long): Subscription? =
        subscriptionDao.getById(id)?.toDomain()

    suspend fun saveSubscription(subscription: Subscription): Long =
        subscriptionDao.upsert(subscription.toEntity())

    suspend fun deleteSubscription(id: Long) {
        subscriptionDao.deleteById(id)
    }
}
