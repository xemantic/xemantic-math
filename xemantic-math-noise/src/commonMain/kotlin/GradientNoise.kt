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

import com.xemantic.math.Vec2
import com.xemantic.math.Vec3
import kotlin.math.floor

/**
 * Two-dimensional gradient noise, roughly between -1 and 1, and 0 at whole numbers.
 *
 * It is faster than [perlinNoise] and [simplexNoise]. Like the noise of Ken Perlin it interpolates between slopes at the corners of cells,
 * but they are chosen by a hash calculated on integers, so it has another pattern than [perlinNoise], and does not repeat after 289.
 *
 * The components of [p] have to fit into an `Int`, beyond that the result is undefined.
 *
 * @param p the position, a cell has the size 1.
 * @param seed another one gives another noise.
 */
public fun gradientNoise(p: Vec2, seed: Int = 0): Double = gradientNoiseAt(p.x, p.y, hashedSeed(seed))

/**
 * Three-dimensional gradient noise, roughly between -1 and 1, and 0 at whole numbers.
 * It is not clamped, and may exceed this range by almost 0.04.
 *
 * It is faster than [perlinNoise] and [simplexNoise]. Like the noise of Ken Perlin it interpolates between slopes at the corners of cells,
 * but they are chosen by a hash calculated on integers, so it has another pattern than [perlinNoise], and does not repeat after 289.
 *
 * The components of [p] have to fit into an `Int`, beyond that the result is undefined.
 *
 * @param p the position, a cell has the size 1.
 * @param seed another one gives another noise.
 */
public fun gradientNoise(p: Vec3, seed: Int = 0): Double = gradientNoiseAt(p.x, p.y, p.z, hashedSeed(seed))

/** Separate, because only a function as small as the public one is inlined by the JVM, which saves creating the vector. */
internal fun gradientNoiseAt(px: Double, py: Double, hashSeed: Int): Double {
    val i = floor(px)
    val j = floor(py)
    val x = px - i
    val y = py - j
    val i0 = i.toInt()
    val j0 = j.toInt()
    val h0 = hashedX(hashSeed, i0)
    val h1 = hashedX(hashSeed, i0 + 1)
    val u = fade(x)
    return lerp(
        lerp(slope(hashedY(h0, j0), x, y), slope(hashedY(h1, j0), x - 1.0, y), u),
        lerp(slope(hashedY(h0, j0 + 1), x, y - 1.0), slope(hashedY(h1, j0 + 1), x - 1.0, y - 1.0), u),
        fade(y)
    )
}

internal fun gradientNoiseAt(px: Double, py: Double, pz: Double, hashSeed: Int): Double {
    val i = floor(px)
    val j = floor(py)
    val k = floor(pz)
    val x = px - i
    val y = py - j
    val z = pz - k
    val i0 = i.toInt()
    val j0 = j.toInt()
    val k0 = k.toInt()
    val k1 = k0 + 1
    val h0 = hashedX(hashSeed, i0)
    val h1 = hashedX(hashSeed, i0 + 1)
    val h00 = hashedY(h0, j0)
    val h10 = hashedY(h1, j0)
    val h01 = hashedY(h0, j0 + 1)
    val h11 = hashedY(h1, j0 + 1)
    val u = fade(x)
    val v = fade(y)
    return lerp(
        lerp(
            lerp(slope(hashedZ(h00, k0), x, y, z), slope(hashedZ(h10, k0), x - 1.0, y, z), u),
            lerp(slope(hashedZ(h01, k0), x, y - 1.0, z), slope(hashedZ(h11, k0), x - 1.0, y - 1.0, z), u),
            v
        ),
        lerp(
            lerp(slope(hashedZ(h00, k1), x, y, z - 1.0), slope(hashedZ(h10, k1), x - 1.0, y, z - 1.0), u),
            lerp(slope(hashedZ(h01, k1), x, y - 1.0, z - 1.0), slope(hashedZ(h11, k1), x - 1.0, y - 1.0, z - 1.0), u),
            v
        ),
        fade(z)
    )
}

/**
 * The dot product with one of 8 gradients of the same length, every 45 degrees, starting at 22.5, so that none is parallel to the cells.
 * They have the components sqrt(2) and 2 - sqrt(2), which makes the noise reach 1 in the middle of a cell.
 */
private fun slope(hash: Int, x: Double, y: Double): Double {
    val direction = directionOf(hash)
    val a = (if (direction < 4) x else y) * 1.414213562373095
    val b = (if (direction < 4) y else x) * 0.585786437626905
    return (if (direction and 2 == 0) a else -a) + (if (direction and 1 == 0) b else -b)
}

/** The dot product with a gradient, pointing to the middle of one of the 12 edges of a cube. */
private fun slope(hash: Int, x: Double, y: Double, z: Double): Double {
    val edge = edgeOf(hash)
    val a = if (edge ushr 2 == 1) y else x
    val b = if (edge ushr 2 == 0) y else z
    return (if (edge and 2 == 0) a else -a) + (if (edge and 1 == 0) b else -b)
}
