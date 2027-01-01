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

private const val SEED: Int = -0x61c88647 // 0x9e3779b9, so that the hash of zeros is not 0

internal fun hashOf(x: Int): Int = mixed(x + SEED)

internal fun hashOf(x: Int, y: Int): Int = mixed(x + mixed(y + SEED))

internal fun hashOf(x: Int, y: Int, z: Int): Int = mixed(x + mixed(y + mixed(z + SEED)))

/**
 * Changes about a half of the bits, when one bit of [x] changes.
 *
 * The constants come from [hash-prospector](https://github.com/skeeto/hash-prospector), which is in the public domain.
 */
private fun mixed(x: Int): Int {
    val a = (x xor (x ushr 16)) * 0x21f0aaad
    val b = (a xor (a ushr 15)) * 0x735a2d97
    return b xor (b ushr 15)
}
