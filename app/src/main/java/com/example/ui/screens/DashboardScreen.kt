package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BirdRowCard
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.StatusPill
import com.example.ui.components.daysUntil
import com.example.ui.components.formatShortDate
import com.example.ui.components.formatSignedCurrencyCents
import com.example.ui.viewmodel.FarmUiState

@Composable
fun DashboardScreen(
  uiState: FarmUiState,
  onNavigateFlock: () -> Unit,
  onNavigateBreeding: () -> Unit,
  onNavigateCare: () -> Unit,
  onNavigateLedger: () -> Unit,
  onBirdClick: (Long) -> Unit,
  onQuickAddBird: () -> Unit,
  onQuickAddCoop: () -> Unit,
  onQuickAddBreeding: () -> Unit,
  onQuickAddHealth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val coopNameMap = uiState.coops.associate { it.id to it.name }
  val birdMap = uiState.allBirds.associateBy { it.id }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(196.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_farm_hero),
              contentDescription = stringResource(R.string.cd_farm_hero),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color.Black.copy(alpha = 0.12f),
                      Color.Black.copy(alpha = 0.72f),
                    )
                  )
                )
            )
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = MaterialTheme.shapes.small,
              ) {
                Text(
                  text = "ROOM v4 LEDGER • ${uiState.metrics.totalCoops} COOPS • ${uiState.metrics.pendingC10Count} C-10",
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = uiState.farms.firstOrNull { it.uuid == uiState.activeFarmId }?.name
                  ?: "Heritage Farm Overview",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
              )
              Text(
                text = "${uiState.metrics.totalActiveBirds} active birds • ${uiState.metrics.maleCount} cocks/stags, ${uiState.metrics.femaleCount} hens/pullets",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
              )
            }
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            KpiMetricTile(
              label = "Active Flock",
              value = uiState.metrics.totalActiveBirds.toString(),
              subtitle = "${uiState.metrics.conditioningCount} in keep",
              icon = Icons.Outlined.Pets,
              accentColor = MaterialTheme.colorScheme.primary,
              onClick = onNavigateFlock,
              modifier = Modifier.weight(1f),
            )
            KpiMetricTile(
              label = "Incubating",
              value = uiState.metrics.activeIncubations.toString(),
              subtitle = "${uiState.breedingRecords.size} total clutches",
              icon = Icons.Outlined.Egg,
              accentColor = MaterialTheme.colorScheme.secondary,
              onClick = onNavigateBreeding,
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            KpiMetricTile(
              label = "Care Alerts",
              value = (uiState.metrics.dueCareCount + uiState.metrics.coopsNeedingCleaning).toString(),
              subtitle = "${uiState.metrics.coopsNeedingCleaning} pens to clean",
              icon = Icons.Outlined.MedicalServices,
              accentColor = MaterialTheme.colorScheme.tertiary,
              onClick = onNavigateCare,
              modifier = Modifier.weight(1f),
            )
            KpiMetricTile(
              label = "Net Balance",
              value = formatSignedCurrencyCents(uiState.metrics.netBalanceCents),
              subtitle = "${uiState.transactions.size} ledger entries",
              icon = Icons.Outlined.AccountBalanceWallet,
              accentColor = if (uiState.metrics.netBalanceCents >= 0) {
                MaterialTheme.colorScheme.tertiary
              } else {
                MaterialTheme.colorScheme.primary
              },
              onClick = onNavigateLedger,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      item {
        Text(
          text = "Quick Actions",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          item {
            QuickActionButton(
              label = "Add Bird",
              icon = Icons.Outlined.Add,
              tag = "quick_add_bird",
              onClick = onQuickAddBird,
            )
          }
          item {
            QuickActionButton(
              label = "Add Coop",
              icon = Icons.Outlined.HomeWork,
              tag = "quick_add_coop",
              onClick = onQuickAddCoop,
            )
          }
          item {
            QuickActionButton(
              label = "Pair Clutch",
              icon = Icons.Outlined.Egg,
              tag = "quick_add_breeding",
              onClick = onQuickAddBreeding,
            )
          }
          item {
            QuickActionButton(
              label = "Log Care",
              icon = Icons.Outlined.FitnessCenter,
              tag = "quick_add_health",
              onClick = onQuickAddHealth,
            )
          }
        }
      }

      val dirtyCoops = uiState.coops.filter { it.needsCleaning }
      if (dirtyCoops.isNotEmpty() || uiState.dueHealthLogs.isNotEmpty()) {
        item {
          Text(
            text = "Farm Alerts & Reminders",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        items(dirtyCoops, key = { "dirty_${it.id}" }) { coop ->
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onNavigateCare),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.Outlined.CleaningServices,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(coop.name, style = MaterialTheme.typography.titleMedium)
                Text(
                  "Sanitation & bedding change flagged",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              StatusPill(
                text = "Clean Pen",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
        items(uiState.dueHealthLogs.take(4), key = { "due_${it.id}" }) { log ->
          val targetBird = log.birdId?.let { birdMap[it] }
          val days = log.nextDueMillis?.let { daysUntil(it) } ?: 0L
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onNavigateCare),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.Outlined.NotificationsActive,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = log.title,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = targetBird?.let { "${it.bandNumber} • ${it.name}" } ?: "Flock care",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              StatusPill(
                text = if (days <= 0) "Due Now" else "In ${days}d",
                containerColor = if (days <= 0) {
                  MaterialTheme.colorScheme.errorContainer
                } else {
                  MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (days <= 0) {
                  MaterialTheme.colorScheme.onErrorContainer
                } else {
                  MaterialTheme.colorScheme.onPrimaryContainer
                },
              )
            }
          }
        }
      }

      if (uiState.allBirds.isNotEmpty()) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Recent Flock Updates",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "View All",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clickable(onClick = onNavigateFlock)
                .padding(4.dp),
            )
          }
        }
        items(uiState.allBirds.take(3), key = { "recent_${it.id}" }) { bird ->
          BirdRowCard(
            bird = bird,
            coopName = bird.coopId?.let { coopNameMap[it] },
            onClick = { onBirdClick(bird.id) },
          )
        }
      } else {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.medium,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.AutoMirrored.Outlined.TrendingUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Start Your Farm Ledger",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "Add your pens and register broodstock to unlock lineage trees, conditioning logs, and hatch countdowns.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }
}

@Composable
private fun QuickActionButton(
  label: String,
  icon: ImageVector,
  tag: String,
  onClick: () -> Unit,
) {
  FilledTonalButton(
    onClick = onClick,
    modifier = Modifier
      .height(48.dp)
      .testTag(tag),
  ) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.width(8.dp))
    Text(label)
  }
}
