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

/** Compares components for `equals`: `0f` equals `-0f`, and `NaN` equals `NaN`. */
internal infix fun Float.sameAs(
    other: Float
): Boolean = this == other || (isNaN() && other.isNaN())

/** Hashes a component consistently with [sameAs]: adding `0f` turns `-0f` into `0f`. */
internal fun Float.normalizedHash(): Int = (this + 0f).hashCode()

@PublishedApi
internal inline fun Vec2f.map(
    f: (Float) -> Float
): Vec2f = Vec2f(f(x), f(y))

@PublishedApi
internal inline fun Vec2f.zip(
    other: Vec2f,
    f: (Float, Float) -> Float
): Vec2f = Vec2f(f(x, other.x), f(y, other.y))

@PublishedApi
internal inline fun Vec3f.map(
    f: (Float) -> Float
): Vec3f = Vec3f(f(x), f(y), f(z))

@PublishedApi
internal inline fun Vec3f.zip(
    other: Vec3f,
    f: (Float, Float) -> Float
): Vec3f = Vec3f(f(x, other.x), f(y, other.y), f(z, other.z))

@PublishedApi
internal inline fun Vec4f.map(
    f: (Float) -> Float
): Vec4f = Vec4f(f(x), f(y), f(z), f(w))

@PublishedApi
internal inline fun Vec4f.zip(
    other: Vec4f,
    f: (Float, Float) -> Float
): Vec4f = Vec4f(f(x, other.x), f(y, other.y), f(z, other.z), f(w, other.w))
