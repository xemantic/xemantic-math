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

import kotlin.math.sqrt

/** Dot product. Of scalars, which GLSL treats as vectors of one component, it is `x * y`. */
public inline fun dot(x: Float, y: Float): Float = x * y

public inline fun dot(x: Vec2f, y: Vec2f): Float = x.x * y.x + x.y * y.y

public inline fun dot(x: Vec3f, y: Vec3f): Float = x.x * y.x + x.y * y.y + x.z * y.z

public inline fun dot(x: Vec4f, y: Vec4f): Float = x.x * y.x + x.y * y.y + x.z * y.z + x.w * y.w

/** Right-handed cross product. */
public inline fun cross(x: Vec3f, y: Vec3f): Vec3f = Vec3f(
    x.y * y.z - x.z * y.y,
    x.z * y.x - x.x * y.z,
    x.x * y.y - x.y * y.x
)

/**
 * Euclidean length, `sqrt(dot(x, x))`.
 *
 * As on the GPU, the squares are summed without scaling, which is the fastest,
 * so the result is infinite for components above about `1e19f`, and zero for a vector with all of them below about `1e-23f`.
 * On JS a `Float` has 64 bits, so the range is wider there, and a `mediump` float of a mobile GPU has a narrower one.
 */
public inline fun length(x: Float): Float = kotlin.math.abs(x)

public inline fun length(x: Vec2f): Float = sqrt(dot(x, x))

public inline fun length(x: Vec3f): Float = sqrt(dot(x, x))

public inline fun length(x: Vec4f): Float = sqrt(dot(x, x))

/** Distance between two points, `length(p0 - p1)`, in the same range as [length]. */
public inline fun distance(p0: Float, p1: Float): Float = length(p0 - p1)

public inline fun distance(p0: Vec2f, p1: Vec2f): Float = length(p0 - p1)

public inline fun distance(p0: Vec3f, p1: Vec3f): Float = length(p0 - p1)

public inline fun distance(p0: Vec4f, p1: Vec4f): Float = length(p0 - p1)

/**
 * Scales [x] to the length of 1. The result for a zero vector is undefined, as in GLSL.
 *
 * Here it is NaN, a vector too short for [length] gives infinities or NaN, and a vector too long for it gives zeros.
 */
public inline fun normalize(x: Float): Float = x / length(x)

public inline fun normalize(x: Vec2f): Vec2f = x / length(x)

public inline fun normalize(x: Vec3f): Vec3f = x / length(x)

public inline fun normalize(x: Vec4f): Vec4f = x / length(x)

/** Returns [n] if it faces against the incident vector [i], as told by [nref], `-n` otherwise. */
public inline fun faceforward(n: Float, i: Float, nref: Float): Float = if (dot(nref, i) < 0f) n else -n

public inline fun faceforward(n: Vec2f, i: Vec2f, nref: Vec2f): Vec2f = if (dot(nref, i) < 0f) n else -n

public inline fun faceforward(n: Vec3f, i: Vec3f, nref: Vec3f): Vec3f = if (dot(nref, i) < 0f) n else -n

public inline fun faceforward(n: Vec4f, i: Vec4f, nref: Vec4f): Vec4f = if (dot(nref, i) < 0f) n else -n

/** Reflects the incident vector [i] about the normalized [n]. */
public inline fun reflect(i: Float, n: Float): Float = i - 2f * dot(n, i) * n

public inline fun reflect(i: Vec2f, n: Vec2f): Vec2f = i - 2f * dot(n, i) * n

public inline fun reflect(i: Vec3f, n: Vec3f): Vec3f = i - 2f * dot(n, i) * n

public inline fun reflect(i: Vec4f, n: Vec4f): Vec4f = i - 2f * dot(n, i) * n

/**
 * Refracts the normalized incident vector [i] on the surface with the normalized [n].
 * The [eta] is the ratio of refraction indices. Total internal reflection gives a zero vector.
 */
public inline fun refract(i: Float, n: Float, eta: Float): Float {
    val nDotI = dot(n, i)
    val k = 1f - eta * eta * (1f - nDotI * nDotI)
    return if (k < 0f) 0f else eta * i - (eta * nDotI + sqrt(k)) * n
}

public inline fun refract(i: Vec2f, n: Vec2f, eta: Float): Vec2f {
    val nDotI = dot(n, i)
    val k = 1f - eta * eta * (1f - nDotI * nDotI)
    return if (k < 0f) Vec2f(0f) else eta * i - (eta * nDotI + sqrt(k)) * n
}

public inline fun refract(i: Vec3f, n: Vec3f, eta: Float): Vec3f {
    val nDotI = dot(n, i)
    val k = 1f - eta * eta * (1f - nDotI * nDotI)
    return if (k < 0f) Vec3f(0f) else eta * i - (eta * nDotI + sqrt(k)) * n
}

public inline fun refract(i: Vec4f, n: Vec4f, eta: Float): Vec4f {
    val nDotI = dot(n, i)
    val k = 1f - eta * eta * (1f - nDotI * nDotI)
    return if (k < 0f) Vec4f(0f) else eta * i - (eta * nDotI + sqrt(k)) * n
}
