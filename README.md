# PDS Easy PH

Offline Android app (Kotlin, Jetpack Compose) for completing the CSC Personal Data Sheet.
Not affiliated with the Civil Service Commission.

## Rules
- No accounts, backend, ads or analytics. No internet permission.
- The official CSC workbook is the source of truth. It is not committed. The app has no Excel or PDF output yet.
- Never commit real personal data.

## Planned
Official Excel and faithful PDF output.

## Status
Data entry for multiple profiles with autosave works, and was tested on a Samsung Galaxy A23 4G (Build #31).
Debug builds only.

[Encrypted backup and restore](docs/BACKUP_AND_RESTORE.md): the owner reports that test Build #53 made a backup on the
Galaxy A23 and restored all profiles and information on a Huawei MatePad SE 10.4, with the originals intact. The owner
later reported that a restored photo did not display; the cause is not confirmed. Other backup checks are not done.

### Known limitations
- Excel and PDF generation are not implemented.
- Question 34 checkbox verification still blocks Excel export.
- Uninstalling erases all data on the phone. Without a backup file it cannot be recovered.
- A restored photo did not display on one device (see Status). The cause is not confirmed and it is not fixed.

## Testing
See [the device testing guide](docs/DEVICE_TESTING_GUIDE.md) and [test plan](docs/PHASE_4_TEST_PLAN.md).

## Build
GitHub Actions builds, tests and lints every push and pull request. Push builds keep a debug APK as a 30-day
artifact; pull request builds upload nothing. No release is published.
