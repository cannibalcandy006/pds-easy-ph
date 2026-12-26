# Architecture

Single Gradle module, Kotlin and Jetpack Compose, fully offline (no internet permission).

| Package (`ph.pdseasy`) | Contents |
|---|---|
| `model` | Approved data model, table capacities, input validation, draft review. Room annotations only for embedding. |
| `data` | Room entities and DAO, `ProfileRepository`, `AutoSaver`, `Photos` |
| `backup` | Encrypted file format, data mapping, restore, safe creation of backup files |
| `ui` | Navigation, profile list, section menu, `EditorViewModel`, backup screen and `BackupViewModel` |
| `ui/components`, `ui/sections` | Field controls, repeated-entry lists, one file per group of sections |

- `EditorViewModel` holds one profile in memory. Each change is saved after 500 ms, and on leaving the screen or app.
- A save rewrites the profile and its rows in one transaction. It does not change the name and cannot recreate a deleted profile.
- Text is `String?`: null is unanswered, "N/A" is entered by the user.
- The database is not encrypted (owner decision). Android cloud backup is off.

## Database and migrations
- Room database `pds.db`, version 1. Schema: `app/schemas/`. CI fails if entities change without a committed schema.
- To change it: raise the version, add a `Migration` to `PdsDatabase.MIGRATIONS`, commit the new schema,
  and add a test that migrates from the previous one. Never use destructive migration.
- A missing migration, or installing an older version over a newer database, fails on opening; data is not erased.
- Version 1 is the first, so there is no migration to test yet. Updates keep data only if the
  signing key and application id stay the same.
- A future release key differs from the debug key: test installs cannot be upgraded to a release.

## Data safety
- Every child table is keyed by profile and deleted with it (foreign key cascade).
- Profile, entry and photo removal ask for confirmation. There is no undo.
- Backup only reads profiles; restore only inserts. See `BACKUP_AND_RESTORE.md`.
- At start, the app removes what an interrupted restore left in its private storage and reports unfinished backups. It never deletes a document in the user's storage.
- Question 34 checkboxes must be verified before Excel export is released.
