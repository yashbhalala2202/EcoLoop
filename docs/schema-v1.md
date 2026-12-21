# EcoLoop Database Schema v1

The schema is managed by Flyway. `backend/src/main/resources/db/migration/V1__init.sql` is the authoritative initial migration; applied migrations must not be edited later. Future schema changes belong in new, sequentially numbered migrations. V3 adds `refresh_tokens`, storing only SHA-256 token hashes with expiry and revocation timestamps. The migration targets MySQL 8.0.16 or newer (for enforced `CHECK` constraints).

## Tables

| Table | Purpose |
| --- | --- |
| `users` | Citizen, collector, and admin accounts; the `user_role` column represents one role per account. |
| `collector_profiles` | Collector verification, service radius, vehicle, availability, and latest location. |
| `waste_reports` | Citizen-submitted reports, coordinates, classification, severity, status, and duplicate linkage. |
| `report_images` | Images associated with a report and their display order. |
| `report_status_history` | Append-only report lifecycle changes and optional acting user. |
| `tasks` | Collector offers and assignments; one row per report/collector pair supports sequential or competing offers. |
| `task_proofs` | Before/after image evidence with optional capture coordinates and time. |
| `ecopoints_ledger` | Signed point adjustments with an idempotency key to prevent duplicate awards. |
| `wallet_transactions` | Collector earnings and adjustments as a signed-independent transaction ledger; payout amounts are non-negative. |
| `payments` | External payment-provider/order status and an optional link to a wallet transaction. |
| `notifications` | User-facing messages and read timestamps. |
| `complaints` | Complaints associated with at least one report or task and optional admin assignment/resolution. |

## Design and operational notes

- IDs use auto-incrementing `BIGINT` primary keys; foreign keys are explicit and use deletion rules appropriate to audit/history data.
- Emails are unique. Roles and workflow states use `VARCHAR` plus check constraints rather than database enums, allowing future values through reviewed migrations.
- Latitude/longitude use `DECIMAL(10,7)` with range checks. `idx_waste_reports_location` supports bounded map searches; it is not a geospatial index.
- Report status, reporter, collector task, and common chronological lookups have supporting indexes.
- Ledger idempotency keys and provider references prevent duplicate financial/reward records.
- `created_at` and `updated_at` have database defaults. Services must update `updated_at` when modifying a row.
- Do not store plaintext passwords, payment secrets, full bank details, or provider signatures in these tables.
- The V1 migration has been tested on a fresh H2 database in MySQL compatibility mode. Run it against a fresh MySQL 8 instance before production use.

See [the ERD image](erd.png) and [editable Mermaid source](erd.mmd).
