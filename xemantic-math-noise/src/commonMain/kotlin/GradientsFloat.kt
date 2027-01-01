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

/*
 * The hash function and the scaling of gradients come from
 * https://github.com/stegu/webgl-noise, which has the following license:
 *
 * Copyright (C) 2011 by Ashima Arts (Simplex noise)
 * Copyright (C) 2011-2016 by Stefan Gustavson (Classic noise and others)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.xemantic.math.noise

import kotlin.math.abs
import kotlin.math.floor

/** Wraps a whole number, before it gets too big for the hash function to be exact in 32 bits. */
internal fun mod289(x: Float): Float = x - floor(x * (1.0f / 289.0f)) * 289.0f

/** Hashes a whole number to one between 0 and 288. All the numbers on the way are exact in 32 bits too. */
internal fun permute(x: Float): Float = mod289((x * 34.0f + 10.0f) * x)

/** Approximates `1 / sqrt(r)`, for an [r] close to 0.7. */
internal fun inverseSqrtNear07(r: Float): Float = 1.79284291400159f - 0.85373472095314f * r

/**
 * Divides whole numbers by 7, and rounds down.
 *
 * A half is added to stay away from the whole numbers, because there the rounding error decides,
 * which is different for each precision.
 */
internal fun divideBy7(x: Float): Float = floor((x + 0.5f) * (1.0f / 7.0f))

/** The dot product of [x], [y] with one of 41 gradients, which are spread over a diamond. */
internal fun gradient2(hash: Float, x: Float, y: Float): Float {
    val t = hash * (1.0f / 41.0f)
    val u = 2.0f * (t - floor(t)) - 1.0f
    val gy = abs(u) - 0.5f
    val gx = u - floor(u + 0.5f)
    return inverseSqrtNear07(gx * gx + gy * gy) * (gx * x + gy * y)
}
