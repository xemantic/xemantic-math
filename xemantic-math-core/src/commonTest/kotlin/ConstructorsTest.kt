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

class ConstructorsTest {

    @Test
    fun `should fill all components from a single scalar`() {
        // then
        assert(Vec2(5.0) == Vec2(5.0, 5.0))
        assert(Vec3(5.0) == Vec3(5.0, 5.0, 5.0))
        assert(Vec4(5.0) == Vec4(5.0, 5.0, 5.0, 5.0))
    }

    @Test
    fun `should compose vectors from smaller ones`() {
        // given
        val xy = Vec2(1.0, 2.0)
        val yz = Vec2(2.0, 3.0)
        val zw = Vec2(3.0, 4.0)
        val expected3 = Vec3(1.0, 2.0, 3.0)
        val expected4 = Vec4(1.0, 2.0, 3.0, 4.0)

        // then
        assert(Vec3(xy, 3.0) == expected3)
        assert(Vec3(1.0, yz) == expected3)
        assert(Vec4(expected3, 4.0) == expected4)
        assert(Vec4(1.0, Vec3(2.0, 3.0, 4.0)) == expected4)
        assert(Vec4(xy, zw) == expected4)
        assert(Vec4(xy, 3.0, 4.0) == expected4)
        assert(Vec4(1.0, yz, 4.0) == expected4)
        assert(Vec4(1.0, 2.0, zw) == expected4)
    }

    @Test
    fun `should take the first components of a bigger vector`() {
        // given
        val v3 = Vec3(1.0, 2.0, 3.0)
        val v4 = Vec4(1.0, 2.0, 3.0, 4.0)

        // then
        assert(Vec2(v3) == Vec2(1.0, 2.0))
        assert(Vec2(v4) == Vec2(1.0, 2.0))
        assert(Vec3(v4) == v3)
    }

    @Test
    fun `should create 2x2 matrices`() {
        // given
        val expected = Mat2(Vec2(1.0, 2.0), Vec2(3.0, 4.0))
        val m3 = Mat3(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)

        // then
        assert(Mat2(1.0, 2.0, 3.0, 4.0) == expected)
        assert(Mat2(2.0) == Mat2(Vec2(2.0, 0.0), Vec2(0.0, 2.0)))
        assert(Mat2(m3) == Mat2(1.0, 2.0, 4.0, 5.0))
        assert(Mat2(Mat4(m3)) == Mat2(1.0, 2.0, 4.0, 5.0))
        assert(Mat3(expected) == Mat3(1.0, 2.0, 0.0, 3.0, 4.0, 0.0, 0.0, 0.0, 1.0))
        assert(
            Mat4(expected) == Mat4(
                1.0, 2.0, 0.0, 0.0,
                3.0, 4.0, 0.0, 0.0,
                0.0, 0.0, 1.0, 0.0,
                0.0, 0.0, 0.0, 1.0
            )
        )
    }

    @Test
    fun `should create 3x3 matrices`() {
        // given
        val expected = Mat3(Vec3(1.0, 2.0, 3.0), Vec3(4.0, 5.0, 6.0), Vec3(7.0, 8.0, 9.0))

        // then
        assert(Mat3(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0) == expected)
        assert(Mat3(2.0) == Mat3(Vec3(2.0, 0.0, 0.0), Vec3(0.0, 2.0, 0.0), Vec3(0.0, 0.0, 2.0)))
        assert(Mat3(Mat4(expected)) == expected)
    }

    @Test
    fun `should create 4x4 matrices`() {
        // given
        val expected = Mat4(
            Vec4(1.0, 2.0, 3.0, 4.0), Vec4(5.0, 6.0, 7.0, 8.0), Vec4(9.0, 10.0, 11.0, 12.0), Vec4(13.0, 14.0, 15.0, 16.0)
        )

        // then
        assert(
            Mat4(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 12.0, 13.0, 14.0, 15.0, 16.0) == expected
        )
        assert(
            Mat4(2.0) == Mat4(
                Vec4(2.0, 0.0, 0.0, 0.0), Vec4(0.0, 2.0, 0.0, 0.0), Vec4(0.0, 0.0, 2.0, 0.0), Vec4(0.0, 0.0, 0.0, 2.0)
            )
        )
        assert(
            Mat4(Mat3(expected)) == Mat4(
                Vec4(1.0, 2.0, 3.0, 0.0), Vec4(5.0, 6.0, 7.0, 0.0), Vec4(9.0, 10.0, 11.0, 0.0), Vec4(0.0, 0.0, 0.0, 1.0)
            )
        )
    }

}
