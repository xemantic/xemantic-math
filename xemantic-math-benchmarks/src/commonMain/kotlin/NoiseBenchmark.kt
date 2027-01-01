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
import com.xemantic.math.noise.fbm
import com.xemantic.math.noise.gradientNoise
import com.xemantic.math.noise.perlinNoise
import com.xemantic.math.noise.repeatingNoise
import com.xemantic.math.noise.simplexNoise
import kotlinx.benchmark.*

/** Noise of the library, calculated corner by corner, compared to the vectors of the original GLSL code. */
@State(Scope.Benchmark)
class NoiseBenchmark {

    private val positions = FloatArray(COUNT * 3) { (it * 7919 % 4099) * 0.031f - 60f }

    /** From 0 to 1, as the coordinates of a texture, where repeatingNoise() needs no division. */
    private val texturePositions = FloatArray(COUNT * 3) { (it * 7919 % 4099) / 4099f }

    @Benchmark
    fun simplex2(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += simplexNoise(Vec2f(positions[o], positions[o + 1]))
        }
        return sum
    }

    @Benchmark
    fun originalSimplex2(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalSimplex(Vec2f(positions[o], positions[o + 1]))
        }
        return sum
    }

    @Benchmark
    fun simplex3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += simplexNoise(Vec3f(positions[o], positions[o + 1], positions[o + 2]))
        }
        return sum
    }

    @Benchmark
    fun originalSimplex3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalSimplex(Vec3f(positions[o], positions[o + 1], positions[o + 2]))
        }
        return sum
    }

    @Benchmark
    fun perlin2(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += perlinNoise(Vec2f(positions[o], positions[o + 1]))
        }
        return sum
    }

    @Benchmark
    fun originalPerlin2(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalPerlin(Vec2f(positions[o], positions[o + 1]))
        }
        return sum
    }

    @Benchmark
    fun perlin3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += perlinNoise(Vec3f(positions[o], positions[o + 1], positions[o + 2]))
        }
        return sum
    }

    @Benchmark
    fun originalPerlin3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalPerlin(Vec3f(positions[o], positions[o + 1], positions[o + 2]))
        }
        return sum
    }

    @Benchmark
    fun repeating3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += repeatingNoise(Vec3f(positions[o], positions[o + 1], positions[o + 2]), CELLS, SEED)
        }
        return sum
    }

    @Benchmark
    fun repeating3InTexture(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += repeatingNoise(Vec3f(texturePositions[o], texturePositions[o + 1], texturePositions[o + 2]), CELLS, SEED)
        }
        return sum
    }

    @Benchmark
    fun originalRepeating3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalRepeatingNoise(Vec3f(positions[o], positions[o + 1], positions[o + 2]), CELLS, SEED)
        }
        return sum
    }

    @Benchmark
    fun gradient2(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += gradientNoise(Vec2f(positions[o], positions[o + 1]), SEED)
        }
        return sum
    }

    @Benchmark
    fun gradient3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += gradientNoise(Vec3f(positions[o], positions[o + 1], positions[o + 2]), SEED)
        }
        return sum
    }

    @Benchmark
    fun fbm2(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += fbm(Vec2f(positions[o], positions[o + 1]), OCTAVES)
        }
        return sum
    }

    @Benchmark
    fun fbm3(): Float {
        var sum = 0f
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += fbm(Vec3f(positions[o], positions[o + 1], positions[o + 2]), OCTAVES)
        }
        return sum
    }

    @Benchmark
    fun simplex2Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += simplexNoise(Vec2(positions[o].toDouble(), positions[o + 1].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun originalSimplex2Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalSimplex(Vec2(positions[o].toDouble(), positions[o + 1].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun simplex3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += simplexNoise(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun originalSimplex3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalSimplex(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun perlin2Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += perlinNoise(Vec2(positions[o].toDouble(), positions[o + 1].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun originalPerlin2Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalPerlin(Vec2(positions[o].toDouble(), positions[o + 1].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun perlin3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += perlinNoise(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun originalPerlin3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalPerlin(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()))
        }
        return sum
    }

    @Benchmark
    fun repeating3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += repeatingNoise(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()), CELLS, SEED)
        }
        return sum
    }

    @Benchmark
    fun repeating3InTextureDouble(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += repeatingNoise(Vec3(texturePositions[o].toDouble(), texturePositions[o + 1].toDouble(), texturePositions[o + 2].toDouble()), CELLS, SEED)
        }
        return sum
    }

    @Benchmark
    fun originalRepeating3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += originalRepeatingNoise(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()), CELLS, SEED)
        }
        return sum
    }

    @Benchmark
    fun gradient2Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += gradientNoise(Vec2(positions[o].toDouble(), positions[o + 1].toDouble()), SEED)
        }
        return sum
    }

    @Benchmark
    fun gradient3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += gradientNoise(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()), SEED)
        }
        return sum
    }

    @Benchmark
    fun fbm2Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += fbm(Vec2(positions[o].toDouble(), positions[o + 1].toDouble()), OCTAVES)
        }
        return sum
    }

    @Benchmark
    fun fbm3Double(): Double {
        var sum = 0.0
        for (i in 0 until COUNT) {
            val o = i * 3
            sum += fbm(Vec3(positions[o].toDouble(), positions[o + 1].toDouble(), positions[o + 2].toDouble()), OCTAVES)
        }
        return sum
    }

    private companion object {
        const val CELLS = 8
        const val SEED = 3
        const val OCTAVES = 5
    }

}
