---
name: xemantic-math
description: How to write vector, matrix and shader math in Kotlin with the xemantic-math library (Vec2, Vec3, Vec4, Mat2, Mat3, Mat4 of doubles, Vec2f, Vec3f, Vec4f, Mat2f, Mat3f, Mat4f of floats, swizzles, GLSL functions, simplex, Perlin and gradient noise, fbm, hash, quaternions, isCloseTo). Use when writing, porting, reviewing or testing Kotlin code which imports com.xemantic.math, including shader and Filament material classes, or when translating GLSL to Kotlin, or when adding the library to a project.
---

# Using xemantic-math

Write the math as in GLSL, either in doubles (`vec3` → `Vec3`, `mat4` → `Mat4`), or in floats (`Vec3f`, `Mat4f`).
The code runs on the CPU, on every target of the library.
Together with the compiler plugin of [xemantic-shader](https://github.com/xemantic/xemantic-shader), the same code is also translated to GLSL and Filament when used in a shader class.

## Setup

| Module | Package | Contains |
|---|---|---|
| `com.xemantic.math:xemantic-math-core` | `com.xemantic.math` | vectors, matrices, and the functions of GLSL |
| `com.xemantic.math:xemantic-math-noise` | `com.xemantic.math.noise` | `gradientNoise()`, `fbm()`, `simplexNoise()`, `perlinNoise()`, `repeatingNoise()`, `hash()` |
| `com.xemantic.math:xemantic-math-transform` | `com.xemantic.math.transform` | `Quaternion`, `Quaternionf`, `around()` |
| `com.xemantic.math:xemantic-math-test` | `com.xemantic.math.test` | `isCloseTo()`, only for tests |

The others bring `xemantic-math-core` with them.
Take the version from [Maven Central](https://central.sonatype.com/namespace/com.xemantic.math), do not guess it.

The types are multi-field value classes, experimental in Kotlin 2.5,
so without this flag the compiler rejects the library with `was compiled by a pre-release version of Kotlin`:

```kotlin
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xfull-value-classes")
    }
}
```

Do not silence that error with `-Xskip-prerelease-check` instead:
the code compiles, but `val (y, x) = v` then takes the components by position, and gives them swapped without a warning.

The functions are inline, so on the JVM and Android the `jvmTarget` has to be at least 17.

The Gradle plugin of `xemantic-shader` sets the flag already.

## Names

`Vec2`, `Vec3`, `Vec4`, `Mat2`, `Mat3` and `Mat4` are types.
To create a value, call the constructor, there are no lowercase functions like `vec3()`:

```kotlin
fun shade(baseColor: Vec4, light: Double) = Vec4(baseColor.rgb * light, 1.0)
```

The constants are `Vec3.ZERO`, `Vec3.ONE`, `Vec3.UNIT_X`, `Vec3.UNIT_Y` and `Vec3.UNIT_Z`, and the same of the other vectors. They work in shaders too.

## Precision

`Vec2`, `Vec3`, `Vec4`, `Mat2`, `Mat3` and `Mat4` consist of `Double`.
`Vec2f`, `Vec3f`, `Vec4f`, `Mat2f`, `Mat3f` and `Mat4f` consist of `Float`, and are created with `Vec3f(…)`, `Mat4f(…)`, and so on.
They have exactly the same functions, only the numbers need the `f` suffix:

```kotlin
fun shade(baseColor: Vec4f, light: Float) = Vec4f(baseColor.rgb * light, 1f)
```

- Use doubles by default, and floats when `Float` data dominates, or when the speed matters.
- Do not mix both in one expression, it does not compile. Convert with `toVec3f()`, `toVec3()`, `toMat4f()`, and so on.
- Keep bulk data, like positions of particles, in a `FloatArray` in both cases, because the GPU needs floats.
- Code called from a shader class can use both, see the skill of `xemantic-shader`.

## Imports

Start a file with these imports:

```kotlin
import com.xemantic.math.*
import kotlin.math.*
```

`kotlin.math` is needed because scalar functions which Kotlin already has (`sin()`, `sqrt()`, `max()`, …) come from there,
and the library adds only their vector overloads and what Kotlin lacks.
Never define your own scalar `sin`, `max`, `clamp` or `mix`.
`PI` comes from there too, but it is a `Double`, so with floats write `PI.toFloat()`.

## Example

```kotlin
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

fun boxDistance(p: Vec3, halfSize: Vec3): Double {
    val q = abs(p) - halfSize
    return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0)
}

fun palette(t: Double): Vec3 =
    0.5 + 0.5 * cos(2.0 * PI * (t + Vec3(0.0, 0.33, 0.67)))
```

## Noise and random numbers

```kotlin
import com.xemantic.math.noise.*

fun height(p: Vec2) = 0.5 + 0.5 * gradientNoise(p * 4.0, seed = 7) // the noise is roughly between -1 and 1

fun clouds(p: Vec3) = fbm(p, octaves = 5) // also gain = 0.5, seed = 0

fun smooth(p: Vec2) = simplexNoise(p * 4.0)

fun tile(uv: Vec2) = perlinNoise(uv * 8.0, period = Vec2(8.0)) // seamless, for whole numbers up to 289

fun grain(uvw: Vec3) = repeatingNoise(uvw, cells = 8, seed = 1) // seamless from 0 to 1, with 8 cells in each direction

fun starBrightness(uv: Vec2): Double {
    val cell = floor(uv * 64.0)
    val isStar = hash(cell) > 0.95
    return if (isStar) hash(Vec3(cell, 1.0)) else 0.0 // another number of the same cell
}
```

- All of them take a vector of 2 or 3 components, in both precisions, `hash()` also a single number, and `repeatingNoise()` only 3 components.
- Use `gradientNoise()` by default.
  Use `simplexNoise()` and `perlinNoise()` to get the same pattern as webgl-noise (`snoise()`, `cnoise()`), they have no `seed`.
- `fbm()` adds up octaves of `gradientNoise()`, each twice as fine and `gain` times as strong, do not write this loop yourself.
  It stays roughly between -1 and 1 for any number of octaves, each costs as much as one `gradientNoise()`.
- For several independent noises at the same position change the `seed` of `gradientNoise()` or `fbm()`: `Vec2(fbm(p, 4, seed = 1), fbm(p, 4, seed = 2))`.
- Use `repeatingNoise()` to fill a texture which repeats, it takes about a third of the time of `perlinNoise()` with 3 components, on JS more than a half.
  For a flat texture pass a constant as the third one: `repeatingNoise(Vec3(uv, 0.3), cells = 8)`.
- `hash()` gives a number from 0 up to, but not including 1, which is the same for a whole cell of the size 1.
  Multiply the position to have smaller cells. Use it instead of `fract(sin(x) * 43758.5453)`, which depends on the precision.
- Animate noise with the time as the third component: `gradientNoise(Vec3(uv * 4.0, time))`.
- They are only for the CPU yet: a shader class cannot call them, because the compiler plugin needs the source of every function.
- Worley and Voronoi noise are not available, write them with the functions above.

## Rotations

```kotlin
import com.xemantic.math.transform.*

val turn = around(Vec3.UNIT_Y, radians(90.0)) // counterclockwise when the axis points at the viewer
val tilt = around(Vec3.UNIT_X, radians(30.0))
val both = tilt * turn // turns first, then tilts, as with matrices

fun place(p: Vec3, position: Vec3): Vec3 = both * p + position

fun placeBack(p: Vec3, position: Vec3): Vec3 = both.inversed * (p - position)

val matrix: Mat3 = both.toMat3() // the same rotation, for a shader
```

- The angle is in radians, as everywhere in GLSL: `around(axis, 90.0)` compiles, and turns by 90 radians.
  With degrees write `around(axis, radians(90.0))`.
- With floats, `around(Vec3f.UNIT_Y, radians(90f))` gives a `Quaternionf`.
  Convert with `toQuaternionf()` and `toQuaternion()`.
- The axis and the quaternion do not have to be normalized, only a length of 0 gives `NaN`.
  But a quaternion multiplied in each frame by one which is not normalized, like `q = Quaternion(0.05, 0.0, 0.0, 1.0) * q`,
  grows until the square of its length overflows, and then it does not rotate anymore: write `q = (step * q).normalized` there.
  The length has to stay between about `1e-150` and `1e150`, with floats between `1e-18` and `1e18`.
- `Quaternion.IDENTITY` rotates nothing.
  Note that `w` is the last argument of `Quaternion(x, y, z, w)`.
- They are only for the CPU yet: a shader class cannot call them, pass the matrix to it.
- Slerp, Euler angles, look-at and projections are not available.

## Rules which differ from GLSL

**Everything is immutable.**
There is no assignment to a component or to a swizzle, create a new vector instead.
Compound assignment works on a `var`.
There is also no `copy()`.

```kotlin
fun premultiply(color: Vec4) = Vec4(color.rgb * color.a, color.a) // color.rgb *= color.a

fun lift(position: Vec3, height: Double): Vec3 {
    var p = position
    p += Vec3(0.0, height, 0.0) // p.y += height
    return p
}
```

**Vectors and quaternions can be destructured by position, or by name.**
The brackets decide which one:

```kotlin
fun planeDistance(p: Vec3, plane: Vec4): Double {
    val [nx, ny, nz, offset] = plane // by position: x, y, z, w
    return dot(Vec3(nx, ny, nz), p) + offset
}

fun premultiplied(color: Vec4): Vec4 {
    val (rgb, a) = color // by name: color.rgb, color.a
    return Vec4(rgb * a, a)
}

fun widths(sizes: List<Vec2>) = sizes.map { [width, _] -> width } // also in a lambda, and in a for loop
```

- Use `[]` to give the components names of your own, with `_` for the skipped ones: `val [_, height] = v`.
  Choose names which are not properties of the vector, so not `val [a, b] = v`:
  in `()` the same names would mean alpha and blue.
- Use `()` to take properties under their own names, including swizzles, in any order.
  Rename with `(val height = y) = v`.
- In `()` only the names count.
  `val (y, x) = v` does not swap anything.
  `val (a, b) = v` does not compile for a `Vec3`, but for a `Vec4` it takes alpha and blue, and not `x` and `y`.
  `_` does not compile there either.
- Both need Kotlin 2.5, and no flag besides `-Xfull-value-classes`.
  Do not replace it with `-Xskip-prerelease-check`, and do not lower the language version to 2.4:
  then `val (y, x) = v` takes the components by position, so swapped, without a warning.
- A quaternion gives `x, y, z, w` with `[]`, and its properties, like `w` or `length`, with `()`.
- Matrices cannot be destructured with `[]`, use `m[0]`.

**Numbers next to a vector have to be of its precision.**
Write `v * 2.0` and `Vec3(1.0)`, because `v * 2`, `v * 2f`, `Vec3(1)` and `Vec3(1f)` do not compile.

**Matrices are column-major, as in GLSL.**
`m[i]` is a column, `m[i][j]` is the row `j` of the column `i`, and constructors take columns.
A matrix written down row by row, as in textbooks, has to go through `transpose()`.
`projection * view * model * v` applies `model` first.
`Mat4(1.0)` is the identity.

```kotlin
fun translation(t: Vec3) = Mat4(
    Vec4(1.0, 0.0, 0.0, 0.0),
    Vec4(0.0, 1.0, 0.0, 0.0),
    Vec4(0.0, 0.0, 1.0, 0.0),
    Vec4(t, 1.0) // the last column, not the last row
)

fun transformPoint(m: Mat4, p: Vec3): Vec3 = (m * Vec4(p, 1.0)).xyz

fun transformDirection(m: Mat4, d: Vec3): Vec3 = (m * Vec4(d, 0.0)).xyz

fun normalMatrix(model: Mat4): Mat3 = transpose(inverse(Mat3(model)))

fun rotation(angle: Double) = Mat2(
    cos(angle), sin(angle), // the first column
    -sin(angle), cos(angle)
)

fun rotate(p: Vec2, angle: Double): Vec2 = rotation(angle) * p // counterclockwise
```

**`*` multiplies vectors component by component**, use `dot()` or `cross()` for the products of linear algebra.
Between matrices `*` is the matrix product, and `matrixCompMult()` the component-wise one.
The other operators of matrices, like `m / n` or `m + 1.0`, work component by component.

**`mod(x, y)` is not `x % y`.**
The result of `mod()` has the sign of `y`, as in GLSL, so it repeats a pattern correctly for negative coordinates,
while `%` has the sign of `x`.

## Translating from GLSL

| GLSL | Kotlin |
|---|---|
| `vec2`, `vec3`, `vec4` | `Vec2`, `Vec3`, `Vec4` |
| `mat2`, `mat3`, `mat4` | `Mat2`, `Mat3`, `Mat4` |
| `vec3(v.xy, 1.0)` | `Vec3(v.xy, 1.0)`, vectors compose in any order |
| `vec3(v4)` | `Vec3(v4)`, or `v4.xyz` |
| `vec3(v2a, v2b)` | `Vec3(v2a, v2b.x)`, only a single bigger vector is cut to its first components |
| `cond ? a : b` | `if (cond) a else b` |
| `log(x)` | `ln(x)` for a scalar, `log(x)` works too, `log(v)` for a vector |
| `trunc(x)` | `trunc(x)` |
| `atan(y, x)` | `atan(y, x)`, or `atan2(y, x)` for scalars |
| `pow(x, 2.0)` | `pow(x, 2.0)`, or `x * x`, which also works for a negative `x` |
| `pow(v, vec3(2.2))` | `pow(v, Vec3(2.2))`, there is no overload with a scalar exponent |
| `clamp(x, 0.0, 1.0)` | `clamp(x, 0.0, 1.0)` |
| `lessThan`, `any`, `mix` with a `bvec` | not available, compare components |
| `ivec`, `uvec`, `bvec` | not available, use `Int` scalars, and compare components |

## What is available

- **Components:** `xyzw`, `rgba`, `stpq`, and `v[0]`.
- **Swizzles:** every combination of `xyzw` up to 4 components (`v.zyx`, `v.xxxx`).
  For colors only the common ones, such as `rgb`, `bgr`, `rgba`, `bgra`, `rrr`, `aaa`,
  and for texture coordinates `st`, `pq`, `stp`, `stpq`.
  Use the `xyzw` form of any other.
- **Common:** `abs sign floor ceil trunc round roundEven fract mod min max clamp mix step smoothstep`.
- **Exponential:** `pow exp log exp2 log2 sqrt inversesqrt`.
- **Trigonometric:** `radians degrees sin cos tan asin acos atan sinh cosh tanh asinh acosh atanh`.
- **Geometric:** `dot cross length distance normalize faceforward reflect refract`.
- **Matrix:** `transpose inverse determinant matrixCompMult`.

A scalar can replace a vector only where GLSL allows it, and in the same position:
`max(v, 0.0)`, `mod(v, 1.0)`, `clamp(v, 0.0, 1.0)`, `mix(a, b, 0.5)`, `step(0.5, v)`, `smoothstep(0.0, 1.0, v)`,
but not `max(0.0, v)`.
The geometric functions, except `cross()`, also take scalars, as vectors of one component: `length(x)` is `abs(x)`.

## Pitfalls

- `normalize()` of a zero vector gives `NaN`, and `inverse()` of a singular matrix is undefined.
- `pow(x, y)` with a negative `x` is undefined in GLSL, even when the CPU gives a number. Use `x * x` or `abs(x)`.
- `smoothstep(edge0, edge1, x)` needs `edge0 < edge1`. For a falling edge write `1.0 - smoothstep(…)`.
- `refract()` and `reflect()` expect the incident vector to point towards the surface, and `n` to be normalized.
- `Mat2`, `roundEven()` and destructuring with `[]` are only for the CPU yet, do not use them in code called from a shader class.
  Use `round()` there instead of `roundEven()`, it also rounds a half to the even number.
- Code called from a shader class has more restrictions, for example no `Long`, `MutableList`, `null` or recursion.
  The compiler plugin reports them as errors at the place to fix.
  See the skill of `xemantic-shader`.

## Testing

Test shader math as any other Kotlin code, there is no GPU involved.
Compare with a tolerance whenever the result is not exactly representable:
`0.1 + 0.2` is not `0.3`, trigonometric functions differ between platforms, and `Float` has 64 bits on JS.
Use `isCloseTo` of `xemantic-math-test` for this, for numbers, vectors and matrices:

```kotlin
import com.xemantic.math.test.isCloseTo

assert(color isCloseTo Vec3(0.3)) // differs by at most 1e-9, or 1e-5f in single precision
assert(color.isCloseTo(Vec3(0.3), tolerance = 1e-5))
```

The tolerance is absolute, so specify a bigger one for numbers far from 1. A `NaN` is never close to anything.

`==` compares all the components, with `0.0 == -0.0`, and `NaN` equal to `NaN`, unlike in GLSL.
