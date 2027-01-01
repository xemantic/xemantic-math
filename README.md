# xemantic-math

GLSL-style vector and matrix math for Kotlin Multiplatform, in double and single precision

[<img alt="Maven Central Version" src="https://img.shields.io/maven-central/v/com.xemantic.math/xemantic-math-core">](https://central.sonatype.com/artifact/com.xemantic.math/xemantic-math-core)
[<img alt="GitHub Release Date" src="https://img.shields.io/github/release-date/xemantic/xemantic-math">](https://github.com/xemantic/xemantic-math/releases)
[<img alt="license" src="https://img.shields.io/github/license/xemantic/xemantic-math?color=blue">](https://github.com/xemantic/xemantic-math/blob/main/LICENSE)

[<img alt="GitHub Actions Workflow Status" src="https://img.shields.io/github/actions/workflow/status/xemantic/xemantic-math/build-main.yml">](https://github.com/xemantic/xemantic-math/actions/workflows/build-main.yml)
[<img alt="GitHub branch check runs" src="https://img.shields.io/github/check-runs/xemantic/xemantic-math/main">](https://github.com/xemantic/xemantic-math/actions/workflows/build-main.yml)
[<img alt="GitHub commits since latest release" src="https://img.shields.io/github/commits-since/xemantic/xemantic-math/latest">](https://github.com/xemantic/xemantic-math/commits/main/)
[<img alt="GitHub last commit" src="https://img.shields.io/github/last-commit/xemantic/xemantic-math">](https://github.com/xemantic/xemantic-math/commits/main/)

[<img alt="GitHub contributors" src="https://img.shields.io/github/contributors/xemantic/xemantic-math">](https://github.com/xemantic/xemantic-math/graphs/contributors)
[<img alt="GitHub commit activity" src="https://img.shields.io/github/commit-activity/t/xemantic/xemantic-math">](https://github.com/xemantic/xemantic-math/commits/main/)
[<img alt="GitHub code size in bytes" src="https://img.shields.io/github/languages/code-size/xemantic/xemantic-math">]()
[<img alt="GitHub Created At" src="https://img.shields.io/github/created-at/xemantic/xemantic-math">](https://github.com/xemantic/xemantic-math/commits)
[<img alt="kotlin version" src="https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fxemantic%2Fxemantic-math%2Fmain%2Fgradle%2Flibs.versions.toml&query=versions.kotlin&label=kotlin">](https://kotlinlang.org/docs/releases.html)
[<img alt="discord users online" src="https://img.shields.io/discord/811561179280965673">](https://discord.gg/vQktqqN2Vn)
[![Bluesky](https://img.shields.io/badge/Bluesky-0285FF?logo=bluesky&logoColor=fff)](https://bsky.app/profile/xemantic.com)

> [!NOTE]
> This project is at its very beginning, and the API may change.

## Goals

1. **An API for shaders written in Kotlin.**
   The library is the vocabulary of a compiler plugin, which translates shaders written in Kotlin to GLSL and to [Filament](https://google.github.io/filament/) materials.
   The types and functions therefore follow GLSL, in their names and in their meaning.
2. **Debugging these shaders in pure Kotlin, as fast as possible.**
   The same shader code runs on the CPU, where it can be tested and stepped through in a debugger.
   Such a run is only worth something if it computes what the GPU computes, so the functions follow the GLSL definitions also in their edge cases,
   like `fract()` reaching 1 or `length()` overflowing for huge vectors, instead of improving on them.

## Modules

| Module | Purpose |
|---|---|
| `xemantic-math-core` | Vectors, matrices, and the functions of GLSL, in the package `com.xemantic.math` |
| `xemantic-math-noise` | Simplex, Perlin and a faster gradient noise in two and three dimensions, fractal noise (fbm), a fast noise for seamless textures, and a hash function for random numbers, for the CPU only until the compiler plugin supports functions of libraries |
| `xemantic-math-test` | Comparing numbers, vectors and matrices with a tolerance, see [Testing](#testing) |
| `xemantic-math-transform` | Quaternions for rotations, for the CPU only, a shader gets the rotation as a matrix |
| `xemantic-math-benchmarks` | Vectors compared to scalars, not published, see [DEVELOPMENT.md](DEVELOPMENT.md#benchmarks) |

## Usage

In `build.gradle.kts` add:

```kotlin
dependencies {
    implementation("com.xemantic.math:xemantic-math-core:…")
}
```

Multi-field value classes are experimental in Kotlin 2.5,
so a project using this library has to enable them too, otherwise the compiler rejects it as pre-release:

```kotlin
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xfull-value-classes")
    }
}
```

Do not use `-Xskip-prerelease-check` in its place, although it silences the same error.
Only `-Xfull-value-classes` makes `val (x, y) = v` destructure a vector by the names of its properties.
Without it, and also with the language version 2.4, the same line takes the components by position,
so `val (y, x) = v` gives them swapped, without a warning.
To destructure by position on purpose, write `val [a, b] = v`.

The functions are inline, so on the JVM and Android the `jvmTarget` has to be at least 17.

## Math

The vocabulary is the one of GLSL, in two precisions:

| GLSL | `Double` | `Float` |
|---|---|---|
| `vec2`, `vec3`, `vec4` | `Vec2`, `Vec3`, `Vec4` | `Vec2f`, `Vec3f`, `Vec4f` |
| `mat2`, `mat3`, `mat4` | `Mat2`, `Mat3`, `Mat4` | `Mat2f`, `Mat3f`, `Mat4f` |

Both have the same functions, and `toVec3f()` or `toVec3()` converts between them.
Doubles need no `f` after every number, floats are what the GPU takes, and they are faster on some platforms.

```kotlin
import com.xemantic.math.*
import kotlin.math.*

fun blinnPhong(
    baseColor: Vec3,
    normal: Vec3,
    toLight: Vec3,
    toEye: Vec3,
    shininess: Double
): Vec3 {
    val n = normalize(normal)
    val l = normalize(toLight)
    val h = normalize(l + normalize(toEye))
    val diffuse = max(dot(n, l), 0.0)
    val specular = pow(max(dot(n, h), 0.0), shininess)
    return baseColor * diffuse + specular
}
```

Scalar functions which Kotlin already has, like `sin()` or `max()`, come from `kotlin.math`,
this library adds their vector overloads and whatever is missing there.
Both packages can be imported with a star.
The `PI` of `kotlin.math` is a `Double`, so write `PI.toFloat()` in calculations on floats.

Values are created with the constructors, which compose scalars and smaller vectors as in GLSL, e.g. `Vec4(color.rgb, 1.0)`,
and take the first components of a bigger vector, e.g. `Vec3(color)`.
There are no lowercase `vec4()` functions, translating the names to the ones of the target language is the job of the compiler plugin.

Vectors and matrices are immutable [value classes](https://kotlinlang.org/docs/whatsnew25.html),
so instead of assigning to a swizzle (`color.rgb *= color.a`) create a new vector:
`color = Vec4(color.rgb * color.a, color.a)`.

## Testing

Most of the results are not exact, so compare them with a tolerance, using `isCloseTo` of `xemantic-math-test`:

```kotlin
commonTest {
    dependencies {
        implementation("com.xemantic.math:xemantic-math-test:…")
    }
}
```

```kotlin
import com.xemantic.math.test.isCloseTo

assert(color isCloseTo Vec3(1.0, 0.5, 0.0))
assert(height.isCloseTo(300.0, tolerance = 1e-3))
```

Every component may differ by `1e-9`, or by `1e-5f` in single precision, unless the tolerance is specified.
It works with any test library, because it only returns a `Boolean`.

## Skill for AI agents

The [xemantic-math](skills/xemantic-math/SKILL.md) skill teaches an AI agent to write code using this library.
To add it to your project, run in its root directory:

```shell
npx skills add xemantic/xemantic-math
```

Without Node.js, copy the `skills/xemantic-math` directory to the skills directory of your agent,
e.g. `.agents/skills` or `.claude/skills`.
Take it from the [tag](https://github.com/xemantic/xemantic-math/tags) of the version you use, so that it describes the same API.

## License

The project is licensed under the [Apache License 2.0](LICENSE).
`xemantic-math-noise` contains code ported from [webgl-noise](https://github.com/stegu/webgl-noise), which is under the [MIT License](xemantic-math-noise/src/commonMain/resources/META-INF/LICENSE-webgl-noise).

## Development

See [DESIGN.md](DESIGN.md) for what belongs to this library, and how it is going to evolve.

See [DEVELOPMENT.md](DEVELOPMENT.md) for the documentation conventions,
and for maintenance notes on updating the gradle wrapper and the project dependencies.
