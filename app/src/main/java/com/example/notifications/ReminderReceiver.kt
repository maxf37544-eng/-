package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ReminderRepeat

object ReminderNotificationHelper {
  const val CHANNEL_ID = "smart_notes_reminders"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        ?: return
      val existing = manager.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel =
          NotificationChannel(
            CHANNEL_ID,
            "রিমাইন্ডার অ্যালার্ট",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "নির্ধারিত সময়ের কাজের রিমাইন্ডার নোটিফিকেশন"
          }
        manager.createNotificationChannel(channel)
      }
    }
  }
}

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: return
    val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "রিমাইন্ডার" }
    val details = intent.getStringExtra(EXTRA_DETAILS).orEmpty()
    val repeat = ReminderRepeat.fromKey(intent.getStringExtra(EXTRA_REPEAT))
    val triggerAt = intent.getLongExtra(EXTRA_TRIGGER_AT, System.currentTimeMillis())

    ReminderNotificationHelper.ensureChannel(context)

    val canPost =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      } else {
        true
      }

    if (canPost) {
      val launchIntent =
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val contentPendingIntent =
        PendingIntent.getActivity(
          context,
          reminderId.hashCode(),
          launchIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val notification =
        NotificationCompat.Builder(context, ReminderNotificationHelper.CHANNEL_ID)
          .setSmallIcon(R.mipmap.ic_launcher)
          .setContentTitle(title)
          .setContentText(details.ifBlank { "নির্ধারিত রিমাইন্ডারের সময় হয়েছে" })
          .setStyle(
            NotificationCompat.BigTextStyle()
              .bigText(details.ifBlank { "নির্ধারিত রিমাইন্ডারের সময় হয়েছে" })
          )
          .setPriority(NotificationCompat.PRIORITY_HIGH)
          .setAutoCancel(true)
          .setContentIntent(contentPendingIntent)
          .build()

      NotificationManagerCompat.from(context).notify(reminderId.hashCode(), notification)
    }

    if (repeat != ReminderRepeat.ONCE) {
      val nextTime = ReminderScheduler.computeNextOccurrence(triggerAt, repeat)
      ReminderScheduler.scheduleRaw(
        context = context,
        id = reminderId,
        title = title,
        details = details,
        triggerAtEpochMs = nextTime,
        repeat = repeat,
      )
    }
  }

  companion object {
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_DETAILS = "extra_details"
    const val EXTRA_REPEAT = "extra_repeat"
    const val EXTRA_TRIGGER_AT = "extra_trigger_at"
  }
}
