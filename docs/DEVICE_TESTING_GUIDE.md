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
Uninstalling, or "Clear storage", permanently erases all profiles. There is no backup yet.

## Offline check
The app requests no internet permission. Testing in airplane mode should work fully.

## Reporting a problem
Send: test case number, test version, phone model, Android version, what you did, what you expected,
what happened, and a screenshot (fictional data only).

## Notes
- The APK is downloadable by any signed-in GitHub user because the repository is public. Artifacts expire after 30 days
  (run the workflow again from the Actions page for a new one).
- The test signing key is kept in the GitHub Actions cache, not in the repository. It is for testing only:
  caches in a public repository can be read by workflows from pull requests. GitHub removes caches unused
  for 7 days; the next build then has a **new key** and will not install over the old app.
  Check this before updating after a long break.
