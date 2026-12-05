package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.entity.BirdEntity
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.C10ActionType
import com.example.data.local.entity.C10RecordEntity
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.FarmEntity
import com.example.data.local.entity.FeedingObservationEntity
import com.example.data.local.entity.StockCategory
import com.example.data.local.entity.StockItemEntity
import com.example.data.local.entity.StockMovementType

@Composable
fun FarmManagerDialog(
  farms: List<FarmEntity>,
  activeFarmId: String,
  onSelectFarm: (String) -> Unit,
  onCreateFarm: (String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var newFarmName by remember { mutableStateOf("") }
  var location by remember { mutableStateOf("") }
  var owner by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Farm Scope (UUID)") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 420.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Active Farms", style = MaterialTheme.typography.labelLarge)
        farms.forEach { farm ->
          OutlinedButton(
            onClick = {
              onSelectFarm(farm.uuid)
              onDismiss()
            },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = if (farm.uuid == activeFarmId) "✓ ${farm.name}" else farm.name,
            )
          }
        }
        Text("Add New Farm Scope", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
          value = newFarmName,
          onValueChange = { newFarmName = it; errorMsg = null },
          label = { Text("Farm Name *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("new_farm_name_input"),
        )
        OutlinedTextField(
          value = location,
          onValueChange = { location = it },
          label = { Text("Location / Yard") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = owner,
          onValueChange = { owner = it },
          label = { Text("Manager / Breeder") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorMsg != null) {
          Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (newFarmName.isBlank()) {
            errorMsg = "Farm name is required."
          } else {
            onCreateFarm(newFarmName, location, owner)
            onDismiss()
          }
        },
        modifier = Modifier.testTag("create_farm_button"),
      ) { Text("Create & Switch") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StockItemEditorDialog(
  onDismiss: () -> Unit,
  onSave: (StockItemEntity) -> Unit,
) {
  var sku by remember { mutableStateOf("") }
  var name by remember { mutableStateOf("") }
  var category by remember { mutableStateOf(StockCategory.FEED.name) }
  var unitLabel by remember { mutableStateOf("bags") }
  var thresholdText by remember { mutableStateOf("5") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add Integer Stock Item") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = sku,
          onValueChange = { sku = it; errorMsg = null },
          label = { Text("SKU / Code *") },
          placeholder = { Text("FEED-STARTER-50") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("stock_sku_input"),
        )
        OutlinedTextField(
          value = name,
          onValueChange = { name = it; errorMsg = null },
          label = { Text("Item Name *") },
          placeholder = { Text("Chick Booster 50kg Bag") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("stock_name_input"),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StockCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat.name,
              onClick = { category = cat.name },
              label = { Text(cat.label) },
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = unitLabel,
            onValueChange = { unitLabel = it },
            label = { Text("Whole Unit Label") },
            placeholder = { Text("bags / doses") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = thresholdText,
            onValueChange = { thresholdText = it.filter { c -> c.isDigit() } },
            label = { Text("Low Alert (Int)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (sku.isBlank() || name.isBlank()) {
            errorMsg = "SKU and Item Name are required."
          } else {
            onSave(
              StockItemEntity(
                sku = sku.trim(),
                name = name.trim(),
                category = category,
                unitLabel = unitLabel.trim().ifBlank { "units" },
                reorderThresholdQty = thresholdText.toIntOrNull() ?: 5,
              )
            )
          }
        },
        modifier = Modifier.testTag("save_stock_item_button"),
      ) { Text("Save Item") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StockMovementDialog(
  stockItems: List<StockItemEntity>,
  preselectedItemUuid: String?,
  onDismiss: () -> Unit,
  onPost: (String, StockMovementType, Int, String, String?, String) -> Unit,
) {
  var selectedUuid by remember { mutableStateOf(preselectedItemUuid ?: stockItems.firstOrNull()?.uuid.orEmpty()) }
  var movementType by remember { mutableStateOf(StockMovementType.RECEIPT) }
  var qtyText by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var recordedBy by remember { mutableStateOf("Farm Manager") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Post Integer Stock Entry") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Item", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          stockItems.forEach { item ->
            FilterChip(
              selected = selectedUuid == item.uuid,
              onClick = { selectedUuid = item.uuid },
              label = { Text("${item.sku} (${item.unitLabel})") },
            )
          }
        }
        Text("Append-Only Movement Type", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StockMovementType.entries.filter { it != StockMovementType.REVERSAL }.forEach { type ->
            FilterChip(
              selected = movementType == type,
              onClick = { movementType = type },
              label = { Text(type.label) },
            )
          }
        }
        OutlinedTextField(
          value = qtyText,
          onValueChange = { qtyText = it.filter { c -> c.isDigit() } },
          label = { Text("Whole Integer Quantity *") },
          placeholder = { Text("10") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.fillMaxWidth().testTag("stock_qty_input"),
        )
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Reference / Delivery Note") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = recordedBy,
          onValueChange = { recordedBy = it },
          label = { Text("Recorded By") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val qty = qtyText.toIntOrNull()
          if (selectedUuid.isBlank() || qty == null || qty <= 0) {
            errorMsg = "Select a stock item and enter a positive whole integer."
          } else {
            onPost(selectedUuid, movementType, qty, note, null, recordedBy)
          }
        },
        modifier = Modifier.testTag("post_stock_movement_button"),
      ) { Text("Post Entry") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedingObservationDialog(
  birds: List<BirdEntity>,
  coops: List<CoopEntity>,
  onDismiss: () -> Unit,
  onSave: (FeedingObservationEntity) -> Unit,
) {
  var coopId by remember { mutableStateOf<Long?>(null) }
  var birdId by remember { mutableStateOf<Long?>(null) }
  var rationName by remember { mutableStateOf("") }
  var intakeText by remember { mutableStateOf("") }
  var appetiteScore by remember { mutableIntStateOf(5) }
  var waterObserved by remember { mutableStateOf(true) }
  var notes by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Log Feeding Observation") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 420.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Observation only: logging feeding never deducts from the Stock Ledger.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.secondary,
        )
        OutlinedTextField(
          value = rationName,
          onValueChange = { rationName = it; errorMsg = null },
          label = { Text("Observed Ration *") },
          placeholder = { Text("Breeder Pellet + Cracked Corn") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("feeding_ration_input"),
        )
        OutlinedTextField(
          value = intakeText,
          onValueChange = { intakeText = it.filter { c -> c.isDigit() } },
          label = { Text("Observed Intake (grams) *") },
          placeholder = { Text("120") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.fillMaxWidth().testTag("feeding_grams_input"),
        )
        IdSelectorDropdown(
          label = "Coop / Pen (Optional)",
          selectedLabel = coops.firstOrNull { it.id == coopId }?.name ?: "None",
          options = listOf(null to "None") + coops.map { it.id to it.name },
          onSelect = { coopId = it },
        )
        IdSelectorDropdown(
          label = "Bird (Optional)",
          selectedLabel = birds.firstOrNull { it.id == birdId }?.let { "${it.bandNumber} • ${it.name}" } ?: "None",
          options = listOf(null to "None") + birds.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { birdId = it },
        )
        Text("Appetite Score (1–5)", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          (1..5).forEach { score ->
            FilterChip(
              selected = appetiteScore == score,
              onClick = { appetiteScore = score },
              label = { Text("$score / 5") },
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Clean Water Observed", style = MaterialTheme.typography.bodyLarge)
          Switch(checked = waterObserved, onCheckedChange = { waterObserved = it })
        }
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Observation Notes") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val grams = intakeText.toIntOrNull()
          if (rationName.isBlank() || grams == null || grams <= 0) {
            errorMsg = "Enter ration name and positive intake in grams."
          } else {
            onSave(
              FeedingObservationEntity(
                coopId = coopId,
                birdId = birdId,
                rationName = rationName.trim(),
                observedIntakeGrams = grams,
                appetiteScore = appetiteScore,
                waterObserved = waterObserved,
                notes = notes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("save_feeding_button"),
      ) { Text("Log Observation") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun RegisterHatchedChicksDialog(
  record: BreedingRecordEntity,
  defaultBloodline: String,
  coops: List<CoopEntity>,
  onDismiss: () -> Unit,
  onRegister: (Long, String, String, Long?, Int) -> Unit,
) {
  var bandPrefix by remember { mutableStateOf(record.pairCode) }
  var bloodline by remember { mutableStateOf(defaultBloodline) }
  var countText by remember { mutableStateOf(record.chicksHatched.coerceAtLeast(1).toString()) }
  var coopId by remember { mutableStateOf(record.coopId) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Register Hatched Chicks") },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Chicks will inherit Sire, Dam, and canonical Clutch ${record.pairCode}.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = bandPrefix,
          onValueChange = { bandPrefix = it; errorMsg = null },
          label = { Text("Band Prefix *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = bloodline,
          onValueChange = { bloodline = it; errorMsg = null },
          label = { Text("Offspring Bloodline *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = countText,
          onValueChange = { countText = it.filter { c -> c.isDigit() } },
          label = { Text("Chick Count (1–25) *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        IdSelectorDropdown(
          label = "Brooder / Coop",
          selectedLabel = coops.firstOrNull { it.id == coopId }?.name ?: "Unassigned",
          options = listOf(null to "Unassigned") + coops.map { it.id to it.name },
          onSelect = { coopId = it },
        )
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val count = countText.toIntOrNull()
          if (bandPrefix.isBlank() || bloodline.isBlank() || count == null || count !in 1..25) {
            errorMsg = "Enter valid prefix, bloodline, and count (1–25)."
          } else {
            onRegister(record.id, bandPrefix, bloodline, coopId, count)
          }
        },
        modifier = Modifier.testTag("confirm_register_chicks_button"),
      ) { Text("Create Chicks") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun C10SubmitDialog(
  birds: List<BirdEntity>,
  onDismiss: () -> Unit,
  onSubmit: (BirdEntity?, String, C10ActionType, String, String) -> Unit,
) {
  var selectedBirdId by remember { mutableStateOf(birds.firstOrNull()?.id) }
  var c10Code by remember { mutableStateOf("C10-${System.currentTimeMillis() % 100000}") }
  var actionType by remember { mutableStateOf(C10ActionType.QUARANTINE_RELEASE) }
  var requestedBy by remember { mutableStateOf("Handler") }
  var note by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Submit C-10 Compliance") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = c10Code,
          onValueChange = { c10Code = it; errorMsg = null },
          label = { Text("C-10 Reference Code *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("c10_code_input"),
        )
        Text("Action Type", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          C10ActionType.entries.forEach { act ->
            FilterChip(
              selected = actionType == act,
              onClick = { actionType = act },
              label = { Text(act.label) },
            )
          }
        }
        IdSelectorDropdown(
          label = "Subject Bird",
          selectedLabel = birds.firstOrNull { it.id == selectedBirdId }
            ?.let { "${it.bandNumber} • ${it.name}" } ?: "Farm-wide Audit",
          options = listOf(null to "Farm-wide Audit") +
            birds.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { selectedBirdId = it },
        )
        OutlinedTextField(
          value = requestedBy,
          onValueChange = { requestedBy = it; errorMsg = null },
          label = { Text("Requested By *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Request Note") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (c10Code.isBlank() || requestedBy.isBlank()) {
            errorMsg = "C-10 Code and Requester are required."
          } else {
            val bird = birds.firstOrNull { it.id == selectedBirdId }
            onSubmit(bird, c10Code, actionType, requestedBy, note)
          }
        },
        modifier = Modifier.testTag("submit_c10_button"),
      ) { Text("Submit C-10") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun C10VerifyDialog(
  record: C10RecordEntity,
  onDismiss: () -> Unit,
  onVerify: (String, String, Boolean, Boolean, Boolean, String, String?, String) -> Unit,
) {
  val context = LocalContext.current
  var verifierName by remember { mutableStateOf("") }
  var legBandMatched by remember { mutableStateOf(false) }
  var plumageVerified by remember { mutableStateOf(false) }
  var healthCleared by remember { mutableStateOf(false) }
  var sealCode by remember { mutableStateOf("") }
  var evidenceUri by remember { mutableStateOf<String?>(null) }
  var note by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      try {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      } catch (_: SecurityException) {
      }
      evidenceUri = uri.toString()
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("C-10 Physical Verification") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 440.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Physical checks and physical evidence (seal code or photo) are required before approval.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = verifierName,
          onValueChange = { verifierName = it; errorMsg = null },
          label = { Text("Inspector / Verifier Name *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("c10_verifier_input"),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = legBandMatched, onCheckedChange = { legBandMatched = it })
          Text("Leg & Wing Band physically matched")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = plumageVerified, onCheckedChange = { plumageVerified = it })
          Text("Plumage & physical markings verified")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = healthCleared, onCheckedChange = { healthCleared = it })
          Text("Biosecurity / health inspection cleared")
        }
        OutlinedTextField(
          value = sealCode,
          onValueChange = { sealCode = it; errorMsg = null },
          label = { Text("Physical Seal / Tag Code *") },
          placeholder = { Text("SEAL-8841") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("c10_seal_input"),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
          ) {
            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (evidenceUri == null) "Attach Photo" else "Photo Attached")
          }
          if (evidenceUri != null) {
            AsyncImage(
              model = evidenceUri,
              contentDescription = "Physical evidence photo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(44.dp).clip(MaterialTheme.shapes.small),
            )
          }
        }
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Verification Notes") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (verifierName.isBlank()) {
            errorMsg = "Verifier name is required."
          } else if (!legBandMatched || !plumageVerified || !healthCleared) {
            errorMsg = "All three physical inspection checks must be confirmed."
          } else if (sealCode.isBlank() && evidenceUri.isNullOrBlank()) {
            errorMsg = "Physical Seal Code or Photo Evidence is mandatory."
          } else {
            onVerify(
              record.uuid,
              verifierName,
              legBandMatched,
              plumageVerified,
              healthCleared,
              sealCode,
              evidenceUri,
              note,
            )
          }
        },
        modifier = Modifier.testTag("confirm_c10_verify_button"),
      ) { Text("Verify C-10") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun C10ApproveDialog(
  record: C10RecordEntity,
  onDismiss: () -> Unit,
  onApprove: (String, String, String) -> Unit,
  onReject: (String, String, String) -> Unit,
) {
  var approverName by remember { mutableStateOf("") }
  var decisionNote by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("C-10 Final Approval") },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Verified by ${record.verifierName ?: "—"} • Seal: ${record.physicalSealCode.ifBlank { "Photo Attached" }}",
          style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
          value = approverName,
          onValueChange = { approverName = it; errorMsg = null },
          label = { Text("Independent Approver Name *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("c10_approver_input"),
        )
        OutlinedTextField(
          value = decisionNote,
          onValueChange = { decisionNote = it; errorMsg = null },
          label = { Text("Approval / Rejection Note") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (approverName.isBlank()) {
            errorMsg = "Approver name is required."
          } else if (approverName.trim().equals(record.verifierName?.trim(), ignoreCase = true)) {
            errorMsg = "Separation of duties: Approver cannot be the same person as Verifier."
          } else {
            onApprove(record.uuid, approverName, decisionNote)
          }
        },
        modifier = Modifier.testTag("confirm_c10_approve_button"),
      ) { Text("Approve") }
    },
    dismissButton = {
      Row {
        TextButton(
          onClick = {
            if (approverName.isBlank() || decisionNote.isBlank()) {
              errorMsg = "Enter reviewer name and rejection reason."
            } else {
              onReject(record.uuid, approverName, decisionNote)
            }
          },
        ) { Text("Reject", color = MaterialTheme.colorScheme.error) }
        TextButton(onClick = onDismiss) { Text("Cancel") }
      }
    },
  )
}
