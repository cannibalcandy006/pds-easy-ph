# Current status (28 December 2026)

Branch, pull request and CI facts below were read from GitHub on 28 December 2026.

## Branches and pull requests
| Ref | Commit | State |
|---|---|---|
| `main` | `e51abec` | Includes PR #1 (Milestone 2A, merged 26 December) and `CLAUDE.md` |
| `milestone-2b` | `d1b6b7c` | [PR #2](https://github.com/cannibalcandy006/pds-easy-ph/pull/2), open draft, merges cleanly into `main` |
| `docs/ai-workspace` | see PR #3 for the head (previous update `8b7ee33`) | [PR #3](https://github.com/cannibalcandy006/pds-easy-ph/pull/3), open draft, documentation only |
| `poc/page4-pdf` | `18452f5` | Page 4 trial; no pull request; not to be merged as is |
| `milestone-2a` | `215a4d7` | Merged through PR #1 |

No GitHub Release or tag exists. PR #2 and PR #3 had no comments or reviews posted on GitHub; ChatGPT's findings
reach Claude through the owner and are tracked in [HANDOFF.md](HANDOFF.md).

### Branch protection
**`main` is not protected.** The repository has no rulesets, and no branch has branch protection. The rules against
merging without approval or rewriting history are working agreements only; GitHub does not enforce them.
Turning protection on is the owner's decision.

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
| Photo attachments, in this first report | Not tested: the backup had none |

### Restored photo not displayed (reported by the owner later on 27 December 2026)
**Open. Cause not confirmed.** After a restore on the MatePad, a profile still showed **Change photo** and **Remove**,
but no picture. Which backup file and build this was, and whether it differs from the run above, were not stated.

From reading the code at `d1b6b7c` (no fix made, nothing run):
- The buttons appear whenever a photo file name is stored; the picture appears only if the file decodes.
- A decode failure or missing file is silent: no message is shown. This is also true on `main`.
- Import copies the chosen file without checking that it can be decoded.
- Restore writes each photo under a new name and stops the whole restore if writing fails.
- Automated backup tests use placeholder bytes, so they never decode a real image.

Most likely: an image the MatePad cannot decode. A missing or wrong file path is less likely.

Checks asked of the owner (no result yet): does the same profile show its photo on the Samsung; and on the MatePad,
open the backup for restore and stop at the profile list, to see whether it says "identical" and "with photo".
Meanwhile, do not tap Remove or Change photo on that profile.

Not reported: wrong password, restoring the same file twice, edited-profile "(restored)" copies, cancelling or rotating,
and USB or cloud storage. The app build on the MatePad was not separately stated.

The emulators used a made-up background page, not the CSC template. Desktop previews of the trial layout are not
output of the app.

Trial APK size: 10,296,694 bytes with PdfBox-Android, 1,212,256 without (difference about 9.1 MB). Output size,
rendering quality, text extraction, speed, memory and printing on real hardware are unknown.

## Waiting for the owner
1. Say whether to build the requested restore feature into the page 4 test app (proposed; not started).
2. Install and run the page 4 trial and send the results.
3. Do the two photo checks above, and approve or decline a fix. Claude advises holding PR #2 until this is settled.
4. Finish the remaining backup checks and decide about PR #2.
5. Review this documentation pull request.
6. Decide whether to protect `main`.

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
| A | The request for this workspace called `main` protected. It is not (see Branch protection) |
| B | `docs/DEVICE_TESTING_GUIDE.md` on `main` still says the Milestone 2A checks await a test APK |
| C | `docs/PDS_COMPLIANCE_GAP_ANALYSIS.md` describes commit `84d0426`; G1, G2, G3, G8 and G10 have since been addressed |
| D | Other boxes in the approval checklist of `docs/FIELD_MAPPING_REVIEW.md` are still unticked although work moved on |
| E | An earlier code audit was delivered in chat and is not stored in the repository |
| F | `check.yml` differs on `poc/page4-pdf`, and the trial workflow has a push trigger whose jobs are all skipped |
| G | `milestone-2b` documents still say backup was not tried on a real phone or has no test APK |
| H | This pull request and PR #2 conflict in `README.md` and `docs/CHANGELOG.md` (see below) |
| I | On `main` and `milestone-2b`, the app says the Date Accomplished is "used on every page with entries". No export exists, and this contradicts the signing-date decision. Fixing it needs a code change, not yet approved |

## Conflicts between PR #2 and PR #3
A trial merge of `d1b6b7c` with this branch conflicts in two files only.

| File | PR #2 says | PR #3 says |
|---|---|---|
| `README.md`, status (2 places) | Backup under review, not yet tried on a phone; uninstalling loses data without a backup file | `main` has no backup; Build #53 results for PR #2 |
| `docs/CHANGELOG.md` | Adds a "Milestone 2B" section headed "no test APK yet" | No 2B section |

**Proposed resolution (not carried out; needs owner approval):**
1. Settle the photo problem, then the owner decides about PR #2 and it is merged first.
2. Merge `main` into `docs/ai-workspace` with an ordinary merge commit (no rebase, no force-push).
3. In `README.md`, describe backup as part of `main`, keep the warning that uninstalling erases all data unless a
   backup file exists, keep the owner-reported test results, and state the photo result as it stands then.
4. In `docs/CHANGELOG.md`, keep PR #2's Milestone 2B section and replace "under review, no test APK yet" in its
   heading with the true state.
5. Update `.ai/` to the merged state, check the diff, then ask for review of PR #3 again.

If PR #2 is not merged soon and PR #3 should go first, the conflict moves to PR #2 and would be resolved on
`milestone-2b` the same way. That changes PR #2's branch, so it needs separate approval.

## Corrected in this pull request
Outdated statements in `README.md` and `docs/CHANGELOG.md`, signing-date wording in three `docs/` files, and required
reading in `CLAUDE.md`.
