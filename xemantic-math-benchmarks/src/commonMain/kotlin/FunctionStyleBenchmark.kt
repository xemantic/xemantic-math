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

@file:Suppress("NOTHING_TO_INLINE")

package com.xemantic.math.benchmarks

import com.xemantic.math.*
import kotlinx.benchmark.*

/** The ways of writing a component-wise function, declared below instead of using the ones of the library. */
@State(Scope.Benchmark)
class FunctionStyleBenchmark {

    private val values = FloatArray(COUNT * 4) { 0.1f + it * 0.01f }

    @Benchmark
    fun map(): Float = values.sumOfVectors { mapped(it) }

    @Benchmark
    fun components(): Float = values.sumOfVectors { componentWise(it) }

    @Benchmark
    fun inlineMap(): Float = values.sumOfVectors { inlineMapped(it) }

    @Benchmark
    fun inlineComponents(): Float = values.sumOfVectors { inlineComponentWise(it) }

}

// the same as the internal one of the library
private inline fun Vec4f.mapComponents(f: (Float) -> Float): Vec4f = Vec4f(f(x), f(y), f(z), f(w))

private fun mapped(x: Vec4f): Vec4f = x.mapComponents { inversesqrt(it) }

private fun componentWise(x: Vec4f): Vec4f =
    Vec4f(inversesqrt(x.x), inversesqrt(x.y), inversesqrt(x.z), inversesqrt(x.w))

private inline fun inlineMapped(x: Vec4f): Vec4f = x.mapComponents { inversesqrt(it) }

private inline fun inlineComponentWise(x: Vec4f): Vec4f =
    Vec4f(inversesqrt(x.x), inversesqrt(x.y), inversesqrt(x.z), inversesqrt(x.w))
