package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.BirdDao
import com.example.data.local.dao.BreedingDao
import com.example.data.local.dao.C10Dao
import com.example.data.local.dao.CoopDao
import com.example.data.local.dao.FarmDao
import com.example.data.local.dao.FeedingDao
import com.example.data.local.dao.HealthLogDao
import com.example.data.local.dao.StockDao
import com.example.data.local.dao.TransactionDao
import com.example.data.local.entity.BirdEntity
import com.example.data.local.entity.BreedingRecordEntity
import com.example.data.local.entity.C10AuditEventEntity
import com.example.data.local.entity.C10RecordEntity
import com.example.data.local.entity.CoopEntity
import com.example.data.local.entity.DEFAULT_FARM_UUID
import com.example.data.local.entity.FarmEntity
import com.example.data.local.entity.FeedingObservationEntity
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.StockItemEntity
import com.example.data.local.entity.StockLedgerEntryEntity
import com.example.data.local.entity.TransactionEntity

@Database(
  entities = [
    FarmEntity::class,
    CoopEntity::class,
    BirdEntity::class,
    BreedingRecordEntity::class,
    HealthLogEntity::class,
    TransactionEntity::class,
    StockItemEntity::class,
    StockLedgerEntryEntity::class,
    FeedingObservationEntity::class,
    C10RecordEntity::class,
    C10AuditEventEntity::class,
  ],
  version = 4,
  exportSchema = false,
)
abstract class FarmDatabase : RoomDatabase() {
  abstract fun farmDao(): FarmDao
  abstract fun coopDao(): CoopDao
  abstract fun birdDao(): BirdDao
  abstract fun breedingDao(): BreedingDao
  abstract fun healthLogDao(): HealthLogDao
  abstract fun transactionDao(): TransactionDao
  abstract fun stockDao(): StockDao
  abstract fun feedingDao(): FeedingDao
  abstract fun c10Dao(): C10Dao

  companion object {
    const val DATABASE_NAME = "gamefowl_farm_v3.db"

    private const val SQLITE_UUID_EXPR =
      "lower(hex(randomblob(4))) || '-' || lower(hex(randomblob(2))) || '-4' || " +
        "substr(lower(hex(randomblob(2))),2) || '-' || " +
        "substr('89ab', abs(random()) % 4 + 1, 1) || substr(lower(hex(randomblob(2))),2) || '-' || " +
        "lower(hex(randomblob(6)))"

    /**
     * v1 -> v2: Adds coops management, plumage/comb/coop columns on birds,
     * and the health_logs table for vaccinations and conditioning keeps.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `coops` (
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
        db.execSQL("ALTER TABLE `birds` ADD COLUMN `plumageColor` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `birds` ADD COLUMN `combType` TEXT NOT NULL DEFAULT 'Pea Comb'")
        db.execSQL("ALTER TABLE `birds` ADD COLUMN `coopId` INTEGER")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_coopId` ON `birds` (`coopId`)")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `health_logs` (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_health_logs_birdId` ON `health_logs` (`birdId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_health_logs_coopId` ON `health_logs` (`coopId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_health_logs_nextDueMillis` ON `health_logs` (`nextDueMillis`)")
      }
    }

    /**
     * v2 -> v3: Rebuilds birds table to add pedigree lineage (sireId, damId, wingBand, photoUri)
     * and the coopId foreign key constraint, plus creates breeding_records and transactions tables.
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `birds_new` (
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
        db.execSQL(
          """
          INSERT INTO `birds_new` (
            `id`, `bandNumber`, `wingBand`, `name`, `bloodline`, `sex`, `stage`, `status`,
            `plumageColor`, `combType`, `weightGrams`, `hatchDateMillis`, `coopId`,
            `sireId`, `damId`, `photoUri`, `notes`, `createdAt`, `updatedAt`
          )
          SELECT
            `id`, `bandNumber`, '', `name`, `bloodline`, `sex`, `stage`, `status`,
            `plumageColor`, `combType`, `weightGrams`, `hatchDateMillis`,
            CASE WHEN `coopId` IS NOT NULL AND EXISTS (SELECT 1 FROM `coops` WHERE `coops`.`id` = `birds`.`coopId`)
              THEN `coopId` ELSE NULL END,
            NULL, NULL, NULL, `notes`, `createdAt`, `updatedAt`
          FROM `birds`
          """.trimIndent()
        )
        db.execSQL("DROP TABLE `birds`")
        db.execSQL("ALTER TABLE `birds_new` RENAME TO `birds`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_bandNumber` ON `birds` (`bandNumber`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_wingBand` ON `birds` (`wingBand`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_coopId` ON `birds` (`coopId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_sireId` ON `birds` (`sireId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_damId` ON `birds` (`damId`)")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `breeding_records` (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_breeding_records_sireId` ON `breeding_records` (`sireId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_breeding_records_damId` ON `breeding_records` (`damId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_breeding_records_coopId` ON `breeding_records` (`coopId`)")

        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `transactions` (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_birdId` ON `transactions` (`birdId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_dateMillis` ON `transactions` (`dateMillis`)")
      }
    }

    /**
     * v3 -> v4: Non-destructive upgrade introducing farms (UUID), farmId scoping,
     * UUID identifiers across existing tables, canonical hatch relationship on birds,
     * integer-based stock_items & append-only stock_ledger_entries, append-only
     * feeding_observations, and C-10 approval/verification/physical evidence tables.
     */
    val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        val now = System.currentTimeMillis()
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `farms` (
            `uuid` TEXT NOT NULL,
            `name` TEXT NOT NULL,
            `location` TEXT NOT NULL,
            `ownerName` TEXT NOT NULL,
            `createdAt` INTEGER NOT NULL,
            PRIMARY KEY(`uuid`)
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          INSERT OR IGNORE INTO `farms` (`uuid`, `name`, `location`, `ownerName`, `createdAt`)
          VALUES ('$DEFAULT_FARM_UUID', 'Primary Heritage Farm', '', '', $now)
          """.trimIndent()
        )

        // coops: add uuid + farmId
        db.execSQL("ALTER TABLE `coops` ADD COLUMN `uuid` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `coops` ADD COLUMN `farmId` TEXT NOT NULL DEFAULT '$DEFAULT_FARM_UUID'")
        db.execSQL("UPDATE `coops` SET `uuid` = $SQLITE_UUID_EXPR WHERE `uuid` = ''")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_coops_uuid` ON `coops` (`uuid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_coops_farmId` ON `coops` (`farmId`)")

        // breeding_records: add uuid + farmId
        db.execSQL("ALTER TABLE `breeding_records` ADD COLUMN `uuid` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `breeding_records` ADD COLUMN `farmId` TEXT NOT NULL DEFAULT '$DEFAULT_FARM_UUID'")
        db.execSQL("UPDATE `breeding_records` SET `uuid` = $SQLITE_UUID_EXPR WHERE `uuid` = ''")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_breeding_records_uuid` ON `breeding_records` (`uuid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_breeding_records_farmId` ON `breeding_records` (`farmId`)")

        // birds: rebuild safely to add uuid, farmId, breedingRecordId FK, breedingRecordUuid
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `birds_v4` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `uuid` TEXT NOT NULL,
            `farmId` TEXT NOT NULL,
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
            `breedingRecordId` INTEGER,
            `breedingRecordUuid` TEXT,
            `photoUri` TEXT,
            `notes` TEXT NOT NULL,
            `createdAt` INTEGER NOT NULL,
            `updatedAt` INTEGER NOT NULL,
            FOREIGN KEY(`coopId`) REFERENCES `coops`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
            FOREIGN KEY(`breedingRecordId`) REFERENCES `breeding_records`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          INSERT INTO `birds_v4` (
            `id`, `uuid`, `farmId`, `bandNumber`, `wingBand`, `name`, `bloodline`,
            `sex`, `stage`, `status`, `plumageColor`, `combType`, `weightGrams`,
            `hatchDateMillis`, `coopId`, `sireId`, `damId`, `breedingRecordId`,
            `breedingRecordUuid`, `photoUri`, `notes`, `createdAt`, `updatedAt`
          )
          SELECT
            `id`, ($SQLITE_UUID_EXPR), '$DEFAULT_FARM_UUID',
            `bandNumber`, `wingBand`, `name`, `bloodline`,
            `sex`, `stage`, `status`, `plumageColor`, `combType`, `weightGrams`,
            `hatchDateMillis`,
            CASE WHEN `coopId` IS NOT NULL AND EXISTS (SELECT 1 FROM `coops` WHERE `coops`.`id` = `birds`.`coopId`)
              THEN `coopId` ELSE NULL END,
            `sireId`, `damId`, NULL, NULL, `photoUri`, `notes`, `createdAt`, `updatedAt`
          FROM `birds`
          """.trimIndent()
        )
        db.execSQL("DROP TABLE `birds`")
        db.execSQL("ALTER TABLE `birds_v4` RENAME TO `birds`")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_birds_uuid` ON `birds` (`uuid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_farmId` ON `birds` (`farmId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_bandNumber` ON `birds` (`bandNumber`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_wingBand` ON `birds` (`wingBand`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_coopId` ON `birds` (`coopId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_sireId` ON `birds` (`sireId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_damId` ON `birds` (`damId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birds_breedingRecordId` ON `birds` (`breedingRecordId`)")

        // health_logs: add uuid + farmId
        db.execSQL("ALTER TABLE `health_logs` ADD COLUMN `uuid` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `health_logs` ADD COLUMN `farmId` TEXT NOT NULL DEFAULT '$DEFAULT_FARM_UUID'")
        db.execSQL("UPDATE `health_logs` SET `uuid` = $SQLITE_UUID_EXPR WHERE `uuid` = ''")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_health_logs_uuid` ON `health_logs` (`uuid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_health_logs_farmId` ON `health_logs` (`farmId`)")

        // transactions: add uuid + farmId + reversedTransactionUuid
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `uuid` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `farmId` TEXT NOT NULL DEFAULT '$DEFAULT_FARM_UUID'")
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `reversedTransactionUuid` TEXT")
        db.execSQL("UPDATE `transactions` SET `uuid` = $SQLITE_UUID_EXPR WHERE `uuid` = ''")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_uuid` ON `transactions` (`uuid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_farmId` ON `transactions` (`farmId`)")

        // stock_items
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `stock_items` (
            `uuid` TEXT NOT NULL,
            `farmId` TEXT NOT NULL,
            `sku` TEXT NOT NULL,
            `name` TEXT NOT NULL,
            `category` TEXT NOT NULL,
            `unitLabel` TEXT NOT NULL,
            `reorderThresholdQty` INTEGER NOT NULL,
            `createdAt` INTEGER NOT NULL,
            PRIMARY KEY(`uuid`)
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_items_farmId` ON `stock_items` (`farmId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_items_sku` ON `stock_items` (`sku`)")

        // stock_ledger_entries (append-only, integer quantityDelta)
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `stock_ledger_entries` (
            `uuid` TEXT NOT NULL,
            `farmId` TEXT NOT NULL,
            `stockItemUuid` TEXT NOT NULL,
            `movementType` TEXT NOT NULL,
            `quantityDelta` INTEGER NOT NULL,
            `referenceNote` TEXT NOT NULL,
            `evidenceUri` TEXT,
            `recordedBy` TEXT NOT NULL,
            `reversedEntryUuid` TEXT,
            `createdAt` INTEGER NOT NULL,
            PRIMARY KEY(`uuid`),
            FOREIGN KEY(`stockItemUuid`) REFERENCES `stock_items`(`uuid`) ON UPDATE NO ACTION ON DELETE CASCADE
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_ledger_entries_farmId` ON `stock_ledger_entries` (`farmId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_ledger_entries_stockItemUuid` ON `stock_ledger_entries` (`stockItemUuid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_ledger_entries_createdAt` ON `stock_ledger_entries` (`createdAt`)")

        // feeding_observations (append-only, no automatic stock deduction)
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `feeding_observations` (
            `uuid` TEXT NOT NULL,
            `farmId` TEXT NOT NULL,
            `coopId` INTEGER,
            `birdId` INTEGER,
            `rationName` TEXT NOT NULL,
            `observedIntakeGrams` INTEGER NOT NULL,
            `appetiteScore` INTEGER NOT NULL,
            `waterObserved` INTEGER NOT NULL,
            `notes` TEXT NOT NULL,
            `observedAt` INTEGER NOT NULL,
            PRIMARY KEY(`uuid`),
            FOREIGN KEY(`coopId`) REFERENCES `coops`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
            FOREIGN KEY(`birdId`) REFERENCES `birds`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_feeding_observations_farmId` ON `feeding_observations` (`farmId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_feeding_observations_coopId` ON `feeding_observations` (`coopId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_feeding_observations_birdId` ON `feeding_observations` (`birdId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_feeding_observations_observedAt` ON `feeding_observations` (`observedAt`)")

        // c10_records
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `c10_records` (
            `uuid` TEXT NOT NULL,
            `farmId` TEXT NOT NULL,
            `birdId` INTEGER,
            `birdUuid` TEXT,
            `c10Code` TEXT NOT NULL,
            `actionType` TEXT NOT NULL,
            `status` TEXT NOT NULL,
            `requestedBy` TEXT NOT NULL,
            `requestedAt` INTEGER NOT NULL,
            `legBandMatched` INTEGER NOT NULL,
            `plumageVerified` INTEGER NOT NULL,
            `healthCleared` INTEGER NOT NULL,
            `physicalSealCode` TEXT NOT NULL,
            `evidenceUri` TEXT,
            `verifierName` TEXT,
            `verifiedAt` INTEGER,
            `approverName` TEXT,
            `approvedAt` INTEGER,
            `decisionNote` TEXT NOT NULL,
            `createdAt` INTEGER NOT NULL,
            PRIMARY KEY(`uuid`),
            FOREIGN KEY(`birdId`) REFERENCES `birds`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_c10_records_farmId` ON `c10_records` (`farmId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_c10_records_birdId` ON `c10_records` (`birdId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_c10_records_status` ON `c10_records` (`status`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_c10_records_c10Code` ON `c10_records` (`c10Code`)")

        // c10_audit_events (append-only)
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `c10_audit_events` (
            `uuid` TEXT NOT NULL,
            `farmId` TEXT NOT NULL,
            `c10RecordUuid` TEXT NOT NULL,
            `fromStatus` TEXT NOT NULL,
            `toStatus` TEXT NOT NULL,
            `actorName` TEXT NOT NULL,
            `physicalSealCode` TEXT NOT NULL,
            `evidenceUri` TEXT,
            `note` TEXT NOT NULL,
            `createdAt` INTEGER NOT NULL,
            PRIMARY KEY(`uuid`),
            FOREIGN KEY(`c10RecordUuid`) REFERENCES `c10_records`(`uuid`) ON UPDATE NO ACTION ON DELETE CASCADE
          )
          """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_c10_audit_events_farmId` ON `c10_audit_events` (`farmId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_c10_audit_events_c10RecordUuid` ON `c10_audit_events` (`c10RecordUuid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_c10_audit_events_createdAt` ON `c10_audit_events` (`createdAt`)")
      }
    }

    @Volatile
    private var INSTANCE: FarmDatabase? = null

    fun getInstance(context: Context): FarmDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          FarmDatabase::class.java,
          DATABASE_NAME,
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
          .addCallback(object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
              super.onCreate(db)
              val now = System.currentTimeMillis()
              db.execSQL(
                """
                INSERT OR IGNORE INTO `farms` (`uuid`, `name`, `location`, `ownerName`, `createdAt`)
                VALUES ('$DEFAULT_FARM_UUID', 'Primary Heritage Farm', '', '', $now)
                """.trimIndent()
              )
            }
          })
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
