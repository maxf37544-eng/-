package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.ReminderEntry
import com.example.data.ReminderRepeat
import java.util.Calendar

object ReminderScheduler {

  fun schedule(context: Context, reminder: ReminderEntry) {
    ReminderNotificationHelper.ensureChannel(context)
    if (reminder.completed) {
      cancel(context, reminder.id)
      return
    }
    val now = System.currentTimeMillis()
    var targetTime = reminder.triggerAtEpochMs
    if (targetTime <= now) {
      if (reminder.repeat == ReminderRepeat.ONCE) {
        cancel(context, reminder.id)
        return
      }
      while (targetTime <= now) {
        targetTime = computeNextOccurrence(targetTime, reminder.repeat)
      }
    }
    scheduleRaw(
      context = context,
      id = reminder.id,
      title = reminder.title,
      details = reminder.details,
      triggerAtEpochMs = targetTime,
      repeat = reminder.repeat,
    )
  }

  fun scheduleRaw(
    context: Context,
    id: String,
    title: String,
    details: String,
    triggerAtEpochMs: Long,
    repeat: ReminderRepeat,
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        putExtra(ReminderReceiver.EXTRA_REMINDER_ID, id)
        putExtra(ReminderReceiver.EXTRA_TITLE, title)
        putExtra(ReminderReceiver.EXTRA_DETAILS, details)
        putExtra(ReminderReceiver.EXTRA_REPEAT, repeat.key)
        putExtra(ReminderReceiver.EXTRA_TRIGGER_AT, triggerAtEpochMs)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        id.hashCode(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pendingIntent)
  }

  fun cancel(context: Context, reminderId: String) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, ReminderReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        reminderId.hashCode(),
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  fun computeNextOccurrence(currentMs: Long, repeat: ReminderRepeat): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = currentMs }
    when (repeat) {
      ReminderRepeat.ONCE -> Unit
      ReminderRepeat.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
      ReminderRepeat.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
      ReminderRepeat.MONTHLY -> cal.add(Calendar.MONTH, 1)
    }
    return cal.timeInMillis
  }
}
