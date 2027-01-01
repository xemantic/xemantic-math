/*
 * Copyright 2027 Kazimierz Pogoda / Xemantic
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

package com.xemantic.math.transform

import com.xemantic.kotlin.test.assert
import com.xemantic.math.Mat3f
import com.xemantic.math.Vec3f
import com.xemantic.math.Vec4f
import com.xemantic.math.length
import com.xemantic.math.radians
import com.xemantic.math.test.isCloseTo
import kotlin.math.PI
import kotlin.test.Test

class QuaternionFloatTest {

    private val rotations = listOf(
        Quaternionf.IDENTITY,
        around(Vec3f(1f, 2f, 3f), radians(37f)),
        around(Vec3f(-0.3f, 0.1f, 0.7f), radians(250f)),
        around(Vec3f(5f, -4f, 0f), radians(-110f)),
        Quaternionf(0.3f, -2f, 1.5f, 0.7f) // not normalized
    )

    private val v = Vec3f(0.3f, -1.2f, 0.8f)

    @Test
    fun `should not rotate with the identity`() {
        // then
        assert(Quaternionf.IDENTITY == Quaternionf(0f, 0f, 0f, 1f))
        assert(Quaternionf.IDENTITY * v == v)
        assert(Quaternionf.IDENTITY.toMat3() == Mat3f(1f))
    }

    @Test
    fun `should turn counterclockwise around each axis`() {
        // when
        val aroundX = around(Vec3f.UNIT_X, radians(90f))
        val aroundY = around(Vec3f.UNIT_Y, radians(90f))
        val aroundZ = around(Vec3f.UNIT_Z, radians(90f))

        // then
        assert(aroundX * Vec3f.UNIT_X isCloseTo Vec3f.UNIT_X)
        assert(aroundX * Vec3f.UNIT_Y isCloseTo Vec3f.UNIT_Z)
        assert(aroundX * Vec3f.UNIT_Z isCloseTo -Vec3f.UNIT_Y)
        assert(aroundY * Vec3f.UNIT_X isCloseTo -Vec3f.UNIT_Z)
        assert(aroundY * Vec3f.UNIT_Y isCloseTo Vec3f.UNIT_Y)
        assert(aroundY * Vec3f.UNIT_Z isCloseTo Vec3f.UNIT_X)
        assert(aroundZ * Vec3f.UNIT_X isCloseTo Vec3f.UNIT_Y)
        assert(aroundZ * Vec3f.UNIT_Y isCloseTo -Vec3f.UNIT_X)
        assert(aroundZ * Vec3f.UNIT_Z isCloseTo Vec3f.UNIT_Z)
    }

    @Test
    fun `should take the angle in radians`() {
        // then
        assert(around(Vec3f.UNIT_Z, PI.toFloat() / 2) * Vec3f.UNIT_X isCloseTo Vec3f.UNIT_Y)
        assert(around(Vec3f.UNIT_Z, PI.toFloat()) * Vec3f.UNIT_X isCloseTo -Vec3f.UNIT_X)
    }

    @Test
    fun `should turn around an axis of any length`() {
        // when
        val short = around(Vec3f(0.01f), radians(120f))
        val long = around(Vec3f(100f), radians(120f))

        // then
        assert(short.length isCloseTo 1f)
        assert(long.length isCloseTo 1f)
        assert(short * Vec3f(1f, 2f, 3f) isCloseTo Vec3f(3f, 1f, 2f))
        assert(long * Vec3f(1f, 2f, 3f) isCloseTo Vec3f(3f, 1f, 2f))
    }

    @Test
    fun `should give NaN for an axis of zero length`() {
        // when
        val q = around(Vec3f.ZERO, radians(90f))
        val rotated = q * v

        // then
        assert(q.x.isNaN() && q.y.isNaN() && q.z.isNaN())
        assert(rotated.x.isNaN() && rotated.y.isNaN() && rotated.z.isNaN())
    }

    @Test
    fun `should give NaN for a quaternion of zero length`() {
        // given
        val zero = Quaternionf(0f, 0f, 0f, 0f)
        val nan = Quaternionf(Float.NaN, Float.NaN, Float.NaN, Float.NaN)

        // then
        assert(zero * v == Vec3f(Float.NaN))
        assert(zero.normalized == nan)
        assert(zero.inversed == nan)
        assert((0..2).all { zero.toMat3()[it] == Vec3f(Float.NaN) })
    }

    @Test
    fun `should multiply by the rules of Hamilton`() {
        // given
        val i = Quaternionf(1f, 0f, 0f, 0f)
        val j = Quaternionf(0f, 1f, 0f, 0f)
        val k = Quaternionf(0f, 0f, 1f, 0f)
        val minusOne = Quaternionf(0f, 0f, 0f, -1f)

        // then
        assert(i * i == minusOne)
        assert(j * j == minusOne)
        assert(k * k == minusOne)
        assert(i * j * k == minusOne)
        assert(i * j == k)
        assert(j * i == Quaternionf(0f, 0f, -1f, 0f))
        assert(Quaternionf(1f, 2f, 3f, 4f) * Quaternionf(5f, 6f, 7f, 8f) == Quaternionf(24f, 48f, 48f, -6f))
    }

    @Test
    fun `should turn by the right operand first`() {
        // given
        val a = around(Vec3f.UNIT_X, radians(90f))
        val b = around(Vec3f.UNIT_Z, radians(90f))

        // then
        assert(a * b * Vec3f.UNIT_X isCloseTo Vec3f.UNIT_Z)
        assert(b * a * Vec3f.UNIT_X isCloseTo Vec3f.UNIT_Y)
        rotations.forEach { p ->
            rotations.forEach { q ->
                assert((p * q) * v isCloseTo p * (q * v))
            }
        }
    }

    @Test
    fun `should invert a quaternion of any length`() {
        rotations.forEach { q ->
            // when
            val product = q * q.inversed

            // then
            assert(product.toVec4f() isCloseTo Vec4f.UNIT_W)
            assert(q.inversed * (q * v) isCloseTo v)
        }
    }

    @Test
    fun `should normalize`() {
        // given
        val q = Quaternionf(1f, -2f, 4f, 10f)

        // then
        assert(q.length == 11f)
        assert(q.normalized.length isCloseTo 1f)
        assert(q.normalized.toVec4f() isCloseTo Vec4f(1f, -2f, 4f, 10f) / 11f)
    }

    @Test
    fun `should rotate the same way whatever the length of the quaternion`() {
        // given
        val q = around(Vec3f(1f, 2f, 3f), radians(37f))

        // then
        listOf(-1f, 1e-18f, 0.001f, 0.5f, 3f, 1000f, 1e18f).forEach { scale ->
            val scaled = Quaternionf(q.x * scale, q.y * scale, q.z * scale, q.w * scale)
            assert(scaled * v isCloseTo q * v)
            assert(scaled.toMat3() isCloseTo q.toMat3())
        }
    }

    // The squared length is calculated, as DESIGN.md explains, so outside of its range there is no rotation anymore.
    // These tests show what happens instead, they are not a promise.

    @Test
    fun `should stop rotating when the squared length overflows`() {
        if (!(1e20f * 1e20f).isInfinite()) return // a Float has 64 bits on JS, so nothing happens in this range there

        // given
        val q = around(Vec3f.UNIT_Z, PI.toFloat() / 2)
        val huge = Quaternionf(q.x * 1e20f, q.y * 1e20f, q.z * 1e20f, q.w * 1e20f)

        // then
        assert(huge.toMat3() == Mat3f(1f)) // the identity, and not a quarter turn
        assert(huge.inversed == Quaternionf(0f, 0f, 0f, 0f))
        assert(huge * Vec3f.UNIT_X == Vec3f(Float.NaN, Float.NaN, 0f))
    }

    @Test
    fun `should give NaN when the squared length underflows`() {
        if (!(1e20f * 1e20f).isInfinite()) return // a Float has 64 bits on JS, so nothing happens in this range there

        // given
        val q = around(Vec3f.UNIT_Z, PI.toFloat() / 2)
        val tiny = Quaternionf(q.x * 1e-25f, q.y * 1e-25f, q.z * 1e-25f, q.w * 1e-25f)

        // then
        assert((0..2).all { tiny.toMat3()[it] == Vec3f(Float.NaN) })
        assert(tiny.inversed.x.isNaN() && tiny.inversed.w.isInfinite())
        assert(tiny * Vec3f.UNIT_X == Vec3f(Float.NaN))
    }

    @Test
    fun `should rotate the same way as the matrix`() {
        rotations.forEach { q ->
            // when
            val matrix = q.toMat3()

            // then
            assert(matrix * v isCloseTo q * v)
            assert(matrix * Vec3f(4f, 0.5f, -3f) isCloseTo q * Vec3f(4f, 0.5f, -3f))
        }
    }

    @Test
    fun `should preserve the length of a vector`() {
        rotations.forEach { q ->
            // then
            assert(length(q * v) isCloseTo length(v))
        }
    }

    @Test
    fun `should destructure by position`() {
        // when
        val [a, b, c, d] = Quaternionf(1f, 2f, 3f, 4f)

        // then
        assert(a == 1f && b == 2f && c == 3f && d == 4f)
    }

    @Test
    fun `should destructure by name`() {
        // when
        val (w, x) = Quaternionf(1f, 2f, 3f, 4f)

        // then
        assert(x == 1f)
        assert(w == 4f)
    }

    @Test
    fun `should compare the components`() {
        // given
        val q = Quaternionf(1f, 2f, 3f, 4f)
        val nan = Quaternionf(Float.NaN, 0f, 0f, 1f)

        // then
        assert(q == Quaternionf(1f, 2f, 3f, 4f))
        assert(q.hashCode() == Quaternionf(1f, 2f, 3f, 4f).hashCode())
        assert(q != Quaternionf(0f, 2f, 3f, 4f))
        assert(q != Quaternionf(1f, 0f, 3f, 4f))
        assert(q != Quaternionf(1f, 2f, 0f, 4f))
        assert(q != Quaternionf(1f, 2f, 3f, 0f))
        assert(!q.equals(Vec4f(1f, 2f, 3f, 4f)))
        assert(Quaternionf(-0f, -0f, -0f, 1f) == Quaternionf.IDENTITY)
        assert(Quaternionf(-0f, -0f, -0f, 1f).hashCode() == Quaternionf.IDENTITY.hashCode())
        assert(nan == Quaternionf(Float.NaN, 0f, 0f, 1f))
        assert(nan in setOf(nan))
    }

    @Test
    fun `should name the components in toString`() {
        // then
        assert(Quaternionf(0.5f, 1.5f, 2.5f, 3.5f).toString() == "Quaternionf(x=0.5, y=1.5, z=2.5, w=3.5)")
    }

    private fun Quaternionf.toVec4f() = Vec4f(x, y, z, w)

}
