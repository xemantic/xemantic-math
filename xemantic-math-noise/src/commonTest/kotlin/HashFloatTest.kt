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
import com.xemantic.math.Vec2f
import com.xemantic.math.Vec3f
import kotlin.math.abs
import kotlin.test.Test

/** Hashes are multiples of `1 / STEPS`, so as whole numbers they are exact in both precisions. */
private const val STEPS = 16777216.0f

/** The expected values were calculated by the same algorithm written in C. */
class HashFloatTest {

    @Test
    fun `should calculate the expected hash of a number`() {
        // then
        assert(hash(0.0f) * STEPS == 6578768.0f)
        assert(hash(1.0f) * STEPS == 6171927.0f)
        assert(hash(-1.0f) * STEPS == 15430172.0f)
        assert(hash(12.0f) * STEPS == 1637728.0f)
        assert(hash(100000.0f) * STEPS == 9375289.0f)
    }

    @Test
    fun `should calculate the expected hash of a Vec2f`() {
        // then
        assert(hash(Vec2f(0.0f, 0.0f)) * STEPS == 1329799.0f)
        assert(hash(Vec2f(1.0f, 0.0f)) * STEPS == 2338436.0f)
        assert(hash(Vec2f(0.0f, 1.0f)) * STEPS == 1486907.0f)
        assert(hash(Vec2f(-1.0f, -1.0f)) * STEPS == 2048355.0f)
        assert(hash(Vec2f(12.0f, -34.0f)) * STEPS == 2515836.0f)
        assert(hash(Vec2f(100000.0f, -100000.0f)) * STEPS == 3960447.0f)
    }

    @Test
    fun `should calculate the expected hash of a Vec3f`() {
        // then
        assert(hash(Vec3f(0.0f, 0.0f, 0.0f)) * STEPS == 5648368.0f)
        assert(hash(Vec3f(1.0f, 0.0f, 0.0f)) * STEPS == 2382505.0f)
        assert(hash(Vec3f(0.0f, 1.0f, 0.0f)) * STEPS == 287207.0f)
        assert(hash(Vec3f(0.0f, 0.0f, 1.0f)) * STEPS == 7607736.0f)
        assert(hash(Vec3f(-1.0f, -1.0f, -1.0f)) * STEPS == 12006091.0f)
        assert(hash(Vec3f(12.0f, -34.0f, 56.0f)) * STEPS == 5164842.0f)
        assert(hash(Vec3f(100000.0f, -100000.0f, 7.0f)) * STEPS == 3181291.0f)
    }

    @Test
    fun `should be the same in the whole cell`() {
        // then
        assert(hash(2.75f) == hash(2.0f))
        assert(hash(-0.25f) == hash(-1.0f))
        assert(hash(Vec2f(-0.25f, 3.5f)) == hash(Vec2f(-1.0f, 3.0f)))
        assert(hash(Vec3f(-0.25f, 3.5f, 7.75f)) == hash(Vec3f(-1.0f, 3.0f, 7.0f)))
    }

    @Test
    fun `should spread numbers evenly between 0 and 1`() {
        // given
        val size = 128

        // when
        val numbers = (0 until size * size).map { hash(Vec2f(it % size - 64.0f, it / size - 64.0f)) }

        // then
        val tenths = numbers.groupingBy { (it * 10.0f).toInt() }.eachCount()
        assert(numbers.all { it >= 0.0f && it < 1.0f })
        assert(tenths.size == 10)
        assert(tenths.values.all { it in 1475..1802 }) // 10% around a tenth of them
    }

    @Test
    fun `should not correlate neighbors`() {
        // given
        fun centered(x: Int, y: Int, z: Int): Float = hash(Vec3f(x * 1.0f, y * 1.0f, z * 1.0f)) - 0.5f
        fun correlation(dx: Int, dy: Int, dz: Int): Float {
            var sum = 0.0f
            for (x in 0 until 24) for (y in 0 until 24) for (z in 0 until 24) {
                sum += centered(x, y, z) * centered(x + dx, y + dy, z + dz)
            }
            return sum * 12.0f / (24 * 24 * 24)
        }

        // then
        assert(abs(correlation(1, 0, 0)) < 0.05f)
        assert(abs(correlation(0, 1, 0)) < 0.05f)
        assert(abs(correlation(0, 0, 1)) < 0.05f)
        assert(abs(correlation(1, -1, 0)) < 0.05f)
    }

}
