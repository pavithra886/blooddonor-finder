# MySQL Database Backup, Migration & Restore Guide

Database: `blood_donor_finder` (`utf8mb4_unicode_ci`)

---

## 1. Create a Full Backup (Before Any Maintenance or Deployment)
```powershell
& "C:\xampp\mysql\bin\mysqldump.exe" -u root blood_donor_finder --result-file="database\backups\blood_donor_finder_backup_$(Get-Date -Format 'yyyyMMdd_HHmmss').sql"
```

## 2. Safe Migration Order (New or Existing DB)
1. **Fresh DB Only:** Import `database/schema.sql`, then `database/donors_table_migration.sql`, `database/emergency_geofence_migration.sql`, `database/ai_chat_migration.sql`.
2. **Existing DB Upgrades (Idempotent):**
   - `database/eligibility_donations_migration.sql` (adds `weight_kg`, screening columns on `users`, `completion_status` / `verification_status` on `donations`, and `donation_audit_logs`).
   - `database/tracking_columns_repair_migration.sql` (safely renames `equest_id` / `ecipient_id` to `request_id` / `recipient_id` if present).

Apply a migration safely:
```powershell
Get-Content "database\eligibility_donations_migration.sql" -Raw | & "C:\xampp\mysql\bin\mysql.exe" -u root blood_donor_finder
Get-Content "database\tracking_columns_repair_migration.sql" -Raw | & "C:\xampp\mysql\bin\mysql.exe" -u root blood_donor_finder
```

## 3. Restore / Rollback From Backup
```powershell
Get-Content "database\backups\blood_donor_finder_pre_step10.sql" -Raw | & "C:\xampp\mysql\bin\mysql.exe" -u root blood_donor_finder
```

> **Important:** Never run `DROP DATABASE` or `seed.sql` against a live production database with real user records.
