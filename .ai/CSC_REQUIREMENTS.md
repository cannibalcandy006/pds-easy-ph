# CSC requirements

Detailed record: [docs/CSC_PDS_OFFICIAL_REFERENCE.md](../docs/CSC_PDS_OFFICIAL_REFERENCE.md) (checked 26 December 2026),
with [field mapping](../docs/PDS_FIELD_MAPPING.md) and [workbook specification](../docs/CSC_WORKBOOK_SPECIFICATION.md).

**Form:** CS Form No. 212, Revised 2026.

Statements are sorted by how well they are supported. Do not move one up without new evidence.

## 1. Verified from official documents
From the Guide to Filling Out the PDS, Revised 2026 (owner's copy, text re-read 27 December 2026):

- The PDS is to be accomplished in the MS Excel format provided on the CSC website, filled out by computer.
- No blank entries: N/A if not applicable.
- The employee's e-signature or digital certificate and date of accomplishment at the bottom of every page.
- Numeric dates are dd/mm/yyyy; school attendance is in years.
- Full names without abbreviation where the Guide says so, such as schools, positions, employers and training providers.
- Work experience starting from current work; training starting with the most recent.
- Details for every "Yes" in questions 34-40.
- Signature or right thumbmark; government ID number and date of issuance.
- Photo 4.5 x 3.5 cm, unfiltered, taken within the last six months.
- A Work Experience Sheet is a required attachment when applying for a vacant position.
- Print only the extra sheets that have entries.

From the official workbook (owner's copy) and CSC's website, as recorded on 26 December 2026:

- The field layout, sheets and printed labels described in [the workbook specification](../docs/CSC_WORKBOOK_SPECIFICATION.md).
- CSC's download page lists this form under MC No. 05, s. 2026.

The owner's files were not compared byte for byte with a fresh CSC download.

## 2. Reported by unofficial sources only
- MC No. 05 was signed on 23 June 2026.
- A three-month transition during which Revised 2025 was still accepted.
- The revision restores the salary columns in item 28 (the workbook does have those columns).

## 3. Unresolved
- The text of MC No. 05 itself: it was not machine-readable.
- Whether software may fill in the date of accomplishment. Project rule meanwhile: do not copy it to every page without
  the owner's explicit approval and a verified official requirement.
- Continuation sheet numbering and the order of sections VI and VII: the Guide and workbook disagree.
- Question 34 checkbox cells, the official Work Experience Sheet, and what to do when text does not fit.
- The full list is in [CURRENT_STATUS.md](CURRENT_STATUS.md).

## Project rules
Never invent, rename or rearrange official fields or sections; redesign the form; use an unofficial substitute; correct the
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
