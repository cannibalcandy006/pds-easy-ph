# PDS Compliance Gap Analysis

App reviewed at commit `84d0426` (database version 1). Source reading only; no code was changed.

## Milestone 2A update
Addressed on branch `milestone-2a`, awaiting review: **G1, G2, G3, G8**, and **G10** (the rule exists; the export that will use it does not). The tables below describe the app as of `84d0426`.

## Status by section
| Section | State | Main gaps |
|---|---|---|
| I. Personal Information | All fields present | Input behaviour (G8) |
| II. Family Background | All fields present | - |
| III. Education | All columns present | Missing levels not flagged (G2) |
| IV. Eligibility | All columns present | Wrong heading (G1) |
| V. Work Experience | All columns present | Heading omits the WES note; no order reminder (G7) |
| VI. Learning and Development | All columns present | No order reminder (G7) |
| VII. Voluntary Work | All columns present | Ongoing activity unresolved |
| VIII. Other Information | All three lists present | - |
| Questions 34-40 | All questions present | - |
| 41. References | All columns present | E-mail gets capitalised (G8) |
| 42. Declaration | ID, date, photo present | Oath text not shown (G3); photo (G5) |
| Work Experience Sheet | **Missing** | G4 |
| Excel / PDF export | **Missing** (not in this milestone) | G6 |

No official field on the four main pages or continuation sheets lacks a storage property. The unused C7 spouse columns are a one-spouse design decision.

## Gaps
| ID | Severity | Gap | Evidence | Suggested fix (not applied) |
|---|---|---|---|---|
| G1 | High | Item 27 heading uses the C9 continuation wording, leaving out barangay eligibility and driver's licence | `TableSections.kt` vs C2 B3 | Use the C2 wording |
| G2 | High | Review flags education only when the whole list is empty; a missing level is silent | `Review.kt` | Note each level with no row |
| G3 | High | The declaration the applicant swears to (C4 row 55) is never shown. The app gives only a general signing reminder, not "every page" | `FinalSections.kt` | Show the exact text and say every page needs signing |
| G4 | High | Work Experience Sheet, required for vacancy applications, is not supported | Guide p1, p3 | Obtain the official file first |
| G5 | Medium | Photo is copied as chosen: no 4.5 x 3.5 cm crop, camera metadata kept, "unfiltered" not mentioned | `Photos.kt` | Crop a copy, strip metadata, fix wording |
| G6 | Blocker for release | No export; question 34 checkboxes unverified | - | Verify in Excel, then build |
| G7 | Low | Nothing reminds the user to list work and L&D most recent first | `TableSections.kt` | Warn when out of order; do not reorder silently |
| G8 | Medium | Enter adds line breaks; text keyboard for numbers and dates; all plain text capitalised, including reference e-mail | `Fields.kt` | Single-line where appropriate; suitable keyboards |
| G9 | Medium | No warning when text is too long for its cell | - | Decide with export testing |
| G10 | Medium | Details typed under YES are kept after changing to NO | `FinalSections.kt` | Export details only when YES |
| G11 | Low | A "N/A" work row cannot express N/A for Y/N (`Boolean?`) | `Profile.kt` | Handle at export |

## Recommended data model changes
No change is needed to store the official four-page PDS.

1. **Work Experience Sheet** (after the official file is supplied): new tables linked to the profile. Additive migration, version 1 to 2.
2. **Photo:** keep the original and derive a cropped copy at export, or add a column for it.
3. **Export mapping:** keep cell addresses in the export layer, not the database. Record the template's SHA-256 and refuse an unknown template.
4. Keep "N/A" rows and text dates as they are.

## Compatibility risks for saved profiles
| Risk | Effect | Protection |
|---|---|---|
| Changing an entity without a migration | App cannot open the database | Migration plus schema file; never destructive fallback |
| No migration test yet | A faulty migration could lose data | Add one before version 2 |
| Renaming a property | Column rename; data lost if migrated wrongly | Do not rename; add columns |
| Renaming enum constants (`SexAtBirth`, `CivilStatus`, `CitizenshipMode`, `Level`, `OtherKind`) | Saved rows fail to load | Never rename |
| New length limits or formats | Old values truncated or rejected | Warn only; never rewrite stored text |
| Line breaks already saved (G8) | Broken layout on export | Clean at export |
| Changes to the country list | Saved country no longer matches | Match by name; keep old values |
| No backup feature | Uninstall or phone loss deletes everything | Build encrypted backup early |

This milestone changes documentation only, so saved profiles are unaffected.

## Recommended next milestone
**Milestone 2: form-accuracy fixes and data safety**, before export:
1. G1, G2, G3.
2. G8 and G10.
3. A migration test, then encrypted backup and restore.

In parallel, the owner verifies the question 34 checkboxes in Microsoft Excel (a computer shop or borrowed computer, using a blank form) and looks for a readable MC 05 and the official Work Experience Sheet. Export follows.
