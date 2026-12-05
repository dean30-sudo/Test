# FowlFarm + GFM — Integration Acceptance Criteria

The purpose of this checklist is to integrate GFM persistence and domain rules into the existing FowlFarm application without replacing the app.

## Preservation gate — must pass first

- [ ] Baseline commit and source archive recorded.
- [ ] Recoverable backup created and verified.
- [ ] Existing FowlFarm package/application identity preserved unless a package change is explicitly approved.
- [ ] Existing navigation, routes, screens, assets, themes, and UI behavior inventoried.
- [ ] Existing database technology, schema, version, migrations, and representative populated records inventoried.
- [ ] No destructive reset, destructive Room fallback, table drop, or silent data rewrite.

## Schema and mapping gate

- [ ] GFM entities, primary keys, foreign keys, indexes, uniqueness constraints, enums, and triggers inventoried.
- [ ] Field-by-field FowlFarm-to-GFM mapping documented.
- [ ] ID strategy and cross-reference strategy documented.
- [ ] Nullability/default conversion and enum conversion documented.
- [ ] Existing records retained with stable identity.
- [ ] Conflicts and orphaned records detected and reported.
- [ ] Migration is repeatable where applicable and fails safely on unsupported/corrupt states.
- [ ] Rollback/recovery procedure documented and exercised on a copy.

## Functional data-entry gate

- [ ] Farm create/read/update.
- [ ] Bird registration and editing.
- [ ] Coop/pen assignment and capacity validation.
- [ ] Breeding pair and breeding record workflows.
- [ ] Aggregate hatch outcomes and chick registration/provenance.
- [ ] Health/vaccination records and date validation.
- [ ] Inventory item and stock movement workflows.
- [ ] Feeding observations do not change stock balances.
- [ ] C-07 approval creates exactly one successor event.
- [ ] C-10 sensitive approval remains fail-closed until security requirements are satisfied.
- [ ] Dashboard and reports derive from persisted data.

## Persistence and migration tests

- [ ] Fresh database creation.
- [ ] Migration from every supported FowlFarm database version.
- [ ] Migration of populated FowlFarm data.
- [ ] Foreign-key integrity before and after migration.
- [ ] Record counts and stable IDs checked.
- [ ] Close/reopen persistence test.
- [ ] Duplicate submission/idempotency tests.
- [ ] Invalid input and boundary tests.
- [ ] Stock ledger arithmetic and reversal tests.
- [ ] Backup/export and restore verification.

## UI and release gate

- [ ] Existing FowlFarm visual identity and routes preserved.
- [ ] Existing screens use the integrated repository layer.
- [ ] Loading, empty, error, and retry states tested.
- [ ] Accessibility and localization tested.
- [ ] Unit and instrumentation tests executed, not merely compiled.
- [ ] Build and APK artifact recorded with checksum.
- [ ] Test report distinguishes passed, failed, skipped, and not-run tests.
- [ ] No merge to main or release deployment without explicit owner approval.

A checked item requires evidence (test output, source reference, or reproducible procedure). Source presence alone is not proof of runtime behavior.
