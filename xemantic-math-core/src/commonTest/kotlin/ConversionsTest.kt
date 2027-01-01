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

class ConversionsTest {

    @Test
    fun `should convert vectors to doubles and back`() {
        // then
        assert(Vec2f(1f, 2f).toVec2() == Vec2(1.0, 2.0))
        assert(Vec3f(1f, 2f, 3f).toVec3() == Vec3(1.0, 2.0, 3.0))
        assert(Vec4f(1f, 2f, 3f, 4f).toVec4() == Vec4(1.0, 2.0, 3.0, 4.0))
        assert(Vec2(1.0, 2.0).toVec2f() == Vec2f(1f, 2f))
        assert(Vec3(1.0, 2.0, 3.0).toVec3f() == Vec3f(1f, 2f, 3f))
        assert(Vec4(1.0, 2.0, 3.0, 4.0).toVec4f() == Vec4f(1f, 2f, 3f, 4f))
    }

    @Test
    fun `should convert matrices to doubles and back`() {
        // given
        val m3 = Mat3(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)
        val m3f = Mat3f(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f)
        val m4 = Mat4(m3) * 2.0
        val m4f = Mat4f(m3f) * 2f

        // then
        assert(Mat2f(1f, 2f, 3f, 4f).toMat2() == Mat2(1.0, 2.0, 3.0, 4.0))
        assert(Mat2(1.0, 2.0, 3.0, 4.0).toMat2f() == Mat2f(1f, 2f, 3f, 4f))
        assert(m3f.toMat3() == m3)
        assert(m3.toMat3f() == m3f)
        assert(m4f.toMat4() == m4)
        assert(m4.toMat4f() == m4f)
    }

}
