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

// The hash of a corner for repeatingNoise(), and the first steps of the one for gradientNoise() and fbm() (see GradientHash.kt).
// It goes through the coordinates one after another, so corners which share the first ones share the work too.
// Changing anything here changes the pattern of all three.

/**
 * The seed spread over all the bits, once for a noise value.
 *
 * Without it a seed smaller than the number of cells would only change the order of the columns,
 * for example the seed 4 with 8 cells would give the noise of the seed 0 moved by half of the texture.
 * The seed 0 stays 0.
 */
internal fun hashedSeed(seed: Int): Int {
    val h = seed * 668265263
    return h xor (h ushr 15)
}

internal fun hashedX(hashSeed: Int, i: Int): Int {
    val h = (hashSeed xor i) * -1640531535 // 2654435761u
    return h xor (h ushr 15)
}

internal fun hashedY(hashX: Int, j: Int): Int {
    val h = (hashX xor j) * -2048144777 // 2246822519u
    return h xor (h ushr 13)
}

internal fun hashedZ(hashXY: Int, k: Int): Int {
    val h = (hashXY xor k) * -1028477379 // 3266489917u
    return h xor (h ushr 16)
}

/** The cell from 0 up to, but not including [cells], without a division for the ones already there. */
internal fun wrapped(i: Int, cells: Int): Int = if (i >= 0 && i < cells) i else i.mod(cells)

/** The cell after the already wrapped [i]. */
internal fun next(i: Int, cells: Int): Int = if (i + 1 == cells) 0 else i + 1

/**
 * The plane of the gradient, 0 for xy, 1 for yz, and 2 for xz.
 *
 * The pattern is defined by `kind = (hash and 0x7FFFFFFF) % 12`, where `kind / 4` is the plane (xy, xz, yz), and the 2 lowest bits are the signs.
 * As 12 is 4 * 3, these bits are the ones of the hash, and the plane is the rest of `n = (hash and 0x7FFFFFFF) ushr 2` divided by 3.
 * Multiplied by the inverse of 3 modulo 2^32, `3 * q` gives `q`, `3 * q + 1` gives `q + 0xAAAAAAAB`, and `3 * q + 2` gives `q + 0x55555556`.
 * As `q` is less than 2^28, the 2 highest bits are 0, 2 and 1, so no division is needed.
 */
internal fun planeOf(hash: Int): Int = (((hash and 0x7FFFFFFF) ushr 2) * -0x55555555) ushr 30
