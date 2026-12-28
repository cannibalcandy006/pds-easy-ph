# Current status (28 December 2026)

Branch, pull request and CI facts below were read from GitHub on 28 December 2026.

## Active priority
**Documentation synchronization of the completed Phase 0 device trials** is the current task. The owner reports that both the Samsung Galaxy A23 and Huawei MatePad trial ZIPs were received and reviewed. The accessible Samsung ZIP has been re-inspected; the Huawei ZIP is not currently present in the accessible Library, so its raw measurements are recorded only at the level explicitly reported by the owner.
Phase 0 remains an inspection/proof-of-concept activity. **No production implementation, database migration, dependency change, APK release, signing change, or release is authorized.**

**Milestone 2B and documentation synchronization are complete.** PR #2 and PR #5 are merged:

| Item | Value |
|---|---|
| PR #2 merge commit | `2c2f61093b31dcfc06ea2b1c0f5f410614baf573` |
| PR #5 merge commit / current main | `20c2fb4a77495ce289889c86257749694fba596a` |
| PR #5 final head | `bbcf5071eba425ca1a08b93c5ecbe6508e3b7949` |
| Post-PR #2 CI | Run #59 passed |
| Post-PR #5 CI | Run #60 (id 52202223028) passed |

PR #3 (shared AI workspace, `931d82c`), PR #4 (workspace synchronization, `973c13b`), and PR #5 (post-PR #2 documentation synchronization) are merged.

**Still open or deferred**:
- Investigating the earlier restored-photo report (not reproduced with Builds #55 and #57); deferred by owner
- Physical A4 printing at 100% and photo-size measurement: unavailable because the owner has no printer access; not verified
- Excel-for-Android checkbox interaction/save/reopen: unverified; record the known limitation and do not ask the owner to repeat a test that is not currently feasible
- Independent reinspection of the Huawei trial ZIP's raw report: owner reports it was received and reviewed, but that ZIP is not currently present in the accessible Library
- Independent desktop-Excel export comparison against the pinned PDF template: still outstanding; do not assign desktop work to the Android-only owner
- Remaining backup and restore checks
- Milestone 3 production implementation: not authorized; the owner must review the consolidated Phase 0 findings and separately authorize any next phase

## Branches and pull requests
| Ref | Commit | State |
|---|---|---|
| `main` | `20c2fb4` | Includes PR #1 through PR #5 |
| `milestone-2b` | `00fc89e` | Merged through [PR #2](https://github.com/cannibalcandy006/pds-easy-ph/pull/2) |
| `docs/post-pr2-sync` | `bbcf507` | Merged through PR #5; documentation only |
| `docs/post-pr5-milestone3-review` | see PR #6 | Earlier documentation-only Phase 0 checklist; draft PR, left untouched |
| `docs/phase0-device-trial-review` | see PR #8 | Earlier Samsung-only Phase 0 review; draft PR, left untouched; superseded by the broader evidence record in PR #9 |
| `docs/phase0-results-sync` | see PR #9 | Consolidated device results and status synchronization; draft PR |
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
| Milestone 2A on a Galaxy A23 4G, Build #31 | Tested, as reported by the owner and recorded in the device testing guide |
| Milestone 2B, commit `d1b6b7c` | CI run 52054308547 passed: 125 tests, lint, no-internet and schema checks |
| Milestone 2B test APK, Build #53 | Built (run 52054304031). Phone results below |
| PR #2 after merging `main`, commit `9486ffd` | CI runs 52167208837 (push) and 52167215338 (pull request) passed; 125 `@Test` functions in the source |
| Milestone 2B test APK, Build #55 | Built and tested on both devices by the owner (below) |
| Photo comparison fix, commit `ad10e53` | CI runs 52171260467 (push) and 52171266578 (pull request) passed; 131 `@Test` functions in the source; ChatGPT review accepted |
| Milestone 2B test APK, Build #57 | Built and tested on both devices by the owner (below) |
| PR #2 merge, commit `2c2f610` | CI run #59 passed: build, unit tests (131 `@Test` functions), lint, no-internet, schema and certificate checks; test APK uploaded |
| Page 4 trial, commit `18452f5` | [Run 52119844183](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183) passed: build, lint, layout tests, 4 instrumented tests on Android 8.0 and 14 emulators |
| Page 4 PDF trial on physical devices | Owner-reported trial results recorded for Samsung SM-A235F / Android 14 and Huawei AGS5-W09 / Android 12; see [device trial results](../docs/PHASE_0_DEVICE_TRIAL_RESULTS.md). Samsung ZIP re-inspected; Huawei raw ZIP not currently accessible for independent metric verification |

### Build #57 on both devices (reported by the owner, recorded 28 December 2026)
| Check | Result |
|---|---|
| Install over the previous build on the A23 and the MatePad, no uninstall or data clearing | Passed |
| Existing profiles, information and photos preserved on both | Passed |
| Encrypted backup of a fictional profile on the A23, restored on the MatePad | Information and photo correct |
| Photo after closing and reopening on the MatePad | Still visible |
| Original MatePad profile | Intact |

The oversized-photo case was not reproduced on a device.

Photo comparison (`BackupStore.match()`) checks presence, then size, then a SHA-256 read in 64 KB chunks. A photo larger than 20 MB
is treated as different without being read. **The oversized-photo size comparison has no direct regression test yet:**
the 3 GB sparse-file test uses a backup with no photo, so it stops at the presence check.
No independent security audit has been done.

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

The emulator tests used a synthetic background, not the CSC template. The separate page-4 trial was subsequently
run on the owner's Samsung Galaxy A23 and Huawei MatePad. See
[Phase 0 device trial results](../docs/PHASE_0_DEVICE_TRIAL_RESULTS.md) for Samsung measurements and the qualified
cross-device summary. Physical A4 printing/photo measurement and Excel-for-Android checkbox interaction remain
unverified. The trial APK size was 10,296,694 bytes with PdfBox-Android and 1,212,256 bytes without it
(difference about 9.1 MB).

## Waiting for the owner
1. Review the consolidated Phase 0 device-trial findings and the documentation-only synchronization PR.
2. No further device trial run is requested; the two device outcomes have been reported. The Huawei raw ZIP may be reattached later if exact independent metric verification is needed.
3. Physical A4 print/photo measurement is recorded as unavailable; do not ask the owner to find a printer or pay a computer shop.
4. Excel-for-Android Q34 checkbox interaction remains unverified and is recorded as a blocker/limitation, not a passed test.
5. Decide separately whether to add the missing oversized-photo regression test (not part of Phase 0 and not yet approved).
6. No Milestone 3 production implementation unless the owner gives a separate explicit authorization.

Confirming branch protection in GitHub Settings is for the owner when convenient; it is not an active task.

## Open questions

### Official requirements
1. What does MC No. 05 itself say (effectivity, transition, e-signature, Work Experience Sheet)?
2. Is the owner's workbook identical to CSC's current download?
3. Structural Q34 linked-cell mapping is verified (Q34a H3/J3; Q34b H8/J8). Does Excel for Android support tapping and save/reopen persistence? **Unverified; Excel export remains blocked pending a compatibility decision.**
4. The CSC 2025 ORAOHRA download page lists Annex H-2 (Work Experience Sheet). Inspect that official attachment and confirm its applicability to the Revised 2026 PDS before mapping it: https://www.csc.gov.ph/downloads/2025-oraohra
5. How should an ongoing voluntary activity's "To" date be written, and unused table rows marked?
6. How should date and place of issuance share one cell?
7. What should happen when text does not fit? In the trial, a full detail line holds only about 60 characters at 6 pt.
8. May software fill the date of accomplishment on each page?
9. Which continuation sheet numbering applies? The CSC-hosted 5-page Revised 2026 Guide and the workbook disagree,
   as they do on the order of sections VI and VII. Do not silently reconcile this discrepancy.
10. A four-page alternative Guide has been mentioned, but its status as an official CSC Revised 2026 publication is
    unverified. The CSC download page currently links the five-page Guide: https://www.csc.gov.ph/downloads/category/540-csc-form-212-revised-2025-personal-data-sheet?download=3403%3Aguide-to-filling-up-the-personal-data-sheet

### Product and technical
10. Method D is the provisional preferred candidate and C200 the fallback based on current device evidence; hidden text in D and the C300 comparison-method issue remain open. Which file is the submission file: Excel, PDF or both?
11. Is the provisional PDF template acceptable for printing all 11 pages?
12. How will the photo be cropped and sized?
13. May unanswered fields be exported as a draft? No decision is recorded.
14. Release signing, distribution and versioning are undecided.
15. The repository has no licence file. Is that intended?

### Inconsistencies still open
| # | Inconsistency |
|---|---|
| A | The request for this workspace called `main` protected. This is unverified (see Branch protection) |
| B | Resolved: the device testing guide on `main` records the Milestone 2A checks as passed on Build #31 |
| C | `docs/PDS_COMPLIANCE_GAP_ANALYSIS.md` describes commit `84d0426`; G1, G2, G3, G8 and G10 have since been addressed |
| D | Other boxes in the approval checklist of `docs/FIELD_MAPPING_REVIEW.md` are still unticked although work moved on |
| E | An earlier code audit was delivered in chat and is not stored in the repository |
| F | `check.yml` differs on `poc/page4-pdf`, and the trial workflow has a push trigger whose jobs are all skipped |
| G | Resolved, merged with PR #2: its documents no longer say there is no test APK or phone trial |
| H | Resolved: PR #2 conflicts fixed (see below) and merged |
| I | On `main`, the app says the Date Accomplished is "used on every page with entries". No export exists, and this contradicts the signing-date decision. Fixing it needs a code change, not yet approved |

## PR #2 synchronization (28 December; history, before the merge)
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
