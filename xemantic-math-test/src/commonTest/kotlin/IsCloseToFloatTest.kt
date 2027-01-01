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
import com.xemantic.math.Mat2f
import com.xemantic.math.Mat3f
import com.xemantic.math.Mat4f
import com.xemantic.math.Vec2f
import com.xemantic.math.Vec3f
import com.xemantic.math.Vec4f
import kotlin.test.Test

class IsCloseToFloatTest {

    @Test
    fun `should accept a difference within the default tolerance`() {
        // then
        assert(1.0f isCloseTo 1.0f)
        assert(1.0f isCloseTo 1.0f + 5e-6f)
        assert(1.0f isCloseTo 1.0f - 5e-6f)
        assert(!(1.0f isCloseTo 1.0f + 2e-5f))
        assert(!(1.0f isCloseTo 1.0f - 2e-5f))
    }

    @Test
    fun `should accept a difference within the given tolerance`() {
        // then
        assert(300.0f.isCloseTo(300.25f, tolerance = 0.25f))
        assert(!300.0f.isCloseTo(300.5f, tolerance = 0.25f))
        assert(300.0f.isCloseTo(300.0f, tolerance = 0.0f))
    }

    @Test
    fun `should not accept NaN`() {
        // then
        assert(!(Float.NaN isCloseTo Float.NaN))
        assert(!(Float.NaN isCloseTo 0.0f))
        assert(!(0.0f.isCloseTo(Float.NaN, tolerance = Float.POSITIVE_INFINITY)))
        assert(!(Vec2f(0.0f, Float.NaN) isCloseTo Vec2f(0.0f, Float.NaN)))
    }

    @Test
    fun `should accept only the same infinity`() {
        // then
        assert(Float.POSITIVE_INFINITY isCloseTo Float.POSITIVE_INFINITY)
        assert(Float.NEGATIVE_INFINITY isCloseTo Float.NEGATIVE_INFINITY)
        assert(!(Float.POSITIVE_INFINITY isCloseTo Float.NEGATIVE_INFINITY))
        assert(!(Float.POSITIVE_INFINITY isCloseTo Float.MAX_VALUE))
        assert(Float.POSITIVE_INFINITY.isCloseTo(Float.POSITIVE_INFINITY, tolerance = Float.POSITIVE_INFINITY))
        assert(!Float.POSITIVE_INFINITY.isCloseTo(Float.NEGATIVE_INFINITY, tolerance = Float.POSITIVE_INFINITY))
        assert(!Float.POSITIVE_INFINITY.isCloseTo(1f, tolerance = Float.POSITIVE_INFINITY))
        assert(!1f.isCloseTo(Float.NEGATIVE_INFINITY, tolerance = Float.POSITIVE_INFINITY))
        assert(1f.isCloseTo(-1f, tolerance = Float.POSITIVE_INFINITY))
    }

    @Test
    fun `should compare every component of Vec2f`() {
        // given
        val v = Vec2f(1.0f)
        val axes = listOf(Vec2f.UNIT_X, Vec2f.UNIT_Y)

        // then
        assert(v isCloseTo v + 5e-6f)
        assert(axes.none { v isCloseTo v + it * 2e-5f })
        assert(axes.all { v.isCloseTo(v + it * 0.25f, tolerance = 0.25f) })
        assert(axes.none { v.isCloseTo(v + it * 0.5f, tolerance = 0.25f) })
    }

    @Test
    fun `should compare every component of Vec3f`() {
        // given
        val v = Vec3f(1.0f)
        val axes = listOf(Vec3f.UNIT_X, Vec3f.UNIT_Y, Vec3f.UNIT_Z)

        // then
        assert(v isCloseTo v + 5e-6f)
        assert(axes.none { v isCloseTo v + it * 2e-5f })
        assert(axes.all { v.isCloseTo(v + it * 0.25f, tolerance = 0.25f) })
        assert(axes.none { v.isCloseTo(v + it * 0.5f, tolerance = 0.25f) })
    }

    @Test
    fun `should compare every component of Vec4f`() {
        // given
        val v = Vec4f(1.0f)
        val axes = listOf(Vec4f.UNIT_X, Vec4f.UNIT_Y, Vec4f.UNIT_Z, Vec4f.UNIT_W)

        // then
        assert(v isCloseTo v + 5e-6f)
        assert(axes.none { v isCloseTo v + it * 2e-5f })
        assert(axes.all { v.isCloseTo(v + it * 0.25f, tolerance = 0.25f) })
        assert(axes.none { v.isCloseTo(v + it * 0.5f, tolerance = 0.25f) })
    }

    @Test
    fun `should compare every component of Mat2f`() {
        // given
        val m = Mat2f(1f)
        val axes = listOf(Vec2f.UNIT_X, Vec2f.UNIT_Y)
        val units = axes.flatMap { axis ->
            listOf(
                Mat2f(axis, Vec2f.ZERO),
                Mat2f(Vec2f.ZERO, axis)
            )
        }

        // then
        assert(m isCloseTo m)
        assert(units.all { m isCloseTo m + it * 5e-6f })
        assert(units.none { m isCloseTo m + it * 2e-5f })
        assert(units.all { m.isCloseTo(m + it * 0.25f, tolerance = 0.25f) })
        assert(units.none { m.isCloseTo(m + it * 0.5f, tolerance = 0.25f) })
    }

    @Test
    fun `should compare every component of Mat3f`() {
        // given
        val m = Mat3f(1.0f)
        val axes = listOf(Vec3f.UNIT_X, Vec3f.UNIT_Y, Vec3f.UNIT_Z)
        val units = axes.flatMap { axis ->
            listOf(
                Mat3f(axis, Vec3f.ZERO, Vec3f.ZERO),
                Mat3f(Vec3f.ZERO, axis, Vec3f.ZERO),
                Mat3f(Vec3f.ZERO, Vec3f.ZERO, axis)
            )
        }

        // then
        assert(m isCloseTo m)
        assert(units.all { m isCloseTo m + it * 5e-6f })
        assert(units.none { m isCloseTo m + it * 2e-5f })
        assert(units.all { m.isCloseTo(m + it * 0.25f, tolerance = 0.25f) })
        assert(units.none { m.isCloseTo(m + it * 0.5f, tolerance = 0.25f) })
    }

    @Test
    fun `should compare every component of Mat4f`() {
        // given
        val m = Mat4f(1.0f)
        val axes = listOf(Vec4f.UNIT_X, Vec4f.UNIT_Y, Vec4f.UNIT_Z, Vec4f.UNIT_W)
        val units = axes.flatMap { axis ->
            listOf(
                Mat4f(axis, Vec4f.ZERO, Vec4f.ZERO, Vec4f.ZERO),
                Mat4f(Vec4f.ZERO, axis, Vec4f.ZERO, Vec4f.ZERO),
                Mat4f(Vec4f.ZERO, Vec4f.ZERO, axis, Vec4f.ZERO),
                Mat4f(Vec4f.ZERO, Vec4f.ZERO, Vec4f.ZERO, axis)
            )
        }

        // then
        assert(m isCloseTo m)
        assert(units.all { m isCloseTo m + it * 5e-6f })
        assert(units.none { m isCloseTo m + it * 2e-5f })
        assert(units.all { m.isCloseTo(m + it * 0.25f, tolerance = 0.25f) })
        assert(units.none { m.isCloseTo(m + it * 0.5f, tolerance = 0.25f) })
    }

}
