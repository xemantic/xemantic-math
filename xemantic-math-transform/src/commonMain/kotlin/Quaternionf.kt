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

package com.xemantic.math.transform

import com.xemantic.math.Mat3f
import com.xemantic.math.Vec3f
import com.xemantic.math.Vec4f
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// Written from the definitions, with a quaternion seen as the pair (u, w) of the vector u = (x, y, z) and the scalar w:
//
// - the Hamilton product, which follows from i² = j² = k² = ijk = -1:
//   (u₁, w₁)(u₂, w₂) = (w₁u₂ + w₂u₁ + u₁ × u₂, w₁w₂ - u₁ · u₂)
// - the inverse: q⁻¹ = (-u, w) / |q|²
// - the rotation of a vector: q(v, 0)q⁻¹, which expands to v + 2(w(u × v) + u × (u × v)) / |q|²
// - the rotation by an angle around a normalized axis: (axis * sin(angle / 2), cos(angle / 2))
//
// Everything is calculated on scalars, because temporary vectors are slow on Kotlin/Native.

/**
 * A rotation in three dimensions, as the quaternion `xi + yj + zk + w` of floats.
 *
 * Create it with [around], combine with `*`, and apply to a vector with `*` too:
 *
 * ```
 * val turn = around(Vec3f.UNIT_Y, radians(90f)) // a quarter turn, the angle is in radians
 * val tilt = around(Vec3f.UNIT_X, radians(30f))
 * val p = tilt * turn * Vec3f(0f, 0f, 1f) // turns first, then tilts
 * ```
 *
 * It rotates the same way whatever its length is, so rounding errors collected by many products do not scale the vectors.
 * This holds as long as the square of the [length] can be calculated, for a length between about `1e-18` and `1e18`:
 * beyond this range the square overflows, or underflows, and the result is not this rotation anymore: mostly `NaN`, and the identity from [toMat3] after an overflow.
 * Rounding errors never get that far, but a quaternion multiplied in each frame by one which is not normalized does, because its length is multiplied each time.
 * Replace such a quaternion with its [normalized] one from time to time.
 * A quaternion of zero length is not a rotation either, and gives `NaN`.
 *
 * It is an immutable value class without identity, like the vectors, and has the same equality: `0f` equals `-0f`,
 * and `NaN` equals itself. The components are compared, and not the rotations, so `q` and `-q` are different,
 * although they rotate the same way.
 */
public value class Quaternionf(
    public val x: Float,
    public val y: Float,
    public val z: Float,
    public val w: Float
) {

    public val length: Float inline get() = sqrt(x * x + y * y + z * z + w * w)

    /** The same rotation as a quaternion of length 1, `NaN` if the [length] is 0. */
    public val normalized: Quaternionf
        inline get() {
            val l = length
            return Quaternionf(x / l, y / l, z / l, w / l)
        }

    /** The opposite rotation: `q * q.inversed` is the [IDENTITY] for a quaternion of any [length] in the range described in [Quaternionf], and `NaN` for 0. */
    public val inversed: Quaternionf
        inline get() {
            val l2 = x * x + y * y + z * z + w * w
            return Quaternionf(-x / l2, -y / l2, -z / l2, w / l2)
        }

    /**
     * With the other `component` functions, allows destructuring by position: `val [x, y, z, w] = q`.
     *
     * `val (x, y) = q` takes the properties by name instead, but only in code compiled with `-Xfull-value-classes`.
     * Compiled with `-Xskip-prerelease-check` in its place, or with the language version 2.4, it calls these functions,
     * so `val (y, x) = q` gives the components swapped, without a warning.
     */
    public inline operator fun component1(): Float = x

    public inline operator fun component2(): Float = y

    public inline operator fun component3(): Float = z

    public inline operator fun component4(): Float = w

    /** Combines two rotations, first [q] and then this one, like a product of matrices. It is the Hamilton product. */
    public inline operator fun times(q: Quaternionf): Quaternionf = Quaternionf(
        w * q.x + x * q.w + y * q.z - z * q.y,
        w * q.y + y * q.w + z * q.x - x * q.z,
        w * q.z + z * q.w + x * q.y - y * q.x,
        w * q.w - x * q.x - y * q.y - z * q.z
    )

    /**
     * Rotates [v], and preserves its length whatever the [length] of this quaternion is, in the range described in [Quaternionf].
     * A length of 0 gives `NaN`.
     *
     * To rotate many vectors by the same quaternion, the matrix from [toMat3] takes fewer operations.
     */
    public inline operator fun times(v: Vec3f): Vec3f {
        // c = u × v
        val cx = y * v.z - z * v.y
        val cy = z * v.x - x * v.z
        val cz = x * v.y - y * v.x
        // v + s(wc + u × c)
        val s = 2f / (x * x + y * y + z * z + w * w)
        return Vec3f(
            v.x + s * (w * cx + y * cz - z * cy),
            v.y + s * (w * cy + z * cx - x * cz),
            v.z + s * (w * cz + x * cy - y * cx)
        )
    }

    /**
     * The matrix of the same rotation, for example for a shader: `q.toMat3() * v` is `q * v`, except for rounding.
     *
     * It is a pure rotation whatever the [length] of this quaternion is, in the range described in [Quaternionf].
     * A length of 0 gives `NaN`.
     */
    public fun toMat3(): Mat3f {
        // the columns are the rotated unit vectors, which is q * v with zeros and ones put in place of v
        val s = 2f / (x * x + y * y + z * z + w * w)
        val xx = s * x * x
        val yy = s * y * y
        val zz = s * z * z
        val xy = s * x * y
        val xz = s * x * z
        val yz = s * y * z
        val wx = s * w * x
        val wy = s * w * y
        val wz = s * w * z
        return Mat3f(
            1f - (yy + zz), xy + wz, xz - wy,
            xy - wz, 1f - (xx + zz), yz + wx,
            xz + wy, yz - wx, 1f - (xx + yy)
        )
    }

    // the equality of the vectors, without a copy of their rules
    override fun equals(other: Any?): Boolean = other is Quaternionf
            && Vec4f(x, y, z, w) == Vec4f(other.x, other.y, other.z, other.w)

    override fun hashCode(): Int = Vec4f(x, y, z, w).hashCode()

    public companion object {

        /** The rotation which changes nothing. */
        public val IDENTITY: Quaternionf inline get() = Quaternionf(0f, 0f, 0f, 1f)

    }

}

/**
 * The rotation by the [angle] around the [axis], counterclockwise when the axis points at the viewer.
 *
 * The [angle] is in radians, like every angle in GLSL, so with degrees write `around(axis, radians(90f))`.
 * The [axis] can have any length of which the square can be calculated, as described in [Quaternionf], and 0 gives `NaN`.
 */
public inline fun around(
    axis: Vec3f,
    angle: Float
): Quaternionf {
    val halfAngle = angle * 0.5f
    val s = sin(halfAngle) / sqrt(axis.x * axis.x + axis.y * axis.y + axis.z * axis.z)
    return Quaternionf(axis.x * s, axis.y * s, axis.z * s, cos(halfAngle))
}
