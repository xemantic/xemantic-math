/*
 * Copyright 2027 Kazimierz Pogoda / Xemantic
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
 * A 2x2 matrix of doubles, the counterpart of `mat2` in GLSL.
 *
 * It is column-major: `m[i]` is a column, and `m[i][j]` is the component in the column `i` and
 * the row `j`.
 */
public value class Mat2(
    @PublishedApi internal val c0: Vec2,
    @PublishedApi internal val c1: Vec2
) {

    /** Creates a matrix from scalars listed column after column. */
    public constructor(
        m00: Double, m01: Double,
        m10: Double, m11: Double
    ) : this(
        Vec2(m00, m01),
        Vec2(m10, m11)
    )

    /** Creates a diagonal matrix, `1.0` gives the identity. */
    public constructor(v: Double) : this(
        Vec2(v, 0.0),
        Vec2(0.0, v)
    )

    /** Takes the upper-left 2x2 part of [m]. */
    public constructor(m: Mat3) : this(m[0].xy, m[1].xy)

    /** Takes the upper-left 2x2 part of [m]. */
    public constructor(m: Mat4) : this(m[0].xy, m[1].xy)

    /** Returns the column at the [index], counted from 0. */
    public inline operator fun get(index: Int): Vec2 = when (index) {
        0 -> c0
        1 -> c1
        else -> throw IndexOutOfBoundsException("Mat2 has no column $index")
    }

    public inline operator fun plus(m: Mat2): Mat2 = Mat2(c0 + m.c0, c1 + m.c1)

    public inline operator fun minus(m: Mat2): Mat2 = Mat2(c0 - m.c0, c1 - m.c1)

    /** Adds [s] to every component. */
    public inline operator fun plus(s: Double): Mat2 = Mat2(c0 + s, c1 + s)

    /** Subtracts [s] from every component. */
    public inline operator fun minus(s: Double): Mat2 = Mat2(c0 - s, c1 - s)

    public inline operator fun times(s: Double): Mat2 = Mat2(c0 * s, c1 * s)

    public inline operator fun div(s: Double): Mat2 = Mat2(c0 / s, c1 / s)

    /** Divides component by component, it is not a multiplication by the [inverse]. */
    public inline operator fun div(m: Mat2): Mat2 = Mat2(c0 / m.c0, c1 / m.c1)

    /** Multiplies this matrix by the column vector [v]. */
    public inline operator fun times(v: Vec2): Vec2 = c0 * v.x + c1 * v.y

    /** Linear algebraic product, for a component-wise one see [matrixCompMult]. */
    public inline operator fun times(m: Mat2): Mat2 = Mat2(this * m.c0, this * m.c1)

    public inline operator fun unaryMinus(): Mat2 = Mat2(-c0, -c1)

    override fun equals(other: Any?): Boolean = other is Mat2
            && c0 == other.c0
            && c1 == other.c1

    override fun hashCode(): Int = 31 * c0.hashCode() + c1.hashCode()

    override fun toString(): String = "Mat2($c0, $c1)"

}

public inline operator fun Double.plus(m: Mat2): Mat2 = m + this

public inline operator fun Double.minus(m: Mat2): Mat2 = Mat2(this - m.c0, this - m.c1)

public inline operator fun Double.times(m: Mat2): Mat2 = m * this

public inline operator fun Double.div(m: Mat2): Mat2 = Mat2(this / m.c0, this / m.c1)
