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

@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.allopen)
    alias(libs.plugins.kotlinx.benchmark)
    id("xemantic.math.convention")
}

// JMH generates subclasses of the benchmark classes
allOpen {
    annotation("org.openjdk.jmh.annotations.State")
}

kotlin {

    jvm()
    js { nodejs() }
    wasmJs { nodejs() }
    linuxX64()
    macosArm64()

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":xemantic-math-core"))
                implementation(project(":xemantic-math-noise"))
                implementation(libs.kotlinx.benchmark.runtime)
            }
        }
    }

}

benchmark {

    targets {
        register("jvm")
        register("js")
        register("wasmJs")
        register("linuxX64")
        register("macosArm64")
    }

    configurations {
        named("main") {
            warmups = 3
            iterations = 5
            iterationTime = 500
            iterationTimeUnit = "ms"
            mode = "avgt"
            outputTimeUnit = "us"
        }
    }

}
