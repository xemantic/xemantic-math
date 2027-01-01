# Design decisions

How this library is meant to evolve: what belongs to it, where a new function goes, and why.
The [goals](README.md#goals) come first, everything here follows from them.
Change this file together with the decision it describes.

## The scope of the project

This project contains math which works without a GPU, a compiler plugin, or a graphics engine.
Whatever needs one of them belongs to the project with the compiler plugin,
which is [skiagraphia](https://github.com/xemantic/skiagraphia) now, and may become `xemantic-shader`.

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
The exceptions are what Kotlin itself needs, like `toVec3f()` or `Vec3.ZERO`, and the compiler plugin has to know them as well.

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

## Comparing with a tolerance

`xemantic-math-test` is published, because everybody testing shader math needs `isCloseTo`. The other modules use it in their tests too.

- The infix function has a default tolerance, a second one takes it as an argument, because an infix function cannot have two parameters.
- The tolerance is absolute, a relative one fails close to 0, and applies to each component.
- `NaN` is not close to `NaN`, otherwise a broken calculation could pass a test.
- No global or scoped tolerance: an assertion should show how strict it is.

## What is missing from GLSL

Compared with the built-ins of GLSL ES 3.00, which the compiler plugin generates by default.
None of it was rejected, it waits for a shader which needs it.

- `mat2`, the first candidate, because rotation in two dimensions is common in noise and patterns
- matrices which are not square, and `outerProduct`
- `bvec`, with `lessThan`, `any`, `all`, and `mix` selecting by a `bvec`
- `ivec`, `uvec` and `uint`, there is only the `Int` of Kotlin
- `modf`, `isnan` and `isinf` of vectors, `floatBitsToInt` and the related functions, packing and unpacking

## Open questions

### Where noise, and other libraries of functions, will live

They are purely numeric, and useful on the CPU alone, for example to generate a terrain, so by the scope above they belong here.
But the compiler plugin cannot compile the body of a function from another module yet,
so a shader could not call them.

If the solution requires such a library to be built with the compiler plugin, it cannot be a part of this project:
it would need the plugin, which needs `xemantic-math-core`, a cycle between two projects.
Then it has to be a module of the shader project, depending only on `xemantic-math-core`.

Try it with one small hash function before writing the library.

### Which domains get a module

Noise is the first candidate.
Color (sRGB, HSV, OKLab, palettes), signed distance functions, and transformations (rotations, projections, quaternions) may follow when something needs them.
