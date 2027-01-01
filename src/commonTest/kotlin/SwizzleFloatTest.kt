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

package com.xemantic.math

import com.xemantic.kotlin.test.assert
import kotlin.test.Test

class SwizzleFloatTest {

    private val a = Vec2f(1f, 2f)
    private val b = Vec3f(1f, 2f, 3f)
    private val c = Vec4f(1f, 2f, 3f, 4f)

    @Test
    fun `should select leading components`() {
        // then
        assert(b.xy == Vec2f(1f, 2f))
        assert(c.xy == Vec2f(1f, 2f))
        assert(c.xyz == Vec3f(1f, 2f, 3f))
    }

    @Test
    fun `should reorder components`() {
        // then
        assert(a.yx == Vec2f(2f, 1f))
        assert(b.zyx == Vec3f(3f, 2f, 1f))
        assert(b.xz == Vec2f(1f, 3f))
        assert(c.wzyx == Vec4f(4f, 3f, 2f, 1f))
        assert(c.zw == Vec2f(3f, 4f))
    }

    @Test
    fun `should repeat components`() {
        // then
        assert(a.xyy == Vec3f(1f, 2f, 2f))
        assert(a.xyxy == Vec4f(1f, 2f, 1f, 2f))
        assert(b.xxx == Vec3f(1f, 1f, 1f))
        assert(b.xyzz == Vec4f(1f, 2f, 3f, 3f))
        assert(c.xxyy == Vec4f(1f, 1f, 2f, 2f))
        assert(c.wwww == Vec4f(4f, 4f, 4f, 4f))
    }

    @Test
    fun `should access vector as color`() {
        // then
        assert(listOf(a.r, a.g) == listOf(1f, 2f))
        assert(listOf(b.r, b.g, b.b) == listOf(1f, 2f, 3f))
        assert(listOf(c.r, c.g, c.b, c.a) == listOf(1f, 2f, 3f, 4f))
        assert(b.rg == Vec2f(1f, 2f))
        assert(c.rgb == Vec3f(1f, 2f, 3f))
        assert(c.bgr == Vec3f(3f, 2f, 1f))
        assert(c.bgra == Vec4f(3f, 2f, 1f, 4f))
        assert(c.aaa == Vec3f(4f, 4f, 4f))
    }

    @Test
    fun `should access vector as texture coordinates`() {
        // then
        assert(listOf(a.s, a.t) == listOf(1f, 2f))
        assert(listOf(b.s, b.t, b.p) == listOf(1f, 2f, 3f))
        assert(listOf(c.s, c.t, c.p, c.q) == listOf(1f, 2f, 3f, 4f))
        assert(c.st == Vec2f(1f, 2f))
        assert(c.pq == Vec2f(3f, 4f))
        assert(c.stp == Vec3f(1f, 2f, 3f))
    }

}
