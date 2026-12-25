# Excel and PDF Export Evaluation

Desk research plus inspection of the workbook. **Nothing was prototyped or tested on Android.**

## Excel
| Option | Keeps official formatting and checkboxes | Android fit | Cost |
|---|---|---|---|
| Patch the official .xlsx directly (`java.util.zip` + XML) | Best: untouched parts are copied unchanged | Built in, no dependency | We write the cell, string and control code |
| Apache POI (XSSF) | Likely for cells and merges; no high-level checkbox API | Not a native target; needs community ports or shading, large | Large app, extra risk |
| Write-only libraries (e.g. FastExcel) | No: they build new workbooks | Lighter | Would mean recreating the government form |

**Recommendation:** patch a copy of the official workbook. For each field, set the cell value while keeping its style. For each checkbox, update the linked cell, `ctrlProps` `checked`, and VML `x:Checked`. For the country, set the drop-down selection and J16.

Merged cells: write to the top-left cell. Formulas: none exist. File size: output stays close to the template. POI references: https://poi.apache.org/ and https://github.com/centic9/poi-on-android

## PDF
Android has no built-in XLSX to PDF conversion.

| Option | Fidelity | Notes |
|---|---|---|
| `PdfDocument` + `Canvas`, drawing the whole form | Medium; every line is hand-reproduced | No dependency; A4 = 595 x 842 pt |
| Overlay text on a blank PDF exported from Microsoft Excel | Highest | Needs a PDF writer such as PdfBox-Android, and the owner must supply that PDF |
| Overlay on a `PdfRenderer` bitmap | Good on screen, rasterised text and lines | No dependency; larger files |
| Export xlsx only; user prints from Excel | Exact Excel output | No in-app PDF |

**Recommendation:** ship Excel export first. For PDF, prototype the overlay on an Excel-exported blank PDF. Embed a licensed font that matches the form's fonts, and compare the result page by page before claiming fidelity.

## Verification plan
1. Fill every field with fake data and open in Microsoft Excel.
2. Check checkboxes, drop-down, merged cells and print preview on all 11 sheets.
3. Diff the package: only intended parts changed.
