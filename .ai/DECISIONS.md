# Approved decisions

"Repo" means recorded in the named file. "Chat" means the owner said it to Claude; the owner can confirm or correct it.

| Area | Decision | Source |
|---|---|---|
| Storage | Room database, fully offline | Repo: `docs/FIELD_MAPPING_REVIEW.md` |
| Storage | Database not encrypted; Android cloud backup off | Repo: `docs/ARCHITECTURE.md` |
| Family | One spouse, multiple children; continuation spouse columns stay empty | Repo: `docs/FIELD_MAPPING_REVIEW.md` |
| Entry limits | Repeated entries up to workbook capacity; warn and block beyond it | Repo: same |
| Answers | "N/A" is never written automatically; blank citizenship stays blank; "Present" for ongoing work | Repo: same |
| Declaration | Oath section left blank | Repo: same |
| Signing date | Not copied automatically unless the owner explicitly approves it and a verified official requirement supports it | Chat, 27 December |
| Question 34 | Checkbox verification blocks Excel export | Repo and chat |
| Work Experience Sheet | Out of scope until the official form is supplied | Repo: `docs/FIELD_MAPPING_REVIEW.md` |
| Backup | Password-protected AES-256 encryption | Repo: same |
| Backup | Destination chosen before password; app never deletes or replaces a document; restore only adds | Repo: `docs/BACKUP_AND_RESTORE.md` |
| Signing | Test key only in repository secrets; keep it and the certificate unchanged | Repo: `docs/DEVICE_TESTING_GUIDE.md`; chat |
| Data | Fictional data only in the repository and tests | Repo: `README.md` |
| Compatibility | Package name unchanged; Build #23 and later stay compatible; stop before any migration | Chat |
| CSC form | No invented, renamed or rearranged fields; original workbook unmodified; CSC typos preserved | Chat |
| Team | ChatGPT plans and reviews, Claude develops, owner decides | Repo: `CLAUDE.md` |
| Team | Claude reads four `.ai/` files before development; HANDOFF is updated after every significant task | Chat, 27 December; `CLAUDE.md` section 8 |
| PDF | Excel Android export accepted as a **provisional** template for a page 4 trial only | Chat, 27 December |
| PDF trial | Separate branch and app `ph.pdseasy.pdfpoc`; manual workflow without signing secrets; PdfBox-Android in the trial only; no Liberation Sans Narrow until its version, licence and distribution terms are provided; print both photo versions without deciding compliance; measure time and peak memory on a Galaxy A23; fictional data; no merge or release | Chat, 27 December |
| Devices | Huawei MatePad SE 10.4 is the second test device; the Samsung installation is to stay untouched by the second test app | Chat, 27 December |
| Test app | Requested: restore main-app backups in the page 4 test app and test with real data on the owner's devices. **Not built; awaiting go-ahead.** This changes "fictional data only" for on-device testing | Chat, 27 December |
| Milestone 3 | Full implementation is **not** authorized | Chat, 27 December |
| Priority | Completing the AI workspace (PR #3) is the only active priority. **Completed: PR #3 merged; replaced by the row below** | Chat, 28 December |
| Deferred | Restored-photo investigation (not a blocker), page 4 testing and remaining backup checks are deferred until the owner reopens them. This also pauses the "Test app" request above | Chat, 28 December |
| Merge order | PR #3 goes into `main` first, subject to owner approval; PR #2 is not merged first; its conflicts are resolved afterwards on its own branch without force-push or history rewrite. **Completed: PR #3, then PR #2, merged** | Chat, 28 December |
| Team | ChatGPT and Claude both consult the four required `.ai/` files before development or substantial project work | Chat, 28 December; `CLAUDE.md` section 8 |
| Priority | After the PR #3 merge, only documentation synchronization is active. PR #2 stays deferred until the owner explicitly authorizes resuming it. **Replaced by the row below** | Chat, 28 December |
| Priority | PR #2 is resumed: synchronize with `main`, test and build a test APK. Keep it draft; do not merge. **Completed and replaced by the rows below** | Chat, 28 December |
| Merge | PR #2 approved and merged into `main` (`2c2f610`); Milestone 2B is complete | Owner, chat, 28 December; GitHub |
| Priority | Documentation-only synchronization after the merge, in a draft PR awaiting owner approval. No code, test, workflow or signing changes, and no release | Chat, 28 December |
| PDF | Method D is the provisional preferred page-4 PDF method; C200 is the fallback. This is not production authorization | Owner report and ChatGPT review, 28 December 2026 |
| PDF | Method D hidden text (`#####`, `Don't Know`, and other template strings) is an open text-layer risk even when the page looks correct. Do not modify the original CSC template; any cleanup must target a generated copy and be re-tested | Samsung report, 28 December 2026 |
| PDF | C300's pixel-difference failure is recorded against the trial's 200 dpi comparison threshold, but the possible 300 dpi/200 dpi resampling mismatch means the cause is unresolved; neither pass nor definitive rendering defect is claimed | Samsung report and owner/ChatGPT review, 28 December 2026 |
| Testing | Samsung SM-A235F / Android 14 and Huawei AGS5-W09 / Android 12 trial outcomes are recorded. The Huawei ZIP is not currently accessible for independent raw-metric reinspection; no missing metrics may be inferred | Owner, 28 December 2026 |
| Testing | Physical A4 printing/photo-size measurement is unavailable and remains unverified; do not ask the owner to obtain printer access | Owner, 28 December 2026 |
| Testing | Excel-for-Android checkbox interaction/save/reopen remains unverified; the structural linked-cell mapping does not prove Android interaction | Owner report and Phase 0 review, 28 December 2026 |


Add new decisions here with date and source. Mark replaced ones instead of deleting them.
