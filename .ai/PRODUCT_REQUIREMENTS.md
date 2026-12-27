# Product requirements

Taken from the project mission, the owner's instructions and `docs/`. Status is for `main` unless a branch is named.

| Requirement | Status |
|---|---|
| Usable on an Android phone, without a computer | Data entry works; export is missing |
| Works fully offline, no internet permission | Implemented |
| Never lose or overwrite user data | Autosave, confirmations before removal; no destructive migration |
| Several profiles | Implemented |
| Collect every official PDS field, with official names and section order | Implemented for the four pages and repeated tables |
| Never fill "N/A" or other answers on the user's behalf | Implemented |
| Encrypted, portable backup and restore | `milestone-2b`, not merged; owner reports a Samsung to Huawei restore of information worked; a restored photo did not display, cause unconfirmed |
| Accurate official Excel output | Not implemented; blocked by question 34 verification |
| Faithful PDF output and printing | Not implemented; page 4 trial built, testing deferred |
| Photo 4.5 x 3.5 cm, unfiltered, recent | Not enforced |
| Work Experience Sheet | Out of scope until the official form is supplied |
| Clear instructions and error prevention for non-technical users | Partly: warnings and review screen |

"Production-ready" is the goal stated in the protocol. The app is not there yet: no export, no release signing, no
independent security review.
