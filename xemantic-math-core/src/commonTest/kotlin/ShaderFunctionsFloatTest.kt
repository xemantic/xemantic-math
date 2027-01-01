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

package com.xemantic.math

import com.xemantic.kotlin.test.assert
import com.xemantic.math.test.isCloseTo
import kotlin.math.*
import kotlin.test.Test

private const val PI_FLOAT = PI.toFloat()

private const val HALF_PI_FLOAT = (PI / 2.0).toFloat()

class ShaderFunctionsFloatTest {

    @Test
    fun `should convert angles`() {
        // then
        assert(radians(180f) isCloseTo PI_FLOAT)
        assert(degrees(HALF_PI_FLOAT) isCloseTo 90f)
        assert(radians(Vec2f(180f, 90f)) isCloseTo Vec2f(PI_FLOAT, HALF_PI_FLOAT))
    }

    @Test
    fun `should calculate trigonometric functions`() {
        // then
        assert(sin(HALF_PI_FLOAT) isCloseTo 1f)
        assert(cos(PI_FLOAT) isCloseTo -1f)
        assert(tan(PI_FLOAT / 4f) isCloseTo 1f)
        assert(asin(1f) isCloseTo HALF_PI_FLOAT)
        assert(acos(1f) isCloseTo 0f)
        assert(atan(1f) isCloseTo PI_FLOAT / 4f)
        assert(sin(Vec3f(0f, HALF_PI_FLOAT, PI_FLOAT)) isCloseTo Vec3f(0f, 1f, 0f))
        assert(cos(Vec2f(0f, HALF_PI_FLOAT)) isCloseTo Vec2f(1f, 0f))
        assert(atan(Vec4f(0f, 1f, -1f, 0f)) isCloseTo Vec4f(0f, PI_FLOAT / 4f, -PI_FLOAT / 4f, 0f))
    }

    @Test
    fun `should respect quadrant in two-argument atan`() {
        // then
        assert(atan(1f, -1f) isCloseTo 3f * PI_FLOAT / 4f)
        assert(atan(-1f, -1f) isCloseTo -3f * PI_FLOAT / 4f)
        assert(atan(Vec2f(1f, 0f), Vec2f(0f, 1f)) isCloseTo Vec2f(HALF_PI_FLOAT, 0f))
    }

    @Test
    fun `should invert hyperbolic functions`() {
        // then
        assert(asinh(sinh(0.5f)) isCloseTo 0.5f)
        assert(acosh(cosh(0.5f)) isCloseTo 0.5f)
        assert(atanh(tanh(0.5f)) isCloseTo 0.5f)
        assert(tanh(0.5f) isCloseTo sinh(0.5f) / cosh(0.5f))
    }

    @Test
    fun `should calculate exponential functions`() {
        // then
        assert(pow(2f, 3f) isCloseTo 8f)
        assert(pow(Vec3f(1f, 2f, 3f), Vec3f(2f)) isCloseTo Vec3f(1f, 4f, 9f))
        assert(exp(0f) isCloseTo 1f)
        assert(log(exp(2f)) isCloseTo 2f)
        assert(exp2(3f) isCloseTo 8f)
        assert(log2(8f) isCloseTo 3f)
        assert(sqrt(Vec2f(4f, 9f)) isCloseTo Vec2f(2f, 3f))
        assert(inversesqrt(4f) isCloseTo 0.5f)
    }

    @Test
    fun `should calculate sign and absolute value`() {
        // then
        assert(abs(Vec3f(-1f, 0f, 2f)) == Vec3f(1f, 0f, 2f))
        assert(sign(Vec3f(-5f, 0f, 5f)) == Vec3f(-1f, 0f, 1f))
    }

    @Test
    fun `should round`() {
        // given
        val v = Vec2f(-1.25f, 1.75f)

        // then
        assert(floor(v) == Vec2f(-2f, 1f))
        assert(ceil(v) == Vec2f(-1f, 2f))
        assert(trunc(v) == Vec2f(-1f, 1f))
        assert(round(v) == Vec2f(-1f, 2f))
    }

    @Test
    fun `should round a half to the even integer with roundEven`() {
        // then
        assert(roundEven(0.5f) == 0f)
        assert(roundEven(1.5f) == 2f)
        assert(roundEven(2.5f) == 2f)
        assert(roundEven(-1.5f) == -2f)
        assert(roundEven(1.25f) == 1f)
        assert(roundEven(Vec2f(0.5f, 1.5f)) == Vec2f(0f, 2f))
        assert(roundEven(Vec3f(2.5f, 3.5f, -0.5f)) == Vec3f(2f, 4f, 0f))
        assert(roundEven(Vec4f(-2.5f, 0.75f, 4.5f, 5.5f)) == Vec4f(-2f, 1f, 4f, 6f))
    }

    @Test
    fun `should calculate fract as distance from floor`() {
        // then
        assert(fract(1.25f) == 0.25f)
        assert(fract(-0.25f) == 0.75f)
        assert(fract(Vec2f(1.5f, -1.25f)) == Vec2f(0.5f, 0.75f))
    }

    @Test
    fun `should calculate mod with the sign of the divisor`() {
        // then
        assert(mod(5f, 3f) == 2f)
        assert(mod(-1f, 3f) == 2f)
        assert(mod(1f, -3f) == -2f)
        assert(mod(Vec2f(-1f, 4f), 3f) == Vec2f(2f, 1f))
        assert(mod(Vec2f(5f, 5f), Vec2f(3f, 4f)) == Vec2f(2f, 1f))
    }

    @Test
    fun `should calculate min and max`() {
        // given
        val a = Vec3f(1f, 5f, 3f)
        val b = Vec3f(4f, 2f, 3f)

        // then
        assert(min(1f, 2f) == 1f)
        assert(max(1f, 2f) == 2f)
        assert(min(a, b) == Vec3f(1f, 2f, 3f))
        assert(max(a, b) == Vec3f(4f, 5f, 3f))
        assert(min(a, 2f) == Vec3f(1f, 2f, 2f))
        assert(max(a, 2f) == Vec3f(2f, 5f, 3f))
    }

    @Test
    fun `should clamp`() {
        // then
        assert(clamp(5f, 0f, 1f) == 1f)
        assert(clamp(Vec3f(-1f, 0.5f, 5f), 0f, 1f) == Vec3f(0f, 0.5f, 1f))
        assert(clamp(Vec2f(-1f, 5f), Vec2f(0f, 1f), Vec2f(1f, 2f)) == Vec2f(0f, 2f))
    }

    @Test
    fun `should mix`() {
        // given
        val black = Vec3f(0f)
        val color = Vec3f(1f, 2f, 4f)

        // then
        assert(mix(2f, 4f, 0.5f) == 3f)
        assert(mix(black, color, 0f) == black)
        assert(mix(black, color, 1f) == color)
        assert(mix(black, color, 0.5f) == Vec3f(0.5f, 1f, 2f))
        assert(mix(black, color, Vec3f(0f, 0.5f, 1f)) == Vec3f(0f, 1f, 4f))
    }

    @Test
    fun `should step`() {
        // then
        assert(step(0.5f, 0.25f) == 0f)
        assert(step(0.5f, 0.5f) == 1f)
        assert(step(0.5f, Vec2f(0.25f, 0.75f)) == Vec2f(0f, 1f))
        assert(step(Vec2f(1f, 0f), Vec2f(0.5f)) == Vec2f(0f, 1f))
    }

    @Test
    fun `should smoothstep`() {
        // then
        assert(smoothstep(0f, 2f, -1f) == 0f)
        assert(smoothstep(0f, 2f, 0.5f) == 0.15625f)
        assert(smoothstep(0f, 2f, 1f) == 0.5f)
        assert(smoothstep(0f, 2f, 3f) == 1f)
        assert(smoothstep(0f, 2f, Vec2f(1f, 3f)) == Vec2f(0.5f, 1f))
        assert(smoothstep(Vec2f(0f, 1f), Vec2f(2f, 3f), Vec2f(1f)) == Vec2f(0.5f, 0f))
    }

    @Test
    fun `should calculate length and distance`() {
        // then
        assert(length(Vec2f(3f, 4f)) == 5f)
        assert(length(Vec3f(2f, 3f, 6f)) == 7f)
        assert(length(Vec4f(1f, 1f, 1f, 1f)) == 2f)
        assert(distance(Vec2f(1f, 1f), Vec2f(4f, 5f)) == 5f)
    }

    @Test
    fun `should calculate dot product`() {
        // then
        assert(dot(Vec2f(1f, 2f), Vec2f(3f, 4f)) == 11f)
        assert(dot(Vec3f(1f, 2f, 3f), Vec3f(4f, 5f, 6f)) == 32f)
        assert(dot(Vec4f(1f, 2f, 3f, 4f), Vec4f(5f, 6f, 7f, 8f)) == 70f)
    }

    @Test
    fun `should calculate right-handed cross product`() {
        // given
        val x = Vec3f(1f, 0f, 0f)
        val y = Vec3f(0f, 1f, 0f)
        val z = Vec3f(0f, 0f, 1f)

        // then
        assert(cross(x, y) == z)
        assert(cross(y, z) == x)
        assert(cross(z, x) == y)
        assert(cross(y, x) == -z)
    }

    @Test
    fun `should normalize`() {
        // then
        assert(normalize(Vec2f(3f, 4f)) isCloseTo Vec2f(0.6f, 0.8f))
        assert(normalize(Vec3f(0f, 0f, 5f)) isCloseTo Vec3f(0f, 0f, 1f))
        assert(normalize(Vec4f(2f)) isCloseTo Vec4f(0.5f))
    }

    @Test
    fun `should flip normal facing away with faceforward`() {
        // given
        val n = Vec3f(0f, 0f, 1f)

        // then
        assert(faceforward(n, Vec3f(0f, 0f, -1f), n) == n)
        assert(faceforward(n, Vec3f(0f, 0f, 1f), n) == -n)
    }

    @Test
    fun `should reflect`() {
        // then
        assert(reflect(Vec2f(1f, -1f), Vec2f(0f, 1f)) == Vec2f(1f, 1f))
        assert(reflect(Vec3f(1f, -1f, 2f), Vec3f(0f, 1f, 0f)) == Vec3f(1f, 1f, 2f))
    }

    @Test
    fun `should treat a scalar as a vector of one component`() {
        // then
        assert(length(-3f) == 3f)
        assert(distance(1f, 4f) == 3f)
        assert(dot(2f, 3f) == 6f)
        assert(normalize(-5f) == -1f)
        assert(normalize(0f).isNaN())
        assert(faceforward(2f, -1f, 1f) == 2f)
        assert(faceforward(2f, 1f, 1f) == -2f)
        assert(reflect(3f, 1f) == -3f)
        assert(refract(1f, -1f, 0.5f) == 1f)
        assert(refract(0.5f, 1f, 2f) == 0f)
    }

    @Test
    fun `should refract`() {
        // given
        val n = Vec3f(0f, 1f, 0f)
        val i = normalize(Vec3f(1f, -1f, 0f))

        // when
        val refracted = refract(i, n, 0.5f)

        // then the ratio of sines follows Snell's law
        assert(refracted isCloseTo Vec3f(sqrt(0.125f), -sqrt(0.875f), 0f))
        assert(refract(i, n, 1f) isCloseTo i)
    }

    @Test
    fun `should refract to zero on total internal reflection`() {
        // given
        val i = normalize(Vec3f(1f, -1f, 0f))

        // when
        val refracted = refract(i, Vec3f(0f, 1f, 0f), 1.5f)

        // then
        assert(refracted == Vec3f(0f))
    }

}
