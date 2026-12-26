# CSC Personal Data Sheet: Official Reference

Checked 26 December 2026.

## Form identified
**CS Form No. 212, Revised 2026, Personal Data Sheet**, adopted by CSC Memorandum Circular No. 05, s. 2026. The CSC list of 2026 circulars showed 16 entries (MC 01-16); only MC 05 concerns the PDS. No newer revision was found.

## Official sources
| Source | What was checked |
|---|---|
| [MC 05 s. 2026 download page](https://www.csc.gov.ph/downloads/memorandum-circulars/category/566-mc-no-05-2026) | Lists the circular, the form and the Guide. Download buttons sit behind a survey step |
| [MC 05 (PDF)](https://www.csc.gov.ph/phocadownload/userupload/irmo/mc/2026/MC%20No.%2005%20s.%202026%20-%20Adoptiom%20of%20CS%20Form%20No.%20212%20Revised%202026%20Personal%20Data%20Sheet.pdf) | **Not readable** by our tool (no machine-readable text) |
| [Guide, Revised 2026 (PDF)](https://www.csc.gov.ph/phocadownload/userupload/irmo/mc/2026/Guide%20to%20Filling%20Up%20the%20Personal%20Data%20Sheet%20Revised%202026.pdf) | Online copy summarised by our fetch tool; agrees with the owner's copy on sheet codes, section order and length |
| [2026 circulars list](https://csc.gov.ph/downloads/memorandum-circulars/category/548-2026) | No later PDS circular listed |

Files analysed (supplied by the owner, not committed):

| File | SHA-256 |
|---|---|
| Official workbook (.xlsx) | `2cafc6d54ad4a2fc950f81ddb3fa422f4c58ef6d9dcb4ef95b61e465935868ea` |
| Guide (.pdf, 5 pages) | `ba0ff790336e36b9c519f72935ffe4906544f873acfe7803e3dff0b5da0c0194` |

The workbook was **not compared byte for byte** with a fresh CSC download, and was not opened in Microsoft Excel.

## Reported by unofficial sources only (not verified)
MC 05 signed 23 June 2026; a three-month transition during which Revised 2025 was still accepted; the change restores the salary columns in item 28. The workbook does have those columns.

## Pages
4 main pages (`C1`-`C4`) and 7 continuation sheets (`C5`-`C11`). Print only the continuation sheets that have entries.

## Sections (workbook order)
| Sheet | Section | Items | Continuation sheet |
|---|---|---|---|
| C1 | I. Personal Information | 1-21 | - |
| C1 | II. Family Background | 22-25 | C7 |
| C1 | III. Educational Background | 26 | C8 |
| C2 | IV. Civil Service Eligibility | 27 | C9 |
| C2 | V. Work Experience | 28 | C6 |
| C3 | VI. Learning and Development | 29 | C5 |
| C3 | VII. Voluntary Work | 30 | C10 |
| C3 | VIII. Other Information | 31-33 | C11 |
| C4 | Questions | 34-40 | - |
| C4 | References | 41 | - |
| C4 | Declaration, ID, signature, date, thumbmark, photo, oath | 42 | - |

Every field is listed in `PDS_FIELD_MAPPING.md`.

## Instructions and conditions (from the Guide and workbook)
- Accomplish the PDS in the official MS Excel format, typed by computer.
- No blanks: put N/A if not applicable. Do not abbreviate.
- E-signature or digital certificate and date of accomplishment at the bottom of every page.
- Names: surname, first name, name extension, middle name. References: first name, MI, surname.
- Dates dd/mm/yyyy. Education periods are years.
- Dual citizens pick the country from the drop-down.
- Mother: maiden name. Children: full names of all.
- Education: elementary graduates write PRIMARY EDUCATION; secondary write HIGH SCHOOL, JUNIOR HIGH SCHOOL or SENIOR HIGH SCHOOL. Give graduation year, or highest level/units if not graduated.
- Eligibility: include rating, date and place; licence number and expiry for RA 1080.
- Work and L&D: list the most recent first. Grade/step as 00-0; salary in figures.
- Questions 34-40: give details for every Yes.
- Signature, or right thumbmark for those unable to sign; government ID number and date of issuance; photo 4.5 x 3.5 cm, unfiltered, taken within six months.
- A **Work Experience Sheet** is a required attachment when applying for a vacant position, limited to relevant experience.
- Misrepresentation can lead to administrative or criminal cases.

No maximum character lengths are specified.

## Conflicts inside the official material
| Topic | Guide | Workbook (followed here) |
|---|---|---|
| Continuation sheets | C5 family, C6 education, C7 eligibility, C8 work, C9 voluntary, C10 L&D | C5 L&D, C6 work, C7 family, C8 education, C9 eligibility, C10 voluntary |
| Order of VI and VII | Voluntary, then L&D | L&D (VI), then Voluntary (VII) |
| Eligibility heading | - | C2 names barangay eligibility and driver's licence; C9 names category II/IV and uniformed personnel |

## Layout a future export must preserve
| Sheet | Print scale % | Margins L/R/T/B (inches) |
|---|---|---|
| C1 | 76 | .15/.12/.36/.12 |
| C2 | 78 | .25/.25/.75/.75 |
| C3 | 76 | .16/0/.35/0 |
| C4 | 86 | .16/0/.35/0 |
| C5 | 65 | .16/0/.35/0 |
| C6 | 87 | .16/0/.35/0 |
| C7 | 52 | .16/0/.35/0 |
| C8 | 69 | .7/.7/.75/.75 (no print area set) |
| C9 | default | .16/0/.35/0 |
| C10, C11 | 77 | .16/0/.35/0 |

- **Page:** A4, portrait. No manual page breaks: one sheet is meant to print as one page (check in Excel).
- **Fonts:** mostly Arial Narrow 6-11 and Arial; entry cells mostly Arial Narrow 8-10. Keep each cell's style.
- **Tables:** keep thin and medium borders (thick on C7), fills, merged cells, column widths, row heights and hidden rows/columns. See `CSC_WORKBOOK_SPECIFICATION.md`.
- **Placement:** write into the mapped cells only; never insert or delete rows or columns.
- **Dates:** write as text. Some date cells are formatted month-first (for example C2 G, I, M and C4 L20), so a true date value would show in the wrong order.
- **Long text:** many input cells are small and several do not wrap. No official rule says what to do when text does not fit; do not truncate silently.
- **Multiple entries:** fill main rows first, then the matching continuation sheet.
- **Controls:** checkboxes and the country drop-down are form controls, not just cell values.
- **Signatures:** leave signature, thumbmark and oath areas empty for the person.

## Unresolved questions
1. What does the scanned MC 05 say (effectivity, transition, e-signature, WES)? A readable copy or screenshots would settle it.
2. Is the owner's workbook identical to CSC's current download?
3. Do the question 34 checkboxes link to H3/J3 and H8/J8? Needs Microsoft Excel.
4. Where is the official current Work Experience Sheet?
5. How should an ongoing voluntary activity's "To" date be written?
6. How should unused table rows be marked N/A?
7. How should date and place of issuance share one cell?
8. May software fill the date on every page?
9. What should happen when text does not fit a cell?
10. Which continuation sheet numbering do agencies expect, given the Guide conflict?
