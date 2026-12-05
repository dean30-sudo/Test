# GFM Project Data

This directory contains the project context and integration requirements for bringing the GFM database architecture into the existing FowlFarm application.

## Documents

- [GFM project context](GFM_PROJECT_CONTEXT.md) — objectives, preservation rules, architecture, domain coverage, data-integrity rules, and integration workflow.
- [Verification status](GFM_VERIFICATION_STATUS.md) — what the supplied GFM v2.0.2 evidence reports as passed and what remains unverified.
- [Integration acceptance criteria](GFM_INTEGRATION_ACCEPTANCE.md) — preservation, schema mapping, migration, data-entry, testing, and release gates.

## Source provenance

The reference documents were prepared from the supplied GFM v2.0.2 repaired source archive and AI Studio handoff archive. The complete GFM source tree itself has **not** been imported into this directory yet. These documents are project context, not executable source code.

## Safety boundary

All additions are on the isolated `integration/gfm-v2.0.2-project-data` branch. The existing `main` branch and FowlFarm app source were not changed. Do not merge this branch until source import, compatibility review, migration tests, and integration acceptance are complete.
