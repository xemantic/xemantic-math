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

class MatrixTest {

    private val m2 = Mat2(
        1.0, 2.0,
        3.0, 4.0
    )

    private val m3 = Mat3(
        1.0, 2.0, 3.0,
        4.0, 5.0, 6.0,
        7.0, 8.0, 10.0
    )

    private val m4 = Mat4(
        1.0, 2.0, 3.0, 4.0,
        5.0, 6.0, 7.0, 8.0,
        9.0, 10.0, 11.0, 12.0,
        13.0, 14.0, 15.0, 16.0
    )

    private val translation = Mat4(
        Vec4(1.0, 0.0, 0.0, 0.0),
        Vec4(0.0, 1.0, 0.0, 0.0),
        Vec4(0.0, 0.0, 1.0, 0.0),
        Vec4(10.0, 20.0, 30.0, 1.0)
    )

    @Test
    fun `should take scalars in column-major order`() {
        // then
        assert(m3 == Mat3(Vec3(1.0, 2.0, 3.0), Vec3(4.0, 5.0, 6.0), Vec3(7.0, 8.0, 10.0)))
        assert(m3[1] == Vec3(4.0, 5.0, 6.0))
        assert(m3[1][2] == 6.0)
        assert(m4[3] == Vec4(13.0, 14.0, 15.0, 16.0))
        assert(m4[3][0] == 13.0)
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
        assert(Mat3(2.0) == Mat3(2.0, 0.0, 0.0, 0.0, 2.0, 0.0, 0.0, 0.0, 2.0))
        assert(Mat4(1.0) * Vec4(1.0, 2.0, 3.0, 4.0) == Vec4(1.0, 2.0, 3.0, 4.0))
    }

    @Test
    fun `should convert between matrix sizes`() {
        // then
        assert(Mat3(m4) == Mat3(1.0, 2.0, 3.0, 5.0, 6.0, 7.0, 9.0, 10.0, 11.0))
        assert(
            Mat4(m3) == Mat4(
                1.0, 2.0, 3.0, 0.0,
                4.0, 5.0, 6.0, 0.0,
                7.0, 8.0, 10.0, 0.0,
                0.0, 0.0, 0.0, 1.0
            )
        )
    }

    @Test
    fun `should multiply matrix by column vector`() {
        // then
        assert(m3 * Vec3(1.0, 2.0, 3.0) == Vec3(30.0, 36.0, 45.0))
        assert(translation * Vec4(1.0, 2.0, 3.0, 1.0) == Vec4(11.0, 22.0, 33.0, 1.0))
        assert(translation * Vec4(1.0, 2.0, 3.0, 0.0) == Vec4(1.0, 2.0, 3.0, 0.0))
    }

    @Test
    fun `should multiply row vector by matrix`() {
        // then
        assert(Vec3(1.0, 2.0, 3.0) * m3 == Vec3(14.0, 32.0, 53.0))
        assert(Vec4(1.0, 2.0, 3.0, 4.0) * m4 == Vec4(30.0, 70.0, 110.0, 150.0))
    }

    @Test
    fun `should multiply matrices so that the right one applies first`() {
        // given
        val scale = Mat4(
            2.0, 0.0, 0.0, 0.0,
            0.0, 2.0, 0.0, 0.0,
            0.0, 0.0, 2.0, 0.0,
            0.0, 0.0, 0.0, 1.0
        )
        val shear = Mat3(1.0, 0.0, 0.0, 1.0, 1.0, 0.0, 0.0, 0.0, 1.0)
        val v = Vec3(1.0, 2.0, 3.0)

        // then
        assert(translation * scale * Vec4(v, 1.0) == Vec4(12.0, 24.0, 36.0, 1.0))
        assert(scale * translation * Vec4(v, 1.0) == Vec4(22.0, 44.0, 66.0, 1.0))
        assert((m3 * shear) * v == m3 * (shear * v))
        assert(m3 * shear != shear * m3)
    }

    @Test
    fun `should apply arithmetic operators component-wise`() {
        // given
        val one3 = Mat3(Vec3(1.0), Vec3(1.0), Vec3(1.0))
        val one4 = Mat4(Vec4(1.0), Vec4(1.0), Vec4(1.0), Vec4(1.0))

        // then
        assert(m3 + one3 == Mat3(2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 11.0))
        assert(m3 + one3 - one3 == m3)
        assert(m3 * 2.0 == m3 + m3)
        assert(2.0 * m3 == m3 + m3)
        assert(m3 * 2.0 / 2.0 == m3)
        assert(-m3 == m3 * -1.0)
        assert((m4 + one4)[3] == Vec4(14.0, 15.0, 16.0, 17.0))
        assert(m4 + one4 - one4 == m4)
        assert(m4 * 2.0 == m4 + m4)
        assert(2.0 * m4 == m4 + m4)
        assert(m4 * 2.0 / 2.0 == m4)
        assert(-m4 == m4 * -1.0)
    }

    @Test
    fun `should apply a scalar and division to every component`() {
        // given
        val one3 = Mat3(Vec3(1.0), Vec3(1.0), Vec3(1.0))
        val one4 = Mat4(Vec4(1.0), Vec4(1.0), Vec4(1.0), Vec4(1.0))

        // then
        assert(m3 + 1.0 == m3 + one3)
        assert(1.0 + m3 == m3 + one3)
        assert(m3 - 1.0 == m3 - one3)
        assert(1.0 - m3 == one3 - m3)
        assert(2.0 / (one3 * 4.0) == one3 * 0.5)
        assert(m3 / m3 == one3)
        assert((m3 * 2.0) / (one3 * 2.0) == m3)
        assert(m4 + 1.0 == m4 + one4)
        assert(1.0 + m4 == m4 + one4)
        assert(m4 - 1.0 == m4 - one4)
        assert(1.0 - m4 == one4 - m4)
        assert(2.0 / (one4 * 4.0) == one4 * 0.5)
        assert(m4 / m4 == one4)
        assert((m4 * 2.0) / (one4 * 2.0) == m4)
    }

    @Test
    fun `should have equal hash codes when equal`() {
        // then
        assert(Mat3(1.0).hashCode() == Mat3(1.0).hashCode())
        assert(Mat4(1.0).hashCode() == Mat4(1.0).hashCode())
    }

    @Test
    fun `should multiply matrices component-wise with matrixCompMult`() {
        // then
        assert(
            matrixCompMult(m3, m3) == Mat3(1.0, 4.0, 9.0, 16.0, 25.0, 36.0, 49.0, 64.0, 100.0)
        )
        assert(matrixCompMult(m4, Mat4(1.0))[2] == Vec4(0.0, 0.0, 11.0, 0.0))
    }

    @Test
    fun `should transpose matrix`() {
        // then
        assert(transpose(m3) == Mat3(1.0, 4.0, 7.0, 2.0, 5.0, 8.0, 3.0, 6.0, 10.0))
        assert(transpose(m4)[0] == Vec4(1.0, 5.0, 9.0, 13.0))
        assert(transpose(transpose(m4)) == m4)
    }

    @Test
    fun `should calculate determinant`() {
        // given
        val swapped = Mat4(translation[1], translation[0], translation[2], translation[3])

        // then
        assert(determinant(m3) == -3.0)
        assert(determinant(m4) == 0.0)
        assert(determinant(Mat4(2.0)) == 16.0)
        assert(determinant(swapped) == -1.0)
        assert(determinant(Mat4(m3)) == -3.0)
    }

    @Test
    fun `should invert matrix`() {
        // given
        val dense = Mat4(
            4.0, 1.0, 2.0, 1.0,
            1.0, 5.0, 1.0, 3.0,
            2.0, 0.0, 6.0, 1.0,
            1.0, 2.0, 3.0, 7.0
        )

        // then
        assert(inverse(translation) * Vec4(11.0, 22.0, 33.0, 1.0) == Vec4(1.0, 2.0, 3.0, 1.0))
        assert(m3 * inverse(m3) isCloseTo Mat3(1.0))
        assert(dense * inverse(dense) isCloseTo Mat4(1.0))
        assert(inverse(dense) * dense isCloseTo Mat4(1.0))
    }

    @Test
    fun `should access columns and components of a 2x2 matrix`() {
        // then
        assert(m2 == Mat2(Vec2(1.0, 2.0), Vec2(3.0, 4.0)))
        assert(m2[1] == Vec2(3.0, 4.0))
        assert(m2[1][0] == 3.0)
        assertFailsWith<IndexOutOfBoundsException> { m2[2] }
    }

    @Test
    fun `should multiply a 2x2 matrix by vectors and matrices`() {
        // given
        val quarterTurn = Mat2(0.0, 1.0, -1.0, 0.0)
        val shear = Mat2(1.0, 0.0, 1.0, 1.0)
        val v = Vec2(1.0, 2.0)

        // then
        assert(m2 * v == Vec2(7.0, 10.0))
        assert(v * m2 == Vec2(5.0, 11.0))
        assert(quarterTurn * Vec2(1.0, 0.0) == Vec2(0.0, 1.0))
        assert(quarterTurn * quarterTurn == Mat2(-1.0))
        assert(m2 * shear == Mat2(1.0, 2.0, 4.0, 6.0))
        assert((m2 * shear) * v == m2 * (shear * v))
        assert(m2 * shear != shear * m2)
    }

    @Test
    fun `should apply arithmetic operators to every component of a 2x2 matrix`() {
        // given
        val one = Mat2(Vec2(1.0), Vec2(1.0))

        // then
        assert(m2 + one == Mat2(2.0, 3.0, 4.0, 5.0))
        assert(m2 + one - one == m2)
        assert(m2 * 2.0 == m2 + m2)
        assert(2.0 * m2 == m2 + m2)
        assert(m2 * 2.0 / 2.0 == m2)
        assert(-m2 == m2 * -1.0)
        assert(m2 + 1.0 == m2 + one)
        assert(1.0 + m2 == m2 + one)
        assert(m2 - 1.0 == m2 - one)
        assert(1.0 - m2 == one - m2)
        assert(2.0 / (one * 4.0) == one * 0.5)
        assert(m2 / m2 == one)
        assert(Mat2(1.0).hashCode() == Mat2(1.0).hashCode())
    }

    @Test
    fun `should calculate matrix functions of a 2x2 matrix`() {
        // then
        assert(matrixCompMult(m2, m2) == Mat2(1.0, 4.0, 9.0, 16.0))
        assert(transpose(m2) == Mat2(1.0, 3.0, 2.0, 4.0))
        assert(determinant(m2) == -2.0)
        assert(inverse(m2) == Mat2(-2.0, 1.0, 1.5, -0.5))
        assert(m2 * inverse(m2) isCloseTo Mat2(1.0))
    }

}
