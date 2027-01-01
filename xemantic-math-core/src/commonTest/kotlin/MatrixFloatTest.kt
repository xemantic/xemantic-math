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
import com.xemantic.math.test.isCloseTo
import kotlin.test.Test
import kotlin.test.assertFailsWith

class MatrixFloatTest {

    private val m2 = Mat2f(
        1f, 2f,
        3f, 4f
    )

    private val m3 = Mat3f(
        1f, 2f, 3f,
        4f, 5f, 6f,
        7f, 8f, 10f
    )

    private val m4 = Mat4f(
        1f, 2f, 3f, 4f,
        5f, 6f, 7f, 8f,
        9f, 10f, 11f, 12f,
        13f, 14f, 15f, 16f
    )

    private val translation = Mat4f(
        Vec4f(1f, 0f, 0f, 0f),
        Vec4f(0f, 1f, 0f, 0f),
        Vec4f(0f, 0f, 1f, 0f),
        Vec4f(10f, 20f, 30f, 1f)
    )

    @Test
    fun `should take scalars in column-major order`() {
        // then
        assert(m3 == Mat3f(Vec3f(1f, 2f, 3f), Vec3f(4f, 5f, 6f), Vec3f(7f, 8f, 10f)))
        assert(m3[1] == Vec3f(4f, 5f, 6f))
        assert(m3[1][2] == 6f)
        assert(m4[3] == Vec4f(13f, 14f, 15f, 16f))
        assert(m4[3][0] == 13f)
    }

    @Test
    fun `should reject column index out of bounds`() {
        // then
        assertFailsWith<IndexOutOfBoundsException> { m3[3] }
        assertFailsWith<IndexOutOfBoundsException> { m4[4] }
    }

    @Test
    fun `should create diagonal matrix from a single scalar`() {
        // then
        assert(Mat3f(2f) == Mat3f(2f, 0f, 0f, 0f, 2f, 0f, 0f, 0f, 2f))
        assert(Mat4f(1f) * Vec4f(1f, 2f, 3f, 4f) == Vec4f(1f, 2f, 3f, 4f))
    }

    @Test
    fun `should convert between matrix sizes`() {
        // then
        assert(Mat3f(m4) == Mat3f(1f, 2f, 3f, 5f, 6f, 7f, 9f, 10f, 11f))
        assert(
            Mat4f(m3) == Mat4f(
                1f, 2f, 3f, 0f,
                4f, 5f, 6f, 0f,
                7f, 8f, 10f, 0f,
                0f, 0f, 0f, 1f
            )
        )
    }

    @Test
    fun `should multiply matrix by column vector`() {
        // then
        assert(m3 * Vec3f(1f, 2f, 3f) == Vec3f(30f, 36f, 45f))
        assert(translation * Vec4f(1f, 2f, 3f, 1f) == Vec4f(11f, 22f, 33f, 1f))
        assert(translation * Vec4f(1f, 2f, 3f, 0f) == Vec4f(1f, 2f, 3f, 0f))
    }

    @Test
    fun `should multiply row vector by matrix`() {
        // then
        assert(Vec3f(1f, 2f, 3f) * m3 == Vec3f(14f, 32f, 53f))
        assert(Vec4f(1f, 2f, 3f, 4f) * m4 == Vec4f(30f, 70f, 110f, 150f))
    }

    @Test
    fun `should multiply matrices so that the right one applies first`() {
        // given
        val scale = Mat4f(
            2f, 0f, 0f, 0f,
            0f, 2f, 0f, 0f,
            0f, 0f, 2f, 0f,
            0f, 0f, 0f, 1f
        )
        val shear = Mat3f(1f, 0f, 0f, 1f, 1f, 0f, 0f, 0f, 1f)
        val v = Vec3f(1f, 2f, 3f)

        // then
        assert(translation * scale * Vec4f(v, 1f) == Vec4f(12f, 24f, 36f, 1f))
        assert(scale * translation * Vec4f(v, 1f) == Vec4f(22f, 44f, 66f, 1f))
        assert((m3 * shear) * v == m3 * (shear * v))
        assert(m3 * shear != shear * m3)
    }

    @Test
    fun `should apply arithmetic operators component-wise`() {
        // given
        val one3 = Mat3f(Vec3f(1f), Vec3f(1f), Vec3f(1f))
        val one4 = Mat4f(Vec4f(1f), Vec4f(1f), Vec4f(1f), Vec4f(1f))

        // then
        assert(m3 + one3 == Mat3f(2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f, 11f))
        assert(m3 + one3 - one3 == m3)
        assert(m3 * 2f == m3 + m3)
        assert(2f * m3 == m3 + m3)
        assert(m3 * 2f / 2f == m3)
        assert(-m3 == m3 * -1f)
        assert((m4 + one4)[3] == Vec4f(14f, 15f, 16f, 17f))
        assert(m4 + one4 - one4 == m4)
        assert(m4 * 2f == m4 + m4)
        assert(2f * m4 == m4 + m4)
        assert(m4 * 2f / 2f == m4)
        assert(-m4 == m4 * -1f)
    }

    @Test
    fun `should apply a scalar and division to every component`() {
        // given
        val one3 = Mat3f(Vec3f(1f), Vec3f(1f), Vec3f(1f))
        val one4 = Mat4f(Vec4f(1f), Vec4f(1f), Vec4f(1f), Vec4f(1f))

        // then
        assert(m3 + 1f == m3 + one3)
        assert(1f + m3 == m3 + one3)
        assert(m3 - 1f == m3 - one3)
        assert(1f - m3 == one3 - m3)
        assert(2f / (one3 * 4f) == one3 * 0.5f)
        assert(m3 / m3 == one3)
        assert((m3 * 2f) / (one3 * 2f) == m3)
        assert(m4 + 1f == m4 + one4)
        assert(1f + m4 == m4 + one4)
        assert(m4 - 1f == m4 - one4)
        assert(1f - m4 == one4 - m4)
        assert(2f / (one4 * 4f) == one4 * 0.5f)
        assert(m4 / m4 == one4)
        assert((m4 * 2f) / (one4 * 2f) == m4)
    }

    @Test
    fun `should have equal hash codes when equal`() {
        // then
        assert(Mat3f(1f).hashCode() == Mat3f(1f).hashCode())
        assert(Mat4f(1f).hashCode() == Mat4f(1f).hashCode())
    }

    @Test
    fun `should multiply matrices component-wise with matrixCompMult`() {
        // then
        assert(
            matrixCompMult(m3, m3) == Mat3f(1f, 4f, 9f, 16f, 25f, 36f, 49f, 64f, 100f)
        )
        assert(matrixCompMult(m4, Mat4f(1f))[2] == Vec4f(0f, 0f, 11f, 0f))
    }

    @Test
    fun `should transpose matrix`() {
        // then
        assert(transpose(m3) == Mat3f(1f, 4f, 7f, 2f, 5f, 8f, 3f, 6f, 10f))
        assert(transpose(m4)[0] == Vec4f(1f, 5f, 9f, 13f))
        assert(transpose(transpose(m4)) == m4)
    }

    @Test
    fun `should calculate determinant`() {
        // given
        val swapped = Mat4f(translation[1], translation[0], translation[2], translation[3])

        // then
        assert(determinant(m3) == -3f)
        assert(determinant(m4) == 0f)
        assert(determinant(Mat4f(2f)) == 16f)
        assert(determinant(swapped) == -1f)
        assert(determinant(Mat4f(m3)) == -3f)
    }

    @Test
    fun `should invert matrix`() {
        // given
        val dense = Mat4f(
            4f, 1f, 2f, 1f,
            1f, 5f, 1f, 3f,
            2f, 0f, 6f, 1f,
            1f, 2f, 3f, 7f
        )

        // then
        assert(inverse(translation) * Vec4f(11f, 22f, 33f, 1f) == Vec4f(1f, 2f, 3f, 1f))
        assert(m3 * inverse(m3) isCloseTo Mat3f(1f))
        assert(dense * inverse(dense) isCloseTo Mat4f(1f))
        assert(inverse(dense) * dense isCloseTo Mat4f(1f))
    }

    @Test
    fun `should access columns and components of a 2x2 matrix`() {
        // then
        assert(m2 == Mat2f(Vec2f(1f, 2f), Vec2f(3f, 4f)))
        assert(m2[1] == Vec2f(3f, 4f))
        assert(m2[1][0] == 3f)
        assertFailsWith<IndexOutOfBoundsException> { m2[2] }
    }

    @Test
    fun `should multiply a 2x2 matrix by vectors and matrices`() {
        // given
        val quarterTurn = Mat2f(0f, 1f, -1f, 0f)
        val shear = Mat2f(1f, 0f, 1f, 1f)
        val v = Vec2f(1f, 2f)

        // then
        assert(m2 * v == Vec2f(7f, 10f))
        assert(v * m2 == Vec2f(5f, 11f))
        assert(quarterTurn * Vec2f(1f, 0f) == Vec2f(0f, 1f))
        assert(quarterTurn * quarterTurn == Mat2f(-1f))
        assert(m2 * shear == Mat2f(1f, 2f, 4f, 6f))
        assert((m2 * shear) * v == m2 * (shear * v))
        assert(m2 * shear != shear * m2)
    }

    @Test
    fun `should apply arithmetic operators to every component of a 2x2 matrix`() {
        // given
        val one = Mat2f(Vec2f(1f), Vec2f(1f))

        // then
        assert(m2 + one == Mat2f(2f, 3f, 4f, 5f))
        assert(m2 + one - one == m2)
        assert(m2 * 2f == m2 + m2)
        assert(2f * m2 == m2 + m2)
        assert(m2 * 2f / 2f == m2)
        assert(-m2 == m2 * -1f)
        assert(m2 + 1f == m2 + one)
        assert(1f + m2 == m2 + one)
        assert(m2 - 1f == m2 - one)
        assert(1f - m2 == one - m2)
        assert(2f / (one * 4f) == one * 0.5f)
        assert(m2 / m2 == one)
        assert(Mat2f(1f).hashCode() == Mat2f(1f).hashCode())
    }

    @Test
    fun `should calculate matrix functions of a 2x2 matrix`() {
        // then
        assert(matrixCompMult(m2, m2) == Mat2f(1f, 4f, 9f, 16f))
        assert(transpose(m2) == Mat2f(1f, 3f, 2f, 4f))
        assert(determinant(m2) == -2f)
        assert(inverse(m2) == Mat2f(-2f, 1f, 1.5f, -0.5f))
        assert(m2 * inverse(m2) isCloseTo Mat2f(1f))
    }

}
