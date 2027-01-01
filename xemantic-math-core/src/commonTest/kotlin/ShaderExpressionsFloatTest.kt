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
class ShaderExpressionsFloatTest {

    @Test
    fun `should calculate Blinn-Phong lighting`() {
        // given
        fun blinnPhong(
            baseColor: Vec3f,
            normal: Vec3f,
            toLight: Vec3f,
            toEye: Vec3f,
            shininess: Float
        ): Vec3f {
            val n = normalize(normal)
            val l = normalize(toLight)
            val h = normalize(l + normalize(toEye))
            val diffuse = max(dot(n, l), 0f)
            val specular = pow(max(dot(n, h), 0f), shininess)
            return baseColor * diffuse + specular
        }
        val copper = Vec3f(0.75f, 0.5f, 0.25f)
        val up = Vec3f(0f, 2f, 0f)

        // when
        val mirrored = blinnPhong(copper, up, Vec3f(3f, 4f, 0f), Vec3f(-3f, 4f, 0f), 32f)
        val grazing = blinnPhong(copper, up, Vec3f(1f, 0f, 0f), Vec3f(0f, 1f, 0f), 2f)

        // then
        assert(mirrored isCloseTo copper * 0.8f + 1f)
        assert(grazing isCloseTo Vec3f(0.5f))
    }

    @Test
    fun `should displace a wave using scalar functions of the Kotlin stdlib`() {
        // given
        fun wave(uv: Vec2f, time: Float): Float =
            sin(uv.x * 2f * PI.toFloat() + time) * sqrt(abs(uv.y)) * max(cos(time), 0f)

        // then
        assert(wave(Vec2f(0.25f, -4f), 0f) isCloseTo 2f)
        assert(wave(Vec2f(0.25f, 4f), PI.toFloat()) isCloseTo 0f)
    }

    @Test
    fun `should calculate Schlick fresnel`() {
        // given
        val f0 = Vec3f(0.5f)

        // when
        val fresnel = f0 + (1f - f0) * pow(1f - 0.5f, 5f)

        // then
        assert(fresnel == Vec3f(0.515625f))
    }

    @Test
    fun `should pre-multiply alpha`() {
        // given
        val color = Vec4f(1f, 0.5f, 0f, 0.5f)

        // when
        val premultiplied = Vec4f(color.rgb * color.a, color.a)

        // then
        assert(premultiplied == Vec4f(0.5f, 0.25f, 0f, 0.5f))
    }

    @Test
    fun `should evaluate signed distance to a box`() {
        // given
        fun box(p: Vec3f, b: Vec3f): Float {
            val q = abs(p) - b
            return length(max(q, 0f)) + min(max(q.x, max(q.y, q.z)), 0f)
        }

        // then
        assert(box(Vec3f(4f, 5f, 0f), Vec3f(1f)) == 5f)
        assert(box(Vec3f(0f), Vec3f(1f)) == -1f)
    }

    @Test
    fun `should evaluate cosine palette`() {
        // given
        fun palette(t: Float): Vec3f =
            Vec3f(0.5f) + 0.5f * cos(2f * PI.toFloat() * (t + Vec3f(0f, 0.25f, 0.5f)))

        // then
        assert(palette(0f) isCloseTo Vec3f(1f, 0.5f, 0f))
    }

    @Test
    fun `should center uv coordinates`() {
        // given
        val fragCoord = Vec2f(200f, 50f)
        val resolution = Vec4f(200f, 100f, 1f / 200f, 1f / 100f)

        // when
        val uv = (2f * fragCoord - resolution.xy) / resolution.y

        // then
        assert(uv == Vec2f(2f, 0f))
    }

}
