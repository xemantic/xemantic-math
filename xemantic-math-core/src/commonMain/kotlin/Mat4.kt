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
 * A 4x4 matrix of doubles, the counterpart of `mat4` in GLSL.
 *
 * It is column-major: `m[i]` is a column, and `m[i][j]` is the component in the column `i` and
 * the row `j`.
 */
public value class Mat4(
    @PublishedApi internal val c0: Vec4,
    @PublishedApi internal val c1: Vec4,
    @PublishedApi internal val c2: Vec4,
    @PublishedApi internal val c3: Vec4
) {

    /** Creates a matrix from scalars listed column after column. */
    public constructor(
        m00: Double, m01: Double, m02: Double, m03: Double,
        m10: Double, m11: Double, m12: Double, m13: Double,
        m20: Double, m21: Double, m22: Double, m23: Double,
        m30: Double, m31: Double, m32: Double, m33: Double
    ) : this(
        Vec4(m00, m01, m02, m03),
        Vec4(m10, m11, m12, m13),
        Vec4(m20, m21, m22, m23),
        Vec4(m30, m31, m32, m33)
    )

    /** Creates a diagonal matrix, `1.0` gives the identity. */
    public constructor(v: Double) : this(
        Vec4(v, 0.0, 0.0, 0.0),
        Vec4(0.0, v, 0.0, 0.0),
        Vec4(0.0, 0.0, v, 0.0),
        Vec4(0.0, 0.0, 0.0, v)
    )

    /** Extends [m] with the last two rows and columns of the identity matrix. */
    public constructor(m: Mat2) : this(
        Vec4(m[0], 0.0, 0.0),
        Vec4(m[1], 0.0, 0.0),
        Vec4(0.0, 0.0, 1.0, 0.0),
        Vec4(0.0, 0.0, 0.0, 1.0)
    )

    /** Extends [m] with the last row and column of the identity matrix. */
    public constructor(m: Mat3) : this(
        Vec4(m[0], 0.0),
        Vec4(m[1], 0.0),
        Vec4(m[2], 0.0),
        Vec4(0.0, 0.0, 0.0, 1.0)
    )

    /** Returns the column at the [index], counted from 0. */
    public inline operator fun get(index: Int): Vec4 = when (index) {
        0 -> c0
        1 -> c1
        2 -> c2
        3 -> c3
        else -> throw IndexOutOfBoundsException("Mat4 has no column $index")
    }

    public inline operator fun plus(m: Mat4): Mat4 = Mat4(c0 + m.c0, c1 + m.c1, c2 + m.c2, c3 + m.c3)

    public inline operator fun minus(m: Mat4): Mat4 = Mat4(c0 - m.c0, c1 - m.c1, c2 - m.c2, c3 - m.c3)

    /** Adds [s] to every component. */
    public inline operator fun plus(s: Double): Mat4 = Mat4(c0 + s, c1 + s, c2 + s, c3 + s)

    /** Subtracts [s] from every component. */
    public inline operator fun minus(s: Double): Mat4 = Mat4(c0 - s, c1 - s, c2 - s, c3 - s)

    public inline operator fun times(s: Double): Mat4 = Mat4(c0 * s, c1 * s, c2 * s, c3 * s)

    public inline operator fun div(s: Double): Mat4 = Mat4(c0 / s, c1 / s, c2 / s, c3 / s)

    /** Divides component by component, it is not a multiplication by the [inverse]. */
    public inline operator fun div(m: Mat4): Mat4 = Mat4(c0 / m.c0, c1 / m.c1, c2 / m.c2, c3 / m.c3)

    /** Multiplies this matrix by the column vector [v]. */
    public inline operator fun times(v: Vec4): Vec4 = c0 * v.x + c1 * v.y + c2 * v.z + c3 * v.w

    /** Linear algebraic product, for a component-wise one see [matrixCompMult]. */
    public operator fun times(m: Mat4): Mat4 = Mat4(this * m.c0, this * m.c1, this * m.c2, this * m.c3)

    public inline operator fun unaryMinus(): Mat4 = Mat4(-c0, -c1, -c2, -c3)

    override fun equals(other: Any?): Boolean = other is Mat4
            && c0 == other.c0
            && c1 == other.c1
            && c2 == other.c2
            && c3 == other.c3

    override fun hashCode(): Int = 31 * (31 * (31 * c0.hashCode() + c1.hashCode()) + c2.hashCode()) + c3.hashCode()

    override fun toString(): String = "Mat4($c0, $c1, $c2, $c3)"

}

public inline operator fun Double.plus(m: Mat4): Mat4 = m + this

public inline operator fun Double.minus(m: Mat4): Mat4 = Mat4(this - m.c0, this - m.c1, this - m.c2, this - m.c3)

public inline operator fun Double.times(m: Mat4): Mat4 = m * this

public inline operator fun Double.div(m: Mat4): Mat4 = Mat4(this / m.c0, this / m.c1, this / m.c2, this / m.c3)
