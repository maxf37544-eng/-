package com.example

import com.example.data.ReminderRepeat
import com.example.data.TransactionType
import com.example.data.WalletTransaction
import com.example.notifications.ReminderScheduler
import com.example.util.WalletCalculator
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class WalletAndBackupTest {

  @Test
  fun `wallet calculator automatically computes balance daily monthly and categories`() {
    val cal = Calendar.getInstance()
    val now = cal.timeInMillis
    val lastMonthCal = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
    val lastMonth = lastMonthCal.timeInMillis

    val transactions =
      listOf(
        WalletTransaction("1", TransactionType.INCOME, 5000.0, "বেতন ও আয়", "মাসিক আয়", now),
        WalletTransaction("2", TransactionType.EXPENSE, 450.0, "বাজার", "সবজি", now),
        WalletTransaction("3", TransactionType.EXPENSE, 150.0, "খাবার", "নাস্তা", now),
        WalletTransaction("4", TransactionType.EXPENSE, 1000.0, "বাসা ভাড়া", "গত মাস", lastMonth),
      )

    val summary = WalletCalculator.computeSummary(transactions, nowEpochMs = now)
    assertEquals(5000.0, summary.totalIncome, 0.001)
    assertEquals(1600.0, summary.totalExpense, 0.001)
    assertEquals(3400.0, summary.currentBalance, 0.001)
    assertEquals(600.0, summary.todayExpense, 0.001)
    assertEquals(600.0, summary.monthExpense, 0.001)
    assertEquals(4, summary.totalCount)
    assertEquals("বাসা ভাড়া", summary.expenseByCategory.first().first)
    assertEquals(1000.0, summary.expenseByCategory.first().second, 0.001)
    assertEquals("৳3,400", WalletCalculator.formatBdt(summary.currentBalance))
  }

  @Test
  fun `reminder scheduler advances daily and weekly occurrences`() {
    val base = 1700000000000L
    val daily = ReminderScheduler.computeNextOccurrence(base, ReminderRepeat.DAILY)
    assertEquals(24 * 3600 * 1000L, daily - base)

    val weekly = ReminderScheduler.computeNextOccurrence(base, ReminderRepeat.WEEKLY)
    assertEquals(7 * 24 * 3600 * 1000L, weekly - base)
  }
}
