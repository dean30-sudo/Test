# Gamefowl Farm Manager (GFM) — Project Context

**Reference baseline:** GFM v2.0.2 repaired work copy  
**Prepared from:** supplied GFM v2.0.2 handoff archives and project evidence  
**Purpose:** provide durable project context for the FowlFarm integration work in this repository.

## Primary objective

Integrate the GFM database architecture and business rules into the existing FowlFarm Android application without deleting or replacing the existing FowlFarm app, UI, navigation, features, assets, or user data.

The existing FowlFarm app remains the host application. GFM is the domain/database reference and must be integrated incrementally through compatible entities, DAOs, repositories, adapters, and non-destructive migrations. Do not copy GFM screens over the existing FowlFarm screens or rebuild the app from scratch.

## Non-negotiable preservation requirements

1. Preserve the existing FowlFarm project and its identity.
2. Preserve all existing screens, navigation routes, UI styling, assets, working features, and persisted records.
3. Before any schema or source modification, create a recoverable backup or isolated working branch/copy.
4. Inventory the current FowlFarm database schema, storage technology, records, migrations, and app architecture before integration.
5. Map existing FowlFarm records to GFM concepts explicitly. Do not assume table or field equivalence.
6. Use adapters/mappers when the existing FowlFarm model differs from GFM.
7. Migrations must be non-destructive, tested against populated databases, and have a documented rollback/recovery path.
8. Do not introduce duplicate screens or duplicate business workflows.
9. Do not overwrite the FowlFarm application package or replace its existing navigation.
10. Keep the original FowlFarm baseline available for comparison.

## GFM reference architecture

The repaired GFM v2.0.2 source is a native Android Kotlin/Jetpack Compose application using Room persistence, repositories, domain policy, and feature-oriented UI.

Important source areas in the supplied GFM reference archive:

- `app/src/main/kotlin/com/dean/gamefowlmanager/data/local/GfmDatabase.kt` — Room database, migrations, database configuration.
- `.../data/local/GfmEntities.kt` — Room entities and enums.
- `.../data/local/GfmDaos.kt` — database access interfaces and queries.
- `.../data/repository/GfmRepositories.kt` — repository workflows and transactional operations.
- `.../domain/policy/GfmPolicies.kt` — domain validation and business rules.
- `.../feature/birds/`, `breeding/`, `hatch/`, `health/`, `inventory/`, `home/`, `reports/` — reference feature screens.
- `.../ui/navigation/` — reference navigation.
- `app/src/main/assets/gfm_schema_v2.sql` and `gfm_schema_v3.sql` — SQLite schema/trigger contracts.
- `app/schemas/.../2.json` and `3.json` — Room schema snapshots.

This reference source is not automatically compatible with every FowlFarm runtime. Confirm the host app's actual language, Room version, package, schema, and Gradle configuration before adapting files.

## Domain coverage

GFM reference domain includes:
- Farm and farm session context
- Bird registry, identity, status, lineage/pedigree
- Breeding and pairing
- Aggregate hatch / incubation outcomes and chick provenance
- Health and vaccination records
- Inventory and stock movement ledger
- Feeding observations
- C-07 successor-event rules
- C-10 verification/audit records
- Reports and dashboard projections

The reference handover explicitly excludes or limits:
- Per-egg CRUD
- Finance/asset/structure/map/maintenance/document modules as V1 scope
- Cloud sync, online accounts, subscriptions, and billing
- Animal-harm or fighting-performance optimization

Do not silently expand scope.

## Critical business/data integrity rules

- Feeding observations are observation-only and must not deduct inventory stock.
- Stock quantities use integer base units; do not use floating-point arithmetic for stock.
- Stock movements are ledger entries; balances are derived from movements.
- C-07 approval creates exactly one database-owned successor status event atomically; repositories must not insert a duplicate.
- Aggregate Hatch counts must respect source-lot capacity, cycle state, positive counts, and total outcome limits.
- Health/vaccination date validation must reject invalid calendar dates.
- Existing legacy data must be retained or explicitly quarantined with an approved recovery plan; never silently drop it.
- C-10 requires a real security/identity design. Distinct text names or local IDs do not prove distinct humans or independent reauthentication. Keep high-risk approval actions fail-closed until adequate authorization and physical evidence controls are approved and tested.

## Integration workflow

1. Freeze and back up the current FowlFarm baseline.
2. Inventory FowlFarm modules, package, navigation, persistence, database schema/version, data, and migration history.
3. Inventory GFM reference entities, relations, indexes, constraints, triggers, migrations, and domain rules.
4. Produce a field-by-field mapping and identify conflicts, nullability differences, enum conversions, and ownership.
5. Design a reversible integration plan. Prefer an adapter/repository boundary and staged migrations.
6. Implement in an isolated branch; do not modify the original baseline.
7. Add migration tests using populated FowlFarm databases and representative GFM records.
8. Test foreign keys, row counts, uniqueness, ledger balances, provenance, and database reopen persistence.
9. Connect existing FowlFarm screens to the integrated repositories without redesigning or replacing them.
10. Run build, unit, instrumentation, UI, and end-to-end data-entry tests. Report tests that could not execute.
11. Provide a changed-file list, migration report, test evidence, and rollback instructions.

## Provenance and evidence boundary

This document summarizes the supplied GFM v2.0.2 handoff material. It is not a claim that the GFM source has already been integrated into FowlFarm or that runtime tests have passed in this repository. The test repository's current FowlFarm source and GFM reference source must be compared directly before any implementation is accepted.

## Current repository integration status

- GFM project context: documented in this branch.
- Full GFM source import: not yet included by this documentation commit.
- FowlFarm baseline: must remain unchanged on `main`.
- Database integration: not yet implemented/verified by this documentation commit.
- Runtime migration and end-to-end tests: outstanding.
