# Handoff

## Process
**Significant task:** anything that changes a file, branch, pull request or build, produces a test result or a
review finding, or changes what someone should do next. A quick question does not count.

After each one:
1. Add an entry at the top of **Entries**, using the template. Keep it short.
2. Update the findings table if a review is involved.
3. Update CURRENT_STATUS.md if a branch, commit, pull request, test result or open item changed.
4. Commit documentation with `[skip ci]`. If the owner has said not to commit, give the entry in the report and add
   it with the next documentation commit.

Nothing enforces this automatically; reviewers should check it.

## Review findings
Every finding gets a status: **Fixed**, **Rejected** (with the technical reason) or **Open**.
"Fixed" means changed by Claude, not yet confirmed by ChatGPT.

### R1: first review of PR #3 (relayed 27 December)
| # | Finding | Status |
|---|---|---|
| 1 | Record Build #53 backup and restore results | Fixed in `8b7ee33` |
| 2 | Mark the PDF trial as not tested on either device | Fixed in `8b7ee33` |
| 3 | Correct the signing-date documentation | Fixed in `8b7ee33`; the on-screen text is still open (CURRENT_STATUS, I) |
| 4 | Reconcile README and changelog | Fixed in `8b7ee33`; conflicts with PR #2 are tracked as R2-6 |
| 5 | Separate verified, unofficial and unresolved CSC statements | Fixed in `8b7ee33` |
| 6 | Keep the 11 files and valid decisions | Done |
| 7 | Check the diff | Done |

### R2: audit of PR #3 (relayed 27 December)
| # | Finding | Status |
|---|---|---|
| 1 | Check all 11 files for accuracy and consistency | Fixed |
| 2 | Resolve outdated status statements | Fixed: photo result, dates and branch state |
| 3 | Practical handoff, updated after significant tasks | Fixed: process above |
| 4 | Status must match actual branches, commits, PRs, tests | Fixed. A file cannot state its own commit, so PR #3 shows the head |
| 5 | Record missing branch protection accurately | Wording revised after review: rulesets empty; protection unverified until the owner confirms |
| 6 | README and changelog conflicts with PR #2 | Fixed on `milestone-2b` by merging `main`; not yet confirmed by ChatGPT |
| 7 | Require reading four files before development | Fixed: `CLAUDE.md` section 8, on `main` since PR #3 merged |
| 8 | Track review findings | Fixed: this table |
| 9 | Preserve safeguards | Done: no safeguard removed |

No finding has been rejected so far.

### R3: review of commit `56665a7` (relayed 28 December)
| # | Finding | Status |
|---|---|---|
| 1 | Make the workspace the only active priority; defer photo, page 4 and backup checks | Verified by ChatGPT |
| 2 | Correct the merge order: PR #3 before PR #2 | Verified by ChatGPT |
| 3 | Mark old next actions as historical, superseded or deferred | Verified by ChatGPT |
| 4 | Both assistants consult the four files | Verified by ChatGPT |
| 5 | Preserve safeguards; documentation only | Verified by ChatGPT |

ChatGPT independently reviewed the latest documentation changes, at commit `3f68b6a`, and reported **PASSED** (relayed
by the owner, 28 December). Until then these items read "Implemented by Claude; awaiting ChatGPT verification".
Commits made after `3f68b6a` only record this result and have not been reviewed by ChatGPT.

### R4: review of PR #2 (relayed 28 December)
| # | Finding | Status |
|---|---|---|
| 1 | Existing photo read whole, without a size check, when comparing (`BackupStore.match()`); Claude agreed, severity low | Fixed in `ad10e53`; accepted by ChatGPT |

ChatGPT also accepted the documentation commit `5e038ef`. Its review of `ad10e53` found no blocking issue and confirmed:
photo presence comparison; size checked before hashing; oversized photos treated as different without being read;
SHA-256 with a bounded 64 KB buffer; six focused tests including the 3 GB sparse file. It is not a formal security audit.

**Correction (28 December, after the merge):** the 3 GB test does not exercise the size comparison (see R5). The wording
above records what was relayed at the time.

### R5: Claude's post-merge inspection (28 December)
| # | Finding | Status |
|---|---|---|
| 1 | No direct regression test for the oversized-photo size comparison: the 3 GB sparse-file test has no photo in the backup and stops at the presence check | **Open**; test-code change not yet approved |

### R6: ChatGPT review of Claude's Milestone 3 proposal (28 December 2026)
| # | Finding | Status |
|---|---|---|
| 1 | Main moved after PR #5 to `20c2fb4`; CI run #60 passed. CURRENT_STATUS had not been synchronized | Corrected in this documentation PR |
| 2 | CSC's official site links a five-page Revised 2026 Guide. A separate four-page guide has not been authenticated as an official 2026 CSC source | **Open**; use the CSC-hosted guide as the verified source unless CSC confirms otherwise |
| 3 | The official guide says Excel format, typed by computer, e-signature/digital certificate and date at the bottom of every page; signature workflow must not assume wet signatures are accepted | **Open**; owner/agency confirmation needed for manual-signing workflow |
| 4 | The CSC-hosted guide and workbook disagree on continuation sheet codes and the order of Sections VI/VII | **Open**; preserve workbook structure for workbook output and avoid exposing conflicting sheet numbers in the UI |
| 5 | CSC's 2025 ORAOHRA download page lists Annex H-2 Work Experience Sheet; proposal should inspect this official source rather than treating WES as unavailable | **Open**; confirm current applicability and map WES before claiming complete vacancy-application support |
| 6 | PDF must remain a convenience/print output, not a claimed substitute for the official Excel file without CSC/agency confirmation | **Open**; no acceptance claim |
| 7 | WES requires information not represented by the current PDS work-experience fields; a separate additive data design/migration will likely be needed | **Open**; no schema decision or implementation authorized |

### R8: Phase 0 physical-device PDF trial review (28 December 2026)
| # | Finding | Status |
|---|---|---|
| 1 | The Samsung SM-A235F / Android 14 ZIP is available and was independently re-inspected: 12 PDFs plus report.txt; Method D and C200 pass the report's stated checks; C300 fails its pixel-difference threshold | Recorded in `docs/PHASE_0_DEVICE_TRIAL_RESULTS.md` |
| 2 | Owner reports a second 12-PDF trial ZIP for Huawei AGS5-W09 / Android 12; cross-device summary says 24/24 marks visible and memory within the stated limit on both devices | Recorded as owner-reported; Huawei ZIP not currently available for raw-metric reinspection |
| 3 | Method D text extraction contains hidden template strings (`#####` and `Don't Know`); visual correctness does not resolve this text-layer issue | **Open**; generated-copy text-layer handling needs a separate design and verification |
| 4 | C300's 200 dpi comparison exceeds the 0.5% threshold, but the 300 dpi render versus 200 dpi reference may introduce resampling differences | **Open**; do not classify as a proven rendering defect or as a passing method |
| 5 | No physical A4 print or photo measurement is available; owner has no printer access | **Open / unavailable**; no print-compliance claim |
| 6 | Excel-for-Android checkbox interaction remains unverified | **Open**; no pass claim |

### R7: Phase 0 inspection and source/template verification (28 December 2026)
| # | Finding | Status |
|---|---|---|
| 1 | Uploaded Revised 2026 workbook SHA-256 matches Claude's recorded workbook hash: `2cafc6d54ad4a2fc950f81ddb3fa422f4c58ef6d9dcb4ef95b61e465935868ea`; it has 11 sheets | Verified by ChatGPT |
| 2 | Workbook continuation sheet names/order differ from the Guide's references: workbook C5=L&D, C6=Work, C7=Family, C8=Education, C9=Eligibility, C10=Voluntary, C11=Other; Guide references C5=Family, C6=Education, C7=Eligibility, C8=Work, C9=Voluntary, C10=L&D | **Open**; preserve actual workbook tab names; ask CSC to clarify |
| 3 | Q34a checkboxes are linked to H3/J3 and Q34b to H8/J8 in the workbook's OOXML form-control properties; all 24 Q34-Q40 Yes/No controls have linked cells | Structural mapping verified; Excel-for-Android click/save/reopen behavior **Open** |
| 4 | Workbook C8 continuation sheet has no explicit print area; print settings on continuation tabs need real Excel-for-Android verification | **Open** |
| 5 | Uploaded `CS Form No(4).PDF` hash `fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f` exactly matches the template fingerprint hard-coded in the separate PDF trial. It is 11-page A4 | Verified as the trial's accepted template |
| 6 | `CSC_PDS_Revised_2026_Blank_Template.pdf` is a different 11-page A4 PDF with hash `975db0713bb0f705ec4714e5d8be75859516f1cd2b41f3974ce03ca5b5460888`; the trial app will refuse it. Its provenance is not established | **Open**; do not use it in this trial |
| 7 | Separate trial app `ph.pdseasy.pdfpoc` has no declared permissions, uses fictional sample data, accepts only the fingerprint-matched template, and writes output to its own cache; it does not access main-app data | Verified by source inspection |
| 8 | Workflow run #8 built the trial APK and report; build/lint/unit tests and four instrumented tests passed on Android 8.0 and 14 emulators | CI verified; physical-device behavior **Open** |
| 9 | Official CSC Revised 2026 Guide says WES is required with PDS for vacant-position applications; CSC 2025 ORAOHRA Annex H-2 contains the official WES | Official-source verification completed; map WES in a later approved scope |
| 10 | No test has yet been performed on the owner's physical Galaxy A23 or MatePad; no print measurement exists | **Open**; owner testing pending |

## Entries
Newest first. **Only the newest entry's "Next" is current.** Older ones are history.

### 28 December 2026: ChatGPT documentation synchronization after Phase 0 device trials
**Done**
- Re-inspected the available Samsung SM-A235F / Android 14 `pdf-trial-results.zip`: 12 PDFs plus `report.txt`. The report records Method D and C200 within the stated speed/memory/size and image-difference limits; C300 exceeds the stated pixel-difference threshold. Method D also exposes hidden template text in text extraction.
- Recorded the owner's report that a separate 12-PDF ZIP was received for Huawei AGS5-W09 / Android 12. The Huawei ZIP itself is not currently present in the accessible Library, so no unprovided per-method timings, sizes or pixel percentages are asserted here.
- Recorded the owner's cross-device summary: 24/24 checkbox marks visible on both devices; memory remained within the stated limit; Method D is the best current candidate; C200 is the fallback; C300's comparison result may be affected by the 300 dpi render versus 200 dpi reference and is not treated as a proven rendering defect.
- Recorded physical A4 printing/photo measurement as unavailable, and Excel-for-Android checkbox interaction as unverified.
- Documentation only; no app code, test code, dependencies, workflows, signing, APKs or releases changed.

**Branch, pull request:** `docs/phase0-results-sync`, draft PR #9.
**Checks run and results:** re-read main, PRs #6–#8, the PR #6 Phase 0 checklist, the PR #8 review, and the available Samsung ZIP. Verified the ZIP has 12 one-page PDFs and `report.txt`. No build or app test run.
**Not verified:** Huawei raw report metrics from the ZIP; physical A4 output/photo dimensions; Excel-for-Android checkbox click/save/reopen; independent desktop Excel export comparison.
**Next:** ChatGPT completes its review of PR #9; owner reviews the draft. Do not merge without owner approval. Do not start production implementation.


### 28 December 2026: Phase 0 approved; workbook and PDF trial inspected
**Done**
- Owner authorized Phase 0 only. No production code, database, dependencies, releases or signing changes.
- Verified the uploaded Revised 2026 workbook hash and all 11 worksheet names.
- Parsed the workbook's form-control metadata: Q34a links to H3/J3 and Q34b links to H8/J8; the remaining Q35-Q40 controls also have linked cells. Actual Excel-for-Android interaction remains untested.
- Found the Guide/workbook continuation-sheet numbering mismatch and a missing explicit print area on workbook C8.
- Verified `CS Form No(4).PDF` matches the PDF trial's pinned template SHA-256. A second uploaded blank PDF has a different hash and is not accepted by the trial.
- Inspected the separate trial app source: package `ph.pdseasy.pdfpoc`, no permissions, fictional sample data, page 4 only. It does not read main-app profiles or backups.
- Verified workflow run #8 succeeded: build, lint, unit tests, and four instrumented tests on Android 8.0 and 14 emulators. These use a synthetic background; not a real CSC-template device test.

**Artifacts**
- [Workflow run #8](https://github.com/cannibalcandy006/pds-easy-ph/actions/runs/52119844183)
- Artifact `pdf-trial-apk` (about 10.2 MB) and `pdf-trial-report`; both expire 26 January 2027.
- The trial requires the exact template whose SHA-256 is `fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f`.

**Next**
1. Owner installs the separate trial APK on the Galaxy A23 and MatePad, chooses the matching PDF, runs the trial using fictional data, and saves the ZIP report.
2. Owner tests Q34 checkboxes in Excel for Android on a separate fictional workbook copy, then saves/reopens.
3. If practical, print both PDF methods/photo variants on A4 at 100% and measure the photo.
4. ChatGPT reviews results. No production implementation until a separate owner approval.


### 28 December 2026: ChatGPT review and status synchronization
**Done**
- Verified `main` at `20c2fb4a77495ce289889c86257749694fba596a`, PR #5 merged, and CI run #60 passed.
- Reviewed Claude's Milestone 3 proposal against repository documentation and the CSC-hosted Revised 2026 Guide and MC No. 05, s. 2026.
- Recorded unresolved official-guide/workbook continuation-sheet conflicts, signature requirements, PDF acceptance, and WES scope. No app code or schema changed.

**Branch, pull request:** `docs/post-pr5-milestone3-review`, documentation-only draft PR.
**Next:** owner reviews ChatGPT's findings and decides whether to authorize Phase 0 only. No Milestone 3 implementation without explicit approval.


### 28 December 2026: documentation synchronized after the PR #2 merge (Claude)
**Done**
- PR #2 (head `00fc89eedcffa7305765f7a3bf3cf8da3d79f90c`) is merged into `main` as
  `2c2f61093b31dcfc06ea2b1c0f5f410614baf573`. CI run #59 passed and uploaded a test APK artifact.
  Milestone 2B is complete.
- Build #55 and #57 device results (owner) stand: Samsung to Huawei backup and restore succeeded; profiles and photos
  preserved. The Run #59 APK is not reported installed.
- Recorded the oversized-photo test gap (R5). Documentation only.

**Branch, pull request:** `docs/post-pr2-sync`, draft pull request, not merged.
**Next:** the owner reviews it. Do not merge without approval.

### 28 December 2026: review and owner test results, recorded by Claude (Build #57)
**Done**
- ChatGPT accepted `ad10e53` (R4 above).
- The owner installed Build #57 over the previous build on both devices; profiles and photos preserved. A fictional
  profile and photo restored from the A23 onto the MatePad and stayed visible after reopening. Documentation only.

**Branch, pull request:** `milestone-2b`, draft PR #2. Tested code `ad10e53`.
**Not verified:** oversized photo on a device; wrong password, repeat restore, edited copies, cancel/rotate, USB/cloud;
cause of the earlier photo report; no independent security audit.
**Next (completed: PR #2 approved and merged):** the owner decides about merging PR #2. Do not merge without approval.

### 28 December 2026: owner test results, recorded by Claude (Build #55)
**Done**
- The owner installed Build #55 over the existing app on the Galaxy A23 and MatePad SE 10.4; profiles stayed intact. A
  fictional profile with photo, backed up on the A23, restored on the MatePad; the photo stayed visible after
  reopening. Documentation only; not a new test run.

**Branch, pull request:** `milestone-2b`, draft PR #2. Tested commit `9486ffd`; later commits are documentation only.
**Not verified:** wrong password, repeat restore, edited copies, cancel/rotate, USB/cloud; cause of the earlier photo
report; no independent security audit.
**Next (superseded by the entry above):** ChatGPT reviews PR #2; the owner decides. Do not merge without approval.

### 28 December 2026: Claude to ChatGPT and owner (PR #2 resumed)
**Done**
- Merged `main` (`973c13b`) into `milestone-2b`; resolved `README.md` and `docs/CHANGELOG.md`; corrected outdated
  phone-testing statements. No application code edited.

**Branch, pull request:** `milestone-2b`, draft PR #2.
**Checks:** CI runs on the pushed commit; see the PR #2 description for results and the test APK.
**Not verified:** the new APK on any device; the photo problem (deferred).
**Next (superseded by the entry above):** ChatGPT reviews PR #2; the owner decides. Do not merge without approval.

### 28 December 2026: Claude to ChatGPT and owner (synchronization after PR #3)
**Done**
- Updated `.ai/` to show PR #3 merged as `931d82c` and PR #2 deferred. Documentation only.

**Branch, pull request:** `docs/post-pr3-sync` from `931d82c`, draft pull request.
**Checks:** `main`, branches, PR #2 and workflow runs for the merge re-read; diff limited to `.ai/`.
**Not verified:** branch protection settings; no app build or test.
**Next (completed: PR #4 merged; PR #2 since authorized):** ChatGPT reviews this pull request; the owner decides. Do not merge it without approval.
Do not resume PR #2 without explicit authorization.

### 28 December 2026: Claude to owner (check after the PR #3 merge; added later, nothing was committed then)
**Done**
- PR #3 merged into `main` as `931d82c`; documentation only; no workflow run.
- Claude's trial merge of PR #2 with `main`: two conflict areas in `README.md`, one in `docs/CHANGELOG.md`, none in
  application code. Tests not rerun. Not independently verified by ChatGPT.

### 28 December 2026: Claude to owner (PR #3 passed review)
**Done**
- Recorded ChatGPT's PASSED result for `3f68b6a`. Documentation only.

**Branch, pull request:** `docs/ai-workspace`, PR #3, open draft.
**Not verified:** branch protection settings; no app build or test.
**Next (completed: PR #3 merged):** the owner approves or declines PR #3. Do not merge or mark it ready without approval.
PR #2 remains deferred.

### 28 December 2026: Claude to ChatGPT and owner (after review of `a38594e`)
**Done**
- Marked R3 as awaiting ChatGPT verification and corrected the branch protection wording. Documentation only.

**Branch, pull request:** `docs/ai-workspace`, draft PR #3.
**Checks:** rulesets and `main` protection endpoints re-read (results in CURRENT_STATUS).
**Not verified:** branch protection settings; no app build or test.
**Next (the only active task):** complete PR #3: ChatGPT verification, then the owner's decision. Do not merge without it.

### 28 December 2026: Claude to ChatGPT and owner (after review of `56665a7`)
**Done**
- Applied the R3 corrections. Documentation only.

**Branch, pull request:** `docs/ai-workspace`, draft PR #3.
**Checks:** GitHub pull requests, branches and rulesets re-read; documentation diff checked.
**Not verified:** no app build or test.
**Next (the only active task):** complete PR #3: ChatGPT review, then the owner's decision. Do not merge without it.

### 28 December 2026: Claude to ChatGPT and owner (PR #3 audit)
**Done**
- Addressed the R2 findings (table above). Documentation only.

**Branch, pull request:** `docs/ai-workspace`, draft PR #3.
**Checks:** GitHub branches, rulesets, protection and PR comments re-read; trial merge with `d1b6b7c`.
**Not verified:** no app build or test; the photo cause; phone behavior.
**Next (superseded; photo checks deferred):** ChatGPT reviews PR #3; owner does the photo checks. No merge, release or signing change.

### 27 December 2026: Claude to owner (status review and photo investigation)
**Done**
- Delivered a project status report in chat (not stored in the repository).
- Investigated the owner's restored-photo report by reading code only. Findings are in CURRENT_STATUS.

**Changes:** none; no commit or build.
**Next (deferred by owner, 28 December):** owner's two photo checks.

### 27 December 2026: Claude to owner and ChatGPT (after ChatGPT's review of PR #3)
**Done**
- Recorded the owner's Build #53 results: backup made on the Galaxy A23, restored in full on the MatePad SE 10.4,
  Samsung profiles intact. Photos not tested.
- Page 4 PDF trial: **not yet installed or tested on either device**.
- Corrected signing-date wording, updated `README.md` and `docs/CHANGELOG.md`, and sorted CSC statements by how well
  they are verified. Documentation only.

**Next (historical; all three deferred on 28 December)**
1. Owner approves or declines adding restore to the page 4 test app.
2. Owner runs the trial; Claude reports D against C; ChatGPT reviews.
3. Owner finishes backup checks (with a photo) and decides about PR #2.

**Do not:** merge, release, start Milestone 3, or touch signing.

### 27 December 2026: Claude to owner and ChatGPT (first version of `.ai/`)
**Done**
- Built the page 4 trial on `poc/page4-pdf` (`18452f5`); CI passed. Phone results are pending.
- Created `.ai/` on `docs/ai-workspace`. No application code changed.

**Please review (ChatGPT)** *(historical: the `.ai/` points are superseded by later reviews; trial design review is deferred)*
- Accuracy and gaps in `.ai/`, especially DECISIONS marked "Chat".
- The open questions and inconsistencies in CURRENT_STATUS.
- Trial design, on `poc/page4-pdf` under `pdfpoc/`: layout, fit rules, pass limits, memory measurement.

### Template for new entries
    ### <date>: <from> to <to>
    Done:
    Branch, commit, pull request:
    Checks run and results:
    Not verified:
    Next:
