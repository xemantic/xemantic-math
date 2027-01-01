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

/**
 * A 4x4 float matrix, the counterpart of `mat4` in GLSL.
 *
 * It is column-major: `m[i]` is a column, and `m[i][j]` is the component in the column `i` and
 * the row `j`.
 */
public value class Mat4f(
    @PublishedApi internal val c0: Vec4f,
    @PublishedApi internal val c1: Vec4f,
    @PublishedApi internal val c2: Vec4f,
    @PublishedApi internal val c3: Vec4f
) {

    /** Creates a matrix from scalars listed column after column. */
    public constructor(
        m00: Float, m01: Float, m02: Float, m03: Float,
        m10: Float, m11: Float, m12: Float, m13: Float,
        m20: Float, m21: Float, m22: Float, m23: Float,
        m30: Float, m31: Float, m32: Float, m33: Float
    ) : this(
        Vec4f(m00, m01, m02, m03),
        Vec4f(m10, m11, m12, m13),
        Vec4f(m20, m21, m22, m23),
        Vec4f(m30, m31, m32, m33)
    )

    /** Creates a diagonal matrix, `1f` gives the identity. */
    public constructor(v: Float) : this(
        Vec4f(v, 0f, 0f, 0f),
        Vec4f(0f, v, 0f, 0f),
        Vec4f(0f, 0f, v, 0f),
        Vec4f(0f, 0f, 0f, v)
    )

    /** Extends [m] with the last two rows and columns of the identity matrix. */
    public constructor(m: Mat2f) : this(
        Vec4f(m[0], 0f, 0f),
        Vec4f(m[1], 0f, 0f),
        Vec4f(0f, 0f, 1f, 0f),
        Vec4f(0f, 0f, 0f, 1f)
    )

    /** Extends [m] with the last row and column of the identity matrix. */
    public constructor(m: Mat3f) : this(
        Vec4f(m[0], 0f),
        Vec4f(m[1], 0f),
        Vec4f(m[2], 0f),
        Vec4f(0f, 0f, 0f, 1f)
    )

    /** Returns the column at the [index], counted from 0. */
    public inline operator fun get(index: Int): Vec4f = when (index) {
        0 -> c0
        1 -> c1
        2 -> c2
        3 -> c3
        else -> throw IndexOutOfBoundsException("Mat4f has no column $index")
    }

    public inline operator fun plus(m: Mat4f): Mat4f = Mat4f(c0 + m.c0, c1 + m.c1, c2 + m.c2, c3 + m.c3)

    public inline operator fun minus(m: Mat4f): Mat4f = Mat4f(c0 - m.c0, c1 - m.c1, c2 - m.c2, c3 - m.c3)

    /** Adds [s] to every component. */
    public inline operator fun plus(s: Float): Mat4f = Mat4f(c0 + s, c1 + s, c2 + s, c3 + s)

    /** Subtracts [s] from every component. */
    public inline operator fun minus(s: Float): Mat4f = Mat4f(c0 - s, c1 - s, c2 - s, c3 - s)

    public inline operator fun times(s: Float): Mat4f = Mat4f(c0 * s, c1 * s, c2 * s, c3 * s)

    public inline operator fun div(s: Float): Mat4f = Mat4f(c0 / s, c1 / s, c2 / s, c3 / s)

    /** Divides component by component, it is not a multiplication by the [inverse]. */
    public inline operator fun div(m: Mat4f): Mat4f = Mat4f(c0 / m.c0, c1 / m.c1, c2 / m.c2, c3 / m.c3)

    /** Multiplies this matrix by the column vector [v]. */
    public inline operator fun times(v: Vec4f): Vec4f = c0 * v.x + c1 * v.y + c2 * v.z + c3 * v.w

    /** Linear algebraic product, for a component-wise one see [matrixCompMult]. */
    public operator fun times(m: Mat4f): Mat4f = Mat4f(this * m.c0, this * m.c1, this * m.c2, this * m.c3)

    public inline operator fun unaryMinus(): Mat4f = Mat4f(-c0, -c1, -c2, -c3)

    override fun equals(other: Any?): Boolean = other is Mat4f
            && c0 == other.c0
            && c1 == other.c1
            && c2 == other.c2
            && c3 == other.c3

    override fun hashCode(): Int = 31 * (31 * (31 * c0.hashCode() + c1.hashCode()) + c2.hashCode()) + c3.hashCode()

    override fun toString(): String = "Mat4f($c0, $c1, $c2, $c3)"

}

public inline operator fun Float.plus(m: Mat4f): Mat4f = m + this

public inline operator fun Float.minus(m: Mat4f): Mat4f = Mat4f(this - m.c0, this - m.c1, this - m.c2, this - m.c3)

public inline operator fun Float.times(m: Mat4f): Mat4f = m * this

public inline operator fun Float.div(m: Mat4f): Mat4f = Mat4f(this / m.c0, this / m.c1, this / m.c2, this / m.c3)
