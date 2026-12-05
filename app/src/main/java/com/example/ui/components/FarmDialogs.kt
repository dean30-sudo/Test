package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import com.example.data.local.entity.BirdSex
import com.example.data.local.entity.BirdStage
import com.example.data.local.entity.BirdStatus
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.CoopType
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.HealthLogType
import com.example.data.local.entity.TransactionCategory
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

private val HERITAGE_BLOODLINES = listOf(
  "Kelso",
  "Sweater",
  "Hatch",
  "Roundhead",
  "Albany",
  "Claret",
  "Lemon",
  "Radio",
)

private val COMB_TYPES = listOf("Pea Comb", "Straight Comb", "Rose Comb", "Dubbed")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BirdEditorDialog(
  existingBird: BirdEntity?,
  coops: List<CoopEntity>,
  allBirds: List<BirdEntity>,
  onDismiss: () -> Unit,
  onSave: (BirdEntity) -> Unit,
) {
  val context = LocalContext.current
  var bandNumber by remember { mutableStateOf(existingBird?.bandNumber ?: "") }
  var wingBand by remember { mutableStateOf(existingBird?.wingBand ?: "") }
  var name by remember { mutableStateOf(existingBird?.name ?: "") }
  var bloodline by remember { mutableStateOf(existingBird?.bloodline ?: "") }
  var sex by remember { mutableStateOf(existingBird?.sex ?: BirdSex.MALE.name) }
  var stage by remember { mutableStateOf(existingBird?.stage ?: BirdStage.STAG.name) }
  var status by remember { mutableStateOf(existingBird?.status ?: BirdStatus.ACTIVE.name) }
  var plumage by remember { mutableStateOf(existingBird?.plumageColor ?: "") }
  var combType by remember { mutableStateOf(existingBird?.combType ?: "Pea Comb") }
  var weightText by remember {
    mutableStateOf(
      if ((existingBird?.weightGrams ?: 0) > 0) existingBird?.weightGrams.toString() else ""
    )
  }
  var selectedCoopId by remember { mutableStateOf(existingBird?.coopId) }
  var selectedSireId by remember { mutableStateOf(existingBird?.sireId) }
  var selectedDamId by remember { mutableStateOf(existingBird?.damId) }
  var photoUri by remember { mutableStateOf(existingBird?.photoUri) }
  var notes by remember { mutableStateOf(existingBird?.notes ?: "") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      try {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      } catch (_: SecurityException) {
        // URI may only carry transient grant depending on provider
      }
      photoUri = uri.toString()
    }
  }

  val potentialSires = remember(allBirds, existingBird) {
    allBirds.filter { it.sex == BirdSex.MALE.name && it.id != existingBird?.id }
  }
  val potentialDams = remember(allBirds, existingBird) {
    allBirds.filter { it.sex == BirdSex.FEMALE.name && it.id != existingBird?.id }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existingBird == null) "Register Bird" else "Edit Bird") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 460.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            modifier = Modifier.testTag("pick_bird_photo_button"),
          ) {
            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (photoUri == null) "Add Photo" else "Change Photo")
          }
          if (photoUri != null) {
            AsyncImage(
              model = photoUri,
              contentDescription = "Selected bird photo",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.small),
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = bandNumber,
            onValueChange = { bandNumber = it; errorMsg = null },
            label = { Text("Leg Band *") },
            placeholder = { Text("GF-101") },
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("bird_band_input"),
          )
          OutlinedTextField(
            value = wingBand,
            onValueChange = { wingBand = it },
            label = { Text("Wing Band") },
            placeholder = { Text("WB-24") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        OutlinedTextField(
          value = name,
          onValueChange = { name = it; errorMsg = null },
          label = { Text("Bird Name *") },
          placeholder = { Text("Crimson Duke") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("bird_name_input"),
        )

        OutlinedTextField(
          value = bloodline,
          onValueChange = { bloodline = it; errorMsg = null },
          label = { Text("Bloodline / Strain *") },
          placeholder = { Text("Kelso / Hatch Cross") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("bird_bloodline_input"),
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          HERITAGE_BLOODLINES.forEach { strain ->
            FilterChip(
              selected = bloodline.equals(strain, ignoreCase = true),
              onClick = { bloodline = strain; errorMsg = null },
              label = { Text(strain) },
            )
          }
        }

        Text("Sex & Stage", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          BirdSex.entries.forEach { item ->
            FilterChip(
              selected = sex == item.name,
              onClick = {
                sex = item.name
                stage = if (item == BirdSex.MALE) BirdStage.STAG.name else BirdStage.PULLET.name
              },
              label = { Text(item.label) },
            )
          }
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          BirdStage.entries.forEach { item ->
            FilterChip(
              selected = stage == item.name,
              onClick = { stage = item.name },
              label = { Text(item.label) },
            )
          }
        }

        Text("Status", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          BirdStatus.entries.forEach { item ->
            FilterChip(
              selected = status == item.name,
              onClick = { status = item.name },
              label = { Text(item.label) },
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Weight (g)") },
            placeholder = { Text("2150") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = plumage,
            onValueChange = { plumage = it },
            label = { Text("Plumage") },
            placeholder = { Text("Red / Spangled") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          COMB_TYPES.forEach { comb ->
            FilterChip(
              selected = combType == comb,
              onClick = { combType = comb },
              label = { Text(comb) },
            )
          }
        }

        IdSelectorDropdown(
          label = "Assigned Coop / Pen",
          selectedLabel = coops.firstOrNull { it.id == selectedCoopId }?.name ?: "Unassigned",
          options = listOf(null to "Unassigned") + coops.map { it.id to it.name },
          onSelect = { selectedCoopId = it },
        )

        IdSelectorDropdown(
          label = "Sire (Father)",
          selectedLabel = potentialSires.firstOrNull { it.id == selectedSireId }
            ?.let { "${it.bandNumber} • ${it.name}" } ?: "Unknown",
          options = listOf(null to "Unknown") +
            potentialSires.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { selectedSireId = it },
        )

        IdSelectorDropdown(
          label = "Dam (Mother)",
          selectedLabel = potentialDams.firstOrNull { it.id == selectedDamId }
            ?.let { "${it.bandNumber} • ${it.name}" } ?: "Unknown",
          options = listOf(null to "Unknown") +
            potentialDams.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { selectedDamId = it },
        )

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Breeder Notes") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )

        if (errorMsg != null) {
          Text(
            text = errorMsg!!,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (bandNumber.isBlank() || name.isBlank() || bloodline.isBlank()) {
            errorMsg = "Leg Band, Bird Name, and Bloodline are required."
          } else {
            onSave(
              (existingBird ?: BirdEntity(
                bandNumber = bandNumber.trim(),
                name = name.trim(),
                bloodline = bloodline.trim(),
              )).copy(
                bandNumber = bandNumber.trim(),
                wingBand = wingBand.trim(),
                name = name.trim(),
                bloodline = bloodline.trim(),
                sex = sex,
                stage = stage,
                status = status,
                plumageColor = plumage.trim(),
                combType = combType,
                weightGrams = weightText.toIntOrNull() ?: 0,
                coopId = selectedCoopId,
                sireId = selectedSireId,
                damId = selectedDamId,
                photoUri = photoUri,
                notes = notes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("save_bird_button"),
      ) {
        Text("Save Bird")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdSelectorDropdown(
  label: String,
  selectedLabel: String,
  options: List<Pair<Long?, String>>,
  onSelect: (Long?) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = !expanded },
  ) {
    OutlinedTextField(
      value = selectedLabel,
      onValueChange = {},
      readOnly = true,
      label = { Text(label) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier = Modifier
        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        .fillMaxWidth(),
    )
    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      options.forEach { (id, text) ->
        DropdownMenuItem(
          text = { Text(text) },
          onClick = {
            onSelect(id)
            expanded = false
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoopEditorDialog(
  existingCoop: CoopEntity?,
  onDismiss: () -> Unit,
  onSave: (CoopEntity) -> Unit,
) {
  var name by remember { mutableStateOf(existingCoop?.name ?: "") }
  var coopType by remember { mutableStateOf(existingCoop?.coopType ?: CoopType.BREEDING_PEN.name) }
  var capacityText by remember { mutableStateOf((existingCoop?.capacity ?: 4).toString()) }
  var needsCleaning by remember { mutableStateOf(existingCoop?.needsCleaning ?: false) }
  var notes by remember { mutableStateOf(existingCoop?.notes ?: "") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existingCoop == null) "Add Coop or Yard" else "Edit Coop") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it; errorMsg = null },
          label = { Text("Coop / Pen Name *") },
          placeholder = { Text("Breeding Pen A1") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("coop_name_input"),
        )

        Text("Pen Type", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          CoopType.entries.forEach { type ->
            FilterChip(
              selected = coopType == type.name,
              onClick = { coopType = type.name },
              label = { Text(type.label) },
            )
          }
        }

        OutlinedTextField(
          value = capacityText,
          onValueChange = { capacityText = it.filter { ch -> ch.isDigit() } },
          label = { Text("Bird Capacity") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Flag as Needs Cleaning", style = MaterialTheme.typography.bodyLarge)
          Switch(checked = needsCleaning, onCheckedChange = { needsCleaning = it })
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes") },
          minLines = 2,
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
          if (name.isBlank()) {
            errorMsg = "Coop name is required."
          } else {
            onSave(
              (existingCoop ?: CoopEntity(name = name.trim())).copy(
                name = name.trim(),
                coopType = coopType,
                capacity = (capacityText.toIntOrNull() ?: 4).coerceAtLeast(1),
                needsCleaning = needsCleaning,
                notes = notes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("save_coop_button"),
      ) {
        Text("Save Coop")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreedingEditorDialog(
  existingRecord: BreedingRecordEntity?,
  birds: List<BirdEntity>,
  coops: List<CoopEntity>,
  onDismiss: () -> Unit,
  onSave: (BreedingRecordEntity) -> Unit,
) {
  var pairCode by remember { mutableStateOf(existingRecord?.pairCode ?: "") }
  var sireId by remember { mutableStateOf(existingRecord?.sireId) }
  var damId by remember { mutableStateOf(existingRecord?.damId) }
  var coopId by remember { mutableStateOf(existingRecord?.coopId) }
  var status by remember { mutableStateOf(existingRecord?.status ?: BreedingStatus.INCUBATING.name) }
  var eggsSet by remember { mutableStateOf((existingRecord?.eggsSet ?: 0).toString()) }
  var fertileEggs by remember { mutableStateOf((existingRecord?.fertileEggs ?: 0).toString()) }
  var chicksHatched by remember { mutableStateOf((existingRecord?.chicksHatched ?: 0).toString()) }
  var start21DayTimer by remember { mutableStateOf(existingRecord?.expectedHatchMillis != null || existingRecord == null) }
  var notes by remember { mutableStateOf(existingRecord?.notes ?: "") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val sires = remember(birds) { birds.filter { it.sex == BirdSex.MALE.name } }
  val dams = remember(birds) { birds.filter { it.sex == BirdSex.FEMALE.name } }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existingRecord == null) "New Breeding Clutch" else "Edit Clutch") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 440.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = pairCode,
          onValueChange = { pairCode = it; errorMsg = null },
          label = { Text("Pair / Clutch Code *") },
          placeholder = { Text("CL-2026-01") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("breeding_code_input"),
        )

        IdSelectorDropdown(
          label = "Sire (Broodcock)",
          selectedLabel = sires.firstOrNull { it.id == sireId }
            ?.let { "${it.bandNumber} • ${it.name}" } ?: "Select Sire",
          options = listOf(null to "Unassigned") + sires.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { sireId = it },
        )

        IdSelectorDropdown(
          label = "Dam (Broodhen)",
          selectedLabel = dams.firstOrNull { it.id == damId }
            ?.let { "${it.bandNumber} • ${it.name}" } ?: "Select Dam",
          options = listOf(null to "Unassigned") + dams.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { damId = it },
        )

        IdSelectorDropdown(
          label = "Breeding Pen",
          selectedLabel = coops.firstOrNull { it.id == coopId }?.name ?: "Unassigned",
          options = listOf(null to "Unassigned") + coops.map { it.id to it.name },
          onSelect = { coopId = it },
        )

        Text("Status", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          BreedingStatus.entries.forEach { st ->
            FilterChip(
              selected = status == st.name,
              onClick = { status = st.name },
              label = { Text(st.label) },
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = eggsSet,
            onValueChange = { eggsSet = it.filter { c -> c.isDigit() } },
            label = { Text("Eggs Set") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = fertileEggs,
            onValueChange = { fertileEggs = it.filter { c -> c.isDigit() } },
            label = { Text("Fertile") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = chicksHatched,
            onValueChange = { chicksHatched = it.filter { c -> c.isDigit() } },
            label = { Text("Hatched") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("21-Day Hatch Countdown", style = MaterialTheme.typography.bodyLarge)
          Switch(checked = start21DayTimer, onCheckedChange = { start21DayTimer = it })
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes") },
          minLines = 2,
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
          if (pairCode.isBlank()) {
            errorMsg = "Pair / Clutch Code is required."
          } else {
            val now = System.currentTimeMillis()
            val expectedHatch = if (start21DayTimer) {
              existingRecord?.expectedHatchMillis ?: (now + TimeUnit.DAYS.toMillis(21))
            } else null
            onSave(
              (existingRecord ?: BreedingRecordEntity(pairCode = pairCode.trim())).copy(
                pairCode = pairCode.trim(),
                sireId = sireId,
                damId = damId,
                coopId = coopId,
                expectedHatchMillis = expectedHatch,
                eggsSet = eggsSet.toIntOrNull() ?: 0,
                fertileEggs = fertileEggs.toIntOrNull() ?: 0,
                chicksHatched = chicksHatched.toIntOrNull() ?: 0,
                status = status,
                notes = notes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("save_breeding_button"),
      ) {
        Text("Save Clutch")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HealthLogEditorDialog(
  preselectedBirdId: Long?,
  birds: List<BirdEntity>,
  coops: List<CoopEntity>,
  onDismiss: () -> Unit,
  onSave: (HealthLogEntity) -> Unit,
) {
  var birdId by remember { mutableStateOf(preselectedBirdId) }
  var coopId by remember { mutableStateOf<Long?>(null) }
  var logType by remember { mutableStateOf(HealthLogType.VACCINATION.name) }
  var title by remember { mutableStateOf("") }
  var dosage by remember { mutableStateOf("") }
  var weightText by remember { mutableStateOf("") }
  var nextDueDays by remember { mutableIntStateOf(14) }
  var notes by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val presets = listOf("Newcastle B1", "Fowl Pox", "Deworming", "B-Complex", "Fly Pen Keep", "Weight Check")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Log Care or Conditioning") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 440.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Log Type", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          HealthLogType.entries.forEach { t ->
            FilterChip(
              selected = logType == t.name,
              onClick = { logType = t.name },
              label = { Text(t.label) },
            )
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = { title = it; errorMsg = null },
          label = { Text("Care Title *") },
          placeholder = { Text("Newcastle B1 Booster") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("health_title_input"),
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          presets.forEach { preset ->
            FilterChip(
              selected = title == preset,
              onClick = { title = preset; errorMsg = null },
              label = { Text(preset) },
            )
          }
        }

        IdSelectorDropdown(
          label = "Bird (Optional)",
          selectedLabel = birds.firstOrNull { it.id == birdId }
            ?.let { "${it.bandNumber} • ${it.name}" } ?: "Flock-wide / None",
          options = listOf(null to "Flock-wide / None") +
            birds.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { birdId = it },
        )

        IdSelectorDropdown(
          label = "Coop (Optional)",
          selectedLabel = coops.firstOrNull { it.id == coopId }?.name ?: "None",
          options = listOf(null to "None") + coops.map { it.id to it.name },
          onSelect = { coopId = it },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = dosage,
            onValueChange = { dosage = it },
            label = { Text("Dose / Duration") },
            placeholder = { Text("1 drop / 20 min") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it.filter { c -> c.isDigit() } },
            label = { Text("Weight (g)") },
            placeholder = { Text("2150") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
        }

        Text("Next Reminder", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(0 to "None", 7 to "+7 Days", 14 to "+14 Days", 30 to "+30 Days").forEach { (days, lbl) ->
            FilterChip(
              selected = nextDueDays == days,
              onClick = { nextDueDays = days },
              label = { Text(lbl) },
            )
          }
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes") },
          minLines = 2,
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
          if (title.isBlank()) {
            errorMsg = "Care title is required."
          } else {
            val now = System.currentTimeMillis()
            val nextDue = if (nextDueDays > 0) now + TimeUnit.DAYS.toMillis(nextDueDays.toLong()) else null
            onSave(
              HealthLogEntity(
                birdId = birdId,
                coopId = coopId,
                logType = logType,
                title = title.trim(),
                dosageOrDuration = dosage.trim(),
                weightGrams = weightText.toIntOrNull(),
                dateMillis = now,
                nextDueMillis = nextDue,
                notes = notes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("save_health_button"),
      ) {
        Text("Save Log")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorDialog(
  birds: List<BirdEntity>,
  onDismiss: () -> Unit,
  onSave: (TransactionEntity) -> Unit,
) {
  var type by remember { mutableStateOf(TransactionType.EXPENSE.name) }
  var category by remember { mutableStateOf(TransactionCategory.FEED.name) }
  var title by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("") }
  var birdId by remember { mutableStateOf<Long?>(null) }
  var notes by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Log Ledger Entry") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 420.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TransactionType.entries.forEach { t ->
            FilterChip(
              selected = type == t.name,
              onClick = {
                type = t.name
                category = if (t == TransactionType.INCOME) {
                  TransactionCategory.BIRD_SALE.name
                } else {
                  TransactionCategory.FEED.name
                }
              },
              label = { Text(t.label) },
            )
          }
        }

        Text("Category", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          TransactionCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat.name,
              onClick = { category = cat.name },
              label = { Text(cat.label) },
            )
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = { title = it; errorMsg = null },
          label = { Text("Description *") },
          placeholder = { Text("50kg Conditioning Mix") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_title_input"),
        )

        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text("Amount ($)*") },
          placeholder = { Text("45.00") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_amount_input"),
        )

        IdSelectorDropdown(
          label = "Linked Bird (Optional)",
          selectedLabel = birds.firstOrNull { it.id == birdId }
            ?.let { "${it.bandNumber} • ${it.name}" } ?: "None",
          options = listOf(null to "None") + birds.map { it.id to "${it.bandNumber} • ${it.name}" },
          onSelect = { birdId = it },
        )

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes") },
          minLines = 2,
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
          val parsed = amountText.toDoubleOrNull()
          if (title.isBlank() || parsed == null || parsed <= 0.0) {
            errorMsg = "Enter a valid description and positive amount."
          } else {
            onSave(
              TransactionEntity(
                type = type,
                category = category,
                amountCents = (parsed * 100.0).roundToLong(),
                title = title.trim(),
                birdId = birdId,
                notes = notes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("save_tx_button"),
      ) {
        Text("Save Entry")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
