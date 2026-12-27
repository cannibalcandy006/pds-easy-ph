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
| Signing date | Not copied automatically unless official instructions confirm it | Chat |
| Question 34 | Checkbox verification blocks Excel export | Repo and chat |
| Work Experience Sheet | Out of scope until the official form is supplied | Repo: `docs/FIELD_MAPPING_REVIEW.md` |
| Backup | Password-protected AES-256 encryption | Repo: same |
| Backup | Destination chosen before password; app never deletes or replaces a document; restore only adds | Repo: `docs/BACKUP_AND_RESTORE.md` on `milestone-2b` |
| Signing | Test key only in repository secrets; keep it and the certificate unchanged | Repo: `docs/DEVICE_TESTING_GUIDE.md`; chat |
| Data | Fictional data only in the repository and tests | Repo: `README.md` |
| Compatibility | Package name unchanged; Build #23 and later stay compatible; stop before any migration | Chat |
| CSC form | No invented, renamed or rearranged fields; original workbook unmodified; CSC typos preserved | Chat |
| Team | ChatGPT plans and reviews, Claude develops, owner decides | Repo: `CLAUDE.md` |
| PDF | Excel Android export accepted as a **provisional** template for a page 4 trial only | Chat, 27 December |
| PDF trial | Separate branch and app `ph.pdseasy.pdfpoc`; manual workflow without signing secrets; PdfBox-Android in the trial only; no Liberation Sans Narrow until its version, licence and distribution terms are provided; print both photo versions without deciding compliance; measure time and peak memory on a Galaxy A23; fictional data; no merge or release | Chat, 27 December |
| Milestone 3 | Full implementation is **not** authorized | Chat, 27 December |

Add new decisions here with date and source. Mark replaced ones instead of deleting them.
