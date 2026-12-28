# Testing guide

The repository and automated tests use fictional data only. On the owner's own devices, the owner may test with real data;
it must never reach GitHub, chat messages or screenshots without personal details covered.

## Automated
There is no Android SDK in Claude's workspace; builds and tests run in GitHub Actions.

| Where | Command | Tests |
|---|---|---|
| `main` | `gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` | 131 `@Test` functions |
| `poc/page4-pdf` | workflow "PDF trial (manual)", started by hand | 7 layout tests, 4 emulator tests |

`check.yml` also verifies there is no internet permission, the signing certificate and the committed database schema.

## Phone
- Install and update steps: [docs/DEVICE_TESTING_GUIDE.md](../docs/DEVICE_TESTING_GUIDE.md)
- 31 core cases: [docs/PHASE_4_TEST_PLAN.md](../docs/PHASE_4_TEST_PLAN.md)
- Backup checks: the device testing guide. Build #57 results (latest), earlier builds and the untested list are in that guide; remaining checks are deferred. Backup tests use placeholder bytes, not real images.

Photo comparison (`BackupStore.match()`) checks presence, then size, then a SHA-256 read in 64 KB chunks. A photo larger than 20 MB
is treated as different without being read. **The oversized-photo size comparison has no direct regression test yet:**
the 3 GB sparse-file test uses a backup with no photo, so it stops at the presence check.
- **Never uninstall PDS Easy PH or clear its storage** to fix an install problem.

## Page 4 trial
Not yet installed or tested on either device. **Deferred by the owner**; the steps below are for when it is reopened.

1. Open the [build](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183), download
   `pdf-trial-apk` (kept until 26 January 2027), extract and install `pdf-trial.apk`.
2. In **PDF Trial**, choose the provisional template, run the trial, save the ZIP.
3. Also check: another PDF is refused; it works in airplane mode; print both methods and both photo versions at 100% on
   A4; PDS Easy PH profiles are still there.

Each trial build has a new temporary key, so uninstall only "PDF Trial" before installing a newer trial build.

Limits applied: median 5 s and slowest 8 s over 10 runs; memory rise 150 MB; file 2 MB; changed pixels outside filled
areas at most 0.01% (D) and 0.5% (C); ticks visible; too-long text refused.

## Reporting a problem
Test case, app version, Android version, steps, expected, actual, screenshot.
