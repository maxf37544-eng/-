package com.example.util

import com.example.data.TransactionType
import com.example.data.WalletTransaction
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class WalletSummary(
  val currentBalance: Double = 0.0,
  val totalIncome: Double = 0.0,
  val totalExpense: Double = 0.0,
  val todayIncome: Double = 0.0,
  val todayExpense: Double = 0.0,
  val monthIncome: Double = 0.0,
  val monthExpense: Double = 0.0,
  val totalCount: Int = 0,
  val incomeCount: Int = 0,
  val expenseCount: Int = 0,
  val expenseByCategory: List<Pair<String, Double>> = emptyList(),
)

object WalletCalculator {

  fun computeSummary(
    transactions: List<WalletTransaction>,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): WalletSummary {
    val nowCal = Calendar.getInstance().apply { timeInMillis = nowEpochMs }
    val nowYear = nowCal.get(Calendar.YEAR)
    val nowMonth = nowCal.get(Calendar.MONTH)
    val nowDay = nowCal.get(Calendar.DAY_OF_YEAR)

    var totalIncome = 0.0
    var totalExpense = 0.0
    var todayIncome = 0.0
    var todayExpense = 0.0
    var monthIncome = 0.0
    var monthExpense = 0.0
    var incomeCount = 0
    var expenseCount = 0
    val categoryTotals = linkedMapOf<String, Double>()

    val txCal = Calendar.getInstance()
    transactions.forEach { tx ->
      txCal.timeInMillis = tx.timestampEpochMs
      val txYear = txCal.get(Calendar.YEAR)
      val txMonth = txCal.get(Calendar.MONTH)
      val txDay = txCal.get(Calendar.DAY_OF_YEAR)
      val isSameMonth = txYear == nowYear && txMonth == nowMonth
      val isSameDay = txYear == nowYear && txDay == nowDay

      if (tx.type == TransactionType.INCOME) {
        totalIncome += tx.amount
        incomeCount++
        if (isSameMonth) monthIncome += tx.amount
        if (isSameDay) todayIncome += tx.amount
      } else {
        totalExpense += tx.amount
        expenseCount++
        if (isSameMonth) monthExpense += tx.amount
        if (isSameDay) todayExpense += tx.amount
        val cat = tx.category.ifBlank { "অন্যান্য" }
        categoryTotals[cat] = (categoryTotals[cat] ?: 0.0) + tx.amount
      }
    }

    val sortedCategories =
      categoryTotals.entries
        .sortedByDescending { it.value }
        .map { it.key to it.value }

    return WalletSummary(
      currentBalance = totalIncome - totalExpense,
      totalIncome = totalIncome,
      totalExpense = totalExpense,
      todayIncome = todayIncome,
      todayExpense = todayExpense,
      monthIncome = monthIncome,
      monthExpense = monthExpense,
      totalCount = transactions.size,
      incomeCount = incomeCount,
      expenseCount = expenseCount,
      expenseByCategory = sortedCategories,
    )
  }

  fun isSameDay(aEpochMs: Long, bEpochMs: Long): Boolean {
    val calA = Calendar.getInstance().apply { timeInMillis = aEpochMs }
    val calB = Calendar.getInstance().apply { timeInMillis = bEpochMs }
    return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
      calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
  }

  fun isSameMonth(aEpochMs: Long, bEpochMs: Long): Boolean {
    val calA = Calendar.getInstance().apply { timeInMillis = aEpochMs }
    val calB = Calendar.getInstance().apply { timeInMillis = bEpochMs }
    return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
      calA.get(Calendar.MONTH) == calB.get(Calendar.MONTH)
  }

  fun formatBdt(amount: Double): String {
    val absVal = kotlin.math.abs(amount)
    val nf =
      NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
      }
    val formatted = nf.format(absVal)
    return if (amount < 0) "-৳$formatted" else "৳$formatted"
  }

  fun formatDateTime(epochMs: Long): String {
    val sdf = SimpleDateFormat("d MMM, h:mm a", Locale.forLanguageTag("bn-BD"))
    return sdf.format(Date(epochMs))
  }
}
