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
 * A vector of four floats, the counterpart of `vec4` in GLSL.
 *
 * It is an immutable value class without identity, because shader vectors have value semantics: after `b = a`, changing `b` must
 * not alter `a`. Compound assignment, e.g. `v += u`, works on a `var`.
 *
 * Equality treats `0f` and `-0f` as equal, like shaders do, but `NaN` as equal to itself, which
 * the contract of [equals] requires.
 */
public value class Vec4f(
    public val x: Float,
    public val y: Float,
    public val z: Float,
    public val w: Float
) {

    /** Creates a vector with all the components set to [v]. */
    public constructor(v: Float) : this(v, v, v, v)

    public constructor(xyz: Vec3f, w: Float) : this(xyz.x, xyz.y, xyz.z, w)

    public constructor(x: Float, yzw: Vec3f) : this(x, yzw.x, yzw.y, yzw.z)

    public constructor(xy: Vec2f, zw: Vec2f) : this(xy.x, xy.y, zw.x, zw.y)

    public constructor(xy: Vec2f, z: Float, w: Float) : this(xy.x, xy.y, z, w)

    public constructor(x: Float, yz: Vec2f, w: Float) : this(x, yz.x, yz.y, w)

    public constructor(x: Float, y: Float, zw: Vec2f) : this(x, y, zw.x, zw.y)

    public val r: Float inline get() = x
    public val g: Float inline get() = y
    public val b: Float inline get() = z
    public val a: Float inline get() = w

    public val s: Float inline get() = x
    public val t: Float inline get() = y
    public val p: Float inline get() = z
    public val q: Float inline get() = w

    /** Returns the component at the [index], counted from 0. */
    public inline operator fun get(index: Int): Float = when (index) {
        0 -> x
        1 -> y
        2 -> z
        3 -> w
        else -> throw IndexOutOfBoundsException("Vec4f has no component $index")
    }

    /**
     * With the other `component` functions, allows destructuring by position: `val [x, y, z, w] = v`.
     *
     * `val (x, y) = v` takes the properties by name instead, but only in code compiled with `-Xfull-value-classes`.
     * Compiled with `-Xskip-prerelease-check` in its place, or with the language version 2.4, it calls these functions,
     * so `val (y, x) = v` gives the components swapped, without a warning.
     */
    public inline operator fun component1(): Float = x

    public inline operator fun component2(): Float = y

    public inline operator fun component3(): Float = z

    public inline operator fun component4(): Float = w

    public inline operator fun plus(v: Vec4f): Vec4f = Vec4f(x + v.x, y + v.y, z + v.z, w + v.w)

    public inline operator fun minus(v: Vec4f): Vec4f = Vec4f(x - v.x, y - v.y, z - v.z, w - v.w)

    public inline operator fun times(v: Vec4f): Vec4f = Vec4f(x * v.x, y * v.y, z * v.z, w * v.w)

    public inline operator fun div(v: Vec4f): Vec4f = Vec4f(x / v.x, y / v.y, z / v.z, w / v.w)

    public inline operator fun plus(s: Float): Vec4f = Vec4f(x + s, y + s, z + s, w + s)

    public inline operator fun minus(s: Float): Vec4f = Vec4f(x - s, y - s, z - s, w - s)

    public inline operator fun times(s: Float): Vec4f = Vec4f(x * s, y * s, z * s, w * s)

    public inline operator fun div(s: Float): Vec4f = Vec4f(x / s, y / s, z / s, w / s)

    /** Multiplies this row vector by the matrix [m]. */
    public inline operator fun times(m: Mat4f): Vec4f = Vec4f(dot(this, m[0]), dot(this, m[1]), dot(this, m[2]), dot(this, m[3]))

    public inline operator fun unaryMinus(): Vec4f = Vec4f(-x, -y, -z, -w)

    override fun equals(other: Any?): Boolean = other is Vec4f
            && x sameAs other.x
            && y sameAs other.y
            && z sameAs other.z
            && w sameAs other.w

    override fun hashCode(): Int = 31 * (31 * (31 * x.normalizedHash() + y.normalizedHash()) + z.normalizedHash()) + w.normalizedHash()

    public companion object {

        public val ZERO: Vec4f inline get() = Vec4f(0f)

        public val ONE: Vec4f inline get() = Vec4f(1f)

        public val UNIT_X: Vec4f inline get() = Vec4f(1f, 0f, 0f, 0f)

        public val UNIT_Y: Vec4f inline get() = Vec4f(0f, 1f, 0f, 0f)

        public val UNIT_Z: Vec4f inline get() = Vec4f(0f, 0f, 1f, 0f)

        public val UNIT_W: Vec4f inline get() = Vec4f(0f, 0f, 0f, 1f)

    }

}

public inline operator fun Float.plus(v: Vec4f): Vec4f = Vec4f(this + v.x, this + v.y, this + v.z, this + v.w)

public inline operator fun Float.minus(v: Vec4f): Vec4f = Vec4f(this - v.x, this - v.y, this - v.z, this - v.w)

public inline operator fun Float.times(v: Vec4f): Vec4f = Vec4f(this * v.x, this * v.y, this * v.z, this * v.w)

public inline operator fun Float.div(v: Vec4f): Vec4f = Vec4f(this / v.x, this / v.y, this / v.z, this / v.w)
