# Phase 4 Test Plan (physical device)

Fictional sample: SAMPLE, JUAN, JR., FAKE; date 01/01/2000; ID numbers 000.
Mark each case Pass or Fail.

| # | Steps | Expected | Result |
|---|---|---|---|
| 1 | Install and open | Home screen with test version; no crash | |
| 2 | New profile "Test A", go back, New profile "Test B" | Both listed | |
| 3 | Type a different surname in A and B; reopen each | Each keeps only its own data | |
| 4 | Rename A to "Test A2", open it | Title shows the new name | |
| 5 | Delete B, tap Cancel; delete again, confirm | Kept after Cancel; removed after Delete; A unchanged | |
| 6 | Type in a field and watch the top right | "Saving…" then "Saved" | |
| 7 | Type, then immediately press Home; swipe the app away; reopen | Text is there | |
| 8 | Restart the phone; open the app | Profiles and data are there | |
| 9 | Edit and clear saved values; reopen | Changes kept; cleared fields are empty | |
| 10 | Turn on airplane mode and repeat 6 and 7 | Works the same | |
| 11 | I. Personal: fill all fields; type 01012000 as a date | Becomes 01/01/2000 | |
| 12 | Civil status Other/s; Dual Citizenship, by birth, pick a country | Extra fields appear; country is searchable | |
| 13 | Copy residential address, then again after changing permanent | Copies; second time asks first | |
| 14 | II. Family: spouse, 3 children, parents | Kept in order after reopening | |
| 15 | Move a child up and down; Remove, Cancel; Remove, confirm | Order changes; removed only after confirming | |
| 16 | III. Education: each level, and two College entries | All kept under their level | |
| 17 | IV. Eligibility: 2 entries | Kept after reopening | |
| 18 | V. Work: entry with To = Present, GOV'T SERVICE Y; grade 24-2 | No warning | |
| 19 | VI and VII: 2 entries each | Kept after reopening | |
| 20 | VIII: skills, distinctions, memberships | Each list kept separately | |
| 21 | Questions 34-40: YES with details, then NO, then YES | Details field follows YES and keeps its text | |
| 22 | Question 35 b = YES | Details, Date Filed and Status of Case/s appear | |
| 23 | 41. References: add 3 | "Add reference" is disabled, with a message | |
| 24 | 42: fill ID, Date of Issuance and Place of Issuance | Both kept separately | |
| 25 | Add a photo; reopen; rotate the phone; change it; remove it | Shown upright; removal asks first | |
| 26 | Enter Date Accomplished in 42, open Review draft | Same date there; editing it updates 42 | |
| 27 | Enter 31/02/2000, From later than To, bad e-mail | Warnings shown; draft still saves | |
| 28 | Review draft > Open section; tap N/A on an empty field | Opens the section; field reads N/A and is not flagged | |
| 29 | Open the keyboard on the last field of a long section | Field stays visible | |
| 30 | Large font size and dark mode | Readable; buttons reachable | |
| 31 | Install a newer test APK over this one | Data is kept | |

Other table limits (children 33, eligibility 31, work 57, L&D 61, voluntary 38, other 38 each,
education 37 extra rows) use the same control as case 23 and need not be typed out on the phone.
Only the education rule has its own unit test.
