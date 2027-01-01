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
 * A vector of four doubles, the counterpart of `vec4` in GLSL.
 *
 * It is an immutable value class without identity, because shader vectors have value semantics: after `b = a`, changing `b` must
 * not alter `a`. Compound assignment, e.g. `v += u`, works on a `var`.
 *
 * Equality treats `0.0` and `-0.0` as equal, like shaders do, but `NaN` as equal to itself, which
 * the contract of [equals] requires.
 */
public value class Vec4(
    public val x: Double,
    public val y: Double,
    public val z: Double,
    public val w: Double
) {

    /** Creates a vector with all the components set to [v]. */
    public constructor(v: Double) : this(v, v, v, v)

    public constructor(xyz: Vec3, w: Double) : this(xyz.x, xyz.y, xyz.z, w)

    public constructor(x: Double, yzw: Vec3) : this(x, yzw.x, yzw.y, yzw.z)

    public constructor(xy: Vec2, zw: Vec2) : this(xy.x, xy.y, zw.x, zw.y)

    public constructor(xy: Vec2, z: Double, w: Double) : this(xy.x, xy.y, z, w)

    public constructor(x: Double, yz: Vec2, w: Double) : this(x, yz.x, yz.y, w)

    public constructor(x: Double, y: Double, zw: Vec2) : this(x, y, zw.x, zw.y)

    public val r: Double inline get() = x
    public val g: Double inline get() = y
    public val b: Double inline get() = z
    public val a: Double inline get() = w

    public val s: Double inline get() = x
    public val t: Double inline get() = y
    public val p: Double inline get() = z
    public val q: Double inline get() = w

    /** Returns the component at the [index], counted from 0. */
    public inline operator fun get(index: Int): Double = when (index) {
        0 -> x
        1 -> y
        2 -> z
        3 -> w
        else -> throw IndexOutOfBoundsException("Vec4 has no component $index")
    }

    /**
     * With the other `component` functions, allows destructuring by position: `val [x, y, z, w] = v`.
     *
     * `val (x, y) = v` takes the properties by name instead, but only in code compiled with `-Xfull-value-classes`.
     * Compiled with `-Xskip-prerelease-check` in its place, or with the language version 2.4, it calls these functions,
     * so `val (y, x) = v` gives the components swapped, without a warning.
     */
    public inline operator fun component1(): Double = x

    public inline operator fun component2(): Double = y

    public inline operator fun component3(): Double = z

    public inline operator fun component4(): Double = w

    public inline operator fun plus(v: Vec4): Vec4 = Vec4(x + v.x, y + v.y, z + v.z, w + v.w)

    public inline operator fun minus(v: Vec4): Vec4 = Vec4(x - v.x, y - v.y, z - v.z, w - v.w)

    public inline operator fun times(v: Vec4): Vec4 = Vec4(x * v.x, y * v.y, z * v.z, w * v.w)

    public inline operator fun div(v: Vec4): Vec4 = Vec4(x / v.x, y / v.y, z / v.z, w / v.w)

    public inline operator fun plus(s: Double): Vec4 = Vec4(x + s, y + s, z + s, w + s)

    public inline operator fun minus(s: Double): Vec4 = Vec4(x - s, y - s, z - s, w - s)

    public inline operator fun times(s: Double): Vec4 = Vec4(x * s, y * s, z * s, w * s)

    public inline operator fun div(s: Double): Vec4 = Vec4(x / s, y / s, z / s, w / s)

    /** Multiplies this row vector by the matrix [m]. */
    public inline operator fun times(m: Mat4): Vec4 = Vec4(dot(this, m[0]), dot(this, m[1]), dot(this, m[2]), dot(this, m[3]))

    public inline operator fun unaryMinus(): Vec4 = Vec4(-x, -y, -z, -w)

    override fun equals(other: Any?): Boolean = other is Vec4
            && x sameAs other.x
            && y sameAs other.y
            && z sameAs other.z
            && w sameAs other.w

    override fun hashCode(): Int = 31 * (31 * (31 * x.normalizedHash() + y.normalizedHash()) + z.normalizedHash()) + w.normalizedHash()

    public companion object {

        public val ZERO: Vec4 inline get() = Vec4(0.0)

        public val ONE: Vec4 inline get() = Vec4(1.0)

        public val UNIT_X: Vec4 inline get() = Vec4(1.0, 0.0, 0.0, 0.0)

        public val UNIT_Y: Vec4 inline get() = Vec4(0.0, 1.0, 0.0, 0.0)

        public val UNIT_Z: Vec4 inline get() = Vec4(0.0, 0.0, 1.0, 0.0)

        public val UNIT_W: Vec4 inline get() = Vec4(0.0, 0.0, 0.0, 1.0)

    }

}

public inline operator fun Double.plus(v: Vec4): Vec4 = Vec4(this + v.x, this + v.y, this + v.z, this + v.w)

public inline operator fun Double.minus(v: Vec4): Vec4 = Vec4(this - v.x, this - v.y, this - v.z, this - v.w)

public inline operator fun Double.times(v: Vec4): Vec4 = Vec4(this * v.x, this * v.y, this * v.z, this * v.w)

public inline operator fun Double.div(v: Vec4): Vec4 = Vec4(this / v.x, this / v.y, this / v.z, this / v.w)
