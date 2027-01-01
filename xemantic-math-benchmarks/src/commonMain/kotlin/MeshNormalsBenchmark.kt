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
import kotlin.math.sqrt

/** Normals of the triangles of a mesh, as calculated when generating it. */
@State(Scope.Benchmark)
class MeshNormalsBenchmark {

    private val triangles = FloatArray(COUNT * 9) { ((it * 7) % 17) * 0.1f + (it % 5) * 0.03f }
    private val normals = FloatArray(COUNT * 3)

    @Benchmark
    fun vectors(): FloatArray {
        for (i in 0 until COUNT) {
            val t = i * 9
            val a = Vec3f(triangles[t], triangles[t + 1], triangles[t + 2])
            val b = Vec3f(triangles[t + 3], triangles[t + 4], triangles[t + 5])
            val c = Vec3f(triangles[t + 6], triangles[t + 7], triangles[t + 8])
            val n = normalize(cross(b - a, c - a))
            val o = i * 3
            normals[o] = n.x
            normals[o + 1] = n.y
            normals[o + 2] = n.z
        }
        return normals
    }

    @Benchmark
    fun scalars(): FloatArray {
        for (i in 0 until COUNT) {
            val t = i * 9
            val ax = triangles[t]
            val ay = triangles[t + 1]
            val az = triangles[t + 2]
            val ux = triangles[t + 3] - ax
            val uy = triangles[t + 4] - ay
            val uz = triangles[t + 5] - az
            val vx = triangles[t + 6] - ax
            val vy = triangles[t + 7] - ay
            val vz = triangles[t + 8] - az
            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx
            val l = sqrt(nx * nx + ny * ny + nz * nz)
            val o = i * 3
            normals[o] = nx / l
            normals[o + 1] = ny / l
            normals[o + 2] = nz / l
        }
        return normals
    }

    @Benchmark
    fun doubleVectors(): FloatArray {
        for (i in 0 until COUNT) {
            val t = i * 9
            val a = Vec3(triangles[t].toDouble(), triangles[t + 1].toDouble(), triangles[t + 2].toDouble())
            val b = Vec3(triangles[t + 3].toDouble(), triangles[t + 4].toDouble(), triangles[t + 5].toDouble())
            val c = Vec3(triangles[t + 6].toDouble(), triangles[t + 7].toDouble(), triangles[t + 8].toDouble())
            val n = normalize(cross(b - a, c - a))
            val o = i * 3
            normals[o] = n.x.toFloat()
            normals[o + 1] = n.y.toFloat()
            normals[o + 2] = n.z.toFloat()
        }
        return normals
    }

    @Benchmark
    fun doubleScalars(): FloatArray {
        for (i in 0 until COUNT) {
            val t = i * 9
            val ax = triangles[t].toDouble()
            val ay = triangles[t + 1].toDouble()
            val az = triangles[t + 2].toDouble()
            val ux = triangles[t + 3].toDouble() - ax
            val uy = triangles[t + 4].toDouble() - ay
            val uz = triangles[t + 5].toDouble() - az
            val vx = triangles[t + 6].toDouble() - ax
            val vy = triangles[t + 7].toDouble() - ay
            val vz = triangles[t + 8].toDouble() - az
            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx
            val l = sqrt(nx * nx + ny * ny + nz * nz)
            val o = i * 3
            normals[o] = (nx / l).toFloat()
            normals[o + 1] = (ny / l).toFloat()
            normals[o + 2] = (nz / l).toFloat()
        }
        return normals
    }

}
