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
class PerlinNoiseFloatTest {

    @Test
    fun `should calculate two-dimensional noise as the original does`() {
        // then
        assert(perlinNoise(Vec2f(-0.5f, 5.875f)).isCloseTo(-0.199391112f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(-3.25f, -9.75f)).isCloseTo(0.0989773795f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(-9.75f, 7.125f)).isCloseTo(-0.256251633f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(0.375f, 301.25f)).isCloseTo(-0.420861989f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(12.625f, -3.25f)).isCloseTo(0.493255824f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(301.25f, 0.375f)).isCloseTo(0.157574981f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(5.875f, 2.0625f)).isCloseTo(-0.142114893f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(7.125f, 12.625f)).isCloseTo(-0.395839304f, tolerance = 1e-3f))
    }

    @Test
    fun `should calculate three-dimensional noise as the original does`() {
        // then
        assert(perlinNoise(Vec3f(-2.25f, -9.75f, -3.25f)).isCloseTo(-0.226048723f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(-3.25f, -9.75f, -3.25f)).isCloseTo(0.338758796f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(-9.75f, 7.125f, 0.375f)).isCloseTo(-0.359767556f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(1.375f, 301.25f, 5.875f)).isCloseTo(0.283655524f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(13.625f, -3.25f, -9.75f)).isCloseTo(-0.402505904f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(301.25f, 0.375f, 7.125f)).isCloseTo(0.0511955582f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(302.25f, 0.375f, 7.125f)).isCloseTo(-0.456130236f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(5.875f, 2.0625f, 12.625f)).isCloseTo(0.262295723f, tolerance = 1e-3f))
    }

    @Test
    fun `should calculate two-dimensional periodic noise as the original does`() {
        // then
        assert(perlinNoise(Vec2f(-0.5f, 5.875f), Vec2f(4.0f, 3.0f)).isCloseTo(0.146596834f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(-3.25f, -9.75f), Vec2f(4.0f, 3.0f)).isCloseTo(0.138123825f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(-9.75f, 7.125f), Vec2f(4.0f, 3.0f)).isCloseTo(0.342962325f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(0.375f, 301.25f), Vec2f(4.0f, 3.0f)).isCloseTo(0.143034682f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(12.625f, -3.25f), Vec2f(4.0f, 3.0f)).isCloseTo(-0.393642157f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(301.25f, 0.375f), Vec2f(4.0f, 3.0f)).isCloseTo(0.549547672f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(5.875f, 2.0625f), Vec2f(4.0f, 3.0f)).isCloseTo(0.151099429f, tolerance = 1e-3f))
        assert(perlinNoise(Vec2f(7.125f, 12.625f), Vec2f(4.0f, 3.0f)).isCloseTo(-0.511845946f, tolerance = 1e-3f))
    }

    @Test
    fun `should calculate three-dimensional periodic noise as the original does`() {
        // then
        assert(perlinNoise(Vec3f(-15.375f, -0.5f, -16.375f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(0.316345781f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(-3.25f, -9.75f, -3.25f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(-0.213493645f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(-8.75f, 7.125f, 0.375f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(0.163759485f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(-9.75f, 7.125f, 0.375f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(-0.412088364f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(0.5f, 5.875f, 301.25f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(-0.0618906133f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(2.0625f, -18.375f, 0.5f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(0.262392968f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(7.125f, 11.625f, 3.0625f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(0.44934532f, tolerance = 1e-3f))
        assert(perlinNoise(Vec3f(7.875f, 2.0625f, 13.625f), Vec3f(4.0f, 3.0f, 5.0f)).isCloseTo(0.0748565868f, tolerance = 1e-3f))
    }

    @Test
    fun `should calculate two-dimensional noise between -1 and 1 with both signs`() {
        // given
        var min = 0.0f
        var max = 0.0f

        // when
        for (i in 0 until 1000) {
            val p = Vec3f(i * 0.37f - 150.0f, i * 0.73f - 300.0f, i * 0.19f - 90.0f).xy
            val noise = perlinNoise(p)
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
            val noise = perlinNoise(p)
            min = minOf(min, noise)
            max = maxOf(max, noise)
        }

        // then
        assert(min > -1.05f && min < -0.5f)
        assert(max < 1.05f && max > 0.5f)
    }

    @Test
    fun `should be zero at whole numbers`() {
        // then
        assert(perlinNoise(Vec2f(3.0f, -5.0f)) == 0.0f)
        assert(perlinNoise(Vec3f(3.0f, -5.0f, 7.0f)) == 0.0f)
    }

    @Test
    fun `should repeat after the period`() {
        // given
        val p = Vec3f(0.25f, 2.5f, 4.75f)
        val period = Vec3f(4.0f, 3.0f, 5.0f)

        // then
        assert(perlinNoise(p.xy + period.xy, period.xy) == perlinNoise(p.xy, period.xy))
        assert(perlinNoise(p + period, period) == perlinNoise(p, period))
        assert(perlinNoise(p - period, period) == perlinNoise(p, period))
    }

}
