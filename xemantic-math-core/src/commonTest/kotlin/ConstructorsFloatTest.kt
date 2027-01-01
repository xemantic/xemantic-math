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

package com.xemantic.math

import com.xemantic.kotlin.test.assert
import kotlin.test.Test

class ConstructorsFloatTest {

    @Test
    fun `should fill all components from a single scalar`() {
        // then
        assert(Vec2f(5f) == Vec2f(5f, 5f))
        assert(Vec3f(5f) == Vec3f(5f, 5f, 5f))
        assert(Vec4f(5f) == Vec4f(5f, 5f, 5f, 5f))
    }

    @Test
    fun `should compose vectors from smaller ones`() {
        // given
        val xy = Vec2f(1f, 2f)
        val yz = Vec2f(2f, 3f)
        val zw = Vec2f(3f, 4f)
        val expected3 = Vec3f(1f, 2f, 3f)
        val expected4 = Vec4f(1f, 2f, 3f, 4f)

        // then
        assert(Vec3f(xy, 3f) == expected3)
        assert(Vec3f(1f, yz) == expected3)
        assert(Vec4f(expected3, 4f) == expected4)
        assert(Vec4f(1f, Vec3f(2f, 3f, 4f)) == expected4)
        assert(Vec4f(xy, zw) == expected4)
        assert(Vec4f(xy, 3f, 4f) == expected4)
        assert(Vec4f(1f, yz, 4f) == expected4)
        assert(Vec4f(1f, 2f, zw) == expected4)
    }

    @Test
    fun `should take the first components of a bigger vector`() {
        // given
        val v3 = Vec3f(1f, 2f, 3f)
        val v4 = Vec4f(1f, 2f, 3f, 4f)

        // then
        assert(Vec2f(v3) == Vec2f(1f, 2f))
        assert(Vec2f(v4) == Vec2f(1f, 2f))
        assert(Vec3f(v4) == v3)
    }

    @Test
    fun `should create 2x2 matrices`() {
        // given
        val expected = Mat2f(Vec2f(1f, 2f), Vec2f(3f, 4f))
        val m3 = Mat3f(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f)

        // then
        assert(Mat2f(1f, 2f, 3f, 4f) == expected)
        assert(Mat2f(2f) == Mat2f(Vec2f(2f, 0f), Vec2f(0f, 2f)))
        assert(Mat2f(m3) == Mat2f(1f, 2f, 4f, 5f))
        assert(Mat2f(Mat4f(m3)) == Mat2f(1f, 2f, 4f, 5f))
        assert(Mat3f(expected) == Mat3f(1f, 2f, 0f, 3f, 4f, 0f, 0f, 0f, 1f))
        assert(
            Mat4f(expected) == Mat4f(
                1f, 2f, 0f, 0f,
                3f, 4f, 0f, 0f,
                0f, 0f, 1f, 0f,
                0f, 0f, 0f, 1f
            )
        )
    }

    @Test
    fun `should create 3x3 matrices`() {
        // given
        val expected = Mat3f(Vec3f(1f, 2f, 3f), Vec3f(4f, 5f, 6f), Vec3f(7f, 8f, 9f))

        // then
        assert(Mat3f(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f) == expected)
        assert(Mat3f(2f) == Mat3f(Vec3f(2f, 0f, 0f), Vec3f(0f, 2f, 0f), Vec3f(0f, 0f, 2f)))
        assert(Mat3f(Mat4f(expected)) == expected)
    }

    @Test
    fun `should create 4x4 matrices`() {
        // given
        val expected = Mat4f(
            Vec4f(1f, 2f, 3f, 4f), Vec4f(5f, 6f, 7f, 8f), Vec4f(9f, 10f, 11f, 12f), Vec4f(13f, 14f, 15f, 16f)
        )

        // then
        assert(
            Mat4f(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f, 10f, 11f, 12f, 13f, 14f, 15f, 16f) == expected
        )
        assert(
            Mat4f(2f) == Mat4f(
                Vec4f(2f, 0f, 0f, 0f), Vec4f(0f, 2f, 0f, 0f), Vec4f(0f, 0f, 2f, 0f), Vec4f(0f, 0f, 0f, 2f)
            )
        )
        assert(
            Mat4f(Mat3f(expected)) == Mat4f(
                Vec4f(1f, 2f, 3f, 0f), Vec4f(5f, 6f, 7f, 0f), Vec4f(9f, 10f, 11f, 0f), Vec4f(0f, 0f, 0f, 1f)
            )
        )
    }

}
