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

/** Compares components for `equals`: `0.0` equals `-0.0`, and `NaN` equals `NaN`. */
internal infix fun Double.sameAs(
    other: Double
): Boolean = this == other || (isNaN() && other.isNaN())

/** Hashes a component consistently with [sameAs]: adding `0.0` turns `-0.0` into `0.0`. */
internal fun Double.normalizedHash(): Int = (this + 0.0).hashCode()

@PublishedApi
internal inline fun Vec2.map(
    f: (Double) -> Double
): Vec2 = Vec2(f(x), f(y))

@PublishedApi
internal inline fun Vec2.zip(
    other: Vec2,
    f: (Double, Double) -> Double
): Vec2 = Vec2(f(x, other.x), f(y, other.y))

@PublishedApi
internal inline fun Vec3.map(
    f: (Double) -> Double
): Vec3 = Vec3(f(x), f(y), f(z))

@PublishedApi
internal inline fun Vec3.zip(
    other: Vec3,
    f: (Double, Double) -> Double
): Vec3 = Vec3(f(x, other.x), f(y, other.y), f(z, other.z))

@PublishedApi
internal inline fun Vec4.map(
    f: (Double) -> Double
): Vec4 = Vec4(f(x), f(y), f(z), f(w))

@PublishedApi
internal inline fun Vec4.zip(
    other: Vec4,
    f: (Double, Double) -> Double
): Vec4 = Vec4(f(x, other.x), f(y, other.y), f(z, other.z), f(w, other.w))
