package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.local.entity.BirdEntity
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.C10RecordEntity
import com.example.data.local.entity.CoopEntity
import com.example.ui.components.BirdEditorDialog
import com.example.ui.components.BreedingEditorDialog
import com.example.ui.components.C10ApproveDialog
import com.example.ui.components.C10SubmitDialog
import com.example.ui.components.C10VerifyDialog
import com.example.ui.components.CoopEditorDialog
import com.example.ui.components.FarmManagerDialog
import com.example.ui.components.FeedingObservationDialog
import com.example.ui.components.HealthLogEditorDialog
import com.example.ui.components.RegisterHatchedChicksDialog
import com.example.ui.components.StockItemEditorDialog
import com.example.ui.components.StockMovementDialog
import com.example.ui.components.TransactionEditorDialog
import com.example.ui.navigation.Routes
import com.example.ui.screens.BirdDetailScreen
import com.example.ui.screens.BreedingScreen
import com.example.ui.screens.CoopsHealthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FlockScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.viewmodel.FarmViewModel

private data class TopNavItem(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

private val TOP_NAV_ITEMS = listOf(
  TopNavItem(
    route = Routes.ROUTE_DASHBOARD,
    labelRes = R.string.nav_dashboard,
    selectedIcon = Icons.Filled.Dashboard,
    unselectedIcon = Icons.Outlined.Dashboard,
    tag = "nav_dashboard",
  ),
  TopNavItem(
    route = Routes.ROUTE_FLOCK,
    labelRes = R.string.nav_flock,
    selectedIcon = Icons.Filled.Pets,
    unselectedIcon = Icons.Outlined.Pets,
    tag = "nav_flock",
  ),
  TopNavItem(
    route = Routes.ROUTE_BREEDING,
    labelRes = R.string.nav_breeding,
    selectedIcon = Icons.Filled.Egg,
    unselectedIcon = Icons.Outlined.Egg,
    tag = "nav_breeding",
  ),
  TopNavItem(
    route = Routes.ROUTE_COOPS_HEALTH,
    labelRes = R.string.nav_coops_health,
    selectedIcon = Icons.Filled.MedicalServices,
    unselectedIcon = Icons.Outlined.MedicalServices,
    tag = "nav_coops_health",
  ),
  TopNavItem(
    route = Routes.ROUTE_LEDGER,
    labelRes = R.string.nav_ledger,
    selectedIcon = Icons.Filled.AccountBalanceWallet,
    unselectedIcon = Icons.Outlined.AccountBalanceWallet,
    tag = "nav_ledger",
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FowlFarmApp(viewModel: FarmViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val currentRoute = currentDestination?.route

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(viewModel) {
    viewModel.uiMessages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  var careSubTab by remember { mutableIntStateOf(0) }

  var showFarmDialog by remember { mutableStateOf(false) }

  var showBirdDialog by remember { mutableStateOf(false) }
  var editingBird by remember { mutableStateOf<BirdEntity?>(null) }

  var showCoopDialog by remember { mutableStateOf(false) }
  var editingCoop by remember { mutableStateOf<CoopEntity?>(null) }

  var showBreedingDialog by remember { mutableStateOf(false) }
  var editingBreeding by remember { mutableStateOf<BreedingRecordEntity?>(null) }
  var hatchingTarget by remember { mutableStateOf<Pair<BreedingRecordEntity, String>?>(null) }

  var showHealthDialog by remember { mutableStateOf(false) }
  var healthPreselectedBirdId by remember { mutableStateOf<Long?>(null) }

  var showFeedingDialog by remember { mutableStateOf(false) }
  var showStockItemDialog by remember { mutableStateOf(false) }
  var stockMovementItemUuid by remember { mutableStateOf<String?>(null) }
  var showStockMovementDialog by remember { mutableStateOf(false) }

  var showC10SubmitDialog by remember { mutableStateOf(false) }
  var verifyingC10 by remember { mutableStateOf<C10RecordEntity?>(null) }
  var approvingC10 by remember { mutableStateOf<C10RecordEntity?>(null) }

  var showTransactionDialog by remember { mutableStateOf(false) }

  val isTopLevel = currentRoute in TOP_NAV_ITEMS.map { it.route }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (isTopLevel && useNavigationRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          TOP_NAV_ITEMS.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
            val label = stringResource(item.labelRes)
            NavigationRailItem(
              selected = selected,
              onClick = { navigateTopLevel(item.route) },
              icon = {
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = label,
                )
              },
              label = { Text(label) },
              modifier = Modifier.testTag(item.tag),
            )
          }
        }
      }

      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          if (isTopLevel) {
            val titleText = when (currentRoute) {
              Routes.ROUTE_FLOCK -> "Flock Registry"
              Routes.ROUTE_BREEDING -> "Breeding & Hatchery"
              Routes.ROUTE_COOPS_HEALTH -> "Care, Stock & C-10"
              Routes.ROUTE_LEDGER -> "Farm Ledger"
              else -> stringResource(R.string.app_name)
            }
            val activeFarmName = uiState.farms.firstOrNull { it.uuid == uiState.activeFarmId }?.name
              ?: "Primary Farm"
            TopAppBar(
              title = {
                Text(
                  text = titleText,
                  style = MaterialTheme.typography.headlineSmall.copy(fontFamily = DisplayFontFamily),
                )
              },
              actions = {
                TextButton(
                  onClick = { showFarmDialog = true },
                  modifier = Modifier.testTag("farm_switcher_button"),
                ) {
                  Icon(Icons.Outlined.Agriculture, contentDescription = "Switch farm")
                  Text(
                    text = " ${activeFarmName.take(14)}",
                    maxLines = 1,
                  )
                }
              },
              colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
              ),
            )
          }
        },
        bottomBar = {
          if (isTopLevel && !useNavigationRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              TOP_NAV_ITEMS.forEach { item ->
                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                val label = stringResource(item.labelRes)
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopLevel(item.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = label,
                    )
                  },
                  label = { Text(label, maxLines = 1) },
                  modifier = Modifier.testTag(item.tag),
                )
              }
            }
          }
        },
        floatingActionButton = {
          when (currentRoute) {
            Routes.ROUTE_FLOCK -> FloatingActionButton(
              onClick = { editingBird = null; showBirdDialog = true },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_add_bird"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_bird))
            }
            Routes.ROUTE_BREEDING -> FloatingActionButton(
              onClick = { editingBreeding = null; showBreedingDialog = true },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_add_breeding"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_breeding))
            }
            Routes.ROUTE_COOPS_HEALTH -> FloatingActionButton(
              onClick = {
                when (careSubTab) {
                  0 -> { editingCoop = null; showCoopDialog = true }
                  1 -> { healthPreselectedBirdId = null; showHealthDialog = true }
                  2 -> showFeedingDialog = true
                  3 -> {
                    if (uiState.stockItems.isEmpty()) showStockItemDialog = true
                    else { stockMovementItemUuid = null; showStockMovementDialog = true }
                  }
                  else -> showC10SubmitDialog = true
                }
              },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_add_care"),
            ) {
              Icon(
                Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_add_health_log),
              )
            }
            Routes.ROUTE_LEDGER -> FloatingActionButton(
              onClick = { showTransactionDialog = true },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_add_transaction"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_transaction))
            }
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = Routes.ROUTE_DASHBOARD,
          modifier = Modifier.padding(innerPadding),
        ) {
          composable(Routes.ROUTE_DASHBOARD) {
            DashboardScreen(
              uiState = uiState,
              onNavigateFlock = { navigateTopLevel(Routes.ROUTE_FLOCK) },
              onNavigateBreeding = { navigateTopLevel(Routes.ROUTE_BREEDING) },
              onNavigateCare = { navigateTopLevel(Routes.ROUTE_COOPS_HEALTH) },
              onNavigateLedger = { navigateTopLevel(Routes.ROUTE_LEDGER) },
              onBirdClick = { birdId -> navController.navigate(Routes.birdDetail(birdId)) },
              onQuickAddBird = { editingBird = null; showBirdDialog = true },
              onQuickAddCoop = { editingCoop = null; showCoopDialog = true },
              onQuickAddBreeding = { editingBreeding = null; showBreedingDialog = true },
              onQuickAddHealth = { healthPreselectedBirdId = null; showHealthDialog = true },
            )
          }

          composable(Routes.ROUTE_FLOCK) {
            FlockScreen(
              uiState = uiState,
              onSearchChange = viewModel::setSearchQuery,
              onFilterChange = viewModel::setFlockFilter,
              onBirdClick = { birdId -> navController.navigate(Routes.birdDetail(birdId)) },
              onAddBird = { editingBird = null; showBirdDialog = true },
            )
          }

          composable(Routes.ROUTE_BREEDING) {
            BreedingScreen(
              uiState = uiState,
              onAddBreeding = { editingBreeding = null; showBreedingDialog = true },
              onEditBreeding = { editingBreeding = it; showBreedingDialog = true },
              onRegisterChicks = { record, bloodline -> hatchingTarget = record to bloodline },
              onDeleteBreeding = viewModel::deleteBreedingRecord,
            )
          }

          composable(Routes.ROUTE_COOPS_HEALTH) {
            CoopsHealthScreen(
              uiState = uiState,
              selectedTab = careSubTab,
              onSelectTab = { careSubTab = it },
              onAddCoop = { editingCoop = null; showCoopDialog = true },
              onEditCoop = { editingCoop = it; showCoopDialog = true },
              onToggleCoopCleaning = viewModel::toggleCoopCleaning,
              onDeleteCoop = viewModel::deleteCoop,
              onAddHealthLog = { healthPreselectedBirdId = null; showHealthDialog = true },
              onAddFeedingObservation = { showFeedingDialog = true },
              onAddStockItem = { showStockItemDialog = true },
              onPostStockMovement = { itemUuid ->
                stockMovementItemUuid = itemUuid
                showStockMovementDialog = true
              },
              onReverseStockMovement = { entryUuid ->
                viewModel.reverseStockMovement(entryUuid, "Manual stock ledger reversal")
              },
              onSubmitC10 = { showC10SubmitDialog = true },
              onVerifyC10 = { verifyingC10 = it },
              onApproveC10 = { approvingC10 = it },
            )
          }

          composable(Routes.ROUTE_LEDGER) {
            LedgerScreen(
              uiState = uiState,
              onAddTransaction = { showTransactionDialog = true },
              onReverseTransaction = { txUuid ->
                viewModel.reverseTransaction(txUuid, "Append-only ledger reversal")
              },
            )
          }

          composable(
            route = Routes.ROUTE_BIRD_DETAIL,
            arguments = listOf(navArgument("birdId") { type = NavType.LongType }),
          ) { backStackEntry ->
            val birdId = backStackEntry.arguments?.getLong("birdId") ?: 0L
            val bird by viewModel.observeBird(birdId).collectAsStateWithLifecycle(initialValue = null)
            val offspring by viewModel.observeOffspring(birdId)
              .collectAsStateWithLifecycle(initialValue = emptyList())
            val birdLogs by viewModel.observeHealthLogsForBird(birdId)
              .collectAsStateWithLifecycle(initialValue = emptyList())

            BirdDetailScreen(
              bird = bird,
              allBirds = uiState.allBirds,
              coops = uiState.coops,
              offspring = offspring,
              healthLogs = birdLogs,
              onBack = { navController.popBackStack() },
              onEditBird = { editingBird = it; showBirdDialog = true },
              onDeleteBird = {
                viewModel.deleteBird(it)
                navController.popBackStack()
              },
              onStatusChange = viewModel::updateBirdStatus,
              onAddCareLog = { id ->
                healthPreselectedBirdId = id
                showHealthDialog = true
              },
              onNavigateBird = { targetId ->
                navController.navigate(Routes.birdDetail(targetId))
              },
            )
          }
        }
      }
    }
  }

  if (showFarmDialog) {
    FarmManagerDialog(
      farms = uiState.farms,
      activeFarmId = uiState.activeFarmId,
      onSelectFarm = viewModel::selectFarm,
      onCreateFarm = viewModel::createFarm,
      onDismiss = { showFarmDialog = false },
    )
  }

  if (showBirdDialog) {
    BirdEditorDialog(
      existingBird = editingBird,
      coops = uiState.coops,
      allBirds = uiState.allBirds,
      onDismiss = { showBirdDialog = false },
      onSave = { bird ->
        viewModel.saveBird(bird)
        showBirdDialog = false
      },
    )
  }

  if (showCoopDialog) {
    CoopEditorDialog(
      existingCoop = editingCoop,
      onDismiss = { showCoopDialog = false },
      onSave = { coop ->
        viewModel.saveCoop(coop)
        showCoopDialog = false
      },
    )
  }

  if (showBreedingDialog) {
    BreedingEditorDialog(
      existingRecord = editingBreeding,
      birds = uiState.allBirds,
      coops = uiState.coops,
      onDismiss = { showBreedingDialog = false },
      onSave = { record ->
        viewModel.saveBreedingRecord(record)
        showBreedingDialog = false
      },
    )
  }

  hatchingTarget?.let { (record, bloodline) ->
    RegisterHatchedChicksDialog(
      record = record,
      defaultBloodline = bloodline,
      coops = uiState.coops,
      onDismiss = { hatchingTarget = null },
      onRegister = { recordId, prefix, line, coopId, count ->
        viewModel.registerChicksFromHatch(recordId, prefix, line, coopId, count)
        hatchingTarget = null
      },
    )
  }

  if (showHealthDialog) {
    HealthLogEditorDialog(
      preselectedBirdId = healthPreselectedBirdId,
      birds = uiState.allBirds,
      coops = uiState.coops,
      onDismiss = { showHealthDialog = false },
      onSave = { log ->
        viewModel.saveHealthLog(log)
        showHealthDialog = false
      },
    )
  }

  if (showFeedingDialog) {
    FeedingObservationDialog(
      birds = uiState.allBirds,
      coops = uiState.coops,
      onDismiss = { showFeedingDialog = false },
      onSave = { obs ->
        viewModel.recordFeedingObservation(obs)
        showFeedingDialog = false
      },
    )
  }

  if (showStockItemDialog) {
    StockItemEditorDialog(
      onDismiss = { showStockItemDialog = false },
      onSave = { item ->
        viewModel.saveStockItem(item)
        showStockItemDialog = false
      },
    )
  }

  if (showStockMovementDialog) {
    StockMovementDialog(
      stockItems = uiState.stockItems,
      preselectedItemUuid = stockMovementItemUuid,
      onDismiss = { showStockMovementDialog = false },
      onPost = { itemUuid, type, qty, note, uri, by ->
        viewModel.postStockMovement(itemUuid, type, qty, note, uri, by)
        showStockMovementDialog = false
      },
    )
  }

  if (showC10SubmitDialog) {
    C10SubmitDialog(
      birds = uiState.allBirds,
      onDismiss = { showC10SubmitDialog = false },
      onSubmit = { bird, code, actionType, requestedBy, note ->
        viewModel.submitC10Record(bird, code, actionType, requestedBy, note)
        showC10SubmitDialog = false
      },
    )
  }

  verifyingC10?.let { rec ->
    C10VerifyDialog(
      record = rec,
      onDismiss = { verifyingC10 = null },
      onVerify = { uuid, verifier, band, plumage, health, seal, uri, note ->
        viewModel.verifyC10Record(uuid, verifier, band, plumage, health, seal, uri, note)
        verifyingC10 = null
      },
    )
  }

  approvingC10?.let { rec ->
    C10ApproveDialog(
      record = rec,
      onDismiss = { approvingC10 = null },
      onApprove = { uuid, approver, note ->
        viewModel.approveC10Record(uuid, approver, note)
        approvingC10 = null
      },
      onReject = { uuid, actor, note ->
        viewModel.rejectC10Record(uuid, actor, note)
        approvingC10 = null
      },
    )
  }

  if (showTransactionDialog) {
    TransactionEditorDialog(
      birds = uiState.allBirds,
      onDismiss = { showTransactionDialog = false },
      onSave = { tx ->
        viewModel.saveTransaction(tx)
        showTransactionDialog = false
      },
    )
  }
}
