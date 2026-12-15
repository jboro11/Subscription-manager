package com.utb.subscriptionmanager.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.utb.subscriptionmanager.data.local.PreferencesRepository
import com.utb.subscriptionmanager.data.local.SubscriptionRepository
import com.utb.subscriptionmanager.domain.SubscriptionCalculator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val subscriptionRepository: SubscriptionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val leadDays = preferencesRepository.getReminderLeadDaysOnce()
        val subscriptions = subscriptionRepository.getSubscriptionsOnce()
        val dueSoon = subscriptions.filter { subscription ->
            SubscriptionCalculator.isDueWithinDays(subscription, leadDays)
        }

        if (dueSoon.isNotEmpty()) {
            notificationHelper.showPaymentReminder(dueSoon)
        }

        return Result.success()
    }

    companion object {
        const val UNIQUE_WORK_NAME = "subscription_payment_reminders"

        fun scheduleDaily(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
