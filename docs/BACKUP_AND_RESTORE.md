# Backup and Restore

## What a backup holds
All profiles (every field, including details kept under a NO answer), their last-updated times and their photos.
It is one `.pdsbak` file protected by the password. A forgotten password cannot be recovered.

## Creating a backup
1. Tap "Create backup".
2. Choose the destination in Android's file picker.
3. Enter and confirm the password.
4. The app encrypts directly into that file.
5. The app reads the file back and verifies it.

### Unfinished backups
The chosen file is recorded in private storage until the backup ends. It is deleted only if the picker created it
for this backup (empty, and dated between the opening of the picker and now, within 3 seconds) and, when cleaned
up later, it still has the same name and time and is still empty. This happens on "Back", when the screen is closed for good, and at the next
start or visit to the backup screen. A new file whose writing or checking fails is deleted; a partial file left by
a closed app is kept and reported, never deleted. A partial file never restores: missing parts are detected.

Limits set by Android and storage providers:
- No code runs when Android kills the app. Cleanup waits until the app is opened again.
- If the app is removed or its data cleared first, the file stays.
- If the app is killed after the picker creates the file but before the app receives it, or the task is closed
  while the picker is open, the app never learns of the file.
- A provider may refuse deletion, not keep access after the app closes, or be unavailable (unplugged drive).
  An unavailable one is retried; otherwise the file name is shown so the user can delete it.
- A provider that reports no file time, or a clock far from the phone's, gives no proof that the file is new,
  so it is never deleted.
- Android does not say whether the picker created a file, so this is inferred. An empty file that something else
  changed while the picker was open, and that you then chose to overwrite, would count as new.
- There is an instant between the last check and the deletion in which another app could change the file.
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
- A cloud folder chosen in the file picker may upload the encrypted file.
- The password is checked for length only, not for how easy it is to guess.
- A large file that is not a backup is copied (up to 512 MB) before it is rejected.
- A deliberately built backup with a huge number of profiles could make the app slow or run out of memory.
- Keys are not wiped from memory after use.
- The code has had no independent security review.

## Practical limits
- Checking a saved backup needs free phone storage about the size of the file.
- Rotating the phone on the restore list resets which profiles are ticked.
- If a save to the database had failed while editing, that unsaved change is not in the backup.
