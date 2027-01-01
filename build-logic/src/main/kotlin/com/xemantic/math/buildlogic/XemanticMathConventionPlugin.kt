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

package com.xemantic.math.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertGradleExtension
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertGradlePlugin

/**
 * Shared build conventions for all `xemantic-math` modules, applied via
 * `id("xemantic.math.convention")`, after the Kotlin Multiplatform plugin.
 *
 * Which targets a module has is the module's own business, stated in its build script.
 */
@Suppress("unused")
class XemanticMathConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val javaTarget = libs.findVersion("javaTarget").get().toString()
        val kotlinTarget = KotlinVersion.fromVersion(libs.findVersion("kotlinTarget").get().toString())

        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        plugins.apply(PowerAssertGradlePlugin::class.java)
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        extensions.configure<PowerAssertGradleExtension> {
            functions.set(
                listOf(
                    "com.xemantic.kotlin.test.assert",
                    "com.xemantic.kotlin.test.have"
                )
            )
        }

        extensions.configure<KotlinMultiplatformExtension> {
            compilerOptions {
                apiVersion.set(kotlinTarget)
                languageVersion.set(kotlinTarget)
                extraWarnings.set(true)
                progressiveMode.set(true)
                // vectors and matrices are multi-field value classes, experimental in Kotlin 2.5,
                // which is also required by anything compiled against them
                freeCompilerArgs.add("-Xfull-value-classes")
            }
            targets.withType<KotlinJvmTarget>().configureEach {
                // set up according to https://jakewharton.com/gradle-toolchains-are-rarely-a-good-idea/
                compilerOptions {
                    jvmTarget.set(JvmTarget.fromTarget(javaTarget))
                    freeCompilerArgs.add("-Xjdk-release=$javaTarget")
                }
            }
        }

    }

}
