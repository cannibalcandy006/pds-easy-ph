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

Cancelling at step 3 removes the empty file. If Android closes the app there, the empty file can remain; delete it.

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
Add the field to `backup/ProfileJson.kt` and to `full()` in `BackupTest` (the test fails otherwise), raise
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
- The code has had no independent security review.

## Practical limits
- Checking a saved backup needs free phone storage about the size of the file.
- If a save to the database had failed while editing, that unsaved change is not in the backup.
