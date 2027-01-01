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
public inline fun dot(x: Double, y: Double): Double = x * y

public inline fun dot(x: Vec2, y: Vec2): Double = x.x * y.x + x.y * y.y

public inline fun dot(x: Vec3, y: Vec3): Double = x.x * y.x + x.y * y.y + x.z * y.z

public inline fun dot(x: Vec4, y: Vec4): Double = x.x * y.x + x.y * y.y + x.z * y.z + x.w * y.w

/** Right-handed cross product. */
public inline fun cross(x: Vec3, y: Vec3): Vec3 = Vec3(
    x.y * y.z - x.z * y.y,
    x.z * y.x - x.x * y.z,
    x.x * y.y - x.y * y.x
)

/**
 * Euclidean length, `sqrt(dot(x, x))`.
 *
 * As on the GPU, the squares are summed without scaling, which is the fastest,
 * so the result is infinite for components above about `1e154`, and zero for a vector with all of them below about `1e-162`.
 */
public inline fun length(x: Double): Double = kotlin.math.abs(x)

public inline fun length(x: Vec2): Double = sqrt(dot(x, x))

public inline fun length(x: Vec3): Double = sqrt(dot(x, x))

public inline fun length(x: Vec4): Double = sqrt(dot(x, x))

/** Distance between two points, `length(p0 - p1)`, in the same range as [length]. */
public inline fun distance(p0: Double, p1: Double): Double = length(p0 - p1)

public inline fun distance(p0: Vec2, p1: Vec2): Double = length(p0 - p1)

public inline fun distance(p0: Vec3, p1: Vec3): Double = length(p0 - p1)

public inline fun distance(p0: Vec4, p1: Vec4): Double = length(p0 - p1)

/**
 * Scales [x] to the length of 1. The result for a zero vector is undefined, as in GLSL.
 *
 * Here it is NaN, a vector too short for [length] gives infinities or NaN, and a vector too long for it gives zeros.
 */
public inline fun normalize(x: Double): Double = x / length(x)

public inline fun normalize(x: Vec2): Vec2 = x / length(x)

public inline fun normalize(x: Vec3): Vec3 = x / length(x)

public inline fun normalize(x: Vec4): Vec4 = x / length(x)

/** Returns [n] if it faces against the incident vector [i], as told by [nref], `-n` otherwise. */
public inline fun faceforward(n: Double, i: Double, nref: Double): Double = if (dot(nref, i) < 0.0) n else -n

public inline fun faceforward(n: Vec2, i: Vec2, nref: Vec2): Vec2 = if (dot(nref, i) < 0.0) n else -n

public inline fun faceforward(n: Vec3, i: Vec3, nref: Vec3): Vec3 = if (dot(nref, i) < 0.0) n else -n

public inline fun faceforward(n: Vec4, i: Vec4, nref: Vec4): Vec4 = if (dot(nref, i) < 0.0) n else -n

/** Reflects the incident vector [i] about the normalized [n]. */
public inline fun reflect(i: Double, n: Double): Double = i - 2.0 * dot(n, i) * n

public inline fun reflect(i: Vec2, n: Vec2): Vec2 = i - 2.0 * dot(n, i) * n

public inline fun reflect(i: Vec3, n: Vec3): Vec3 = i - 2.0 * dot(n, i) * n

public inline fun reflect(i: Vec4, n: Vec4): Vec4 = i - 2.0 * dot(n, i) * n

/**
 * Refracts the normalized incident vector [i] on the surface with the normalized [n].
 * The [eta] is the ratio of refraction indices. Total internal reflection gives a zero vector.
 */
public inline fun refract(i: Double, n: Double, eta: Double): Double {
    val nDotI = dot(n, i)
    val k = 1.0 - eta * eta * (1.0 - nDotI * nDotI)
    return if (k < 0.0) 0.0 else eta * i - (eta * nDotI + sqrt(k)) * n
}

public inline fun refract(i: Vec2, n: Vec2, eta: Double): Vec2 {
    val nDotI = dot(n, i)
    val k = 1.0 - eta * eta * (1.0 - nDotI * nDotI)
    return if (k < 0.0) Vec2(0.0) else eta * i - (eta * nDotI + sqrt(k)) * n
}

public inline fun refract(i: Vec3, n: Vec3, eta: Double): Vec3 {
    val nDotI = dot(n, i)
    val k = 1.0 - eta * eta * (1.0 - nDotI * nDotI)
    return if (k < 0.0) Vec3(0.0) else eta * i - (eta * nDotI + sqrt(k)) * n
}

public inline fun refract(i: Vec4, n: Vec4, eta: Double): Vec4 {
    val nDotI = dot(n, i)
    val k = 1.0 - eta * eta * (1.0 - nDotI * nDotI)
    return if (k < 0.0) Vec4(0.0) else eta * i - (eta * nDotI + sqrt(k)) * n
}
