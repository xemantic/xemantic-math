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
import com.xemantic.math.test.isCloseTo
import com.xemantic.math.xy
import kotlin.test.Test

/** The expected values were calculated by the original GLSL code, in 32 bits, and some are far from 0, hence the tolerance. */
class SimplexNoiseTest {

    @Test
    fun `should calculate two-dimensional noise as the original does`() {
        // then
        assert(simplexNoise(Vec2(-0.5, 5.875)).isCloseTo(0.203791887, tolerance = 1e-3))
        assert(simplexNoise(Vec2(-3.25, -9.75)).isCloseTo(-0.233170226, tolerance = 1e-3))
        assert(simplexNoise(Vec2(-9.75, 7.125)).isCloseTo(0.470566392, tolerance = 1e-3))
        assert(simplexNoise(Vec2(0.375, 301.25)).isCloseTo(-0.416402608, tolerance = 1e-3))
        assert(simplexNoise(Vec2(12.625, -3.25)).isCloseTo(-0.0218938328, tolerance = 1e-3))
        assert(simplexNoise(Vec2(301.25, 0.375)).isCloseTo(0.505417228, tolerance = 1e-3))
        assert(simplexNoise(Vec2(5.875, 2.0625)).isCloseTo(0.340017766, tolerance = 1e-3))
        assert(simplexNoise(Vec2(7.125, 12.625)).isCloseTo(-0.0971092433, tolerance = 1e-3))
    }

    @Test
    fun `should calculate three-dimensional noise as the original does`() {
        // then
        assert(simplexNoise(Vec3(-0.5, 5.875, 301.25)).isCloseTo(-0.0244900249, tolerance = 1e-3))
        assert(simplexNoise(Vec3(-17.375, -0.5, -17.375)).isCloseTo(0.4981938, tolerance = 1e-3))
        assert(simplexNoise(Vec3(-2.25, -9.75, -3.25)).isCloseTo(-0.30817005, tolerance = 1e-3))
        assert(simplexNoise(Vec3(-3.25, -9.75, -3.25)).isCloseTo(-0.374555498, tolerance = 1e-3))
        assert(simplexNoise(Vec3(0.375, 301.25, 5.875)).isCloseTo(-0.00919459201, tolerance = 1e-3))
        assert(simplexNoise(Vec3(1.375, 301.25, 5.875)).isCloseTo(0.550084949, tolerance = 1e-3))
        assert(simplexNoise(Vec3(12.625, -3.25, -9.75)).isCloseTo(-0.0143418992, tolerance = 1e-3))
        assert(simplexNoise(Vec3(6.875, 2.0625, 12.625)).isCloseTo(-0.330230951, tolerance = 1e-3))
    }

    @Test
    fun `should calculate two-dimensional noise between -1 and 1 with both signs`() {
        // given
        var min = 0.0
        var max = 0.0

        // when
        for (i in 0 until 1000) {
            val p = Vec3(i * 0.37 - 150.0, i * 0.73 - 300.0, i * 0.19 - 90.0).xy
            val noise = simplexNoise(p)
            min = minOf(min, noise)
            max = maxOf(max, noise)
        }

        // then
        assert(min > -1.05 && min < -0.5)
        assert(max < 1.05 && max > 0.5)
    }

    @Test
    fun `should calculate three-dimensional noise between -1 and 1 with both signs`() {
        // given
        var min = 0.0
        var max = 0.0

        // when
        for (i in 0 until 1000) {
            val p = Vec3(i * 0.37 - 150.0, i * 0.73 - 300.0, i * 0.19 - 90.0)
            val noise = simplexNoise(p)
            min = minOf(min, noise)
            max = maxOf(max, noise)
        }

        // then
        assert(min > -1.05 && min < -0.5)
        assert(max < 1.05 && max > 0.5)
    }

}
