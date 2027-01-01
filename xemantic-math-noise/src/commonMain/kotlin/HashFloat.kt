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

package com.xemantic.math.noise

import com.xemantic.math.Vec2f
import com.xemantic.math.Vec3f
import kotlin.math.floor

/**
 * A random number from 0 up to, but not including 1, which is always the same for the same [p].
 *
 * The number is the same for the whole cell of the size 1, so multiply [p] to have smaller ones,
 * and take a vector with one more component to have another set of numbers:
 *
 * ```
 * val brightness = hash(uv * 64.0f)
 * val cell = floor(uv * 64.0f)
 * val size = hash(Vec3f(cell, 1.0f))
 * val hue = hash(Vec3f(cell, 2.0f))
 * ```
 *
 * It is calculated on integers, so unlike `fract(sin(x) * 43758.5453)` it does not depend on the precision.
 * The components of [p] have to fit into an `Int`, beyond that the result is undefined on the GPU.
 */
public fun hash(p: Float): Float = fraction(hashOf(cell(p)))

public fun hash(p: Vec2f): Float = fraction(hashOf(cell(p.x), cell(p.y)))

public fun hash(p: Vec3f): Float = fraction(hashOf(cell(p.x), cell(p.y), cell(p.z)))

private fun cell(x: Float): Int = floor(x).toInt()

/** Takes only as many bits as are exact in single precision, which also never rounds up to 1. */
private fun fraction(hash: Int): Float = (hash ushr 8).toFloat() * (1.0f / 16777216.0f)
