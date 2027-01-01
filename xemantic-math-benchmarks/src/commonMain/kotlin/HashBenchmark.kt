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

package com.xemantic.math.benchmarks

import com.xemantic.math.Vec2
import com.xemantic.math.Vec2f
import com.xemantic.math.dot
import com.xemantic.math.fract
import com.xemantic.math.noise.hash
import kotlinx.benchmark.*
import kotlin.math.sin

/** The hash function of the library, compared to the one common in shaders, which depends on the precision. */
@State(Scope.Benchmark)
class HashBenchmark {

    private val positions = FloatArray(COUNT * 2) { (it * 7919 % 4099) * 1f - 2000f }

    @Benchmark
    fun integers(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 2
            val p = Vec2f(positions[o], positions[o + 1])
            sum += hash(p)
        }
        return sum
    }

    @Benchmark
    fun sine(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 2
            val p = Vec2f(positions[o], positions[o + 1])
            sum += fract(sin(dot(p, Vec2f(12.9898f, 78.233f))) * 43758.5453f)
        }
        return sum
    }

    @Benchmark
    fun doubleIntegers(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 2
            val p = Vec2(positions[o].toDouble(), positions[o + 1].toDouble())
            sum += hash(p)
        }
        return sum
    }

    @Benchmark
    fun doubleSine(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 2
            val p = Vec2(positions[o].toDouble(), positions[o + 1].toDouble())
            sum += fract(sin(dot(p, Vec2(12.9898, 78.233))) * 43758.5453)
        }
        return sum
    }

}
