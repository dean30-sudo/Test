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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.BreedingStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.StatusPill
import com.example.ui.components.daysUntil
import com.example.ui.components.formatShortDate
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.FarmUiState

@Composable
fun BreedingScreen(
  uiState: FarmUiState,
  onAddBreeding: () -> Unit,
  onEditBreeding: (BreedingRecordEntity) -> Unit,
  onRegisterChicks: (BreedingRecordEntity, String) -> Unit,
  onDeleteBreeding: (BreedingRecordEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val birdMap = uiState.allBirds.associateBy { it.id }
  val coopMap = uiState.coops.associate { it.id to it.name }
  val chicksByClutch = uiState.allBirds.mapNotNull { bird ->
    bird.breedingRecordId?.let { it to bird }
  }.groupBy({ it.first }, { it.second })

  val totalEggs = uiState.breedingRecords.sumOf { it.eggsSet }
  val totalHatched = uiState.breedingRecords.sumOf { it.chicksHatched }
  val hatchRate = if (totalEggs > 0) (totalHatched * 100) / totalEggs else 0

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
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          KpiMetricTile(
            label = "Incubating",
            value = uiState.metrics.activeIncubations.toString(),
            subtitle = "$totalEggs total eggs set",
            icon = Icons.Outlined.Egg,
            accentColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
          KpiMetricTile(
            label = "Hatch Rate",
            value = "$hatchRate%",
            subtitle = "$totalHatched chicks hatched",
            icon = Icons.Outlined.Egg,
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      if (uiState.breedingRecords.isEmpty()) {
        item {
          EmptyStateCard(
            title = stringResource(R.string.empty_breeding_title),
            subtitle = stringResource(R.string.empty_breeding_subtitle),
            actionLabel = "New Breeding Clutch",
            onAction = onAddBreeding,
            icon = Icons.Outlined.Egg,
            actionTag = "empty_add_breeding_button",
          )
        }
      } else {
        items(uiState.breedingRecords, key = { it.id }) { record ->
          val sire = record.sireId?.let { birdMap[it] }
          val dam = record.damId?.let { birdMap[it] }
          val coopName = record.coopId?.let { coopMap[it] }
          val registeredChicks = chicksByClutch[record.id].orEmpty()
          val statusLabel = BreedingStatus.entries.firstOrNull { it.name == record.status }?.label
            ?: record.status
          val defaultBloodline = listOfNotNull(sire?.bloodline, dam?.bloodline)
            .distinct()
            .joinToString(" x ")
            .ifBlank { "Heritage Cross" }

          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("breeding_card_${record.id}"),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                  ) {
                    Text(
                      text = record.pairCode,
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                  StatusPill(
                    text = statusLabel,
                    containerColor = when (record.status) {
                      BreedingStatus.INCUBATING.name -> MaterialTheme.colorScheme.secondaryContainer
                      BreedingStatus.HATCHED.name -> MaterialTheme.colorScheme.tertiaryContainer
                      else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = when (record.status) {
                      BreedingStatus.INCUBATING.name -> MaterialTheme.colorScheme.onSecondaryContainer
                      BreedingStatus.HATCHED.name -> MaterialTheme.colorScheme.onTertiaryContainer
                      else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                  )
                }

                Row {
                  IconButton(onClick = { onEditBreeding(record) }) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit clutch")
                  }
                  IconButton(onClick = { onDeleteBreeding(record) }) {
                    Icon(
                      Icons.Outlined.Delete,
                      contentDescription = "Delete clutch",
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "${sire?.name ?: "Unassigned Sire"} × ${dam?.name ?: "Unassigned Dam"}",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = DisplayFontFamily),
              )
              if (coopName != null) {
                Text(
                  text = "Pen: $coopName • Paired ${formatShortDate(record.pairedDateMillis)}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "Eggs: ${record.eggsSet} • Fertile: ${record.fertileEggs} • Hatched: ${record.chicksHatched} • Registered: ${registeredChicks.size}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
              )

              if (record.expectedHatchMillis != null && record.status == BreedingStatus.INCUBATING.name) {
                val daysRemaining = daysUntil(record.expectedHatchMillis).coerceIn(0, 21)
                val progress = ((21 - daysRemaining) / 21f).coerceIn(0.05f, 1f)
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                  progress = { progress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = if (daysRemaining == 0L) {
                    "Hatch window reached (${formatShortDate(record.expectedHatchMillis)})"
                  } else {
                    "$daysRemaining days until hatch (${formatShortDate(record.expectedHatchMillis)})"
                  },
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }

              Spacer(modifier = Modifier.height(10.dp))
              FilledTonalButton(
                onClick = { onRegisterChicks(record, defaultBloodline) },
                modifier = Modifier.testTag("register_chicks_${record.id}"),
              ) {
                Text("Register Hatched Chicks")
              }

              if (record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = record.notes,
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
}
