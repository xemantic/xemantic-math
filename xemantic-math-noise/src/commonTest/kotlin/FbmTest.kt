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
import com.xemantic.math.Vec2
import com.xemantic.math.Vec3
import com.xemantic.math.xy
import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random
import kotlin.test.Test

class FbmTest {

    @Test
    fun `should add octaves which are each twice as fine in two dimensions`() {
        // given
        val random = Random(1)
        fun expected(p: Vec2, octaves: Int, gain: Double, seed: Int) = (0 until octaves).sumOf { octave ->
            val scale = 2.0.pow(octave)
            val at = p * scale + Vec2(0.3125, 0.5625) * (scale - 1.0)
            (1.0 - gain) * gain.pow(octave) * referenceGradientNoise(at, seed + octave * OCTAVE_SEED)
        }

        // when
        val largestDifference = (0 until 1000).maxOf {
            val p = Vec2(random.nextDouble(-20.0, 20.0), random.nextDouble(-20.0, 20.0))
            val octaves = random.nextInt(0, 8)
            val gain = random.nextDouble(0.1, 0.9)
            val seed = random.nextInt()
            abs(fbm(p, octaves, gain, seed) - expected(p, octaves, gain, seed))
        }

        // then
        assert(largestDifference < 1e-11)
    }

    @Test
    fun `should add octaves which are each twice as fine in three dimensions`() {
        // given
        val random = Random(1)
        fun expected(p: Vec3, octaves: Int, gain: Double, seed: Int) = (0 until octaves).sumOf { octave ->
            val scale = 2.0.pow(octave)
            val at = p * scale + Vec3(0.3125, 0.5625, 0.8125) * (scale - 1.0)
            (1.0 - gain) * gain.pow(octave) * referenceGradientNoise(at, seed + octave * OCTAVE_SEED)
        }

        // when
        val largestDifference = (0 until 1000).maxOf {
            val p = Vec3(random.nextDouble(-20.0, 20.0), random.nextDouble(-20.0, 20.0), random.nextDouble(-20.0, 20.0))
            val octaves = random.nextInt(0, 8)
            val gain = random.nextDouble(0.1, 0.9)
            val seed = random.nextInt()
            abs(fbm(p, octaves, gain, seed) - expected(p, octaves, gain, seed))
        }

        // then
        assert(largestDifference < 1e-11)
    }

    @Test
    fun `should halve the strength of each octave by default`() {
        // given
        val p = Vec3(0.3, 0.45, 0.6)

        // then
        assert(fbm(p, octaves = 1) == 0.5 * gradientNoise(p))
        assert(fbm(p, octaves = 5) == fbm(p, octaves = 5, gain = 0.5, seed = 0))
        assert(fbm(p.xy, octaves = 1) == 0.5 * gradientNoise(p.xy))
        assert(fbm(p.xy, octaves = 5) == fbm(p.xy, octaves = 5, gain = 0.5, seed = 0))
    }

    @Test
    fun `should be 0 without octaves`() {
        // then
        assert(fbm(Vec2(0.3, 0.45), octaves = 0) == 0.0)
        assert(fbm(Vec3(0.3, 0.45, 0.6), octaves = 0) == 0.0)
    }

    @Test
    fun `should not be flat at whole numbers unlike a single octave`() {
        // when
        val numbers2 = (-50..50).map { abs(fbm(Vec2(it.toDouble(), 3.0), octaves = 5)) }.average()
        val numbers3 = (-50..50).map { abs(fbm(Vec3(it.toDouble(), 3.0, -2.0), octaves = 5)) }.average()

        // then
        assert(numbers2 > 0.03)
        assert(numbers3 > 0.03)
    }

    @Test
    fun `should give another noise for another seed`() {
        // given
        val random = Random(2)
        val positions = List(3000) { Vec3(random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0), random.nextDouble(-100.0, 100.0)) }

        // when
        val noises = (0..4).map { seed -> positions.map { fbm(it, octaves = 4, seed = seed) } }
        val largest = (1..4).maxOf { correlation(noises[0], noises[it]) }

        // then
        assert(largest < 0.1)
    }

}

/** Multiplied by the constant for seeds, modulo 2^32, it is the number which the library adds for each octave. */
private const val OCTAVE_SEED = 1955117077
