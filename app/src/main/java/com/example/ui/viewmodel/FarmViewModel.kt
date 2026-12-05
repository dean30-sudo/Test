package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.dao.StockBalanceProjection
import com.example.data.local.entity.BirdEntity
import com.example.data.local.entity.BirdSex
import com.example.data.local.entity.BirdStage
import com.example.data.local.entity.BirdStatus
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.C10ActionType
import com.example.data.local.entity.C10AuditEventEntity
import com.example.data.local.entity.C10RecordEntity
import com.example.data.local.entity.C10Status
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.DEFAULT_FARM_UUID
import com.example.data.local.entity.FarmEntity
import com.example.data.local.entity.FeedingObservationEntity
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.StockItemEntity
import com.example.data.local.entity.StockLedgerEntryEntity
import com.example.data.local.entity.StockMovementType
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.repository.FarmRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FlockFilter(val label: String) {
  ALL("All"),
  MALES("Cocks & Stags"),
  FEMALES("Hens & Pullets"),
  CONDITIONING("Conditioning"),
  BROODING("Brooding"),
  QUARANTINE("Quarantine"),
}

data class FarmDashboardMetrics(
  val totalActiveBirds: Int = 0,
  val maleCount: Int = 0,
  val femaleCount: Int = 0,
  val conditioningCount: Int = 0,
  val activeIncubations: Int = 0,
  val totalCoops: Int = 0,
  val coopsNeedingCleaning: Int = 0,
  val dueCareCount: Int = 0,
  val lowStockCount: Int = 0,
  val pendingC10Count: Int = 0,
  val totalIncomeCents: Long = 0L,
  val totalExpenseCents: Long = 0L,
) {
  val netBalanceCents: Long get() = totalIncomeCents - totalExpenseCents
}

data class FarmUiState(
  val isLoading: Boolean = true,
  val activeFarmId: String = DEFAULT_FARM_UUID,
  val farms: List<FarmEntity> = emptyList(),
  val coops: List<CoopEntity> = emptyList(),
  val allBirds: List<BirdEntity> = emptyList(),
  val filteredBirds: List<BirdEntity> = emptyList(),
  val breedingRecords: List<BreedingRecordEntity> = emptyList(),
  val healthLogs: List<HealthLogEntity> = emptyList(),
  val transactions: List<TransactionEntity> = emptyList(),
  val stockItems: List<StockItemEntity> = emptyList(),
  val stockLedger: List<StockLedgerEntryEntity> = emptyList(),
  val stockBalances: Map<String, Int> = emptyMap(),
  val feedingObservations: List<FeedingObservationEntity> = emptyList(),
  val c10Records: List<C10RecordEntity> = emptyList(),
  val c10AuditEvents: List<C10AuditEventEntity> = emptyList(),
  val searchQuery: String = "",
  val flockFilter: FlockFilter = FlockFilter.ALL,
  val coopOccupancy: Map<Long, Int> = emptyMap(),
  val metrics: FarmDashboardMetrics = FarmDashboardMetrics(),
  val dueHealthLogs: List<HealthLogEntity> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class FarmViewModel(private val repository: FarmRepository) : ViewModel() {

  private val activeFarmId = MutableStateFlow(DEFAULT_FARM_UUID)
  private val searchQuery = MutableStateFlow("")
  private val flockFilter = MutableStateFlow(FlockFilter.ALL)

  private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

  init {
    viewModelScope.launch { repository.ensureDefaultFarm() }
  }

  private val farmCoreStream = activeFarmId.flatMapLatest { farmId ->
    combine(
      repository.observeCoops(farmId),
      repository.observeBirds(farmId),
      repository.observeBreedingRecords(farmId),
      repository.observeHealthLogs(farmId),
      repository.observeTransactions(farmId),
    ) { coops, birds, breeding, healthLogs, transactions ->
      CoreFarmData(farmId, coops, birds, breeding, healthLogs, transactions)
    }
  }

  private val farmOpsStream = activeFarmId.flatMapLatest { farmId ->
    combine(
      repository.observeStockItems(farmId),
      repository.observeStockLedger(farmId),
      repository.observeStockBalances(farmId),
      repository.observeFeedingObservations(farmId),
      repository.observeC10Records(farmId),
      repository.observeC10AuditEvents(farmId),
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      OpsFarmData(
        stockItems = values[0] as List<StockItemEntity>,
        stockLedger = values[1] as List<StockLedgerEntryEntity>,
        stockBalances = values[2] as List<StockBalanceProjection>,
        feedingObservations = values[3] as List<FeedingObservationEntity>,
        c10Records = values[4] as List<C10RecordEntity>,
        c10AuditEvents = values[5] as List<C10AuditEventEntity>,
      )
    }
  }

  val uiState: StateFlow<FarmUiState> =
    combine(
      repository.allFarms,
      farmCoreStream,
      farmOpsStream,
      searchQuery,
      flockFilter,
    ) { farms, core, ops, query, filter ->
      val now = System.currentTimeMillis()
      val sevenDaysFromNow = now + 7L * 24L * 60L * 60L * 1000L

      val activeBirds = core.birds.filter {
        it.status != BirdStatus.SOLD.name && it.status != BirdStatus.RETIRED.name
      }

      val occupancy = activeBirds
        .mapNotNull { it.coopId }
        .groupingBy { it }
        .eachCount()

      val dueLogs = core.healthLogs
        .filter { it.nextDueMillis != null && it.nextDueMillis <= sevenDaysFromNow }
        .sortedBy { it.nextDueMillis }

      val incomeCents = core.transactions
        .filter { it.type == TransactionType.INCOME.name }
        .sumOf { it.amountCents }
      val expenseCents = core.transactions
        .filter { it.type == TransactionType.EXPENSE.name }
        .sumOf { it.amountCents }

      val balanceMap = ops.stockBalances.associate { it.stockItemUuid to it.totalQty }
      val lowStockCount = ops.stockItems.count { item ->
        (balanceMap[item.uuid] ?: 0) <= item.reorderThresholdQty
      }
      val pendingC10Count = ops.c10Records.count {
        it.status == C10Status.PENDING_VERIFICATION.name || it.status == C10Status.VERIFIED.name
      }

      val filtered = core.birds.filter { bird ->
        val matchesFilter = when (filter) {
          FlockFilter.ALL -> true
          FlockFilter.MALES -> bird.sex == BirdSex.MALE.name &&
            bird.status != BirdStatus.SOLD.name
          FlockFilter.FEMALES -> bird.sex == BirdSex.FEMALE.name &&
            bird.status != BirdStatus.SOLD.name
          FlockFilter.CONDITIONING -> bird.status == BirdStatus.CONDITIONING.name
          FlockFilter.BROODING -> bird.status == BirdStatus.BROODING.name
          FlockFilter.QUARANTINE -> bird.status == BirdStatus.QUARANTINE.name
        }
        val q = query.trim()
        val matchesQuery = q.isEmpty() ||
          bird.name.contains(q, ignoreCase = true) ||
          bird.bandNumber.contains(q, ignoreCase = true) ||
          bird.wingBand.contains(q, ignoreCase = true) ||
          bird.bloodline.contains(q, ignoreCase = true)
        matchesFilter && matchesQuery
      }

      FarmUiState(
        isLoading = false,
        activeFarmId = core.farmId,
        farms = farms,
        coops = core.coops,
        allBirds = core.birds,
        filteredBirds = filtered,
        breedingRecords = core.breeding,
        healthLogs = core.healthLogs,
        transactions = core.transactions,
        stockItems = ops.stockItems,
        stockLedger = ops.stockLedger,
        stockBalances = balanceMap,
        feedingObservations = ops.feedingObservations,
        c10Records = ops.c10Records,
        c10AuditEvents = ops.c10AuditEvents,
        searchQuery = query,
        flockFilter = filter,
        coopOccupancy = occupancy,
        dueHealthLogs = dueLogs,
        metrics = FarmDashboardMetrics(
          totalActiveBirds = activeBirds.size,
          maleCount = activeBirds.count {
            it.sex == BirdSex.MALE.name && it.stage != BirdStage.CHICK.name
          },
          femaleCount = activeBirds.count {
            it.sex == BirdSex.FEMALE.name && it.stage != BirdStage.CHICK.name
          },
          conditioningCount = activeBirds.count { it.status == BirdStatus.CONDITIONING.name },
          activeIncubations = core.breeding.count { it.status == BreedingStatus.INCUBATING.name },
          totalCoops = core.coops.size,
          coopsNeedingCleaning = core.coops.count { it.needsCleaning },
          dueCareCount = dueLogs.size,
          lowStockCount = lowStockCount,
          pendingC10Count = pendingC10Count,
          totalIncomeCents = incomeCents,
          totalExpenseCents = expenseCents,
        ),
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FarmUiState(),
    )

  fun setSearchQuery(query: String) {
    searchQuery.value = query
  }

  fun setFlockFilter(filter: FlockFilter) {
    flockFilter.value = filter
  }

  fun selectFarm(farmUuid: String) {
    activeFarmId.value = farmUuid
  }

  fun createFarm(name: String, location: String, ownerName: String) {
    viewModelScope.launch {
      repository.createFarm(name, location, ownerName)
        .onSuccess { farm ->
          activeFarmId.value = farm.uuid
          _uiMessages.tryEmit("Switched to farm: ${farm.name}")
        }
        .onFailure { _uiMessages.tryEmit(it.message ?: "Failed to create farm.") }
    }
  }

  fun observeBird(birdId: Long): Flow<BirdEntity?> = repository.observeBird(birdId)
  fun observeOffspring(parentId: Long): Flow<List<BirdEntity>> = repository.observeOffspring(parentId)
  fun observeBirdsFromHatch(breedingRecordId: Long): Flow<List<BirdEntity>> =
    repository.observeBirdsFromHatch(breedingRecordId)
  fun observeHealthLogsForBird(birdId: Long): Flow<List<HealthLogEntity>> =
    repository.observeHealthLogsForBird(birdId)

  fun saveCoop(coop: CoopEntity) {
    viewModelScope.launch {
      repository.saveCoop(coop.copy(farmId = activeFarmId.value))
    }
  }

  fun toggleCoopCleaning(coop: CoopEntity) {
    viewModelScope.launch {
      repository.saveCoop(coop.copy(needsCleaning = !coop.needsCleaning))
    }
  }

  fun deleteCoop(coop: CoopEntity) {
    viewModelScope.launch { repository.deleteCoop(coop) }
  }

  fun saveBird(bird: BirdEntity) {
    viewModelScope.launch {
      repository.saveBird(bird.copy(farmId = activeFarmId.value))
    }
  }

  fun updateBirdStatus(bird: BirdEntity, status: BirdStatus) {
    viewModelScope.launch {
      repository.updateBirdStatusWithC10Gate(bird, status)
        .onFailure { _uiMessages.tryEmit(it.message ?: "Status update blocked by C-10 rule.") }
    }
  }

  fun deleteBird(bird: BirdEntity) {
    viewModelScope.launch { repository.deleteBird(bird) }
  }

  fun saveBreedingRecord(record: BreedingRecordEntity) {
    viewModelScope.launch {
      repository.saveBreedingRecord(record.copy(farmId = activeFarmId.value))
        .onFailure { _uiMessages.tryEmit(it.message ?: "Invalid breeding record.") }
    }
  }

  fun registerChicksFromHatch(
    breedingRecordId: Long,
    bandPrefix: String,
    bloodline: String,
    coopId: Long?,
    count: Int,
  ) {
    viewModelScope.launch {
      repository.registerChicksFromHatch(breedingRecordId, bandPrefix, bloodline, coopId, count)
        .onSuccess { ids ->
          _uiMessages.tryEmit("Registered ${ids.size} chick(s) linked to canonical clutch.")
        }
        .onFailure { _uiMessages.tryEmit(it.message ?: "Could not register chicks.") }
    }
  }

  fun deleteBreedingRecord(record: BreedingRecordEntity) {
    viewModelScope.launch { repository.deleteBreedingRecord(record) }
  }

  fun saveHealthLog(log: HealthLogEntity) {
    viewModelScope.launch {
      repository.saveHealthLog(log.copy(farmId = activeFarmId.value))
    }
  }

  fun saveTransaction(transaction: TransactionEntity) {
    viewModelScope.launch {
      repository.saveTransaction(transaction.copy(farmId = activeFarmId.value))
        .onFailure { _uiMessages.tryEmit(it.message ?: "Could not save ledger entry.") }
    }
  }

  fun reverseTransaction(transactionUuid: String, reason: String) {
    viewModelScope.launch {
      repository.reverseTransaction(transactionUuid, reason)
        .onSuccess { _uiMessages.tryEmit("Append-only ledger reversal posted.") }
        .onFailure { _uiMessages.tryEmit(it.message ?: "Reversal blocked.") }
    }
  }

  fun saveStockItem(item: StockItemEntity) {
    viewModelScope.launch {
      repository.saveStockItem(item.copy(farmId = activeFarmId.value))
        .onFailure { _uiMessages.tryEmit(it.message ?: "Could not save stock item.") }
    }
  }

  fun postStockMovement(
    stockItemUuid: String,
    movementType: StockMovementType,
    quantity: Int,
    referenceNote: String,
    evidenceUri: String?,
    recordedBy: String,
  ) {
    viewModelScope.launch {
      repository.postStockMovement(
        farmId = activeFarmId.value,
        stockItemUuid = stockItemUuid,
        movementType = movementType,
        quantity = quantity,
        referenceNote = referenceNote,
        evidenceUri = evidenceUri,
        recordedBy = recordedBy,
      )
        .onSuccess { _uiMessages.tryEmit("Integer stock ledger updated.") }
        .onFailure { _uiMessages.tryEmit(it.message ?: "Stock movement rejected.") }
    }
  }

  fun reverseStockMovement(entryUuid: String, reason: String) {
    viewModelScope.launch {
      repository.reverseStockMovement(entryUuid, reason)
        .onSuccess { _uiMessages.tryEmit("Stock movement reversal appended.") }
        .onFailure { _uiMessages.tryEmit(it.message ?: "Stock reversal blocked.") }
    }
  }

  fun recordFeedingObservation(observation: FeedingObservationEntity) {
    viewModelScope.launch {
      repository.recordFeedingObservation(observation.copy(farmId = activeFarmId.value))
        .onSuccess {
          _uiMessages.tryEmit("Feeding observation logged (stock ledger unchanged).")
        }
        .onFailure { _uiMessages.tryEmit(it.message ?: "Could not log feeding observation.") }
    }
  }

  fun submitC10Record(
    bird: BirdEntity?,
    c10Code: String,
    actionType: C10ActionType,
    requestedBy: String,
    note: String,
  ) {
    viewModelScope.launch {
      repository.submitC10Record(
        farmId = activeFarmId.value,
        bird = bird,
        c10Code = c10Code,
        actionType = actionType,
        requestedBy = requestedBy,
        note = note,
      )
        .onSuccess { _uiMessages.tryEmit("C-10 ${it.c10Code} submitted for physical verification.") }
        .onFailure { _uiMessages.tryEmit(it.message ?: "C-10 submission failed.") }
    }
  }

  fun verifyC10Record(
    recordUuid: String,
    verifierName: String,
    legBandMatched: Boolean,
    plumageVerified: Boolean,
    healthCleared: Boolean,
    physicalSealCode: String,
    evidenceUri: String?,
    note: String,
  ) {
    viewModelScope.launch {
      repository.verifyC10Record(
        recordUuid = recordUuid,
        verifierName = verifierName,
        legBandMatched = legBandMatched,
        plumageVerified = plumageVerified,
        healthCleared = healthCleared,
        physicalSealCode = physicalSealCode,
        evidenceUri = evidenceUri,
        note = note,
      )
        .onSuccess { _uiMessages.tryEmit("C-10 ${it.c10Code} verified with physical evidence.") }
        .onFailure { _uiMessages.tryEmit(it.message ?: "C-10 verification failed.") }
    }
  }

  fun approveC10Record(recordUuid: String, approverName: String, decisionNote: String) {
    viewModelScope.launch {
      repository.approveC10Record(recordUuid, approverName, decisionNote)
        .onSuccess { _uiMessages.tryEmit("C-10 ${it.c10Code} approved.") }
        .onFailure { _uiMessages.tryEmit(it.message ?: "C-10 approval blocked.") }
    }
  }

  fun rejectC10Record(recordUuid: String, actorName: String, decisionNote: String) {
    viewModelScope.launch {
      repository.rejectC10Record(recordUuid, actorName, decisionNote)
        .onSuccess { _uiMessages.tryEmit("C-10 ${it.c10Code} rejected.") }
        .onFailure { _uiMessages.tryEmit(it.message ?: "C-10 rejection failed.") }
    }
  }

  private data class CoreFarmData(
    val farmId: String,
    val coops: List<CoopEntity>,
    val birds: List<BirdEntity>,
    val breeding: List<BreedingRecordEntity>,
    val healthLogs: List<HealthLogEntity>,
    val transactions: List<TransactionEntity>,
  )

  private data class OpsFarmData(
    val stockItems: List<StockItemEntity>,
    val stockLedger: List<StockLedgerEntryEntity>,
    val stockBalances: List<StockBalanceProjection>,
    val feedingObservations: List<FeedingObservationEntity>,
    val c10Records: List<C10RecordEntity>,
    val c10AuditEvents: List<C10AuditEventEntity>,
  )

  class Factory(private val repository: FarmRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(FarmViewModel::class.java)) {
        return FarmViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
