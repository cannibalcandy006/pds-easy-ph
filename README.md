# PDS Easy PH

Offline Android app (Kotlin, Jetpack Compose) for completing the CSC Personal Data Sheet.
Not affiliated with the Civil Service Commission.

## Rules
- No accounts, backend, ads or analytics. No internet permission.
- The official CSC workbook is the source of truth. No Excel mapping or PDF output until it is added.
- Never commit real personal data.

## Planned
Multiple profiles, autosave, backup import/export, official Excel and faithful PDF output.

## Status
Phase 4: ready for testing on a physical Android device (debug build only).

### Known limitations
- Not yet tested on a physical Android device.
- Excel and PDF generation are not implemented.
- Question 34 checkbox verification still blocks Excel export.
- Uninstalling erases all data. [Encrypted backup and restore](docs/BACKUP_AND_RESTORE.md) is under review
  and not yet tested on a phone.

## Testing
See [the device testing guide](docs/DEVICE_TESTING_GUIDE.md) and [test plan](docs/PHASE_4_TEST_PLAN.md).

## Build
GitHub Actions builds, tests and lints every push, and keeps a debug APK as a 30-day artifact. No release is published.
