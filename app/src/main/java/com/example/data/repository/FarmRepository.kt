package com.example.data.repository

import com.example.data.local.dao.BirdDao
import com.example.data.local.dao.BreedingDao
import com.example.data.local.dao.C10Dao
import com.example.data.local.dao.CoopDao
import com.example.data.local.dao.FarmDao
import com.example.data.local.dao.FeedingDao
import com.example.data.local.dao.HealthLogDao
import com.example.data.local.dao.StockBalanceProjection
import com.example.data.local.dao.StockDao
import com.example.data.local.dao.TransactionDao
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
import com.example.data.local.entity.TransactionCategory
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class FarmRepository(
  private val farmDao: FarmDao,
  private val coopDao: CoopDao,
  private val birdDao: BirdDao,
  private val breedingDao: BreedingDao,
  private val healthLogDao: HealthLogDao,
  private val transactionDao: TransactionDao,
  private val stockDao: StockDao,
  private val feedingDao: FeedingDao,
  private val c10Dao: C10Dao,
) {
  val allFarms: Flow<List<FarmEntity>> = farmDao.observeAllFarms()

  fun observeCoops(farmId: String): Flow<List<CoopEntity>> = coopDao.observeCoopsByFarm(farmId)
  fun observeBirds(farmId: String): Flow<List<BirdEntity>> = birdDao.observeBirdsByFarm(farmId)
  fun observeBreedingRecords(farmId: String): Flow<List<BreedingRecordEntity>> =
    breedingDao.observeBreedingRecordsByFarm(farmId)
  fun observeHealthLogs(farmId: String): Flow<List<HealthLogEntity>> =
    healthLogDao.observeHealthLogsByFarm(farmId)
  fun observeTransactions(farmId: String): Flow<List<TransactionEntity>> =
    transactionDao.observeTransactionsByFarm(farmId)
  fun observeStockItems(farmId: String): Flow<List<StockItemEntity>> =
    stockDao.observeStockItemsByFarm(farmId)
  fun observeStockLedger(farmId: String): Flow<List<StockLedgerEntryEntity>> =
    stockDao.observeLedgerEntriesByFarm(farmId)
  fun observeStockBalances(farmId: String): Flow<List<StockBalanceProjection>> =
    stockDao.observeStockBalances(farmId)
  fun observeFeedingObservations(farmId: String): Flow<List<FeedingObservationEntity>> =
    feedingDao.observeByFarm(farmId)
  fun observeC10Records(farmId: String): Flow<List<C10RecordEntity>> =
    c10Dao.observeRecordsByFarm(farmId)
  fun observeC10AuditEvents(farmId: String): Flow<List<C10AuditEventEntity>> =
    c10Dao.observeAuditEventsByFarm(farmId)

  fun observeBird(birdId: Long): Flow<BirdEntity?> = birdDao.observeBirdById(birdId)
  fun observeOffspring(parentId: Long): Flow<List<BirdEntity>> = birdDao.observeOffspring(parentId)
  fun observeBirdsFromHatch(breedingRecordId: Long): Flow<List<BirdEntity>> =
    birdDao.observeBirdsFromHatch(breedingRecordId)
  fun observeHealthLogsForBird(birdId: Long): Flow<List<HealthLogEntity>> =
    healthLogDao.observeLogsForBird(birdId)

  suspend fun ensureDefaultFarm() {
    if (farmDao.getFarmByUuid(DEFAULT_FARM_UUID) == null) {
      farmDao.insertFarm(
        FarmEntity(
          uuid = DEFAULT_FARM_UUID,
          name = "Primary Heritage Farm",
        )
      )
    }
  }

  suspend fun createFarm(name: String, location: String = "", ownerName: String = ""): Result<FarmEntity> =
    runCatching {
      require(name.isNotBlank()) { "Farm name is required." }
      val farm = FarmEntity(
        uuid = UUID.randomUUID().toString(),
        name = name.trim(),
        location = location.trim(),
        ownerName = ownerName.trim(),
      )
      farmDao.insertFarm(farm)
      farm
    }

  suspend fun saveCoop(coop: CoopEntity): Long {
    ensureDefaultFarm()
    return if (coop.id == 0L) coopDao.insertCoop(coop)
    else {
      coopDao.updateCoop(coop)
      coop.id
    }
  }

  suspend fun deleteCoop(coop: CoopEntity) = coopDao.deleteCoop(coop)

  suspend fun saveBird(bird: BirdEntity): Long {
    ensureDefaultFarm()
    val now = System.currentTimeMillis()
    return if (bird.id == 0L) {
      birdDao.insertBird(bird.copy(createdAt = now, updatedAt = now))
    } else {
      birdDao.updateBird(bird.copy(updatedAt = now))
      bird.id
    }
  }

  suspend fun updateBirdStatusWithC10Gate(
    bird: BirdEntity,
    targetStatus: BirdStatus,
  ): Result<Unit> = runCatching {
    if (bird.status == targetStatus.name) return@runCatching

    if (bird.status == BirdStatus.QUARANTINE.name && targetStatus != BirdStatus.QUARANTINE) {
      val releaseApproval = c10Dao.getLatestApprovedForBird(
        birdId = bird.id,
        actionType = C10ActionType.QUARANTINE_RELEASE.name,
      )
      require(releaseApproval != null && releaseApproval.hasPhysicalEvidence()) {
        "C-10 Quarantine Release approval with physical evidence is required before clearing quarantine."
      }
    }

    if (targetStatus == BirdStatus.SOLD) {
      val dispatchApproval = c10Dao.getLatestApprovedForBird(
        birdId = bird.id,
        actionType = C10ActionType.DISPATCH_SALE.name,
      )
      require(dispatchApproval != null && dispatchApproval.hasPhysicalEvidence()) {
        "C-10 Transfer/Sale Dispatch approval with physical evidence is required before marking bird as Sold."
      }
    }

    if (targetStatus == BirdStatus.CONDITIONING) {
      val conditioningApproval = c10Dao.getLatestApprovedForBird(
        birdId = bird.id,
        actionType = C10ActionType.CONDITIONING_CLEARANCE.name,
      )
      require(conditioningApproval != null && conditioningApproval.hasPhysicalEvidence()) {
        "C-10 Conditioning Clearance approval with physical evidence is required before entering Conditioning."
      }
    }

    birdDao.updateBird(
      bird.copy(status = targetStatus.name, updatedAt = System.currentTimeMillis())
    )
  }

  suspend fun deleteBird(bird: BirdEntity) = birdDao.deleteBird(bird)

  suspend fun saveBreedingRecord(record: BreedingRecordEntity): Result<Long> = runCatching {
    ensureDefaultFarm()
    require(record.pairCode.isNotBlank()) { "Pair / Clutch code is required." }
    require(record.eggsSet >= 0 && record.fertileEggs >= 0 && record.chicksHatched >= 0) {
      "Egg and chick counts cannot be negative."
    }
    require(record.fertileEggs <= record.eggsSet) {
      "Fertile eggs (${record.fertileEggs}) cannot exceed eggs set (${record.eggsSet})."
    }
    require(record.chicksHatched <= record.eggsSet) {
      "Chicks hatched (${record.chicksHatched}) cannot exceed eggs set (${record.eggsSet})."
    }

    if (record.sireId != null && record.damId != null) {
      require(record.sireId != record.damId) { "Sire and Dam cannot be the same bird." }
    }
    if (record.sireId != null) {
      val sire = birdDao.getBirdById(record.sireId)
      require(sire != null && sire.sex == BirdSex.MALE.name) {
        "Canonical breeding rule: Sire must be a Male bird."
      }
    }
    if (record.damId != null) {
      val dam = birdDao.getBirdById(record.damId)
      require(dam != null && dam.sex == BirdSex.FEMALE.name) {
        "Canonical breeding rule: Dam must be a Female bird."
      }
    }

    if (record.id == 0L) breedingDao.insertRecord(record)
    else {
      breedingDao.updateRecord(record)
      record.id
    }
  }

  suspend fun registerChicksFromHatch(
    breedingRecordId: Long,
    bandPrefix: String,
    bloodline: String,
    coopId: Long?,
    count: Int,
  ): Result<List<Long>> = runCatching {
    require(bandPrefix.isNotBlank()) { "Band prefix is required." }
    require(bloodline.isNotBlank()) { "Bloodline is required." }
    require(count in 1..25) { "Chick registration count must be between 1 and 25." }

    val record = breedingDao.getRecordById(breedingRecordId)
      ?: error("Canonical breeding record #$breedingRecordId not found.")

    val createdIds = mutableListOf<Long>()
    val now = System.currentTimeMillis()
    for (index in 1..count) {
      val chickId = birdDao.insertBird(
        BirdEntity(
          farmId = record.farmId,
          bandNumber = "${bandPrefix.trim()}-$index",
          name = "${bloodline.trim()} Chick #$index",
          bloodline = bloodline.trim(),
          sex = if (index % 2 == 1) BirdSex.MALE.name else BirdSex.FEMALE.name,
          stage = BirdStage.CHICK.name,
          status = BirdStatus.ACTIVE.name,
          hatchDateMillis = now,
          coopId = coopId ?: record.coopId,
          sireId = record.sireId,
          damId = record.damId,
          breedingRecordId = record.id,
          breedingRecordUuid = record.uuid,
          notes = "Hatched from canonical clutch ${record.pairCode}",
          createdAt = now,
          updatedAt = now,
        )
      )
      createdIds.add(chickId)
    }

    val updatedHatched = maxOf(record.chicksHatched, createdIds.size)
    breedingDao.updateRecord(
      record.copy(
        chicksHatched = updatedHatched.coerceAtMost(maxOf(record.eggsSet, updatedHatched)),
        status = BreedingStatus.HATCHED.name,
      )
    )
    createdIds
  }

  suspend fun deleteBreedingRecord(record: BreedingRecordEntity) = breedingDao.deleteRecord(record)

  /**
   * Append-only health/conditioning log insertion.
   */
  suspend fun saveHealthLog(log: HealthLogEntity): Long {
    ensureDefaultFarm()
    val id = healthLogDao.insertLog(log)
    if (log.birdId != null && log.weightGrams != null && log.weightGrams > 0) {
      val bird = birdDao.getBirdById(log.birdId)
      if (bird != null) {
        birdDao.updateBird(
          bird.copy(weightGrams = log.weightGrams, updatedAt = System.currentTimeMillis())
        )
      }
    }
    return id
  }

  /**
   * Append-only financial ledger insertion.
   */
  suspend fun saveTransaction(transaction: TransactionEntity): Result<Long> = runCatching {
    ensureDefaultFarm()
    require(transaction.title.isNotBlank()) { "Transaction description is required." }
    require(transaction.amountCents > 0L) { "Amount must be greater than zero." }
    transactionDao.insertTransaction(transaction)
  }

  /**
   * Append-only financial reversal (never deletes historical ledger entries).
   */
  suspend fun reverseTransaction(targetUuid: String, reason: String): Result<Long> = runCatching {
    val original = transactionDao.getTransactionByUuid(targetUuid)
      ?: error("Original ledger entry not found.")
    require(original.reversedTransactionUuid == null) {
      "Reversal entries cannot themselves be reversed."
    }
    require(transactionDao.countReversalsFor(targetUuid) == 0) {
      "This ledger entry has already been reversed."
    }
    val offsetType = if (original.type == TransactionType.INCOME.name) {
      TransactionType.EXPENSE.name
    } else {
      TransactionType.INCOME.name
    }
    transactionDao.insertTransaction(
      TransactionEntity(
        farmId = original.farmId,
        type = offsetType,
        category = TransactionCategory.REVERSAL.name,
        amountCents = original.amountCents,
        title = "REVERSAL: ${original.title}",
        birdId = original.birdId,
        notes = reason.ifBlank { "Compensating reversal for ${original.uuid}" },
        reversedTransactionUuid = original.uuid,
      )
    )
  }

  suspend fun saveStockItem(item: StockItemEntity): Result<Unit> = runCatching {
    ensureDefaultFarm()
    require(item.sku.isNotBlank() && item.name.isNotBlank()) {
      "SKU and Stock Item name are required."
    }
    require(item.reorderThresholdQty >= 0) { "Reorder threshold must be zero or greater." }
    stockDao.insertStockItem(item)
  }

  /**
   * Append-only integer stock ledger movement.
   */
  suspend fun postStockMovement(
    farmId: String,
    stockItemUuid: String,
    movementType: StockMovementType,
    quantity: Int,
    referenceNote: String,
    evidenceUri: String? = null,
    recordedBy: String = "Farm Manager",
  ): Result<StockLedgerEntryEntity> = runCatching {
    require(quantity > 0) { "Integer stock quantity must be a positive whole number." }
    val delta = if (movementType.isCredit) quantity else -quantity
    val currentQty = stockDao.getCurrentQuantitySync(stockItemUuid)
    if (delta < 0) {
      require(currentQty + delta >= 0) {
        "Insufficient stock: current quantity is $currentQty, cannot deduct $quantity."
      }
    }
    val entry = StockLedgerEntryEntity(
      farmId = farmId,
      stockItemUuid = stockItemUuid,
      movementType = movementType.name,
      quantityDelta = delta,
      referenceNote = referenceNote.trim(),
      evidenceUri = evidenceUri,
      recordedBy = recordedBy.trim().ifBlank { "Farm Manager" },
    )
    stockDao.insertLedgerEntry(entry)
    entry
  }

  suspend fun reverseStockMovement(
    targetEntryUuid: String,
    reason: String,
    recordedBy: String = "Farm Manager",
  ): Result<StockLedgerEntryEntity> = runCatching {
    val original = stockDao.getLedgerEntryByUuid(targetEntryUuid)
      ?: error("Original stock ledger entry not found.")
    require(original.reversedEntryUuid == null) { "Cannot reverse a reversal entry." }
    require(stockDao.countReversalsFor(targetEntryUuid) == 0) {
      "This stock movement has already been reversed."
    }
    val reversalDelta = -original.quantityDelta
    val currentQty = stockDao.getCurrentQuantitySync(original.stockItemUuid)
    require(currentQty + reversalDelta >= 0) {
      "Reversing this receipt would leave stock negative ($currentQty + $reversalDelta)."
    }
    val reversal = StockLedgerEntryEntity(
      farmId = original.farmId,
      stockItemUuid = original.stockItemUuid,
      movementType = StockMovementType.REVERSAL.name,
      quantityDelta = reversalDelta,
      referenceNote = reason.trim().ifBlank { "Reversal of ${original.uuid}" },
      recordedBy = recordedBy.trim().ifBlank { "Farm Manager" },
      reversedEntryUuid = original.uuid,
    )
    stockDao.insertLedgerEntry(reversal)
    reversal
  }

  /**
   * Append-only feeding observation.
   * CRITICAL BUSINESS RULE: Feeding observations NEVER automatically deduct stock quantities.
   */
  suspend fun recordFeedingObservation(observation: FeedingObservationEntity): Result<Unit> =
    runCatching {
      ensureDefaultFarm()
      require(observation.rationName.isNotBlank()) { "Ration name is required." }
      require(observation.observedIntakeGrams > 0) {
        "Observed intake (grams) must be a positive integer."
      }
      require(observation.appetiteScore in 1..5) { "Appetite score must be between 1 and 5." }
      feedingDao.insertObservation(observation)
    }

  /**
   * C-10 Step 1: Submit compliance request (PENDING_VERIFICATION).
   */
  suspend fun submitC10Record(
    farmId: String,
    bird: BirdEntity?,
    c10Code: String,
    actionType: C10ActionType,
    requestedBy: String,
    note: String = "",
  ): Result<C10RecordEntity> = runCatching {
    ensureDefaultFarm()
    require(c10Code.isNotBlank()) { "C-10 Reference Code is required." }
    require(requestedBy.isNotBlank()) { "Requester name is required." }
    val record = C10RecordEntity(
      farmId = farmId,
      birdId = bird?.id,
      birdUuid = bird?.uuid,
      c10Code = c10Code.trim(),
      actionType = actionType.name,
      status = C10Status.PENDING_VERIFICATION.name,
      requestedBy = requestedBy.trim(),
      decisionNote = note.trim(),
    )
    c10Dao.insertRecord(record)
    c10Dao.insertAuditEvent(
      C10AuditEventEntity(
        farmId = farmId,
        c10RecordUuid = record.uuid,
        fromStatus = "NEW",
        toStatus = C10Status.PENDING_VERIFICATION.name,
        actorName = requestedBy.trim(),
        note = note.trim().ifBlank { "C-10 submitted for ${actionType.label}" },
      )
    )
    record
  }

  /**
   * C-10 Step 2: Physical Verification (requires physical checklist + physical evidence).
   */
  suspend fun verifyC10Record(
    recordUuid: String,
    verifierName: String,
    legBandMatched: Boolean,
    plumageVerified: Boolean,
    healthCleared: Boolean,
    physicalSealCode: String,
    evidenceUri: String?,
    note: String = "",
  ): Result<C10RecordEntity> = runCatching {
    val existing = c10Dao.getRecordByUuid(recordUuid) ?: error("C-10 record not found.")
    require(existing.status == C10Status.PENDING_VERIFICATION.name) {
      "Only PENDING_VERIFICATION C-10 records can be verified."
    }
    require(verifierName.isNotBlank()) { "Verifier name is required." }
    require(legBandMatched && plumageVerified && healthCleared) {
      "All C-10 physical checks (Leg Band, Plumage, Health Clearance) must pass."
    }
    require(physicalSealCode.isNotBlank() || !evidenceUri.isNullOrBlank()) {
      "Physical evidence (Physical Seal Code or Photo Evidence) is mandatory for C-10 verification."
    }

    val now = System.currentTimeMillis()
    val updated = existing.copy(
      status = C10Status.VERIFIED.name,
      legBandMatched = true,
      plumageVerified = true,
      healthCleared = true,
      physicalSealCode = physicalSealCode.trim(),
      evidenceUri = evidenceUri ?: existing.evidenceUri,
      verifierName = verifierName.trim(),
      verifiedAt = now,
      decisionNote = note.trim(),
    )
    c10Dao.updateRecord(updated)
    c10Dao.insertAuditEvent(
      C10AuditEventEntity(
        farmId = existing.farmId,
        c10RecordUuid = existing.uuid,
        fromStatus = existing.status,
        toStatus = C10Status.VERIFIED.name,
        actorName = verifierName.trim(),
        physicalSealCode = physicalSealCode.trim(),
        evidenceUri = evidenceUri,
        note = note.trim().ifBlank { "Physical evidence verified" },
      )
    )
    updated
  }

  /**
   * C-10 Step 3: Final Approval (requires VERIFIED status, physical evidence, and independent approver).
   */
  suspend fun approveC10Record(
    recordUuid: String,
    approverName: String,
    decisionNote: String = "",
  ): Result<C10RecordEntity> = runCatching {
    val existing = c10Dao.getRecordByUuid(recordUuid) ?: error("C-10 record not found.")
    require(existing.status == C10Status.VERIFIED.name) {
      "C-10 approval blocked: record must be VERIFIED before approval."
    }
    require(existing.hasCompletedPhysicalChecks() && existing.hasPhysicalEvidence()) {
      "C-10 approval blocked: physical verification checks and evidence are required."
    }
    require(approverName.isNotBlank()) { "Approver name is required." }
    require(!approverName.trim().equals(existing.verifierName?.trim(), ignoreCase = true)) {
      "Separation of duties: Approver must be distinct from the Verifier (${existing.verifierName})."
    }

    val now = System.currentTimeMillis()
    val updated = existing.copy(
      status = C10Status.APPROVED.name,
      approverName = approverName.trim(),
      approvedAt = now,
      decisionNote = decisionNote.trim(),
    )
    c10Dao.updateRecord(updated)
    c10Dao.insertAuditEvent(
      C10AuditEventEntity(
        farmId = existing.farmId,
        c10RecordUuid = existing.uuid,
        fromStatus = existing.status,
        toStatus = C10Status.APPROVED.name,
        actorName = approverName.trim(),
        physicalSealCode = existing.physicalSealCode,
        evidenceUri = existing.evidenceUri,
        note = decisionNote.trim().ifBlank { "C-10 approved" },
      )
    )
    updated
  }

  suspend fun rejectC10Record(
    recordUuid: String,
    actorName: String,
    decisionNote: String,
  ): Result<C10RecordEntity> = runCatching {
    val existing = c10Dao.getRecordByUuid(recordUuid) ?: error("C-10 record not found.")
    require(
      existing.status == C10Status.PENDING_VERIFICATION.name ||
        existing.status == C10Status.VERIFIED.name
    ) {
      "Completed C-10 records are immutable."
    }
    require(actorName.isNotBlank() && decisionNote.isNotBlank()) {
      "Reviewer name and rejection reason are required."
    }
    val updated = existing.copy(
      status = C10Status.REJECTED.name,
      approverName = actorName.trim(),
      approvedAt = System.currentTimeMillis(),
      decisionNote = decisionNote.trim(),
    )
    c10Dao.updateRecord(updated)
    c10Dao.insertAuditEvent(
      C10AuditEventEntity(
        farmId = existing.farmId,
        c10RecordUuid = existing.uuid,
        fromStatus = existing.status,
        toStatus = C10Status.REJECTED.name,
        actorName = actorName.trim(),
        note = decisionNote.trim(),
      )
    )
    updated
  }
}
