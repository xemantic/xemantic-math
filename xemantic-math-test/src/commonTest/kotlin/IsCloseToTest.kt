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

package com.xemantic.math.test

import com.xemantic.kotlin.test.assert
import com.xemantic.math.Mat2
import com.xemantic.math.Mat3
import com.xemantic.math.Mat4
import com.xemantic.math.Vec2
import com.xemantic.math.Vec3
import com.xemantic.math.Vec4
import kotlin.test.Test

class IsCloseToTest {

    @Test
    fun `should accept a difference within the default tolerance`() {
        // then
        assert(1.0 isCloseTo 1.0)
        assert(1.0 isCloseTo 1.0 + 5e-10)
        assert(1.0 isCloseTo 1.0 - 5e-10)
        assert(!(1.0 isCloseTo 1.0 + 2e-9))
        assert(!(1.0 isCloseTo 1.0 - 2e-9))
    }

    @Test
    fun `should accept a difference within the given tolerance`() {
        // then
        assert(300.0.isCloseTo(300.25, tolerance = 0.25))
        assert(!300.0.isCloseTo(300.5, tolerance = 0.25))
        assert(300.0.isCloseTo(300.0, tolerance = 0.0))
    }

    @Test
    fun `should not accept NaN`() {
        // then
        assert(!(Double.NaN isCloseTo Double.NaN))
        assert(!(Double.NaN isCloseTo 0.0))
        assert(!(0.0.isCloseTo(Double.NaN, tolerance = Double.POSITIVE_INFINITY)))
        assert(!(Vec2(0.0, Double.NaN) isCloseTo Vec2(0.0, Double.NaN)))
    }

    @Test
    fun `should accept only the same infinity`() {
        // then
        assert(Double.POSITIVE_INFINITY isCloseTo Double.POSITIVE_INFINITY)
        assert(Double.NEGATIVE_INFINITY isCloseTo Double.NEGATIVE_INFINITY)
        assert(!(Double.POSITIVE_INFINITY isCloseTo Double.NEGATIVE_INFINITY))
        assert(!(Double.POSITIVE_INFINITY isCloseTo Double.MAX_VALUE))
        assert(Double.POSITIVE_INFINITY.isCloseTo(Double.POSITIVE_INFINITY, tolerance = Double.POSITIVE_INFINITY))
        assert(!Double.POSITIVE_INFINITY.isCloseTo(Double.NEGATIVE_INFINITY, tolerance = Double.POSITIVE_INFINITY))
        assert(!Double.POSITIVE_INFINITY.isCloseTo(1.0, tolerance = Double.POSITIVE_INFINITY))
        assert(!1.0.isCloseTo(Double.NEGATIVE_INFINITY, tolerance = Double.POSITIVE_INFINITY))
        assert(1.0.isCloseTo(-1.0, tolerance = Double.POSITIVE_INFINITY))
    }

    @Test
    fun `should compare every component of Vec2`() {
        // given
        val v = Vec2(1.0)
        val axes = listOf(Vec2.UNIT_X, Vec2.UNIT_Y)

        // then
        assert(v isCloseTo v + 5e-10)
        assert(axes.none { v isCloseTo v + it * 2e-9 })
        assert(axes.all { v.isCloseTo(v + it * 0.25, tolerance = 0.25) })
        assert(axes.none { v.isCloseTo(v + it * 0.5, tolerance = 0.25) })
    }

    @Test
    fun `should compare every component of Vec3`() {
        // given
        val v = Vec3(1.0)
        val axes = listOf(Vec3.UNIT_X, Vec3.UNIT_Y, Vec3.UNIT_Z)

        // then
        assert(v isCloseTo v + 5e-10)
        assert(axes.none { v isCloseTo v + it * 2e-9 })
        assert(axes.all { v.isCloseTo(v + it * 0.25, tolerance = 0.25) })
        assert(axes.none { v.isCloseTo(v + it * 0.5, tolerance = 0.25) })
    }

    @Test
    fun `should compare every component of Vec4`() {
        // given
        val v = Vec4(1.0)
        val axes = listOf(Vec4.UNIT_X, Vec4.UNIT_Y, Vec4.UNIT_Z, Vec4.UNIT_W)

        // then
        assert(v isCloseTo v + 5e-10)
        assert(axes.none { v isCloseTo v + it * 2e-9 })
        assert(axes.all { v.isCloseTo(v + it * 0.25, tolerance = 0.25) })
        assert(axes.none { v.isCloseTo(v + it * 0.5, tolerance = 0.25) })
    }

    @Test
    fun `should compare every component of Mat2`() {
        // given
        val m = Mat2(1.0)
        val axes = listOf(Vec2.UNIT_X, Vec2.UNIT_Y)
        val units = axes.flatMap { axis ->
            listOf(
                Mat2(axis, Vec2.ZERO),
                Mat2(Vec2.ZERO, axis)
            )
        }

        // then
        assert(m isCloseTo m)
        assert(units.all { m isCloseTo m + it * 5e-10 })
        assert(units.none { m isCloseTo m + it * 2e-9 })
        assert(units.all { m.isCloseTo(m + it * 0.25, tolerance = 0.25) })
        assert(units.none { m.isCloseTo(m + it * 0.5, tolerance = 0.25) })
    }

    @Test
    fun `should compare every component of Mat3`() {
        // given
        val m = Mat3(1.0)
        val axes = listOf(Vec3.UNIT_X, Vec3.UNIT_Y, Vec3.UNIT_Z)
        val units = axes.flatMap { axis ->
            listOf(
                Mat3(axis, Vec3.ZERO, Vec3.ZERO),
                Mat3(Vec3.ZERO, axis, Vec3.ZERO),
                Mat3(Vec3.ZERO, Vec3.ZERO, axis)
            )
        }

        // then
        assert(m isCloseTo m)
        assert(units.all { m isCloseTo m + it * 5e-10 })
        assert(units.none { m isCloseTo m + it * 2e-9 })
        assert(units.all { m.isCloseTo(m + it * 0.25, tolerance = 0.25) })
        assert(units.none { m.isCloseTo(m + it * 0.5, tolerance = 0.25) })
    }

    @Test
    fun `should compare every component of Mat4`() {
        // given
        val m = Mat4(1.0)
        val axes = listOf(Vec4.UNIT_X, Vec4.UNIT_Y, Vec4.UNIT_Z, Vec4.UNIT_W)
        val units = axes.flatMap { axis ->
            listOf(
                Mat4(axis, Vec4.ZERO, Vec4.ZERO, Vec4.ZERO),
                Mat4(Vec4.ZERO, axis, Vec4.ZERO, Vec4.ZERO),
                Mat4(Vec4.ZERO, Vec4.ZERO, axis, Vec4.ZERO),
                Mat4(Vec4.ZERO, Vec4.ZERO, Vec4.ZERO, axis)
            )
        }

        // then
        assert(m isCloseTo m)
        assert(units.all { m isCloseTo m + it * 5e-10 })
        assert(units.none { m isCloseTo m + it * 2e-9 })
        assert(units.all { m.isCloseTo(m + it * 0.25, tolerance = 0.25) })
        assert(units.none { m.isCloseTo(m + it * 0.5, tolerance = 0.25) })
    }

}
