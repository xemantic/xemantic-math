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
import com.xemantic.math.Vec2f
import com.xemantic.math.Vec3f
import com.xemantic.math.times
import com.xemantic.math.toVec2
import com.xemantic.math.toVec3
import com.xemantic.math.xy
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test

class GradientNoiseFloatTest {

    @Test
    fun `should give the same numbers in two dimensions as the definition of the pattern`() {
        // given
        val random = Random(1)

        // when
        val largestDifference = (0 until 20000).maxOf {
            val p = Vec2f(random.nextInt(-32000, 32000) / 64f, random.nextInt(-32000, 32000) / 64f)
            val seed = random.nextInt()
            abs(gradientNoise(p, seed).toDouble() - referenceGradientNoise(p.toVec2(), seed))
        }

        // then
        assert(largestDifference < 1e-5)
    }

    @Test
    fun `should be continuous in two dimensions`() {
        // when
        val largestStep = listOf(Vec2f(1.0f, 0.0f), Vec2f(0.0f, 1.0f)).maxOf { direction ->
            val line = (-4096..4096).map { gradientNoise(Vec2f(0.3f, 0.45f) + direction * (it / 512.0f)) }
            line.zipWithNext { a, b -> abs(a - b) }.max()
        }

        // then
        assert(largestStep < 0.01f)
        assert(largestStep > 0.001f) // it is not flat
    }

    @Test
    fun `should be 0 at whole numbers in two dimensions`() {
        // when
        val noises = (-10..10).map { gradientNoise(Vec2f(it.toFloat(), (it * 3 - 7).toFloat())) }

        // then
        assert(noises.all { it == 0.0f })
    }

    @Test
    fun `should stay roughly between -1 and 1 in two dimensions`() {
        // given
        val random = Random(2)

        // when
        val noises = (0 until 20000).map { gradientNoise(Vec2f(random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f)) }
        val min = noises.min()
        val max = noises.max()
        val average = noises.sum() / noises.size.toFloat()

        // then
        assert(min > -1.04f && min < -0.7f)
        assert(max < 1.04f && max > 0.7f)
        assert(abs(average) < 0.02f)
    }

    @Test
    fun `should not resemble the noise of another seed or of other cells in two dimensions`() {
        // given
        val random = Random(3)
        val positions = List(3000) { Vec2f(random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f) }
        val noises = positions.map { gradientNoise(it).toDouble() }

        // when
        val seeds = (1..4).flatMap { seed ->
            (-1..1).map { shift -> correlation(noises, positions.map { gradientNoise(it + shift.toFloat() * Vec2f(1.0f, 0.0f), seed).toDouble() }) }
        }
        // the last component is the one which the hash mixes the least
        val cells = (2..40).map { shift ->
            correlation(noises, positions.map { gradientNoise(it + shift.toFloat() * Vec2f(0.0f, 1.0f)).toDouble() })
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
            val p = Vec3f(random.nextInt(-32000, 32000) / 64f, random.nextInt(-32000, 32000) / 64f, random.nextInt(-32000, 32000) / 64f)
            val seed = random.nextInt()
            abs(gradientNoise(p, seed).toDouble() - referenceGradientNoise(p.toVec3(), seed))
        }

        // then
        assert(largestDifference < 1e-5)
    }

    @Test
    fun `should be continuous in three dimensions`() {
        // when
        val largestStep = listOf(Vec3f(1.0f, 0.0f, 0.0f), Vec3f(0.0f, 1.0f, 0.0f), Vec3f(0.0f, 0.0f, 1.0f)).maxOf { direction ->
            val line = (-4096..4096).map { gradientNoise(Vec3f(0.3f, 0.45f, 0.6f) + direction * (it / 512.0f)) }
            line.zipWithNext { a, b -> abs(a - b) }.max()
        }

        // then
        assert(largestStep < 0.01f)
        assert(largestStep > 0.001f) // it is not flat
    }

    @Test
    fun `should be 0 at whole numbers in three dimensions`() {
        // when
        val noises = (-10..10).map { gradientNoise(Vec3f(it.toFloat(), (it * 3 - 7).toFloat(), (5 - it).toFloat())) }

        // then
        assert(noises.all { it == 0.0f })
    }

    @Test
    fun `should stay roughly between -1 and 1 in three dimensions`() {
        // given
        val random = Random(2)

        // when
        val noises = (0 until 20000).map { gradientNoise(Vec3f(random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f)) }
        val min = noises.min()
        val max = noises.max()
        val average = noises.sum() / noises.size.toFloat()

        // then
        assert(min > -1.04f && min < -0.7f)
        assert(max < 1.04f && max > 0.7f)
        assert(abs(average) < 0.02f)
    }

    @Test
    fun `should not resemble the noise of another seed or of other cells in three dimensions`() {
        // given
        val random = Random(3)
        val positions = List(3000) { Vec3f(random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f) }
        val noises = positions.map { gradientNoise(it).toDouble() }

        // when
        val seeds = (1..4).flatMap { seed ->
            (-1..1).map { shift -> correlation(noises, positions.map { gradientNoise(it + shift.toFloat() * Vec3f(1.0f, 0.0f, 0.0f), seed).toDouble() }) }
        }
        // the last component is the one which the hash mixes the least
        val cells = (2..40).map { shift ->
            correlation(noises, positions.map { gradientNoise(it + shift.toFloat() * Vec3f(0.0f, 0.0f, 1.0f)).toDouble() })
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
        val p = Vec3f(0.3f, 0.45f, 0.6f)

        // then
        assert(gradientNoise(p) == gradientNoise(p, seed = 0))
        assert(gradientNoise(p.xy) == gradientNoise(p.xy, seed = 0))
    }

}
