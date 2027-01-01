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

import com.xemantic.math.*
import kotlinx.benchmark.*

/** Vertices of a mesh transformed by a matrix. */
@State(Scope.Benchmark)
class TransformBenchmark {

    private val m = FloatArray(16) { 0.1f + it * 0.05f }
    private val vertices = FloatArray(COUNT * 3) { (it % 13) * 0.1f - 0.6f }
    private val transformed = FloatArray(COUNT * 3)

    @Benchmark
    fun vectors(): FloatArray {
        val matrix = Mat4f(
            m[0], m[1], m[2], m[3],
            m[4], m[5], m[6], m[7],
            m[8], m[9], m[10], m[11],
            m[12], m[13], m[14], m[15]
        )
        for (i in 0 until COUNT) {
            val o = i * 3
            val v = matrix * Vec4f(vertices[o], vertices[o + 1], vertices[o + 2], 1f)
            transformed[o] = v.x
            transformed[o + 1] = v.y
            transformed[o + 2] = v.z
        }
        return transformed
    }

    @Benchmark
    fun scalars(): FloatArray {
        val m = m
        val m00 = m[0]
        val m01 = m[1]
        val m02 = m[2]
        val m10 = m[4]
        val m11 = m[5]
        val m12 = m[6]
        val m20 = m[8]
        val m21 = m[9]
        val m22 = m[10]
        val m30 = m[12]
        val m31 = m[13]
        val m32 = m[14]
        for (i in 0 until COUNT) {
            val o = i * 3
            val x = vertices[o]
            val y = vertices[o + 1]
            val z = vertices[o + 2]
            transformed[o] = m00 * x + m10 * y + m20 * z + m30
            transformed[o + 1] = m01 * x + m11 * y + m21 * z + m31
            transformed[o + 2] = m02 * x + m12 * y + m22 * z + m32
        }
        return transformed
    }

    @Benchmark
    fun doubleVectors(): FloatArray {
        val matrix = Mat4(
            m[0].toDouble(), m[1].toDouble(), m[2].toDouble(), m[3].toDouble(),
            m[4].toDouble(), m[5].toDouble(), m[6].toDouble(), m[7].toDouble(),
            m[8].toDouble(), m[9].toDouble(), m[10].toDouble(), m[11].toDouble(),
            m[12].toDouble(), m[13].toDouble(), m[14].toDouble(), m[15].toDouble()
        )
        for (i in 0 until COUNT) {
            val o = i * 3
            val v = matrix * Vec4(vertices[o].toDouble(), vertices[o + 1].toDouble(), vertices[o + 2].toDouble(), 1.0)
            transformed[o] = v.x.toFloat()
            transformed[o + 1] = v.y.toFloat()
            transformed[o + 2] = v.z.toFloat()
        }
        return transformed
    }

    @Benchmark
    fun doubleScalars(): FloatArray {
        val m = m
        val m00 = m[0].toDouble()
        val m01 = m[1].toDouble()
        val m02 = m[2].toDouble()
        val m10 = m[4].toDouble()
        val m11 = m[5].toDouble()
        val m12 = m[6].toDouble()
        val m20 = m[8].toDouble()
        val m21 = m[9].toDouble()
        val m22 = m[10].toDouble()
        val m30 = m[12].toDouble()
        val m31 = m[13].toDouble()
        val m32 = m[14].toDouble()
        for (i in 0 until COUNT) {
            val o = i * 3
            val x = vertices[o].toDouble()
            val y = vertices[o + 1].toDouble()
            val z = vertices[o + 2].toDouble()
            transformed[o] = (m00 * x + m10 * y + m20 * z + m30).toFloat()
            transformed[o + 1] = (m01 * x + m11 * y + m21 * z + m31).toFloat()
            transformed[o + 2] = (m02 * x + m12 * y + m22 * z + m32).toFloat()
        }
        return transformed
    }

}
