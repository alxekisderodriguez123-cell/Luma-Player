package com.xanderai.lumaplayer.studio.engine

import android.Manifest
import android.annotation.SuppressLint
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
import com.xanderai.lumaplayer.MainActivity
import com.xanderai.lumaplayer.R
import com.xanderai.lumaplayer.data.repository.MediaLibraryNotifier

class StudioNotifier(private val context: Context) {

    companion object {
        const val CHANNEL_ID_STUDIO_EXPORT = "aureo_studio_export_channel"
        private const val NOTIFICATION_ID_EXPORT_RESULT = 4201
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID_STUDIO_EXPORT) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID_STUDIO_EXPORT,
                "Aureo Video Studio",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos de exportación completada y estado de Aureo Video Studio"
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission")
    fun postExportCompleted(displayName: String) {
        if (!canPostNotifications()) return
        ensureChannel()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MediaLibraryNotifier.EXTRA_TARGET_TAB, MediaLibraryNotifier.TAB_VIDEOS)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_EXPORT_RESULT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_STUDIO_EXPORT)
            .setSmallIcon(R.drawable.ic_notification_aureo)
            .setContentTitle("Vídeo exportado")
            .setContentText("«$displayName» ya está guardado en Movies/AureoStudio.")
            .setSubText("Aureo Video Studio")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_EXPORT_RESULT, builder.build())
        }
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}
