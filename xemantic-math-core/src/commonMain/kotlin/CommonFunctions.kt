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

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** Absolute value. */
public inline fun abs(x: Vec2): Vec2 = x.map { kotlin.math.abs(it) }

public inline fun abs(x: Vec3): Vec3 = x.map { kotlin.math.abs(it) }

public inline fun abs(x: Vec4): Vec4 = x.map { kotlin.math.abs(it) }

/** Returns -1, 0 or 1, depending on the sign of [x]. */
public inline fun sign(x: Vec2): Vec2 = x.map { kotlin.math.sign(it) }

public inline fun sign(x: Vec3): Vec3 = x.map { kotlin.math.sign(it) }

public inline fun sign(x: Vec4): Vec4 = x.map { kotlin.math.sign(it) }

/** Rounds towards negative infinity. */
public inline fun floor(x: Vec2): Vec2 = x.map { floor(it) }

public inline fun floor(x: Vec3): Vec3 = x.map { floor(it) }

public inline fun floor(x: Vec4): Vec4 = x.map { floor(it) }

/** Rounds towards positive infinity. */
public inline fun ceil(x: Vec2): Vec2 = x.map { kotlin.math.ceil(it) }

public inline fun ceil(x: Vec3): Vec3 = x.map { kotlin.math.ceil(it) }

public inline fun ceil(x: Vec4): Vec4 = x.map { kotlin.math.ceil(it) }

/** Rounds towards zero. */
public inline fun trunc(x: Double): Double = kotlin.math.truncate(x)

public inline fun trunc(x: Vec2): Vec2 = x.map { trunc(it) }

public inline fun trunc(x: Vec3): Vec3 = x.map { trunc(it) }

public inline fun trunc(x: Vec4): Vec4 = x.map { trunc(it) }

/** Rounds to the nearest integer. A half goes to the even one here, while in GLSL it is up to the GPU. */
public inline fun round(x: Vec2): Vec2 = x.map { kotlin.math.round(it) }

public inline fun round(x: Vec3): Vec3 = x.map { kotlin.math.round(it) }

public inline fun round(x: Vec4): Vec4 = x.map { kotlin.math.round(it) }

/** Rounds to the nearest integer, a half goes to the even one, also on the GPU. */
public inline fun roundEven(x: Double): Double = kotlin.math.round(x)

public inline fun roundEven(x: Vec2): Vec2 = x.map { roundEven(it) }

public inline fun roundEven(x: Vec3): Vec3 = x.map { roundEven(it) }

public inline fun roundEven(x: Vec4): Vec4 = x.map { roundEven(it) }

/**
 * Fractional part, `x - floor(x)`, never negative.
 *
 * As in GLSL, the result is exactly 1 for a tiny negative [x], like `-1e-17`, because the subtraction rounds up.
 * It is not capped below 1 on purpose: OpenGL and Vulkan do not cap it either (Metal does),
 * so a shader has to handle 1, and debugging it in Kotlin should show that.
 */
public inline fun fract(x: Double): Double = x - floor(x)

public inline fun fract(x: Vec2): Vec2 = x.map { fract(it) }

public inline fun fract(x: Vec3): Vec3 = x.map { fract(it) }

public inline fun fract(x: Vec4): Vec4 = x.map { fract(it) }

/** `x - y * floor(x / y)`, takes the sign of [y], unlike the `%` operator of Kotlin. */
public inline fun mod(x: Double, y: Double): Double = x - y * floor(x / y)

public inline fun mod(x: Vec2, y: Vec2): Vec2 = x.zip(y) { l, r -> mod(l, r) }

public inline fun mod(x: Vec2, y: Double): Vec2 = x.map { mod(it, y) }

public inline fun mod(x: Vec3, y: Vec3): Vec3 = x.zip(y) { l, r -> mod(l, r) }

public inline fun mod(x: Vec3, y: Double): Vec3 = x.map { mod(it, y) }

public inline fun mod(x: Vec4, y: Vec4): Vec4 = x.zip(y) { l, r -> mod(l, r) }

public inline fun mod(x: Vec4, y: Double): Vec4 = x.map { mod(it, y) }

/** Returns the lesser value. */
public inline fun min(x: Vec2, y: Vec2): Vec2 = x.zip(y) { l, r -> min(l, r) }

public inline fun min(x: Vec2, y: Double): Vec2 = x.map { min(it, y) }

public inline fun min(x: Vec3, y: Vec3): Vec3 = x.zip(y) { l, r -> min(l, r) }

public inline fun min(x: Vec3, y: Double): Vec3 = x.map { min(it, y) }

public inline fun min(x: Vec4, y: Vec4): Vec4 = x.zip(y) { l, r -> min(l, r) }

public inline fun min(x: Vec4, y: Double): Vec4 = x.map { min(it, y) }

/** Returns the greater value. */
public inline fun max(x: Vec2, y: Vec2): Vec2 = x.zip(y) { l, r -> max(l, r) }

public inline fun max(x: Vec2, y: Double): Vec2 = x.map { max(it, y) }

public inline fun max(x: Vec3, y: Vec3): Vec3 = x.zip(y) { l, r -> max(l, r) }

public inline fun max(x: Vec3, y: Double): Vec3 = x.map { max(it, y) }

public inline fun max(x: Vec4, y: Vec4): Vec4 = x.zip(y) { l, r -> max(l, r) }

public inline fun max(x: Vec4, y: Double): Vec4 = x.map { max(it, y) }

/** Constrains [x] to the range from [minVal] to [maxVal]. */
public inline fun clamp(x: Double, minVal: Double, maxVal: Double): Double = min(max(x, minVal), maxVal)

public inline fun clamp(x: Vec2, minVal: Vec2, maxVal: Vec2): Vec2 = Vec2(
    clamp(x.x, minVal.x, maxVal.x),
    clamp(x.y, minVal.y, maxVal.y)
)

public inline fun clamp(x: Vec2, minVal: Double, maxVal: Double): Vec2 = x.map { clamp(it, minVal, maxVal) }

public inline fun clamp(x: Vec3, minVal: Vec3, maxVal: Vec3): Vec3 = Vec3(
    clamp(x.x, minVal.x, maxVal.x),
    clamp(x.y, minVal.y, maxVal.y),
    clamp(x.z, minVal.z, maxVal.z)
)

public inline fun clamp(x: Vec3, minVal: Double, maxVal: Double): Vec3 = x.map { clamp(it, minVal, maxVal) }

public inline fun clamp(x: Vec4, minVal: Vec4, maxVal: Vec4): Vec4 = Vec4(
    clamp(x.x, minVal.x, maxVal.x),
    clamp(x.y, minVal.y, maxVal.y),
    clamp(x.z, minVal.z, maxVal.z),
    clamp(x.w, minVal.w, maxVal.w)
)

public inline fun clamp(x: Vec4, minVal: Double, maxVal: Double): Vec4 = x.map { clamp(it, minVal, maxVal) }

/** Interpolates linearly from [x] to [y], as [a] goes from 0 to 1. */
public inline fun mix(x: Double, y: Double, a: Double): Double = x * (1.0 - a) + y * a

public inline fun mix(x: Vec2, y: Vec2, a: Vec2): Vec2 = Vec2(
    mix(x.x, y.x, a.x),
    mix(x.y, y.y, a.y)
)

public inline fun mix(x: Vec2, y: Vec2, a: Double): Vec2 = x.zip(y) { l, r -> mix(l, r, a) }

public inline fun mix(x: Vec3, y: Vec3, a: Vec3): Vec3 = Vec3(
    mix(x.x, y.x, a.x),
    mix(x.y, y.y, a.y),
    mix(x.z, y.z, a.z)
)

public inline fun mix(x: Vec3, y: Vec3, a: Double): Vec3 = x.zip(y) { l, r -> mix(l, r, a) }

public inline fun mix(x: Vec4, y: Vec4, a: Vec4): Vec4 = Vec4(
    mix(x.x, y.x, a.x),
    mix(x.y, y.y, a.y),
    mix(x.z, y.z, a.z),
    mix(x.w, y.w, a.w)
)

public inline fun mix(x: Vec4, y: Vec4, a: Double): Vec4 = x.zip(y) { l, r -> mix(l, r, a) }

/** Returns 0 if [x] is less than [edge], 1 otherwise. */
public inline fun step(edge: Double, x: Double): Double = if (x < edge) 0.0 else 1.0

public inline fun step(edge: Vec2, x: Vec2): Vec2 = edge.zip(x) { l, r -> step(l, r) }

public inline fun step(edge: Double, x: Vec2): Vec2 = x.map { step(edge, it) }

public inline fun step(edge: Vec3, x: Vec3): Vec3 = edge.zip(x) { l, r -> step(l, r) }

public inline fun step(edge: Double, x: Vec3): Vec3 = x.map { step(edge, it) }

public inline fun step(edge: Vec4, x: Vec4): Vec4 = edge.zip(x) { l, r -> step(l, r) }

public inline fun step(edge: Double, x: Vec4): Vec4 = x.map { step(edge, it) }

/** Hermite interpolation from 0 to 1, as [x] goes from [edge0] to [edge1]. */
public inline fun smoothstep(edge0: Double, edge1: Double, x: Double): Double {
    val t = clamp((x - edge0) / (edge1 - edge0), 0.0, 1.0)
    return t * t * (3.0 - 2.0 * t)
}

public inline fun smoothstep(edge0: Vec2, edge1: Vec2, x: Vec2): Vec2 = Vec2(
    smoothstep(edge0.x, edge1.x, x.x),
    smoothstep(edge0.y, edge1.y, x.y)
)

public inline fun smoothstep(edge0: Double, edge1: Double, x: Vec2): Vec2 = x.map { smoothstep(edge0, edge1, it) }

public inline fun smoothstep(edge0: Vec3, edge1: Vec3, x: Vec3): Vec3 = Vec3(
    smoothstep(edge0.x, edge1.x, x.x),
    smoothstep(edge0.y, edge1.y, x.y),
    smoothstep(edge0.z, edge1.z, x.z)
)

public inline fun smoothstep(edge0: Double, edge1: Double, x: Vec3): Vec3 = x.map { smoothstep(edge0, edge1, it) }

public inline fun smoothstep(edge0: Vec4, edge1: Vec4, x: Vec4): Vec4 = Vec4(
    smoothstep(edge0.x, edge1.x, x.x),
    smoothstep(edge0.y, edge1.y, x.y),
    smoothstep(edge0.z, edge1.z, x.z),
    smoothstep(edge0.w, edge1.w, x.w)
)

public inline fun smoothstep(edge0: Double, edge1: Double, x: Vec4): Vec4 = x.map { smoothstep(edge0, edge1, it) }
