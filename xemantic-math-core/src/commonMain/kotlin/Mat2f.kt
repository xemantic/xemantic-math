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
 * A 2x2 float matrix, the counterpart of `mat2` in GLSL.
 *
 * It is column-major: `m[i]` is a column, and `m[i][j]` is the component in the column `i` and
 * the row `j`.
 */
public value class Mat2f(
    @PublishedApi internal val c0: Vec2f,
    @PublishedApi internal val c1: Vec2f
) {

    /** Creates a matrix from scalars listed column after column. */
    public constructor(
        m00: Float, m01: Float,
        m10: Float, m11: Float
    ) : this(
        Vec2f(m00, m01),
        Vec2f(m10, m11)
    )

    /** Creates a diagonal matrix, `1f` gives the identity. */
    public constructor(v: Float) : this(
        Vec2f(v, 0f),
        Vec2f(0f, v)
    )

    /** Takes the upper-left 2x2 part of [m]. */
    public constructor(m: Mat3f) : this(m[0].xy, m[1].xy)

    /** Takes the upper-left 2x2 part of [m]. */
    public constructor(m: Mat4f) : this(m[0].xy, m[1].xy)

    /** Returns the column at the [index], counted from 0. */
    public inline operator fun get(index: Int): Vec2f = when (index) {
        0 -> c0
        1 -> c1
        else -> throw IndexOutOfBoundsException("Mat2f has no column $index")
    }

    public inline operator fun plus(m: Mat2f): Mat2f = Mat2f(c0 + m.c0, c1 + m.c1)

    public inline operator fun minus(m: Mat2f): Mat2f = Mat2f(c0 - m.c0, c1 - m.c1)

    /** Adds [s] to every component. */
    public inline operator fun plus(s: Float): Mat2f = Mat2f(c0 + s, c1 + s)

    /** Subtracts [s] from every component. */
    public inline operator fun minus(s: Float): Mat2f = Mat2f(c0 - s, c1 - s)

    public inline operator fun times(s: Float): Mat2f = Mat2f(c0 * s, c1 * s)

    public inline operator fun div(s: Float): Mat2f = Mat2f(c0 / s, c1 / s)

    /** Divides component by component, it is not a multiplication by the [inverse]. */
    public inline operator fun div(m: Mat2f): Mat2f = Mat2f(c0 / m.c0, c1 / m.c1)

    /** Multiplies this matrix by the column vector [v]. */
    public inline operator fun times(v: Vec2f): Vec2f = c0 * v.x + c1 * v.y

    /** Linear algebraic product, for a component-wise one see [matrixCompMult]. */
    public inline operator fun times(m: Mat2f): Mat2f = Mat2f(this * m.c0, this * m.c1)

    public inline operator fun unaryMinus(): Mat2f = Mat2f(-c0, -c1)

    override fun equals(other: Any?): Boolean = other is Mat2f
            && c0 == other.c0
            && c1 == other.c1

    override fun hashCode(): Int = 31 * c0.hashCode() + c1.hashCode()

    override fun toString(): String = "Mat2f($c0, $c1)"

}

public inline operator fun Float.plus(m: Mat2f): Mat2f = m + this

public inline operator fun Float.minus(m: Mat2f): Mat2f = Mat2f(this - m.c0, this - m.c1)

public inline operator fun Float.times(m: Mat2f): Mat2f = m * this

public inline operator fun Float.div(m: Mat2f): Mat2f = Mat2f(this / m.c0, this / m.c1)
