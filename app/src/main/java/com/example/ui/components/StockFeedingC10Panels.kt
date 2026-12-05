package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.C10ActionType
import com.example.data.local.entity.C10RecordEntity
import com.example.data.local.entity.C10Status
import com.example.data.local.entity.StockCategory
import com.example.data.local.entity.StockMovementType
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.FarmUiState

@Composable
fun FeedingObservationsPanel(
  uiState: FarmUiState,
  onAddObservation: () -> Unit,
) {
  val coopMap = uiState.coops.associateBy { it.id }
  val birdMap = uiState.allBirds.associateBy { it.id }

  if (uiState.feedingObservations.isEmpty()) {
    Box(modifier = Modifier.padding(16.dp)) {
      EmptyStateCard(
        title = "No Feeding Observations",
        subtitle = "Record daily ration intake and appetite scores. Observations never automatically deduct from the Stock Ledger.",
        actionLabel = "Log Feeding Observation",
        onAction = onAddObservation,
        icon = Icons.Outlined.Restaurant,
        actionTag = "empty_add_feeding_button",
      )
    }
    return
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Append-only Feeding Observations • Does not deduct integer Stock Ledger quantities",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(12.dp),
        )
      }
    }
    items(uiState.feedingObservations, key = { it.uuid }) { obs ->
      val coop = obs.coopId?.let { coopMap[it] }
      val bird = obs.birdId?.let { birdMap[it] }
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(obs.rationName, style = MaterialTheme.typography.titleMedium)
            Text(
              text = "${obs.observedIntakeGrams} g",
              style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          val meta = buildList {
            if (bird != null) add("${bird.bandNumber} • ${bird.name}")
            if (coop != null) add(coop.name)
            add("Appetite ${obs.appetiteScore}/5")
            add(if (obs.waterObserved) "Water OK" else "Low Water")
            add(formatShortDate(obs.observedAt))
          }
          Text(
            text = meta.joinToString(" • "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (obs.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(obs.notes, style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    }
  }
}

@Composable
fun StockLedgerPanel(
  uiState: FarmUiState,
  onAddStockItem: () -> Unit,
  onPostMovement: (String?) -> Unit,
  onReverseMovement: (String) -> Unit,
) {
  val itemMap = uiState.stockItems.associateBy { it.uuid }

  if (uiState.stockItems.isEmpty()) {
    Box(modifier = Modifier.padding(16.dp)) {
      EmptyStateCard(
        title = "Integer Stock Ledger Is Empty",
        subtitle = "Add feed bags, vaccines, or leg bands to track whole-number inventory with append-only audit movements.",
        actionLabel = "Add Stock Item",
        onAction = onAddStockItem,
        icon = Icons.Outlined.Inventory2,
        actionTag = "empty_add_stock_button",
      )
    }
    return
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onAddStockItem,
          modifier = Modifier.weight(1f).testTag("add_stock_item_button"),
        ) { Text("New Item") }
        Button(
          onClick = { onPostMovement(null) },
          modifier = Modifier.weight(1f).testTag("post_stock_btn"),
        ) { Text("Post Movement") }
      }
    }

    items(uiState.stockItems, key = { it.uuid }) { item ->
      val qty = uiState.stockBalances[item.uuid] ?: 0
      val isLow = qty <= item.reorderThresholdQty
      val catLabel = StockCategory.entries.firstOrNull { it.name == item.category }?.label ?: item.category

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small,
              ) {
                Text(
                  text = item.sku,
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
              if (isLow) {
                StatusPill(
                  text = "Low Stock",
                  containerColor = MaterialTheme.colorScheme.errorContainer,
                  contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(item.name, style = MaterialTheme.typography.titleMedium)
            Text(
              text = "$catLabel • Reorder ≤ ${item.reorderThresholdQty} ${item.unitLabel}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "$qty ${item.unitLabel}",
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
              color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
            )
            FilledTonalButton(onClick = { onPostMovement(item.uuid) }) {
              Text("Adjust")
            }
          }
        }
      }
    }

    if (uiState.stockLedger.isNotEmpty()) {
      item {
        Spacer(modifier = Modifier.height(6.dp))
        Text("Append-Only Stock Movements", style = MaterialTheme.typography.titleMedium)
      }
      items(uiState.stockLedger, key = { it.uuid }) { entry ->
        val item = itemMap[entry.stockItemUuid]
        val typeLabel = StockMovementType.entries.firstOrNull { it.name == entry.movementType }?.label
          ?: entry.movementType
        val isReversed = uiState.stockLedger.any { it.reversedEntryUuid == entry.uuid }
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("${item?.name ?: entry.stockItemUuid} ($typeLabel)", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "${entry.recordedBy} • ${formatShortDate(entry.createdAt)}" +
                  if (entry.referenceNote.isNotBlank()) " • ${entry.referenceNote}" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = (if (entry.quantityDelta >= 0) "+" else "") + entry.quantityDelta.toString(),
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
              color = if (entry.quantityDelta >= 0) {
                MaterialTheme.colorScheme.tertiary
              } else {
                MaterialTheme.colorScheme.primary
              },
            )
            if (entry.reversedEntryUuid == null && !isReversed) {
              IconButton(onClick = { onReverseMovement(entry.uuid) }) {
                Icon(Icons.Outlined.Undo, contentDescription = "Reverse stock entry")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun C10CompliancePanel(
  uiState: FarmUiState,
  onSubmitC10: () -> Unit,
  onVerifyC10: (C10RecordEntity) -> Unit,
  onApproveC10: (C10RecordEntity) -> Unit,
) {
  val birdMap = uiState.allBirds.associateBy { it.id }

  if (uiState.c10Records.isEmpty()) {
    Box(modifier = Modifier.padding(16.dp)) {
      EmptyStateCard(
        title = "No C-10 Compliance Records",
        subtitle = "Submit C-10 checks for quarantine clearance, conditioning readiness, or sale dispatch. Physical evidence and independent approval are enforced.",
        actionLabel = "Submit C-10",
        onAction = onSubmitC10,
        icon = Icons.Outlined.VerifiedUser,
        actionTag = "empty_submit_c10_button",
      )
    }
    return
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(uiState.c10Records, key = { it.uuid }) { record ->
      val bird = record.birdId?.let { birdMap[it] }
      val actionLabel = C10ActionType.entries.firstOrNull { it.name == record.actionType }?.label
        ?: record.actionType
      val statusLabel = C10Status.entries.firstOrNull { it.name == record.status }?.label
        ?: record.status

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.testTag("c10_card_${record.c10Code}"),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${record.c10Code} • $actionLabel",
              style = MaterialTheme.typography.titleMedium,
            )
            StatusPill(
              text = statusLabel,
              containerColor = when (record.status) {
                C10Status.APPROVED.name -> MaterialTheme.colorScheme.tertiaryContainer
                C10Status.VERIFIED.name -> MaterialTheme.colorScheme.secondaryContainer
                C10Status.REJECTED.name -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.primaryContainer
              },
              contentColor = when (record.status) {
                C10Status.APPROVED.name -> MaterialTheme.colorScheme.onTertiaryContainer
                C10Status.VERIFIED.name -> MaterialTheme.colorScheme.onSecondaryContainer
                C10Status.REJECTED.name -> MaterialTheme.colorScheme.onErrorContainer
                else -> MaterialTheme.colorScheme.onPrimaryContainer
              },
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = (bird?.let { "${it.bandNumber} • ${it.name}" } ?: "Farm-wide Audit") +
              " • Requested by ${record.requestedBy}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (record.hasPhysicalEvidence()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Physical Evidence: ${record.physicalSealCode.ifBlank { "Photo Attached" }}" +
                (record.verifierName?.let { " • Verified by $it" } ?: ""),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.tertiary,
            )
          }
          if (record.approverName != null) {
            Text(
              text = "Decision by ${record.approverName}: ${record.decisionNote.ifBlank { statusLabel }}",
              style = MaterialTheme.typography.bodyMedium,
            )
          }

          if (record.status == C10Status.PENDING_VERIFICATION.name || record.status == C10Status.VERIFIED.name) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              if (record.status == C10Status.PENDING_VERIFICATION.name) {
                Button(
                  onClick = { onVerifyC10(record) },
                  modifier = Modifier.testTag("verify_c10_${record.c10Code}"),
                ) { Text("Verify + Physical Evidence") }
              }
              if (record.status == C10Status.VERIFIED.name) {
                Button(
                  onClick = { onApproveC10(record) },
                  modifier = Modifier.testTag("approve_c10_${record.c10Code}"),
                ) { Text("Approve / Reject") }
              }
            }
          }
        }
      }
    }

    if (uiState.c10AuditEvents.isNotEmpty()) {
      item {
        Spacer(modifier = Modifier.height(6.dp))
        Text("Append-Only C-10 Audit Trail (${uiState.c10AuditEvents.size})", style = MaterialTheme.typography.titleMedium)
      }
      items(uiState.c10AuditEvents.take(10), key = { it.uuid }) { evt ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Text(
              text = "${evt.fromStatus} → ${evt.toStatus} by ${evt.actorName}",
              style = MaterialTheme.typography.labelLarge,
            )
            Text(
              text = "${formatShortDate(evt.createdAt)} • ${evt.note}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
