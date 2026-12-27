# Field Mapping Review, revision 4 (awaiting owner approval)

## Status
**Export-blocking: the question 34 checkboxes are not verified.** Excel export must not be released until all four are visually verified. The other mappings are confirmed from the workbook's structure, not by viewing it in Excel.

This review uses the original workbook and the assistant's own fake-data copy (not committed). No owner-supplied sample or screenshots were received.

## 1. Confirmed mappings (workbook structure)
Checked in the original: each target is blank, the sheet is unprotected, and it has a ruled bottom line.

| Field | Cell | Extra evidence |
|---|---|---|
| Name extension, own | N11 | White cell beside shaded label L11:M11 |
| Name extension, spouse | H37 | White cell beside shaded label G37 |
| Name extension, father | H45 | White cell beside shaded label G45 |
| Civil status Other/s | E20:F21 | Merged blank cell beside the Other/s checkbox |
| 34 a details | I6:M6 | Line under its details label |
| 34 b details | I11:M11 | Merged line. The underscores in H10 are label text, not the input cell |
| 35 a details | I15:M15 | |
| 35 b details | L19:M19 | |
| Date Filed | L20:M20 | |
| Status of Case/s | L21:M21 | |
| 36 | I25:M25 | |
| 37 | I29:M29 | |
| 38 a | L32:M32 | |
| 38 b | L35:M35 | |
| 39 country | I39:M39 | |
| 40 a specify | M44 | |
| 40 b ID No | M46 | |
| 40 c ID No | M48 | |

In the fake-data render each tagged value sat at the location above.

## 2. Unresolved: question 34 checkboxes
Proposed, **not verified**: 34 a = H3 (YES) / J3 (NO); 34 b = H8 (YES) / J8 (NO).

| Item | Vertical position (points from top of sheet) |
|---|---|
| Stem text, rows 2-3 | 3-31 |
| Boxes linked to H3 and J3 | 14-30 |
| Text "a. within the third degree?", row 6 (details line I6) | 49-63 |
| Text "b. within the fourth degree", row 8 | 66-82 |
| Boxes linked to H8 and J8 | 66-84 |

- The second pair is level with "b.".
- The first pair is level with the question stem, above "a.". Assigning it to "a." rests on order and on its details line I6.
- LibreOffice test, one box ticked at a time: J3, H8 and J8 show a tick. **H3 shows no change**, although its stored data matches the others. Cause unknown.

**Excel check:** tick each of the four boxes and confirm that H3, J3, H8 and J8 change to TRUE in turn, that every tick is visible, and where each pair sits.

## 3. Approved decisions
- Room database; fully offline.
- One spouse; `C7` spouse columns stay empty; parents stay on `C1`.
- Repeated entries as the workbook allows; warn and prevent entries beyond capacity.
- Unanswered is null; "N/A" only when the field is genuinely not applicable. Never written automatically.
- "Present" for ongoing employment.
- Unanswered citizenship stays blank; no name extension for the mother's maiden name.
- AES-256 encrypted, password-protected backups.
- Oath section left blank for the user to complete.
- Work Experience Sheet out of scope until its official form is supplied.
- Official layout and formatting preserved.

## 4. What the official Guide says
- "Do not leave blank entries. Put N/A if not applicable." So the app must warn about unanswered fields before export, and must not fill them itself.
- Each page must bear the e-signature/digital certificate and the date of accomplishment at the bottom. This confirms a date on every page. It does not say whether software may fill it in.
- The Guide does not say how to treat unused rows in a table.

## 5. Final outstanding approval checklist
- [ ] Field mapping (section 1)
- [ ] Data model, revision 4
- [x] Signing date: not copied automatically unless the owner explicitly approves it and a verified official requirement supports it (owner, 27 December 2026). The Guide requires a date on every page but does not say software may fill it in. This replaces the earlier proposal to copy it.
- [ ] Unused table rows: N/A entered by the user in the first row of an empty section? (proposed)
- [ ] Unanswered fields at export: warn but allow a draft? (proposed)
- [ ] Database itself not encrypted, only backups? (proposed)
- [ ] Excel verification of question 34 (blocks Excel export release)
- [ ] Explicit authorization to start Phase 3
