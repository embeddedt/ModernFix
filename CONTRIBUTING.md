ModernFix builds every supported Minecraft version (1.20.1 on Forge, 1.21.1 and 26.1.2 on NeoForge) from one source tree
using [Stonecutter](https://stonecutter.kikugie.dev/). Run `./gradlew build` to build all of them, or e.g.
`./gradlew :1.21.1:build` for one. The jars end up in `bin/`.

Gradle needs Java 25; the JDKs each version compiles with are downloaded automatically.

The sources in `src/` are written for the active version, 1.20.1. To work on another version, run
`./gradlew "Set active project to 26.1.2"` (or use the Stonecutter task group in your IDE), and switch back with
`./gradlew "Reset active project"` before committing. Code that differs between versions uses Stonecutter comments
(`//? if <26.1`); see `CLAUDE.md` for the conventions.

## Submitting pull requests

Code or documentation contributions are welcome. Please keep the following points in mind:

* Open pull requests against the `stonecutter` branch. A change applies to every supported version unless it is placed
  behind a version condition, so make sure it builds for all of them (`./gradlew build`).

* Please ensure your code is reasonably neat and sufficiently documented. Remember that self-documenting code is always
better.
