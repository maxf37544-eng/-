package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.TransactionType
import com.example.data.WalletCategories
import com.example.data.WalletTransaction
import com.example.ui.WalletEditorState
import com.example.ui.WalletPeriodFilter
import com.example.ui.WalletTypeFilter
import com.example.ui.WalletViewModel
import com.example.util.WalletCalculator
import com.example.util.WalletSummary

private val IncomeEmerald = Color(0xFF10B981)
private val ExpenseRose = Color(0xFFEF4444)

@Composable
fun WalletScreen(
  viewModel: WalletViewModel,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val editorState by viewModel.editorState.collectAsStateWithLifecycle()

  BackHandler(enabled = editorState != null) {
    viewModel.closeEditor()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
    topBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          ) {
            Text(
              text = stringResource(R.string.wallet_title),
              style = MaterialTheme.typography.titleLarge,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.testTag("wallet_theme_toggle"),
            ) {
              Icon(
                imageVector =
                  if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription =
                  stringResource(if (isDarkTheme) R.string.theme_light else R.string.theme_dark),
              )
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
      }
    },
  ) { innerPadding ->
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
      ) {
        // Automatic Balance Hero Card
        item(key = "wallet_hero") {
          WalletSummaryHeroCard(summary = uiState.summary)
        }

        // Quick Income / Expense Entry Buttons
        item(key = "wallet_actions") {
          Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Button(
              onClick = { viewModel.openNewTransaction(TransactionType.INCOME) },
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = IncomeEmerald,
                  contentColor = Color.White,
                ),
              modifier = Modifier.weight(1f).height(50.dp).testTag("wallet_add_income_button"),
            ) {
              Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_add_income),
                style = MaterialTheme.typography.labelLarge,
              )
            }

            Button(
              onClick = { viewModel.openNewTransaction(TransactionType.EXPENSE) },
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ExpenseRose,
                  contentColor = Color.White,
                ),
              modifier = Modifier.weight(1f).height(50.dp).testTag("wallet_add_expense_button"),
            ) {
              Icon(Icons.Outlined.Remove, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_add_expense),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }

        // Daily / Monthly / Entry Count Strip
        item(key = "wallet_metrics_strip") {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            SmallMetricCard(
              label = stringResource(R.string.wallet_today_expense),
              value = WalletCalculator.formatBdt(uiState.summary.todayExpense),
              accent = ExpenseRose,
              modifier = Modifier.weight(1f),
            )
            SmallMetricCard(
              label = stringResource(R.string.wallet_month_expense),
              value = WalletCalculator.formatBdt(uiState.summary.monthExpense),
              accent = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            SmallMetricCard(
              label = stringResource(R.string.wallet_total_entries),
              value = "${uiState.summary.totalCount} টি",
              accent = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Category Breakdown
        if (uiState.summary.expenseByCategory.isNotEmpty() && uiState.summary.totalExpense > 0.0) {
          item(key = "wallet_categories") {
            CategoryBreakdownCard(
              categories = uiState.summary.expenseByCategory,
              totalExpense = uiState.summary.totalExpense,
            )
          }
        }

        // Search + Filter Chips
        item(key = "wallet_filters") {
          WalletFiltersSection(
            searchQuery = uiState.searchQuery,
            periodFilter = uiState.periodFilter,
            typeFilter = uiState.typeFilter,
            onSearchChange = viewModel::updateSearch,
            onPeriodChange = viewModel::setPeriodFilter,
            onTypeChange = viewModel::setTypeFilter,
          )
        }

        // Transactions Header
        item(key = "wallet_tx_header") {
          Text(
            text = "${stringResource(R.string.wallet_transactions_header)} (${uiState.transactions.size})",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (uiState.transactions.isEmpty()) {
          item(key = "wallet_empty") {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(28.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.AccountBalanceWallet,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(38.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = stringResource(R.string.wallet_empty_title),
                  style = MaterialTheme.typography.titleMedium,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = stringResource(R.string.wallet_empty_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          items(items = uiState.transactions, key = { it.id }) { tx ->
            TransactionRowCard(
              tx = tx,
              onClick = { viewModel.openEditTransaction(tx) },
              onDelete = { viewModel.deleteTransaction(tx.id) },
            )
          }
        }
      }
    }
  }

  editorState?.let { state ->
    WalletTransactionDialog(
      state = state,
      onSwitchType = viewModel::switchEditorType,
      onUpdate = viewModel::updateEditor,
      onSave = viewModel::saveTransaction,
      onDelete = { state.editingId?.let(viewModel::deleteTransaction) },
      onDismiss = viewModel::closeEditor,
    )
  }
}

@Composable
private fun WalletSummaryHeroCard(summary: WalletSummary) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(
          Brush.linearGradient(
            listOf(
              Color(0xFF4338CA),
              Color(0xFF6366F1),
            )
          )
        )
        .padding(20.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = stringResource(R.string.wallet_current_balance),
          style = MaterialTheme.typography.labelLarge,
          color = Color.White.copy(alpha = 0.85f),
        )
        Icon(
          imageVector = Icons.Outlined.AccountBalanceWallet,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.85f),
          modifier = Modifier.size(22.dp),
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = WalletCalculator.formatBdt(summary.currentBalance),
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        modifier = Modifier.testTag("wallet_balance_text"),
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          color = Color.White.copy(alpha = 0.14f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(32.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF4ADE80).copy(alpha = 0.25f)),
            ) {
              Icon(
                imageVector = Icons.Outlined.ArrowDownward,
                contentDescription = null,
                tint = Color(0xFF86EFAC),
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.wallet_total_income),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f),
              )
              Text(
                text = WalletCalculator.formatBdt(summary.totalIncome),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.testTag("wallet_total_income_text"),
              )
            }
          }
        }

        Surface(
          color = Color.White.copy(alpha = 0.14f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(32.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFFCA5A5).copy(alpha = 0.25f)),
            ) {
              Icon(
                imageVector = Icons.Outlined.ArrowUpward,
                contentDescription = null,
                tint = Color(0xFFFCA5A5),
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.wallet_total_expense),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f),
              )
              Text(
                text = WalletCalculator.formatBdt(summary.totalExpense),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.testTag("wallet_total_expense_text"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SmallMetricCard(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CategoryBreakdownCard(
  categories: List<Pair<String, Double>>,
  totalExpense: Double,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxWidth().padding(14.dp),
    ) {
      Text(
        text = stringResource(R.string.wallet_category_breakdown),
        style = MaterialTheme.typography.titleSmall,
      )
      categories.take(5).forEach { (category, amount) ->
        val fraction = (amount / totalExpense).toFloat().coerceIn(0f, 1f)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = category,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = WalletCalculator.formatBdt(amount),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(fraction)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(999.dp))
                  .background(MaterialTheme.colorScheme.primary)
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WalletFiltersSection(
  searchQuery: String,
  periodFilter: WalletPeriodFilter,
  typeFilter: WalletTypeFilter,
  onSearchChange: (String) -> Unit,
  onPeriodChange: (WalletPeriodFilter) -> Unit,
  onTypeChange: (WalletTypeFilter) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.fillMaxWidth().height(44.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
          if (searchQuery.isEmpty()) {
            Text(
              text = stringResource(R.string.wallet_search_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
          BasicTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            textStyle =
              MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
              ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wallet_search_input"),
          )
        }
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchChange("") },
            modifier = Modifier.size(32.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Close,
              contentDescription = stringResource(R.string.cd_clear_search),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      FilterChip(
        selected = periodFilter == WalletPeriodFilter.ALL,
        onClick = { onPeriodChange(WalletPeriodFilter.ALL) },
        label = { Text(stringResource(R.string.wallet_filter_all)) },
      )
      FilterChip(
        selected = periodFilter == WalletPeriodFilter.TODAY,
        onClick = { onPeriodChange(WalletPeriodFilter.TODAY) },
        label = { Text(stringResource(R.string.wallet_filter_today)) },
      )
      FilterChip(
        selected = periodFilter == WalletPeriodFilter.THIS_MONTH,
        onClick = { onPeriodChange(WalletPeriodFilter.THIS_MONTH) },
        label = { Text(stringResource(R.string.wallet_filter_month)) },
      )
      FilterChip(
        selected = typeFilter == WalletTypeFilter.INCOME,
        onClick = {
          onTypeChange(
            if (typeFilter == WalletTypeFilter.INCOME) WalletTypeFilter.ALL
            else WalletTypeFilter.INCOME
          )
        },
        label = { Text(stringResource(R.string.wallet_type_income)) },
      )
      FilterChip(
        selected = typeFilter == WalletTypeFilter.EXPENSE,
        onClick = {
          onTypeChange(
            if (typeFilter == WalletTypeFilter.EXPENSE) WalletTypeFilter.ALL
            else WalletTypeFilter.EXPENSE
          )
        },
        label = { Text(stringResource(R.string.wallet_type_expense)) },
      )
    }
  }
}

@Composable
private fun TransactionRowCard(
  tx: WalletTransaction,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val isIncome = tx.type == TransactionType.INCOME
  val accent = if (isIncome) IncomeEmerald else ExpenseRose

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth().testTag("wallet_tx_${tx.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.14f)),
      ) {
        Icon(
          imageVector =
            if (isIncome) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(20.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = tx.description.ifBlank { tx.category },
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${tx.category} • ${WalletCalculator.formatDateTime(tx.timestampEpochMs)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Text(
        text = (if (isIncome) "+" else "-") + WalletCalculator.formatBdt(tx.amount),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = accent,
      )

      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.action_delete),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WalletTransactionDialog(
  state: WalletEditorState,
  onSwitchType: (TransactionType) -> Unit,
  onUpdate: ((WalletEditorState) -> WalletEditorState) -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  val categories =
    if (state.type == TransactionType.INCOME) WalletCategories.incomeCategories
    else WalletCategories.expenseCategories

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(18.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          FilterChip(
            selected = state.type == TransactionType.INCOME,
            onClick = { onSwitchType(TransactionType.INCOME) },
            label = { Text(stringResource(R.string.wallet_type_income)) },
            modifier = Modifier.weight(1f),
          )
          FilterChip(
            selected = state.type == TransactionType.EXPENSE,
            onClick = { onSwitchType(TransactionType.EXPENSE) },
            label = { Text(stringResource(R.string.wallet_type_expense)) },
            modifier = Modifier.weight(1f),
          )
        }

        OutlinedTextField(
          value = state.amountText,
          onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            onUpdate { it.copy(amountText = filtered) }
          },
          label = { Text(stringResource(R.string.wallet_amount_hint)) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("wallet_amount_input"),
        )

        OutlinedTextField(
          value = state.description,
          onValueChange = { v -> onUpdate { it.copy(description = v) } },
          label = { Text(stringResource(R.string.wallet_desc_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("wallet_desc_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.wallet_category_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            categories.forEach { cat ->
              FilterChip(
                selected = state.category == cat,
                onClick = { onUpdate { it.copy(category = cat) } },
                label = { Text(cat) },
              )
            }
          }
        }

        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (state.editingId != null) {
            TextButton(onClick = onDelete) {
              Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }
          Row {
            TextButton(onClick = onDismiss) {
              Text(stringResource(R.string.action_cancel))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = onSave,
              modifier = Modifier.testTag("wallet_save_button"),
            ) {
              Text(stringResource(R.string.action_save))
            }
          }
        }
      }
    }
  }
}
