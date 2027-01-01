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

class VectorFloatTest {

    @Test
    fun `should add vectors`() {
        // when
        val sum = Vec3f(1f, 2f, 3f) + Vec3f(4f, 5f, 6f)

        // then
        assert(sum == Vec3f(5f, 7f, 9f))
        assert(Vec2f(1f, 2f) + Vec2f(3f, 4f) == Vec2f(4f, 6f))
        assert(Vec4f(1f, 2f, 3f, 4f) + Vec4f(5f, 6f, 7f, 8f) == Vec4f(6f, 8f, 10f, 12f))
    }

    @Test
    fun `should subtract vectors`() {
        // when
        val difference = Vec3f(5f, 7f, 9f) - Vec3f(1f, 2f, 3f)

        // then
        assert(difference == Vec3f(4f, 5f, 6f))
        assert(Vec2f(5f, 7f) - Vec2f(1f, 2f) == Vec2f(4f, 5f))
        assert(Vec4f(5f, 7f, 9f, 11f) - Vec4f(1f, 2f, 3f, 4f) == Vec4f(4f, 5f, 6f, 7f))
    }

    @Test
    fun `should multiply vectors component-wise`() {
        // when
        val product = Vec3f(1f, 2f, 3f) * Vec3f(4f, 5f, 6f)

        // then
        assert(product == Vec3f(4f, 10f, 18f))
        assert(Vec2f(1f, 2f) * Vec2f(4f, 5f) == Vec2f(4f, 10f))
        assert(Vec4f(1f, 2f, 3f, 4f) * Vec4f(4f, 5f, 6f, 7f) == Vec4f(4f, 10f, 18f, 28f))
    }

    @Test
    fun `should divide vectors component-wise`() {
        // when
        val quotient = Vec3f(4f, 10f, 18f) / Vec3f(1f, 2f, 3f)

        // then
        assert(quotient == Vec3f(4f, 5f, 6f))
        assert(Vec2f(4f, 10f) / Vec2f(1f, 2f) == Vec2f(4f, 5f))
        assert(Vec4f(4f, 10f, 18f, 28f) / Vec4f(1f, 2f, 3f, 4f) == Vec4f(4f, 5f, 6f, 7f))
    }

    @Test
    fun `should apply scalar on the right to every component`() {
        // given
        val a = Vec2f(2f, 4f)
        val b = Vec3f(2f, 4f, 6f)
        val c = Vec4f(2f, 4f, 6f, 8f)

        // then
        assert(a + 1f == Vec2f(3f, 5f))
        assert(a - 1f == Vec2f(1f, 3f))
        assert(a * 2f == Vec2f(4f, 8f))
        assert(a / 2f == Vec2f(1f, 2f))
        assert(b + 1f == Vec3f(3f, 5f, 7f))
        assert(b - 1f == Vec3f(1f, 3f, 5f))
        assert(b * 2f == Vec3f(4f, 8f, 12f))
        assert(b / 2f == Vec3f(1f, 2f, 3f))
        assert(c + 1f == Vec4f(3f, 5f, 7f, 9f))
        assert(c - 1f == Vec4f(1f, 3f, 5f, 7f))
        assert(c * 2f == Vec4f(4f, 8f, 12f, 16f))
        assert(c / 2f == Vec4f(1f, 2f, 3f, 4f))
    }

    @Test
    fun `should apply scalar on the left to every component`() {
        // given
        val a = Vec2f(2f, 4f)
        val b = Vec3f(2f, 4f, 8f)
        val c = Vec4f(2f, 4f, 8f, 16f)

        // then
        assert(1f + a == Vec2f(3f, 5f))
        assert(1f - a == Vec2f(-1f, -3f))
        assert(2f * a == Vec2f(4f, 8f))
        assert(8f / a == Vec2f(4f, 2f))
        assert(1f + b == Vec3f(3f, 5f, 9f))
        assert(1f - b == Vec3f(-1f, -3f, -7f))
        assert(2f * b == Vec3f(4f, 8f, 16f))
        assert(8f / b == Vec3f(4f, 2f, 1f))
        assert(1f + c == Vec4f(3f, 5f, 9f, 17f))
        assert(1f - c == Vec4f(-1f, -3f, -7f, -15f))
        assert(2f * c == Vec4f(4f, 8f, 16f, 32f))
        assert(16f / c == Vec4f(8f, 4f, 2f, 1f))
    }

    @Test
    fun `should negate vectors`() {
        // then
        assert(-Vec2f(1f, -2f) == Vec2f(-1f, 2f))
        assert(-Vec3f(1f, -2f, 3f) == Vec3f(-1f, 2f, -3f))
        assert(-Vec4f(1f, -2f, 3f, -4f) == Vec4f(-1f, 2f, -3f, 4f))
    }

    @Test
    fun `should support compound assignment without altering aliases`() {
        // given
        val original = Vec3f(1f, 2f, 3f)
        var color = original

        // when
        color += Vec3f(1f)
        color *= 2f

        // then
        assert(color == Vec3f(4f, 6f, 8f))
        assert(original == Vec3f(1f, 2f, 3f))
    }

    @Test
    fun `should fill all components from a single scalar`() {
        // then
        assert(Vec2f(1f) == Vec2f(1f, 1f))
        assert(Vec3f(1f) == Vec3f(1f, 1f, 1f))
        assert(Vec4f(1f) == Vec4f(1f, 1f, 1f, 1f))
    }

    @Test
    fun `should compose vectors from smaller ones`() {
        // given
        val ab = Vec2f(1f, 2f)
        val abc = Vec3f(1f, 2f, 3f)

        // then
        assert(Vec3f(ab, 3f) == Vec3f(1f, 2f, 3f))
        assert(Vec3f(3f, ab) == Vec3f(3f, 1f, 2f))
        assert(Vec4f(abc, 4f) == Vec4f(1f, 2f, 3f, 4f))
        assert(Vec4f(4f, abc) == Vec4f(4f, 1f, 2f, 3f))
        assert(Vec4f(ab, ab) == Vec4f(1f, 2f, 1f, 2f))
        assert(Vec4f(ab, 3f, 4f) == Vec4f(1f, 2f, 3f, 4f))
        assert(Vec4f(3f, ab, 4f) == Vec4f(3f, 1f, 2f, 4f))
        assert(Vec4f(3f, 4f, ab) == Vec4f(3f, 4f, 1f, 2f))
    }

    @Test
    fun `should access components by index`() {
        // given
        val a = Vec2f(1f, 2f)
        val b = Vec3f(1f, 2f, 3f)
        val c = Vec4f(1f, 2f, 3f, 4f)

        // then
        assert((0..1).map { a[it] } == listOf(1f, 2f))
        assert((0..2).map { b[it] } == listOf(1f, 2f, 3f))
        assert((0..3).map { c[it] } == listOf(1f, 2f, 3f, 4f))
    }

    @Test
    fun `should destructure by position`() {
        // when
        val [a2, b2] = Vec2f(1f, 2f)
        val [a3, b3, c3] = Vec3f(1f, 2f, 3f)
        val [a4, b4, c4, d4] = Vec4f(1f, 2f, 3f, 4f)

        // then
        assert(a2 == 1f && b2 == 2f)
        assert(a3 == 1f && b3 == 2f && c3 == 3f)
        assert(a4 == 1f && b4 == 2f && c4 == 3f && d4 == 4f)
    }

    @Test
    fun `should destructure by name`() {
        // when
        val (z, x) = Vec3f(1f, 2f, 3f)

        // then
        assert(x == 1f)
        assert(z == 3f)
    }

    @Test
    fun `should destructure by position in a lambda and in a for loop`() {
        // given
        val points = listOf(Vec2f(1f, 2f), Vec2f(3f, 5f))
        val looped = mutableListOf<Float>()

        // when
        val mapped = points.map { [a, b] -> b - a }
        for ([a, b] in points) looped += b - a

        // then
        assert(mapped == listOf(1f, 2f))
        assert(looped == listOf(1f, 2f))
    }

    @Test
    fun `should destructure by name in a lambda and in a for loop`() {
        // given
        val points = listOf(Vec2f(1f, 2f), Vec2f(3f, 5f))
        val looped = mutableListOf<Float>()

        // when
        val mapped = points.map { (y, x) -> y - x }
        for ((y, x) in points) looped += y - x

        // then
        assert(mapped == listOf(1f, 2f))
        assert(looped == listOf(1f, 2f))
    }

    @Test
    fun `should reject index out of bounds`() {
        // then
        assertFailsWith<IndexOutOfBoundsException> { Vec2f(0f)[2] }
        assertFailsWith<IndexOutOfBoundsException> { Vec3f(0f)[3] }
        assertFailsWith<IndexOutOfBoundsException> { Vec4f(0f)[-1] }
    }

    @Test
    fun `should treat negative zero as equal to zero`() {
        // given
        val zero = Vec3f(0f)
        val negativeZero = -zero

        // then
        assert(negativeZero == zero)
        assert(negativeZero.hashCode() == zero.hashCode())
        assert(Vec2f(-0f) == Vec2f(0f))
        assert(Vec2f(-0f).hashCode() == Vec2f(0f).hashCode())
        assert(Vec4f(-0f) == Vec4f(0f))
        assert(Vec4f(-0f).hashCode() == Vec4f(0f).hashCode())
    }

    @Test
    fun `should tell different vectors apart`() {
        // then
        assert(Vec2f(1f, 2f) != Vec2f(1f, 3f))
        assert(Vec3f(1f, 2f, 3f) != Vec3f(1f, 2f, 4f))
        assert(Vec4f(1f, 2f, 3f, 4f) != Vec4f(1f, 2f, 3f, 5f))
    }

    @Test
    fun `should equal itself when containing NaN`() {
        // given
        val a = Vec3f(Float.NaN, 0f, 0f)

        // then
        assert(a == Vec3f(Float.NaN, 0f, 0f))
        assert(a in setOf(a))
    }

    @Test
    fun `should have constants`() {
        // then
        assert(Vec2f.ZERO == Vec2f(0f) && Vec2f.ONE == Vec2f(1f))
        assert(Vec2f.UNIT_X == Vec2f(1f, 0f))
        assert(Vec2f.UNIT_Y == Vec2f(0f, 1f))
        assert(Vec3f.ZERO == Vec3f(0f) && Vec3f.ONE == Vec3f(1f))
        assert(Vec3f.UNIT_X == Vec3f(1f, 0f, 0f))
        assert(Vec3f.UNIT_Y == Vec3f(0f, 1f, 0f))
        assert(Vec3f.UNIT_Z == Vec3f(0f, 0f, 1f))
        assert(Vec4f.ZERO == Vec4f(0f) && Vec4f.ONE == Vec4f(1f))
        assert(Vec4f.UNIT_X == Vec4f(1f, 0f, 0f, 0f))
        assert(Vec4f.UNIT_Y == Vec4f(0f, 1f, 0f, 0f))
        assert(Vec4f.UNIT_Z == Vec4f(0f, 0f, 1f, 0f))
        assert(Vec4f.UNIT_W == Vec4f(0f, 0f, 0f, 1f))
    }

}
