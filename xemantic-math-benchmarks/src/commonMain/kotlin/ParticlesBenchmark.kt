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

/**
 * One simulation step of particles pulled by an attractor, with drag.
 * The input and output are always float arrays, which is what the GPU needs.
 *
 * The step is written to separate arrays, so every invocation calculates the same.
 * Fed back to the input, the particles come to rest during the warmup, with velocities stuck at subnormal floats,
 * which are slow on some CPUs.
 */
@State(Scope.Benchmark)
class ParticlesBenchmark {

    private val positions = FloatArray(COUNT * 3) { (it % 13) * 0.1f - 0.6f }
    private val velocities = FloatArray(COUNT * 3) { (it % 11) * 0.1f - 0.5f }
    private val newPositions = FloatArray(COUNT * 3)
    private val newVelocities = FloatArray(COUNT * 3)

    @Benchmark
    fun vectors(): FloatArray {
        val attractor = Vec3f(0.1f, 0.2f, 0.3f)
        val dt = 0.001f
        for (i in 0 until COUNT) {
            val o = i * 3
            val position = Vec3f(positions[o], positions[o + 1], positions[o + 2])
            val velocity = Vec3f(velocities[o], velocities[o + 1], velocities[o + 2])
            val toAttractor = attractor - position
            val force = toAttractor / (dot(toAttractor, toAttractor) + 0.1f)
            val newVelocity = (velocity + force * dt) * 0.999f
            val newPosition = position + newVelocity * dt
            newPositions[o] = newPosition.x
            newPositions[o + 1] = newPosition.y
            newPositions[o + 2] = newPosition.z
            newVelocities[o] = newVelocity.x
            newVelocities[o + 1] = newVelocity.y
            newVelocities[o + 2] = newVelocity.z
        }
        return newPositions
    }

    @Benchmark
    fun scalars(): FloatArray {
        val dt = 0.001f
        for (i in 0 until COUNT) {
            val o = i * 3
            val px = positions[o]
            val py = positions[o + 1]
            val pz = positions[o + 2]
            val tx = 0.1f - px
            val ty = 0.2f - py
            val tz = 0.3f - pz
            val d = (tx * tx + ty * ty + tz * tz) + 0.1f
            val vx = (velocities[o] + tx / d * dt) * 0.999f
            val vy = (velocities[o + 1] + ty / d * dt) * 0.999f
            val vz = (velocities[o + 2] + tz / d * dt) * 0.999f
            newPositions[o] = px + vx * dt
            newPositions[o + 1] = py + vy * dt
            newPositions[o + 2] = pz + vz * dt
            newVelocities[o] = vx
            newVelocities[o + 1] = vy
            newVelocities[o + 2] = vz
        }
        return newPositions
    }

    @Benchmark
    fun doubleVectors(): FloatArray {
        val attractor = Vec3(0.1, 0.2, 0.3)
        val dt = 0.001
        for (i in 0 until COUNT) {
            val o = i * 3
            val position = Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble())
            val velocity = Vec3(velocities[o].toDouble(), velocities[o + 1].toDouble(), velocities[o + 2].toDouble())
            val toAttractor = attractor - position
            val force = toAttractor / (dot(toAttractor, toAttractor) + 0.1)
            val newVelocity = (velocity + force * dt) * 0.999
            val newPosition = position + newVelocity * dt
            newPositions[o] = newPosition.x.toFloat()
            newPositions[o + 1] = newPosition.y.toFloat()
            newPositions[o + 2] = newPosition.z.toFloat()
            newVelocities[o] = newVelocity.x.toFloat()
            newVelocities[o + 1] = newVelocity.y.toFloat()
            newVelocities[o + 2] = newVelocity.z.toFloat()
        }
        return newPositions
    }

    @Benchmark
    fun doubleScalars(): FloatArray {
        val dt = 0.001
        for (i in 0 until COUNT) {
            val o = i * 3
            val px = positions[o].toDouble()
            val py = positions[o + 1].toDouble()
            val pz = positions[o + 2].toDouble()
            val tx = 0.1 - px
            val ty = 0.2 - py
            val tz = 0.3 - pz
            val d = (tx * tx + ty * ty + tz * tz) + 0.1
            val vx = (velocities[o].toDouble() + tx / d * dt) * 0.999
            val vy = (velocities[o + 1].toDouble() + ty / d * dt) * 0.999
            val vz = (velocities[o + 2].toDouble() + tz / d * dt) * 0.999
            newPositions[o] = (px + vx * dt).toFloat()
            newPositions[o + 1] = (py + vy * dt).toFloat()
            newPositions[o + 2] = (pz + vz * dt).toFloat()
            newVelocities[o] = vx.toFloat()
            newVelocities[o + 1] = vy.toFloat()
            newVelocities[o + 2] = vz.toFloat()
        }
        return newPositions
    }

}
