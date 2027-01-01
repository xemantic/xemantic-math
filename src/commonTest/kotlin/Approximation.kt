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

private const val TOLERANCE = 1e-12

/**
 * Compares with a tolerance, because the results of transcendental functions differ between
 * platforms.
 */
internal infix fun Double.isCloseTo(
    other: Double
): Boolean = absolute(this - other) <= TOLERANCE

internal infix fun Vec2.isCloseTo(
    other: Vec2
): Boolean = (x isCloseTo other.x) && (y isCloseTo other.y)

internal infix fun Vec3.isCloseTo(
    other: Vec3
): Boolean = (xy isCloseTo other.xy) && (z isCloseTo other.z)

internal infix fun Vec4.isCloseTo(
    other: Vec4
): Boolean = (xyz isCloseTo other.xyz) && (w isCloseTo other.w)

internal infix fun Mat3.isCloseTo(
    other: Mat3
): Boolean = (0..2).all { this[it] isCloseTo other[it] }

internal infix fun Mat4.isCloseTo(
    other: Mat4
): Boolean = (0..3).all { this[it] isCloseTo other[it] }
