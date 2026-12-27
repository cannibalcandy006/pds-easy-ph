# Current status (27 December 2026)

## Branches and pull requests
| Ref | Commit | State |
|---|---|---|
| `main` | `e51abec` | Includes PR #1 (Milestone 2A, merged 26 December) and `CLAUDE.md` |
| `milestone-2b` | `d1b6b7c` | PR #2, open draft, not merged |
| `poc/page4-pdf` | `18452f5` | Page 4 trial; no pull request |
| `milestone-2a` | `215a4d7` | Merged through PR #1 |
| `docs/ai-workspace` | this branch | This documentation; draft pull request |

No GitHub Release exists.

## Verified results
| Item | Result |
|---|---|
| Milestone 2A on a Galaxy A23 4G, Build #31 | Tested, as reported by the owner and recorded on `milestone-2b` |
| Milestone 2B, commit `d1b6b7c` | CI run 52054308547 passed: 125 tests, lint, no-internet and schema checks |
| Milestone 2B test APK, Build #53 | Built (run 52054304031). Phone results below |
| Page 4 trial, commit `18452f5` | [Run 52119844183](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183) passed: build, lint, layout tests, 4 instrumented tests on Android 8.0 and 14 emulators |
| Page 4 PDF trial on a device | **Not yet installed or tested on either the Samsung or the Huawei** |

### Build #53 backup and cross-device restore (reported by the owner, 27 December 2026)
| Check | Result |
|---|---|
| Create a backup on the Samsung Galaxy A23 | Succeeded |
| Transfer the backup to the Huawei MatePad SE 10.4 | Done |
| Restore on the MatePad | All profiles and information restored |
| Original profiles on the Samsung | Intact |
| Photo attachments | **Not tested**: the backup had none |

Not reported: wrong password, restoring the same file twice, edited-profile "(restored)" copies, cancelling or rotating,
and USB or cloud storage. The app build on the MatePad was not separately stated.

The emulators used a made-up background page, not the CSC template. Desktop previews of the trial layout are not
output of the app.

Trial APK size: 10,296,694 bytes with PdfBox-Android, 1,212,256 without (difference about 9.1 MB). Output size,
rendering quality, text extraction, speed, memory and printing on real hardware are unknown.

## Waiting for the owner
1. Say whether to build the requested restore feature into the page 4 test app (proposed; not started).
2. Install and run the page 4 trial and send the results.
3. Finish any remaining backup checks, including photos, and decide about PR #2.
4. Review this documentation pull request.

## Open questions

### Official requirements
1. What does MC No. 05 itself say (effectivity, transition, e-signature, Work Experience Sheet)?
2. Is the owner's workbook identical to CSC's current download?
3. Do the question 34 checkboxes link to the expected cells? **Blocks Excel export.**
4. Where is the official Work Experience Sheet?
5. How should an ongoing voluntary activity's "To" date be written, and unused table rows marked?
6. How should date and place of issuance share one cell?
7. What should happen when text does not fit? In the trial, a full detail line holds only about 60 characters at 6 pt.
8. May software fill the date of accomplishment on each page?
9. Which continuation sheet numbering applies? The Guide and the workbook disagree, as they do on the order of
   sections VI and VII.

### Product and technical
10. Method D or Method C, or neither? Which file is the submission file: Excel, PDF or both?
11. Is the provisional PDF template acceptable for printing all 11 pages?
12. How will the photo be cropped and sized?
13. May unanswered fields be exported as a draft? No decision is recorded.
14. Release signing, distribution and versioning are undecided.
15. The repository has no licence file. Is that intended?

### Inconsistencies still open
| # | Inconsistency |
|---|---|
| A | `main` is described as protected, but GitHub shows **no branch protection and no rulesets** |
| B | `docs/DEVICE_TESTING_GUIDE.md` on `main` still says the Milestone 2A checks await a test APK |
| C | `docs/PDS_COMPLIANCE_GAP_ANALYSIS.md` describes commit `84d0426`; G1, G2, G3, G8 and G10 have since been addressed |
| D | Other boxes in the approval checklist of `docs/FIELD_MAPPING_REVIEW.md` are still unticked although work moved on |
| E | An earlier code audit was delivered in chat and is not stored in the repository |
| F | `check.yml` differs on `poc/page4-pdf`, and the trial workflow has a push trigger whose jobs are all skipped |
| G | `milestone-2b` documents still say backup was not tried on a real phone or has no test APK |
| H | This pull request and PR #2 both edit `README.md` and `docs/CHANGELOG.md`; a trial merge shows conflicts in both |

### Corrected in this pull request
Outdated statements in `README.md` and `docs/CHANGELOG.md`, and signing-date wording in three `docs/` files.
