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
class PerlinNoiseTest {

    @Test
    fun `should calculate two-dimensional noise as the original does`() {
        // then
        assert(perlinNoise(Vec2(-0.5, 5.875)).isCloseTo(-0.199391112, tolerance = 1e-3))
        assert(perlinNoise(Vec2(-3.25, -9.75)).isCloseTo(0.0989773795, tolerance = 1e-3))
        assert(perlinNoise(Vec2(-9.75, 7.125)).isCloseTo(-0.256251633, tolerance = 1e-3))
        assert(perlinNoise(Vec2(0.375, 301.25)).isCloseTo(-0.420861989, tolerance = 1e-3))
        assert(perlinNoise(Vec2(12.625, -3.25)).isCloseTo(0.493255824, tolerance = 1e-3))
        assert(perlinNoise(Vec2(301.25, 0.375)).isCloseTo(0.157574981, tolerance = 1e-3))
        assert(perlinNoise(Vec2(5.875, 2.0625)).isCloseTo(-0.142114893, tolerance = 1e-3))
        assert(perlinNoise(Vec2(7.125, 12.625)).isCloseTo(-0.395839304, tolerance = 1e-3))
    }

    @Test
    fun `should calculate three-dimensional noise as the original does`() {
        // then
        assert(perlinNoise(Vec3(-2.25, -9.75, -3.25)).isCloseTo(-0.226048723, tolerance = 1e-3))
        assert(perlinNoise(Vec3(-3.25, -9.75, -3.25)).isCloseTo(0.338758796, tolerance = 1e-3))
        assert(perlinNoise(Vec3(-9.75, 7.125, 0.375)).isCloseTo(-0.359767556, tolerance = 1e-3))
        assert(perlinNoise(Vec3(1.375, 301.25, 5.875)).isCloseTo(0.283655524, tolerance = 1e-3))
        assert(perlinNoise(Vec3(13.625, -3.25, -9.75)).isCloseTo(-0.402505904, tolerance = 1e-3))
        assert(perlinNoise(Vec3(301.25, 0.375, 7.125)).isCloseTo(0.0511955582, tolerance = 1e-3))
        assert(perlinNoise(Vec3(302.25, 0.375, 7.125)).isCloseTo(-0.456130236, tolerance = 1e-3))
        assert(perlinNoise(Vec3(5.875, 2.0625, 12.625)).isCloseTo(0.262295723, tolerance = 1e-3))
    }

    @Test
    fun `should calculate two-dimensional periodic noise as the original does`() {
        // then
        assert(perlinNoise(Vec2(-0.5, 5.875), Vec2(4.0, 3.0)).isCloseTo(0.146596834, tolerance = 1e-3))
        assert(perlinNoise(Vec2(-3.25, -9.75), Vec2(4.0, 3.0)).isCloseTo(0.138123825, tolerance = 1e-3))
        assert(perlinNoise(Vec2(-9.75, 7.125), Vec2(4.0, 3.0)).isCloseTo(0.342962325, tolerance = 1e-3))
        assert(perlinNoise(Vec2(0.375, 301.25), Vec2(4.0, 3.0)).isCloseTo(0.143034682, tolerance = 1e-3))
        assert(perlinNoise(Vec2(12.625, -3.25), Vec2(4.0, 3.0)).isCloseTo(-0.393642157, tolerance = 1e-3))
        assert(perlinNoise(Vec2(301.25, 0.375), Vec2(4.0, 3.0)).isCloseTo(0.549547672, tolerance = 1e-3))
        assert(perlinNoise(Vec2(5.875, 2.0625), Vec2(4.0, 3.0)).isCloseTo(0.151099429, tolerance = 1e-3))
        assert(perlinNoise(Vec2(7.125, 12.625), Vec2(4.0, 3.0)).isCloseTo(-0.511845946, tolerance = 1e-3))
    }

    @Test
    fun `should calculate three-dimensional periodic noise as the original does`() {
        // then
        assert(perlinNoise(Vec3(-15.375, -0.5, -16.375), Vec3(4.0, 3.0, 5.0)).isCloseTo(0.316345781, tolerance = 1e-3))
        assert(perlinNoise(Vec3(-3.25, -9.75, -3.25), Vec3(4.0, 3.0, 5.0)).isCloseTo(-0.213493645, tolerance = 1e-3))
        assert(perlinNoise(Vec3(-8.75, 7.125, 0.375), Vec3(4.0, 3.0, 5.0)).isCloseTo(0.163759485, tolerance = 1e-3))
        assert(perlinNoise(Vec3(-9.75, 7.125, 0.375), Vec3(4.0, 3.0, 5.0)).isCloseTo(-0.412088364, tolerance = 1e-3))
        assert(perlinNoise(Vec3(0.5, 5.875, 301.25), Vec3(4.0, 3.0, 5.0)).isCloseTo(-0.0618906133, tolerance = 1e-3))
        assert(perlinNoise(Vec3(2.0625, -18.375, 0.5), Vec3(4.0, 3.0, 5.0)).isCloseTo(0.262392968, tolerance = 1e-3))
        assert(perlinNoise(Vec3(7.125, 11.625, 3.0625), Vec3(4.0, 3.0, 5.0)).isCloseTo(0.44934532, tolerance = 1e-3))
        assert(perlinNoise(Vec3(7.875, 2.0625, 13.625), Vec3(4.0, 3.0, 5.0)).isCloseTo(0.0748565868, tolerance = 1e-3))
    }

    @Test
    fun `should calculate two-dimensional noise between -1 and 1 with both signs`() {
        // given
        var min = 0.0
        var max = 0.0

        // when
        for (i in 0 until 1000) {
            val p = Vec3(i * 0.37 - 150.0, i * 0.73 - 300.0, i * 0.19 - 90.0).xy
            val noise = perlinNoise(p)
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
            val noise = perlinNoise(p)
            min = minOf(min, noise)
            max = maxOf(max, noise)
        }

        // then
        assert(min > -1.05 && min < -0.5)
        assert(max < 1.05 && max > 0.5)
    }

    @Test
    fun `should be zero at whole numbers`() {
        // then
        assert(perlinNoise(Vec2(3.0, -5.0)) == 0.0)
        assert(perlinNoise(Vec3(3.0, -5.0, 7.0)) == 0.0)
    }

    @Test
    fun `should repeat after the period`() {
        // given
        val p = Vec3(0.25, 2.5, 4.75)
        val period = Vec3(4.0, 3.0, 5.0)

        // then
        assert(perlinNoise(p.xy + period.xy, period.xy) == perlinNoise(p.xy, period.xy))
        assert(perlinNoise(p + period, period) == perlinNoise(p, period))
        assert(perlinNoise(p - period, period) == perlinNoise(p, period))
    }

}
