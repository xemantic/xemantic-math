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
import kotlin.math.abs
import kotlin.test.Test

/**
 * A literal translation of the original fails it in three dimensions,
 * because the rounding error chooses different gradients in each precision.
 */
class NoisePrecisionTest {

    @Test
    fun `should calculate the same two-dimensional simplex noise in both precisions`() {
        // when
        val largestDifference = (0 until 1000).map { i ->
            val p = Vec2f(i * 0.25f - 125f, 90f - i * 0.125f)
            abs(simplexNoise(p.toVec2()) - simplexNoise(p).toDouble())
        }.max()

        // then
        assert(largestDifference < 1e-3)
    }

    @Test
    fun `should calculate the same three-dimensional simplex noise in both precisions`() {
        // when
        val largestDifference = (0 until 1000).map { i ->
            val p = Vec3f(i * 0.25f - 125f, 90f - i * 0.125f, i * 0.0625f - 30f)
            abs(simplexNoise(p.toVec3()) - simplexNoise(p).toDouble())
        }.max()

        // then
        assert(largestDifference < 1e-3)
    }

    @Test
    fun `should calculate the same two-dimensional Perlin noise in both precisions`() {
        // when
        val largestDifference = (0 until 1000).map { i ->
            val p = Vec2f(i * 0.25f - 125f, 90f - i * 0.125f)
            abs(perlinNoise(p.toVec2()) - perlinNoise(p).toDouble())
        }.max()

        // then
        assert(largestDifference < 1e-3)
    }

    @Test
    fun `should calculate the same three-dimensional Perlin noise in both precisions`() {
        // when
        val largestDifference = (0 until 1000).map { i ->
            val p = Vec3f(i * 0.25f - 125f, 90f - i * 0.125f, i * 0.0625f - 30f)
            abs(perlinNoise(p.toVec3()) - perlinNoise(p).toDouble())
        }.max()

        // then
        assert(largestDifference < 1e-3)
    }

    @Test
    fun `should calculate the same repeating noise in both precisions`() {
        // when
        val largestDifference = (0 until 1000).map { i ->
            val p = Vec3f(i * 0.013f - 6f, 4f - i * 0.007f, i * 0.0031f - 1f)
            abs(repeatingNoise(p.toVec3(), cells = 12, seed = i) - repeatingNoise(p, cells = 12, seed = i).toDouble())
        }.max()

        // then
        assert(largestDifference < 1e-4)
    }

}
