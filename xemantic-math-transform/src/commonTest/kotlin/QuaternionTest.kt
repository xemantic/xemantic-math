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
import com.xemantic.math.Mat3
import com.xemantic.math.Vec3
import com.xemantic.math.Vec4
import com.xemantic.math.length
import com.xemantic.math.radians
import com.xemantic.math.test.isCloseTo
import kotlin.math.PI
import kotlin.test.Test

class QuaternionTest {

    private val rotations = listOf(
        Quaternion.IDENTITY,
        around(Vec3(1.0, 2.0, 3.0), radians(37.0)),
        around(Vec3(-0.3, 0.1, 0.7), radians(250.0)),
        around(Vec3(5.0, -4.0, 0.0), radians(-110.0)),
        Quaternion(0.3, -2.0, 1.5, 0.7) // not normalized
    )

    private val v = Vec3(0.3, -1.2, 0.8)

    @Test
    fun `should not rotate with the identity`() {
        // then
        assert(Quaternion.IDENTITY == Quaternion(0.0, 0.0, 0.0, 1.0))
        assert(Quaternion.IDENTITY * v == v)
        assert(Quaternion.IDENTITY.toMat3() == Mat3(1.0))
    }

    @Test
    fun `should turn counterclockwise around each axis`() {
        // when
        val aroundX = around(Vec3.UNIT_X, radians(90.0))
        val aroundY = around(Vec3.UNIT_Y, radians(90.0))
        val aroundZ = around(Vec3.UNIT_Z, radians(90.0))

        // then
        assert(aroundX * Vec3.UNIT_X isCloseTo Vec3.UNIT_X)
        assert(aroundX * Vec3.UNIT_Y isCloseTo Vec3.UNIT_Z)
        assert(aroundX * Vec3.UNIT_Z isCloseTo -Vec3.UNIT_Y)
        assert(aroundY * Vec3.UNIT_X isCloseTo -Vec3.UNIT_Z)
        assert(aroundY * Vec3.UNIT_Y isCloseTo Vec3.UNIT_Y)
        assert(aroundY * Vec3.UNIT_Z isCloseTo Vec3.UNIT_X)
        assert(aroundZ * Vec3.UNIT_X isCloseTo Vec3.UNIT_Y)
        assert(aroundZ * Vec3.UNIT_Y isCloseTo -Vec3.UNIT_X)
        assert(aroundZ * Vec3.UNIT_Z isCloseTo Vec3.UNIT_Z)
    }

    @Test
    fun `should take the angle in radians`() {
        // then
        assert(around(Vec3.UNIT_Z, PI / 2) * Vec3.UNIT_X isCloseTo Vec3.UNIT_Y)
        assert(around(Vec3.UNIT_Z, PI) * Vec3.UNIT_X isCloseTo -Vec3.UNIT_X)
    }

    @Test
    fun `should turn around an axis of any length`() {
        // when
        val short = around(Vec3(0.01), radians(120.0))
        val long = around(Vec3(100.0), radians(120.0))

        // then
        assert(short.length isCloseTo 1.0)
        assert(long.length isCloseTo 1.0)
        assert(short * Vec3(1.0, 2.0, 3.0) isCloseTo Vec3(3.0, 1.0, 2.0))
        assert(long * Vec3(1.0, 2.0, 3.0) isCloseTo Vec3(3.0, 1.0, 2.0))
    }

    @Test
    fun `should give NaN for an axis of zero length`() {
        // when
        val q = around(Vec3.ZERO, radians(90.0))
        val rotated = q * v

        // then
        assert(q.x.isNaN() && q.y.isNaN() && q.z.isNaN())
        assert(rotated.x.isNaN() && rotated.y.isNaN() && rotated.z.isNaN())
    }

    @Test
    fun `should give NaN for a quaternion of zero length`() {
        // given
        val zero = Quaternion(0.0, 0.0, 0.0, 0.0)
        val nan = Quaternion(Double.NaN, Double.NaN, Double.NaN, Double.NaN)

        // then
        assert(zero * v == Vec3(Double.NaN))
        assert(zero.normalized == nan)
        assert(zero.inversed == nan)
        assert((0..2).all { zero.toMat3()[it] == Vec3(Double.NaN) })
    }

    @Test
    fun `should multiply by the rules of Hamilton`() {
        // given
        val i = Quaternion(1.0, 0.0, 0.0, 0.0)
        val j = Quaternion(0.0, 1.0, 0.0, 0.0)
        val k = Quaternion(0.0, 0.0, 1.0, 0.0)
        val minusOne = Quaternion(0.0, 0.0, 0.0, -1.0)

        // then
        assert(i * i == minusOne)
        assert(j * j == minusOne)
        assert(k * k == minusOne)
        assert(i * j * k == minusOne)
        assert(i * j == k)
        assert(j * i == Quaternion(0.0, 0.0, -1.0, 0.0))
        assert(Quaternion(1.0, 2.0, 3.0, 4.0) * Quaternion(5.0, 6.0, 7.0, 8.0) == Quaternion(24.0, 48.0, 48.0, -6.0))
    }

    @Test
    fun `should turn by the right operand first`() {
        // given
        val a = around(Vec3.UNIT_X, radians(90.0))
        val b = around(Vec3.UNIT_Z, radians(90.0))

        // then
        assert(a * b * Vec3.UNIT_X isCloseTo Vec3.UNIT_Z)
        assert(b * a * Vec3.UNIT_X isCloseTo Vec3.UNIT_Y)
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
            assert(product.toVec4() isCloseTo Vec4.UNIT_W)
            assert(q.inversed * (q * v) isCloseTo v)
        }
    }

    @Test
    fun `should normalize`() {
        // given
        val q = Quaternion(1.0, -2.0, 4.0, 10.0)

        // then
        assert(q.length == 11.0)
        assert(q.normalized.length isCloseTo 1.0)
        assert(q.normalized.toVec4() isCloseTo Vec4(1.0, -2.0, 4.0, 10.0) / 11.0)
    }

    @Test
    fun `should rotate the same way whatever the length of the quaternion`() {
        // given
        val q = around(Vec3(1.0, 2.0, 3.0), radians(37.0))

        // then
        listOf(-1.0, 1e-150, 0.001, 0.5, 3.0, 1000.0, 1e150).forEach { scale ->
            val scaled = Quaternion(q.x * scale, q.y * scale, q.z * scale, q.w * scale)
            assert(scaled * v isCloseTo q * v)
            assert(scaled.toMat3() isCloseTo q.toMat3())
        }
    }

    // The squared length is calculated, as DESIGN.md explains, so outside of its range there is no rotation anymore.
    // These tests show what happens instead, they are not a promise.

    @Test
    fun `should stop rotating when the squared length overflows`() {
        // given
        val q = around(Vec3.UNIT_Z, PI / 2)
        val huge = Quaternion(q.x * 1e160, q.y * 1e160, q.z * 1e160, q.w * 1e160)

        // then
        assert(huge.toMat3() == Mat3(1.0)) // the identity, and not a quarter turn
        assert(huge.inversed == Quaternion(0.0, 0.0, 0.0, 0.0))
        assert(huge * Vec3.UNIT_X == Vec3(Double.NaN, Double.NaN, 0.0))
    }

    @Test
    fun `should give NaN when the squared length underflows`() {
        // given
        val q = around(Vec3.UNIT_Z, PI / 2)
        val tiny = Quaternion(q.x * 1e-170, q.y * 1e-170, q.z * 1e-170, q.w * 1e-170)

        // then
        assert((0..2).all { tiny.toMat3()[it] == Vec3(Double.NaN) })
        assert(tiny.inversed.x.isNaN() && tiny.inversed.w.isInfinite())
        assert(tiny * Vec3.UNIT_X == Vec3(Double.NaN))
    }

    @Test
    fun `should rotate the same way as the matrix`() {
        rotations.forEach { q ->
            // when
            val matrix = q.toMat3()

            // then
            assert(matrix * v isCloseTo q * v)
            assert(matrix * Vec3(4.0, 0.5, -3.0) isCloseTo q * Vec3(4.0, 0.5, -3.0))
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
        val [a, b, c, d] = Quaternion(1.0, 2.0, 3.0, 4.0)

        // then
        assert(a == 1.0 && b == 2.0 && c == 3.0 && d == 4.0)
    }

    @Test
    fun `should destructure by name`() {
        // when
        val (w, x) = Quaternion(1.0, 2.0, 3.0, 4.0)

        // then
        assert(x == 1.0)
        assert(w == 4.0)
    }

    @Test
    fun `should compare the components`() {
        // given
        val q = Quaternion(1.0, 2.0, 3.0, 4.0)
        val nan = Quaternion(Double.NaN, 0.0, 0.0, 1.0)

        // then
        assert(q == Quaternion(1.0, 2.0, 3.0, 4.0))
        assert(q.hashCode() == Quaternion(1.0, 2.0, 3.0, 4.0).hashCode())
        assert(q != Quaternion(0.0, 2.0, 3.0, 4.0))
        assert(q != Quaternion(1.0, 0.0, 3.0, 4.0))
        assert(q != Quaternion(1.0, 2.0, 0.0, 4.0))
        assert(q != Quaternion(1.0, 2.0, 3.0, 0.0))
        assert(!q.equals(Vec4(1.0, 2.0, 3.0, 4.0)))
        assert(Quaternion(-0.0, -0.0, -0.0, 1.0) == Quaternion.IDENTITY)
        assert(Quaternion(-0.0, -0.0, -0.0, 1.0).hashCode() == Quaternion.IDENTITY.hashCode())
        assert(nan == Quaternion(Double.NaN, 0.0, 0.0, 1.0))
        assert(nan in setOf(nan))
    }

    @Test
    fun `should name the components in toString`() {
        // then
        assert(Quaternion(0.5, 1.5, 2.5, 3.5).toString() == "Quaternion(x=0.5, y=1.5, z=2.5, w=3.5)")
    }

    private fun Quaternion.toVec4() = Vec4(x, y, z, w)

}
