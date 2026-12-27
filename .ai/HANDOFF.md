# Handoff

Newest entry first. Add one whenever work is finished or handed over.

## 27 December 2026: Claude to owner and ChatGPT (after ChatGPT's review of PR #3)
**Done**
- Recorded the owner's Build #53 results: backup made on the Galaxy A23, restored in full on the MatePad SE 10.4,
  Samsung profiles intact. Photos not tested.
- Page 4 PDF trial: **not yet installed or tested on either device**.
- Corrected signing-date wording, updated `README.md` and `docs/CHANGELOG.md`, and sorted CSC statements by how well
  they are verified. Documentation only.

**Next**
1. Owner approves or declines adding restore to the page 4 test app.
2. Owner runs the trial; Claude reports D against C; ChatGPT reviews.
3. Owner finishes backup checks (with a photo) and decides about PR #2.

**Do not:** merge, release, start Milestone 3, or touch signing.

## 27 December 2026: Claude to owner and ChatGPT (first version of `.ai/`)
**Done**
- Built the page 4 trial on `poc/page4-pdf` (`18452f5`); CI passed. Phone results are pending.
- Created `.ai/` on `docs/ai-workspace`. No application code changed.

**Please review (ChatGPT)**
- Accuracy and gaps in `.ai/`, especially DECISIONS marked "Chat".
- The open questions and inconsistencies in CURRENT_STATUS.
- Trial design, on `poc/page4-pdf` under `pdfpoc/`: layout, fit rules, pass limits, memory measurement.

## Template for new entries
    ## <date>: <from> to <to>
    Done:
    Branch, commit, pull request:
    Checks run and results:
    Not verified:
    Next:
