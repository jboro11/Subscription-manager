package com.utb.subscriptionmanager.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.utb.subscriptionmanager.MainActivity
import com.utb.subscriptionmanager.R
import com.utb.subscriptionmanager.domain.Subscription
import com.utb.subscriptionmanager.domain.SubscriptionCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun ensureChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    fun showPaymentReminder(subscriptions: List<Subscription>): Boolean {
        if (subscriptions.isEmpty()) return false

        val title: String
        val body: String
        if (subscriptions.size == 1) {
            val subscription = subscriptions.first()
            val days = SubscriptionCalculator.daysUntilNextBilling(subscription).toInt()
            title = context.getString(R.string.notification_single_title, subscription.name)
            body = if (days <= 0) {
                context.getString(R.string.notification_due_today)
            } else {
                context.resources.getQuantityString(R.plurals.notification_due_in_days, days, days)
            }
        } else {
            title = context.resources.getQuantityString(
                R.plurals.notification_multiple_title,
                subscriptions.size,
                subscriptions.size
            )
            body = subscriptions.joinToString(separator = ", ") { it.name }
        }

        return notifyUser(NOTIFICATION_ID_REMINDER, title, body)
    }

    fun showTestNotification(): Boolean {
        return notifyUser(
            notificationId = NOTIFICATION_ID_TEST,
            title = context.getString(R.string.notification_test_title),
            body = context.getString(R.string.notification_test_body)
        )
    }

    private fun notifyUser(notificationId: Int, title: String, body: String): Boolean {
        if (!hasNotificationPermission()) return false

        ensureChannel()

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        const val CHANNEL_ID = "payment_reminders"
        private const val NOTIFICATION_ID_REMINDER = 1001
        private const val NOTIFICATION_ID_TEST = 1002
    }
}
