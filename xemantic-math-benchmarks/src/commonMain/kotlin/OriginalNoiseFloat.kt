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

/*
 * Simplex noise, ported from
 * https://github.com/stegu/webgl-noise, which has the following license:
 *
 * Copyright (C) 2011 by Ashima Arts (Simplex noise)
 * Copyright (C) 2011-2016 by Stefan Gustavson (Classic noise and others)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.xemantic.math.benchmarks

import com.xemantic.math.*

// Literal translations, only to compare the speed. In three dimensions the gradients depend on the precision,
// with doubles some are even wrong, see divideBy7() of xemantic-math-noise.

private fun mod289(x: Vec2f): Vec2f = x - floor(x * (1.0f / 289.0f)) * 289.0f

private fun mod289(x: Vec3f): Vec3f = x - floor(x * (1.0f / 289.0f)) * 289.0f

private fun mod289(x: Vec4f): Vec4f = x - floor(x * (1.0f / 289.0f)) * 289.0f

private fun permute(x: Vec3f): Vec3f = mod289((x * 34.0f + 10.0f) * x)

private fun permute(x: Vec4f): Vec4f = mod289((x * 34.0f + 10.0f) * x)

private fun taylorInvSqrt(r: Vec4f): Vec4f = 1.79284291400159f - 0.85373472095314f * r

internal fun originalSimplex(v: Vec2f): Float {
    val c = Vec4f(0.211324865405187f, 0.366025403784439f, -0.577350269189626f, 0.024390243902439f)
    var i = floor(v + dot(v, c.yy))
    val x0 = v - i + dot(i, c.xx)
    val i1 = if (x0.x > x0.y) Vec2f(1.0f, 0.0f) else Vec2f(0.0f, 1.0f)
    val x12 = x0.xyxy + c.xxzz - Vec4f(i1, 0.0f, 0.0f)
    i = mod289(i)
    val p = permute(permute(i.y + Vec3f(0.0f, i1.y, 1.0f)) + i.x + Vec3f(0.0f, i1.x, 1.0f))
    var m = max(0.5f - Vec3f(dot(x0, x0), dot(x12.xy, x12.xy), dot(x12.zw, x12.zw)), 0.0f)
    m = m * m
    m = m * m
    val x = 2.0f * fract(p * c.www) - 1.0f
    val h = abs(x) - 0.5f
    val a0 = x - floor(x + 0.5f)
    m *= 1.79284291400159f - 0.85373472095314f * (a0 * a0 + h * h)
    val g = Vec3f(a0.x * x0.x + h.x * x0.y, a0.yz * x12.xz + h.yz * x12.yw)
    return 130.0f * dot(m, g)
}

internal fun originalSimplex(v: Vec3f): Float {
    val c = Vec2f(1.0f / 6.0f, 1.0f / 3.0f)
    var i = floor(v + dot(v, c.yyy))
    val x0 = v - i + dot(i, c.xxx)
    val g = step(x0.yzx, x0.xyz)
    val l = 1.0f - g
    val i1 = min(g, l.zxy)
    val i2 = max(g, l.zxy)
    val x1 = x0 - i1 + c.xxx
    val x2 = x0 - i2 + c.yyy
    val x3 = x0 - 0.5f
    i = mod289(i)
    val p = permute(
        permute(
            permute(i.z + Vec4f(0.0f, i1.z, i2.z, 1.0f)) + i.y + Vec4f(0.0f, i1.y, i2.y, 1.0f)
        ) + i.x + Vec4f(0.0f, i1.x, i2.x, 1.0f)
    )
    val n = 1.0f / 7.0f
    val ns = Vec3f(2.0f * n, 0.5f * n - 1.0f, n)
    val j = p - 49.0f * floor(p * ns.z * ns.z)
    val column = floor(j * ns.z)
    val x = column * ns.x + ns.yyyy
    val y = floor(j - 7.0f * column) * ns.x + ns.yyyy
    val h = 1.0f - abs(x) - abs(y)
    val b0 = Vec4f(x.xy, y.xy)
    val b1 = Vec4f(x.zw, y.zw)
    val s0 = floor(b0) * 2.0f + 1.0f
    val s1 = floor(b1) * 2.0f + 1.0f
    val sh = -step(h, Vec4f(0.0f))
    val a0 = b0.xzyw + s0.xzyw * sh.xxyy
    val a1 = b1.xzyw + s1.xzyw * sh.zzww
    var p0 = Vec3f(a0.xy, h.x)
    var p1 = Vec3f(a0.zw, h.y)
    var p2 = Vec3f(a1.xy, h.z)
    var p3 = Vec3f(a1.zw, h.w)
    val norm = taylorInvSqrt(Vec4f(dot(p0, p0), dot(p1, p1), dot(p2, p2), dot(p3, p3)))
    p0 *= norm.x
    p1 *= norm.y
    p2 *= norm.z
    p3 *= norm.w
    var m = max(0.5f - Vec4f(dot(x0, x0), dot(x1, x1), dot(x2, x2), dot(x3, x3)), 0.0f)
    m = m * m
    return 105.0f * dot(m * m, Vec4f(dot(p0, x0), dot(p1, x1), dot(p2, x2), dot(p3, x3)))
}

private fun fade(t: Vec2f): Vec2f = t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f)

private fun fade(t: Vec3f): Vec3f = t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f)

internal fun originalPerlin(p: Vec2f): Float {
    val pi = mod289(floor(p.xyxy) + Vec4f(0.0f, 0.0f, 1.0f, 1.0f))
    val pf = fract(p.xyxy) - Vec4f(0.0f, 0.0f, 1.0f, 1.0f)
    val fx = pf.xzxz
    val fy = pf.yyww
    val i = permute(permute(pi.xzxz) + pi.yyww)
    var gx = fract(i * (1.0f / 41.0f)) * 2.0f - 1.0f
    val gy = abs(gx) - 0.5f
    gx -= floor(gx + 0.5f)
    val g00 = Vec2f(gx.x, gy.x)
    val g10 = Vec2f(gx.y, gy.y)
    val g01 = Vec2f(gx.z, gy.z)
    val g11 = Vec2f(gx.w, gy.w)
    val norm = taylorInvSqrt(Vec4f(dot(g00, g00), dot(g01, g01), dot(g10, g10), dot(g11, g11)))
    val n00 = norm.x * dot(g00, Vec2f(fx.x, fy.x))
    val n01 = norm.y * dot(g01, Vec2f(fx.z, fy.z))
    val n10 = norm.z * dot(g10, Vec2f(fx.y, fy.y))
    val n11 = norm.w * dot(g11, Vec2f(fx.w, fy.w))
    val fade = fade(pf.xy)
    val nx = mix(Vec2f(n00, n01), Vec2f(n10, n11), fade.x)
    return 2.3f * mix(nx.x, nx.y, fade.y)
}

internal fun originalPerlin(p: Vec3f): Float {
    val pi0 = mod289(floor(p))
    val pi1 = mod289(floor(p) + 1.0f)
    val pf0 = fract(p)
    val pf1 = pf0 - 1.0f
    val ixy = permute(permute(Vec4f(pi0.x, pi1.x, pi0.x, pi1.x)) + Vec4f(pi0.yy, pi1.yy))
    val ixy0 = permute(ixy + pi0.zzzz)
    val ixy1 = permute(ixy + pi1.zzzz)
    var gx0 = ixy0 * (1.0f / 7.0f)
    var gy0 = fract(floor(gx0) * (1.0f / 7.0f)) - 0.5f
    gx0 = fract(gx0)
    val gz0 = Vec4f(0.5f) - abs(gx0) - abs(gy0)
    val sz0 = step(gz0, Vec4f(0.0f))
    gx0 -= sz0 * (step(0.0f, gx0) - 0.5f)
    gy0 -= sz0 * (step(0.0f, gy0) - 0.5f)
    var gx1 = ixy1 * (1.0f / 7.0f)
    var gy1 = fract(floor(gx1) * (1.0f / 7.0f)) - 0.5f
    gx1 = fract(gx1)
    val gz1 = Vec4f(0.5f) - abs(gx1) - abs(gy1)
    val sz1 = step(gz1, Vec4f(0.0f))
    gx1 -= sz1 * (step(0.0f, gx1) - 0.5f)
    gy1 -= sz1 * (step(0.0f, gy1) - 0.5f)
    val g000 = Vec3f(gx0.x, gy0.x, gz0.x)
    val g100 = Vec3f(gx0.y, gy0.y, gz0.y)
    val g010 = Vec3f(gx0.z, gy0.z, gz0.z)
    val g110 = Vec3f(gx0.w, gy0.w, gz0.w)
    val g001 = Vec3f(gx1.x, gy1.x, gz1.x)
    val g101 = Vec3f(gx1.y, gy1.y, gz1.y)
    val g011 = Vec3f(gx1.z, gy1.z, gz1.z)
    val g111 = Vec3f(gx1.w, gy1.w, gz1.w)
    val norm0 = taylorInvSqrt(Vec4f(dot(g000, g000), dot(g010, g010), dot(g100, g100), dot(g110, g110)))
    val norm1 = taylorInvSqrt(Vec4f(dot(g001, g001), dot(g011, g011), dot(g101, g101), dot(g111, g111)))
    val n000 = norm0.x * dot(g000, pf0)
    val n010 = norm0.y * dot(g010, Vec3f(pf0.x, pf1.y, pf0.z))
    val n100 = norm0.z * dot(g100, Vec3f(pf1.x, pf0.yz))
    val n110 = norm0.w * dot(g110, Vec3f(pf1.xy, pf0.z))
    val n001 = norm1.x * dot(g001, Vec3f(pf0.xy, pf1.z))
    val n011 = norm1.y * dot(g011, Vec3f(pf0.x, pf1.yz))
    val n101 = norm1.z * dot(g101, Vec3f(pf1.x, pf0.y, pf1.z))
    val n111 = norm1.w * dot(g111, pf1)
    val fade = fade(pf0)
    val nz = mix(Vec4f(n000, n100, n010, n110), Vec4f(n001, n101, n011, n111), fade.z)
    val nyz = mix(nz.xy, nz.zw, fade.y)
    return 2.2f * mix(nyz.x, nyz.y, fade.x)
}
