package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.FarmDatabase
import com.example.data.repository.FarmRepository
import com.example.ui.FowlFarmApp
import com.example.ui.theme.FowlFarmTheme
import com.example.ui.viewmodel.FarmViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = FarmDatabase.getInstance(applicationContext)
    val repository = FarmRepository(
      farmDao = database.farmDao(),
      coopDao = database.coopDao(),
      birdDao = database.birdDao(),
      breedingDao = database.breedingDao(),
      healthLogDao = database.healthLogDao(),
      transactionDao = database.transactionDao(),
      stockDao = database.stockDao(),
      feedingDao = database.feedingDao(),
      c10Dao = database.c10Dao(),
    )

    setContent {
      FowlFarmTheme {
        val viewModel: FarmViewModel = viewModel(
          factory = FarmViewModel.Factory(repository)
        )
        FowlFarmApp(viewModel = viewModel)
      }
    }
  }
}
