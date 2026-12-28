# Device Testing Guide

**Use fictional information only.** This is a debug test build, not a release.

## You need
Android 8.0 or later, and a GitHub account (needed to download build artifacts).

## Download and install
1. In Chrome on the phone, sign in to GitHub and open
   <https://github.com/cannibalcandy006/pds-easy-ph/actions/workflows/check.yml>.
2. Open the newest run with a green check. Use the desktop site if artifacts are not shown.
3. Under **Artifacts**, tap `pds-easy-ph-debug-apk`. A zip file downloads.
4. In Files by Google, open the zip and extract `app-debug.apk`.
5. Tap the APK. If asked, allow this app to install unknown apps, then tap **Install**.
   Play Protect may warn about an unknown developer.
6. Turn "install unknown apps" off again afterwards.

The home screen shows the test version, for example `0.1.0-test.12`. Quote it in reports.

## Updating
Install the newer APK over the old one. Profiles should stay.

**If Android says "App not installed", stop. Do not uninstall** if you want to keep the test data; report it.
Uninstalling, or "Clear storage", permanently erases all profiles. Do neither, even to test restore.

## Offline check
The app requests no internet permission. Testing in airplane mode should work fully.

## Reporting a problem
Send: test case number, test version, phone model, Android version, what you did, what you expected,
what happened, and a screenshot (fictional data only).

## Notes
- The APK is downloadable by any signed-in GitHub user because the repository is public. Artifacts expire after 30 days
  (run the workflow again from the Actions page for a new one).
- The test signing key is held in GitHub repository secrets, not in the repository. It is for testing only.
  A build stops if the key is missing or wrong.

## Checks for Milestone 2A (passed on Build #31)
1. Install over Build #23. Profiles and saved entries are unchanged.
2. Section IV shows the heading with barangay eligibility and driver's licence.
3. Review names each missing education level.
4. Section 42 shows the declaration and the every-page signing reminder.
5. Date, year, number, phone and ID fields open a number keypad; a date can be typed as eight digits.
6. Enter adds no line break. E-mail stays as typed.
7. Answer YES, type details, choose NO, then YES: the details return, also after reopening the app.

## Milestone 2B test report: Build #57 (latest)
Real-device testing performed and reported by the owner (recorded 28 December 2026). Version `0.1.0-test.57`, commit
`ad10e53`. A fictional profile was used for the backup. Claude did not run these tests.

| Check | Samsung Galaxy A23 (Android 14) | Huawei MatePad SE 10.4 (HarmonyOS, Android 12-based) |
|---|---|---|
| Install over the previous build, without uninstalling or clearing data | Passed | Passed |
| Existing profiles and their information preserved | Passed | Passed |
| Existing profile photos preserved | Passed | Passed |
| Create an encrypted backup of a fictional profile | Passed | Not reported |
| Transfer and restore that backup: information correct | Not reported | Passed |
| Restored photo displays, also after closing and reopening | Not reported | Passed |
| Original profile intact after the restore | Not applicable | Passed |

**Oversized photos** (the Build #57 change) were reviewed in code, **not reproduced on a physical device**. Photos are
compared by presence, then size, then a SHA-256 read in 64 KB chunks; one over 20 MB is treated as different without
being read. The size comparison for an oversized photo has **no direct regression test yet**: the 3 GB sparse-file test
has no photo in the backup and stops at the presence check.

PR #2 has since been merged (`2c2f610`) and CI run #59 passed. Its APK is not reported installed or tested on a device.

The untested items listed under Build #55 below are still untested.

## Milestone 2B test report: Build #55
Real-device testing performed and reported by the owner (recorded 28 December 2026). Version `0.1.0-test.55`, commit
`9486ffd`. A fictional profile was used for the backup. Claude did not run these tests.

| Check | Samsung Galaxy A23 (Android 14) | Huawei MatePad SE 10.4 (HarmonyOS, Android 12-based) |
|---|---|---|
| Install over the existing installation | Passed | Passed |
| Existing profile intact | Passed | Passed; still present and unchanged after the restore |
| Create a backup with a fictional profile | Passed | Not reported |
| Profile photo displays | Passed | Passed after restore |
| Restore the Samsung backup: profile information | Not reported | Passed |
| Photo still visible after closing and reopening the app | Not reported | Passed |

**Not tested (not reported):** wrong password; restoring the same file twice; an edited profile's "(restored)" copy;
deleting that copy; cancelling or rotating; "Back" on the password screen; backing up twice into one folder; force
stop while encrypting; USB or cloud storage; restoring a MatePad backup on the Samsung. The 31-case test plan has no
recorded results.

**Earlier report, Build #53:** information restored across the two devices; later a restored photo did not display.
Build #55 has the same app code and did not show that problem with its fictional profile. The cause of the earlier
report is still not confirmed, so it is not counted as fixed.

## Checks for Milestone 2B
Use fictional data in anything you share. Results so far are in the report above.
1. Install over the current build. Profiles are unchanged.
2. Tap "Create backup": the folder picker opens first, then the password screen. Make or pick a folder such as
   Documents/PDS (Download itself is not allowed). Tick the box about a forgotten password. It ends with "Backup file checked" and a file name. Note how long it
   takes. Then start again and tap "Back" on the password screen: no new file appears.
3. Back up twice into the same folder, which also holds some other file: each backup is a new file and nothing
   else changes. Repeat on a USB drive, if available.
   Force stop the app while it says "Encrypting…" (it may be too quick), open it again and go to
   "Back up / Restore": the file name is shown and the file is still there. It may or may not restore.
4. Restore with a wrong password: an error, nothing changes.
5. Restore with the right one: unchanged profiles show "identical" and are not selected.
6. Edit one profile, restore again: a "(restored)" copy is added with its photo; the edited one is unchanged.
7. Delete that copy: the original and its photo remain.
8. Cancel the folder picker, and rotate the phone on each step: nothing breaks.
9. On a second phone, if you can borrow one: restore and compare.
