# Milestone 3 — Phase 0 checklist and evidence

**Owner authorization:** Phase 0 only, 28 December 2026.  
**Scope:** official-source verification, inspection of the supplied workbook/PDFs, and testing of the separate page-4 proof of concept.  
**Not authorized:** production app changes, database migrations, dependency changes, merge of the PDF trial, APK release/signing, or Milestone 3 implementation.

## 1. Official sources

- [CSC MC No. 05, s. 2026 — Adoption of CS Form No. 212, Revised 2026](https://www.csc.gov.ph/downloads/category/566-mc-no-05-2026?download=3587%3Amc-no-05-s-2026)
- [CSC download page for CS Form No. 212, Revised 2026 and its five-page Guide](https://www.csc.gov.ph/downloads/category/566-mc-no-05-2026)
- [CSC 2025 ORAOHRA download page, including Annex H-2](https://www.csc.gov.ph/downloads/2025-oraohra)
- [2025 ORAOHRA PDF, Annex H-2 Work Experience Sheet, printed page 160](https://www.csc.gov.ph/phocadownload/userupload/paio/2025_ORAOHRA_AND_RACCS/2025%20ORAOHRA%2019%20September%20ISBN.pdf#page=160)

The CSC-hosted Revised 2026 Guide says to use the MS Excel format from the CSC website, type entries via computer, use N/A for inapplicable fields, and include an e-signature/digital certificate and date at the bottom of every page. It also says the WES is a required attachment to the PDS for applications to vacant positions.

MC No. 05, s. 2026 restores the Monthly Salary and Salary/Job/Pay Grade and Step Increment columns in Section V. It provides a three-month transition period during which Revised 2025 PDS forms may still be accepted for appointments submitted for attestation; the circular takes effect 15 days after publication in the Official Gazette or a newspaper of general circulation. Do not calculate an end date without confirming the actual publication date.

## 2. Supplied workbook inspection

**File:** `CS Form No. 212 Revised 2026 Personal Data Sheet PDS.xlsx`  
**SHA-256:** `2cafc6d54ad4a2fc950f81ddb3fa422f4c58ef6d9dcb4ef95b61e465935868ea`  
This matches the hash recorded in Claude's proposal.

The workbook contains 11 worksheets:

| Tab | Workbook tab name |
|---|---|
| C1 | `C1` |
| C2 | `C2` |
| C3 | `C3` |
| C4 | `C4` |
| C5 | `C5_L&D cont.` |
| C6 | `C6_Work Exp cont.` |
| C7 | `C7_Family Background cont. ` |
| C8 | `C8_Educ. Background cont.` |
| C9 | `C9_Elig cont.` |
| C10 | `C10_Vol. Work cont.` |
| C11 | `C11_Other Info cont.` |

### Guide/workbook continuation mismatch

The Guide's prose refers to C5=Family, C6=Education, C7=Eligibility, C8=Work, C9=Voluntary Work, C10=L&D and C11=Other Information. The actual workbook tabs instead use C5=L&D, C6=Work, C7=Family, C8=Education, C9=Eligibility, C10=Voluntary Work and C11=Other Information.

Preserve the actual tab names in Excel output. In the app UI, use section names rather than relying on these inconsistent continuation-sheet numbers until CSC clarifies the discrepancy.

### Question 34–40 checkboxes

The workbook's OOXML form-control metadata contains linked-cell properties. Static mapping inspection confirms:

- Q34a Yes/No: H3/J3
- Q34b Yes/No: H8/J8
- Q35a: H13/J13
- Q35b: H18/J18
- Q36: H23/J23
- Q37: H27/J27
- Q38a: H31/J31
- Q38b: H34/J34
- Q39: H37/J37
- Q40a: H43/J43
- Q40b: H45/J45
- Q40c: H47/J47

This confirms the workbook's stored checkbox-to-cell links, **not** that tapping the controls works in Excel for Android. The Android interaction/save/reopen test remains open.

### Print configuration item

C8 has no explicit print area in the supplied workbook. Other continuation sheets also have differing fit-to-page/height settings. Confirm actual print output in Excel for Android; do not silently alter the official workbook.

## 3. Supplied PDF template inspection

The separate trial app pins one exact PDF fingerprint.

| File | SHA-256 | Trial accepts it? |
|---|---|---|
| `CS Form No(4).PDF` | `fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f` | Yes; exact fingerprint match |
| `CSC_PDS_Revised_2026_Blank_Template.pdf` | `975db0713bb0f705ec4714e5d8be75859516f1cd2b41f3974ce03ca5b5460888` | No; different fingerprint |

Both files report 11 A4 pages, but only the first matches the fingerprint hard-coded in the trial. The second file's provenance has not been established. Do not rename it or attempt to bypass the fingerprint check. Select the exact matching file for the trial.

## 4. Page-4 trial app inspection

- Separate application ID: `ph.pdseasy.pdfpoc`; it does not replace or update PDS Easy PH.
- Manifest declares no Android permissions and disables app backup.
- Trial data is fictional and hard-coded; it does not read the production app's Room database or backup files.
- It accepts only the PDF whose SHA-256 matches the value above, copies it into its private cache, and does not write to the selected source PDF.
- Method D uses PdfBox-Android to add selectable text/vector marks to the original page.
- Method C rasterizes the page background and draws entries on it; its background/text are rasterized together.
- It covers page 4 only. It is not an 11-page exporter, Excel writer, WES generator or production implementation.
- The current trial uses a synthetic photo and fictional sample values, not a user's actual photo or profile.
- The trial app's minimum SDK is 26. The Galaxy A23 (Android 14) and MatePad (Android 12-based) are within that API range, but device compatibility is not proven until tested.

### Existing CI evidence

[PDF trial workflow run #8](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183) succeeded on 27 December 2026:

- Trial build, lint and unit tests passed.
- Four instrumented tests passed on Android 8.0 (API 26) emulator.
- Four instrumented tests passed on Android 14 (API 34) emulator.
- Emulator tests use a synthetic four-page background, not the actual CSC template.
- Artifacts `pdf-trial-apk` and `pdf-trial-report` were uploaded and expire 26 January 2027.

The APK is about 10.2 MB. It is a separate debug/test app, not a production PDS Easy PH build.

## 5. Owner device test — pending

Devices:
- Samsung Galaxy A23 4G, Android 14.
- Huawei MatePad SE 10.4, HarmonyOS based on Android 12.

### Install and run the trial

1. Open [workflow run #8](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183) in GitHub.
2. Download the `pdf-trial-apk` artifact and extract the APK.
3. Install it as a separate app named **PDF Trial**. Its package ID is `ph.pdseasy.pdfpoc`; do not uninstall, update, clear data from or change PDS Easy PH.
4. Open PDF Trial and choose the local copy of `CS Form No(4).PDF` whose SHA-256 is `fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f`.
5. Do not choose `CSC_PDS_Revised_2026_Blank_Template.pdf`; the trial correctly refuses it because its hash differs.
6. Run the trial. It generates only fictional sample entries. Keep the screen open while it runs.
7. Save all results as `pdf-trial-results.zip`.
8. Record the device model, Android version, whether the run completed, any error message, and whether the results ZIP saved successfully.
9. Repeat separately on the other device.

Do not enter or import real personal data into this trial. Do not send the ZIP until its contents have been checked for fictional-only data.

### Excel for Android checkbox test — pending

1. Make a separate copy of the official workbook; never experiment on or overwrite the original.
2. Open the copy in Microsoft Excel for Android.
3. Use fictional values only. Tap Q34a Yes and No in separate test attempts, then Q34b Yes and No.
4. Save, close the workbook, reopen it, and verify the selected state is retained.
5. Confirm the corresponding linked cells H3/J3 and H8/J8 reflect the expected Boolean values if Excel for Android exposes them.
6. If the checkboxes cannot be tapped, are missing, or do not persist, record the app/version and screenshots. Do not edit the workbook XML or replace the controls as a workaround.

### Print test — pending printer availability

1. Print the Method D and Method C typical-data outputs on A4 at 100% / actual size. Disable "fit to page" or other scaling.
2. Print both `photo-fit` and `photo-true-size` variants if available.
3. Measure the photo with a ruler; compare against the Guide's 3.5 cm × 4.5 cm requirement.
4. Check text alignment, clipped content, borders, check marks, page size and any template changes.
5. Record printer model/app, selected paper size and scaling settings. A PDF viewer preview alone does not prove physical print dimensions.

## 6. Exit criteria for Phase 0

Phase 0 is complete only after:

- Both physical devices have a recorded trial result (or a clear blocker is documented).
- The Excel-for-Android Q34 checkbox test has a recorded result.
- A4 print/photo measurement has been completed, or printer access is explicitly recorded as unavailable.
- ChatGPT reviews the device reports, ZIP contents and any print evidence.
- Owner reviews the consolidated findings.

Passing Phase 0 does **not** automatically authorize production implementation. Any next phase requires a separate explicit owner decision.
