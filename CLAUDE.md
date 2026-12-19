This is the canonical source repository for the ModernFix project. One source tree builds every supported Minecraft version with Stonecutter: `settings.gradle.kts` lists the versions, and `versions/<version>/gradle.properties` holds each version's loader and dependency versions.

Releases are not tagged: every commit pushed to the `stonecutter` branch is a release of every version.
The version is `<release_line.txt>.<first-parent commits since release_line.txt last changed>`. Leave `release_line.txt` alone unless a commit adds a non-bugfix change (e.g. a feature) that isn't gated behind a stability level; then bump its minor version, so that commit becomes `.0`.

The only supported loader is Forge on 1.20.1 and NeoForge on newer versions, so option descriptions don't need loader prefixes like "(Forge)".

## Stonecutter

- `src/` is written for the active version, 1.20.1 (Forge); code for other versions sits in commented-out branches. Commit with 1.20.1 active (`./gradlew "Reset active project"`).
- Choose the lightest way to express a version difference, in this order:
  1. Renames shared by many files (Forge to NeoForge packages, Minecraft renames in 26.1) are global replacements in `build.gradle.kts`.
  2. A rename confined to one file is a local replacement after the package line (`//~ if >=26.1 'old' -> 'new' as _`).
  3. Otherwise use a `//? if` conditional around whole statements, methods or annotations, never part of one. Use the `forge`/`neoforge` constants for loader differences and version predicates (`<26.1`) for Minecraft changes.
  4. A file rewritten for one version is split into `<Class>_NeoForge` or `<Class>_26_1`. A file that exists in only some versions, including each split copy, is wrapped whole: `//? if neoforge {` as its first line and `//?}` as its last. A package that exists in only some versions goes in the matching `files.disable` list in `build.gradle.kts` instead.
- Replacements must be reversible: the replacement text must not already occur in the files they apply to, or switching the active version back corrupts them.
- Unused imports fail the build in every version, so an import needed by only some versions goes in a conditional group after the shared imports.
- `./gradlew build` builds and checks all versions; run it before pushing.

## Patterns

- Every config option is declared by `@ModOption` on the `package-info.java` of its package (`common/mixin/perf/foo` is `mixin.perf.foo`): its description, default, and the mods it is disabled with. The build fails if a mixin package lacks one. An option checked only from code outside the mixin tree gets a package holding just its `package-info.java`. Don't add option names or descriptions to `en_us.json`; they are generated from the annotations.
- Option descriptions are shown to players in the config screen. Write them for players, not developers: say what the option improves and what to try if something breaks, without implementation details.
- Mixins are autodiscovered with a custom annotation processor; there is no mixin json file that must be edited to register them.
- Keep logic used by only one mixin inside that mixin as `@Unique` (static) methods. Add a separate helper class only when several mixins share the code or it needs its own state.
- In hot code that visits several nearby positions, reuse one `BlockPos.MutableBlockPos` (`setWithOffset`) instead of allocating with `relative()`/`below()`/`offset()`. This is safe when the position is only passed to calls that read it, like `getBlockState` or `getCollisionShape`. Use an immutable `BlockPos` if anything stores it, such as a scheduled tick, a map key or a lambda.
