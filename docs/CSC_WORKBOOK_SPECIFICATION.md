# CSC PDS Workbook Specification

## Source files (not committed)
| File | SHA-256 |
|---|---|
| CS Form No. 212 Revised 2026 Personal Data Sheet (.xlsx) | `2cafc6d54ad4a2fc950f81ddb3fa422f4c58ef6d9dcb4ef95b61e465935868ea` |
| Guide to Filling Up the PDS, Revised 2026 (.pdf, 5 pages) | `ba0ff790336e36b9c519f72935ffe4906544f873acfe7803e3dff0b5da0c0194` |

Method: openpyxl, raw OOXML/VML parsing, and a LibreOffice render (11 A4 pages). **Not opened in Microsoft Excel**, so visual layout is unverified against Excel.

Labels below are quoted as in the workbook, including its typos ("apppointed", "ORGANIZATIO").

## 1. Worksheet inventory (in order, all visible)
| # | Sheet name | Print area | Scale % | Margins L/R/T/B (in) | Purpose |
|---|---|---|---|---|---|
| 1 | `C1` | A1:N62 | 76 | .15/.12/.36/.12 | Personal, family, education (page 1 of 4) |
| 2 | `C2` | A2:M44 | 78 | .25/.25/.75/.75 | Eligibility, work (page 2) |
| 3 | `C3` | A1:K48 | 76 | .16/0/.35/0 | L&D, voluntary, other (page 3) |
| 4 | `C4` | A1:N71 | 86 | .16/0/.35/0 | Questions 34-42 (page 4) |
| 5 | `C5_L&D cont.` | A2:K51 | 65 | .16/0/.35/0 | L&D continuation |
| 6 | `C6_Work Exp cont.` | A2:M41 | 87 | .16/0/.35/0 | Work continuation |
| 7 | `C7_Family Background cont. ` (trailing space) | A2:L25 | 52 | .16/0/.35/0 | Family continuation |
| 8 | `C8_Educ. Background cont.` | none | 69 | .7/.7/.75/.75 | Education continuation |
| 9 | `C9_Elig cont.` | A2:K30 | default | .16/0/.35/0 | Eligibility continuation |
| 10 | `C10_Vol. Work cont.` | A1:K36 | 77 | .16/0/.35/0 | Voluntary work continuation |
| 11 | `C11_Other Info cont.` | A1:K36 | 77 | .16/0/.35/0 | Other information continuation |

All sheets: A4, portrait. No formulas, cell data validation, conditional formatting, sheet protection, headers/footers, manual page breaks or repeating rows/columns. "Page x of 4" is cell text.
Hidden: `C1` row 6, columns P-Q; `C4` rows 5 and 9; `C7` columns N-O.

## 2. Official fields
Types: T text, D date (dd/mm/yyyy), N number, S selection. "Cell" is the blank input area found next to the label. It is an inference until approved (see section 5).

### C1: I. Personal information
| Official label | Cell | Type |
|---|---|---|
| 1. SURNAME | D10:N10 | T |
| 2. FIRST NAME | D11:K11 | T |
| NAME EXTENSION (JR., SR) | label L11:M11; value position unresolved | T |
| MIDDLE NAME | D12:N12 | T |
| 3. DATE OF BIRTH | D13:F14 | D |
| 4. PLACE OF BIRTH | D15:F15 | T |
| 5. SEX AT BIRTH | checkboxes Male (link D16), Female (E16) | S |
| 6 CIVIL STATUS | Single (D17), Married (E17), Widowed (D18), Separated (E19), Other/s: (D20) | S |
| 7. HEIGHT (m) | D22 | N |
| 8. WEIGHT (kg) | D24 | N |
| 9. BLOOD TYPE | D25 | T |
| 10. UMID ID NO. | D27 | T |
| 11. PAG-IBIG ID NO. | D29 | T |
| 12. PHILHEALTH NO. | D31 | T |
| 13. PhilSys Card Number (PCN): | D32 | T |
| 14. TIN NO. | D33 | T |
| 15 AGENCY EMPLOYEE NO. | D34 | T |
| 16. CITIZENSHIP | Filipino (J13), Dual Citizenship (K13), by birth (L14), by naturalization (M14) | S |
| Pls. indicate country: | drop-down, selected index in J16, list Q11:Q217 | S |
| 17. RESIDENTIAL ADDRESS | House/Block/Lot No. I17, Street L17, Subdivision/Village I19, Barangay L19, City/Municipality I22, Province L22, ZIP CODE I24 | T |
| 18. PERMANENT ADDRESS | same parts: I25, L25, I27, L27, I29, L29, ZIP CODE I31 | T |
| 19. TELEPHONE NO. | I32 | T |
| 20. MOBILE NO. | I33 | T |
| 21. E-MAIL ADDRESS (if any) | I34 | T |

Captions sit **below** each address input line.

### C1: II. Family background
| Official label | Cell | Type |
|---|---|---|
| 22. SPOUSE'S SURNAME / FIRST NAME / MIDDLE NAME | D36 / D37 / D38 | T |
| NAME EXTENSION (spouse) | label G37; value position unresolved | T |
| OCCUPATION, EMPLOYER/BUSINESS NAME, BUSINESS ADDRESS, TELEPHONE NO. | D39, D40, D41, D42 | T |
| 23. NAME of CHILDREN / DATE OF BIRTH | rows 37-49 (13): I:L / M:N | T / D, repeated |
| 24. FATHER'S SURNAME / FIRST NAME / MIDDLE NAME | D44 / D45 / D46 | T |
| NAME EXTENSION (father) | label G45; value position unresolved | T |
| 25. MOTHER'S MAIDEN NAME: SURNAME / FIRST NAME / MIDDLE NAME | D48 / D49 / D50 | T |

### C1: 26. III. Educational background
Rows: ELEMENTARY 55, SECONDARY 56, VOCATIONAL / TRADE COURSE 57, COLLEGE 58, GRADUATE STUDIES 59.

| Official label | Column |
|---|---|
| NAME OF SCHOOL | D:F |
| BASIC EDUCATION/DEGREE/COURSE | G:I |
| PERIOD OF ATTENDANCE From / To (yyyy) | J / K |
| HIGHEST LEVEL/ UNITS EARNED (if not graduated) | L |
| YEAR GRADUATED | M |
| SCHOLARSHIP/ ACADEMIC HONORS RECEIVED | N |

Footer: SIGNATURE D61:I61, DATE L61.

### Repeated tables (C2, C3 and continuation sheets)
| Section | Columns in order | Main rows | Continuation rows |
|---|---|---|---|
| 27. Eligibility | name A:E, RATING F, DATE OF EXAMINATION / CONFERMENT G:H, PLACE I:K, LICENSE NUMBER L, Date of Validity M | `C2` 5-11 (7) | `C9` 5-28 (24): same, but A:E, F, G:H, I, J, K ("Valid Until") |
| 28. Work experience | From A:B, To C, POSITION TITLE D:F, DEPARTMENT / AGENCY / OFFICE / COMPANY G:I, MONTHLY SALARY J, SALARY/ JOB/ PAY GRADE K, STATUS OF APPOINTMENT L, GOV'T SERVICE (Y/ N) M | `C2` 18-41 (24) | `C6` 7-39 (33) |
| 29. L&D | TITLE A:D, From E, To F, NUMBER OF HOURS G, Type of L&D H, CONDUCTED/ SPONSORED BY I:K | `C3` 5-21 (17) | `C5` 6-49 (44) |
| 30. Voluntary work | NAME & ADDRESS OF ORGANIZATION A:D, From E, To F, NUMBER OF HOURS G, POSITION / NATURE OF WORK H:K | `C3` 27-35 (9) | `C10` 6-34 (29) |
| 31-33. Other information | SPECIAL SKILLS and HOBBIES A:B, NON-ACADEMIC DISTINCTIONS / RECOGNITION C:H, MEMBERSHIP IN ASSOCIATION/ORGANIZATIO I:K | `C3` 39-45 (7) | `C11` 4-34 (31) |

Signature/date rows: C2 row 43, C3 row 47, and the last row above the form number on each continuation sheet.

### Other continuation layouts
- `C7` rows 4-23 (20): A SPOUSE'S SURNAME, B MIDDLE NAME, C FIRST NAME (this order), D NAME EXTENSION, E OCCUPATION, F EMPLOYER/BUSINESS NAME, G BUSINESS ADDRESS, H TELEPHONE NO., I:K NAME of CHILDREN, L DATE OF BIRTH. No father or mother columns.
- `C8` rows 6-42 (37): A:C LEVEL, D:F school, G:I course, J From, K To, L highest level, M year graduated, N honors.

### C4: questions 34-42
Checkbox linked cells:

| Question (short reference; exact wording is on the sheet) | YES | NO |
|---|---|---|
| 34 a. related within the third degree | H3 | J3 |
| 34 b. within the fourth degree | H8 | J8 |
| 35 a. administrative offense | H13 | J13 |
| 35 b. criminally charged (plus Date Filed:, Status of Case/s:) | H18 | J18 |
| 36. convicted | H23 | J23 |
| 37. separated from service | H27 | J27 |
| 38 a. candidate in election | H31 | J31 |
| 38 b. resigned to campaign | H34 | J34 |
| 39. immigrant / permanent resident (country) | H37 | J37 |
| 40 a. indigenous group (specify) | H43 | J43 |
| 40 b. person with disability (ID No) | H45 | J45 |
| 40 c. solo parent (ID No) | H47 | J47 |

Each has a "give details / specify" line below it (T). Exact detail cells are unresolved.

| Official label | Cell | Type |
|---|---|---|
| 41. REFERENCES: NAME / OFFICE / RESIDENTIAL ADDRESS / CONTACT NO. AND/OR EMAIL | rows 52-54 (3): A:F / G / H:J | T, repeated |
| Government Issued ID: / ID/License/Passport No.: / Date/Place of Issuance: | D61 / D62 / D64 | T |
| Signature, Date Accomplished, Right Thumbmark, PHOTO, Person Administering Oath | boxes on the sheet; signature, thumbmark and oath are completed by people | image / D |

### Signature, date and other boxes
| Sheet | Signature area | Date cell |
|---|---|---|
| `C1` | D61:I61 | L61 |
| `C2` | D43:H43 | J43 |
| `C3` | C47:F47 | I47 |
| `C4` | G60:J62 (Signature, Sign inside the box) | G64 (Date Accomplished) |
| `C5` | C50:E50 | H50 |
| `C6` | D40:F40 | I40 |
| `C7` | C24:F24 | I24 |
| `C8` | D43:I43 | L43 |
| `C9` | D29:F29 | I29 |
| `C10` | C35:F35 | I35 |
| `C11` | C35:E35 | H35 |

Other `C4` items: PHOTO box (above the PHOTO caption at L56), Right Thumbmark (box above L65), "SUBSCRIBED AND SWORN to before me this ___" (A67, blank inside the sentence), Person Administering Oath (box above F69).
`C1` G15 reads "If holder of dual citizenship, please indicate the details." and L15 "Pls. indicate country:".

## 3. Guide rules
- Fill out by computer in the official Excel format. No blank entries; write N/A.
- Names: surname, first name, name extension, middle name. References: FIRST NAME, MI, SURNAME.
- Dates dd/mm/yyyy; education periods are years. Do not abbreviate names of schools, employers or courses.
- Salary/Job/Pay Grade format "00-0". Salary in figures.
- E-signature and date at the bottom of every page. Photo 4.5 x 3.5 cm, taken within 6 months.
- Work Experience Sheet (WES) is a required attachment for vacancy applications. **It is not in this workbook.**
- Print only the extra sheets that have entries.

## 4. Technical observations
- **The Guide's continuation sheet numbers disagree with the workbook.** Guide: C5 family, C6 education, C7 eligibility, C8 work, C9 voluntary, C10 L&D. Workbook: C5 L&D, C6 work, C7 family, C8 education, C9 eligibility, C10 voluntary. Only C11 matches. The workbook's own "Continue on sheet" notes agree with its tab names, and are followed here.
- Checkboxes and the country drop-down are legacy form controls (VML + ctrlProps), not cell values alone.
- `C4` option captions and the photo text are shapes over the cells.
- Unlinked True/False text exists at `C1` G6, I6 and `C4` H6.
- `C1` hidden column P lists civil statuses including "Solo Parent", but page 1 has no Solo Parent checkbox.
- `C2` N49 holds a stray backtick. `C4` H19 cell text includes "Don't Know".
- Children row 42 is not merged like the rows around it.

## 5. Unresolved questions
| # | Question | Proposed default until you decide |
|---|---|---|
| 1 | Where are name extensions typed (`C1` L11, G37, G45; labels share the space)? | None; needs a filled sample |
| 2 | Which cells take the details for Q34-40, Date Filed and Status of Case/s? | None; needs a filled sample |
| 3 | Do checkbox links H3/J3 belong to 34 a and H8/J8 to 34 b? The render is misaligned. | Yes; confirm in Excel |
| 4 | Where is the "Other/s:" civil status text typed? | None; needs a filled sample |
| 5 | With one spouse only, are the `C7` spouse columns left unused? | Leave unused |
| 6 | `C1` says parents continue on `C7`, but `C7` has no parent columns. | Parents stay on `C1` |
| 7 | What goes in "To" for a current job? | User types it, for example "Present" |
| 8 | N/A in every unused row, or once per empty section? | Once, in the first row |
| 9 | Should the app fill the date on each page? | One date, copied to all used pages |
| 10 | Sworn date and Person Administering Oath | Leave blank |
| 11 | More entries than the main plus continuation rows | Block and warn |
| 12 | Include the Work Experience Sheet (not in the workbook)? | Out of scope until supplied |
| 13 | Also encrypt the Room database, not only backups? | No; app-private storage, cloud backup off |

A sample filled in Microsoft Excel with fake data would settle 1-4.

## Appendix: formatting per sheet
Widths in Excel character units, heights in points; unlisted ones use the default. Exact per-cell borders and alignment stay in the official file, which export must reuse.

### `C1`
- Merged ranges: 171
- Column widths: A=2.4, B=13.6, C=6.0, D=18.7, E=6.3, F=5.6, G=10.0, H=9.1, I=9.4, J-K=7.7, L=11.4, M=9.3, N=10.7, O=14.0, P-Q=14.0, R=14.0
- Row heights: 1=2.25, 2=11.25, 3=40.95, 4=21.75, 5=11.25, 6=3, 7=12.75, 8=2.25, 9=16.5, 10=22.5, 11=22.5, 12=21.75, 13=24, 14=12, 15=24.75, 16=24.75, 17=15.75, 18=9, 19=5.25, 20=9.75, 21=9, 22=15.75, 23=8.25, 24=22.5, 25=15.75, 26=9, 27=15.75, 28=9, 29=15.75, 30=9.75, 31=24.75, 32=24.75, 33=24.75, 34=24.75, 35=16.5, 36=21, 37=21, 38=21, 39=21, 40=21, 41=21, 42=21, 43=21, 44=21, 45=21, 46=21, 47=21, 48=21, 49=21, 50=21, 51=15.75, 52=14.25, 53=19.5, 54=14.25, 55=28.5, 56=28.5, 57=28.5, 58=28.5, 59=28.5, 60=12, 61=27.75, 62=12, 63=13.8, 64=13.8, 65=27.6, 66=13.8, 67=13.8, 68=13.8, 69=13.8, 70=27.6, 71=13.8, 72=13.8, 73=13.8, 74=13.8, 75=13.8, 76=13.8, 77=13.8, 78=13.8, 79=13.8, 80=13.8, 81=13.8, 82=13.8, 83=13.8, 84=13.8, 85=13.8, 86=27.6, 87=13.8, 88=13.8, 89=13.8, 90=13.8, 91=13.8, 92=13.8, 93=13.8, 94=13.8, 95=13.8, 96=13.8, 97=13.8, 98=13.8, 99=13.8, 100=13.8, 101=13.8, 102=13.8, 103=13.8, 104=13.8, 105=13.8, 106=13.8, 107=13.8, 108=13.8, 109=13.8, 110=13.8, 111=13.8, 112=13.8, 113=13.8, 114=13.8, 115=13.8, 116=13.8, 117=13.8, 118=13.8, 119=13.8, 120=13.8, 121=13.8, 122=13.8, 123=13.8, 124=13.8, 125=13.8, 126=13.8, 127=13.8, 128=13.8, 129=27.6, 130=13.8, 131=13.8, 132=13.8, 133=13.8, 134=13.8, 135=13.8, 136=13.8, 137=13.8, 138=13.8, 139=13.8, 140=13.8, 141=13.8, 142=13.8, 143=13.8, 144=27.6, 145=13.8, 146=13.8, 147=13.8, 148=13.8, 149=13.8, 150=13.8, 151=13.8, 152=13.8, 153=13.8, 154=27.6, 155=13.8, 156=27.6, 157=13.8, 158=13.8, 159=13.8, 160=13.8, 161=13.8, 162=13.8, 163=13.8, 164=13.8, 165=13.8, 166=27.6, 167=13.8, 168=41.4, 169=13.8, 170=13.8, 171=27.6, 172=13.8, 173=13.8, 174=13.8, 175=13.8, 176=13.8, 177=13.8, 178=13.8, 179=13.8, 180=13.8, 181=27.6, 182=13.8, 183=13.8, 184=13.8, 185=13.8, 186=13.8, 187=13.8, 188=13.8, 189=13.8, 190=13.8, 191=13.8, 192=13.8, 193=13.8, 194=13.8, 195=13.8, 196=13.8, 197=13.8, 198=13.8, 199=13.8, 200=13.8, 201=27.6, 202=13.8, 203=13.8, 204=13.8, 205=13.8, 206=13.8, 207=13.8, 208=27.6, 209=27.6, 210=13.8, 211=13.8, 212=13.8, 213=13.8, 214=13.8, 215=13.8, 216=13.8, 217=13.8
- Fonts (text cells): Arial 11, Arial Narrow 8, Arial Narrow 8 italic, Arial 10, Arial Narrow 8 bold, Arial Narrow 11 bold italic
- Fills: indexed 22, theme 0 tint 0.00, indexed 9, FFEAEAEA
- Border styles: thin, medium

### `C2`
- Merged ranges: 113
- Column widths: A=3.3, B=6.3, C=9.7, D=10.6, E=7.0, F=12.9, G-H=6.9, I=17.6, J=8.4, K=10.3, L=11.1, M=8.0
- Row heights: 1=3, 2=18, 3=15, 4=25.5, 5=27, 6=27, 7=27, 8=27, 9=27, 10=27, 11=27, 12=22.2, 13=18, 14=12, 15=18, 16=15, 17=18.75, 18=24, 19=24, 20=24, 21=24, 22=24, 23=24, 24=24, 25=24, 26=24, 27=24, 28=24, 29=24, 30=24, 31=24, 32=24, 33=24, 34=24, 35=24.75, 36=24, 37=24, 38=24, 39=24, 40=24, 41=24, 42=24, 43=25.95, 44=14.4, 45=9.75, 46=27.75, 47=9
- Fonts (text cells): Arial Narrow 8, Arial Narrow 11 bold italic, Arial Narrow 7, Arial Narrow 8 bold italic, Arial Narrow 10 bold italic, Arial Narrow 6
- Fills: indexed 22, indexed 55, indexed 9
- Border styles: thin, medium

### `C3`
- Merged ranges: 77
- Column widths: A=3.7, B=30.6, C=3.3, D=20.7, E-G=10.3, H=11.3, I=3.0, J=4.6, K=26.3, L=3.7, M=4.7
- Row heights: 1=18, 2=18, 3=25.5, 4=13.5, 5=24.75, 6=24.75, 7=24.75, 8=24.75, 9=24.75, 10=24.75, 11=24.75, 12=24.75, 13=24.75, 14=24.75, 15=24.75, 16=24.75, 17=24.75, 18=24.75, 19=24.75, 20=24.75, 21=24.75, 22=13.8, 23=24, 24=24, 25=24.75, 26=24.75, 27=24.75, 28=24.75, 29=24.75, 30=24.75, 31=24.75, 32=24.75, 33=24.75, 34=24.75, 35=24.75, 36=13.8, 37=22.5, 38=33.75, 39=24.75, 40=24.75, 41=24.75, 42=24.75, 43=24.75, 44=24.75, 45=25.5, 46=11.25, 47=28.5, 48=12.6, 49=21
- Fonts (text cells): Arial Narrow 8, Arial Narrow 11 bold italic, Arial Narrow 8 bold italic, Arial Narrow 7, Arial Narrow 6, Arial 8 bold
- Fills: indexed 22, indexed 55, FFEAEAEA
- Border styles: thin, medium

### `C4`
- Merged ranges: 90
- Column widths: A-B=1.7, C=13.0, D=10.4, E=11.0, F=4.4, G=27.0, H=4.7, I=6.0, J=3.3, K=2.4, L=7.4, M=16.7, N=2.0
- Row heights: 1=3, 2=13.5, 3=14.4, 4=18, 5=3, 6=14.25, 7=3, 8=15.75, 9=3.75, 10=13.8, 11=14.25, 12=5.25, 13=18, 14=14.25, 15=14.25, 16=5.25, 17=6.75, 18=12.75, 19=14.25, 20=14.25, 21=14.25, 22=5.25, 23=18, 24=15, 25=15, 26=6, 27=14.25, 28=12, 29=11.25, 30=6, 31=18, 32=12, 33=6.75, 34=14.25, 35=14.25, 36=4.5, 37=18, 38=12, 39=14.25, 40=6, 41=38.4, 42=0.75, 43=13.5, 44=15, 45=13.5, 46=15, 47=13.5, 48=12, 49=6.75, 50=23.25, 51=18, 52=24, 53=24, 54=24, 55=39.75, 56=13.5, 57=13.5, 58=7.5, 59=8.25, 60=32.7, 61=20.25, 62=9, 63=12, 64=10.5, 65=12.75, 66=8.25, 67=28.5, 68=53.25, 69=18, 70=11.25, 71=10.5
- Fonts (text cells): Arial Narrow 10, Arial Narrow 8, Arial Narrow 10 bold, Arial 10, Arial Narrow 7, Arial 8
- Fills: indexed 22, theme 0 tint 0.00, FFEAEAEA, indexed 55
- Border styles: thin, medium

### `C5_L&D cont.`
- Merged ranges: 100
- Column widths: A=3.7, B=30.6, C=3.3, D=41.3, E-G=10.3, H=11.3, I=3.0, J=4.6, K=26.3, L=3.7, M=4.7
- Row heights: 1=3, 2=18, 3=18, 4=25.5, 5=13.5, 6=25.5, 7=25.5, 8=25.5, 9=25.5, 10=25.5, 11=25.5, 12=25.5, 13=25.5, 14=25.5, 15=25.5, 16=25.5, 17=25.5, 18=25.5, 19=25.5, 20=25.5, 21=25.5, 22=25.5, 23=25.5, 24=25.5, 25=25.5, 26=25.5, 27=25.5, 28=25.5, 29=25.5, 30=25.5, 31=25.5, 32=25.5, 33=25.5, 34=25.5, 35=25.5, 36=25.5, 37=25.5, 38=25.5, 39=25.5, 40=25.5, 41=25.5, 42=25.5, 43=25.5, 44=25.5, 45=25.5, 46=25.5, 47=25.5, 48=25.5, 49=25.5, 50=18.45, 51=11.4, 52=30, 53=30, 54=30, 55=30, 56=30, 57=30, 58=30, 59=30, 60=24.75, 61=24.75, 62=24.75, 63=24.75, 64=24.75, 65=24.75, 66=24.75, 67=24.75, 68=24.75, 69=24.75, 70=24.75, 71=24.75, 72=24.75, 73=24.75, 74=24.75, 75=24.75, 76=24.75, 77=24.75, 78=24.75, 79=24.75, 80=24.75, 81=24.75, 82=24.75, 83=24.75, 84=24.75, 85=24.75, 86=24.75, 87=24.75, 88=24.75, 89=24.75, 90=24.75, 91=24.75, 92=24.75, 93=24.75, 94=24.75, 95=24.75, 96=24.75, 97=24.75, 98=24.75, 99=24.75, 100=24.75, 101=24.75, 102=24.75, 103=24.75, 104=24.75, 105=24.75, 106=24.75, 107=24.75, 108=24.75, 109=24.75, 110=24.75, 111=24.75, 112=24.75, 113=24.75, 114=24.75, 115=24.75, 116=24.75, 117=24.75, 118=24.75, 119=24.75, 120=24.75, 121=24.75, 122=24.75, 123=24.75, 124=24.75, 125=24.75, 126=24.75, 127=24.75, 128=24.75, 129=24.75, 130=24.75, 131=24.75, 132=24.75, 133=20.4
- Fonts (text cells): Arial Narrow 8, Arial Narrow 11 bold italic, Arial Narrow 7, Arial 8 bold, Arial Narrow 7 italic
- Fills: indexed 22, FFEAEAEA, indexed 55
- Border styles: thin, medium

### `C6_Work Exp cont.`
- Merged ranges: 114
- Column widths: A=3.3, B=6.3, C=9.7, D=10.6, E=7.0, F=12.9, G-H=6.9, I=17.6, J=8.4, K=9.3, L=11.1, M=8.0
- Row heights: 1=1.2, 2=18, 3=13.8, 4=25.5, 5=27, 6=27, 7=25.5, 8=25.5, 9=25.5, 10=25.5, 11=25.5, 12=25.5, 13=25.5, 14=25.5, 15=25.5, 16=25.5, 17=25.5, 18=25.5, 19=25.5, 20=25.5, 21=25.5, 22=25.5, 23=25.5, 24=25.5, 25=25.5, 26=25.5, 27=25.5, 28=25.5, 29=25.5, 30=25.5, 31=25.5, 32=25.5, 33=25.5, 34=25.5, 35=25.5, 36=25.5, 37=25.5, 38=25.5, 39=25.5, 40=18.45, 59=25.2
- Fonts (text cells): Arial Narrow 8, Arial Narrow 11 bold italic, Arial Narrow 7, Arial Narrow 10 bold italic, Arial Narrow 6, Arial 7 bold
- Fills: indexed 22, indexed 55, FFEAEAEA, indexed 9
- Border styles: thin, medium

### `C7_Family Background cont. `
- Merged ranges: 27
- Column widths: A=22.0, B=17.7, C=18.7, D=14.6, E=15.6, F=29.1, G=19.6, H=18.7, I=7.7, J=11.4, K=9.3, L=13.3, M=14.0, N-O=14.0, P=14.0
- Row heights: 1=2.25, 2=21, 3=58.95, 4=42.45, 5=42.45, 6=42.45, 7=42.45, 8=42.45, 9=42.45, 10=42.45, 11=42.45, 12=42.45, 13=42.45, 14=42.45, 15=42.45, 16=42.45, 17=42.45, 18=42.45, 19=42.45, 20=42.45, 21=42.45, 22=42.45, 23=42.45, 24=42.45, 25=10.95, 26=42.45, 27=24.6, 28=24.6, 29=24.6, 30=24.6, 31=24.6, 32=24.6, 33=24.6, 34=24.6, 35=24.6, 36=24.6, 37=24.6, 38=24.6, 39=24.6, 40=24.6, 41=24.6, 42=24.6, 43=24.6, 44=24.6, 45=24.6, 46=24.6, 47=24.6, 48=24.6, 49=0.6, 50=24.6, 51=24.6, 52=24.6, 53=24.6, 54=24.6, 55=24.6, 56=24.6, 57=24.6, 58=24.6, 59=24.6, 60=16.2, 61=24.6, 62=24.6, 63=24.6, 64=24.6, 65=24.6, 66=24.6, 67=24.6, 68=24.6, 69=24.6, 70=24.6, 71=24.6, 72=24.6, 73=24.6, 74=24.6, 75=24.6, 76=24.6, 77=24.6, 78=24.6, 79=24.6, 80=24.6, 81=24.6, 82=24.6, 83=24.6, 84=24.6, 85=24.6, 86=24.6, 87=24.6, 88=24.6, 89=24.6, 90=24.6, 91=24.6, 92=24.6, 93=24.6, 94=24.6, 95=24.6, 98=13.8, 99=13.8, 100=13.8, 101=27.6, 102=13.8, 103=27.6, 104=13.8, 105=13.8, 106=13.8, 107=13.8, 108=13.8, 109=13.8, 110=13.8, 111=13.8, 112=13.8, 113=27.6, 114=13.8, 115=41.4, 116=13.8, 117=13.8, 118=27.6, 119=13.8, 120=13.8, 121=13.8, 122=13.8, 123=13.8, 124=13.8, 125=13.8, 126=13.8, 127=13.8, 128=27.6, 129=13.8, 130=13.8, 131=13.8, 132=13.8, 133=13.8, 134=13.8, 135=13.8, 136=13.8, 137=13.8, 138=13.8, 139=13.8, 140=13.8, 141=13.8, 142=13.8, 143=13.8, 144=13.8, 145=13.8, 146=13.8, 147=13.8, 148=27.6, 149=13.8, 150=13.8, 151=13.8, 152=13.8, 153=13.8, 154=13.8, 155=27.6, 156=27.6, 157=13.8, 158=13.8, 159=13.8, 160=13.8, 161=13.8, 162=13.8, 163=13.8, 164=13.8
- Fonts (text cells): Arial 11, Arial Narrow 9, Arial Narrow 11 bold italic, Arial Narrow 8, Arial 9 bold, Arial 7 italic
- Fills: theme 0 tint 0.00, indexed 55, indexed 22, FFEAEAEA
- Border styles: thin, medium, thick

### `C8_Educ. Background cont.`
- Merged ranges: 124
- Column widths: L=13.3
- Row heights: 1=3, 2=14.4, 3=12.45, 4=12.45, 5=42, 6=25.95, 7=25.95, 8=25.95, 9=25.95, 10=25.95, 11=25.95, 12=25.95, 13=25.95, 14=25.95, 15=25.95, 16=25.95, 17=25.95, 18=25.95, 19=25.95, 20=25.95, 21=25.95, 22=25.95, 23=25.95, 24=25.95, 25=25.95, 26=25.95, 27=25.95, 28=25.95, 29=25.95, 30=25.95, 31=25.95, 32=25.95, 33=25.95, 34=25.95, 35=25.95, 36=25.95, 37=25.95, 38=25.95, 39=25.95, 40=25.95, 41=25.95, 42=25.95, 43=18.6, 44=15
- Fonts (text cells): Arial Narrow 8, Arial Narrow 11 bold italic, Arial Narrow 7, Arial 7, Arial 8 bold, Arial Narrow 7 italic
- Fills: theme 0 tint 0.00, indexed 22, FF969696
- Border styles: thin, medium

### `C9_Elig cont.`
- Merged ranges: 60
- Column widths: A=3.3, B=6.3, C=9.7, D=10.6, E=7.0, F=12.7, G-H=6.7, I=17.6, J=11.3, K=11.4
- Row heights: 1=3, 2=18, 3=15, 4=31.95, 5=25.5, 6=25.5, 7=25.5, 8=25.5, 9=25.5, 10=25.5, 11=25.5, 12=25.5, 13=25.5, 14=25.5, 15=25.5, 16=25.5, 17=25.5, 18=25.5, 19=25.5, 20=25.5, 21=25.5, 22=25.5, 23=25.5, 24=25.5, 25=25.5, 26=25.5, 27=25.5, 28=25.5, 29=18.45, 30=13.95, 31=30, 32=30, 33=30, 34=30, 35=30, 36=30, 37=30, 38=30, 39=30, 40=30, 41=30, 42=30, 43=30, 44=30, 45=30, 46=30, 47=30, 48=30, 49=30, 50=26.4, 51=15.6, 52=26.4, 53=26.4, 54=26.4, 55=26.4, 56=26.4, 57=26.4, 58=26.4, 59=27.75, 60=12.6, 61=26.4, 62=26.4, 63=26.4, 64=26.4, 65=26.4, 66=26.4, 67=26.4, 68=26.4, 69=26.4, 70=26.4, 71=26.4, 72=26.4, 73=26.4, 74=26.4, 75=26.4, 76=26.4, 77=26.4, 78=26.4, 79=26.4, 80=26.4, 81=26.4, 82=26.4, 83=26.4, 84=26.4, 85=26.4, 86=26.4, 87=26.4, 88=26.4, 89=26.4, 90=26.4, 91=26.4, 92=26.4, 93=26.4, 94=26.4, 95=26.4, 96=26.4, 97=26.4, 98=26.4, 99=26.4, 100=26.4, 101=26.4, 102=26.4, 103=26.4, 104=26.4, 105=26.4, 106=26.4, 107=26.4, 108=26.4, 109=26.4, 110=26.4, 111=26.4
- Fonts (text cells): Arial Narrow 8, Arial Narrow 11 bold italic, Arial 8 bold, Arial Narrow 7 italic
- Fills: indexed 22, indexed 55, FFEAEAEA
- Border styles: thin, medium

### `C10_Vol. Work cont.`
- Merged ranges: 69
- Column widths: A=3.7, B=30.6, C=3.3, D=20.7, E-G=10.3, H=11.3, I=3.0, J=4.6, K=26.3, L=3.7, M=4.7
- Row heights: 1=3, 2=22.5, 3=15, 4=11.25, 5=13.5, 6=25.5, 7=25.5, 8=25.5, 9=25.5, 10=25.5, 11=25.5, 12=25.5, 13=25.5, 14=25.5, 15=25.5, 16=25.5, 17=25.5, 18=25.5, 19=25.5, 20=25.5, 21=25.5, 22=25.5, 23=25.5, 24=25.5, 25=25.5, 26=25.5, 27=25.5, 28=25.5, 29=25.5, 30=25.5, 31=25.5, 32=25.5, 33=25.5, 34=25.5, 35=18.45, 36=12.6, 37=27.75, 38=27.75, 39=27.75, 40=27.75, 41=27.75, 42=27.75, 43=27.75, 44=27.75, 45=27.75, 46=27.75, 47=27.6, 48=27.75, 49=27.75, 50=27.75, 51=16.95, 52=27.75, 53=27.75, 54=27.75, 55=27.75, 56=27.75, 57=27.75, 58=27.75, 59=27.75, 60=13.95, 61=27.75, 62=27.75, 63=27.75, 64=27.75, 65=27.75, 66=27.75, 67=27.75, 68=27.75, 69=27.75, 70=27.75, 71=3
- Fonts (text cells): Arial Narrow 8, Arial Narrow 11 bold italic, Arial Narrow 6, Arial 8 bold, Arial Narrow 7 italic
- Fills: indexed 22, indexed 55, FF969696, FFEAEAEA
- Border styles: thin, medium

### `C11_Other Info cont.`
- Merged ranges: 103
- Column widths: A=3.7, B=30.6, C=3.3, D=20.7, E-G=10.3, H=11.3, I=3.0, J=4.6, K=26.3, L=3.7, M=4.7
- Row heights: 1=3, 2=22.5, 3=33.75, 4=25.5, 5=25.5, 6=25.5, 7=25.5, 8=25.5, 9=25.5, 10=25.5, 11=25.5, 12=25.5, 13=25.5, 14=25.5, 15=25.5, 16=25.5, 17=25.5, 18=25.5, 19=25.5, 20=25.5, 21=25.5, 22=25.5, 23=25.5, 24=25.5, 25=25.5, 26=25.5, 27=25.5, 28=25.5, 29=25.5, 30=25.5, 31=25.5, 32=25.5, 33=25.5, 34=25.5, 35=18.45, 36=13.2, 37=30, 38=30, 39=30, 40=30, 41=30, 42=30, 43=30, 44=30, 45=30, 46=30, 47=30, 48=30, 49=30, 50=25.2, 51=25.2, 52=25.2, 53=25.2, 54=25.2, 55=25.2, 56=25.2, 57=25.2, 58=25.2, 59=24
- Fonts (text cells): Arial Narrow 11 bold italic, Arial Narrow 8, Arial 8 bold, Arial Narrow 7 italic
- Fills: indexed 22, indexed 55, FFEAEAEA
- Border styles: thin, medium
