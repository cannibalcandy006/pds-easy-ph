# Field Mapping Review, revision 2 (awaiting owner approval)

## Status
**Not ready for final approval:** the question 34 checkboxes need a check in Microsoft Excel, which was not available. Everything else below is confirmed from the workbook's structure, not by viewing it in Excel.

The owner's mention of uploaded sample and screenshot files was noted, but no new files arrived. This review uses the original workbook and the assistant's own fake-data copy (not committed).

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

## 3. Decisions still needing approval
| Decision | Proposed |
|---|---|
| `C7` spouse columns, given one spouse | Leave empty |
| Parents (`C7` has no parent columns) | Keep on `C1` |
| N/A in unused rows | Once per empty section |
| Current job "To" | User types it, for example "Present" |
| Date on each page | One date copied to all used pages |
| Sworn date and oath officer | Leave blank |
| Entries beyond capacity | Block and warn |
| Encrypt the Room database too | No |
| Backup encryption detail | AES-256-GCM, PBKDF2-HMAC-SHA256 |
| Data model corrections below | Accept |

Already approved: Room, one spouse, repeated entries, encrypted backups, null vs "N/A", no WES for now, fully offline.

## 4. Data model corrections
- `filipino` and `dualCitizenship` are now `Boolean?`, so unanswered is null.
- The mother's maiden name has its own type without a name extension, because the form has none.
