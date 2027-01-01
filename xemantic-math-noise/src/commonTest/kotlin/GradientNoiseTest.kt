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
import com.xemantic.math.times
import com.xemantic.math.xy
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test

class GradientNoiseTest {

    @Test
    fun `should give the same numbers in two dimensions as the definition of the pattern`() {
        // given
        val random = Random(1)

        // when
        val largestDifference = (0 until 20000).maxOf {
            val p = Vec2(random.nextDouble(-500.0, 500.0), random.nextDouble(-500.0, 500.0))
            val seed = random.nextInt()
            abs(gradientNoise(p, seed) - referenceGradientNoise(p, seed))
        }

        // then
        assert(largestDifference < 1e-11)
    }

    @Test
    fun `should be continuous in two dimensions`() {
        // when
        val largestStep = listOf(Vec2(1.0, 0.0), Vec2(0.0, 1.0)).maxOf { direction ->
            val line = (-4096..4096).map { gradientNoise(Vec2(0.3, 0.45) + direction * (it / 512.0)) }
            line.zipWithNext { a, b -> abs(a - b) }.max()
        }

        // then
        assert(largestStep < 0.01)
        assert(largestStep > 0.001) // it is not flat
    }

    @Test
    fun `should be 0 at whole numbers in two dimensions`() {
        // when
        val noises = (-10..10).map { gradientNoise(Vec2(it.toDouble(), (it * 3 - 7).toDouble())) }

        // then
        assert(noises.all { it == 0.0 })
    }

    @Test
    fun `should stay roughly between -1 and 1 in two dimensions`() {
        // given
        val random = Random(2)

        // when
        val noises = (0 until 20000).map { gradientNoise(Vec2(random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0))) }
        val min = noises.min()
        val max = noises.max()
        val average = noises.sum() / noises.size.toDouble()

        // then
        assert(min > -1.04 && min < -0.7)
        assert(max < 1.04 && max > 0.7)
        assert(abs(average) < 0.02)
    }

    @Test
    fun `should not resemble the noise of another seed or of other cells in two dimensions`() {
        // given
        val random = Random(3)
        val positions = List(3000) { Vec2(random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0)) }
        val noises = positions.map { gradientNoise(it) }

        // when
        val seeds = (1..4).flatMap { seed ->
            (-1..1).map { shift -> correlation(noises, positions.map { gradientNoise(it + shift.toDouble() * Vec2(1.0, 0.0), seed) }) }
        }
        // the last component is the one which the hash mixes the least
        val cells = (2..40).map { shift ->
            correlation(noises, positions.map { gradientNoise(it + shift.toDouble() * Vec2(0.0, 1.0)) })
        }
        val largestOfSeeds = seeds.max()
        val largestOfCells = cells.max()

        // then
        assert(largestOfSeeds < 0.1)
        assert(largestOfCells < 0.1)
    }

    @Test
    fun `should give the same numbers in three dimensions as the definition of the pattern`() {
        // given
        val random = Random(1)

        // when
        val largestDifference = (0 until 20000).maxOf {
            val p = Vec3(random.nextDouble(-500.0, 500.0), random.nextDouble(-500.0, 500.0), random.nextDouble(-500.0, 500.0))
            val seed = random.nextInt()
            abs(gradientNoise(p, seed) - referenceGradientNoise(p, seed))
        }

        // then
        assert(largestDifference < 1e-11)
    }

    @Test
    fun `should be continuous in three dimensions`() {
        // when
        val largestStep = listOf(Vec3(1.0, 0.0, 0.0), Vec3(0.0, 1.0, 0.0), Vec3(0.0, 0.0, 1.0)).maxOf { direction ->
            val line = (-4096..4096).map { gradientNoise(Vec3(0.3, 0.45, 0.6) + direction * (it / 512.0)) }
            line.zipWithNext { a, b -> abs(a - b) }.max()
        }

        // then
        assert(largestStep < 0.01)
        assert(largestStep > 0.001) // it is not flat
    }

    @Test
    fun `should be 0 at whole numbers in three dimensions`() {
        // when
        val noises = (-10..10).map { gradientNoise(Vec3(it.toDouble(), (it * 3 - 7).toDouble(), (5 - it).toDouble())) }

        // then
        assert(noises.all { it == 0.0 })
    }

    @Test
    fun `should stay roughly between -1 and 1 in three dimensions`() {
        // given
        val random = Random(2)

        // when
        val noises = (0 until 20000).map { gradientNoise(Vec3(random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0))) }
        val min = noises.min()
        val max = noises.max()
        val average = noises.sum() / noises.size.toDouble()

        // then
        assert(min > -1.04 && min < -0.7)
        assert(max < 1.04 && max > 0.7)
        assert(abs(average) < 0.02)
    }

    @Test
    fun `should not resemble the noise of another seed or of other cells in three dimensions`() {
        // given
        val random = Random(3)
        val positions = List(3000) { Vec3(random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0)) }
        val noises = positions.map { gradientNoise(it) }

        // when
        val seeds = (1..4).flatMap { seed ->
            (-1..1).map { shift -> correlation(noises, positions.map { gradientNoise(it + shift.toDouble() * Vec3(1.0, 0.0, 0.0), seed) }) }
        }
        // the last component is the one which the hash mixes the least
        val cells = (2..40).map { shift ->
            correlation(noises, positions.map { gradientNoise(it + shift.toDouble() * Vec3(0.0, 0.0, 1.0)) })
        }
        val largestOfSeeds = seeds.max()
        val largestOfCells = cells.max()

        // then
        assert(largestOfSeeds < 0.1)
        assert(largestOfCells < 0.1)
    }

    @Test
    fun `should use the seed 0 by default`() {
        // given
        val p = Vec3(0.3, 0.45, 0.6)

        // then
        assert(gradientNoise(p) == gradientNoise(p, seed = 0))
        assert(gradientNoise(p.xy) == gradientNoise(p.xy, seed = 0))
    }

}
