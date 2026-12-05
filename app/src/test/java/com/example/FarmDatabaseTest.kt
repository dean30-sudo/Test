package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FarmDatabase
import com.example.data.local.entity.BirdEntity
import com.example.data.local.entity.BirdSex
import com.example.data.local.entity.BirdStage
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.DEFAULT_FARM_UUID
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.repository.FarmRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FarmDatabaseTest {

  private lateinit var context: Context
  private lateinit var db: FarmDatabase
  private lateinit var repository: FarmRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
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
  fun `save and observe coop bird lineage breeding health and ledger`() = runTest {
    val coopId = repository.saveCoop(CoopEntity(name = "Breeding Pen A1", capacity = 4))
    val sireId = repository.saveBird(
      BirdEntity(
        bandNumber = "GF-101",
        name = "Red Duke",
        bloodline = "Kelso",
        sex = BirdSex.MALE.name,
        stage = BirdStage.COCK.name,
        weightGrams = 2250,
        coopId = coopId,
      )
    )
    val damId = repository.saveBird(
      BirdEntity(
        bandNumber = "GF-102",
        name = "Gold Lady",
        bloodline = "Sweater",
        sex = BirdSex.FEMALE.name,
        stage = BirdStage.HEN.name,
        weightGrams = 1800,
        coopId = coopId,
      )
    )
    val chickId = repository.saveBird(
      BirdEntity(
        bandNumber = "GF-201",
        wingBand = "WB-01",
        name = "Duke Jr",
        bloodline = "Kelso x Sweater",
        sex = BirdSex.MALE.name,
        stage = BirdStage.STAG.name,
        sireId = sireId,
        damId = damId,
        coopId = coopId,
      )
    )

    val breedRes = repository.saveBreedingRecord(
      BreedingRecordEntity(
        pairCode = "CL-01",
        sireId = sireId,
        damId = damId,
        coopId = coopId,
        eggsSet = 10,
        fertileEggs = 9,
        chicksHatched = 8,
      )
    )
    assertTrue(breedRes.isSuccess)

    repository.saveHealthLog(
      HealthLogEntity(
        birdId = chickId,
        title = "Weight Check",
        weightGrams = 1950,
      )
    )

    val txRes = repository.saveTransaction(
      TransactionEntity(
        type = TransactionType.EXPENSE.name,
        amountCents = 4500L,
        title = "Conditioning Grain",
      )
    )
    assertTrue(txRes.isSuccess)

    val updatedChick = repository.observeBird(chickId).first()
    assertNotNull(updatedChick)
    assertEquals(1950, updatedChick?.weightGrams)

    val offspring = repository.observeOffspring(sireId).first()
    assertEquals(1, offspring.size)
    assertEquals("GF-201", offspring.first().bandNumber)

    assertEquals(1, repository.observeBreedingRecords(DEFAULT_FARM_UUID).first().size)
    assertEquals(1, repository.observeTransactions(DEFAULT_FARM_UUID).first().size)
  }

  @Test
  fun `migrations 1 to 2 to 3 to 4 preserve existing records and assign UUIDs and farmId`() {
    val dbFile = context.getDatabasePath("migration_v1_v4_test.db")
    dbFile.delete()

    val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
    sqlite.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `birds` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `bandNumber` TEXT NOT NULL,
        `name` TEXT NOT NULL,
        `bloodline` TEXT NOT NULL,
        `sex` TEXT NOT NULL,
        `stage` TEXT NOT NULL,
        `status` TEXT NOT NULL,
        `weightGrams` INTEGER NOT NULL,
        `hatchDateMillis` INTEGER NOT NULL,
        `notes` TEXT NOT NULL,
        `createdAt` INTEGER NOT NULL,
        `updatedAt` INTEGER NOT NULL
      )
      """.trimIndent()
    )
    sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_bandNumber` ON `birds` (`bandNumber`)")
    sqlite.execSQL(
      """
      INSERT INTO `birds` (bandNumber, name, bloodline, sex, stage, status, weightGrams, hatchDateMillis, notes, createdAt, updatedAt)
      VALUES ('GF-001', 'Old Timer', 'Hatch', 'MALE', 'COCK', 'ACTIVE', 2100, 1000, 'Preserved note', 1000, 1000)
      """.trimIndent()
    )
    sqlite.version = 1
    sqlite.close()

    val migratedDb = Room.databaseBuilder(context, FarmDatabase::class.java, "migration_v1_v4_test.db")
      .openHelperFactory(FrameworkSQLiteOpenHelperFactory())
      .addMigrations(
        FarmDatabase.MIGRATION_1_2,
        FarmDatabase.MIGRATION_2_3,
        FarmDatabase.MIGRATION_3_4,
      )
      .allowMainThreadQueries()
      .build()

    val cursor = migratedDb.openHelper.writableDatabase.query(
      "SELECT bandNumber, uuid, farmId, notes, combType FROM birds"
    )
    assertEquals(1, cursor.count)
    cursor.moveToFirst()
    assertEquals("GF-001", cursor.getString(0))
    assertEquals(36, cursor.getString(1).length)
    assertEquals(DEFAULT_FARM_UUID, cursor.getString(2))
    assertEquals("Preserved note", cursor.getString(3))
    assertEquals("Pea Comb", cursor.getString(4))
    cursor.close()

    val farmCursor = migratedDb.openHelper.writableDatabase.query("SELECT uuid, name FROM farms")
    assertEquals(1, farmCursor.count)
    farmCursor.moveToFirst()
    assertEquals(DEFAULT_FARM_UUID, farmCursor.getString(0))
    farmCursor.close()

    migratedDb.close()
    dbFile.delete()
  }

  @Test
  fun `migration 3 to 4 preserves coops birds breeding health and transactions`() {
    val dbFile = context.getDatabasePath("migration_v3_v4_test.db")
    dbFile.delete()

    val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
    sqlite.execSQL(
      """
      CREATE TABLE `coops` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `name` TEXT NOT NULL,
        `coopType` TEXT NOT NULL,
        `capacity` INTEGER NOT NULL,
        `needsCleaning` INTEGER NOT NULL,
        `notes` TEXT NOT NULL,
        `createdAt` INTEGER NOT NULL
      )
      """.trimIndent()
    )
    sqlite.execSQL(
      "INSERT INTO `coops` VALUES (1, 'Pen A', 'BREEDING_PEN', 4, 0, 'Main pen', 1000)"
    )
    sqlite.execSQL(
      """
      CREATE TABLE `birds` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `bandNumber` TEXT NOT NULL,
        `wingBand` TEXT NOT NULL,
        `name` TEXT NOT NULL,
        `bloodline` TEXT NOT NULL,
        `sex` TEXT NOT NULL,
        `stage` TEXT NOT NULL,
        `status` TEXT NOT NULL,
        `plumageColor` TEXT NOT NULL,
        `combType` TEXT NOT NULL,
        `weightGrams` INTEGER NOT NULL,
        `hatchDateMillis` INTEGER NOT NULL,
        `coopId` INTEGER,
        `sireId` INTEGER,
        `damId` INTEGER,
        `photoUri` TEXT,
        `notes` TEXT NOT NULL,
        `createdAt` INTEGER NOT NULL,
        `updatedAt` INTEGER NOT NULL,
        FOREIGN KEY(`coopId`) REFERENCES `coops`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
      )
      """.trimIndent()
    )
    sqlite.execSQL("CREATE INDEX `index_birds_bandNumber` ON `birds` (`bandNumber`)")
    sqlite.execSQL("CREATE INDEX `index_birds_wingBand` ON `birds` (`wingBand`)")
    sqlite.execSQL("CREATE INDEX `index_birds_coopId` ON `birds` (`coopId`)")
    sqlite.execSQL("CREATE INDEX `index_birds_sireId` ON `birds` (`sireId`)")
    sqlite.execSQL("CREATE INDEX `index_birds_damId` ON `birds` (`damId`)")
    sqlite.execSQL(
      "INSERT INTO `birds` VALUES (10, 'GF-10', 'WB-10', 'King Kelso', 'Kelso', 'MALE', 'COCK', 'ACTIVE', 'Red', 'Pea Comb', 2200, 1000, 1, NULL, NULL, NULL, 'Sire', 1000, 1000)"
    )
    sqlite.execSQL(
      """
      CREATE TABLE `breeding_records` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `pairCode` TEXT NOT NULL,
        `sireId` INTEGER,
        `damId` INTEGER,
        `coopId` INTEGER,
        `pairedDateMillis` INTEGER NOT NULL,
        `expectedHatchMillis` INTEGER,
        `eggsSet` INTEGER NOT NULL,
        `fertileEggs` INTEGER NOT NULL,
        `chicksHatched` INTEGER NOT NULL,
        `status` TEXT NOT NULL,
        `notes` TEXT NOT NULL,
        `createdAt` INTEGER NOT NULL,
        FOREIGN KEY(`sireId`) REFERENCES `birds`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
        FOREIGN KEY(`damId`) REFERENCES `birds`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
        FOREIGN KEY(`coopId`) REFERENCES `coops`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
      )
      """.trimIndent()
    )
    sqlite.execSQL("CREATE INDEX `index_breeding_records_sireId` ON `breeding_records` (`sireId`)")
    sqlite.execSQL("CREATE INDEX `index_breeding_records_damId` ON `breeding_records` (`damId`)")
    sqlite.execSQL("CREATE INDEX `index_breeding_records_coopId` ON `breeding_records` (`coopId`)")
    sqlite.execSQL(
      "INSERT INTO `breeding_records` VALUES (5, 'CL-99', 10, NULL, 1, 1000, 2000, 8, 7, 6, 'HATCHED', 'Strong hatch', 1000)"
    )
    sqlite.execSQL(
      """
      CREATE TABLE `health_logs` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `birdId` INTEGER,
        `coopId` INTEGER,
        `logType` TEXT NOT NULL,
        `title` TEXT NOT NULL,
        `dosageOrDuration` TEXT NOT NULL,
        `weightGrams` INTEGER,
        `dateMillis` INTEGER NOT NULL,
        `nextDueMillis` INTEGER,
        `notes` TEXT NOT NULL,
        `createdAt` INTEGER NOT NULL,
        FOREIGN KEY(`birdId`) REFERENCES `birds`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(`coopId`) REFERENCES `coops`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
      )
      """.trimIndent()
    )
    sqlite.execSQL("CREATE INDEX `index_health_logs_birdId` ON `health_logs` (`birdId`)")
    sqlite.execSQL("CREATE INDEX `index_health_logs_coopId` ON `health_logs` (`coopId`)")
    sqlite.execSQL("CREATE INDEX `index_health_logs_nextDueMillis` ON `health_logs` (`nextDueMillis`)")
    sqlite.execSQL(
      "INSERT INTO `health_logs` VALUES (7, 10, 1, 'VACCINATION', 'Newcastle', '1 drop', 2200, 1000, NULL, '', 1000)"
    )
    sqlite.execSQL(
      """
      CREATE TABLE `transactions` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `type` TEXT NOT NULL,
        `category` TEXT NOT NULL,
        `amountCents` INTEGER NOT NULL,
        `title` TEXT NOT NULL,
        `birdId` INTEGER,
        `dateMillis` INTEGER NOT NULL,
        `notes` TEXT NOT NULL,
        `createdAt` INTEGER NOT NULL,
        FOREIGN KEY(`birdId`) REFERENCES `birds`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
      )
      """.trimIndent()
    )
    sqlite.execSQL("CREATE INDEX `index_transactions_birdId` ON `transactions` (`birdId`)")
    sqlite.execSQL("CREATE INDEX `index_transactions_dateMillis` ON `transactions` (`dateMillis`)")
    sqlite.execSQL(
      "INSERT INTO `transactions` VALUES (3, 'EXPENSE', 'FEED', 3500, 'Starter Feed', NULL, 1000, '', 1000)"
    )
    sqlite.version = 3
    sqlite.close()

    val migratedDb = Room.databaseBuilder(context, FarmDatabase::class.java, "migration_v3_v4_test.db")
      .openHelperFactory(FrameworkSQLiteOpenHelperFactory())
      .addMigrations(FarmDatabase.MIGRATION_3_4)
      .allowMainThreadQueries()
      .build()

    val writable = migratedDb.openHelper.writableDatabase
    writable.query("SELECT id, coopId, uuid, farmId FROM birds WHERE id = 10").use { c ->
      assertEquals(1, c.count)
      c.moveToFirst()
      assertEquals(1L, c.getLong(1))
      assertEquals(36, c.getString(2).length)
      assertEquals(DEFAULT_FARM_UUID, c.getString(3))
    }
    writable.query("SELECT pairCode, uuid FROM breeding_records WHERE id = 5").use { c ->
      assertEquals(1, c.count)
      c.moveToFirst()
      assertEquals("CL-99", c.getString(0))
      assertEquals(36, c.getString(1).length)
    }
    writable.query("SELECT title, uuid FROM health_logs WHERE id = 7").use { c ->
      assertEquals(1, c.count)
      c.moveToFirst()
      assertEquals("Newcastle", c.getString(0))
      assertEquals(36, c.getString(1).length)
    }
    writable.query("SELECT title, amountCents FROM transactions WHERE id = 3").use { c ->
      assertEquals(1, c.count)
      c.moveToFirst()
      assertEquals("Starter Feed", c.getString(0))
      assertEquals(3500L, c.getLong(1))
    }

    migratedDb.close()
    dbFile.delete()
  }
}
