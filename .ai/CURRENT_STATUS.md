# Current status (28 December 2026)

Branch, pull request and CI facts below were read from GitHub on 28 December 2026.

## Active priority
**Documentation synchronization after the PR #3 merge** (branch `docs/post-pr3-sync`, draft pull request). Nothing else
is active. ChatGPT reviews it; the owner decides whether to merge it.

**PR #3 (this workspace) is merged** into `main` as `931d82c8a39759eaaf084a4a8889554cb8dd7ebe` (merge commit message
contains `[skip ci]`). Claude checked on 28 December: the merge changed documentation only, no application code, and
no workflow run, build or APK resulted.

**PR #2 is deferred until the owner explicitly authorizes resuming it.** It is the possible next task. It is not
approved for merging.

**Also deferred** (none is completed):
- The restored-photo display problem on the Huawei MatePad
- Page 4 PDF trial testing on devices, and the requested restore feature for the trial app
- Remaining backup and restore checks
- Milestone 3, official PDS generation and PDF export (also not authorized)

## Branches and pull requests
| Ref | Commit | State |
|---|---|---|
| `main` | `931d82c` | Includes PR #1 (Milestone 2A) and PR #3 (AI workspace, `CLAUDE.md` section 8) |
| `milestone-2b` | `d1b6b7c` | [PR #2](https://github.com/cannibalcandy006/pds-easy-ph/pull/2), open draft, conflicts with `main`, deferred |
| `docs/post-pr3-sync` | see its pull request | This synchronization; draft, documentation only |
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
**DEFERRED by owner decision (28 December). Historical record, not an active task. Cause not confirmed.** After a restore on the MatePad, a profile still showed **Change photo** and **Remove**,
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

Not reported: wrong password, restoring the same file twice, edited-profile "(restored)" copies, cancelling or rotating,
and USB or cloud storage. The app build on the MatePad was not separately stated.

The emulators used a made-up background page, not the CSC template. Desktop previews of the trial layout are not
output of the app.

Trial APK size: 10,296,694 bytes with PdfBox-Android, 1,212,256 without (difference about 9.1 MB). Output size,
rendering quality, text extraction, speed, memory and printing on real hardware are unknown.

## Waiting for the owner
1. After ChatGPT's review, approve or decline the `docs/post-pr3-sync` pull request. If merging, put `[skip ci]` in the
   merge commit message.
2. Separately, say whether to resume PR #2. Until then it stays deferred.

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
| G | `milestone-2b` documents still say backup was not tried on a real phone or has no test APK |
| H | PR #2 conflicts with `main` in `README.md` and `docs/CHANGELOG.md` (see below) |
| I | On `main` and `milestone-2b`, the app says the Date Accomplished is "used on every page with entries". No export exists, and this contradicts the signing-date decision. Fixing it needs a code change, not yet approved |

## PR #2 conflicts with `main`
**Claude's trial merge** of `d1b6b7c` with `main` at `931d82c` on 28 December. ChatGPT has not independently verified
it. Nothing was changed on either branch.

| File | Conflict areas | Subject |
|---|---|---|
| `README.md` | 2 | Planned and status text; the warning about uninstalling |
| `docs/CHANGELOG.md` | 1 | PR #2's "Milestone 2B" section, headed "under review, no test APK yet" |

The trial merge showed no application code conflicts. Tests were **not** rerun on the updated `main`, so the earlier
CI pass applies only to `d1b6b7c` itself.

**Proposed resolution (not authorized, not started):**
1. The owner explicitly resumes PR #2.
2. On `milestone-2b`, merge `main` with an ordinary merge commit (no rebase, no force-push).
3. In `README.md`, describe backup as included once PR #2 merges, keep PR #2's warning about uninstalling, and add the
   owner-reported Build #53 results and the photo result as it stands then.
4. In `docs/CHANGELOG.md`, keep the Milestone 2B section and correct its heading.
5. Keep `.ai/` from `main` and update it to the true state.
6. With the owner's approval, push so CI runs (this builds a test APK artifact, not a release).
7. ChatGPT reviews; the owner decides whether to merge.

## Corrected by PR #3
Outdated statements in `README.md` and `docs/CHANGELOG.md`, signing-date wording in three `docs/` files, and required
reading in `CLAUDE.md`.
