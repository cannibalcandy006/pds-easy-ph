# Backup and Restore

## What a backup holds
All profiles (every field, including details kept under a NO answer), their last-updated times and their photos.
It is one `.pdsbak` file protected by the password. A forgotten password cannot be recovered.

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
a restart or a failure. A file left by a failed or interrupted backup stays. Its name is shown so that you can
check it and delete it yourself. The name is kept in private storage before the file is created; if it cannot be
saved, no file is created. A partial file never restores: missing or changed parts are detected.

Limits:
- Android gives no proof that a file is new. The app relies on the storage provider following Android's rule that a
  created document gets a new ID, and on what it reports. A faulty provider that hands back an existing, empty file
  under a new ID and name would not be detected.
- Another app could write to the new file after the checks. Appending would keep its bytes, and the backup would
  fail its check.
- Some storage providers (often cloud apps) offer no folder choice, or cannot pass these checks. They cannot be
  used for saving.
- After an interruption the app cannot tell whether the file was created, or is complete, and it shows the name
  requested if the provider had not yet answered. A backup that finished just before the app closed may be
  reported as unfinished. "Restore backup" tells whether it opens.
- Empty or partial files can pile up until you delete them. If the app's data is cleared, the reminder is lost.
- Choosing a folder lets the app see the file names in it while it runs. Access is not kept after the app closes.
- "Backup complete" means the storage provider returned the whole file correctly. A cloud provider may still be
  uploading it.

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
