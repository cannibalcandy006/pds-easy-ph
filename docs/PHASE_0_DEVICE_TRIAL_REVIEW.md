# Phase 0: Page 4 device trial review

**Review date:** 28 December 2026  
**Scope:** Inspection of the uploaded `pdf-trial-results.zip`; no production implementation or app behavior changed.  
**Repository baseline:** `main` at `20c2fb4a77495ce289889c86257749694fba596a`.  
**Trial source:** POC branch `poc/page4-pdf`, commit `18452f59a4cd2066145c856e3fd44ec74586cd73`.

## Evidence inspected

The ZIP contains 12 one-page PDFs and `report.txt`:

- Four Method D outputs: typical photo fit, true-size photo, longest text, all 24 checkboxes.
- Four Method C200 outputs for the same cases.
- Four Method C300 outputs for the same cases.

The report identifies the device as **Samsung SM-A235F, Android 14 (API 34)**, trial build `trial-8`. It does not contain a Huawei device run.

All 12 PDFs report one page at 595 × 841 points (A4 portrait). The report's final template SHA-256 is `fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f`; it says the original and working template hashes remained unchanged during 174 guarded checks.

## Measured results

| Measure | Method D | Method C200 | Method C300 |
|---|---:|---:|---:|
| Median generation time (10 runs) | 2,485 ms | 752 ms | 1,287 ms |
| Slowest generation time | 2,516 ms | 789 ms | 1,290 ms |
| Peak memory rise | 46 MB | 42 MB | 79 MB |
| Typical PDF size | 191 KB | 741 KB | 990 KB |
| Changed pixels outside fill areas | 0.0000% | 0.0000% | 2.3365–2.3872% |
| Visible ticks, typical case | 12/12 | 12/12 | 12/12 |
| Visible ticks, all-boxes case | 24/24 | 24/24 | 24/24 |

The POC's stated fidelity limits are 0.01% for D and 0.5% for C. D and C200 passed the reported image-difference checks; C300 failed all four rendering cases.

For the typical output, the report found all 28 planned sample entries in extracted text for each method. Method D retained 3,339 selectable characters and the tested form wording; C200/C300 retained only 469 selectable characters because the form background is rasterized. The report also says all three methods correctly refused the deliberately overlong Q35a test value.

## Visual review

A local render/contact sheet of the six representative PDFs was inspected. Page 4 content is visible in the supplied renders: Q34–Q40, references, declaration/ID area, photo and signature/thumbmark areas. The checkbox marks appear in their intended columns in the sample cases. This is a screen-render inspection only, not a physical print inspection or an independent measurement of the photo on paper.

## Recommendation

**Keep Method D (PDF template + PDFBox-Android) as the preferred technical candidate.** It is slower than C200 but remains within the POC's stated limits, produces the smallest output, retains selectable form text, and had the strongest measured template fidelity.

**Do not proceed to production PDF export solely on this evidence.** Phase 0 remains incomplete because:

1. Only the Samsung SM-A235F / Android 14 result ZIP is present in the inspected evidence. Huawei AGS5-W09 / Android 12 compatibility is unverified.
2. No physical A4 print at 100% has been inspected or measured.
3. The hash proves that the template file was not changed during the trial; it does not, by itself, prove that this file is the authoritative desktop-Excel export of the current CSC workbook.
4. The report's pixel-difference checks are automated checks, not a substitute for an independent page-by-page comparison against the official desktop Excel export.

## Next actions

- Obtain/locate the Huawei trial ZIP and inspect it using the same criteria. Do not repeat the Samsung run.
- Arrange one physical A4 print at 100% and measure the photo box/output scale.
- Have a trusted desktop Excel user export the official blank workbook to PDF and compare it against the pinned template. The app owner only has Android, so do not assign this desktop-only task to the owner.
- After those checks, update the Phase 0 decision. No Milestone 3 production code, dependencies, database changes, APKs, signing settings, or releases are authorized by this review.

## Scope and repository safety

This is a documentation-only review. The POC remains experimental and separate from the production app. This branch does not change `main`, merge PR #6, or start Milestone 3.
