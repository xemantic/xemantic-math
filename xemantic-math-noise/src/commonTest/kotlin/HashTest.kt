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

package com.xemantic.math.noise

import com.xemantic.kotlin.test.assert
import com.xemantic.math.Vec2
import com.xemantic.math.Vec3
import kotlin.math.abs
import kotlin.test.Test

/** Hashes are multiples of `1 / STEPS`, so as whole numbers they are exact in both precisions. */
private const val STEPS = 16777216.0

/** The expected values were calculated by the same algorithm written in C. */
class HashTest {

    @Test
    fun `should calculate the expected hash of a number`() {
        // then
        assert(hash(0.0) * STEPS == 6578768.0)
        assert(hash(1.0) * STEPS == 6171927.0)
        assert(hash(-1.0) * STEPS == 15430172.0)
        assert(hash(12.0) * STEPS == 1637728.0)
        assert(hash(100000.0) * STEPS == 9375289.0)
    }

    @Test
    fun `should calculate the expected hash of a Vec2`() {
        // then
        assert(hash(Vec2(0.0, 0.0)) * STEPS == 1329799.0)
        assert(hash(Vec2(1.0, 0.0)) * STEPS == 2338436.0)
        assert(hash(Vec2(0.0, 1.0)) * STEPS == 1486907.0)
        assert(hash(Vec2(-1.0, -1.0)) * STEPS == 2048355.0)
        assert(hash(Vec2(12.0, -34.0)) * STEPS == 2515836.0)
        assert(hash(Vec2(100000.0, -100000.0)) * STEPS == 3960447.0)
    }

    @Test
    fun `should calculate the expected hash of a Vec3`() {
        // then
        assert(hash(Vec3(0.0, 0.0, 0.0)) * STEPS == 5648368.0)
        assert(hash(Vec3(1.0, 0.0, 0.0)) * STEPS == 2382505.0)
        assert(hash(Vec3(0.0, 1.0, 0.0)) * STEPS == 287207.0)
        assert(hash(Vec3(0.0, 0.0, 1.0)) * STEPS == 7607736.0)
        assert(hash(Vec3(-1.0, -1.0, -1.0)) * STEPS == 12006091.0)
        assert(hash(Vec3(12.0, -34.0, 56.0)) * STEPS == 5164842.0)
        assert(hash(Vec3(100000.0, -100000.0, 7.0)) * STEPS == 3181291.0)
    }

    @Test
    fun `should be the same in the whole cell`() {
        // then
        assert(hash(2.75) == hash(2.0))
        assert(hash(-0.25) == hash(-1.0))
        assert(hash(Vec2(-0.25, 3.5)) == hash(Vec2(-1.0, 3.0)))
        assert(hash(Vec3(-0.25, 3.5, 7.75)) == hash(Vec3(-1.0, 3.0, 7.0)))
    }

    @Test
    fun `should spread numbers evenly between 0 and 1`() {
        // given
        val size = 128

        // when
        val numbers = (0 until size * size).map { hash(Vec2(it % size - 64.0, it / size - 64.0)) }

        // then
        val tenths = numbers.groupingBy { (it * 10.0).toInt() }.eachCount()
        assert(numbers.all { it >= 0.0 && it < 1.0 })
        assert(tenths.size == 10)
        assert(tenths.values.all { it in 1475..1802 }) // 10% around a tenth of them
    }

    @Test
    fun `should not correlate neighbors`() {
        // given
        fun centered(x: Int, y: Int, z: Int): Double = hash(Vec3(x * 1.0, y * 1.0, z * 1.0)) - 0.5
        fun correlation(dx: Int, dy: Int, dz: Int): Double {
            var sum = 0.0
            for (x in 0 until 24) for (y in 0 until 24) for (z in 0 until 24) {
                sum += centered(x, y, z) * centered(x + dx, y + dy, z + dz)
            }
            return sum * 12.0 / (24 * 24 * 24)
        }

        // then
        assert(abs(correlation(1, 0, 0)) < 0.05)
        assert(abs(correlation(0, 1, 0)) < 0.05)
        assert(abs(correlation(0, 0, 1)) < 0.05)
        assert(abs(correlation(1, -1, 0)) < 0.05)
    }

}
