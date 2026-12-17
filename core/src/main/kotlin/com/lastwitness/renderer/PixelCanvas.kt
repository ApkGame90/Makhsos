package com.lastwitness.renderer

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** World baseline (feet / furniture bottoms) and fixed virtual height of the pixel-art world. */
const val GY = 176
const val WORLD_H = 216

/**
 * Software ARGB pixel surface used for the pixel-art world. The finished buffer is blitted by the
 * platform [com.lastwitness.core.Gfx] with nearest-neighbour scaling.
 */
class PixelCanvas(val w: Int, val h: Int) {
    val px = IntArray(w * h)

    fun clear(c: Int = 0) { java.util.Arrays.fill(px, c) }

    fun set(x: Int, y: Int, c: Int) {
        if (x < 0 || y < 0 || x >= w || y >= h) return
        px[y * w + x] = c
    }

    fun get(x: Int, y: Int): Int = if (x < 0 || y < 0 || x >= w || y >= h) 0 else px[y * w + x]

    /** Plot with alpha blending when the colour is translucent. */
    fun put(x: Int, y: Int, c: Int) {
        if (x < 0 || y < 0 || x >= w || y >= h) return
        val a = c ushr 24
        val i = y * w + x
        if (a == 255) px[i] = c else if (a > 0) px[i] = blend(px[i], c, a)
    }

    fun rect(x: Int, y: Int, rw: Int, rh: Int, c: Int) {
        val a = c ushr 24
        if (a == 0) return
        val x0 = max(x, 0); val y0 = max(y, 0)
        val x1 = min(x + rw, w); val y1 = min(y + rh, h)
        if (x0 >= x1 || y0 >= y1) return
        if (a == 255) {
            for (yy in y0 until y1) java.util.Arrays.fill(px, yy * w + x0, yy * w + x1, c)
        } else {
            for (yy in y0 until y1) {
                val row = yy * w
                for (xx in x0 until x1) px[row + xx] = blend(px[row + xx], c, a)
            }
        }
    }

    fun hline(x: Int, y: Int, len: Int, c: Int) = rect(x, y, len, 1, c)
    fun vline(x: Int, y: Int, len: Int, c: Int) = rect(x, y, 1, len, c)

    fun line(x0: Int, y0: Int, x1: Int, y1: Int, c: Int) {
        var x = x0; var y = y0
        val dx = abs(x1 - x0); val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        var guard = 0
        while (guard++ < 2000) {
            put(x, y, c)
            if (x == x1 && y == y1) break
            val e2 = 2 * err
            if (e2 >= dy) { err += dy; x += sx }
            if (e2 <= dx) { err += dx; y += sy }
        }
    }

    /** Thick line made of small squares (used for limbs). */
    fun thick(x0: Int, y0: Int, x1: Int, y1: Int, t: Int, c: Int) {
        val n = max(abs(x1 - x0), abs(y1 - y0))
        if (n == 0) { rect(x0, y0, t, t, c); return }
        for (i in 0..n) {
            val x = x0 + (x1 - x0) * i / n
            val y = y0 + (y1 - y0) * i / n
            rect(x, y, t, t, c)
        }
    }

    fun ellipse(cx: Int, cy: Int, rx: Int, ry: Int, c: Int) {
        if (rx <= 0 || ry <= 0) return
        for (yy in -ry..ry) {
            val k = 1f - (yy.toFloat() * yy) / (ry.toFloat() * ry)
            if (k < 0f) continue
            val half = (rx * Math.sqrt(k.toDouble())).toInt()
            rect(cx - half, cy + yy, half * 2 + 1, 1, c)
        }
    }

    fun circle(cx: Int, cy: Int, r: Int, c: Int) = ellipse(cx, cy, r, r, c)

    fun vgrad(x: Int, y: Int, rw: Int, rh: Int, c1: Int, c2: Int) {
        for (i in 0 until rh) {
            val t = if (rh <= 1) 0f else i.toFloat() / (rh - 1)
            rect(x, y + i, rw, 1, com.lastwitness.core.Col.mix(c1, c2, t))
        }
    }

    /** Copies a window of [src] (same height) into this canvas honouring alpha. */
    fun drawLayer(src: PixelCanvas, srcX: Int, dstX: Int = 0, dstW: Int = w) {
        val rows = min(h, src.h)
        for (y in 0 until rows) {
            val sRow = y * src.w
            val dRow = y * w
            for (x in 0 until dstW) {
                val sx = srcX + x
                if (sx < 0 || sx >= src.w) continue
                val dx = dstX + x
                if (dx < 0 || dx >= w) continue
                val s = src.px[sRow + sx]
                val a = s ushr 24
                if (a == 255) px[dRow + dx] = s
                else if (a > 0) px[dRow + dx] = blend(px[dRow + dx], s, a)
            }
        }
    }

    /** Sprite from rows of palette characters ('.' = transparent). */
    fun sprite(x: Int, y: Int, rows: Array<String>, pal: Map<Char, Int>, flip: Boolean = false) {
        for (j in rows.indices) {
            val row = rows[j]
            for (i in row.indices) {
                val ch = row[i]
                if (ch == '.' || ch == ' ') continue
                val c = pal[ch] ?: continue
                put(if (flip) x + row.length - 1 - i else x + i, y + j, c)
            }
        }
    }

    companion object {
        fun blend(d: Int, s: Int, a: Int): Int {
            if ((d ushr 24) == 0) return s
            val ia = 255 - a
            val r = (((s shr 16) and 255) * a + ((d shr 16) and 255) * ia) / 255
            val g = (((s shr 8) and 255) * a + ((d shr 8) and 255) * ia) / 255
            val b = ((s and 255) * a + (d and 255) * ia) / 255
            return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
    }
}
