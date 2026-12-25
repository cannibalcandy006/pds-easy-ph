# Field Mapping Review (awaiting owner approval)

Evidence: a copy of the official workbook filled with fake data, plus cell borders, shading and checkbox anchors in the file. Rendered in LibreOffice only. **Nothing has been checked in Microsoft Excel.** The sample is not committed.

## Supported by the workbook's own structure
| Field | Cell | Evidence |
|---|---|---|
| Name extension, own | N11 | White input cell beside shaded label L11:M11 |
| Name extension, spouse | H37 | White cell beside shaded label G37 |
| Name extension, father | H45 | White cell beside shaded label G45 |
| Civil status Other/s text | E20:F21 | Blank merged cell beside the Other/s checkbox |
| 34 a details | I6:M6 | Ruled line under "If Yes, give details" |
| 34 b details | I11:M11 | Ruled line under the second details label |
| 35 a details | I15:M15 | Ruled line |
| 35 b details | L19:M19 | Ruled line |
| Date Filed | L20:M20 | Ruled line beside label |
| Status of Case/s | L21:M21 | Ruled line beside label |
| 36 details | I25:M25 | Ruled line |
| 37 details | I29:M29 | Ruled line |
| 38 a details | L32:M32 | Ruled line |
| 38 b details | L35:M35 | Ruled line |
| 39 country | I39:M39 | Ruled line |
| 40 a specify | M44 | Ruled line |
| 40 b ID No | M46 | Ruled line |
| 40 c ID No | M48 | Line in render; same pattern as 40 a and b |

## Unresolved
| Item | Proposed | Why still open |
|---|---|---|
| Question 34 checkboxes | 34 a = H3 (YES) / J3 (NO); 34 b = H8 / J8 | Anchors put the first pair at rows 2-3 and the second at rows 7-10, level with a and b by order. In LibreOffice the H3 tick does not show although it is set like the others, and the second NO caption is missing. |

## To confirm in Microsoft Excel
1. Fake text appears in the intended places on pages 1 and 4.
2. Every YES box is ticked, including the top one for question 34.
3. Question 34 pairs line up with a and b.
