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

/** Eases [t] between 0 and 1, so that also the second derivative is 0 at both ends, and no edges of the cells are visible. */
internal fun fade(t: Double): Double = t * t * t * (t * (t * 6.0 - 15.0) + 10.0)

/** Unlike `mix()` it multiplies only once. */
internal fun lerp(a: Double, b: Double, t: Double): Double = a + (b - a) * t
