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
 * A vector of two doubles, the counterpart of `vec2` in GLSL.
 *
 * It is an immutable value class without identity, because shader vectors have value semantics: after `b = a`, changing `b` must
 * not alter `a`. Compound assignment, e.g. `v += u`, works on a `var`.
 *
 * Equality treats `0.0` and `-0.0` as equal, like shaders do, but `NaN` as equal to itself, which
 * the contract of [equals] requires.
 */
public value class Vec2(
    public val x: Double,
    public val y: Double
) {

    /** Creates a vector with all the components set to [v]. */
    public constructor(v: Double) : this(v, v)

    /** Takes the first two components of [v], as `vec2(v)` does in GLSL. */
    public constructor(v: Vec3) : this(v.x, v.y)

    /** Takes the first two components of [v], as `vec2(v)` does in GLSL. */
    public constructor(v: Vec4) : this(v.x, v.y)

    public val r: Double inline get() = x
    public val g: Double inline get() = y

    public val s: Double inline get() = x
    public val t: Double inline get() = y

    /** Returns the component at the [index], counted from 0. */
    public inline operator fun get(index: Int): Double = when (index) {
        0 -> x
        1 -> y
        else -> throw IndexOutOfBoundsException("Vec2 has no component $index")
    }

    /**
     * With the other `component` functions, allows destructuring by position: `val [x, y] = v`.
     *
     * `val (x, y) = v` takes the properties by name instead, but only in code compiled with `-Xfull-value-classes`.
     * Compiled with `-Xskip-prerelease-check` in its place, or with the language version 2.4, it calls these functions,
     * so `val (y, x) = v` gives the components swapped, without a warning.
     */
    public inline operator fun component1(): Double = x

    public inline operator fun component2(): Double = y

    public inline operator fun plus(v: Vec2): Vec2 = Vec2(x + v.x, y + v.y)

    public inline operator fun minus(v: Vec2): Vec2 = Vec2(x - v.x, y - v.y)

    public inline operator fun times(v: Vec2): Vec2 = Vec2(x * v.x, y * v.y)

    public inline operator fun div(v: Vec2): Vec2 = Vec2(x / v.x, y / v.y)

    public inline operator fun plus(s: Double): Vec2 = Vec2(x + s, y + s)

    public inline operator fun minus(s: Double): Vec2 = Vec2(x - s, y - s)

    public inline operator fun times(s: Double): Vec2 = Vec2(x * s, y * s)

    public inline operator fun div(s: Double): Vec2 = Vec2(x / s, y / s)

    /** Multiplies this row vector by the matrix [m]. */
    public inline operator fun times(m: Mat2): Vec2 = Vec2(dot(this, m[0]), dot(this, m[1]))

    public inline operator fun unaryMinus(): Vec2 = Vec2(-x, -y)

    override fun equals(other: Any?): Boolean = other is Vec2
            && x sameAs other.x
            && y sameAs other.y

    override fun hashCode(): Int = 31 * x.normalizedHash() + y.normalizedHash()

    public companion object {

        public val ZERO: Vec2 inline get() = Vec2(0.0)

        public val ONE: Vec2 inline get() = Vec2(1.0)

        public val UNIT_X: Vec2 inline get() = Vec2(1.0, 0.0)

        public val UNIT_Y: Vec2 inline get() = Vec2(0.0, 1.0)

    }

}

public inline operator fun Double.plus(v: Vec2): Vec2 = Vec2(this + v.x, this + v.y)

public inline operator fun Double.minus(v: Vec2): Vec2 = Vec2(this - v.x, this - v.y)

public inline operator fun Double.times(v: Vec2): Vec2 = Vec2(this * v.x, this * v.y)

public inline operator fun Double.div(v: Vec2): Vec2 = Vec2(this / v.x, this / v.y)
