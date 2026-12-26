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

## Checks for Milestone 2A (when a test APK is approved)
1. Install over Build #23. Profiles and saved entries are unchanged.
2. Section IV shows the heading with barangay eligibility and driver's licence.
3. Review names each missing education level.
4. Section 42 shows the declaration and the every-page signing reminder.
5. Date, year, number, phone and ID fields open a number keypad; a date can be typed as eight digits.
6. Enter adds no line break. E-mail stays as typed.
7. Answer YES, type details, choose NO, then YES: the details return, also after reopening the app.

## Checks for Milestone 2B (when a test APK is approved)
Use fictional data.
1. Install over the current build. Profiles are unchanged.
2. Tap "Create backup": the file picker opens first, then the password screen. Save to phone storage.
   It ends with "Backup complete". Note how long it takes. Also try "Back" on the password screen: no empty file stays.
   Then, on the password screen, close the app from recent apps (or Settings > Force stop) and open it again,
   go to "Back up / Restore": the empty file is gone, or its name is shown. Try phone storage and USB.
3. Repeat to a USB drive, if available.
4. Restore with a wrong password: an error, nothing changes.
5. Restore with the right one: unchanged profiles show "identical" and are not selected.
6. Edit one profile, restore again: a "(restored)" copy is added with its photo; the edited one is unchanged.
7. Delete that copy: the original and its photo remain.
8. Cancel the file picker, and rotate the phone on each step: nothing breaks.
9. On a second phone, if you can borrow one: restore and compare.
