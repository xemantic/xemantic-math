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
import com.xemantic.math.Vec3
import com.xemantic.math.test.isCloseTo
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test

class RepeatingNoiseTest {

    @Test
    fun `should give the same numbers as the definition of the pattern`() {
        // given
        val random = Random(1)

        // when
        val largestDifference = (0 until 20000).map {
            val p = Vec3(random.nextDouble(-3.0, 3.0), random.nextDouble(-3.0, 3.0), random.nextDouble(-3.0, 3.0))
            val cells = random.nextInt(1, if (it % 2 == 0) 20 else 5000)
            val seed = random.nextInt()
            abs(repeatingNoise(p, cells, seed) - referenceRepeatingNoise(p, cells, seed))
        }.max()

        // then
        assert(largestDifference < 1e-12)
    }

    @Test
    fun `should be seamless in all three directions`() {
        // given
        val random = Random(2)

        // when
        val largestDifference = (0 until 1000).flatMap {
            // multiples of a power of 2, so that adding 1 is exact
            val p = Vec3(random.nextInt(-2048, 2048) / 1024.0, random.nextInt(-2048, 2048) / 1024.0, random.nextInt(-2048, 2048) / 1024.0)
            val cells = random.nextInt(1, 20)
            val noise = repeatingNoise(p, cells)
            listOf(Vec3(1.0, 0.0, 0.0), Vec3(0.0, 1.0, 0.0), Vec3(0.0, 0.0, 1.0)).map {
                abs(noise - repeatingNoise(p + it, cells))
            }
        }.max()

        // then
        assert(largestDifference < 1e-12)
    }

    @Test
    fun `should be continuous in all three directions also where it repeats`() {
        // when
        val largestStep = listOf(Vec3(1.0, 0.0, 0.0), Vec3(0.0, 1.0, 0.0), Vec3(0.0, 0.0, 1.0)).flatMap { direction ->
            val line = (-4096..4096).map { repeatingNoise(Vec3(0.3, 0.45, 0.6) + direction * (it / 2048.0), cells = 4) }
            line.zipWithNext { a, b -> abs(a - b) }
        }.max()

        // then
        assert(largestStep < 0.01)
        assert(largestStep > 0.001) // it is not flat
    }

    @Test
    fun `should give another noise for another seed`() {
        // given
        val positions = (0 until 100).map { Vec3(it * 0.137, it * 0.071, it * 0.213) }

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
        val positions = (0 until 100).map { Vec3(it * 0.137, it * 0.071, it * 0.213) }

        // when
        val smallestDifference = listOf(4, 8, 16).flatMap { cells ->
            (1..16).flatMap { seed ->
                (0 until cells).map { shift ->
                    val moved = Vec3(shift / cells.toDouble(), 0.0, 0.0)
                    positions.maxOf { abs(repeatingNoise(it, cells, seed) - repeatingNoise(it + moved, cells, seed = 0)) }
                }
            }
        }.min()

        // then
        assert(smallestDifference > 0.1)
    }

    @Test
    fun `should not give the columns of another seed in another order`() {
        // given
        val seeds = (-32..32) + listOf(Int.MIN_VALUE, Int.MAX_VALUE)

        // when
        val distinct = seeds.flatMap { seed ->
            val hashSeed = hashedSeed(seed)
            (0 until 64).map { hashedX(hashSeed, it) }
        }.toSet().size

        // then
        assert(distinct == seeds.size * 64)
    }

    @Test
    fun `should use the seed 0 by default`() {
        // given
        val p = Vec3(0.3, 0.45, 0.6)

        // then
        assert(repeatingNoise(p, cells = 8) == repeatingNoise(p, cells = 8, seed = 0))
        assert(repeatingNoise(p, cells = 8) != 0.0)
    }

    @Test
    fun `should stay between -1 and 1 with both signs`() {
        // given
        val random = Random(3)

        // when
        val noises = (0 until 20000).map {
            repeatingNoise(Vec3(random.nextDouble(), random.nextDouble(), random.nextDouble()), cells = 16)
        }
        val min = noises.min()
        val max = noises.max()
        val average = noises.sum() / noises.size.toDouble()

        // then
        assert(min >= -1.0 && min < -0.7)
        assert(max <= 1.0 && max > 0.7)
        assert(abs(average) < 0.03)
    }

    @Test
    fun `should be 0 at the corners of cells`() {
        // when
        val noises = (-8..16).map { repeatingNoise(Vec3(it / 8.0, 1.0 - it / 8.0, it / 4.0), cells = 8) }

        // then
        assert(noises.all { it == 0.0 })
    }

    @Test
    fun `should repeat a single cell`() {
        // given
        val p = Vec3(0.25, 0.375, 0.625)

        // when
        val noise = repeatingNoise(p, cells = 1, seed = 5)

        // then
        assert(noise != 0.0)
        assert(repeatingNoise(p + 1.0, cells = 1, seed = 5) isCloseTo noise)
        assert(repeatingNoise(p - 3.0, cells = 1, seed = 5) isCloseTo noise)
    }

}
