# PDS Easy PH

Offline Android app (Kotlin, Jetpack Compose) for completing the CSC Personal Data Sheet.
Not affiliated with the Civil Service Commission.

## Rules
- No accounts, backend, ads or analytics. No internet permission.
- The official CSC workbook is the source of truth. No Excel mapping or PDF output until it is added.
- Never commit real personal data.

## Planned
Official Excel and faithful PDF output.

## Status
Data entry for multiple profiles with autosave works, and was tested on a Samsung Galaxy A23 4G (Build #31).
[Encrypted backup and restore](docs/BACKUP_AND_RESTORE.md) is under review and not yet tested on a phone.
Debug builds only.

### Known limitations
- Excel and PDF generation are not implemented.
- Question 34 checkbox verification still blocks Excel export.
- Uninstalling erases all data on the phone. Without a backup file it cannot be recovered.

## Testing
See [the device testing guide](docs/DEVICE_TESTING_GUIDE.md) and [test plan](docs/PHASE_4_TEST_PLAN.md).

## Build
GitHub Actions builds, tests and lints every push and pull request. Push builds keep a debug APK as a 30-day
artifact; pull request builds upload nothing. No release is published.
