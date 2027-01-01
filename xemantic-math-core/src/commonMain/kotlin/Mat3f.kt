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
 * A 3x3 float matrix, the counterpart of `mat3` in GLSL.
 *
 * It is column-major: `m[i]` is a column, and `m[i][j]` is the component in the column `i` and
 * the row `j`.
 */
public value class Mat3f(
    @PublishedApi internal val c0: Vec3f,
    @PublishedApi internal val c1: Vec3f,
    @PublishedApi internal val c2: Vec3f
) {

    /** Creates a matrix from scalars listed column after column. */
    public constructor(
        m00: Float, m01: Float, m02: Float,
        m10: Float, m11: Float, m12: Float,
        m20: Float, m21: Float, m22: Float
    ) : this(
        Vec3f(m00, m01, m02),
        Vec3f(m10, m11, m12),
        Vec3f(m20, m21, m22)
    )

    /** Creates a diagonal matrix, `1f` gives the identity. */
    public constructor(v: Float) : this(
        Vec3f(v, 0f, 0f),
        Vec3f(0f, v, 0f),
        Vec3f(0f, 0f, v)
    )

    /** Extends [m] with the last row and column of the identity matrix. */
    public constructor(m: Mat2f) : this(
        Vec3f(m[0], 0f),
        Vec3f(m[1], 0f),
        Vec3f(0f, 0f, 1f)
    )

    /** Takes the upper-left 3x3 part of [m]. */
    public constructor(m: Mat4f) : this(m[0].xyz, m[1].xyz, m[2].xyz)

    /** Returns the column at the [index], counted from 0. */
    public inline operator fun get(index: Int): Vec3f = when (index) {
        0 -> c0
        1 -> c1
        2 -> c2
        else -> throw IndexOutOfBoundsException("Mat3f has no column $index")
    }

    public inline operator fun plus(m: Mat3f): Mat3f = Mat3f(c0 + m.c0, c1 + m.c1, c2 + m.c2)

    public inline operator fun minus(m: Mat3f): Mat3f = Mat3f(c0 - m.c0, c1 - m.c1, c2 - m.c2)

    /** Adds [s] to every component. */
    public inline operator fun plus(s: Float): Mat3f = Mat3f(c0 + s, c1 + s, c2 + s)

    /** Subtracts [s] from every component. */
    public inline operator fun minus(s: Float): Mat3f = Mat3f(c0 - s, c1 - s, c2 - s)

    public inline operator fun times(s: Float): Mat3f = Mat3f(c0 * s, c1 * s, c2 * s)

    public inline operator fun div(s: Float): Mat3f = Mat3f(c0 / s, c1 / s, c2 / s)

    /** Divides component by component, it is not a multiplication by the [inverse]. */
    public inline operator fun div(m: Mat3f): Mat3f = Mat3f(c0 / m.c0, c1 / m.c1, c2 / m.c2)

    /** Multiplies this matrix by the column vector [v]. */
    public inline operator fun times(v: Vec3f): Vec3f = c0 * v.x + c1 * v.y + c2 * v.z

    /** Linear algebraic product, for a component-wise one see [matrixCompMult]. */
    public operator fun times(m: Mat3f): Mat3f = Mat3f(this * m.c0, this * m.c1, this * m.c2)

    public inline operator fun unaryMinus(): Mat3f = Mat3f(-c0, -c1, -c2)

    override fun equals(other: Any?): Boolean = other is Mat3f
            && c0 == other.c0
            && c1 == other.c1
            && c2 == other.c2

    override fun hashCode(): Int = 31 * (31 * c0.hashCode() + c1.hashCode()) + c2.hashCode()

    override fun toString(): String = "Mat3f($c0, $c1, $c2)"

}

public inline operator fun Float.plus(m: Mat3f): Mat3f = m + this

public inline operator fun Float.minus(m: Mat3f): Mat3f = Mat3f(this - m.c0, this - m.c1, this - m.c2)

public inline operator fun Float.times(m: Mat3f): Mat3f = m * this

public inline operator fun Float.div(m: Mat3f): Mat3f = Mat3f(this / m.c0, this / m.c1, this / m.c2)
