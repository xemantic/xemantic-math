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

package com.xemantic.math.noise

import com.xemantic.math.Vec2f
import com.xemantic.math.Vec3f

/**
 * Two-dimensional fractal noise (fractional Brownian motion), roughly between -1 and 1: [gradientNoise] with finer and finer details,
 * for clouds, mountains, or stains.
 *
 * Each of the [octaves] is twice as fine as the one before, and [gain] times as strong.
 * The first one has the strength `1 - gain`, so the sum stays in the range, and more octaves only add details.
 * Each costs as much as one [gradientNoise].
 * With less than 1 octave the result is 0.
 *
 * The details are also shifted, and have their own seeds, otherwise the noise would be 0 at all whole numbers.
 *
 * The position is doubled for each octave, so the components of [p] multiplied by 2 to the power of `octaves - 1` have to fit into an `Int`,
 * beyond that the result is undefined.
 * Already above 2 to the power of 23 a `Float` has no fraction, so such an octave gives 0.
 *
 * @param p the position, the cells of the first octave have the size 1.
 * @param octaves the number of noises added together, details smaller than a pixel only flicker.
 * @param gain from 0 up to, but not including 1, a higher one is rougher.
 * @param seed another one gives another noise.
 */
public fun fbm(p: Vec2f, octaves: Int, gain: Float = 0.5f, seed: Int = 0): Float = fbmAt(p.x, p.y, octaves, gain, hashedSeed(seed))

/**
 * Three-dimensional fractal noise (fractional Brownian motion), roughly between -1 and 1: [gradientNoise] with finer and finer details,
 * for clouds, mountains, or stains.
 *
 * Each of the [octaves] is twice as fine as the one before, and [gain] times as strong.
 * The first one has the strength `1 - gain`, so the sum stays in the range, and more octaves only add details.
 * Each costs as much as one [gradientNoise].
 * With less than 1 octave the result is 0.
 *
 * The details are also shifted, and have their own seeds, otherwise the noise would be 0 at all whole numbers.
 *
 * The position is doubled for each octave, so the components of [p] multiplied by 2 to the power of `octaves - 1` have to fit into an `Int`,
 * beyond that the result is undefined.
 * Already above 2 to the power of 23 a `Float` has no fraction, so such an octave gives 0.
 *
 * @param p the position, the cells of the first octave have the size 1.
 * @param octaves the number of noises added together, details smaller than a pixel only flicker.
 * @param gain from 0 up to, but not including 1, a higher one is rougher.
 * @param seed another one gives another noise.
 */
public fun fbm(p: Vec3f, octaves: Int, gain: Float = 0.5f, seed: Int = 0): Float = fbmAt(p.x, p.y, p.z, octaves, gain, hashedSeed(seed))

private fun fbmAt(px: Float, py: Float, octaves: Int, gain: Float, hashedSeed: Int): Float {
    var x = px
    var y = py
    var hashSeed = hashedSeed
    var amplitude = 1.0f - gain
    var sum = 0.0f
    for (i in 0 until octaves) {
        sum += amplitude * gradientNoiseAt(x, y, hashSeed)
        // the shifts are exact in both precisions
        x = x * 2.0f + 0.3125f
        y = y * 2.0f + 0.5625f
        hashSeed += NEXT_OCTAVE
        amplitude *= gain
    }
    return sum
}

private fun fbmAt(px: Float, py: Float, pz: Float, octaves: Int, gain: Float, hashedSeed: Int): Float {
    var x = px
    var y = py
    var z = pz
    var hashSeed = hashedSeed
    var amplitude = 1.0f - gain
    var sum = 0.0f
    for (i in 0 until octaves) {
        sum += amplitude * gradientNoiseAt(x, y, z, hashSeed)
        x = x * 2.0f + 0.3125f
        y = y * 2.0f + 0.5625f
        z = z * 2.0f + 0.8125f
        hashSeed += NEXT_OCTAVE
        amplitude *= gain
    }
    return sum
}
