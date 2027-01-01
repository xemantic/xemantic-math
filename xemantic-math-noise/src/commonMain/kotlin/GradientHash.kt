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

// The choice of a gradient for gradientNoise(). The corners share the first steps, which are the ones of repeatingNoise(),
// but these alone let the pattern nearly repeat after a few cells, so one more multiplication follows,
// and only the highest bits are taken, because they depend on all the others. Changing anything here changes the pattern.

/** Spreads the [seed] over all the bits, otherwise the seeds 0 and 1 would only swap neighboring cells. */
internal fun seeded(seed: Int): Int = seed * -1640531527 // 2654435769u

/** One of 8 directions, from 0 to 7. */
internal fun directionOf(hash: Int): Int = (hash * LAST) ushr 29

/** One of the 12 edges of a cube, from 0 to 11. */
internal fun edgeOf(hash: Int): Int = (((hash * LAST) ushr 16) * 12) ushr 16

private const val LAST: Int = 668265263

/** Added to the seed for each octave of `fbm()`, so that they do not share the noise with each other, nor with another seed. */
internal const val NEXT_OCTAVE: Int = 0x5851F42D
