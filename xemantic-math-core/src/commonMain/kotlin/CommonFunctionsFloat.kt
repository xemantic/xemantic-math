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
public inline fun abs(x: Vec2f): Vec2f = x.map { kotlin.math.abs(it) }

public inline fun abs(x: Vec3f): Vec3f = x.map { kotlin.math.abs(it) }

public inline fun abs(x: Vec4f): Vec4f = x.map { kotlin.math.abs(it) }

/** Returns -1, 0 or 1, depending on the sign of [x]. */
public inline fun sign(x: Vec2f): Vec2f = x.map { kotlin.math.sign(it) }

public inline fun sign(x: Vec3f): Vec3f = x.map { kotlin.math.sign(it) }

public inline fun sign(x: Vec4f): Vec4f = x.map { kotlin.math.sign(it) }

/** Rounds towards negative infinity. */
public inline fun floor(x: Vec2f): Vec2f = x.map { floor(it) }

public inline fun floor(x: Vec3f): Vec3f = x.map { floor(it) }

public inline fun floor(x: Vec4f): Vec4f = x.map { floor(it) }

/** Rounds towards positive infinity. */
public inline fun ceil(x: Vec2f): Vec2f = x.map { kotlin.math.ceil(it) }

public inline fun ceil(x: Vec3f): Vec3f = x.map { kotlin.math.ceil(it) }

public inline fun ceil(x: Vec4f): Vec4f = x.map { kotlin.math.ceil(it) }

/** Rounds towards zero. */
public inline fun trunc(x: Float): Float = kotlin.math.truncate(x)

public inline fun trunc(x: Vec2f): Vec2f = x.map { trunc(it) }

public inline fun trunc(x: Vec3f): Vec3f = x.map { trunc(it) }

public inline fun trunc(x: Vec4f): Vec4f = x.map { trunc(it) }

/** Rounds to the nearest integer. A half goes to the even one here, while in GLSL it is up to the GPU. */
public inline fun round(x: Vec2f): Vec2f = x.map { kotlin.math.round(it) }

public inline fun round(x: Vec3f): Vec3f = x.map { kotlin.math.round(it) }

public inline fun round(x: Vec4f): Vec4f = x.map { kotlin.math.round(it) }

/** Rounds to the nearest integer, a half goes to the even one, also on the GPU. */
public inline fun roundEven(x: Float): Float = kotlin.math.round(x)

public inline fun roundEven(x: Vec2f): Vec2f = x.map { roundEven(it) }

public inline fun roundEven(x: Vec3f): Vec3f = x.map { roundEven(it) }

public inline fun roundEven(x: Vec4f): Vec4f = x.map { roundEven(it) }

/**
 * Fractional part, `x - floor(x)`, never negative.
 *
 * As in GLSL, the result is exactly 1 for a tiny negative [x], like `-1e-8f`, because the subtraction rounds up.
 * It is not capped below 1 on purpose: OpenGL and Vulkan do not cap it either (Metal does),
 * so a shader has to handle 1, and debugging it in Kotlin should show that.
 * On JS a `Float` has 64 bits, so there it takes an [x] as tiny as `-1e-17f`.
 */
public inline fun fract(x: Float): Float = x - floor(x)

public inline fun fract(x: Vec2f): Vec2f = x.map { fract(it) }

public inline fun fract(x: Vec3f): Vec3f = x.map { fract(it) }

public inline fun fract(x: Vec4f): Vec4f = x.map { fract(it) }

/** `x - y * floor(x / y)`, takes the sign of [y], unlike the `%` operator of Kotlin. */
public inline fun mod(x: Float, y: Float): Float = x - y * floor(x / y)

public inline fun mod(x: Vec2f, y: Vec2f): Vec2f = x.zip(y) { l, r -> mod(l, r) }

public inline fun mod(x: Vec2f, y: Float): Vec2f = x.map { mod(it, y) }

public inline fun mod(x: Vec3f, y: Vec3f): Vec3f = x.zip(y) { l, r -> mod(l, r) }

public inline fun mod(x: Vec3f, y: Float): Vec3f = x.map { mod(it, y) }

public inline fun mod(x: Vec4f, y: Vec4f): Vec4f = x.zip(y) { l, r -> mod(l, r) }

public inline fun mod(x: Vec4f, y: Float): Vec4f = x.map { mod(it, y) }

/** Returns the lesser value. */
public inline fun min(x: Vec2f, y: Vec2f): Vec2f = x.zip(y) { l, r -> min(l, r) }

public inline fun min(x: Vec2f, y: Float): Vec2f = x.map { min(it, y) }

public inline fun min(x: Vec3f, y: Vec3f): Vec3f = x.zip(y) { l, r -> min(l, r) }

public inline fun min(x: Vec3f, y: Float): Vec3f = x.map { min(it, y) }

public inline fun min(x: Vec4f, y: Vec4f): Vec4f = x.zip(y) { l, r -> min(l, r) }

public inline fun min(x: Vec4f, y: Float): Vec4f = x.map { min(it, y) }

/** Returns the greater value. */
public inline fun max(x: Vec2f, y: Vec2f): Vec2f = x.zip(y) { l, r -> max(l, r) }

public inline fun max(x: Vec2f, y: Float): Vec2f = x.map { max(it, y) }

public inline fun max(x: Vec3f, y: Vec3f): Vec3f = x.zip(y) { l, r -> max(l, r) }

public inline fun max(x: Vec3f, y: Float): Vec3f = x.map { max(it, y) }

public inline fun max(x: Vec4f, y: Vec4f): Vec4f = x.zip(y) { l, r -> max(l, r) }

public inline fun max(x: Vec4f, y: Float): Vec4f = x.map { max(it, y) }

/** Constrains [x] to the range from [minVal] to [maxVal]. */
public inline fun clamp(x: Float, minVal: Float, maxVal: Float): Float = min(max(x, minVal), maxVal)

public inline fun clamp(x: Vec2f, minVal: Vec2f, maxVal: Vec2f): Vec2f = Vec2f(
    clamp(x.x, minVal.x, maxVal.x),
    clamp(x.y, minVal.y, maxVal.y)
)

public inline fun clamp(x: Vec2f, minVal: Float, maxVal: Float): Vec2f = x.map { clamp(it, minVal, maxVal) }

public inline fun clamp(x: Vec3f, minVal: Vec3f, maxVal: Vec3f): Vec3f = Vec3f(
    clamp(x.x, minVal.x, maxVal.x),
    clamp(x.y, minVal.y, maxVal.y),
    clamp(x.z, minVal.z, maxVal.z)
)

public inline fun clamp(x: Vec3f, minVal: Float, maxVal: Float): Vec3f = x.map { clamp(it, minVal, maxVal) }

public inline fun clamp(x: Vec4f, minVal: Vec4f, maxVal: Vec4f): Vec4f = Vec4f(
    clamp(x.x, minVal.x, maxVal.x),
    clamp(x.y, minVal.y, maxVal.y),
    clamp(x.z, minVal.z, maxVal.z),
    clamp(x.w, minVal.w, maxVal.w)
)

public inline fun clamp(x: Vec4f, minVal: Float, maxVal: Float): Vec4f = x.map { clamp(it, minVal, maxVal) }

/** Interpolates linearly from [x] to [y], as [a] goes from 0 to 1. */
public inline fun mix(x: Float, y: Float, a: Float): Float = x * (1f - a) + y * a

public inline fun mix(x: Vec2f, y: Vec2f, a: Vec2f): Vec2f = Vec2f(
    mix(x.x, y.x, a.x),
    mix(x.y, y.y, a.y)
)

public inline fun mix(x: Vec2f, y: Vec2f, a: Float): Vec2f = x.zip(y) { l, r -> mix(l, r, a) }

public inline fun mix(x: Vec3f, y: Vec3f, a: Vec3f): Vec3f = Vec3f(
    mix(x.x, y.x, a.x),
    mix(x.y, y.y, a.y),
    mix(x.z, y.z, a.z)
)

public inline fun mix(x: Vec3f, y: Vec3f, a: Float): Vec3f = x.zip(y) { l, r -> mix(l, r, a) }

public inline fun mix(x: Vec4f, y: Vec4f, a: Vec4f): Vec4f = Vec4f(
    mix(x.x, y.x, a.x),
    mix(x.y, y.y, a.y),
    mix(x.z, y.z, a.z),
    mix(x.w, y.w, a.w)
)

public inline fun mix(x: Vec4f, y: Vec4f, a: Float): Vec4f = x.zip(y) { l, r -> mix(l, r, a) }

/** Returns 0 if [x] is less than [edge], 1 otherwise. */
public inline fun step(edge: Float, x: Float): Float = if (x < edge) 0f else 1f

public inline fun step(edge: Vec2f, x: Vec2f): Vec2f = edge.zip(x) { l, r -> step(l, r) }

public inline fun step(edge: Float, x: Vec2f): Vec2f = x.map { step(edge, it) }

public inline fun step(edge: Vec3f, x: Vec3f): Vec3f = edge.zip(x) { l, r -> step(l, r) }

public inline fun step(edge: Float, x: Vec3f): Vec3f = x.map { step(edge, it) }

public inline fun step(edge: Vec4f, x: Vec4f): Vec4f = edge.zip(x) { l, r -> step(l, r) }

public inline fun step(edge: Float, x: Vec4f): Vec4f = x.map { step(edge, it) }

/** Hermite interpolation from 0 to 1, as [x] goes from [edge0] to [edge1]. */
public inline fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = clamp((x - edge0) / (edge1 - edge0), 0f, 1f)
    return t * t * (3f - 2f * t)
}

public inline fun smoothstep(edge0: Vec2f, edge1: Vec2f, x: Vec2f): Vec2f = Vec2f(
    smoothstep(edge0.x, edge1.x, x.x),
    smoothstep(edge0.y, edge1.y, x.y)
)

public inline fun smoothstep(edge0: Float, edge1: Float, x: Vec2f): Vec2f = x.map { smoothstep(edge0, edge1, it) }

public inline fun smoothstep(edge0: Vec3f, edge1: Vec3f, x: Vec3f): Vec3f = Vec3f(
    smoothstep(edge0.x, edge1.x, x.x),
    smoothstep(edge0.y, edge1.y, x.y),
    smoothstep(edge0.z, edge1.z, x.z)
)

public inline fun smoothstep(edge0: Float, edge1: Float, x: Vec3f): Vec3f = x.map { smoothstep(edge0, edge1, it) }

public inline fun smoothstep(edge0: Vec4f, edge1: Vec4f, x: Vec4f): Vec4f = Vec4f(
    smoothstep(edge0.x, edge1.x, x.x),
    smoothstep(edge0.y, edge1.y, x.y),
    smoothstep(edge0.z, edge1.z, x.z),
    smoothstep(edge0.w, edge1.w, x.w)
)

public inline fun smoothstep(edge0: Float, edge1: Float, x: Vec4f): Vec4f = x.map { smoothstep(edge0, edge1, it) }
