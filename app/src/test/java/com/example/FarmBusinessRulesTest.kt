package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FarmDatabase
import com.example.data.local.entity.BirdEntity
import com.example.data.local.entity.BirdSex
import com.example.data.local.entity.BirdStage
import com.example.data.local.entity.BirdStatus
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.C10ActionType
import com.example.data.local.entity.C10Status
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.DEFAULT_FARM_UUID
import com.example.data.local.entity.FeedingObservationEntity
import com.example.data.local.entity.StockItemEntity
import com.example.data.local.entity.StockMovementType
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.repository.FarmRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FarmBusinessRulesTest {

  private lateinit var db: FarmDatabase
  private lateinit var repository: FarmRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, FarmDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = FarmRepository(
      farmDao = db.farmDao(),
      coopDao = db.coopDao(),
      birdDao = db.birdDao(),
      breedingDao = db.breedingDao(),
      healthLogDao = db.healthLogDao(),
      transactionDao = db.transactionDao(),
      stockDao = db.stockDao(),
      feedingDao = db.feedingDao(),
      c10Dao = db.c10Dao(),
    )
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `records are strictly scoped by farm UUID`() = runTest {
    repository.ensureDefaultFarm()
    val farmB = repository.createFarm("North Range Farm", "Valley", "Elena").getOrThrow()

    repository.saveBird(
      BirdEntity(
        farmId = DEFAULT_FARM_UUID,
        bandNumber = "A-01",
        name = "Primary Stag",
        bloodline = "Kelso",
      )
    )
    repository.saveBird(
      BirdEntity(
        farmId = farmB.uuid,
        bandNumber = "B-01",
        name = "North Stag",
        bloodline = "Sweater",
      )
    )

    val farmABirds = repository.observeBirds(DEFAULT_FARM_UUID).first()
    val farmBBirds = repository.observeBirds(farmB.uuid).first()

    assertEquals(1, farmABirds.size)
    assertEquals("A-01", farmABirds.first().bandNumber)
    assertEquals(1, farmBBirds.size)
    assertEquals("B-01", farmBBirds.first().bandNumber)
  }

  @Test
  fun `integer stock ledger blocks negative deductions and feeding observations never deduct stock`() = runTest {
    val item = StockItemEntity(
      farmId = DEFAULT_FARM_UUID,
      sku = "FEED-50KG",
      name = "Breeder Pellet 50kg",
      unitLabel = "bags",
      reorderThresholdQty = 2,
    )
    assertTrue(repository.saveStockItem(item).isSuccess)

    val receipt = repository.postStockMovement(
      farmId = DEFAULT_FARM_UUID,
      stockItemUuid = item.uuid,
      movementType = StockMovementType.RECEIPT,
      quantity = 10,
      referenceNote = "Supplier delivery #44",
    )
    assertTrue(receipt.isSuccess)

    // Attempt over-issue should fail
    val overIssue = repository.postStockMovement(
      farmId = DEFAULT_FARM_UUID,
      stockItemUuid = item.uuid,
      movementType = StockMovementType.ISSUE,
      quantity = 12,
      referenceNote = "Excessive issue",
    )
    assertTrue(overIssue.isFailure)

    // Record feeding observation — MUST NOT deduct stock
    val obsResult = repository.recordFeedingObservation(
      FeedingObservationEntity(
        farmId = DEFAULT_FARM_UUID,
        rationName = "Breeder Pellet 50kg",
        observedIntakeGrams = 350,
        appetiteScore = 5,
      )
    )
    assertTrue(obsResult.isSuccess)

    val balances = repository.observeStockBalances(DEFAULT_FARM_UUID).first()
    val currentQty = balances.first { it.stockItemUuid == item.uuid }.totalQty
    assertEquals(10, currentQty)

    // Append-only reversal of receipt
    val reversal = repository.reverseStockMovement(receipt.getOrThrow().uuid, "Returned damaged bags")
    assertTrue(reversal.isSuccess)
    val postReversalBalances = repository.observeStockBalances(DEFAULT_FARM_UUID).first()
    assertEquals(0, postReversalBalances.first { it.stockItemUuid == item.uuid }.totalQty)
    assertEquals(2, repository.observeStockLedger(DEFAULT_FARM_UUID).first().size)
  }

  @Test
  fun `canonical hatch relationships preserve sire dam and breedingRecordUuid`() = runTest {
    val coopId = repository.saveCoop(CoopEntity(farmId = DEFAULT_FARM_UUID, name = "Hatch Pen 1"))
    val sireId = repository.saveBird(
      BirdEntity(
        farmId = DEFAULT_FARM_UUID,
        bandNumber = "S-1",
        name = "Duke",
        bloodline = "Kelso",
        sex = BirdSex.MALE.name,
        stage = BirdStage.COCK.name,
      )
    )
    val damId = repository.saveBird(
      BirdEntity(
        farmId = DEFAULT_FARM_UUID,
        bandNumber = "D-1",
        name = "Queen",
        bloodline = "Hatch",
        sex = BirdSex.FEMALE.name,
        stage = BirdStage.HEN.name,
      )
    )

    // Invalid: female as sire should fail
    val invalidBreeding = repository.saveBreedingRecord(
      BreedingRecordEntity(
        farmId = DEFAULT_FARM_UUID,
        pairCode = "BAD-01",
        sireId = damId,
        damId = sireId,
        eggsSet = 5,
      )
    )
    assertTrue(invalidBreeding.isFailure)

    // Invalid: fertile > eggsSet should fail
    val invalidEggs = repository.saveBreedingRecord(
      BreedingRecordEntity(
        farmId = DEFAULT_FARM_UUID,
        pairCode = "BAD-02",
        sireId = sireId,
        damId = damId,
        eggsSet = 5,
        fertileEggs = 6,
      )
    )
    assertTrue(invalidEggs.isFailure)

    val record = BreedingRecordEntity(
      farmId = DEFAULT_FARM_UUID,
      pairCode = "CL-2026-07",
      sireId = sireId,
      damId = damId,
      coopId = coopId,
      eggsSet = 10,
      fertileEggs = 9,
      chicksHatched = 3,
    )
    val recordId = repository.saveBreedingRecord(record).getOrThrow()

    val chicksRes = repository.registerChicksFromHatch(
      breedingRecordId = recordId,
      bandPrefix = "CL07",
      bloodline = "Kelso x Hatch",
      coopId = coopId,
      count = 3,
    )
    assertTrue(chicksRes.isSuccess)

    val hatchedBirds = repository.observeBirdsFromHatch(recordId).first()
    assertEquals(3, hatchedBirds.size)
    hatchedBirds.forEach { chick ->
      assertEquals(sireId, chick.sireId)
      assertEquals(damId, chick.damId)
      assertEquals(recordId, chick.breedingRecordId)
      assertEquals(record.uuid, chick.breedingRecordUuid)
    }
  }

  @Test
  fun `c10 enforces physical evidence verification separation of duties and quarantine release gate`() = runTest {
    val birdId = repository.saveBird(
      BirdEntity(
        farmId = DEFAULT_FARM_UUID,
        bandNumber = "Q-10",
        name = "Quarantine Stag",
        bloodline = "Roundhead",
        status = BirdStatus.QUARANTINE.name,
      )
    )
    val bird = repository.observeBird(birdId).first()!!

    // Blocked: releasing from quarantine without approved C-10
    val blockedRelease = repository.updateBirdStatusWithC10Gate(bird, BirdStatus.ACTIVE)
    assertTrue(blockedRelease.isFailure)

    // Step 1: submit C-10
    val c10 = repository.submitC10Record(
      farmId = DEFAULT_FARM_UUID,
      bird = bird,
      c10Code = "C10-001",
      actionType = C10ActionType.QUARANTINE_RELEASE,
      requestedBy = "Handler A",
    ).getOrThrow()

    // Blocked: cannot approve before verification
    val prematureApprove = repository.approveC10Record(c10.uuid, "Manager B", "Attempt skip")
    assertTrue(prematureApprove.isFailure)

    // Blocked: cannot verify without physical evidence
    val missingEvidence = repository.verifyC10Record(
      recordUuid = c10.uuid,
      verifierName = "Inspector V",
      legBandMatched = true,
      plumageVerified = true,
      healthCleared = true,
      physicalSealCode = "",
      evidenceUri = null,
    )
    assertTrue(missingEvidence.isFailure)

    // Valid physical verification
    val verified = repository.verifyC10Record(
      recordUuid = c10.uuid,
      verifierName = "Inspector V",
      legBandMatched = true,
      plumageVerified = true,
      healthCleared = true,
      physicalSealCode = "SEAL-9001",
      evidenceUri = null,
    )
    assertTrue(verified.isSuccess)
    assertEquals(C10Status.VERIFIED.name, verified.getOrThrow().status)

    // Blocked: separation of duties prevents verifier from self-approving
    val selfApprove = repository.approveC10Record(c10.uuid, "Inspector V", "Self approve")
    assertTrue(selfApprove.isFailure)

    // Valid independent approval
    val approved = repository.approveC10Record(c10.uuid, "Director D", "Cleared")
    assertTrue(approved.isSuccess)
    assertEquals(C10Status.APPROVED.name, approved.getOrThrow().status)

    // Quarantine release now succeeds
    val allowedRelease = repository.updateBirdStatusWithC10Gate(bird, BirdStatus.ACTIVE)
    assertTrue(allowedRelease.isSuccess)
    assertEquals(BirdStatus.ACTIVE.name, repository.observeBird(birdId).first()?.status)

    // Verify append-only audit trail captured all 3 transitions
    val auditEvents = repository.observeC10AuditEvents(DEFAULT_FARM_UUID).first()
    assertEquals(3, auditEvents.size)
  }

  @Test
  fun `append-only financial ledger posts compensating reversal without deleting history`() = runTest {
    val tx = TransactionEntity(
      farmId = DEFAULT_FARM_UUID,
      type = TransactionType.EXPENSE.name,
      amountCents = 12000L,
      title = "Coop Lumber",
    )
    repository.saveTransaction(tx).getOrThrow()

    val reversal = repository.reverseTransaction(tx.uuid, "Duplicate invoice")
    assertTrue(reversal.isSuccess)

    // Cannot reverse the same entry twice
    val doubleReverse = repository.reverseTransaction(tx.uuid, "Duplicate")
    assertTrue(doubleReverse.isFailure)

    val allTx = repository.observeTransactions(DEFAULT_FARM_UUID).first()
    assertEquals(2, allTx.size)
    val netExpense = allTx.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amountCents }
    val netIncome = allTx.filter { it.type == TransactionType.INCOME.name }.sumOf { it.amountCents }
    assertEquals(0L, netIncome - netExpense)
  }
}
