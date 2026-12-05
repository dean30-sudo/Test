package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.TransactionCategory
import com.example.data.local.entity.TransactionType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.formatCurrencyCents
import com.example.ui.components.formatShortDate
import com.example.ui.components.formatSignedCurrencyCents
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.FarmUiState

@Composable
fun LedgerScreen(
  uiState: FarmUiState,
  onAddTransaction: () -> Unit,
  onReverseTransaction: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedType by remember { mutableStateOf<String?>(null) }
  val birdMap = uiState.allBirds.associateBy { it.id }

  val visibleTransactions = remember(uiState.transactions, selectedType) {
    if (selectedType == null) uiState.transactions
    else uiState.transactions.filter { it.type == selectedType }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "Net Farm Balance (Append-Only Ledger)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = formatSignedCurrencyCents(uiState.metrics.netBalanceCents),
              style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
              color = if (uiState.metrics.netBalanceCents >= 0) {
                MaterialTheme.colorScheme.tertiary
              } else {
                MaterialTheme.colorScheme.primary
              },
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              KpiMetricTile(
                label = "Income",
                value = formatCurrencyCents(uiState.metrics.totalIncomeCents),
                subtitle = "Sales & stud",
                icon = Icons.Outlined.ArrowUpward,
                accentColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f),
              )
              KpiMetricTile(
                label = "Expenses",
                value = formatCurrencyCents(uiState.metrics.totalExpenseCents),
                subtitle = "Feed, vet, pens",
                icon = Icons.Outlined.ArrowDownward,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = selectedType == null,
            onClick = { selectedType = null },
            label = { Text("All") },
          )
          FilterChip(
            selected = selectedType == TransactionType.INCOME.name,
            onClick = { selectedType = TransactionType.INCOME.name },
            label = { Text("Income") },
          )
          FilterChip(
            selected = selectedType == TransactionType.EXPENSE.name,
            onClick = { selectedType = TransactionType.EXPENSE.name },
            label = { Text("Expenses") },
          )
        }
      }

      if (visibleTransactions.isEmpty()) {
        item {
          EmptyStateCard(
            title = stringResource(R.string.empty_ledger_title),
            subtitle = stringResource(R.string.empty_ledger_subtitle),
            actionLabel = "Log Entry",
            onAction = onAddTransaction,
            icon = Icons.Outlined.AccountBalanceWallet,
            actionTag = "empty_add_tx_button",
          )
        }
      } else {
        items(visibleTransactions, key = { it.uuid }) { tx ->
          val isIncome = tx.type == TransactionType.INCOME.name
          val catLabel = TransactionCategory.entries.firstOrNull { it.name == tx.category }?.label
            ?: tx.category
          val linkedBird = tx.birdId?.let { birdMap[it] }
          val isReversed = uiState.transactions.any { it.reversedTransactionUuid == tx.uuid }

          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.testTag("tx_card_${tx.id}"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = buildString {
                    append(catLabel)
                    append(" • ")
                    append(formatShortDate(tx.dateMillis))
                    if (linkedBird != null) append(" • ${linkedBird.bandNumber}")
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = (if (isIncome) "+" else "-") + formatCurrencyCents(tx.amountCents),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                color = if (isIncome) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
              )
              if (tx.reversedTransactionUuid == null && !isReversed) {
                IconButton(onClick = { onReverseTransaction(tx.uuid) }) {
                  Icon(
                    Icons.Outlined.Undo,
                    contentDescription = "Post append-only reversal",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              } else if (isReversed) {
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = MaterialTheme.shapes.small,
                ) {
                  Text(
                    text = "Reversed",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
