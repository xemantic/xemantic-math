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

@file:Suppress("NOTHING_TO_INLINE") // see CLAUDE.md, it saves allocations

package com.xemantic.math

// Calculations are more convenient in doubles, while floats take half of the memory, and it is what the GPU needs.

public inline fun Vec2f.toVec2(): Vec2 = Vec2(x.toDouble(), y.toDouble())

/**
 * Rounds the components to the nearest floats, except on Kotlin/JS, where `Float` is a 64-bit number,
 * so they keep the double precision until stored in a `FloatArray`.
 */
public inline fun Vec2.toVec2f(): Vec2f = Vec2f(x.toFloat(), y.toFloat())

public inline fun Vec3f.toVec3(): Vec3 = Vec3(x.toDouble(), y.toDouble(), z.toDouble())

/**
 * Rounds the components to the nearest floats, except on Kotlin/JS, where `Float` is a 64-bit number,
 * so they keep the double precision until stored in a `FloatArray`.
 */
public inline fun Vec3.toVec3f(): Vec3f = Vec3f(x.toFloat(), y.toFloat(), z.toFloat())

public inline fun Vec4f.toVec4(): Vec4 = Vec4(x.toDouble(), y.toDouble(), z.toDouble(), w.toDouble())

/**
 * Rounds the components to the nearest floats, except on Kotlin/JS, where `Float` is a 64-bit number,
 * so they keep the double precision until stored in a `FloatArray`.
 */
public inline fun Vec4.toVec4f(): Vec4f = Vec4f(x.toFloat(), y.toFloat(), z.toFloat(), w.toFloat())

public inline fun Mat2f.toMat2(): Mat2 = Mat2(this[0].toVec2(), this[1].toVec2())

/**
 * Rounds the components to the nearest floats, except on Kotlin/JS, where `Float` is a 64-bit number,
 * so they keep the double precision until stored in a `FloatArray`.
 */
public inline fun Mat2.toMat2f(): Mat2f = Mat2f(this[0].toVec2f(), this[1].toVec2f())

public inline fun Mat3f.toMat3(): Mat3 = Mat3(this[0].toVec3(), this[1].toVec3(), this[2].toVec3())

/**
 * Rounds the components to the nearest floats, except on Kotlin/JS, where `Float` is a 64-bit number,
 * so they keep the double precision until stored in a `FloatArray`.
 */
public inline fun Mat3.toMat3f(): Mat3f = Mat3f(this[0].toVec3f(), this[1].toVec3f(), this[2].toVec3f())

public inline fun Mat4f.toMat4(): Mat4 = Mat4(this[0].toVec4(), this[1].toVec4(), this[2].toVec4(), this[3].toVec4())

/**
 * Rounds the components to the nearest floats, except on Kotlin/JS, where `Float` is a 64-bit number,
 * so they keep the double precision until stored in a `FloatArray`.
 */
public inline fun Mat4.toMat4f(): Mat4f = Mat4f(this[0].toVec4f(), this[1].toVec4f(), this[2].toVec4f(), this[3].toVec4f())
