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

@file:Suppress("NOTHING_TO_INLINE") // see CLAUDE.md, it saves allocations

package com.xemantic.math.transform

public inline fun Quaternionf.toQuaternion(): Quaternion = Quaternion(x.toDouble(), y.toDouble(), z.toDouble(), w.toDouble())

/**
 * Rounds the components to the nearest floats, except on Kotlin/JS, where `Float` is a 64-bit number,
 * so they keep the double precision until stored in a `FloatArray`.
 */
public inline fun Quaternion.toQuaternionf(): Quaternionf = Quaternionf(x.toFloat(), y.toFloat(), z.toFloat(), w.toFloat())
