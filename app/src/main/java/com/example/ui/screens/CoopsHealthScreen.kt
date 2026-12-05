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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.C10RecordEntity
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.CoopType
import com.example.data.local.entity.HealthLogType
import com.example.ui.components.C10CompliancePanel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeedingObservationsPanel
import com.example.ui.components.StatusPill
import com.example.ui.components.StockLedgerPanel
import com.example.ui.components.daysUntil
import com.example.ui.components.formatShortDate
import com.example.ui.components.formatWeight
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.FarmUiState

@Composable
fun CoopsHealthScreen(
  uiState: FarmUiState,
  selectedTab: Int,
  onSelectTab: (Int) -> Unit,
  onAddCoop: () -> Unit,
  onEditCoop: (CoopEntity) -> Unit,
  onToggleCoopCleaning: (CoopEntity) -> Unit,
  onDeleteCoop: (CoopEntity) -> Unit,
  onAddHealthLog: () -> Unit,
  onAddFeedingObservation: () -> Unit,
  onAddStockItem: () -> Unit,
  onPostStockMovement: (String?) -> Unit,
  onReverseStockMovement: (String) -> Unit,
  onSubmitC10: () -> Unit,
  onVerifyC10: (C10RecordEntity) -> Unit,
  onApproveC10: (C10RecordEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val birdMap = uiState.allBirds.associateBy { it.id }
  val coopMap = uiState.coops.associateBy { it.id }

  val tabs = listOf(
    "Coops (${uiState.coops.size})",
    "Care (${uiState.healthLogs.size})",
    "Feeding (${uiState.feedingObservations.size})",
    "Stock (${uiState.stockItems.size})",
    "C-10 (${uiState.c10Records.size})",
  )

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
    ) {
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(tabs.size) { index ->
          FilterChip(
            selected = selectedTab == index,
            onClick = { onSelectTab(index) },
            label = { Text(tabs[index]) },
            modifier = Modifier.testTag("care_tab_$index"),
          )
        }
      }

      when (selectedTab) {
        0 -> {
          if (uiState.coops.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
              EmptyStateCard(
                title = stringResource(R.string.empty_coops_title),
                subtitle = stringResource(R.string.empty_coops_subtitle),
                actionLabel = "Add Coop or Yard",
                onAction = onAddCoop,
                icon = Icons.Outlined.HomeWork,
                actionTag = "empty_add_coop_button",
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(uiState.coops, key = { it.id }) { coop ->
                val occupied = uiState.coopOccupancy[coop.id] ?: 0
                val ratio = (occupied.toFloat() / coop.capacity.coerceAtLeast(1)).coerceIn(0f, 1f)
                val typeLabel = CoopType.entries.firstOrNull { it.name == coop.coopType }?.label ?: coop.coopType

                Card(
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.testTag("coop_card_${coop.id}"),
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(coop.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                          text = typeLabel,
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.secondary,
                        )
                      }
                      Row {
                        IconButton(onClick = { onEditCoop(coop) }) {
                          Icon(Icons.Outlined.Edit, contentDescription = "Edit coop")
                        }
                        IconButton(onClick = { onDeleteCoop(coop) }) {
                          Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "Delete coop",
                            tint = MaterialTheme.colorScheme.error,
                          )
                        }
                      }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                      progress = { ratio },
                      color = if (occupied > coop.capacity) {
                        MaterialTheme.colorScheme.error
                      } else {
                        MaterialTheme.colorScheme.primary
                      },
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = "Occupancy: $occupied / ${coop.capacity}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                      )
                      FilterChip(
                        selected = coop.needsCleaning,
                        onClick = { onToggleCoopCleaning(coop) },
                        leadingIcon = {
                          Icon(
                            imageVector = if (coop.needsCleaning) {
                              Icons.Outlined.CleaningServices
                            } else {
                              Icons.Outlined.CheckCircle
                            },
                            contentDescription = null,
                          )
                        },
                        label = {
                          Text(if (coop.needsCleaning) "Needs Cleaning" else "Sanitized")
                        },
                      )
                    }

                    if (coop.notes.isNotBlank()) {
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = coop.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        1 -> {
          if (uiState.healthLogs.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
              EmptyStateCard(
                title = stringResource(R.string.empty_health_title),
                subtitle = stringResource(R.string.empty_health_subtitle),
                actionLabel = "Log Care or Keep",
                onAction = onAddHealthLog,
                icon = Icons.Outlined.MedicalServices,
                actionTag = "empty_add_health_button",
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(uiState.healthLogs, key = { it.uuid }) { log ->
                val bird = log.birdId?.let { birdMap[it] }
                val coop = log.coopId?.let { coopMap[it] }
                val typeLabel = HealthLogType.entries.firstOrNull { it.name == log.logType }?.label
                  ?: log.logType

                Card(
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  shape = MaterialTheme.shapes.medium,
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      StatusPill(
                        text = typeLabel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                      Text(
                        text = formatShortDate(log.dateMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(log.title, style = MaterialTheme.typography.titleMedium)
                    val subtitleParts = buildList {
                      if (bird != null) add("${bird.bandNumber} • ${bird.name}")
                      if (coop != null) add(coop.name)
                      if (log.dosageOrDuration.isNotBlank()) add(log.dosageOrDuration)
                      if (log.weightGrams != null) add(formatWeight(log.weightGrams))
                    }
                    if (subtitleParts.isNotEmpty()) {
                      Text(
                        text = subtitleParts.joinToString(" • "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    if (log.nextDueMillis != null) {
                      val days = daysUntil(log.nextDueMillis)
                      Spacer(modifier = Modifier.height(6.dp))
                      Text(
                        text = if (days <= 0) "Follow-up due now" else "Next due in $days days (${formatShortDate(log.nextDueMillis)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (days <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        2 -> FeedingObservationsPanel(
          uiState = uiState,
          onAddObservation = onAddFeedingObservation,
        )

        3 -> StockLedgerPanel(
          uiState = uiState,
          onAddStockItem = onAddStockItem,
          onPostMovement = onPostStockMovement,
          onReverseMovement = onReverseStockMovement,
        )

        else -> C10CompliancePanel(
          uiState = uiState,
          onSubmitC10 = onSubmitC10,
          onVerifyC10 = onVerifyC10,
          onApproveC10 = onApproveC10,
        )
      }
    }
  }
}
