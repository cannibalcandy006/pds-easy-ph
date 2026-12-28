# Architecture

[docs/ARCHITECTURE.md](../docs/ARCHITECTURE.md) is the detailed record. This is the summary.

## On `main`
One Gradle module (`:app`), package `ph.pdseasy`.

| Package | Contents |
|---|---|
| `model` | Data model, capacities, validation, review, country search |
| `data` | Room entities and DAO, `ProfileRepository`, `AutoSaver`, `Photos` |
| `ui`, `ui/components`, `ui/sections` | Compose screens and controls |

- Room database `pds.db`, version 1; schema committed in `app/schemas/`. The database is not encrypted.
- `EditorViewModel` holds one profile and saves after 500 ms and on leaving.
- Versions: AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Room 2.6.1, Robolectric 4.14.1, Gradle 8.9.

`Photos` keeps each photo as a file in app-private storage; the profile stores only its name. A file that cannot be
decoded shows no preview and no message.

## Backup (Milestone 2B, on `main`)
Package `backup`: one password-protected `.pdsbak` file, AES-256-GCM, PBKDF2-HMAC-SHA256 with 600,000 iterations.
Restore only adds profiles. The app never deletes a document. No database schema or dependency change.
Photo comparison (`BackupStore.match()`) checks presence, then size, then a SHA-256 read in 64 KB chunks. A photo larger than 20 MB
is treated as different without being read. **The oversized-photo size comparison has no direct regression test yet:**
the 3 GB sparse-file test uses a backup with no photo, so it stops at the presence check.

Details: `docs/BACKUP_AND_RESTORE.md`.

## Added on `poc/page4-pdf` (experiment, never to be merged as is)
Module `pdfpoc`, app ID `ph.pdseasy.pdfpoc`, no permissions. Fills page 4 of a template chosen on the phone with
fictional data, two ways:

- **D:** PdfBox-Android 2.0.27.0 writes on the original page (with Bouncy Castle 1.72 as a dependency).
- **C:** `PdfRenderer` pictures the page at 200 or 300 dpi and `PdfDocument` draws over it. No library.

## Export direction (proposed, not approved)
[docs/EXPORT_TECHNICAL_EVALUATION.md](../docs/EXPORT_TECHNICAL_EVALUATION.md) recommends patching a copy of the
official workbook for Excel, then PDF. No export design has been approved for the app.

## Build
`.github/workflows/check.yml` builds, tests and lints on pushes and pull requests. Push and manual runs sign with the
test key from repository secrets and upload a debug APK for 30 days; pull request runs upload nothing.
On `poc/page4-pdf` only, `check.yml` ignores `poc/**` pushes and `pdfpoc.yml` builds the trial app without secrets.
