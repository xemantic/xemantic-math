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

package com.xemantic.math.usage

import com.xemantic.kotlin.test.assert
import com.xemantic.math.*
import com.xemantic.math.test.isCloseTo
import kotlin.math.*
import kotlin.test.Test

/**
 * Expressions as they appear in real shaders, combining the vocabulary.
 *
 * It lives in a separate package on purpose, to resolve names the way the code using the library
 * does, with both `com.xemantic.math` and `kotlin.math` imported.
 */
class ShaderExpressionsTest {

    @Test
    fun `should calculate Blinn-Phong lighting`() {
        // given
        fun blinnPhong(
            baseColor: Vec3,
            normal: Vec3,
            toLight: Vec3,
            toEye: Vec3,
            shininess: Double
        ): Vec3 {
            val n = normalize(normal)
            val l = normalize(toLight)
            val h = normalize(l + normalize(toEye))
            val diffuse = max(dot(n, l), 0.0)
            val specular = pow(max(dot(n, h), 0.0), shininess)
            return baseColor * diffuse + specular
        }
        val copper = Vec3(0.75, 0.5, 0.25)
        val up = Vec3(0.0, 2.0, 0.0)

        // when
        val mirrored = blinnPhong(copper, up, Vec3(3.0, 4.0, 0.0), Vec3(-3.0, 4.0, 0.0), 32.0)
        val grazing = blinnPhong(copper, up, Vec3(1.0, 0.0, 0.0), Vec3(0.0, 1.0, 0.0), 2.0)

        // then
        assert(mirrored isCloseTo copper * 0.8 + 1.0)
        assert(grazing isCloseTo Vec3(0.5))
    }

    @Test
    fun `should displace a wave using scalar functions of the Kotlin stdlib`() {
        // given
        fun wave(uv: Vec2, time: Double): Double =
            sin(uv.x * 2.0 * PI + time) * sqrt(abs(uv.y)) * max(cos(time), 0.0)

        // then
        assert(wave(Vec2(0.25, -4.0), 0.0) isCloseTo 2.0)
        assert(wave(Vec2(0.25, 4.0), PI) isCloseTo 0.0)
    }

    @Test
    fun `should calculate Schlick fresnel`() {
        // given
        val f0 = Vec3(0.5)

        // when
        val fresnel = f0 + (1.0 - f0) * pow(1.0 - 0.5, 5.0)

        // then
        assert(fresnel == Vec3(0.515625))
    }

    @Test
    fun `should pre-multiply alpha`() {
        // given
        val color = Vec4(1.0, 0.5, 0.0, 0.5)

        // when
        val premultiplied = Vec4(color.rgb * color.a, color.a)

        // then
        assert(premultiplied == Vec4(0.5, 0.25, 0.0, 0.5))
    }

    @Test
    fun `should evaluate signed distance to a box`() {
        // given
        fun box(p: Vec3, b: Vec3): Double {
            val q = abs(p) - b
            return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0)
        }

        // then
        assert(box(Vec3(4.0, 5.0, 0.0), Vec3(1.0)) == 5.0)
        assert(box(Vec3(0.0), Vec3(1.0)) == -1.0)
    }

    @Test
    fun `should evaluate cosine palette`() {
        // given
        fun palette(t: Double): Vec3 =
            Vec3(0.5) + 0.5 * cos(2.0 * PI * (t + Vec3(0.0, 0.25, 0.5)))

        // then
        assert(palette(0.0) isCloseTo Vec3(1.0, 0.5, 0.0))
    }

    @Test
    fun `should center uv coordinates`() {
        // given
        val fragCoord = Vec2(200.0, 50.0)
        val resolution = Vec4(200.0, 100.0, 1.0 / 200.0, 1.0 / 100.0)

        // when
        val uv = (2.0 * fragCoord - resolution.xy) / resolution.y

        // then
        assert(uv == Vec2(2.0, 0.0))
    }

}
