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

import com.xemantic.math.Vec3
import kotlin.math.floor

/**
 * The definition of the pattern of repeatingNoise(), as readable as possible, taken from phantasia, where it has a version in GLSL too.
 * The library has to give the same numbers, so do not change it.
 */
internal fun referenceRepeatingNoise(at: Vec3, cells: Int, seed: Int): Double {
    val x = at.x * cells
    val y = at.y * cells
    val z = at.z * cells
    val column = floor(x)
    val row = floor(y)
    val layer = floor(z)
    val dx = x - column
    val dy = y - row
    val dz = z - layer

    // the slope at a corner of the cell, times the way from it
    fun slope(i: Int, j: Int, k: Int): Double {
        var hash = seed * 668265263 // the seed is mixed on its own, before it meets the cell
        hash = ((hash xor (hash ushr 15)) xor (column.toInt() + i).mod(cells)) * -1640531535
        hash = ((hash xor (hash ushr 15)) xor (row.toInt() + j).mod(cells)) * -2048144777
        hash = ((hash xor (hash ushr 13)) xor (layer.toInt() + k).mod(cells)) * -1028477379
        hash = hash xor (hash ushr 16)
        val a = dx - i
        val b = dy - j
        val c = dz - k
        // towards the middle of one of the 12 edges of a cube
        return when ((hash and 0x7FFFFFFF) % 12) {
            0 -> a + b
            1 -> a - b
            2 -> -a + b
            3 -> -a - b
            4 -> a + c
            5 -> a - c
            6 -> -a + c
            7 -> -a - c
            8 -> b + c
            9 -> b - c
            10 -> -b + c
            else -> -b - c
        }
    }

    fun eased(t: Double) = t * t * t * (t * (t * 6.0 - 15.0) + 10.0)
    fun mixed(a: Double, b: Double, t: Double) = a + (b - a) * t

    val u = eased(dx)
    val v = eased(dy)
    fun level(k: Int) = mixed(mixed(slope(0, 0, k), slope(1, 0, k), u), mixed(slope(0, 1, k), slope(1, 1, k), u), v)
    return mixed(level(0), level(1), eased(dz)).coerceIn(-1.0, 1.0)
}
