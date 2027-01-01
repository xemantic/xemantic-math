/*
 * Copyright 2026 Kazimierz Pogoda / Xemantic
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/*
 * Classic Perlin noise, ported from
 * https://github.com/stegu/webgl-noise, which has the following license:
 *
 * Copyright (C) 2011 by Ashima Arts (Simplex noise)
 * Copyright (C) 2011-2016 by Stefan Gustavson (Classic noise and others)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.xemantic.math.noise

import com.xemantic.math.Vec2f
import com.xemantic.math.Vec3f
import com.xemantic.math.mix
import com.xemantic.math.mod
import kotlin.math.abs
import kotlin.math.floor

/**
 * Two-dimensional classic Perlin noise, roughly between -1 and 1, and 0 at whole numbers. It repeats after 289.
 *
 * It is `cnoise()` of [webgl-noise](https://github.com/stegu/webgl-noise), calculated corner by corner.
 */
public fun perlinNoise(p: Vec2f): Float {
    val i = floor(p.x)
    val j = floor(p.y)
    return perlin(mod289(i), mod289(j), mod289(i + 1.0f), mod289(j + 1.0f), p.x - i, p.y - j)
}

/** Does the same, but repeats after the [period], which has to consist of whole numbers up to 289. */
public fun perlinNoise(p: Vec2f, period: Vec2f): Float {
    val i = floor(p.x)
    val j = floor(p.y)
    return perlin(
        mod289(mod(i, period.x)), mod289(mod(j, period.y)),
        mod289(mod(i + 1.0f, period.x)), mod289(mod(j + 1.0f, period.y)),
        p.x - i, p.y - j
    )
}

/**
 * Three-dimensional classic Perlin noise, roughly between -1 and 1, and 0 at whole numbers. It repeats after 289.
 *
 * It is `cnoise()` of [webgl-noise](https://github.com/stegu/webgl-noise), calculated corner by corner.
 * The original lets the rounding error choose some of the gradients, here they do not depend on the precision,
 * so the details of the pattern may differ.
 */
public fun perlinNoise(p: Vec3f): Float {
    val i = floor(p.x)
    val j = floor(p.y)
    val k = floor(p.z)
    return perlin(
        mod289(i), mod289(j), mod289(k),
        mod289(i + 1.0f), mod289(j + 1.0f), mod289(k + 1.0f),
        p.x - i, p.y - j, p.z - k
    )
}

/** Does the same, but repeats after the [period], which has to consist of whole numbers up to 289. */
public fun perlinNoise(p: Vec3f, period: Vec3f): Float {
    val i = floor(p.x)
    val j = floor(p.y)
    val k = floor(p.z)
    return perlin(
        mod289(mod(i, period.x)), mod289(mod(j, period.y)), mod289(mod(k, period.z)),
        mod289(mod(i + 1.0f, period.x)), mod289(mod(j + 1.0f, period.y)), mod289(mod(k + 1.0f, period.z)),
        p.x - i, p.y - j, p.z - k
    )
}

/** Interpolates the corners of a square, [x] and [y] are the position inside of it. */
private fun perlin(i0: Float, j0: Float, i1: Float, j1: Float, x: Float, y: Float): Float {
    val h0 = permute(i0)
    val h1 = permute(i1)
    val u = fade(x)
    return 2.3f * mix(
        mix(gradient2(permute(h0 + j0), x, y), gradient2(permute(h1 + j0), x - 1.0f, y), u),
        mix(gradient2(permute(h0 + j1), x, y - 1.0f), gradient2(permute(h1 + j1), x - 1.0f, y - 1.0f), u),
        fade(y)
    )
}

/** Interpolates the corners of a cube, [x], [y] and [z] are the position inside of it. */
private fun perlin(
    i0: Float, j0: Float, k0: Float,
    i1: Float, j1: Float, k1: Float,
    x: Float, y: Float, z: Float
): Float {
    val h0 = permute(i0)
    val h1 = permute(i1)
    val h00 = permute(h0 + j0)
    val h10 = permute(h1 + j0)
    val h01 = permute(h0 + j1)
    val h11 = permute(h1 + j1)
    val u = fade(x)
    val v = fade(y)
    return 2.2f * mix(
        mix(
            mix(gradient(permute(h00 + k0), x, y, z), gradient(permute(h10 + k0), x - 1.0f, y, z), u),
            mix(gradient(permute(h01 + k0), x, y - 1.0f, z), gradient(permute(h11 + k0), x - 1.0f, y - 1.0f, z), u),
            v
        ),
        mix(
            mix(gradient(permute(h00 + k1), x, y, z - 1.0f), gradient(permute(h10 + k1), x - 1.0f, y, z - 1.0f), u),
            mix(gradient(permute(h01 + k1), x, y - 1.0f, z - 1.0f), gradient(permute(h11 + k1), x - 1.0f, y - 1.0f, z - 1.0f), u),
            v
        ),
        fade(z)
    )
}

private fun fade(t: Float): Float = t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f)

/** The dot product with one of 49 gradients, a rectangle of 7 by 7 points folded to an octahedron. */
private fun gradient(hash: Float, x: Float, y: Float, z: Float): Float {
    val row = divideBy7(hash)
    val u = (hash - 7.0f * row) * 2.0f
    val v = (row - 7.0f * divideBy7(row)) * 2.0f - 7.0f
    // still whole numbers, so that it is exact which points are folded
    val w = 7.0f - u - abs(v)
    val isFolded = w <= 0.0f
    val gx = (if (isFolded) u - 7.0f else u) * (1.0f / 14.0f)
    val gy = (if (isFolded) (if (v < 0.0f) v + 7.0f else v - 7.0f) else v) * (1.0f / 14.0f)
    val gz = w * (1.0f / 14.0f)
    return inverseSqrtNear07(gx * gx + gy * gy + gz * gz) * (gx * x + gy * y + gz * z)
}
