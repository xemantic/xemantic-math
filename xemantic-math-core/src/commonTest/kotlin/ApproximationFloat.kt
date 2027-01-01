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

import kotlin.math.abs as absolute

private const val TOLERANCE = 1e-5f

/**
 * Compares with a tolerance, because the results of transcendental functions differ between
 * platforms, and because `Float` is a 64-bit number on JS.
 */
internal infix fun Float.isCloseTo(
    other: Float
): Boolean = absolute(this - other) <= TOLERANCE

internal infix fun Vec2f.isCloseTo(
    other: Vec2f
): Boolean = (x isCloseTo other.x) && (y isCloseTo other.y)

internal infix fun Vec3f.isCloseTo(
    other: Vec3f
): Boolean = (xy isCloseTo other.xy) && (z isCloseTo other.z)

internal infix fun Vec4f.isCloseTo(
    other: Vec4f
): Boolean = (xyz isCloseTo other.xyz) && (w isCloseTo other.w)

internal infix fun Mat3f.isCloseTo(
    other: Mat3f
): Boolean = (0..2).all { this[it] isCloseTo other[it] }

internal infix fun Mat4f.isCloseTo(
    other: Mat4f
): Boolean = (0..3).all { this[it] isCloseTo other[it] }
