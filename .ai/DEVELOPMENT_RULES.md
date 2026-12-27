# Development rules

## Before and after work
- Read `.ai/README.md`, `CURRENT_STATUS.md`, `DECISIONS.md` and `HANDOFF.md` before development or substantial project work (ChatGPT and Claude alike).
- Follow the handoff process in `HANDOFF.md` after every significant task.

## Approval
- Do not merge, publish, release, sign or distribute an APK without the owner's authorization.
- Implement only what has been approved. A proposal or audit finding is not approval.
- One dedicated branch and pull request per piece of work; keep pull requests draft until the owner decides.
- No force-push or history rewriting.
- Do not rely on GitHub to enforce these. The rulesets endpoint returned an empty list, and branch protection is
  unverified until the owner confirms it in GitHub Settings (see CURRENT_STATUS).

## Security and privacy
- **The repository is public.** Never commit personal data, filled forms, backups, official template files, keystores,
  passwords or other credentials.
- Use fictional data in the repository and automated tests. Real data is allowed only for the owner's own testing, on
  the owner's devices.
- Do not replace, regenerate, expose or change the test signing key, alias, passwords or repository secrets.
  Public certificate SHA-256: `ebd788c6f70ce95bdc64baa81d089cb3621713fe133af48ff8c9f09b22c5d72e`.
- No internet permission.

## User data
- Do not change the package name `ph.pdseasy`.
- Keep profiles made by Build #23 and later readable.
- Do not rename Room entities, columns or enum values without need. If a migration seems necessary, stop and explain
  first. Never use destructive migration.
- Do not ask the owner to uninstall the app or clear its data.

## Quality
- Inspect the repository before changing it.
- Never claim something works without checking; a passing build is not proof of function.
- Report: branch, commit SHA, files, summary, build and test results, limitations, pull request link.
- The assistants challenge each other's plans and findings with evidence.

## CI behaviour to remember
Any push to an ordinary branch, including `main`, builds and uploads a test APK artifact. For documentation-only
commits, put `[skip ci]` in the commit message.
