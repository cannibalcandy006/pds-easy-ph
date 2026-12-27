# Current status (28 December 2026)

Branch, pull request and CI facts below were read from GitHub on 28 December 2026.

## Active priority
**PR #2 (Milestone 2B)**, resumed on 28 December. The latest app code is `ad10e53`: CI passed, ChatGPT reviewed it and
accepted it with no blocking issue, and the owner tested its Build #57 on both devices. Next: the owner decides whether
PR #2 may be merged. PR #2 stays draft; merging it is not authorized.

PR #3 (this workspace, `931d82c`) and PR #4 (its synchronization, `973c13b`) are merged.

**Still deferred** (none is completed):
- Investigating the earlier restored-photo report (not reproduced with Builds #55 and #57)
- Page 4 PDF trial testing on devices, and the requested restore feature for the trial app
- Remaining backup and restore checks
- Milestone 3, official PDS generation and PDF export (also not authorized)

## Branches and pull requests
| Ref | Commit | State |
|---|---|---|
| `main` | `973c13b` | Includes PR #1, PR #3 and PR #4 |
| `milestone-2b` | see PR #2 for the head | [PR #2](https://github.com/cannibalcandy006/pds-easy-ph/pull/2), open draft; `main` merged into it |
| `docs/post-pr3-sync` | `1b14c42` | Merged through PR #4 |
| `docs/ai-workspace` | `c225e64` | Merged through [PR #3](https://github.com/cannibalcandy006/pds-easy-ph/pull/3) |
| `poc/page4-pdf` | `18452f5` | Page 4 trial; no pull request; not to be merged as is |
| `milestone-2a` | `215a4d7` | Merged through PR #1 |

No GitHub Release or tag exists. No comments or reviews are posted on GitHub for PR #2 or PR #3; ChatGPT's findings
reach Claude through the owner and are tracked in [HANDOFF.md](HANDOFF.md).

### Branch protection
**Unverified. The owner needs to confirm it in GitHub Settings** (Branches and Rules).

| Check (28 December) | Result |
|---|---|
| Rulesets endpoint | Empty list |
| `main` protection endpoint, reviewer's GitHub integration (relayed by the owner) | 403, no access |
| `main` protection endpoint, Claude's GitHub access | 404 "Branch not protected"; the branch listing shows `protected: false` |

Claude's results suggest there is no protection, but this is not treated as a verified fact until the owner confirms it.
The rules against merging without approval or rewriting history apply either way. Changing protection is the owner's
decision.

## Verified results
| Item | Result |
|---|---|
| Milestone 2A on a Galaxy A23 4G, Build #31 | Tested, as reported by the owner and recorded on `milestone-2b` |
| Milestone 2B, commit `d1b6b7c` | CI run 52054308547 passed: 125 tests, lint, no-internet and schema checks |
| Milestone 2B test APK, Build #53 | Built (run 52054304031). Phone results below |
| PR #2 after merging `main`, commit `9486ffd` | CI runs 52167208837 (push) and 52167215338 (pull request) passed; 125 `@Test` functions in the source |
| Milestone 2B test APK, Build #55 | Built and tested on both devices by the owner (below) |
| Photo comparison fix, commit `ad10e53` | CI runs 52171260467 (push) and 52171266578 (pull request) passed; 131 `@Test` functions in the source; ChatGPT review accepted |
| Milestone 2B test APK, Build #57 | Built and tested on both devices by the owner (below) |
| Page 4 trial, commit `18452f5` | [Run 52119844183](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183) passed: build, lint, layout tests, 4 instrumented tests on Android 8.0 and 14 emulators |
| Page 4 PDF trial on a device | **Not yet installed or tested on either the Samsung or the Huawei** |

### Build #57 on both devices (reported by the owner, recorded 28 December 2026)
| Check | Result |
|---|---|
| Install over the previous build on the A23 and the MatePad, no uninstall or data clearing | Passed |
| Existing profiles, information and photos preserved on both | Passed |
| Encrypted backup of a fictional profile on the A23, restored on the MatePad | Information and photo correct |
| Photo after closing and reopening on the MatePad | Still visible |
| Original MatePad profile | Intact |

The oversized-photo case was reviewed in code and automated tests only, not reproduced on a device. No independent
security audit has been done.

### Build #55 backup and cross-device restore (reported by the owner, recorded 28 December 2026)
| Check | Result |
|---|---|
| Install over the existing app, Galaxy A23 (Android 14) | Passed; existing profile intact |
| Create a backup of a fictional profile on the A23 | Passed; photo displayed |
| Install over the existing app, MatePad SE 10.4 (HarmonyOS, Android 12-based) | Passed; existing profile intact |
| Restore the A23 backup on the MatePad | Fictional profile information and photo restored |
| Reopen the app on the MatePad | Photo still visible |
| Original MatePad profile | Present and unchanged |

Full table and the untested list: [device testing guide](../docs/DEVICE_TESTING_GUIDE.md). No independent security
audit has been done.

### Build #53 backup and cross-device restore (reported by the owner, 27 December 2026)
| Check | Result |
|---|---|
| Create a backup on the Samsung Galaxy A23 | Succeeded |
| Transfer the backup to the Huawei MatePad SE 10.4 | Done |
| Restore on the MatePad | All profiles and information restored |
| Original profiles on the Samsung | Intact |
| Photo attachments, in this first report | Not tested: the backup had none |

### Restored photo not displayed (reported by the owner later on 27 December 2026)
**DEFERRED by owner decision (28 December). Historical record, not an active task. Not reproduced with Builds #55 and #57; cause not confirmed, not counted as fixed.** After a restore on the MatePad, a profile still showed **Change photo** and **Remove**,
but no picture. Which backup file and build this was, and whether it differs from the run above, were not stated.

From reading the code at `d1b6b7c` (no fix made, nothing run):
- The buttons appear whenever a photo file name is stored; the picture appears only if the file decodes.
- A decode failure or missing file is silent: no message is shown. This is also true on `main`.
- Import copies the chosen file without checking that it can be decoded.
- Restore writes each photo under a new name and stops the whole restore if writing fails.
- Automated backup tests use placeholder bytes, so they never decode a real image.

Most likely: an image the MatePad cannot decode. A missing or wrong file path is less likely.

Two phone checks were suggested on 27 December and not done; they are withdrawn while this is deferred. If it is
reopened, start by comparing the same profile on both devices, and do not use Remove or Change photo on it first.

Still not reported as tested (both builds): wrong password, restoring the same file twice, edited-profile "(restored)"
copies, cancelling or rotating, and USB or cloud storage.

The emulators used a made-up background page, not the CSC template. Desktop previews of the trial layout are not
output of the app.

Trial APK size: 10,296,694 bytes with PdfBox-Android, 1,212,256 without (difference about 9.1 MB). Output size,
rendering quality, text extraction, speed, memory and printing on real hardware are unknown.

## Waiting for the owner
1. Decide whether PR #2 may be merged. The head commit after `ad10e53` is documentation only. A merge commit without
   `[skip ci]` builds and uploads a test APK from `main`.

Confirming branch protection in GitHub Settings is for the owner when convenient; it is not an active task.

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
| A | The request for this workspace called `main` protected. This is unverified (see Branch protection) |
| B | `docs/DEVICE_TESTING_GUIDE.md` on `main` still says the Milestone 2A checks await a test APK |
| C | `docs/PDS_COMPLIANCE_GAP_ANALYSIS.md` describes commit `84d0426`; G1, G2, G3, G8 and G10 have since been addressed |
| D | Other boxes in the approval checklist of `docs/FIELD_MAPPING_REVIEW.md` are still unticked although work moved on |
| E | An earlier code audit was delivered in chat and is not stored in the repository |
| F | `check.yml` differs on `poc/page4-pdf`, and the trial workflow has a push trigger whose jobs are all skipped |
| G | Resolved on `milestone-2b`: its documents no longer say there is no test APK or phone trial |
| H | Resolved on `milestone-2b`: the conflicts with `main` (see below) |
| I | On `main` and `milestone-2b`, the app says the Date Accomplished is "used on every page with entries". No export exists, and this contradicts the signing-date decision. Fixing it needs a code change, not yet approved |

## PR #2 synchronization (28 December)
`main` was merged into `milestone-2b` with an ordinary merge commit; no rebase or force-push.

| File | Resolution |
|---|---|
| `README.md` | Kept PR #2's wording and its uninstall warning; added the Build #53 results and the open photo problem |
| `docs/CHANGELOG.md` | Kept the Milestone 2B section; removed "no test APK yet"; added results and the open problem |

Outdated phone-testing statements in `docs/BACKUP_AND_RESTORE.md` and `docs/DEVICE_TESTING_GUIDE.md` were corrected.
No application code was edited.

## Corrected by PR #3
Outdated statements in `README.md` and `docs/CHANGELOG.md`, signing-date wording in three `docs/` files, and required
reading in `CLAUDE.md`.
