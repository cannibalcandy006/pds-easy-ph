# Phase 0: Page 4 PDF device trial results

**Review date:** 28 December 2026  
**Scope:** Inspection and documentation of the separate page-4 proof-of-concept trial only. No production app behavior or code changed.  
**Trial source:** `poc/page4-pdf`, commit `18452f59a4cd2066145c856e3fd44ec74586cd73`; trial build `trial-8`.  
**Template fingerprint:** `fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f`.

## 1. Devices and evidence availability

| Device | Result reported | Raw ZIP available for this review |
|---|---|---|
| Samsung Galaxy A23 4G, SM-A235F, Android 14 (API 34) | Trial completed; ZIP contains `report.txt` and 12 PDFs | Yes; independently re-inspected |
| Huawei MatePad 10.4 SE, AGS5-W09, Android 12 (API 31) | Trial completed; ZIP contains `report.txt` and 12 PDFs, per owner | Not currently present in the accessible Library; exact raw metrics cannot be independently reproduced in this review |

The owner reports that both ZIPs were received and that the two-device results were inspected. The cross-device summary supplied by the owner states that 24/24 checkbox marks were visible and memory remained within the stated limit on both devices. Method D is the best current candidate; C200 is the fallback. This document distinguishes the directly re-inspected Samsung measurements from the owner's summarized Huawei findings; no Huawei timings, memory figures, file sizes or pixel percentages are invented.

Each ZIP was reported to contain 12 PDFs: four cases each for Method D, C200 and C300 (typical photo fit, true-size photo, longest text, and all 24 checkboxes).

## 2. Samsung SM-A235F / Android 14 — measured report

The available Samsung `pdf-trial-results.zip` was inspected. Its `report.txt` identifies the phone as SM-A235F, Android 14 (API 34), with 5,848 MB RAM, 1,475 MB free at start and a 256 MB app heap limit.

### Speed, memory and file size

The report's limits were median generation time ≤5 seconds, slowest run ≤8 seconds, memory rise ≤150 MB, and PDF size ≤2 MB.

| Measure | Method D | Method C200 | Method C300 |
|---|---:|---:|---:|
| Median generation time (10 cold runs) | 2,485 ms | 752 ms | 1,287 ms |
| Slowest generation time | 2,516 ms | 789 ms | 1,290 ms |
| Peak memory rise | 46 MB | 42 MB | 79 MB |
| Typical PDF size | 191 KB | 741 KB | 990 KB |
| Result against stated speed/memory/size limits | Pass | Pass | Pass |

### Rendering and text

The report compares changed pixels outside filled areas at 200 dpi, with thresholds of 0.01% for D and 0.5% for C.

| Measure | Method D | Method C200 | Method C300 |
|---|---:|---:|---:|
| Outside-fill pixel difference (typical range/case) | 0.0000% | 0.0000% | 2.3365–2.3872% |
| Typical-case visible ticks | 12/12 | 12/12 | 12/12 |
| All-boxes visible ticks | 24/24 | 24/24 | 24/24 |
| Selectable characters in typical output | 3,339 | 469 | 469 |
| Planned sample entries found in extracted text | 28/28 | 28/28 | 28/28 |
| Pixel-difference threshold result | Pass | Pass | Fail |

All three methods refused the deliberately overlong Q35a value with a `TooLong` result. The report says the template's original and working-copy SHA-256 values remained unchanged through 174 guarded checks.

### Method D hidden-text issue

The Samsung report's text extraction found hidden template strings in Method D, including `#####` and `Don't Know`, even though the visual output passed the reported pixel-difference check. The visible page and its selectable text layer must therefore be assessed separately. This is an unresolved Method D risk: do not assume a visually correct PDF has a clean searchable/copyable text layer.

Do not modify the original CSC template. If text-layer cleanup is later designed, it must operate only on a generated copy and undergo a fresh visual, text-extraction and template-fidelity inspection.

## 3. Cross-device findings supplied by the owner

The owner's 28 December summary reports:

- Both the Samsung and Huawei trial result ZIPs were received, each with `report.txt` and 12 PDFs.
- 24/24 checkbox marks were visible on both devices.
- Memory remained within the stated limit on both devices.
- Method D is the strongest current candidate.
- C200 is a viable fallback.
- The C300 comparison failure may be a test-method/resampling issue rather than a proven rendering defect.

The exact Huawei report metrics are not included because the Huawei ZIP is not currently available for direct reinspection. This limitation does not erase the owner's reported test result; it limits independent verification of its detailed measurements in this review.

## 4. Interpretation and provisional recommendation

### Method D — provisional preferred candidate

Advantages in the inspected Samsung report:
- Preserves the original PDF template and vector form text.
- 0.0000% changed pixels outside fill areas in the reported cases.
- Smallest typical output (191 KB).
- 3,339 selectable characters and all 28 planned sample entries found.
- Within the stated speed and memory limits on the Samsung; owner reports memory remained within limit on Huawei as well.

Risks:
- Slowest of the three methods in the Samsung measurements (median 2.485 seconds), though still within the trial limit.
- Hidden template text such as `#####` and `Don't Know` appears in extracted text and needs investigation.
- Physical print size and photo compliance are not verified.

### Method C200 — fallback

- Passed the Samsung report's 0.0000% outside-fill pixel-difference check.
- Faster than D in the measured Samsung runs.
- Typical output is larger (741 KB).
- Rasterizes the template background, leaving only 469 selectable characters in the typical output; form wording such as REFERENCES and consanguinity is not searchable in the extracted text.
- Owner reports C200 remains viable across the two tested devices.

### Method C300 — unresolved comparison result

- The Samsung report records 2.3365–2.3872% changed pixels outside fill areas, exceeding the 0.5% threshold.
- The report compares a 300 dpi raster output against a 200 dpi reference. Resampling can change text and line edges, so this result is a failure of the stated automated comparison, not by itself proof that C300 visibly damages the rendered form.
- Do not call C300 a pass. Do not call it a proven rendering defect without a fair same-resolution comparison and visual inspection.

**Recommendation:** retain Method D as the provisional production candidate and C200 as fallback. Keep C300 unresolved pending a fair comparison. Do not begin production PDF implementation on this evidence alone.

## 5. Outstanding limitations

1. No physical A4 print at 100% has been inspected. The owner has no printer access and has chosen not to seek one or pay a computer shop. Do not claim physical print validation.
2. The required photo size is stated as 4.5 × 3.5 cm, but actual printed dimensions have not been measured. Compliance remains unresolved.
3. Excel-for-Android checkbox interaction and save/close/reopen behavior remain unverified. Structural linked-cell metadata is not proof that Android Excel controls work.
4. The independent desktop Microsoft Excel blank-workbook export comparison remains outstanding. The owner has Android only; this desktop-only check must not be assigned to the owner.
5. The Huawei raw ZIP is not currently accessible in this review, so its per-method measurements are not reproduced or independently verified here.
6. No 11-page production export has been implemented or tested.

## 6. Scope and safeguards

- This is a documentation-only record of a page-4 proof of concept.
- The POC remains separate from the production application.
- Fictional test data only.
- No production app code, database schema, dependencies, workflows, signing settings, APKs or releases changed.
- No original CSC template was modified.
- Phase 0 findings do not authorize Milestone 3 production implementation.
- Physical printing, photo-size compliance, Excel-for-Android checkbox behavior and official desktop-Excel comparison must not be represented as passed.

