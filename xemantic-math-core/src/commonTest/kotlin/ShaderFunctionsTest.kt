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

private const val PI = kotlin.math.PI

private const val HALF_PI = kotlin.math.PI / 2.0

class ShaderFunctionsTest {

    @Test
    fun `should convert angles`() {
        // then
        assert(radians(180.0) isCloseTo PI)
        assert(degrees(HALF_PI) isCloseTo 90.0)
        assert(radians(Vec2(180.0, 90.0)) isCloseTo Vec2(PI, HALF_PI))
    }

    @Test
    fun `should calculate trigonometric functions`() {
        // then
        assert(sin(HALF_PI) isCloseTo 1.0)
        assert(cos(PI) isCloseTo -1.0)
        assert(tan(PI / 4.0) isCloseTo 1.0)
        assert(asin(1.0) isCloseTo HALF_PI)
        assert(acos(1.0) isCloseTo 0.0)
        assert(atan(1.0) isCloseTo PI / 4.0)
        assert(sin(Vec3(0.0, HALF_PI, PI)) isCloseTo Vec3(0.0, 1.0, 0.0))
        assert(cos(Vec2(0.0, HALF_PI)) isCloseTo Vec2(1.0, 0.0))
        assert(atan(Vec4(0.0, 1.0, -1.0, 0.0)) isCloseTo Vec4(0.0, PI / 4.0, -PI / 4.0, 0.0))
    }

    @Test
    fun `should respect quadrant in two-argument atan`() {
        // then
        assert(atan(1.0, -1.0) isCloseTo 3.0 * PI / 4.0)
        assert(atan(-1.0, -1.0) isCloseTo -3.0 * PI / 4.0)
        assert(atan(Vec2(1.0, 0.0), Vec2(0.0, 1.0)) isCloseTo Vec2(HALF_PI, 0.0))
    }

    @Test
    fun `should invert hyperbolic functions`() {
        // then
        assert(asinh(sinh(0.5)) isCloseTo 0.5)
        assert(acosh(cosh(0.5)) isCloseTo 0.5)
        assert(atanh(tanh(0.5)) isCloseTo 0.5)
        assert(tanh(0.5) isCloseTo sinh(0.5) / cosh(0.5))
    }

    @Test
    fun `should calculate exponential functions`() {
        // then
        assert(pow(2.0, 3.0) isCloseTo 8.0)
        assert(pow(Vec3(1.0, 2.0, 3.0), Vec3(2.0)) isCloseTo Vec3(1.0, 4.0, 9.0))
        assert(exp(0.0) isCloseTo 1.0)
        assert(log(exp(2.0)) isCloseTo 2.0)
        assert(exp2(3.0) isCloseTo 8.0)
        assert(log2(8.0) isCloseTo 3.0)
        assert(sqrt(Vec2(4.0, 9.0)) isCloseTo Vec2(2.0, 3.0))
        assert(inversesqrt(4.0) isCloseTo 0.5)
    }

    @Test
    fun `should calculate sign and absolute value`() {
        // then
        assert(abs(Vec3(-1.0, 0.0, 2.0)) == Vec3(1.0, 0.0, 2.0))
        assert(sign(Vec3(-5.0, 0.0, 5.0)) == Vec3(-1.0, 0.0, 1.0))
    }

    @Test
    fun `should round`() {
        // given
        val v = Vec2(-1.25, 1.75)

        // then
        assert(floor(v) == Vec2(-2.0, 1.0))
        assert(ceil(v) == Vec2(-1.0, 2.0))
        assert(trunc(v) == Vec2(-1.0, 1.0))
        assert(round(v) == Vec2(-1.0, 2.0))
    }

    @Test
    fun `should round a half to the even integer with roundEven`() {
        // then
        assert(roundEven(0.5) == 0.0)
        assert(roundEven(1.5) == 2.0)
        assert(roundEven(2.5) == 2.0)
        assert(roundEven(-1.5) == -2.0)
        assert(roundEven(1.25) == 1.0)
        assert(roundEven(Vec2(0.5, 1.5)) == Vec2(0.0, 2.0))
        assert(roundEven(Vec3(2.5, 3.5, -0.5)) == Vec3(2.0, 4.0, 0.0))
        assert(roundEven(Vec4(-2.5, 0.75, 4.5, 5.5)) == Vec4(-2.0, 1.0, 4.0, 6.0))
    }

    @Test
    fun `should calculate fract as distance from floor`() {
        // then
        assert(fract(1.25) == 0.25)
        assert(fract(-0.25) == 0.75)
        assert(fract(Vec2(1.5, -1.25)) == Vec2(0.5, 0.75))
    }

    @Test
    fun `should calculate mod with the sign of the divisor`() {
        // then
        assert(mod(5.0, 3.0) == 2.0)
        assert(mod(-1.0, 3.0) == 2.0)
        assert(mod(1.0, -3.0) == -2.0)
        assert(mod(Vec2(-1.0, 4.0), 3.0) == Vec2(2.0, 1.0))
        assert(mod(Vec2(5.0, 5.0), Vec2(3.0, 4.0)) == Vec2(2.0, 1.0))
    }

    @Test
    fun `should calculate min and max`() {
        // given
        val a = Vec3(1.0, 5.0, 3.0)
        val b = Vec3(4.0, 2.0, 3.0)

        // then
        assert(min(1.0, 2.0) == 1.0)
        assert(max(1.0, 2.0) == 2.0)
        assert(min(a, b) == Vec3(1.0, 2.0, 3.0))
        assert(max(a, b) == Vec3(4.0, 5.0, 3.0))
        assert(min(a, 2.0) == Vec3(1.0, 2.0, 2.0))
        assert(max(a, 2.0) == Vec3(2.0, 5.0, 3.0))
    }

    @Test
    fun `should clamp`() {
        // then
        assert(clamp(5.0, 0.0, 1.0) == 1.0)
        assert(clamp(Vec3(-1.0, 0.5, 5.0), 0.0, 1.0) == Vec3(0.0, 0.5, 1.0))
        assert(clamp(Vec2(-1.0, 5.0), Vec2(0.0, 1.0), Vec2(1.0, 2.0)) == Vec2(0.0, 2.0))
    }

    @Test
    fun `should mix`() {
        // given
        val black = Vec3(0.0)
        val color = Vec3(1.0, 2.0, 4.0)

        // then
        assert(mix(2.0, 4.0, 0.5) == 3.0)
        assert(mix(black, color, 0.0) == black)
        assert(mix(black, color, 1.0) == color)
        assert(mix(black, color, 0.5) == Vec3(0.5, 1.0, 2.0))
        assert(mix(black, color, Vec3(0.0, 0.5, 1.0)) == Vec3(0.0, 1.0, 4.0))
    }

    @Test
    fun `should step`() {
        // then
        assert(step(0.5, 0.25) == 0.0)
        assert(step(0.5, 0.5) == 1.0)
        assert(step(0.5, Vec2(0.25, 0.75)) == Vec2(0.0, 1.0))
        assert(step(Vec2(1.0, 0.0), Vec2(0.5)) == Vec2(0.0, 1.0))
    }

    @Test
    fun `should smoothstep`() {
        // then
        assert(smoothstep(0.0, 2.0, -1.0) == 0.0)
        assert(smoothstep(0.0, 2.0, 0.5) == 0.15625)
        assert(smoothstep(0.0, 2.0, 1.0) == 0.5)
        assert(smoothstep(0.0, 2.0, 3.0) == 1.0)
        assert(smoothstep(0.0, 2.0, Vec2(1.0, 3.0)) == Vec2(0.5, 1.0))
        assert(smoothstep(Vec2(0.0, 1.0), Vec2(2.0, 3.0), Vec2(1.0)) == Vec2(0.5, 0.0))
    }

    @Test
    fun `should calculate length and distance`() {
        // then
        assert(length(Vec2(3.0, 4.0)) == 5.0)
        assert(length(Vec3(2.0, 3.0, 6.0)) == 7.0)
        assert(length(Vec4(1.0, 1.0, 1.0, 1.0)) == 2.0)
        assert(distance(Vec2(1.0, 1.0), Vec2(4.0, 5.0)) == 5.0)
    }

    @Test
    fun `should calculate dot product`() {
        // then
        assert(dot(Vec2(1.0, 2.0), Vec2(3.0, 4.0)) == 11.0)
        assert(dot(Vec3(1.0, 2.0, 3.0), Vec3(4.0, 5.0, 6.0)) == 32.0)
        assert(dot(Vec4(1.0, 2.0, 3.0, 4.0), Vec4(5.0, 6.0, 7.0, 8.0)) == 70.0)
    }

    @Test
    fun `should calculate right-handed cross product`() {
        // given
        val x = Vec3(1.0, 0.0, 0.0)
        val y = Vec3(0.0, 1.0, 0.0)
        val z = Vec3(0.0, 0.0, 1.0)

        // then
        assert(cross(x, y) == z)
        assert(cross(y, z) == x)
        assert(cross(z, x) == y)
        assert(cross(y, x) == -z)
    }

    @Test
    fun `should normalize`() {
        // then
        assert(normalize(Vec2(3.0, 4.0)) isCloseTo Vec2(0.6, 0.8))
        assert(normalize(Vec3(0.0, 0.0, 5.0)) isCloseTo Vec3(0.0, 0.0, 1.0))
        assert(normalize(Vec4(2.0)) isCloseTo Vec4(0.5))
    }

    @Test
    fun `should flip normal facing away with faceforward`() {
        // given
        val n = Vec3(0.0, 0.0, 1.0)

        // then
        assert(faceforward(n, Vec3(0.0, 0.0, -1.0), n) == n)
        assert(faceforward(n, Vec3(0.0, 0.0, 1.0), n) == -n)
    }

    @Test
    fun `should reflect`() {
        // then
        assert(reflect(Vec2(1.0, -1.0), Vec2(0.0, 1.0)) == Vec2(1.0, 1.0))
        assert(reflect(Vec3(1.0, -1.0, 2.0), Vec3(0.0, 1.0, 0.0)) == Vec3(1.0, 1.0, 2.0))
    }

    @Test
    fun `should treat a scalar as a vector of one component`() {
        // then
        assert(length(-3.0) == 3.0)
        assert(distance(1.0, 4.0) == 3.0)
        assert(dot(2.0, 3.0) == 6.0)
        assert(normalize(-5.0) == -1.0)
        assert(normalize(0.0).isNaN())
        assert(faceforward(2.0, -1.0, 1.0) == 2.0)
        assert(faceforward(2.0, 1.0, 1.0) == -2.0)
        assert(reflect(3.0, 1.0) == -3.0)
        assert(refract(1.0, -1.0, 0.5) == 1.0)
        assert(refract(0.5, 1.0, 2.0) == 0.0)
    }

    @Test
    fun `should refract`() {
        // given
        val n = Vec3(0.0, 1.0, 0.0)
        val i = normalize(Vec3(1.0, -1.0, 0.0))

        // when
        val refracted = refract(i, n, 0.5)

        // then the ratio of sines follows Snell's law
        assert(refracted isCloseTo Vec3(sqrt(0.125), -sqrt(0.875), 0.0))
        assert(refract(i, n, 1.0) isCloseTo i)
    }

    @Test
    fun `should refract to zero on total internal reflection`() {
        // given
        val i = normalize(Vec3(1.0, -1.0, 0.0))

        // when
        val refracted = refract(i, Vec3(0.0, 1.0, 0.0), 1.5)

        // then
        assert(refracted == Vec3(0.0))
    }

}
