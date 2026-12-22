---
description: Write the CHANGELOG.md entry for the next release, or for a given version and range. Use when the user wants to write or backfill a changelog entry.
disable-model-invocation: true
argument-hint: [version and range, e.g. "5.28.0: from c2191df3 to the heads of origin/1.20 and origin/1.21.1"]
---

Write one entry of `CHANGELOG.md` and stage it. Never commit.

Every push to `stonecutter` is a release of every Minecraft version, and its CurseForge/Modrinth changelog is the top entry of `CHANGELOG.md` if that entry's heading is the release's version. So an entry describes everything a player gets by updating from the previous entry's version.

## 1. Version and range

**No argument:** the entry is for the commit the user is about to make.

- Version: the patch number counts the first-parent commits since `release_line.txt` last changed (`buildSrc/src/main/kotlin/GitVersionSource.kt`). So a commit that changes the release line is that line's `.0`, and any other commit is the next patch:
  - If `release_line.txt` has staged changes (`git diff --cached --quiet -- release_line.txt` fails), the version is `<staged release line>.0`, read with `git show :release_line.txt`.
  - Otherwise it is `<release line>.<N+1>`, where N is `git rev-list --count --first-parent <last commit touching release_line.txt>..HEAD`.
  - If `release_line.txt` has unstaged changes, stop and ask, since whether they'll be committed decides which case applies.
- Range: the commits after the last commit that touched `CHANGELOG.md` (`git log -1 --format=%H -- CHANGELOG.md`), up to HEAD, plus the staged changes other than `CHANGELOG.md`.
- If the top entry already has this version, replace it.

**With an argument (`$ARGUMENTS`):** it names the version and describes the range in words, possibly spanning several of the old per-version branches (`origin/1.20`, `origin/1.21.1`, `origin/26.1`). Resolve it to concrete `base..head` ranges, show them to the user with commit counts, and confirm before reading. The entry goes at its version-order position, not necessarily the top.

Before `stonecutter`, each Minecraft version had its own branch and version numbers, and changes reached newer versions through merges, sometimes much later. So an old-branch range is worked out per Minecraft version: a change belongs to this entry, for a given Minecraft version, if this release is the first `.0` entry for that version whose builds include it. Changes shipped in an `X.Y.z` patch build count towards the next `.0` entry.

- For each version, find its end point: the commit on its branch that set release line `X.Y` (`git log --first-parent --format='%h %s' origin/<branch> -- release_line.txt`). If the branch never reached `X.Y`, use the last commit built before the version moved to `stonecutter` (the branch head). The start point is the previous entry's end point for that version. For a `stonecutter` version, the end point is `stonecutter` itself.
- The version's commits are `git rev-list --no-merges <start>..<end>`. This includes changes merged in from older branches. Read each commit once, and record which versions' lists contain it: those are the versions it can be tagged with.

The supported Minecraft versions are the ones in `settings.gradle.kts`.

## 2. Investigate

Read every commit's message and full diff. Commits that only touch CI, scripts, docs, tests or build tooling can be dismissed from their file list. For each remaining commit, establish:

- **Effect on players:** what changes for someone playing or building a modpack, and under what conditions. Read linked issues (`Fixes #N`) with `gh issue view N; gh issue view N --comments`; the second prints only the comments.
- **Stability level:** code behind `@RequiresFeatureLevel(FeatureLevel.BETA)` (on a package's `package-info.java` or on a mixin class) or an `activeFeatureLevel()` check doesn't run at the default level. `diff <(scripts/feature-gates.sh beta <base>) <(scripts/feature-gates.sh beta <head>)` lists the gates added and removed across the range (omit `<head>` to read the working tree); a removed gate is a promotion.
- **Minecraft versions affected:** follow the Stonecutter rules in CLAUDE.md. A change can be confined by the `files.disable` lists in `build.gradle.kts`, a whole-file `//? if` wrapper, a `//? if` block around the changed lines, or `versions/<version>/` files. For a commit from an old branch, start from the versions whose lists contain it (see step 1) and drop any where its code isn't built, such as a Forge-only file merged into a NeoForge branch.
- **Whether a fixed bug predates the range:** find the commit that introduced it (`git blame`/`git log` on the fixed code, or the version in the issue with `scripts/find-commit-for-version.py`) and check `git merge-base --is-ancestor <commit> <start>`, using the start point of each version the fix applies to.
- **Credits:** commit authors other than embeddedt, `Co-authored-by` trailers, and people thanked in commit messages. Confirm GitHub logins with `gh api users/<login>`.

For more than about 15 commits, split them across subagents with `model: sonnet`, in batches of 20–30. Give each subagent these rules and ask for one line per commit: user-visible or not, option name, versions affected, BETA-gated or not, whether the bug predates the range, the effect in player terms, and credits. Check any surprising verdict yourself before relying on it.

## 3. Draft and stage

Draft the entry in chat, list what you left out and why in one line each, and ask the user for credits beyond those found. Revise until the user approves. Then write it into `CHANGELOG.md` and run `git add CHANGELOG.md`. Do not commit.

## Format

```markdown
# 5.29.4

Summary paragraph, only when the rules below call for one.

## Now enabled by default

- ...

## Performance

- Reduced time spent on X when Y (1.20.1 only).
  - Credit to [@login](https://github.com/login) for profiling this.

## Memory usage

## Bugfixes

## Other changes
```

- Heading `# X.Y.Z`, no date, no "v".
- Sections in this order, each only when it has items: Now enabled by default (BETA promotions and new defaults), Performance, Memory usage, Bugfixes, Other changes (config, UI, compatibility behaviour, dropped support). Other headings only come from the user.
- `-` bullets, with 2-space-indented `-` sub-bullets at most one level deep. Sub-bullets are only for caveats, credits, and "will be enabled by default in a future release" notes.
- If nothing qualifies, the body is the single line `No player-facing changes.`, or `No changes at the default stability level.` if the only changes are BETA-gated.

## Guidelines

**What goes in**

- Only changes a player or modpack developer on the default stability level could notice: performance, memory use, fixed bugs and crashes, changed behaviour or config, compatibility.
- Leave out build, CI, scripts, docs, tests, refactors, log-level tweaks, and anything BETA-gated. A promotion out of BETA is described in full, as a new feature.
- Leave out a bug that was both introduced and fixed within the range. Include fixes for bugs that predate it, including Minecraft and Forge bugs that ModernFix now works around.

**Each bullet**

- Write for players: what changed for them and when, not how. Never name classes, mixins or methods. Name only what players can see: option names, JVM flags, log messages, mod names.
- Start with a past-tense verb (Fixed, Reduced, Improved, Added, Removed). Aim for one sentence.
- Option names in full, in backticks: `mixin.perf.cache_strongholds`.
- Bugfixes describe the symptom players saw ("Fixed a crash when joining a world with X installed"), not the cause.
- Give numbers only if a commit or issue measured them ("saves about 10MB", "roughly 25% faster"). Never estimate. "Significantly", "greatly" and similar words need a number behind them.
- A change that affects only some Minecraft versions ends with "(1.20.1 only)" or "(1.21.1 and 26.1.2 only)", before the full stop. Use the versions from `settings.gradle.kts`, never loader names.
- If a change can break other mods, add a sub-bullet saying what to disable: "If X stops working, try disabling `option`."
- Breaking changes start with `**Breaking change:**`.
- First person singular ("pointing me to"), never "we". No exclamation marks or emoji. Never use "various", "under the hood", "seamless", "enhanced", "stability improvements", "quality of life", or "This release brings".
- No issue numbers.

**Grouping**

- Crashes, data loss and widely noticed bugs each get their own bullet.
- Narrow compatibility fixes share one bullet: "Fixed compatibility issues with Prefab, Moonrise and Distant Horizons".
- Related commits become one bullet describing the end result.
- No "Minor bugfixes" catch-all: name the fix or leave it out.

**Credits**

- Code by someone else: inline "(from [@login](https://github.com/login))". Profiling, debugging or other help: a sub-bullet "Credit to [@login](https://github.com/login) for ...".
- Credit only people found in step 2 or named by the user. Never credit embeddedt. Without a GitHub account, link the profile the commit links, or give the name unlinked.

**Summary paragraph**

- Only in `.0` entries or entries with four or more bullets. One or two sentences naming the two or three most important changes concretely ("This release speeds up world generation and enables `mixin.perf.faster_capabilities.bytecode_analysis` by default."). No adjectives about the release itself.
