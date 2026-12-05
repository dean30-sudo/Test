package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BirdRowCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.viewmodel.FarmUiState
import com.example.ui.viewmodel.FlockFilter

@Composable
fun FlockScreen(
  uiState: FarmUiState,
  onSearchChange: (String) -> Unit,
  onFilterChange: (FlockFilter) -> Unit,
  onBirdClick: (Long) -> Unit,
  onAddBird: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val coopNameMap = uiState.coops.associate { it.id to it.name }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
    ) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchChange,
          placeholder = { Text("Search band, name, or bloodline...") },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("flock_search_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(FlockFilter.entries) { filter ->
            FilterChip(
              selected = uiState.flockFilter == filter,
              onClick = { onFilterChange(filter) },
              label = { Text(filter.label) },
              modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
            )
          }
        }
      }

      if (uiState.filteredBirds.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        ) {
          EmptyStateCard(
            title = if (uiState.allBirds.isEmpty()) {
              stringResource(R.string.empty_flock_title)
            } else {
              "No Matching Birds"
            },
            subtitle = if (uiState.allBirds.isEmpty()) {
              stringResource(R.string.empty_flock_subtitle)
            } else {
              "Try clearing your search or selecting a different flock status filter."
            },
            actionLabel = "Register Bird",
            onAction = onAddBird,
            illustrationRes = R.drawable.img_empty_flock,
            illustrationContentDescription = stringResource(R.string.cd_empty_flock),
            actionTag = "empty_register_bird_button",
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(uiState.filteredBirds, key = { it.id }) { bird ->
            BirdRowCard(
              bird = bird,
              coopName = bird.coopId?.let { coopNameMap[it] },
              onClick = { onBirdClick(bird.id) },
            )
          }
        }
      }
    }
  }
}
