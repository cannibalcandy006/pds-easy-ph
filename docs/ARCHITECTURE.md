# Architecture

Single Gradle module, Kotlin and Jetpack Compose, fully offline (no internet permission).

| Package (`ph.pdseasy`) | Contents |
|---|---|
| `model` | Approved data model, table capacities, input validation, draft review. Room annotations only for embedding. |
| `data` | Room entities and DAO, `ProfileRepository`, `AutoSaver`, `Photos` |
| `ui` | Navigation, profile list, section menu, `EditorViewModel` |
| `ui/components`, `ui/sections` | Field controls, repeated-entry lists, one file per group of sections |

- `EditorViewModel` holds one profile in memory. Each change is saved after 500 ms, and on leaving the screen or app.
- A save rewrites the profile and its rows in one transaction. It does not change the name and cannot recreate a deleted profile.
- Text is `String?`: null is unanswered, "N/A" is entered by the user.
- The database is not encrypted (owner decision). Android cloud backup is off.

## Before release
- Enable Room `exportSchema` and add migrations for every schema change.
- Verify the question 34 checkboxes before releasing Excel export.
