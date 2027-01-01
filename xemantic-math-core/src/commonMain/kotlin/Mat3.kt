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
 * A 3x3 matrix of doubles, the counterpart of `mat3` in GLSL.
 *
 * It is column-major: `m[i]` is a column, and `m[i][j]` is the component in the column `i` and
 * the row `j`.
 */
public value class Mat3(
    @PublishedApi internal val c0: Vec3,
    @PublishedApi internal val c1: Vec3,
    @PublishedApi internal val c2: Vec3
) {

    /** Creates a matrix from scalars listed column after column. */
    public constructor(
        m00: Double, m01: Double, m02: Double,
        m10: Double, m11: Double, m12: Double,
        m20: Double, m21: Double, m22: Double
    ) : this(
        Vec3(m00, m01, m02),
        Vec3(m10, m11, m12),
        Vec3(m20, m21, m22)
    )

    /** Creates a diagonal matrix, `1.0` gives the identity. */
    public constructor(v: Double) : this(
        Vec3(v, 0.0, 0.0),
        Vec3(0.0, v, 0.0),
        Vec3(0.0, 0.0, v)
    )

    /** Extends [m] with the last row and column of the identity matrix. */
    public constructor(m: Mat2) : this(
        Vec3(m[0], 0.0),
        Vec3(m[1], 0.0),
        Vec3(0.0, 0.0, 1.0)
    )

    /** Takes the upper-left 3x3 part of [m]. */
    public constructor(m: Mat4) : this(m[0].xyz, m[1].xyz, m[2].xyz)

    /** Returns the column at the [index], counted from 0. */
    public inline operator fun get(index: Int): Vec3 = when (index) {
        0 -> c0
        1 -> c1
        2 -> c2
        else -> throw IndexOutOfBoundsException("Mat3 has no column $index")
    }

    public inline operator fun plus(m: Mat3): Mat3 = Mat3(c0 + m.c0, c1 + m.c1, c2 + m.c2)

    public inline operator fun minus(m: Mat3): Mat3 = Mat3(c0 - m.c0, c1 - m.c1, c2 - m.c2)

    /** Adds [s] to every component. */
    public inline operator fun plus(s: Double): Mat3 = Mat3(c0 + s, c1 + s, c2 + s)

    /** Subtracts [s] from every component. */
    public inline operator fun minus(s: Double): Mat3 = Mat3(c0 - s, c1 - s, c2 - s)

    public inline operator fun times(s: Double): Mat3 = Mat3(c0 * s, c1 * s, c2 * s)

    public inline operator fun div(s: Double): Mat3 = Mat3(c0 / s, c1 / s, c2 / s)

    /** Divides component by component, it is not a multiplication by the [inverse]. */
    public inline operator fun div(m: Mat3): Mat3 = Mat3(c0 / m.c0, c1 / m.c1, c2 / m.c2)

    /** Multiplies this matrix by the column vector [v]. */
    public inline operator fun times(v: Vec3): Vec3 = c0 * v.x + c1 * v.y + c2 * v.z

    /** Linear algebraic product, for a component-wise one see [matrixCompMult]. */
    public operator fun times(m: Mat3): Mat3 = Mat3(this * m.c0, this * m.c1, this * m.c2)

    public inline operator fun unaryMinus(): Mat3 = Mat3(-c0, -c1, -c2)

    override fun equals(other: Any?): Boolean = other is Mat3
            && c0 == other.c0
            && c1 == other.c1
            && c2 == other.c2

    override fun hashCode(): Int = 31 * (31 * c0.hashCode() + c1.hashCode()) + c2.hashCode()

    override fun toString(): String = "Mat3($c0, $c1, $c2)"

}

public inline operator fun Double.plus(m: Mat3): Mat3 = m + this

public inline operator fun Double.minus(m: Mat3): Mat3 = Mat3(this - m.c0, this - m.c1, this - m.c2)

public inline operator fun Double.times(m: Mat3): Mat3 = m * this

public inline operator fun Double.div(m: Mat3): Mat3 = Mat3(this / m.c0, this / m.c1, this / m.c2)
