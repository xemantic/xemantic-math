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
import com.xemantic.math.test.isCloseTo
import com.xemantic.math.xy
import kotlin.test.Test

/** The expected values were calculated by the original GLSL code, in 32 bits, and some are far from 0, hence the tolerance. */
class SimplexNoiseFloatTest {

    @Test
    fun `should calculate two-dimensional noise as the original does`() {
        // then
        assert(simplexNoise(Vec2f(-0.5f, 5.875f)).isCloseTo(0.203791887f, tolerance = 1e-3f))
        assert(simplexNoise(Vec2f(-3.25f, -9.75f)).isCloseTo(-0.233170226f, tolerance = 1e-3f))
        assert(simplexNoise(Vec2f(-9.75f, 7.125f)).isCloseTo(0.470566392f, tolerance = 1e-3f))
        assert(simplexNoise(Vec2f(0.375f, 301.25f)).isCloseTo(-0.416402608f, tolerance = 1e-3f))
        assert(simplexNoise(Vec2f(12.625f, -3.25f)).isCloseTo(-0.0218938328f, tolerance = 1e-3f))
        assert(simplexNoise(Vec2f(301.25f, 0.375f)).isCloseTo(0.505417228f, tolerance = 1e-3f))
        assert(simplexNoise(Vec2f(5.875f, 2.0625f)).isCloseTo(0.340017766f, tolerance = 1e-3f))
        assert(simplexNoise(Vec2f(7.125f, 12.625f)).isCloseTo(-0.0971092433f, tolerance = 1e-3f))
    }

    @Test
    fun `should calculate three-dimensional noise as the original does`() {
        // then
        assert(simplexNoise(Vec3f(-0.5f, 5.875f, 301.25f)).isCloseTo(-0.0244900249f, tolerance = 1e-3f))
        assert(simplexNoise(Vec3f(-17.375f, -0.5f, -17.375f)).isCloseTo(0.4981938f, tolerance = 1e-3f))
        assert(simplexNoise(Vec3f(-2.25f, -9.75f, -3.25f)).isCloseTo(-0.30817005f, tolerance = 1e-3f))
        assert(simplexNoise(Vec3f(-3.25f, -9.75f, -3.25f)).isCloseTo(-0.374555498f, tolerance = 1e-3f))
        assert(simplexNoise(Vec3f(0.375f, 301.25f, 5.875f)).isCloseTo(-0.00919459201f, tolerance = 1e-3f))
        assert(simplexNoise(Vec3f(1.375f, 301.25f, 5.875f)).isCloseTo(0.550084949f, tolerance = 1e-3f))
        assert(simplexNoise(Vec3f(12.625f, -3.25f, -9.75f)).isCloseTo(-0.0143418992f, tolerance = 1e-3f))
        assert(simplexNoise(Vec3f(6.875f, 2.0625f, 12.625f)).isCloseTo(-0.330230951f, tolerance = 1e-3f))
    }

    @Test
    fun `should calculate two-dimensional noise between -1 and 1 with both signs`() {
        // given
        var min = 0.0f
        var max = 0.0f

        // when
        for (i in 0 until 1000) {
            val p = Vec3f(i * 0.37f - 150.0f, i * 0.73f - 300.0f, i * 0.19f - 90.0f).xy
            val noise = simplexNoise(p)
            min = minOf(min, noise)
            max = maxOf(max, noise)
        }

        // then
        assert(min > -1.05f && min < -0.5f)
        assert(max < 1.05f && max > 0.5f)
    }

    @Test
    fun `should calculate three-dimensional noise between -1 and 1 with both signs`() {
        // given
        var min = 0.0f
        var max = 0.0f

        // when
        for (i in 0 until 1000) {
            val p = Vec3f(i * 0.37f - 150.0f, i * 0.73f - 300.0f, i * 0.19f - 90.0f)
            val noise = simplexNoise(p)
            min = minOf(min, noise)
            max = maxOf(max, noise)
        }

        // then
        assert(min > -1.05f && min < -0.5f)
        assert(max < 1.05f && max > 0.5f)
    }

}
