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
import com.xemantic.math.toVec2
import com.xemantic.math.toVec3
import com.xemantic.math.xy
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test

class FbmFloatTest {

    @Test
    fun `should give the same numbers in two dimensions as in double precision`() {
        // given
        val random = Random(1)

        // when
        val largestDifference = (0 until 1000).maxOf {
            val p = Vec2f(random.nextInt(-20480, 20480) / 1024f, random.nextInt(-20480, 20480) / 1024f)
            val octaves = random.nextInt(0, 8)
            val gain = random.nextInt(1, 10) / 10f
            val seed = random.nextInt()
            abs(fbm(p, octaves, gain, seed).toDouble() - fbm(p.toVec2(), octaves, gain.toDouble(), seed))
        }

        // then
        assert(largestDifference < 1e-5)
    }

    @Test
    fun `should give the same numbers in three dimensions as in double precision`() {
        // given
        val random = Random(1)

        // when
        val largestDifference = (0 until 1000).maxOf {
            val p = Vec3f(random.nextInt(-20480, 20480) / 1024f, random.nextInt(-20480, 20480) / 1024f, random.nextInt(-20480, 20480) / 1024f)
            val octaves = random.nextInt(0, 8)
            val gain = random.nextInt(1, 10) / 10f
            val seed = random.nextInt()
            abs(fbm(p, octaves, gain, seed).toDouble() - fbm(p.toVec3(), octaves, gain.toDouble(), seed))
        }

        // then
        assert(largestDifference < 1e-5)
    }

    @Test
    fun `should halve the strength of each octave by default`() {
        // given
        val p = Vec3f(0.3f, 0.45f, 0.6f)

        // then
        assert(fbm(p, octaves = 1) == 0.5f * gradientNoise(p))
        assert(fbm(p, octaves = 5) == fbm(p, octaves = 5, gain = 0.5f, seed = 0))
        assert(fbm(p.xy, octaves = 1) == 0.5f * gradientNoise(p.xy))
        assert(fbm(p.xy, octaves = 5) == fbm(p.xy, octaves = 5, gain = 0.5f, seed = 0))
    }

    @Test
    fun `should be 0 without octaves`() {
        // then
        assert(fbm(Vec2f(0.3f, 0.45f), octaves = 0) == 0.0f)
        assert(fbm(Vec3f(0.3f, 0.45f, 0.6f), octaves = 0) == 0.0f)
    }

    @Test
    fun `should not be flat at whole numbers unlike a single octave`() {
        // when
        val numbers2 = (-50..50).map { abs(fbm(Vec2f(it.toFloat(), 3.0f), octaves = 5)) }.average()
        val numbers3 = (-50..50).map { abs(fbm(Vec3f(it.toFloat(), 3.0f, -2.0f), octaves = 5)) }.average()

        // then
        assert(numbers2 > 0.03)
        assert(numbers3 > 0.03)
    }

    @Test
    fun `should give another noise for another seed`() {
        // given
        val random = Random(2)
        val positions = List(3000) { Vec3f(random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f, random.nextInt(-102400, 102400) / 1024f) }

        // when
        val noises = (0..4).map { seed -> positions.map { fbm(it, octaves = 4, seed = seed).toDouble() } }
        val largest = (1..4).maxOf { correlation(noises[0], noises[it]) }

        // then
        assert(largest < 0.1)
    }

}
