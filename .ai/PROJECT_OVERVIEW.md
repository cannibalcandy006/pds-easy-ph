# Project overview

**PDS Easy PH** is an offline Android app for completing the CSC Personal Data Sheet (CS Form No. 212, Revised 2026).
It is not affiliated with the Civil Service Commission.

> A Filipino applicant should not need to own a computer or pay an internet café just to prepare their Personal Data Sheet.

- Repository: `cannibalcandy006/pds-easy-ph` (public)
- App ID `ph.pdseasy`; Kotlin, Jetpack Compose; Android 8.0 (API 26) or later; compile and target API 35
- No accounts, backend, ads, analytics or internet permission
- Debug test builds only. No release has been published.

## Implemented (on `main`)
- Multiple profiles with autosave, stored in a Room database (version 1)
- Data entry for the four main pages' items and the repeated tables, with capacity limits
- Country picker for dual citizenship, searchable by common other names
- Photo attachment (copied as chosen; an unreadable photo is not reported to the user)
- Draft review with warnings
- Milestone 2A corrections (headings, declaration text, keyboards, date editing)

## Implemented but not merged
- Encrypted backup and restore: branch `milestone-2b`, draft PR #2 (owner reports cross-device restore with photo worked on Build #55; an earlier photo problem is unexplained)
- Page 4 PDF trial, a separate app: branch `poc/page4-pdf`. It is an experiment, not part of the product.

## Not implemented
- Excel export
- PDF export in the app
- Work Experience Sheet
- Photo cropping to 4.5 x 3.5 cm and metadata removal
- Release signing and release builds
