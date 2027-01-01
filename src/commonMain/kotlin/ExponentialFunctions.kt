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

import kotlin.math.pow as toPower

/** Raises [x] to the power of [y]. */
public inline fun pow(x: Double, y: Double): Double = x.toPower(y)

public inline fun pow(x: Vec2, y: Vec2): Vec2 = x.zip(y) { l, r -> pow(l, r) }

public inline fun pow(x: Vec3, y: Vec3): Vec3 = x.zip(y) { l, r -> pow(l, r) }

public inline fun pow(x: Vec4, y: Vec4): Vec4 = x.zip(y) { l, r -> pow(l, r) }

/** Natural exponentiation. */
public inline fun exp(x: Vec2): Vec2 = x.map { kotlin.math.exp(it) }

public inline fun exp(x: Vec3): Vec3 = x.map { kotlin.math.exp(it) }

public inline fun exp(x: Vec4): Vec4 = x.map { kotlin.math.exp(it) }

/** Natural logarithm, called `ln` in Kotlin. */
public inline fun log(x: Double): Double = kotlin.math.ln(x)

public inline fun log(x: Vec2): Vec2 = x.map { log(it) }

public inline fun log(x: Vec3): Vec3 = x.map { log(it) }

public inline fun log(x: Vec4): Vec4 = x.map { log(it) }

/** Raises 2 to the power of [x]. */
public inline fun exp2(x: Double): Double = 2.0.toPower(x)

public inline fun exp2(x: Vec2): Vec2 = x.map { exp2(it) }

public inline fun exp2(x: Vec3): Vec3 = x.map { exp2(it) }

public inline fun exp2(x: Vec4): Vec4 = x.map { exp2(it) }

/** Base 2 logarithm. */
public inline fun log2(x: Vec2): Vec2 = x.map { kotlin.math.log2(it) }

public inline fun log2(x: Vec3): Vec3 = x.map { kotlin.math.log2(it) }

public inline fun log2(x: Vec4): Vec4 = x.map { kotlin.math.log2(it) }

/** Square root. */
public inline fun sqrt(x: Vec2): Vec2 = x.map { kotlin.math.sqrt(it) }

public inline fun sqrt(x: Vec3): Vec3 = x.map { kotlin.math.sqrt(it) }

public inline fun sqrt(x: Vec4): Vec4 = x.map { kotlin.math.sqrt(it) }

/** `1 / sqrt(x)` */
public inline fun inversesqrt(x: Double): Double = 1.0 / kotlin.math.sqrt(x)

public inline fun inversesqrt(x: Vec2): Vec2 = x.map { inversesqrt(it) }

public inline fun inversesqrt(x: Vec3): Vec3 = x.map { inversesqrt(it) }

public inline fun inversesqrt(x: Vec4): Vec4 = x.map { inversesqrt(it) }
