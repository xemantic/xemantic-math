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

class SwizzleTest {

    private val a = Vec2(1.0, 2.0)
    private val b = Vec3(1.0, 2.0, 3.0)
    private val c = Vec4(1.0, 2.0, 3.0, 4.0)

    @Test
    fun `should select leading components`() {
        // then
        assert(b.xy == Vec2(1.0, 2.0))
        assert(c.xy == Vec2(1.0, 2.0))
        assert(c.xyz == Vec3(1.0, 2.0, 3.0))
    }

    @Test
    fun `should reorder components`() {
        // then
        assert(a.yx == Vec2(2.0, 1.0))
        assert(b.zyx == Vec3(3.0, 2.0, 1.0))
        assert(b.xz == Vec2(1.0, 3.0))
        assert(c.wzyx == Vec4(4.0, 3.0, 2.0, 1.0))
        assert(c.zw == Vec2(3.0, 4.0))
    }

    @Test
    fun `should repeat components`() {
        // then
        assert(a.xyy == Vec3(1.0, 2.0, 2.0))
        assert(a.xyxy == Vec4(1.0, 2.0, 1.0, 2.0))
        assert(b.xxx == Vec3(1.0, 1.0, 1.0))
        assert(b.xyzz == Vec4(1.0, 2.0, 3.0, 3.0))
        assert(c.xxyy == Vec4(1.0, 1.0, 2.0, 2.0))
        assert(c.wwww == Vec4(4.0, 4.0, 4.0, 4.0))
    }

    @Test
    fun `should access vector as color`() {
        // then
        assert(listOf(a.r, a.g) == listOf(1.0, 2.0))
        assert(listOf(b.r, b.g, b.b) == listOf(1.0, 2.0, 3.0))
        assert(listOf(c.r, c.g, c.b, c.a) == listOf(1.0, 2.0, 3.0, 4.0))
        assert(b.rg == Vec2(1.0, 2.0))
        assert(c.rgb == Vec3(1.0, 2.0, 3.0))
        assert(c.bgr == Vec3(3.0, 2.0, 1.0))
        assert(c.bgra == Vec4(3.0, 2.0, 1.0, 4.0))
        assert(c.aaa == Vec3(4.0, 4.0, 4.0))
    }

    @Test
    fun `should access vector as texture coordinates`() {
        // then
        assert(listOf(a.s, a.t) == listOf(1.0, 2.0))
        assert(listOf(b.s, b.t, b.p) == listOf(1.0, 2.0, 3.0))
        assert(listOf(c.s, c.t, c.p, c.q) == listOf(1.0, 2.0, 3.0, 4.0))
        assert(c.st == Vec2(1.0, 2.0))
        assert(c.pq == Vec2(3.0, 4.0))
        assert(c.stp == Vec3(1.0, 2.0, 3.0))
    }

}
