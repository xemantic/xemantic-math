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

import com.xemantic.math.Mat2f
import com.xemantic.math.Mat3f
import com.xemantic.math.Mat4f
import com.xemantic.math.Vec2f
import com.xemantic.math.Vec3f
import com.xemantic.math.Vec4f
import kotlin.math.abs

private const val DEFAULT_TOLERANCE = 1e-5f

/**
 * Whether the numbers differ by at most `1e-5f`, which suits values around 1.
 *
 * Rounding makes most of the calculations inexact, and the functions like `sin()` differ between platforms.
 * For bigger numbers, or less exact calculations, specify the tolerance: `a.isCloseTo(b, tolerance = 1e-3)`.
 *
 * Vectors and matrices are compared component by component, each of them has to be close.
 * A `NaN` is not close to anything, not even to another `NaN`, and an infinity only to the same infinity,
 * whatever the tolerance.
 */
public infix fun Float.isCloseTo(
    other: Float
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

/** Whether the numbers differ by at most the [tolerance], which is absolute, and not relative to them. */
public fun Float.isCloseTo(
    other: Float,
    tolerance: Float
): Boolean = this == other // the difference of the same infinities is NaN
        || (abs(this - other) <= tolerance
        && isFinite() && other.isFinite()) // an infinite tolerance would accept an infinity

public infix fun Vec2f.isCloseTo(
    other: Vec2f
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Vec2f.isCloseTo(
    other: Vec2f,
    tolerance: Float
): Boolean = x.isCloseTo(other.x, tolerance)
        && y.isCloseTo(other.y, tolerance)

public infix fun Vec3f.isCloseTo(
    other: Vec3f
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Vec3f.isCloseTo(
    other: Vec3f,
    tolerance: Float
): Boolean = x.isCloseTo(other.x, tolerance)
        && y.isCloseTo(other.y, tolerance)
        && z.isCloseTo(other.z, tolerance)

public infix fun Vec4f.isCloseTo(
    other: Vec4f
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Vec4f.isCloseTo(
    other: Vec4f,
    tolerance: Float
): Boolean = x.isCloseTo(other.x, tolerance)
        && y.isCloseTo(other.y, tolerance)
        && z.isCloseTo(other.z, tolerance)
        && w.isCloseTo(other.w, tolerance)

public infix fun Mat2f.isCloseTo(
    other: Mat2f
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Mat2f.isCloseTo(
    other: Mat2f,
    tolerance: Float
): Boolean = (0..1).all { this[it].isCloseTo(other[it], tolerance) }

public infix fun Mat3f.isCloseTo(
    other: Mat3f
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Mat3f.isCloseTo(
    other: Mat3f,
    tolerance: Float
): Boolean = (0..2).all { this[it].isCloseTo(other[it], tolerance) }

public infix fun Mat4f.isCloseTo(
    other: Mat4f
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Mat4f.isCloseTo(
    other: Mat4f,
    tolerance: Float
): Boolean = (0..3).all { this[it].isCloseTo(other[it], tolerance) }
