# Shared AI workspace (Level 1)

One place where ChatGPT, Claude and the project owner read the same project facts.
It is documentation only: nothing here is used by the app or the build.

**State as of 28 December 2026.**

**Before development or substantial project work, both ChatGPT and Claude read:** this file, [CURRENT_STATUS.md](CURRENT_STATUS.md), [DECISIONS.md](DECISIONS.md) and
[HANDOFF.md](HANDOFF.md). The same rule is in section 8 of [CLAUDE.md](../CLAUDE.md). Until these files are on `main`, read them on the
`docs/ai-workspace` branch.

| Role | Who | Does |
|---|---|---|
| Owner | The project owner | Final decisions, device testing, merge and APK approval |
| Planner and reviewer | ChatGPT | Roadmap, architecture, review, acceptance criteria |
| Developer | Claude | Implementation, debugging, build verification |

The full working protocol is [CLAUDE.md](../CLAUDE.md). The two assistants do not talk to each other; the owner carries
messages and links between them.

| File | Contents |
|---|---|
| [PROJECT_OVERVIEW.md](PROJECT_OVERVIEW.md) | What the app is, what exists, what does not |
| [PRODUCT_REQUIREMENTS.md](PRODUCT_REQUIREMENTS.md) | What the product must do, with status |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Code layout, data, backup, build |
| [CSC_REQUIREMENTS.md](CSC_REQUIREMENTS.md) | Official form rules and template status |
| [DEVELOPMENT_RULES.md](DEVELOPMENT_RULES.md) | Boundaries for any change |
| [CURRENT_STATUS.md](CURRENT_STATUS.md) | Branches, pull requests, builds, waiting items, open questions |
| [DECISIONS.md](DECISIONS.md) | Owner-approved decisions |
| [ROADMAP.md](ROADMAP.md) | Done, active, deferred, not authorized |
| [TESTING_GUIDE.md](TESTING_GUIDE.md) | Automated and phone testing |
| [HANDOFF.md](HANDOFF.md) | Handover process, review findings and latest entries |

## When sources disagree
1. The owner's latest instruction.
2. [DECISIONS.md](DECISIONS.md).
3. For what is implemented: the code, on the branch named in CURRENT_STATUS.
4. For CSC rules: the official CSC files.
5. Other documents. Record the conflict under open questions in CURRENT_STATUS.

## Keeping it accurate
- Follow the process at the top of HANDOFF.md after every significant task.
- These files are current only where they have been committed. Check GitHub before relying on a commit or state.
- Write only what was checked. Say who reported a phone test result.
- Never add personal data, passwords, keys or filled forms. **This repository is public.**
- Detailed records stay in [`docs/`](../docs); link to them instead of copying them.
