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

import com.xemantic.math.Mat2
import com.xemantic.math.Mat3
import com.xemantic.math.Mat4
import com.xemantic.math.Vec2
import com.xemantic.math.Vec3
import com.xemantic.math.Vec4
import kotlin.math.abs

private const val DEFAULT_TOLERANCE = 1e-9

/**
 * Whether the numbers differ by at most `1e-9`, which suits values around 1.
 *
 * Rounding makes most of the calculations inexact, and the functions like `sin()` differ between platforms.
 * For bigger numbers, or less exact calculations, specify the tolerance: `a.isCloseTo(b, tolerance = 1e-3)`.
 *
 * Vectors and matrices are compared component by component, each of them has to be close.
 * A `NaN` is not close to anything, not even to another `NaN`, and an infinity only to the same infinity,
 * whatever the tolerance.
 */
public infix fun Double.isCloseTo(
    other: Double
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

/** Whether the numbers differ by at most the [tolerance], which is absolute, and not relative to them. */
public fun Double.isCloseTo(
    other: Double,
    tolerance: Double
): Boolean = this == other // the difference of the same infinities is NaN
        || (abs(this - other) <= tolerance
        && isFinite() && other.isFinite()) // an infinite tolerance would accept an infinity

public infix fun Vec2.isCloseTo(
    other: Vec2
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Vec2.isCloseTo(
    other: Vec2,
    tolerance: Double
): Boolean = x.isCloseTo(other.x, tolerance)
        && y.isCloseTo(other.y, tolerance)

public infix fun Vec3.isCloseTo(
    other: Vec3
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Vec3.isCloseTo(
    other: Vec3,
    tolerance: Double
): Boolean = x.isCloseTo(other.x, tolerance)
        && y.isCloseTo(other.y, tolerance)
        && z.isCloseTo(other.z, tolerance)

public infix fun Vec4.isCloseTo(
    other: Vec4
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Vec4.isCloseTo(
    other: Vec4,
    tolerance: Double
): Boolean = x.isCloseTo(other.x, tolerance)
        && y.isCloseTo(other.y, tolerance)
        && z.isCloseTo(other.z, tolerance)
        && w.isCloseTo(other.w, tolerance)

public infix fun Mat2.isCloseTo(
    other: Mat2
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Mat2.isCloseTo(
    other: Mat2,
    tolerance: Double
): Boolean = (0..1).all { this[it].isCloseTo(other[it], tolerance) }

public infix fun Mat3.isCloseTo(
    other: Mat3
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Mat3.isCloseTo(
    other: Mat3,
    tolerance: Double
): Boolean = (0..2).all { this[it].isCloseTo(other[it], tolerance) }

public infix fun Mat4.isCloseTo(
    other: Mat4
): Boolean = isCloseTo(other, DEFAULT_TOLERANCE)

public fun Mat4.isCloseTo(
    other: Mat4,
    tolerance: Double
): Boolean = (0..3).all { this[it].isCloseTo(other[it], tolerance) }
