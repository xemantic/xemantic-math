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

import com.xemantic.kotlin.test.assert
import com.xemantic.math.Vec3f
import com.xemantic.math.test.isCloseTo
import com.xemantic.math.toVec3
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test

class RepeatingNoiseFloatTest {

    @Test
    fun `should give the same numbers as the definition of the pattern`() {
        // given
        val random = Random(1)

        // when
        val largestDifference = (0 until 20000).map {
            // short enough in binary, so that the multiplication by the cells is exact in 32 bits
            val p = Vec3f(random.nextInt(-3072, 3072) / 1024f, random.nextInt(-3072, 3072) / 1024f, random.nextInt(-3072, 3072) / 1024f)
            val cells = random.nextInt(1, if (it % 2 == 0) 20 else 5000)
            val seed = random.nextInt()
            abs(repeatingNoise(p, cells, seed).toDouble() - referenceRepeatingNoise(p.toVec3(), cells, seed))
        }.max()

        // then
        assert(largestDifference < 1e-5)
    }

    @Test
    fun `should be seamless in all three directions`() {
        // given
        val random = Random(2)

        // when
        val largestDifference = (0 until 1000).flatMap {
            // multiples of a power of 2, so that adding 1 is exact
            val p = Vec3f(random.nextInt(-2048, 2048) / 1024.0f, random.nextInt(-2048, 2048) / 1024.0f, random.nextInt(-2048, 2048) / 1024.0f)
            val cells = random.nextInt(1, 20)
            val noise = repeatingNoise(p, cells)
            listOf(Vec3f(1.0f, 0.0f, 0.0f), Vec3f(0.0f, 1.0f, 0.0f), Vec3f(0.0f, 0.0f, 1.0f)).map {
                abs(noise - repeatingNoise(p + it, cells))
            }
        }.max()

        // then
        assert(largestDifference < 1e-5f)
    }

    @Test
    fun `should be continuous in all three directions also where it repeats`() {
        // when
        val largestStep = listOf(Vec3f(1.0f, 0.0f, 0.0f), Vec3f(0.0f, 1.0f, 0.0f), Vec3f(0.0f, 0.0f, 1.0f)).flatMap { direction ->
            val line = (-4096..4096).map { repeatingNoise(Vec3f(0.3f, 0.45f, 0.6f) + direction * (it / 2048.0f), cells = 4) }
            line.zipWithNext { a, b -> abs(a - b) }
        }.max()

        // then
        assert(largestStep < 0.01f)
        assert(largestStep > 0.001f) // it is not flat
    }

    @Test
    fun `should give another noise for another seed`() {
        // given
        val positions = (0 until 100).map { Vec3f(it * 0.137f, it * 0.071f, it * 0.213f) }

        // when
        val noises = listOf(0, 1, 2, -1, Int.MIN_VALUE).map { seed ->
            positions.map { repeatingNoise(it, cells = 8, seed) }
        }

        val distinct = noises.toSet().size

        // then
        assert(distinct == 5)
    }

    @Test
    fun `should not give the noise of another seed moved by some cells`() {
        // given
        val positions = (0 until 100).map { Vec3f(it * 0.137f, it * 0.071f, it * 0.213f) }

        // when
        val smallestDifference = listOf(4, 8, 16).flatMap { cells ->
            (1..16).flatMap { seed ->
                (0 until cells).map { shift ->
                    val moved = Vec3f(shift / cells.toFloat(), 0.0f, 0.0f)
                    positions.maxOf { abs(repeatingNoise(it, cells, seed) - repeatingNoise(it + moved, cells, seed = 0)) }
                }
            }
        }.min()

        // then
        assert(smallestDifference > 0.1f)
    }

    @Test
    fun `should use the seed 0 by default`() {
        // given
        val p = Vec3f(0.3f, 0.45f, 0.6f)

        // then
        assert(repeatingNoise(p, cells = 8) == repeatingNoise(p, cells = 8, seed = 0))
        assert(repeatingNoise(p, cells = 8) != 0.0f)
    }

    @Test
    fun `should stay between -1 and 1 with both signs`() {
        // given
        val random = Random(3)

        // when
        val noises = (0 until 20000).map {
            repeatingNoise(Vec3f(random.nextFloat(), random.nextFloat(), random.nextFloat()), cells = 16)
        }
        val min = noises.min()
        val max = noises.max()
        val average = noises.sum() / noises.size.toFloat()

        // then
        assert(min >= -1.0f && min < -0.7f)
        assert(max <= 1.0f && max > 0.7f)
        assert(abs(average) < 0.03f)
    }

    @Test
    fun `should be 0 at the corners of cells`() {
        // when
        val noises = (-8..16).map { repeatingNoise(Vec3f(it / 8.0f, 1.0f - it / 8.0f, it / 4.0f), cells = 8) }

        // then
        assert(noises.all { it == 0.0f })
    }

    @Test
    fun `should repeat a single cell`() {
        // given
        val p = Vec3f(0.25f, 0.375f, 0.625f)

        // when
        val noise = repeatingNoise(p, cells = 1, seed = 5)

        // then
        assert(noise != 0.0f)
        assert(repeatingNoise(p + 1.0f, cells = 1, seed = 5) isCloseTo noise)
        assert(repeatingNoise(p - 3.0f, cells = 1, seed = 5) isCloseTo noise)
    }

}
