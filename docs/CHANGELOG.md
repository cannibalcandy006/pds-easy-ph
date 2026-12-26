# Changelog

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
