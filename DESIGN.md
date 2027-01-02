# Design decisions

How this library is meant to evolve: what belongs to it, where a new function goes, and why.
The [goals](README.md#goals) come first, everything here follows from them.
Change this file together with the decision it describes.

## The scope of the project

This project contains math which works without a GPU, a compiler plugin, or a graphics engine.
Whatever needs one of them belongs to the project with the compiler plugin,
which is [xemantic-shader](https://github.com/xemantic/xemantic-shader).

That project depends on this one, never the other way round.
So nothing here knows about the target languages:
translating `Vec3` to `vec3` or `float3`, or `mix` to `lerp`, is the job of the compiler plugin.

## Where a new function goes

The question is not whether a function is "atomic", because `smoothstep()` and `reflect()` are compositions of other functions too.
It is whether the compiler plugin translates a call by its name, or has to compile the body of the function.

| A function which is… | Examples | Belongs to |
|---|---|---|
| a built-in of GLSL, computed only from its arguments | `mix`, `dot`, `smoothstep` | `xemantic-math-core` |
| a built-in of GLSL which needs the GPU | `texture`, `dFdx`, `discard` | the shader project |
| a built-in of an engine, or of another shading language | `saturate`, `luminance` of Filament | the module of this target in the shader project |
| ordinary Kotlin calling the ones above | noise, signed distances, palettes | a module of its own domain |

GLSL is the reference, even if other languages have a built-in which it lacks.

The package `com.xemantic.math` is reserved for `xemantic-math-core`, and means "has a direct counterpart in GLSL".
No annotation is needed to mark such functions.
The exceptions are what Kotlin itself needs, like `toVec3f()`, `Vec3.ZERO` or `component1()`, and the compiler plugin has to know them as well.

When a function is added to `xemantic-math-core`, the compiler plugin has to learn it too, because it has its own list of names.

## Modules

- One module per domain, like `xemantic-math-noise`, not per algorithm:
  simplex and cellular noise share the same hash functions.
- No generic module, like "utils" or "extras", because nothing defines what does not belong there.
- Each has its own package, like `com.xemantic.math.noise`, and depends only on `xemantic-math-core` if possible.
- A module is created together with its first real code, not as a placeholder.
- Benchmarks are a module which is not published, so that their plugins stay away from the published ones.

Small modules do not make shaders smaller, they only make the scope of each clear, so a few coarse ones are enough.

## The API

- Names and meaning follow GLSL, also in the edge cases.
- Values are created only with constructors, there are no lowercase `vec3()` functions.
- Everything exists in `Double` and in `Float`.
- Scalar functions which `kotlin.math` already has are not repeated.

The reasons are in [CLAUDE.md](CLAUDE.md#design-goals), next to the rules for changing the code.

## Code of others

- Port only from the original source, never from a collection which edited it, and read the license there.
  A translation to Kotlin is still a derivative work, so the license of the original applies to it.
- Port only what can be published under Apache 2.0, like MIT. No stated license means no permission.
- Keep the copyright and license notice in every file with ported code, add the license text to the resources of the module,
  and the license to its POM.
- Algorithms are not covered by copyright: when the license of the code does not fit, implement it from the paper or article,
  without working from that code.
- [LYGIA](https://lygia.xyz/) is a good map of what shaders need, but not a source to port from.
  Its own code is under the Prosperity and Patron licenses, which do not allow publishing a port under Apache 2.0.
- Do not use `fract(sin(x) * 43758.5453)` as a hash function, however common it is.
  It magnifies rounding errors, so the CPU and each GPU give a different result.

## Comparing with a tolerance

`xemantic-math-test` is published, because everybody testing shader math needs `isCloseTo`.
The other modules use it in their tests too.

- The infix function has a default tolerance, a second one takes it as an argument, because an infix function cannot have two parameters.
- The tolerance is absolute, a relative one fails close to 0, and applies to each component.
- `NaN` is not close to `NaN`, otherwise a broken calculation could pass a test.
- No global or scoped tolerance: an assertion should show how strict it is.

## Noise

- `simplexNoise()` and `perlinNoise()` are ported from [webgl-noise](https://github.com/stegu/webgl-noise), and calculated corner by corner, with numbers instead of vectors.
  A literal translation has to create many vectors, and was about 10 times slower on the JVM in three dimensions, and 3 times or more on Kotlin/Native (see `NoiseBenchmark`).
  There is only one version, because the faster one has the same pattern.
- The choice of a gradient must not depend on rounding, so it is made on whole numbers.
  In three dimensions the original GLSL does depend on it: translated to `Double`, it gives different noise for more than half of the points.
  The price is that a few gradients differ from the original.
- Noise based on lookup tables may be faster still on the CPU, but it has another pattern, and a shader would need the table too, so it is not the default.
- The pattern of `repeatingNoise()` is fixed: [phantasia](https://github.com/xemantic/phantasia) has the same function in GLSL, and both have to give the same numbers.
  So its hash, its 12 gradients, the fade and the clamping cannot change, only the way they are calculated, and the tests contain their readable definition.
- That way is 2 to 3 times faster than the readable one, and about 3 times faster than the three-dimensional `perlinNoise()` (see `NoiseBenchmark`), on JS both are closer to 1.8.
  The corners share the steps of the hash, 14 instead of 24.
  The gradient is chosen by comparisons instead of a `when` with 12 branches, which is 1.4 times faster on the JVM,
  and up to 4 times on Kotlin/Native when the positions are random, because the processor cannot predict such a jump.
  Calculating the signs without branches was slower, except on the JVM with random positions, and slightly on JS.
  Positions from 0 to 1 need no division, which saves another 10 to 15 % (compare `repeating3InTexture` with `repeating3`).
- The seed of `repeatingNoise()` is mixed on its own, before it meets the cell.
  Xored with the cell as it is, a seed smaller than the number of cells only changed the order of the columns:
  the seed 4 with 8 cells gave the noise of the seed 0, moved by half of the texture.
- `hash()` is calculated on `Int`, so it gives exactly the same numbers in both precisions.
  The functions which the noise uses internally, like `permute()`, are not public, because they work only within these algorithms.
- `gradientNoise()` is for everything which does not have to match webgl-noise, nor to repeat.
  Its slopes are chosen by a hash on `Int`, so it has a `seed`, does not repeat after 289, and needs no lookup table, also in GLSL ES 3.00.
  - On macosArm64 it takes about a third of the time of `perlinNoise()` and `simplexNoise()`, in two dimensions 30 to 40 % (see `NoiseBenchmark`).
  - It starts with the hash of `repeatingNoise()`, but adds one more multiplication.
    Without it the directions of cells next to each other are related:
    in two dimensions, with the directions taken from the highest bits, the correlation with cells further along y was up to 0.39, visible as stripes, in three dimensions 0.16.
  - The seed is mixed on its own too, for the same reason as in `repeatingNoise()`.
  - The 8 directions in two dimensions start at 22.5 degrees, so none is parallel to the cells.
  - It is not clamped, which would cost time and give a crease, so it may exceed 1 by about 0.012 in two dimensions, and by almost 0.04 in three.
- `fbm()` is built only on `gradientNoise()`, without a parameter for the noise function, because a shader cannot take one.
  - The first octave has the strength `1 - gain`, so the sum needs no division, and another octave does not change the ones before.
  - The octaves are shifted, otherwise they would all be 0 at whole numbers, and the shifts are exact in both precisions.
  - Each octave is exactly twice as fine.
    Factors like 2.02 are a common way to hide what the shifts already solve, so there is no parameter for it.

Worley and Voronoi noise are the next candidates, to be written from the published algorithms.

## Rotations

- The quaternions are written from the mathematical definitions, like the Hamilton product, which are named in the source, and not ported from another library.
- `q * v` divides by the squared length of `q`, so a quaternion which is not normalized, for example after many products, still gives a pure rotation.
  It costs a division and a few multiplications, but there is no rule to remember.
  The squared length is not guarded against overflow and underflow, by the same rule as `length()` of a vector:
  a quaternion multiplied in each frame by one which is not normalized leaves the range, and then has to be normalized from time to time.
  The KDoc gives the range, and the tests show what happens beyond it.
- `around()` takes radians, like every angle in GLSL, and `radians()` converts from degrees.
  Degrees read better in a scene description, but one unit in the whole library matters more.
- As everywhere in this library, invalid input is not guarded against: an axis or a quaternion of zero length gives `NaN`.
- They are for the CPU, as long as the compiler plugin cannot compile calls into library modules.
  `toMat3()` hands a rotation over to a shader.

## What is missing from GLSL

Compared with the built-ins of GLSL ES 3.00, which the compiler plugin generates by default.
None of it was rejected, it waits for a shader which needs it.

- matrices which are not square, and `outerProduct`
- `bvec`, with `lessThan`, `any`, `all`, and `mix` selecting by a `bvec`
- `ivec`, `uvec` and `uint`, there is only the `Int` of Kotlin
- `modf`, `isnan` and `isinf` of vectors, `floatBitsToInt` and the related functions, packing and unpacking
- constructors which use only a part of their last argument, like `vec3(vec2, vec2)`,
  a matrix from a mix of scalars and vectors, and a scalar from a vector, like `float(v)`
- `++` and `--` of vectors and matrices

## Open questions

### Where noise, and other libraries of functions, will live

They are purely numeric, and useful on the CPU alone, for example to generate a terrain, so by the scope above they belong here,
and `xemantic-math-noise` starts here.
But the compiler plugin cannot compile the body of a function from another module yet,
so a shader cannot call them.

If the solution requires such a library to be built with the compiler plugin, it cannot be a part of this project:
it would need the plugin, which needs `xemantic-math-core`, a cycle between two projects.
Then it has to be a module of the shader project, depending only on `xemantic-math-core`.

Try it with one small function of `xemantic-math-noise` before adding more modules of functions which a shader calls.
`xemantic-math-transform` did not have to wait for it: its quaternions are needed on the CPU, and reach a shader as a matrix.

### Which domains get a module

Noise is the first one, transformations the second, for now only with quaternions, which 3D modelling needs on the CPU.
Color (sRGB, HSV, OKLab, palettes), signed distance functions, and other transformations (like projections) may follow when something needs them.
