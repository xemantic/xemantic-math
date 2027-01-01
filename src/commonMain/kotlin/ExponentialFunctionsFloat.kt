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
public inline fun pow(x: Float, y: Float): Float = x.toPower(y)

public inline fun pow(x: Vec2f, y: Vec2f): Vec2f = x.zip(y) { l, r -> pow(l, r) }

public inline fun pow(x: Vec3f, y: Vec3f): Vec3f = x.zip(y) { l, r -> pow(l, r) }

public inline fun pow(x: Vec4f, y: Vec4f): Vec4f = x.zip(y) { l, r -> pow(l, r) }

/** Natural exponentiation. */
public inline fun exp(x: Vec2f): Vec2f = x.map { kotlin.math.exp(it) }

public inline fun exp(x: Vec3f): Vec3f = x.map { kotlin.math.exp(it) }

public inline fun exp(x: Vec4f): Vec4f = x.map { kotlin.math.exp(it) }

/** Natural logarithm, called `ln` in Kotlin. */
public inline fun log(x: Float): Float = kotlin.math.ln(x)

public inline fun log(x: Vec2f): Vec2f = x.map { log(it) }

public inline fun log(x: Vec3f): Vec3f = x.map { log(it) }

public inline fun log(x: Vec4f): Vec4f = x.map { log(it) }

/** Raises 2 to the power of [x]. */
public inline fun exp2(x: Float): Float = 2f.toPower(x)

public inline fun exp2(x: Vec2f): Vec2f = x.map { exp2(it) }

public inline fun exp2(x: Vec3f): Vec3f = x.map { exp2(it) }

public inline fun exp2(x: Vec4f): Vec4f = x.map { exp2(it) }

/** Base 2 logarithm. */
public inline fun log2(x: Vec2f): Vec2f = x.map { kotlin.math.log2(it) }

public inline fun log2(x: Vec3f): Vec3f = x.map { kotlin.math.log2(it) }

public inline fun log2(x: Vec4f): Vec4f = x.map { kotlin.math.log2(it) }

/** Square root. */
public inline fun sqrt(x: Vec2f): Vec2f = x.map { kotlin.math.sqrt(it) }

public inline fun sqrt(x: Vec3f): Vec3f = x.map { kotlin.math.sqrt(it) }

public inline fun sqrt(x: Vec4f): Vec4f = x.map { kotlin.math.sqrt(it) }

/** `1 / sqrt(x)` */
public inline fun inversesqrt(x: Float): Float = 1f / kotlin.math.sqrt(x)

public inline fun inversesqrt(x: Vec2f): Vec2f = x.map { inversesqrt(it) }

public inline fun inversesqrt(x: Vec3f): Vec3f = x.map { inversesqrt(it) }

public inline fun inversesqrt(x: Vec4f): Vec4f = x.map { inversesqrt(it) }
