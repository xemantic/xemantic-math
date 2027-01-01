# CLAUDE.md

This file captures only what cannot be inferred from the codebase itself.

## Rules for editing this file

Both developers and AI agents are expected to add entries as they encounter surprises.

- **Add an entry** when you encounter something unexpected: a build quirk, a non-obvious constraint, a dependency gotcha, or any behavior that would surprise the next agent or developer.
- **Add an entry** when a developer flags an anti-pattern produced by AI — describe the anti-pattern and the preferred alternative.
- **Do not** add codebase overviews, directory listings, or anything discoverable by reading the source.
- Keep entries concise: the lesson and its non-obvious *why*, grouped under a heading if a theme emerges.
  Name a symbol or test as a pointer, but don't restate what its source comment already says.

## Design goals

Read [DESIGN.md](DESIGN.md) before adding a function or a module: it decides where they go, and lists what is still open.

The [goals in the README](README.md#goals) decide every trade-off here: the library is the API of a Kotlin-to-GLSL (and Filament) compiler plugin first,
and a way to debug such shaders in pure Kotlin, at the highest possible performance, second.

- Do not make a function numerically "better" than its GLSL definition (capping `fract` below 1, overflow-safe `length`, `hypot`, a guarded `normalize`):
  it would hide in the Kotlin run a bug which still happens on the GPU, and it costs time per call.
  Keep the GLSL formula and describe the edge case in the KDoc instead — a code review will keep proposing these as fixes.
- `Float` has 64 bits on JS, so results there differ from the other targets in rounding and range;
  this is accepted, rounding with `Math.fround` would cost more than it is worth.

- Do not add lowercase factory functions (`vec3()`, `mat4f()`) next to the constructors, even though GLSL spells them this way:
  two ways to create the same value cause more confusion than benefit, especially for an LLM writing Kotlin,
  and the compiler plugin translates `Vec3(…)` to `vec3`, `float3` or whatever the target language needs.

## Conventions

### Markdown authoring

Markdown files use [semantic line breaks](https://sembr.org/):
break a line after a sentence,
and optionally at clause boundaries within a long sentence,
so that diffs stay meaningful and reviewable.

There is no column width limit —
never reflow or hard-wrap a paragraph to fit some character count.
Modern editors soft-wrap Markdown visually,
see [DEVELOPMENT.md](DEVELOPMENT.md#markdown-soft-wrapping-in-the-ide) for how to enable it.

### Kotlin Multiplatform

- Code in `commonMain` ships to JVM, JS, Wasm and Native, so it must never reach for `java.*`, `javax.*` or any other JVM-only type (`java.util.ArrayDeque`, `File`, `Thread`, `System.currentTimeMillis`, …), even when dev runs default to `jvmTest`.
  Use the Kotlin stdlib equivalents (`kotlin.collections.ArrayDeque`, `kotlin.time.TimeSource`, `kotlinx.coroutines`), and isolate a genuinely JVM-only API behind `expect`/`actual`.
- `MutableMap.putIfAbsent` is JVM-only and not in the common stdlib.
  For "put only if the key is absent" use `getOrPutIfMissing(key) { value }` (Kotlin 2.4, `@ExperimentalStdlibApi`), not `getOrPut` — `getOrPut` also recomputes when the stored value is `null`, conflating "missing" with "null" ([KEEP-0457](https://github.com/Kotlin/KEEP/blob/main/proposals/stdlib/KEEP-0457-alternative-behavior-for-map-getOrElse.md)).
- Place `@OptIn(...)` at the narrowest scope — on the statement or expression using the experimental API, not on the enclosing function.
  Annotating the whole function silently opts every other call in its body into the same API, hiding future accidental usages.
- A backtick-quoted identifier (e.g. a test name) must not contain CR, LF, or any of ``` ` \ < > [ ] / . : ; * ? " | , # ( ) & ~ @ $ { } ```.
  The JVM accepts most of them, but Native and JS reject them with `Name contains illegal characters: …`, so the strict rules govern — keep to alphanumerics, `_`, `-`, space and `!`.

### Tests

- **Write the failing test first.**
  For any newly found bug, edge case or use case, add a test that reproduces it *before* touching the implementation, watch it fail, then make it pass.
  Add it at the narrowest level that exercises the behavior — an end-to-end test can pass while the bug hides in an untested combination.
  Scratch tests used to probe behavior are fine, but replace them with a named regression test before finishing.
- Tests keep the `// given`, `// when`, `// then` comment structure — AI agents tend to omit it.
  In a functional-style test where the setup is inlined into the action, `// given` may be omitted, but `// when` and `// then` stay.
  A test which is only a list of assertions, each calling the tested function inline (`assert(-Vec2(1.0, -2.0) == Vec2(-1.0, 2.0))`), needs only `// then`:
  moving every result to a value, just to have a `// when`, would double such a test without making it clearer.
- Assert a boolean expression with `assert(expr)` from `com.xemantic.kotlin.test` — it is power-assert-instrumented by the `build-logic` convention plugin, so a failure prints every subvalue of the expression.
  Do not fall back to `assertEquals` / `assertTrue` / `assertNotNull` from `kotlin.test`, which discard that information.
- Keep large collections out of the expression given to `assert`: calculate `val largest = differences.max()` before it, instead of `assert(differences.max() < 1e-12)`.
  The values of all subexpressions are converted to text even if the assertion passes,
  which for 24,000 numbers took 2.5 seconds on macosArm64, and exceeded the 2 seconds which a test may take in the browser.
- Never assert on wall-clock time (a ratio or a bound) in `commonTest`: it runs on every target under whatever CI load there is, and fails with no code change.
  To guard against, say, quadratic backtracking, feed an input large enough that the regression hangs for minutes while the correct code takes milliseconds.

### Working with AI agents

- The `xemantic-math` skill in `skills` is only for the users of the library, who install it in their projects.
  Do not link or copy it to `.claude/skills` or `.agents/skills` here:
  an agent working on the library should analyze its source code, instead of being anchored by the description for the users.
  Update it together with the public API, and compile its examples in a scratch test, also those which it says do not compile.
- In Claude Code "auto mode", never commit on your own — leave the changes in the working tree so the developer can review the diff first, and commit only when explicitly asked.
- The copyright year range (e.g. 2025-2026) is applied on autosave — a new file uses only the current year.

## Known gotchas

- After upgrading the Gradle wrapper, `jvmTest` may fail with `NoSuchFileException: build/test-results/jvmTest/binary/in-progress-results-generic.bin`, because the results of the previous Gradle version are stale — delete `build/test-results` (or run `clean`) and retry.
- Dependabot alerts on `kotlin-js-store/yarn.lock` and `kotlin-js-store/wasm/yarn.lock` concern only the Kotlin/JS test tooling (mocha, karma, webpack),
  none of which ships in the published artifacts —
  dismiss them on GitHub as "vulnerable code is not actually used" instead of forcing versions via yarn resolutions,
  which pins majors the tooling never declared support for.
- The `Reporter option 'alsoWithHtml' has no effect` warning printed by JS/Wasm test tasks
  comes from JetBrains' own `kotlin-web-helpers` npm package ([kotlin-web-helpers#11](https://github.com/Kotlin/kotlin-web-helpers/issues/11)) —
  nothing in this build causes it and there is no knob to suppress it, so leave it alone.
- After a fresh Gradle daemon starts, the first build reports `configuration cache cannot be reused because file '.../caches/jreleaser/jreleaser/<version>/marker.txt' has changed` —
  the JReleaser plugin bumps a banner counter in that file behind Gradle's back on every configuration,
  so the cache is invalidated once per daemon lifetime and reused normally afterwards; it is harmless.
- `versionCatalogUpdate` reports `invocation of 'Task.project' at execution time is unsupported with the configuration cache` and discards the cache entry —
  the version-catalog-update plugin is not configuration-cache compatible yet; the task still updates `libs.versions.toml` correctly, so ignore the warning.
- ABI validation uses the Kotlin Gradle plugin's built-in `abiValidation()`, not the standalone binary-compatibility-validator plugin, so `apiDump` / `apiCheck` do not exist —
  after an intended public API change run `./gradlew updateKotlinAbi`, which rewrites both `api/*.api` (JVM) and `api/*.klib.api` (all non-JVM targets); `check` runs `checkKotlinAbi`.

- The Gradle configuration cache is enabled (`gradle.properties`), so a task action (`doLast { … }`) must not call a function declared in the build script — the script object is not serializable.
  Inline the logic or move the helper into `buildSrc` / an included build, and register tasks with `tasks.register(...)` rather than the `by tasks.registering` delegate.
- A `Regex` used with `matches()` in `commonMain` must be explicitly anchored (`^(?:a|b)$`) when it contains a top-level alternation:
  Kotlin/JS resolves `matches` through the leftmost match, so the first branch wins on a prefix and the whole-input check fails (`0x1F` matched `[0-9]+|0x[0-9a-fA-F]+` as `0`) — the JVM backtracks across the branches and never shows it,
  so a JVM-only test run is not enough evidence for a regex change.
- A `commonMain` `Regex` applied to untrusted input must not repeat a group (`(?:_?[0-9])*`):
  `java.util.regex` matches each repetition one stack frame deeper, so a few thousand repetitions throw `StackOverflowError` — an `Error` nothing catches.
  Repeat a character class instead (`[0-9_]*`) and check what the group expressed by hand.
- `-Xfull-value-classes` marks everything compiled with it as pre-release,
  so any code depending on this library fails with `was compiled by a pre-release version of Kotlin` unless it sets the same flag (or `-Xskip-prerelease-check`).
- `-Xfull-value-classes` also makes `val (x, y) = v` destructure value classes by name, while data classes stay positional in Kotlin 2.5.
  With only `-Xskip-prerelease-check`, or with the language version 2.4, the same line calls `component1()` and `component2()`,
  so `val (y, x) = v` silently gives the opposite result.
- Do not add a scalar function when `kotlin.math` has an overload of the same name and parameters (`sin`, `sqrt`, `max`, …):
  star-importing both packages would make every call ambiguous.
  Add only the vector overloads, users import the `kotlin.math` ones alongside.
- The library has every type and function twice, for `Double` (`Vec3.kt`, `CommonFunctions.kt`) and for `Float` (`Vec3f.kt`, `CommonFunctionsFloat.kt`), tests included.
  A shared interface would be 5 to 18 times slower, so change both copies together.
- The vector functions are `inline` on purpose, despite `NOTHING_TO_INLINE`:
  Kotlin/Native keeps a temporary vector off the heap only if the function creating it was inlined by Kotlin, inlining by LLVM comes too late,
  and on macosArm64 it halves the time of `ParticlesBenchmark.vectors`, and takes 20 to 30 % off its double variant and off `MeshNormalsBenchmark`.
  Large bodies, like `inverse`, stay regular functions to not bloat the binaries.
- On Kotlin/Native the vectors stay 4 to 6 times slower than the same calculation on scalars, while on the JVM they are equally fast.
  Nothing is allocated on the heap anymore, but a value class is not flattened there:
  each temporary vector is an object on the stack, zeroed, written and read back from memory (seen in the disassembly of `ParticlesBenchmark.vectors`).
  Only the compiler can change it, so do not look for the fix in the library, and write a hot loop meant for Native on scalars, as the noise does.
  The proposals to follow are [KT-90090](https://youtrack.jetbrains.com/issue/KT-90090) and [KT-90073](https://youtrack.jetbrains.com/issue/KT-90073), neither is in Kotlin 2.5.0.

## Anti-patterns to avoid

- Do not add content to this file that is already discoverable by reading the source or build scripts — that inflates context without adding signal, reducing AI agent task success rates (see [arxiv 2602.11988](https://arxiv.org/abs/2602.11988)).
