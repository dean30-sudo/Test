package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Female
import androidx.compose.material.icons.outlined.Male
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.entity.BirdEntity
import com.example.data.local.entity.BirdSex
import com.example.data.local.entity.BirdStage
import com.example.data.local.entity.BirdStatus
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.HealthLogType
import com.example.ui.components.BirdRowCard
import com.example.ui.components.StatusPill
import com.example.ui.components.birdStatusColors
import com.example.ui.components.formatShortDate
import com.example.ui.components.formatWeight
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BirdDetailScreen(
  bird: BirdEntity?,
  allBirds: List<BirdEntity>,
  coops: List<CoopEntity>,
  offspring: List<BirdEntity>,
  healthLogs: List<HealthLogEntity>,
  onBack: () -> Unit,
  onEditBird: (BirdEntity) -> Unit,
  onDeleteBird: (BirdEntity) -> Unit,
  onStatusChange: (BirdEntity, BirdStatus) -> Unit,
  onAddCareLog: (Long) -> Unit,
  onNavigateBird: (Long) -> Unit,
) {
  var showDeleteConfirm by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text(bird?.bandNumber ?: "Bird Profile", fontFamily = MonoFontFamily) },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("detail_back_button"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        actions = {
          if (bird != null) {
            IconButton(
              onClick = { onEditBird(bird) },
              modifier = Modifier.testTag("detail_edit_button"),
            ) {
              Icon(Icons.Outlined.Edit, contentDescription = "Edit bird")
            }
            IconButton(
              onClick = { showDeleteConfirm = true },
              modifier = Modifier.testTag("detail_delete_button"),
            ) {
              Icon(
                Icons.Outlined.Delete,
                contentDescription = "Delete bird",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    if (bird == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("Bird record not found.", style = MaterialTheme.typography.bodyLarge)
      }
      return@Scaffold
    }

    val coopMap = coops.associate { it.id to it.name }
    val birdMap = allBirds.associateBy { it.id }
    val sire = bird.sireId?.let { birdMap[it] }
    val dam = bird.damId?.let { birdMap[it] }
    val (pillBg, pillFg) = birdStatusColors(bird.status)
    val stageLabel = BirdStage.entries.firstOrNull { it.name == bird.stage }?.label ?: bird.stage
    val sexLabel = BirdSex.entries.firstOrNull { it.name == bird.sex }?.label ?: bird.sex

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(20.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(76.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  if (!bird.photoUri.isNullOrBlank()) {
                    AsyncImage(
                      model = bird.photoUri,
                      contentDescription = stringResource(R.string.cd_bird_photo),
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  } else {
                    Icon(
                      imageVector = if (bird.sex == BirdSex.MALE.name) {
                        Icons.Outlined.Male
                      } else {
                        Icons.Outlined.Female
                      },
                      contentDescription = sexLabel,
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.size(34.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = bird.name,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = DisplayFontFamily),
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "${bird.bloodline} • $sexLabel $stageLabel",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                      text = BirdStatus.entries.firstOrNull { it.name == bird.status }?.label ?: bird.status,
                      containerColor = pillBg,
                      contentColor = pillFg,
                    )
                    if (bird.wingBand.isNotBlank()) {
                      Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                      ) {
                        Text(
                          text = "WB ${bird.wingBand}",
                          style = MaterialTheme.typography.labelSmall,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                    }
                    if (!bird.breedingRecordUuid.isNullOrBlank()) {
                      Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small,
                      ) {
                        Text(
                          text = "Hatch #${bird.breedingRecordId}",
                          style = MaterialTheme.typography.labelSmall,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                InfoStatBox(
                  label = "Weight",
                  value = formatWeight(bird.weightGrams),
                  modifier = Modifier.weight(1f),
                )
                InfoStatBox(
                  label = "Coop / Pen",
                  value = bird.coopId?.let { coopMap[it] } ?: "Unassigned",
                  modifier = Modifier.weight(1f),
                )
                InfoStatBox(
                  label = "Comb",
                  value = bird.combType.ifBlank { "—" },
                  modifier = Modifier.weight(1f),
                )
              }

              if (bird.plumageColor.isNotBlank() || bird.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                if (bird.plumageColor.isNotBlank()) {
                  Text(
                    text = "Plumage: ${bird.plumageColor}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                  )
                }
                if (bird.notes.isNotBlank()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = bird.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        item {
          Text("Quick Status Update", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            BirdStatus.entries.forEach { statusOption ->
              FilterChip(
                selected = bird.status == statusOption.name,
                onClick = { onStatusChange(bird, statusOption) },
                label = { Text(statusOption.label) },
              )
            }
          }
        }

        item {
          Text("Pedigree Lineage", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ParentCard(
              role = "Sire (Father)",
              parent = sire,
              onClick = { sire?.let { onNavigateBird(it.id) } },
              modifier = Modifier.weight(1f),
            )
            ParentCard(
              role = "Dam (Mother)",
              parent = dam,
              onClick = { dam?.let { onNavigateBird(it.id) } },
              modifier = Modifier.weight(1f),
            )
          }
        }

        if (offspring.isNotEmpty()) {
          item {
            Text(
              text = "Recorded Offspring (${offspring.size})",
              style = MaterialTheme.typography.titleMedium,
            )
          }
          items(offspring, key = { "child_${it.id}" }) { child ->
            BirdRowCard(
              bird = child,
              coopName = child.coopId?.let { coopMap[it] },
              onClick = { onNavigateBird(child.id) },
            )
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Care & Weight Logs (${healthLogs.size})", style = MaterialTheme.typography.titleMedium)
            FilledTonalButton(
              onClick = { onAddCareLog(bird.id) },
              modifier = Modifier.testTag("detail_add_care_button"),
            ) {
              Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Log Care")
            }
          }
        }

        if (healthLogs.isEmpty()) {
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Outlined.MedicalServices,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = "No vaccinations, conditioning keeps, or weight logs recorded for this bird yet.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          items(healthLogs, key = { "h_${it.id}" }) { log ->
            val typeLabel = HealthLogType.entries.firstOrNull { it.name == log.logType }?.label ?: log.logType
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
                  Text(log.title, style = MaterialTheme.typography.titleMedium)
                  Text(
                    text = buildString {
                      append(typeLabel)
                      if (log.dosageOrDuration.isNotBlank()) append(" • ${log.dosageOrDuration}")
                      if (log.weightGrams != null) append(" • ${formatWeight(log.weightGrams)}")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = formatShortDate(log.dateMillis),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
      }
    }
  }

  if (showDeleteConfirm && bird != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text("Delete Bird Record?") },
      text = { Text("Remove ${bird.name} (${bird.bandNumber}) and its care history from the farm database?") },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteConfirm = false
            onDeleteBird(bird)
          },
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun InfoStatBox(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = MaterialTheme.shapes.small,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ParentCard(
  role: String,
  parent: BirdEntity?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.then(if (parent != null) Modifier.clickable(onClick = onClick) else Modifier),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = role,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(4.dp))
      if (parent != null) {
        Text(
          text = parent.name,
          style = MaterialTheme.typography.titleMedium.copy(fontFamily = DisplayFontFamily),
          maxLines = 1,
        )
        Text(
          text = "${parent.bandNumber} • ${parent.bloodline}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
        )
      } else {
        Text(
          text = "Unrecorded",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
