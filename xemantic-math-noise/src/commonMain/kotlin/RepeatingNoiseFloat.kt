/*
 * Copyright 2027 Kazimierz Pogoda / Xemantic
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

package com.xemantic.math.noise

import com.xemantic.math.Vec3f
import kotlin.math.floor

/**
 * Three-dimensional gradient noise which is seamless, from -1 to 1: it repeats after 1 in each direction, so it fills a texture which repeats.
 *
 * It is 0 at the corners of the cells. It has the same pattern in both precisions, and the pattern is fixed, so a shader with the same calculation gives the same noise.
 *
 * The [cells] have to be positive, otherwise the result is undefined, and for 0 cells it may fail with a division by zero.
 * The components of [p] multiplied by the [cells] have to fit into an `Int`, beyond that the result is undefined.
 * Long before that a `Float` runs out of precision: the further this product is from 0, the fewer bits are left for the place inside of a cell,
 * so the noise turns into steps, and from 2^24 (16,777,216) on, where a `Float` has no fraction at all, it is 0 everywhere.
 * A shader does the same, so it is not corrected here, keep the positions close to 0 or use the `Double` overload.
 *
 * @param p the position, from 0 to 1 for the coordinates of a texture, but it can be any other, also negative.
 * @param cells the number of cells between 0 and 1, in each direction, so about how many bumps there are.
 * @param seed another one gives another noise.
 */
public fun repeatingNoise(p: Vec3f, cells: Int, seed: Int = 0): Float =
    repeating(p.x * cells.toFloat(), p.y * cells.toFloat(), p.z * cells.toFloat(), cells, seed)

/** Separate, because only a function as small as the one above is inlined by the JVM, which saves creating the vector. */
private fun repeating(px: Float, py: Float, pz: Float, cells: Int, seed: Int): Float {
    val i = floor(px)
    val j = floor(py)
    val k = floor(pz)
    val x = px - i
    val y = py - j
    val z = pz - k
    val i0 = wrapped(i.toInt(), cells)
    val j0 = wrapped(j.toInt(), cells)
    val k0 = wrapped(k.toInt(), cells)
    val j1 = next(j0, cells)
    val k1 = next(k0, cells)
    val hs = hashedSeed(seed)
    val h0 = hashedX(hs, i0)
    val h1 = hashedX(hs, next(i0, cells))
    val h00 = hashedY(h0, j0)
    val h10 = hashedY(h1, j0)
    val h01 = hashedY(h0, j1)
    val h11 = hashedY(h1, j1)
    val u = fade(x)
    val v = fade(y)
    val noise = lerp(
        lerp(
            lerp(slope(hashedZ(h00, k0), x, y, z), slope(hashedZ(h10, k0), x - 1.0f, y, z), u),
            lerp(slope(hashedZ(h01, k0), x, y - 1.0f, z), slope(hashedZ(h11, k0), x - 1.0f, y - 1.0f, z), u),
            v
        ),
        lerp(
            lerp(slope(hashedZ(h00, k1), x, y, z - 1.0f), slope(hashedZ(h10, k1), x - 1.0f, y, z - 1.0f), u),
            lerp(slope(hashedZ(h01, k1), x, y - 1.0f, z - 1.0f), slope(hashedZ(h11, k1), x - 1.0f, y - 1.0f, z - 1.0f), u),
            v
        ),
        fade(z)
    )
    return if (noise > 1.0f) 1.0f else if (noise < -1.0f) -1.0f else noise
}

/** The dot product with a gradient, pointing to the middle of one of the 12 edges of a cube. */
private fun slope(hash: Int, x: Float, y: Float, z: Float): Float {
    val plane = planeOf(hash)
    val a = if (plane == 1) y else x
    val b = if (plane == 0) y else z
    return (if (hash and 2 == 0) a else -a) + (if (hash and 1 == 0) b else -b)
}

private fun fade(t: Float): Float = t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f)

/** Unlike `mix()` it multiplies only once. */
private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
