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
import com.xemantic.math.dot
import com.xemantic.math.floor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// The definition of the pattern of gradientNoise() and fbm(), as readable as possible. The library has to give the same numbers.

internal fun referenceGradientNoise(p: Vec2, seed: Int, octave: Int = 0): Double {
    val cell = floor(p)
    val d = p - cell

    fun slope(i: Int, j: Int): Double {
        val hash = referenceHash(seed, octave, cell.x.toInt() + i, cell.y.toInt() + j)
        // multiples of 45 degrees, in the order given by the 3 highest bits
        val degrees = doubleArrayOf(22.5, -22.5, 157.5, 202.5, 67.5, 112.5, -67.5, 247.5)[(hash * 668265263u shr 29).toInt()]
        val gradient = Vec2(cos(degrees * PI / 180.0), sin(degrees * PI / 180.0)) * sqrt(8.0 - 4.0 * sqrt(2.0))
        return dot(gradient, d - Vec2(i.toDouble(), j.toDouble()))
    }

    val u = eased(d.x)
    return mixed(mixed(slope(0, 0), slope(1, 0), u), mixed(slope(0, 1), slope(1, 1), u), eased(d.y))
}

internal fun referenceGradientNoise(p: Vec3, seed: Int, octave: Int = 0): Double {
    val cell = floor(p)
    val d = p - cell

    fun slope(i: Int, j: Int, k: Int): Double {
        val xy = referenceHash(seed, octave, cell.x.toInt() + i, cell.y.toInt() + j)
        val h = (xy xor (cell.z.toInt() + k).toUInt()) * 3266489917u
        val hash = (h xor (h shr 16)) * 668265263u
        val (x, y, z) = d - Vec3(i.toDouble(), j.toDouble(), k.toDouble())
        // towards the middle of one of the 12 edges of a cube
        return when (((hash shr 16) * 12u shr 16).toInt()) {
            0 -> x + y
            1 -> x - y
            2 -> -x + y
            3 -> -x - y
            4 -> y + z
            5 -> y - z
            6 -> -y + z
            7 -> -y - z
            8 -> x + z
            9 -> x - z
            10 -> -x + z
            else -> -x - z
        }
    }

    val u = eased(d.x)
    val v = eased(d.y)
    fun level(k: Int) = mixed(mixed(slope(0, 0, k), slope(1, 0, k), u), mixed(slope(0, 1, k), slope(1, 1, k), u), v)
    return mixed(level(0), level(1), eased(d.z))
}

private fun referenceHash(seed: Int, octave: Int, i: Int, j: Int): UInt {
    val s = seed.toUInt() * 668265263u // the seed is mixed on its own, before it meets the cell
    val x = (((s xor (s shr 15)) + octave.toUInt() * 0x5851F42Du) xor i.toUInt()) * 2654435761u
    val y = ((x xor (x shr 15)) xor j.toUInt()) * 2246822519u
    return y xor (y shr 13)
}

private fun eased(t: Double) = t * t * t * (t * (t * 6.0 - 15.0) + 10.0)

private fun mixed(a: Double, b: Double, t: Double) = a + (b - a) * t
