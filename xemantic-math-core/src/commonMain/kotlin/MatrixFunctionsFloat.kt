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

/** Multiplies matrices component-wise, unlike the `*` operator. */
public inline fun matrixCompMult(x: Mat2f, y: Mat2f): Mat2f = Mat2f(x[0] * y[0], x[1] * y[1])

public inline fun matrixCompMult(x: Mat3f, y: Mat3f): Mat3f = Mat3f(x[0] * y[0], x[1] * y[1], x[2] * y[2])

public inline fun matrixCompMult(x: Mat4f, y: Mat4f): Mat4f = Mat4f(x[0] * y[0], x[1] * y[1], x[2] * y[2], x[3] * y[3])

/** Swaps rows with columns. */
public inline fun transpose(m: Mat2f): Mat2f = Mat2f(
    m[0].x, m[1].x,
    m[0].y, m[1].y
)

public inline fun transpose(m: Mat3f): Mat3f = Mat3f(
    m[0].x, m[1].x, m[2].x,
    m[0].y, m[1].y, m[2].y,
    m[0].z, m[1].z, m[2].z
)

public inline fun transpose(m: Mat4f): Mat4f = Mat4f(
    m[0].x, m[1].x, m[2].x, m[3].x,
    m[0].y, m[1].y, m[2].y, m[3].y,
    m[0].z, m[1].z, m[2].z, m[3].z,
    m[0].w, m[1].w, m[2].w, m[3].w
)

public inline fun determinant(m: Mat2f): Float = m[0].x * m[1].y - m[1].x * m[0].y

public inline fun determinant(m: Mat3f): Float = dot(m[0], cross(m[1], m[2]))

public fun determinant(m: Mat4f): Float = MinorsFloat(m).determinant

/** Inverts the matrix. The result for a singular one is undefined, as in GLSL. */
public inline fun inverse(m: Mat2f): Mat2f = Mat2f(
    m[1].y, -m[0].y,
    -m[1].x, m[0].x
) / determinant(m)

public fun inverse(m: Mat3f): Mat3f = transpose(
    Mat3f(cross(m[1], m[2]), cross(m[2], m[0]), cross(m[0], m[1]))
) / determinant(m)

public fun inverse(m: Mat4f): Mat4f = with(MinorsFloat(m)) {
    val a = m[0]
    val b = m[1]
    val c = m[2]
    val d = m[3]
    Mat4f(
        b.y * v5 - b.z * v4 + b.w * v3,
        -a.y * v5 + a.z * v4 - a.w * v3,
        d.y * u5 - d.z * u4 + d.w * u3,
        -c.y * u5 + c.z * u4 - c.w * u3,

        -b.x * v5 + b.z * v2 - b.w * v1,
        a.x * v5 - a.z * v2 + a.w * v1,
        -d.x * u5 + d.z * u2 - d.w * u1,
        c.x * u5 - c.z * u2 + c.w * u1,

        b.x * v4 - b.y * v2 + b.w * v0,
        -a.x * v4 + a.y * v2 - a.w * v0,
        d.x * u4 - d.y * u2 + d.w * u0,
        -c.x * u4 + c.y * u2 - c.w * u0,

        -b.x * v3 + b.y * v1 - b.z * v0,
        a.x * v3 - a.y * v1 + a.z * v0,
        -d.x * u3 + d.y * u1 - d.z * u0,
        c.x * u3 - c.y * u1 + c.z * u0
    ) / determinant
}

/**
 * The 2x2 minors of a 4x4 matrix, shared by the determinant and the inverse (Laplace expansion):
 * `u` come from the first two columns, `v` from the last two.
 */
private class MinorsFloat(m: Mat4f) {

    val u0 = m[0].x * m[1].y - m[1].x * m[0].y
    val u1 = m[0].x * m[1].z - m[1].x * m[0].z
    val u2 = m[0].x * m[1].w - m[1].x * m[0].w
    val u3 = m[0].y * m[1].z - m[1].y * m[0].z
    val u4 = m[0].y * m[1].w - m[1].y * m[0].w
    val u5 = m[0].z * m[1].w - m[1].z * m[0].w

    val v0 = m[2].x * m[3].y - m[3].x * m[2].y
    val v1 = m[2].x * m[3].z - m[3].x * m[2].z
    val v2 = m[2].x * m[3].w - m[3].x * m[2].w
    val v3 = m[2].y * m[3].z - m[3].y * m[2].z
    val v4 = m[2].y * m[3].w - m[3].y * m[2].w
    val v5 = m[2].z * m[3].w - m[3].z * m[2].w

    val determinant = u0 * v5 - u1 * v4 + u2 * v3 + u3 * v2 - u4 * v1 + u5 * v0

}
