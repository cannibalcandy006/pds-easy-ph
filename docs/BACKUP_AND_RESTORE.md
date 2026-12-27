# Backup and Restore

## What a backup holds
All profiles (every field, including details kept under a NO answer), their last-updated times and their photos.
It is one `.pdsbak` file protected by the password.

**A forgotten password cannot be reset or recovered, by anyone. The backup then stays unreadable for good.** Write
it down and keep it somewhere safe. The app asks you to confirm this before saving.

## Creating a backup
1. Tap "Create backup".
2. Choose a folder in Android's folder picker. Android 11 and later do not allow the top of the phone's storage or
   the Download folder itself; a folder inside Download, or Documents, works.
3. Enter and confirm the password.
4. The app creates a new file in that folder, named with the date, time and a random part, and encrypts into it.
5. The app reads the file back and verifies it.

No file exists before step 4, so going back or cancelling leaves nothing behind.

### When the app writes
All of these must hold, otherwise it writes nothing and asks for another folder or reports the problem:
- The folder accepts new files and can be listed completely (not still loading, no error).
- The new file's ID and name were not in the folder before it was created.
- The provider reports the new file as 0 bytes, and the file, once opened, holds 0 bytes. An unknown size fails.
- The file is opened in append mode, so bytes already in a file would not be replaced or cut off.

A zero size alone is never taken as proof that a file is new.

### The app never deletes a document
There is no deletion, renaming or truncation of documents anywhere in the app, including after Back, cancellation,
a restart or a failure. The file name is kept in private storage before the file is requested; if it cannot be
saved, no file is requested. A partial file never restores: missing or changed parts are detected.

What you are told, and it is only suggested that you delete a file once the app has started writing it:

| What happened | Message |
| --- | --- |
| The folder cannot be checked | No backup data written; existing files untouched |
| The storage gave no usable answer, another app's file, or a file that fails a check | The file may or may not exist; nothing written |
| The new file could not be opened as empty | Nothing written to it; the app did not change or delete it |
| The new file was created but writing never started | Nothing written; the file was left empty |
| Writing or the final check failed | The file may be incomplete; check it with "Restore backup" |

Warnings have no limit and no expiry. They stay until you press OK under them on the backup screen. If their record
is damaged, that is reported too. Removing the app or clearing its data removes them.

### Storage and cloud limitations
- "Backup file checked" means the storage app returned the whole file correctly to this phone. A cloud app may
  answer from a copy on the phone. **It does not mean an upload has started or finished.** Check in the cloud app.
- Some storage apps (often cloud apps) offer no folder choice, cannot list a folder at once, report no file size or
  cannot append. They are refused, sometimes after they have made an empty file.
- For a cloud file, the size the app checks may be that of a temporary copy, not of the file in the cloud.
- Real-device use so far (reported by the owner): backup on a Samsung Galaxy A23, restore on a Huawei MatePad SE 10.4
  (test Builds #53, #55 and #57). With Builds #55 and #57 and a fictional profile, the restored photo displayed, also after reopening.
  Which storage apps were used was not reported; USB and cloud storage are not reported as tried. An earlier report of
  a restored photo not displaying is unexplained. See the report in `DEVICE_TESTING_GUIDE.md`.

Other limits:
- Android gives no proof that a file is new. The app relies on the storage provider following Android's rule that a
  created document gets a new ID, and on what it reports. A faulty provider that hands back an existing, empty file
  under a new ID and name would not be detected.
- Another app could write to the new file after the checks. Appending would keep its bytes, and the backup would
  fail its check.
- A backup that finished just before the app closed may be reported as unfinished. "Restore backup" tells whether
  it opens.
- Empty or partial files can pile up until you delete them.
- Choosing a folder lets the app see the file names in it while it runs. Access is not kept after the app closes.

## File format, version 1
All numbers are big-endian.

| Part | Content |
| --- | --- |
| Header, 55 bytes | `PDSEZBAK`, container version (2), KDF id (1), iterations (4), salt (32), nonce prefix (8) |
| Record 0 | Manifest: JSON with versions, creation time, profiles, and each photo's size and SHA-256 |
| Records 1..n | One photo each |

Each record is a 4-byte length followed by AES-256-GCM ciphertext and tag. Its nonce is the prefix and the record
number; the header and record number are authenticated. The key is PBKDF2-HMAC-SHA256, 600,000 iterations, of the
NFC-normalized password. Limits: manifest 16 MB, photo 20 MB, file 512 MB, iterations 600,000 to 5,000,000.

## Restore rules
- The file is copied, still encrypted, into private storage and checked completely before anything changes.
- Profiles are only inserted, all or none. A profile whose ID is taken gets a new ID, a new photo name and
  "(restored)" after its name.
- A journal lists new photo files, so that an interrupted restore is cleaned up at the next start.

## Changing the data model
Add the field to `backup/ProfileJson.kt` and to `full()` in `BackupTest` (tests fail otherwise, also for a field
with a default and for a new database column), raise
`PAYLOAD_VERSION`, and keep reading older versions. Raise `DATABASE_VERSION` with the database version.
Never rename a field or an enum value. `fictional-v1.pdsbak` must stay readable
(its password is the fictional one in the test).

## Security limitations
- Anyone with a copy of the file can try passwords offline without limit. A weak password can be cracked.
- PBKDF2 is not memory-hard: graphics cards speed up guessing more than they would with Argon2id.
- The file name, size and date are visible.
- A file is not signed: restore only files you made.
- The database on the phone is not encrypted.
- The password and decrypted data are in memory for a while and cannot be reliably wiped.
- A compromised phone or keyboard can capture the password. Screenshot blocking covers only the backup screen.
- A cloud folder chosen in the folder picker may upload the encrypted file.
- The password is checked for length only, not for how easy it is to guess.
- A large file that is not a backup is copied (up to 512 MB) before it is rejected.
- A deliberately built backup with a huge number of profiles could make the app slow or run out of memory.
- Keys are not wiped from memory after use.
- The code has had no independent security review.

## Practical limits
- Checking a saved backup needs free phone storage about the size of the file.
- Rotating the phone on the restore list resets which profiles are ticked.
- If a save to the database had failed while editing, that unsaved change is not in the backup.
