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
| Milestone 2B test APK, Build #53 | Built (run 52054304031). **No phone test results reported** |
| Page 4 trial, commit `18452f5` | [Run 52119844183](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183) passed: build, lint, layout tests, 4 instrumented tests on Android 8.0 and 14 emulators |
| Page 4 trial on the phone | **Not run yet** |

The emulators used a made-up background page, not the CSC template. Desktop previews of the trial layout are not
output of the app.

Trial APK size: 10,296,694 bytes with PdfBox-Android, 1,212,256 without (difference about 9.1 MB). Output size,
rendering quality, text extraction, speed, memory and printing on real hardware are unknown.

## Waiting for the owner
1. Run the page 4 trial and send the results.
2. Test Build #53 and decide about PR #2.
3. Review this documentation pull request.

## Open questions

### Official requirements
1. What does MC No. 05 itself say (effectivity, transition, e-signature, Work Experience Sheet)?
2. Is the owner's workbook identical to CSC's current download?
3. Do the question 34 checkboxes link to the expected cells? **Blocks Excel export.**
4. Where is the official Work Experience Sheet?
5. How should an ongoing voluntary activity's "To" date be written, and unused table rows marked?
6. How should date and place of issuance share one cell?
7. What should happen when text does not fit? In the trial, a full detail line holds only about 60 characters at 6 pt.
8. Which continuation sheet numbering applies? The Guide and the workbook disagree, as they do on the order of
   sections VI and VII.

### Product and technical
9. Method D or Method C, or neither? Which file is the submission file: Excel, PDF or both?
10. Is the provisional PDF template acceptable for printing all 11 pages?
11. How will the photo be cropped and sized?
12. May unanswered fields be exported as a draft? No decision is recorded.
13. Release signing, distribution and versioning are undecided.
14. The repository has no licence file. Is that intended?

### Inconsistencies found
| # | Inconsistency |
|---|---|
| A | `main` is described as protected, but GitHub shows **no branch protection and no rulesets** |
| B | `README.md` on `main` says the app was never tested on a phone and that backup is not implemented; `docs/CHANGELOG.md` calls Milestone 2A "under review". `milestone-2b` has newer text |
| C | `docs/FIELD_MAPPING_REVIEW.md` proposes copying the signing date to every page. The owner later decided not to do that without an official instruction |
| D | The same file's approval checklist is still unticked although work moved on |
| E | `docs/PDS_COMPLIANCE_GAP_ANALYSIS.md` describes commit `84d0426`; G1, G2, G3, G8 and G10 have since been addressed |
| F | `README.md` says no PDF output until the official workbook is added. The workbook was supplied but is not committed, and only the separate trial produces PDFs |
| G | An earlier code audit was delivered in chat and is not stored in the repository |
| H | `check.yml` differs on `poc/page4-pdf`, and the trial workflow has a push trigger whose jobs are all skipped |

These are recorded, not fixed: this task changes only `.ai/`.
