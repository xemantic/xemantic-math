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
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

/** Blinn-Phong lighting written with vectors, compared to the same calculation on scalars. */
@State(Scope.Benchmark)
class LightingBenchmark {

    private val normals = FloatArray(COUNT * 3) { 0.1f + (it % 7) * 0.1f }

    private var lx = 0.3f
    private var ly = 0.8f
    private var lz = 0.5f

    @Benchmark
    fun vectors(): Float {
        val light = normalize(Vec3f(lx, ly, lz))
        val view = Vec3f(0f, 0f, 1f)
        val baseColor = Vec3f(0.8f, 0.4f, 0.2f)
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            val n = normalize(Vec3f(normals[o], normals[o + 1], normals[o + 2]))
            val h = normalize(light + view)
            val diffuse = max(dot(n, light), 0f)
            val specular = max(dot(n, h), 0f).pow(32f)
            val color = baseColor * diffuse + Vec3f(1f, 1f, 1f) * specular
            sum += color.x + color.y + color.z
        }
        return sum
    }

    @Benchmark
    fun scalars(): Float {
        val ll = 1f / sqrt(lx * lx + ly * ly + lz * lz)
        val lightX = lx * ll
        val lightY = ly * ll
        val lightZ = lz * ll
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            val nx = normals[o]
            val ny = normals[o + 1]
            val nz = normals[o + 2]
            val nl = 1f / sqrt(nx * nx + ny * ny + nz * nz)
            val hz = lightZ + 1f
            val hl = 1f / sqrt(lightX * lightX + lightY * lightY + hz * hz)
            val diffuse = max((nx * lightX + ny * lightY + nz * lightZ) * nl, 0f)
            val specular = max((nx * lightX + ny * lightY + nz * hz) * nl * hl, 0f).pow(32f)
            sum += (0.8f * diffuse + specular) + (0.4f * diffuse + specular) + (0.2f * diffuse + specular)
        }
        return sum
    }

    @Benchmark
    fun doubleVectors(): Double {
        val light = normalize(Vec3(lx.toDouble(), ly.toDouble(), lz.toDouble()))
        val view = Vec3(0.0, 0.0, 1.0)
        val baseColor = Vec3(0.8, 0.4, 0.2)
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            val n = normalize(Vec3(normals[o].toDouble(), normals[o + 1].toDouble(), normals[o + 2].toDouble()))
            val h = normalize(light + view)
            val diffuse = max(dot(n, light), 0.0)
            val specular = max(dot(n, h), 0.0).pow(32.0)
            val color = baseColor * diffuse + Vec3(1.0, 1.0, 1.0) * specular
            sum += color.x + color.y + color.z
        }
        return sum
    }

    @Benchmark
    fun doubleScalars(): Double {
        val ll = 1.0 / sqrt(lx.toDouble() * lx + ly.toDouble() * ly + lz.toDouble() * lz)
        val lightX = lx * ll
        val lightY = ly * ll
        val lightZ = lz * ll
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            val nx = normals[o].toDouble()
            val ny = normals[o + 1].toDouble()
            val nz = normals[o + 2].toDouble()
            val nl = 1.0 / sqrt(nx * nx + ny * ny + nz * nz)
            val hz = lightZ + 1.0
            val hl = 1.0 / sqrt(lightX * lightX + lightY * lightY + hz * hz)
            val diffuse = max((nx * lightX + ny * lightY + nz * lightZ) * nl, 0.0)
            val specular = max((nx * lightX + ny * lightY + nz * hz) * nl * hl, 0.0).pow(32.0)
            sum += (0.8 * diffuse + specular) + (0.4 * diffuse + specular) + (0.2 * diffuse + specular)
        }
        return sum
    }

}
