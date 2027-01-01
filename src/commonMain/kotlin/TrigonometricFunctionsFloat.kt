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

// calculated as Double and rounded once, dividing a Float PI makes DEGREES_PER_RADIAN_FLOAT less accurate
@PublishedApi
internal const val RADIANS_PER_DEGREE_FLOAT: Float = (kotlin.math.PI / 180.0).toFloat()

@PublishedApi
internal const val DEGREES_PER_RADIAN_FLOAT: Float = (180.0 / kotlin.math.PI).toFloat()

/** Converts degrees to radians. */
public inline fun radians(x: Float): Float = x * RADIANS_PER_DEGREE_FLOAT

public inline fun radians(x: Vec2f): Vec2f = x.map { radians(it) }

public inline fun radians(x: Vec3f): Vec3f = x.map { radians(it) }

public inline fun radians(x: Vec4f): Vec4f = x.map { radians(it) }

/** Converts radians to degrees. */
public inline fun degrees(x: Float): Float = x * DEGREES_PER_RADIAN_FLOAT

public inline fun degrees(x: Vec2f): Vec2f = x.map { degrees(it) }

public inline fun degrees(x: Vec3f): Vec3f = x.map { degrees(it) }

public inline fun degrees(x: Vec4f): Vec4f = x.map { degrees(it) }

/** Sine of the angle [x] in radians. */
public inline fun sin(x: Vec2f): Vec2f = x.map { kotlin.math.sin(it) }

public inline fun sin(x: Vec3f): Vec3f = x.map { kotlin.math.sin(it) }

public inline fun sin(x: Vec4f): Vec4f = x.map { kotlin.math.sin(it) }

/** Cosine of the angle [x] in radians. */
public inline fun cos(x: Vec2f): Vec2f = x.map { kotlin.math.cos(it) }

public inline fun cos(x: Vec3f): Vec3f = x.map { kotlin.math.cos(it) }

public inline fun cos(x: Vec4f): Vec4f = x.map { kotlin.math.cos(it) }

/** Tangent of the angle [x] in radians. */
public inline fun tan(x: Vec2f): Vec2f = x.map { kotlin.math.tan(it) }

public inline fun tan(x: Vec3f): Vec3f = x.map { kotlin.math.tan(it) }

public inline fun tan(x: Vec4f): Vec4f = x.map { kotlin.math.tan(it) }

/** Arc sine, in radians. */
public inline fun asin(x: Vec2f): Vec2f = x.map { kotlin.math.asin(it) }

public inline fun asin(x: Vec3f): Vec3f = x.map { kotlin.math.asin(it) }

public inline fun asin(x: Vec4f): Vec4f = x.map { kotlin.math.asin(it) }

/** Arc cosine, in radians. */
public inline fun acos(x: Vec2f): Vec2f = x.map { kotlin.math.acos(it) }

public inline fun acos(x: Vec3f): Vec3f = x.map { kotlin.math.acos(it) }

public inline fun acos(x: Vec4f): Vec4f = x.map { kotlin.math.acos(it) }

/** Arc tangent, in radians. */
public inline fun atan(x: Vec2f): Vec2f = x.map { kotlin.math.atan(it) }

public inline fun atan(x: Vec3f): Vec3f = x.map { kotlin.math.atan(it) }

public inline fun atan(x: Vec4f): Vec4f = x.map { kotlin.math.atan(it) }

/** Angle of the vector `(x, y)` in radians, called `atan2` outside of GLSL. */
public inline fun atan(y: Float, x: Float): Float = kotlin.math.atan2(y, x)

public inline fun atan(y: Vec2f, x: Vec2f): Vec2f = y.zip(x) { l, r -> atan(l, r) }

public inline fun atan(y: Vec3f, x: Vec3f): Vec3f = y.zip(x) { l, r -> atan(l, r) }

public inline fun atan(y: Vec4f, x: Vec4f): Vec4f = y.zip(x) { l, r -> atan(l, r) }

/** Hyperbolic sine. */
public inline fun sinh(x: Vec2f): Vec2f = x.map { kotlin.math.sinh(it) }

public inline fun sinh(x: Vec3f): Vec3f = x.map { kotlin.math.sinh(it) }

public inline fun sinh(x: Vec4f): Vec4f = x.map { kotlin.math.sinh(it) }

/** Hyperbolic cosine. */
public inline fun cosh(x: Vec2f): Vec2f = x.map { kotlin.math.cosh(it) }

public inline fun cosh(x: Vec3f): Vec3f = x.map { kotlin.math.cosh(it) }

public inline fun cosh(x: Vec4f): Vec4f = x.map { kotlin.math.cosh(it) }

/** Hyperbolic tangent. */
public inline fun tanh(x: Vec2f): Vec2f = x.map { kotlin.math.tanh(it) }

public inline fun tanh(x: Vec3f): Vec3f = x.map { kotlin.math.tanh(it) }

public inline fun tanh(x: Vec4f): Vec4f = x.map { kotlin.math.tanh(it) }

/** Inverse hyperbolic sine. */
public inline fun asinh(x: Vec2f): Vec2f = x.map { kotlin.math.asinh(it) }

public inline fun asinh(x: Vec3f): Vec3f = x.map { kotlin.math.asinh(it) }

public inline fun asinh(x: Vec4f): Vec4f = x.map { kotlin.math.asinh(it) }

/** Inverse hyperbolic cosine. */
public inline fun acosh(x: Vec2f): Vec2f = x.map { kotlin.math.acosh(it) }

public inline fun acosh(x: Vec3f): Vec3f = x.map { kotlin.math.acosh(it) }

public inline fun acosh(x: Vec4f): Vec4f = x.map { kotlin.math.acosh(it) }

/** Inverse hyperbolic tangent. */
public inline fun atanh(x: Vec2f): Vec2f = x.map { kotlin.math.atanh(it) }

public inline fun atanh(x: Vec3f): Vec3f = x.map { kotlin.math.atanh(it) }

public inline fun atanh(x: Vec4f): Vec4f = x.map { kotlin.math.atanh(it) }
