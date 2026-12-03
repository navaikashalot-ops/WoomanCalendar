package com.example.mycycle.store

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.mycycle.MainActivity
import com.example.mycycle.R
import ru.rustore.sdk.pushclient.messaging.exception.RuStorePushClientException
import ru.rustore.sdk.pushclient.messaging.model.RemoteMessage
import ru.rustore.sdk.pushclient.messaging.service.RuStoreMessagingService

/**
 * Пуши RuStore (новости, советы — отправляются из консоли RuStore).
 * Напоминания о месячных остаются локальными и работают без интернета и без этого сервиса.
 */
class PushService : RuStoreMessagingService() {
    override fun onNewToken(token: String) = Unit

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: return
        val nm = NotificationManagerCompat.from(this)
        if (!nm.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL, getString(R.string.push_channel), NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        val open = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message.notification?.body)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            nm.notify(message.messageId.hashCode(), n)
        } catch (_: SecurityException) {
        }
    }

    override fun onDeletedMessages() = Unit

    override fun onError(errors: List<RuStorePushClientException>) = Unit

    private companion object {
        const val CHANNEL = "news"
    }
}
