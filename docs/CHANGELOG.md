# Changelog

## Milestone 2B: encrypted backup and restore (complete and merged, debug test builds only)
- "Back up / Restore" on the home screen: one password-protected file with all profiles and photos.
- Restore checks the whole file, shows a summary and only adds profiles.
- You choose a folder, then the password; the app creates a new file there. It never deletes or replaces a
  document. An unfinished file is left for you to remove, and its name is shown.
- Review fixes: no advice to delete a file the backup did not write; unconfirmed files are reported; warnings stay
  until dismissed; clearer password and cloud wording; no crash from deeply nested backup content.
- No database, workflow, signing or dependency change.
- Test Build #53, as reported by the owner: a backup made on a Galaxy A23 restored all profiles and information on a
  Huawei MatePad SE 10.4; the originals stayed intact. That first report included no photos.
- The owner later reported that a restored photo did not display. The cause is not confirmed.
- Opening a backup no longer loads the existing photo on the phone into memory: it compares presence, then size, then
  a SHA-256 read in 64 KB pieces; a photo over 20 MB counts as different without being read. Reviewed in code,
  not tried on a device with an oversized photo. The oversized-photo size comparison has no direct regression test yet:
  the 3 GB sparse-file test has no photo in the backup and stops at the presence check.
- Merged into `main` through PR #2 (merge commit `2c2f610`, final PR head `00fc89e`). CI run #59 passed and uploaded a
  test APK. No release is published.
- Test Build #57, as reported by the owner: installed over the previous build on both devices with profiles and photos
  preserved; a fictional profile and photo restored from the Galaxy A23 onto the MatePad, still visible after reopening,
  with the MatePad's original profile intact.
- Test Build #55, as reported by the owner: installed over the existing app on both devices with profiles intact; a
  fictional profile and its photo restored from the Galaxy A23 onto the MatePad, and the photo stayed visible after
  reopening. The earlier photo problem did not appear; with no code change, it is not counted as fixed.

## Milestone 2A: form accuracy and input (merged, tested on a Galaxy A23 4G as Build #31)
- Item 27 heading now uses the main form (C2) wording.
- Review names each education level that has no entry, without prescribing N/A for it. Nothing is added automatically.
- Editing a date never reformats on cursor moves or deletions.
- The item 42 declaration from the official workbook is shown, with a reminder to sign and date every page.
- Number keyboards for numbers, dates, years, phone and ID numbers; a "Present" button; Enter no longer adds line breaks; no capitals or autocorrect for e-mail and reference contacts.
- Details of a NO answer stay saved and are excluded from the export view (`Questions.forExport()`).
- No database change.

## Phase 4: device testing fixes
- Cursor stays at the end of a date after the slashes are added.
- "Present" and "N/A" are accepted in any letter case.
- A work entry marked N/A no longer asks for a GOV'T SERVICE answer.

## Phase 4: device testing preparation
- Debug APK as a GitHub Actions artifact, with one test signing key and increasing version numbers.
- Confirmation before removing an entry or photo, or replacing the permanent address.
- Fixed: a renamed profile could still show its old name when reopened.
- Test version shown on the home screen.
- Room schema version 1 committed and checked in CI; data integrity tests.

## Earlier phases
- Phase 3: data entry. See `PHASE_3_CHANGELOG.md`.
- Phase 2: workbook specification. See `PHASE_2_CHANGELOG.md`.
- Phase 1: project setup.
