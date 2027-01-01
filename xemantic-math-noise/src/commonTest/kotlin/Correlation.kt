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

import kotlin.math.abs
import kotlin.math.sqrt

/** From 0 for numbers which have nothing in common, to 1 for the same ones, or their opposite. The average of both has to be 0. */
internal fun correlation(a: List<Double>, b: List<Double>): Double {
    var ab = 0.0
    var aa = 0.0
    var bb = 0.0
    for (i in a.indices) {
        ab += a[i] * b[i]
        aa += a[i] * a[i]
        bb += b[i] * b[i]
    }
    return abs(ab) / sqrt(aa * bb)
}
