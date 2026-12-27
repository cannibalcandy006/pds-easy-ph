# PDS Easy PH

Offline Android app (Kotlin, Jetpack Compose) for completing the CSC Personal Data Sheet.
Not affiliated with the Civil Service Commission.

## Rules
- No accounts, backend, ads or analytics. No internet permission.
- The official CSC workbook is the source of truth. It is not committed. The app has no Excel or PDF output yet.
- Never commit real personal data.

## Planned
Backup import/export (under review, see below), official Excel output and faithful PDF output.

## Status
On `main`: data entry for multiple profiles with autosave, tested on a Samsung Galaxy A23 4G (Build #31). Debug builds only.

Encrypted backup and restore is on branch `milestone-2b` (draft PR #2), not merged. The owner reports that Build #53
made a backup on the Galaxy A23 and restored it on a Huawei MatePad SE 10.4. The owner later reported that a restored
photo did not display; the cause is not confirmed.

### Known limitations
- Excel and PDF generation are not implemented.
- Question 34 checkbox verification still blocks Excel export.
- `main` has no backup: uninstalling erases all data.

## Testing
See [the device testing guide](docs/DEVICE_TESTING_GUIDE.md) and [test plan](docs/PHASE_4_TEST_PLAN.md).

## Build
GitHub Actions builds, tests and lints every push, and keeps a debug APK as a 30-day artifact. No release is published.
