package com.lastwitness.renderer

import com.lastwitness.core.Col
import com.lastwitness.core.Rng
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** A dynamic light in world coordinates. [cone] lights shine straight down (lamps, windows). */
class Light(
    val x: Float, val y: Float, val r: Float, val color: Int,
    val intensity: Float = 1f, val flicker: Float = 0f, val cone: Boolean = false, val seed: Int = 0
)

/**
 * Colour light-map lighting. The map is computed at half resolution (quarter on LOW quality) and
 * multiplied onto the finished frame, which gives soft pixel-art style lamp pools, vignette and shadows.
 */
class Lighting(private val w: Int, private val h: Int, quality: Int) {
    private val cell = if (quality == 0) 4 else 2
    private val lw = (w + cell - 1) / cell
    private val lh = (h + cell - 1) / cell
    private val lr = IntArray(lw * lh)
    private val lg = IntArray(lw * lh)
    private val lb = IntArray(lw * lh)
    private val vig = IntArray(lw * lh)

    init {
        for (y in 0 until lh) for (x in 0 until lw) {
            val nx = (x / (lw - 1f)) * 2f - 1f
            val ny = (y / (lh - 1f)) * 2f - 1f
            val d = nx * nx * 0.55f + ny * ny * 0.9f
            vig[y * lw + x] = (256 * (1f - min(0.55f, d * 0.32f))).toInt()
        }
    }

    fun apply(pc: PixelCanvas, ambient: Int, lights: List<Light>, cam: Int, t: Float, strength: Float = 1f) {
        val ar = Col.r(ambient) * 256 / 255
        val ag = Col.g(ambient) * 256 / 255
        val ab = Col.b(ambient) * 256 / 255
        for (i in lr.indices) { lr[i] = ar; lg[i] = ag; lb[i] = ab }
        for (l in lights) {
            var inten = l.intensity
            if (l.flicker > 0f) {
                val s = sin(t * (9f + (l.seed % 5)) + l.seed * 1.7f) * 0.5f + sin(t * 23f + l.seed) * 0.5f
                inten *= 1f - l.flicker * (0.5f + 0.5f * s)
            }
            val lx = (l.x - cam) / cell
            val ly = l.y / cell
            val rr = l.r / cell
            val x0 = max(0, (lx - rr).toInt()); val x1 = min(lw - 1, (lx + rr).toInt() + 1)
            val y0 = max(0, (ly - (if (l.cone) 0f else rr)).toInt()); val y1 = min(lh - 1, (ly + rr).toInt() + 1)
            if (x0 > x1 || y0 > y1) continue
            val cr = Col.r(l.color) * inten * strength
            val cg = Col.g(l.color) * inten * strength
            val cb = Col.b(l.color) * inten * strength
            for (y in y0..y1) {
                for (x in x0..x1) {
                    val dx = x - lx
                    val dy = y - ly
                    val f: Float
                    if (l.cone) {
                        if (dy < 0) continue
                        val half = 2f + dy * 0.55f
                        val kx = 1f - abs(dx) / half
                        val ky = 1f - dy / rr
                        if (kx <= 0f || ky <= 0f) continue
                        f = kx * ky * 0.9f
                    } else {
                        val d2 = (dx * dx + dy * dy) / (rr * rr)
                        if (d2 >= 1f) continue
                        val k = 1f - d2
                        f = k * k
                    }
                    val i = y * lw + x
                    lr[i] += (cr * f).toInt()
                    lg[i] += (cg * f).toInt()
                    lb[i] += (cb * f).toInt()
                }
            }
        }
        val p = pc.px
        for (y in 0 until h) {
            val ly = y / cell
            val row = y * w
            for (x in 0 until w) {
                val li = ly * lw + x / cell
                val c = p[row + x]
                val v = vig[li]
                val r = (((c shr 16) and 255) * lr[li] shr 8) * v shr 8
                val g = (((c shr 8) and 255) * lg[li] shr 8) * v shr 8
                val b = ((c and 255) * lb[li] shr 8) * v shr 8
                p[row + x] = (0xFF shl 24) or (min(255, r) shl 16) or (min(255, g) shl 8) or min(255, b)
            }
        }
    }
}

/** Rain, fog, dust and splash particle systems. */
class Atmosphere(private val w: Int, private val h: Int, private val quality: Int, seed: Long) {
    private val rng = Rng(seed)
    private val dropX = FloatArray(220); private val dropY = FloatArray(220); private val dropV = FloatArray(220)
    private val splX = FloatArray(40); private val splY = FloatArray(40); private val splT = FloatArray(40)
    private val dustX = FloatArray(60); private val dustY = FloatArray(60); private val dustP = FloatArray(60)
    private val fog = IntArray(256 * 64)

    init {
        for (i in dropX.indices) { dropX[i] = rng.range(0f, w.toFloat()); dropY[i] = rng.range(0f, h.toFloat()); dropV[i] = rng.range(260f, 380f) }
        for (i in splT.indices) splT[i] = -1f
        for (i in dustX.indices) { dustX[i] = rng.range(0f, w.toFloat()); dustY[i] = rng.range(30f, 170f); dustP[i] = rng.range(0f, 6.28f) }
        // tileable value noise for fog
        val g = FloatArray(16 * 4) { rng.float() }
        for (y in 0 until 64) for (x in 0 until 256) {
            val fx = x / 16f; val fy = y / 16f
            val x0 = fx.toInt() % 16; val x1 = (x0 + 1) % 16; val y0 = fy.toInt() % 4; val y1 = (y0 + 1) % 4
            val tx = fx - fx.toInt(); val ty = fy - fy.toInt()
            val sx = tx * tx * (3 - 2 * tx); val sy = ty * ty * (3 - 2 * ty)
            val a = g[y0 * 16 + x0] * (1 - sx) + g[y0 * 16 + x1] * sx
            val b = g[y1 * 16 + x0] * (1 - sx) + g[y1 * 16 + x1] * sx
            val v = a * (1 - sy) + b * sy
            val fade = 1f - abs(y - 32) / 32f
            fog[y * 256 + x] = (v * v * 120f * fade).toInt()
        }
    }

    fun update(dt: Float, wind: Float, rainOn: Boolean, heavy: Boolean) {
        val n = if (!rainOn) 0 else if (quality == 0) 70 else if (heavy) 220 else 140
        for (i in 0 until n) {
            dropY[i] += dropV[i] * dt
            dropX[i] += wind * 60f * dt
            if (dropY[i] > h) {
                if (rng.chance(0.15f) && dropY[i] < h + 300f) spawnSplash(dropX[i])
                dropY[i] = rng.range(-30f, 0f); dropX[i] = rng.range(-20f, w + 40f)
            }
        }
        for (i in splT.indices) if (splT[i] >= 0f) { splT[i] += dt; if (splT[i] > 0.5f) splT[i] = -1f }
        for (i in dustX.indices) {
            dustP[i] += dt * 0.6f
            dustX[i] += sin(dustP[i]) * 3f * dt + wind * 2f * dt
            dustY[i] += (sin(dustP[i] * 0.7f + i) * 2f - 0.8f) * dt
            if (dustX[i] < 0f) dustX[i] = dustX[i] + w.toFloat()
            if (dustX[i] > w) dustX[i] = dustX[i] - w.toFloat()
            if (dustY[i] < 20f) dustY[i] = 170f; if (dustY[i] > 195f) dustY[i] = 40f
        }
    }

    private fun spawnSplash(x: Float) {
        for (i in splT.indices) if (splT[i] < 0f) { splX[i] = x; splY[i] = rng.range(GY.toFloat() + 6f, WORLD_H - 8f); splT[i] = 0f; return }
    }

    fun drawRain(pc: PixelCanvas, heavy: Boolean) {
        val n = if (quality == 0) 70 else if (heavy) 220 else 140
        val c1 = 0x66BFD4F0; val c2 = 0x44A8C0E0
        for (i in 0 until n) {
            val x = dropX[i].toInt(); val y = dropY[i].toInt()
            pc.put(x, y, c1); pc.put(x, y + 1, c1); pc.put(x - 1, y + 2, c2); pc.put(x - 1, y + 3, c2)
        }
        if (quality > 0) for (i in splT.indices) {
            val t = splT[i]; if (t < 0f) continue
            val r = (t * 22f).toInt() + 1
            val a = ((1f - t / 0.5f) * 110f).toInt()
            val c = Col.withA(0xC8DCF0, a)
            pc.hline(splX[i].toInt() - r, splY[i].toInt(), 1, c); pc.hline(splX[i].toInt() + r, splY[i].toInt(), 1, c)
            pc.hline(splX[i].toInt() - r + 1, splY[i].toInt() - 1, 2 * r - 1, Col.withA(0xC8DCF0, a / 2))
        }
    }

    fun drawFog(pc: PixelCanvas, t: Float, color: Int, strength: Float) {
        if (quality == 0) return
        val step = if (quality == 1) 2 else 1
        for (band in 0..1) {
            val y0 = 120 + band * 28
            val off = (t * (6f + band * 5f)).toInt() + band * 90
            var y = 0
            while (y < 64) {
                val py = y0 + y - 32 + 30
                if (py in 0 until h) {
                    for (x in 0 until w step step) {
                        val a = (fog[y * 256 + ((x + off) and 255)] * strength).toInt()
                        if (a > 2) {
                            val c = Col.withA(color, min(a, 90))
                            pc.put(x, py, c); if (step == 2) pc.put(x + 1, py, c)
                        }
                    }
                }
                y++
            }
        }
    }

    fun drawDust(pc: PixelCanvas, t: Float, count: Int) {
        for (i in 0 until min(count, dustX.size)) {
            val tw = 0.5f + 0.5f * sin(t * 2f + i * 1.3f)
            pc.put(dustX[i].toInt(), dustY[i].toInt(), Col.withA(0xFFE8B8, (40 + 90 * tw).toInt()))
        }
    }
}
