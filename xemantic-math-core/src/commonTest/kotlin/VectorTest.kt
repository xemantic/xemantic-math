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
import kotlin.test.assertFailsWith

class VectorTest {

    @Test
    fun `should add vectors`() {
        // when
        val sum = Vec3(1.0, 2.0, 3.0) + Vec3(4.0, 5.0, 6.0)

        // then
        assert(sum == Vec3(5.0, 7.0, 9.0))
        assert(Vec2(1.0, 2.0) + Vec2(3.0, 4.0) == Vec2(4.0, 6.0))
        assert(Vec4(1.0, 2.0, 3.0, 4.0) + Vec4(5.0, 6.0, 7.0, 8.0) == Vec4(6.0, 8.0, 10.0, 12.0))
    }

    @Test
    fun `should subtract vectors`() {
        // when
        val difference = Vec3(5.0, 7.0, 9.0) - Vec3(1.0, 2.0, 3.0)

        // then
        assert(difference == Vec3(4.0, 5.0, 6.0))
        assert(Vec2(5.0, 7.0) - Vec2(1.0, 2.0) == Vec2(4.0, 5.0))
        assert(Vec4(5.0, 7.0, 9.0, 11.0) - Vec4(1.0, 2.0, 3.0, 4.0) == Vec4(4.0, 5.0, 6.0, 7.0))
    }

    @Test
    fun `should multiply vectors component-wise`() {
        // when
        val product = Vec3(1.0, 2.0, 3.0) * Vec3(4.0, 5.0, 6.0)

        // then
        assert(product == Vec3(4.0, 10.0, 18.0))
        assert(Vec2(1.0, 2.0) * Vec2(4.0, 5.0) == Vec2(4.0, 10.0))
        assert(Vec4(1.0, 2.0, 3.0, 4.0) * Vec4(4.0, 5.0, 6.0, 7.0) == Vec4(4.0, 10.0, 18.0, 28.0))
    }

    @Test
    fun `should divide vectors component-wise`() {
        // when
        val quotient = Vec3(4.0, 10.0, 18.0) / Vec3(1.0, 2.0, 3.0)

        // then
        assert(quotient == Vec3(4.0, 5.0, 6.0))
        assert(Vec2(4.0, 10.0) / Vec2(1.0, 2.0) == Vec2(4.0, 5.0))
        assert(Vec4(4.0, 10.0, 18.0, 28.0) / Vec4(1.0, 2.0, 3.0, 4.0) == Vec4(4.0, 5.0, 6.0, 7.0))
    }

    @Test
    fun `should apply scalar on the right to every component`() {
        // given
        val a = Vec2(2.0, 4.0)
        val b = Vec3(2.0, 4.0, 6.0)
        val c = Vec4(2.0, 4.0, 6.0, 8.0)

        // then
        assert(a + 1.0 == Vec2(3.0, 5.0))
        assert(a - 1.0 == Vec2(1.0, 3.0))
        assert(a * 2.0 == Vec2(4.0, 8.0))
        assert(a / 2.0 == Vec2(1.0, 2.0))
        assert(b + 1.0 == Vec3(3.0, 5.0, 7.0))
        assert(b - 1.0 == Vec3(1.0, 3.0, 5.0))
        assert(b * 2.0 == Vec3(4.0, 8.0, 12.0))
        assert(b / 2.0 == Vec3(1.0, 2.0, 3.0))
        assert(c + 1.0 == Vec4(3.0, 5.0, 7.0, 9.0))
        assert(c - 1.0 == Vec4(1.0, 3.0, 5.0, 7.0))
        assert(c * 2.0 == Vec4(4.0, 8.0, 12.0, 16.0))
        assert(c / 2.0 == Vec4(1.0, 2.0, 3.0, 4.0))
    }

    @Test
    fun `should apply scalar on the left to every component`() {
        // given
        val a = Vec2(2.0, 4.0)
        val b = Vec3(2.0, 4.0, 8.0)
        val c = Vec4(2.0, 4.0, 8.0, 16.0)

        // then
        assert(1.0 + a == Vec2(3.0, 5.0))
        assert(1.0 - a == Vec2(-1.0, -3.0))
        assert(2.0 * a == Vec2(4.0, 8.0))
        assert(8.0 / a == Vec2(4.0, 2.0))
        assert(1.0 + b == Vec3(3.0, 5.0, 9.0))
        assert(1.0 - b == Vec3(-1.0, -3.0, -7.0))
        assert(2.0 * b == Vec3(4.0, 8.0, 16.0))
        assert(8.0 / b == Vec3(4.0, 2.0, 1.0))
        assert(1.0 + c == Vec4(3.0, 5.0, 9.0, 17.0))
        assert(1.0 - c == Vec4(-1.0, -3.0, -7.0, -15.0))
        assert(2.0 * c == Vec4(4.0, 8.0, 16.0, 32.0))
        assert(16.0 / c == Vec4(8.0, 4.0, 2.0, 1.0))
    }

    @Test
    fun `should negate vectors`() {
        // then
        assert(-Vec2(1.0, -2.0) == Vec2(-1.0, 2.0))
        assert(-Vec3(1.0, -2.0, 3.0) == Vec3(-1.0, 2.0, -3.0))
        assert(-Vec4(1.0, -2.0, 3.0, -4.0) == Vec4(-1.0, 2.0, -3.0, 4.0))
    }

    @Test
    fun `should support compound assignment without altering aliases`() {
        // given
        val original = Vec3(1.0, 2.0, 3.0)
        var color = original

        // when
        color += Vec3(1.0)
        color *= 2.0

        // then
        assert(color == Vec3(4.0, 6.0, 8.0))
        assert(original == Vec3(1.0, 2.0, 3.0))
    }

    @Test
    fun `should fill all components from a single scalar`() {
        // then
        assert(Vec2(1.0) == Vec2(1.0, 1.0))
        assert(Vec3(1.0) == Vec3(1.0, 1.0, 1.0))
        assert(Vec4(1.0) == Vec4(1.0, 1.0, 1.0, 1.0))
    }

    @Test
    fun `should compose vectors from smaller ones`() {
        // given
        val ab = Vec2(1.0, 2.0)
        val abc = Vec3(1.0, 2.0, 3.0)

        // then
        assert(Vec3(ab, 3.0) == Vec3(1.0, 2.0, 3.0))
        assert(Vec3(3.0, ab) == Vec3(3.0, 1.0, 2.0))
        assert(Vec4(abc, 4.0) == Vec4(1.0, 2.0, 3.0, 4.0))
        assert(Vec4(4.0, abc) == Vec4(4.0, 1.0, 2.0, 3.0))
        assert(Vec4(ab, ab) == Vec4(1.0, 2.0, 1.0, 2.0))
        assert(Vec4(ab, 3.0, 4.0) == Vec4(1.0, 2.0, 3.0, 4.0))
        assert(Vec4(3.0, ab, 4.0) == Vec4(3.0, 1.0, 2.0, 4.0))
        assert(Vec4(3.0, 4.0, ab) == Vec4(3.0, 4.0, 1.0, 2.0))
    }

    @Test
    fun `should access components by index`() {
        // given
        val a = Vec2(1.0, 2.0)
        val b = Vec3(1.0, 2.0, 3.0)
        val c = Vec4(1.0, 2.0, 3.0, 4.0)

        // then
        assert((0..1).map { a[it] } == listOf(1.0, 2.0))
        assert((0..2).map { b[it] } == listOf(1.0, 2.0, 3.0))
        assert((0..3).map { c[it] } == listOf(1.0, 2.0, 3.0, 4.0))
    }

    @Test
    fun `should destructure by position`() {
        // when
        val [a2, b2] = Vec2(1.0, 2.0)
        val [a3, b3, c3] = Vec3(1.0, 2.0, 3.0)
        val [a4, b4, c4, d4] = Vec4(1.0, 2.0, 3.0, 4.0)

        // then
        assert(a2 == 1.0 && b2 == 2.0)
        assert(a3 == 1.0 && b3 == 2.0 && c3 == 3.0)
        assert(a4 == 1.0 && b4 == 2.0 && c4 == 3.0 && d4 == 4.0)
    }

    @Test
    fun `should destructure by name`() {
        // when
        val (z, x) = Vec3(1.0, 2.0, 3.0)

        // then
        assert(x == 1.0)
        assert(z == 3.0)
    }

    @Test
    fun `should destructure by position in a lambda and in a for loop`() {
        // given
        val points = listOf(Vec2(1.0, 2.0), Vec2(3.0, 5.0))
        val looped = mutableListOf<Double>()

        // when
        val mapped = points.map { [a, b] -> b - a }
        for ([a, b] in points) looped += b - a

        // then
        assert(mapped == listOf(1.0, 2.0))
        assert(looped == listOf(1.0, 2.0))
    }

    @Test
    fun `should destructure by name in a lambda and in a for loop`() {
        // given
        val points = listOf(Vec2(1.0, 2.0), Vec2(3.0, 5.0))
        val looped = mutableListOf<Double>()

        // when
        val mapped = points.map { (y, x) -> y - x }
        for ((y, x) in points) looped += y - x

        // then
        assert(mapped == listOf(1.0, 2.0))
        assert(looped == listOf(1.0, 2.0))
    }

    @Test
    fun `should reject index out of bounds`() {
        // then
        assertFailsWith<IndexOutOfBoundsException> { Vec2(0.0)[2] }
        assertFailsWith<IndexOutOfBoundsException> { Vec3(0.0)[3] }
        assertFailsWith<IndexOutOfBoundsException> { Vec4(0.0)[-1] }
    }

    @Test
    fun `should treat negative zero as equal to zero`() {
        // given
        val zero = Vec3(0.0)
        val negativeZero = -zero

        // then
        assert(negativeZero == zero)
        assert(negativeZero.hashCode() == zero.hashCode())
        assert(Vec2(-0.0) == Vec2(0.0))
        assert(Vec2(-0.0).hashCode() == Vec2(0.0).hashCode())
        assert(Vec4(-0.0) == Vec4(0.0))
        assert(Vec4(-0.0).hashCode() == Vec4(0.0).hashCode())
    }

    @Test
    fun `should tell different vectors apart`() {
        // then
        assert(Vec2(1.0, 2.0) != Vec2(1.0, 3.0))
        assert(Vec3(1.0, 2.0, 3.0) != Vec3(1.0, 2.0, 4.0))
        assert(Vec4(1.0, 2.0, 3.0, 4.0) != Vec4(1.0, 2.0, 3.0, 5.0))
    }

    @Test
    fun `should equal itself when containing NaN`() {
        // given
        val a = Vec3(Double.NaN, 0.0, 0.0)

        // then
        assert(a == Vec3(Double.NaN, 0.0, 0.0))
        assert(a in setOf(a))
    }

    @Test
    fun `should have constants`() {
        // then
        assert(Vec2.ZERO == Vec2(0.0) && Vec2.ONE == Vec2(1.0))
        assert(Vec2.UNIT_X == Vec2(1.0, 0.0))
        assert(Vec2.UNIT_Y == Vec2(0.0, 1.0))
        assert(Vec3.ZERO == Vec3(0.0) && Vec3.ONE == Vec3(1.0))
        assert(Vec3.UNIT_X == Vec3(1.0, 0.0, 0.0))
        assert(Vec3.UNIT_Y == Vec3(0.0, 1.0, 0.0))
        assert(Vec3.UNIT_Z == Vec3(0.0, 0.0, 1.0))
        assert(Vec4.ZERO == Vec4(0.0) && Vec4.ONE == Vec4(1.0))
        assert(Vec4.UNIT_X == Vec4(1.0, 0.0, 0.0, 0.0))
        assert(Vec4.UNIT_Y == Vec4(0.0, 1.0, 0.0, 0.0))
        assert(Vec4.UNIT_Z == Vec4(0.0, 0.0, 1.0, 0.0))
        assert(Vec4.UNIT_W == Vec4(0.0, 0.0, 0.0, 1.0))
    }

}
