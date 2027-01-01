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
 * Simplex noise, ported from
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
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Two-dimensional simplex noise, roughly between -1 and 1, and 0 on average. It repeats after 289 cells.
 *
 * It is `snoise()` of [webgl-noise](https://github.com/stegu/webgl-noise), calculated corner by corner.
 */
public fun simplexNoise(p: Vec2f): Float {
    // the corner of the cell, skewed to a square
    val skew = p.x * 0.366025403784439f + p.y * 0.366025403784439f // (sqrt(3) - 1) / 2
    val i = floor(p.x + skew)
    val j = floor(p.y + skew)
    val unskew = i * UNSKEW_2 + j * UNSKEW_2
    val x = p.x - i + unskew
    val y = p.y - j + unskew
    // the second corner depends on which half of the square it is
    val i1 = if (x > y) 1.0f else 0.0f
    val j1 = 1.0f - i1
    val hi = mod289(i)
    val hj = mod289(j)
    return 130.0f * (
            corner(hi, hj, x, y)
                    + corner(hi + i1, hj + j1, x - i1 + UNSKEW_2, y - j1 + UNSKEW_2)
                    + corner(hi + 1.0f, hj + 1.0f, x - 1.0f + 2.0f * UNSKEW_2, y - 1.0f + 2.0f * UNSKEW_2)
            )
}

/**
 * Three-dimensional simplex noise, roughly between -1 and 1, and 0 on average. It repeats after 289 cells.
 *
 * It is `snoise()` of [webgl-noise](https://github.com/stegu/webgl-noise), calculated corner by corner.
 * The original lets the rounding error choose some of the gradients, here they do not depend on the precision,
 * so the details of the pattern differ.
 */
public fun simplexNoise(p: Vec3f): Float {
    // the corner of the cell, skewed to a cube
    val skew = p.x * (1.0f / 3.0f) + p.y * (1.0f / 3.0f) + p.z * (1.0f / 3.0f)
    val i = floor(p.x + skew)
    val j = floor(p.y + skew)
    val k = floor(p.z + skew)
    val unskew = i * UNSKEW_3 + j * UNSKEW_3 + k * UNSKEW_3
    val x = p.x - i + unskew
    val y = p.y - j + unskew
    val z = p.z - k + unskew
    // the second and the third corner depend on the order of x, y and z
    val xy = if (x >= y) 1.0f else 0.0f
    val yz = if (y >= z) 1.0f else 0.0f
    val zx = if (z >= x) 1.0f else 0.0f
    val i1 = min(xy, 1.0f - zx)
    val j1 = min(yz, 1.0f - xy)
    val k1 = min(zx, 1.0f - yz)
    val i2 = max(xy, 1.0f - zx)
    val j2 = max(yz, 1.0f - xy)
    val k2 = max(zx, 1.0f - yz)
    val hi = mod289(i)
    val hj = mod289(j)
    val hk = mod289(k)
    return 105.0f * (
            corner(hi, hj, hk, x, y, z)
                    + corner(hi + i1, hj + j1, hk + k1, x - i1 + UNSKEW_3, y - j1 + UNSKEW_3, z - k1 + UNSKEW_3)
                    + corner(hi + i2, hj + j2, hk + k2, x - i2 + 2.0f * UNSKEW_3, y - j2 + 2.0f * UNSKEW_3, z - k2 + 2.0f * UNSKEW_3)
                    + corner(hi + 1.0f, hj + 1.0f, hk + 1.0f, x - 0.5f, y - 0.5f, z - 0.5f)
            )
}

private const val UNSKEW_2: Float = 0.211324865405187f // (3 - sqrt(3)) / 6

private const val UNSKEW_3: Float = 1.0f / 6.0f

/** What the corner [i], [j] contributes at the distance [x], [y] from it. */
private fun corner(i: Float, j: Float, x: Float, y: Float): Float {
    val m = 0.5f - (x * x + y * y)
    return if (m <= 0.0f) 0.0f // too far, no need to hash
    else m * m * (m * m) * gradient2(permute(permute(j) + i), x, y)
}

private fun corner(i: Float, j: Float, k: Float, x: Float, y: Float, z: Float): Float {
    val m = 0.5f - (x * x + y * y + z * z)
    return if (m <= 0.0f) 0.0f // too far, no need to hash
    else m * m * (m * m) * gradient(permute(permute(permute(k) + j) + i), x, y, z)
}

/** The dot product with one of 49 gradients, a square of 7 by 7 points folded to an octahedron. */
private fun gradient(hash: Float, x: Float, y: Float, z: Float): Float {
    val row = divideBy7(hash)
    val u = (row - 7.0f * divideBy7(row)) * 4.0f - 13.0f
    val v = (hash - 7.0f * row) * 4.0f - 13.0f
    // still whole numbers, so that it is exact which points are folded
    val w = 14.0f - abs(u) - abs(v)
    val isFolded = w < 0.0f
    val gx = (if (isFolded) (if (u < 0.0f) u + 14.0f else u - 14.0f) else u) * (1.0f / 14.0f)
    val gy = (if (isFolded) (if (v < 0.0f) v + 14.0f else v - 14.0f) else v) * (1.0f / 14.0f)
    val gz = w * (1.0f / 14.0f)
    return inverseSqrtNear07(gx * gx + gy * gy + gz * gz) * (gx * x + gy * y + gz * z)
}
