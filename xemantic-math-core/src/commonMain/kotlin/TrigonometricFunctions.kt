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

@file:Suppress("NOTHING_TO_INLINE") // see CLAUDE.md, it saves allocations

package com.xemantic.math

@PublishedApi
internal const val RADIANS_PER_DEGREE: Double = kotlin.math.PI / 180.0

@PublishedApi
internal const val DEGREES_PER_RADIAN: Double = 180.0 / kotlin.math.PI

/** Converts degrees to radians. */
public inline fun radians(x: Double): Double = x * RADIANS_PER_DEGREE

public inline fun radians(x: Vec2): Vec2 = x.map { radians(it) }

public inline fun radians(x: Vec3): Vec3 = x.map { radians(it) }

public inline fun radians(x: Vec4): Vec4 = x.map { radians(it) }

/** Converts radians to degrees. */
public inline fun degrees(x: Double): Double = x * DEGREES_PER_RADIAN

public inline fun degrees(x: Vec2): Vec2 = x.map { degrees(it) }

public inline fun degrees(x: Vec3): Vec3 = x.map { degrees(it) }

public inline fun degrees(x: Vec4): Vec4 = x.map { degrees(it) }

/** Sine of the angle [x] in radians. */
public inline fun sin(x: Vec2): Vec2 = x.map { kotlin.math.sin(it) }

public inline fun sin(x: Vec3): Vec3 = x.map { kotlin.math.sin(it) }

public inline fun sin(x: Vec4): Vec4 = x.map { kotlin.math.sin(it) }

/** Cosine of the angle [x] in radians. */
public inline fun cos(x: Vec2): Vec2 = x.map { kotlin.math.cos(it) }

public inline fun cos(x: Vec3): Vec3 = x.map { kotlin.math.cos(it) }

public inline fun cos(x: Vec4): Vec4 = x.map { kotlin.math.cos(it) }

/** Tangent of the angle [x] in radians. */
public inline fun tan(x: Vec2): Vec2 = x.map { kotlin.math.tan(it) }

public inline fun tan(x: Vec3): Vec3 = x.map { kotlin.math.tan(it) }

public inline fun tan(x: Vec4): Vec4 = x.map { kotlin.math.tan(it) }

/** Arc sine, in radians. */
public inline fun asin(x: Vec2): Vec2 = x.map { kotlin.math.asin(it) }

public inline fun asin(x: Vec3): Vec3 = x.map { kotlin.math.asin(it) }

public inline fun asin(x: Vec4): Vec4 = x.map { kotlin.math.asin(it) }

/** Arc cosine, in radians. */
public inline fun acos(x: Vec2): Vec2 = x.map { kotlin.math.acos(it) }

public inline fun acos(x: Vec3): Vec3 = x.map { kotlin.math.acos(it) }

public inline fun acos(x: Vec4): Vec4 = x.map { kotlin.math.acos(it) }

/** Arc tangent, in radians. */
public inline fun atan(x: Vec2): Vec2 = x.map { kotlin.math.atan(it) }

public inline fun atan(x: Vec3): Vec3 = x.map { kotlin.math.atan(it) }

public inline fun atan(x: Vec4): Vec4 = x.map { kotlin.math.atan(it) }

/** Angle of the vector `(x, y)` in radians, called `atan2` outside of GLSL. */
public inline fun atan(y: Double, x: Double): Double = kotlin.math.atan2(y, x)

public inline fun atan(y: Vec2, x: Vec2): Vec2 = y.zip(x) { l, r -> atan(l, r) }

public inline fun atan(y: Vec3, x: Vec3): Vec3 = y.zip(x) { l, r -> atan(l, r) }

public inline fun atan(y: Vec4, x: Vec4): Vec4 = y.zip(x) { l, r -> atan(l, r) }

/** Hyperbolic sine. */
public inline fun sinh(x: Vec2): Vec2 = x.map { kotlin.math.sinh(it) }

public inline fun sinh(x: Vec3): Vec3 = x.map { kotlin.math.sinh(it) }

public inline fun sinh(x: Vec4): Vec4 = x.map { kotlin.math.sinh(it) }

/** Hyperbolic cosine. */
public inline fun cosh(x: Vec2): Vec2 = x.map { kotlin.math.cosh(it) }

public inline fun cosh(x: Vec3): Vec3 = x.map { kotlin.math.cosh(it) }

public inline fun cosh(x: Vec4): Vec4 = x.map { kotlin.math.cosh(it) }

/** Hyperbolic tangent. */
public inline fun tanh(x: Vec2): Vec2 = x.map { kotlin.math.tanh(it) }

public inline fun tanh(x: Vec3): Vec3 = x.map { kotlin.math.tanh(it) }

public inline fun tanh(x: Vec4): Vec4 = x.map { kotlin.math.tanh(it) }

/** Inverse hyperbolic sine. */
public inline fun asinh(x: Vec2): Vec2 = x.map { kotlin.math.asinh(it) }

public inline fun asinh(x: Vec3): Vec3 = x.map { kotlin.math.asinh(it) }

public inline fun asinh(x: Vec4): Vec4 = x.map { kotlin.math.asinh(it) }

/** Inverse hyperbolic cosine. */
public inline fun acosh(x: Vec2): Vec2 = x.map { kotlin.math.acosh(it) }

public inline fun acosh(x: Vec3): Vec3 = x.map { kotlin.math.acosh(it) }

public inline fun acosh(x: Vec4): Vec4 = x.map { kotlin.math.acosh(it) }

/** Inverse hyperbolic tangent. */
public inline fun atanh(x: Vec2): Vec2 = x.map { kotlin.math.atanh(it) }

public inline fun atanh(x: Vec3): Vec3 = x.map { kotlin.math.atanh(it) }

public inline fun atanh(x: Vec4): Vec4 = x.map { kotlin.math.atanh(it) }
