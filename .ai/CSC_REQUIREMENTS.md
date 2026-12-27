# CSC requirements

Detailed record: [docs/CSC_PDS_OFFICIAL_REFERENCE.md](../docs/CSC_PDS_OFFICIAL_REFERENCE.md) (checked 26 December 2026),
with [field mapping](../docs/PDS_FIELD_MAPPING.md) and [workbook specification](../docs/CSC_WORKBOOK_SPECIFICATION.md).

**Form:** CS Form No. 212, Revised 2026, adopted by CSC MC No. 05, s. 2026. The circular itself was not
machine-readable, so its own wording is unverified.

## Rules that shape the app
- The PDS is to be accomplished in the official MS Excel format.
- No blanks: N/A if not applicable. No abbreviations.
- E-signature or digital certificate and date of accomplishment on every page.
- Dates dd/mm/yyyy; work and training most recent first.
- Details for every "Yes" in questions 34-40.
- Photo 4.5 x 3.5 cm, unfiltered, taken within six months.
- A Work Experience Sheet is required when applying for a vacant position.

## Never
Invent, rename or rearrange official fields or sections; redesign the form; use an unofficial substitute; correct the
form's own typos (for example "apppointed" and "ORGANIZATIO"); claim Excel or PDF fidelity without verification.

## Official files (held by the owner, not in the repository)
| File | SHA-256 |
|---|---|
| Workbook (.xlsx) | `2cafc6d54ad4a2fc950f81ddb3fa422f4c58ef6d9dcb4ef95b61e465935868ea` |
| Guide (5 pages) | `ba0ff790336e36b9c519f72935ffe4906544f873acfe7803e3dff0b5da0c0194` |
| Provisional PDF template, exported by Excel for Android (11 pages, A4) | `fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f` |

The workbook was not compared byte for byte with a fresh CSC download.

## Provisional PDF template: conditional pass
Approved for the page 4 trial only. Found on inspection, without a desktop Excel comparison:

- Page 2: "GOV'T" clipped and "(Y/N)" missing. Page 10: a date heading partly clipped.
- Borders close to the page edge on pages 4, 5, 7, 10 and 11. Printing has not been tested.
- Page 1: a drop-down arrow prints and a grey line crosses two labels.
- Hidden text exists (for example `FALSE`, `#####`).
- Page 4's photo frame is about 3.0 x 3.4 cm (width x height), smaller than the required photo.

A LibreOffice export of the same workbook was checked earlier and rejected (substituted fonts, missing content).
