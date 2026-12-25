# Phase 3 Changelog

## Added
- Room storage and multiple profiles (create, rename, delete).
- Automatic saving.
- All form sections: personal, family, education, eligibility, work, L&D, voluntary work, other information, questions 34-40, references, government ID, date of accomplishment, photo.
- Capacity limits from the official workbook.
- Input warnings, per-section completion and draft review.
- Unit, database and screen tests, run by GitHub Actions.

## Not included
- Excel and PDF export, encrypted backup, APK release.

## Known limits
- Not tried on a phone or emulator. Screen tests run on Robolectric.
- Some review messages use shortened field names.
- "Date/Place of Issuance" is one official cell but two fields in the approved model.
- Signature, thumbmark and oath are left to the user.
- Question 34 checkbox verification still blocks Excel export release.
