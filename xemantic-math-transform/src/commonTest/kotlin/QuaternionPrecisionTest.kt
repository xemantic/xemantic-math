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

package com.xemantic.math.transform

import com.xemantic.kotlin.test.assert
import com.xemantic.math.Vec3
import com.xemantic.math.test.isCloseTo
import com.xemantic.math.toMat3
import com.xemantic.math.toVec3
import com.xemantic.math.toVec3f
import kotlin.math.PI
import kotlin.test.Test

class QuaternionPrecisionTest {

    private val axis = Vec3(1.0, 2.0, 3.0)

    private val v = Vec3(0.3, -1.2, 0.8)

    @Test
    fun `should convert between the precisions`() {
        // then
        assert(Quaternion(0.5, -1.5, 2.0, 1.0).toQuaternionf() == Quaternionf(0.5f, -1.5f, 2f, 1f))
        assert(Quaternionf(0.5f, -1.5f, 2f, 1f).toQuaternion() == Quaternion(0.5, -1.5, 2.0, 1.0))
    }

    @Test
    fun `should rotate the same way in both precisions`() {
        listOf(0.0, 0.65, PI / 2, -1.92, 4.36).forEach { angle ->
            // when
            val q = around(axis, angle)
            val qf = around(axis.toVec3f(), angle.toFloat())

            // then
            assert((qf * v.toVec3f()).toVec3().isCloseTo(q * v, tolerance = 1e-6))
            assert((qf * qf * v.toVec3f()).toVec3().isCloseTo(q * q * v, tolerance = 1e-6))
            assert((qf.inversed * v.toVec3f()).toVec3().isCloseTo(q.inversed * v, tolerance = 1e-6))
            assert((q.toQuaternionf() * v.toVec3f()).toVec3().isCloseTo(q * v, tolerance = 1e-6))
            assert(qf.toMat3().toMat3().isCloseTo(q.toMat3(), tolerance = 1e-6))
        }
    }

}
