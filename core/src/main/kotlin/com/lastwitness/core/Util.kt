package com.lastwitness.core

import kotlin.math.max
import kotlin.math.min

/** ARGB colour helpers. */
object Col {
    fun rgb(r: Int, g: Int, b: Int): Int =
        (0xFF shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)

    fun hex(v: Int): Int = v or (0xFF shl 24)
    fun a(c: Int) = c ushr 24
    fun r(c: Int) = (c shr 16) and 255
    fun g(c: Int) = (c shr 8) and 255
    fun b(c: Int) = c and 255
    fun withA(c: Int, a: Int): Int = (a.coerceIn(0, 255) shl 24) or (c and 0xFFFFFF)
    fun withAf(c: Int, a: Float): Int = withA(c, (a * 255f).toInt())

    fun mix(c1: Int, c2: Int, t: Float): Int {
        val k = t.coerceIn(0f, 1f)
        return rgb(
            (r(c1) + (r(c2) - r(c1)) * k).toInt(),
            (g(c1) + (g(c2) - g(c1)) * k).toInt(),
            (b(c1) + (b(c2) - b(c1)) * k).toInt()
        )
    }

    fun shade(c: Int, f: Float): Int = (c and (0xFF shl 24)) or (rgb((r(c) * f).toInt(), (g(c) * f).toInt(), (b(c) * f).toInt()) and 0xFFFFFF)
    fun lighten(c: Int, t: Float): Int = mix(c, 0xFFFFFFFF.toInt(), t)
    fun darken(c: Int, t: Float): Int = mix(c, 0xFF000000.toInt(), t)
}

private val faDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

/** Converts Latin digits to Persian digits. */
fun fa(n: Int): String = faStr(n.toString())

fun faStr(s: String): String {
    val sb = StringBuilder(s.length)
    for (ch in s) sb.append(if (ch in '0'..'9') faDigits[ch - '0'] else ch)
    return sb.toString()
}

/** Deterministic xorshift RNG (so procedural art is identical on every platform). */
class Rng(seed: Long) {
    private var s: Long = if (seed == 0L) 88172645463325252L else seed
    fun next(): Long {
        s = s xor (s shl 13)
        s = s xor (s ushr 7)
        s = s xor (s shl 17)
        return s
    }
    fun int(n: Int): Int = if (n <= 0) 0 else ((next() ushr 1) % n).toInt()
    fun float(): Float = ((next() ushr 40) and 0xFFFFFF).toFloat() / 16777216f
    fun range(a: Float, b: Float): Float = a + (b - a) * float()
    fun chance(p: Float): Boolean = float() < p
}

fun clamp(v: Float, a: Float, b: Float): Float = max(a, min(b, v))
fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
fun smooth(t: Float): Float { val k = clamp(t, 0f, 1f); return k * k * (3 - 2 * k) }

/** Splits text into lines that fit [maxW] using the supplied measuring gfx. */
fun wrapText(g: Gfx, text: String, size: Float, maxW: Float, bold: Boolean = false): List<String> {
    val out = ArrayList<String>()
    for (para in text.split("\n")) {
        var cur = ""
        for (w in para.split(" ")) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (cur.isNotEmpty() && g.measure(t, size, bold) > maxW) {
                out.add(cur); cur = w
            } else cur = t
        }
        out.add(cur)
    }
    return out
}
