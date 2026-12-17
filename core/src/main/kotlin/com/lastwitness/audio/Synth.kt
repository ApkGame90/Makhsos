package com.lastwitness.audio

import com.lastwitness.core.Rng
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** Procedural sound synthesis. Everything (music + effects) is generated in code, no audio files are needed. */
object Synth {
    const val RATE = 22050

    private fun freq(semi: Int, root: Float): Float = root * 2f.pow(semi / 12f)
    private fun toShorts(buf: FloatArray, peak: Float = 0.85f): ShortArray {
        var m = 0.0001f
        for (v in buf) m = max(m, abs(v))
        val k = peak / m
        return ShortArray(buf.size) { (buf[it] * k * 32767f).toInt().coerceIn(-32767, 32767).toShort() }
    }

    private fun tau(x: Float) = (2.0 * PI).toFloat() * x

    /** Seamless loop by cross-fading the tail into the head. */
    private fun makeLoop(buf: FloatArray, fade: Int): FloatArray {
        val n = buf.size - fade
        val out = FloatArray(n)
        for (i in 0 until n) out[i] = buf[i]
        for (i in 0 until fade) {
            val t = i / fade.toFloat()
            out[i] = buf[i] * t + buf[n + i] * (1f - t)
        }
        return out
    }

    // ------------------------------------------------------------------ music
    class MusicSpec(val root: Float, val scale: IntArray, val bpm: Float, val bars: Int, val prog: IntArray, val density: Float, val beat: Boolean, val seed: Long, val bright: Float)

    private val specs = mapOf(
        "menu" to MusicSpec(73.4f, intArrayOf(0, 1, 4, 5, 7, 8, 10), 60f, 8, intArrayOf(0, 0, 5, 3), 0.40f, false, 11, 0.7f),
        "noir" to MusicSpec(55f, intArrayOf(0, 2, 3, 5, 7, 8, 11), 68f, 8, intArrayOf(0, 5, 3, 4), 0.34f, false, 23, 0.5f),
        "tense" to MusicSpec(82.4f, intArrayOf(0, 1, 3, 5, 7, 8, 10), 92f, 8, intArrayOf(0, 1, 0, 4), 0.30f, true, 37, 0.4f),
        "calm" to MusicSpec(65.4f, intArrayOf(0, 2, 3, 7, 8), 54f, 8, intArrayOf(0, 3, 4, 0), 0.30f, false, 51, 0.8f)
    )

    val musicIds: List<String> get() = specs.keys.toList()

    fun music(id: String): ShortArray {
        val s = specs[id] ?: specs.getValue("noir")
        val beatLen = RATE * 60f / s.bpm
        val barLen = (beatLen * 4).toInt()
        val total = barLen * s.bars
        val tail = RATE * 2
        val buf = FloatArray(total + tail)
        val rng = Rng(s.seed)
        // pad
        for (bar in 0 until s.bars) {
            val deg = s.prog[bar % s.prog.size]
            val r = freq(s.scale[deg % s.scale.size], s.root * 2f)
            val third = freq(s.scale[(deg + 2) % s.scale.size] + (if ((deg + 2) >= s.scale.size) 12 else 0), s.root * 2f)
            val fifth = freq(s.scale[(deg + 4) % s.scale.size] + (if ((deg + 4) >= s.scale.size) 12 else 0), s.root * 2f)
            val start = bar * barLen
            for (i in 0 until barLen + RATE) {
                val t = i / RATE.toFloat()
                val env = min(1f, t / 1.2f) * (if (i > barLen) max(0f, 1f - (i - barLen) / RATE.toFloat()) else 1f)
                val lfo = 0.75f + 0.25f * sin(tau(0.13f * (start + i) / RATE))
                var v = 0f
                for (f in floatArrayOf(r, third, fifth)) {
                    v += sin(tau(f * t)) * 0.5f + sin(tau(f * 2.003f * t)) * 0.18f * s.bright + sin(tau(f * 0.998f * t)) * 0.3f
                }
                val idx = start + i
                if (idx < buf.size) buf[idx] += v * env * lfo * 0.09f
            }
        }
        // bass
        for (bar in 0 until s.bars) {
            val deg = s.prog[bar % s.prog.size]
            val f = freq(s.scale[deg % s.scale.size], s.root)
            for (b in intArrayOf(0, 2)) {
                val st = (bar * barLen + b * beatLen).toInt()
                val len = (beatLen * 1.8f).toInt()
                for (i in 0 until len) { val t = i / RATE.toFloat(); if (st + i < buf.size) buf[st + i] += (sin(tau(f * t)) + 0.3f * sin(tau(f * 2 * t))) * exp(-t * 2.2f) * 0.3f }
            }
        }
        // lead pluck with delay
        val lead = FloatArray(buf.size)
        for (bar in 0 until s.bars) for (e in 0 until 8) {
            if (!rng.chance(s.density * (if (e % 2 == 0) 1.2f else 0.7f))) continue
            val idx = rng.int(s.scale.size) + (if (rng.chance(0.4f)) s.scale.size else 0)
            val semi = s.scale[idx % s.scale.size] + 12 * (idx / s.scale.size)
            val f = freq(semi, s.root * 4f)
            val st = (bar * barLen + e * beatLen / 2).toInt()
            val len = RATE
            for (i in 0 until len) {
                val t = i / RATE.toFloat()
                val env = exp(-t * 4.5f)
                val v = (sin(tau(f * t)) + 0.5f * sin(tau(f * 2f * t)) * exp(-t * 9f) + 0.25f * sin(tau(f * 3f * t))) * env
                if (st + i < lead.size) lead[st + i] += v * 0.16f
            }
        }
        val d = (beatLen * 0.75f).toInt()
        for (i in lead.indices) { val v = lead[i] + (if (i >= d) lead[i - d] * 0.0f else 0f); buf[i] += v }
        for (i in d until buf.size) buf[i] += lead[i - d] * 0.38f
        for (i in 2 * d until buf.size) buf[i] += lead[i - 2 * d] * 0.18f
        if (s.beat) {
            for (bar in 0 until s.bars) for (b in 0 until 4) {
                val st = (bar * barLen + b * beatLen).toInt()
                for (i in 0 until 5000) { val t = i / RATE.toFloat(); if (st + i < buf.size) buf[st + i] += sin(tau((70f - 140f * t) * t)) * exp(-t * 14f) * (if (b % 2 == 0) 0.45f else 0.25f) }
            }
        }
        return toShorts(makeLoop(buf, tail))
    }

    // ------------------------------------------------------------------ effects
    private fun noise(rng: Rng): Float = rng.float() * 2f - 1f

    fun sfx(id: String): ShortArray = when (id) {
        "step" -> step(1, 1200f)
        "step2" -> step(2, 900f)
        "door" -> door()
        "drawer" -> drawer()
        "paper" -> paper()
        "pickup" -> blips(floatArrayOf(660f, 990f), 0.07f, 0.25f)
        "discover" -> discover()
        "click" -> blips(floatArrayOf(1400f), 0.03f, 0.1f)
        "error" -> buzz()
        "ring" -> ring()
        "type" -> typeSfx()
        "rainloop" -> rain()
        "windloop" -> wind()
        "streetloop" -> street()
        "officeloop" -> office()
        "roomloop" -> room()
        else -> blips(floatArrayOf(800f), 0.05f, 0.1f)
    }

    val sfxIds = listOf("step", "step2", "door", "drawer", "paper", "pickup", "discover", "click", "error", "ring", "type")
    val loopIds = listOf("rainloop", "windloop", "streetloop", "officeloop", "roomloop")

    private fun step(seed: Int, cutoff: Float): ShortArray {
        val rng = Rng(seed * 17L)
        val n = (RATE * 0.12f).toInt(); val buf = FloatArray(n)
        var y = 0f; val a = min(1f, tau(cutoff) / RATE)
        for (i in 0 until n) { val t = i / RATE.toFloat(); y += a * (noise(rng) - y); buf[i] = y * exp(-t * 40f) * 1.2f + sin(tau(85f * t)) * exp(-t * 30f) * 0.6f }
        return toShorts(buf, 0.55f)
    }

    private fun door(): ShortArray {
        val rng = Rng(5)
        val n = (RATE * 0.9f).toInt(); val buf = FloatArray(n)
        var ph = 0f; var y = 0f
        for (i in 0 until n) {
            val t = i / RATE.toFloat()
            if (t < 0.7f) {
                val f = 150f + 90f * sin(t * 3.2f) + 20f * sin(t * 31f)
                ph += f / RATE
                val saw = (ph % 1f) * 2f - 1f
                y += 0.15f * (saw - y)
                buf[i] += y * sin(t / 0.7f * PI.toFloat()) * 0.35f
            } else {
                val tt = t - 0.7f
                buf[i] += (sin(tau(70f * tt)) * 0.9f + noise(rng) * 0.25f) * exp(-tt * 28f)
            }
        }
        return toShorts(buf, 0.7f)
    }

    private fun drawer(): ShortArray {
        val rng = Rng(9)
        val n = (RATE * 0.55f).toInt(); val buf = FloatArray(n)
        var y = 0f; var y2 = 0f
        for (i in 0 until n) {
            val t = i / RATE.toFloat()
            val x = noise(rng)
            y += 0.25f * (x - y); y2 += 0.05f * (y - y2)
            val sc = (y - y2) * (if (t < 0.4f) sin(t / 0.4f * PI.toFloat()) else 0f) * 0.9f
            val th = if (t > 0.4f) sin(tau(110f * (t - 0.4f))) * exp(-(t - 0.4f) * 30f) * 0.7f else 0f
            buf[i] = sc + th
        }
        return toShorts(buf, 0.6f)
    }

    private fun paper(): ShortArray {
        val rng = Rng(21)
        val n = (RATE * 0.38f).toInt(); val buf = FloatArray(n)
        var y = 0f
        for (i in 0 until n) {
            val t = i / RATE.toFloat()
            val x = noise(rng); y += 0.6f * (x - y)
            val flutter = if (sin(tau(23f * t)) + sin(tau(37f * t)) > 0.2f) 1f else 0.25f
            buf[i] = (x - y) * flutter * sin(t / 0.38f * PI.toFloat()).pow(0.7f) * 0.8f
        }
        return toShorts(buf, 0.5f)
    }

    private fun blips(fs: FloatArray, each: Float, tailT: Float): ShortArray {
        val seg = (RATE * each).toInt(); val tail = (RATE * tailT).toInt()
        val buf = FloatArray(seg * fs.size + tail)
        for ((k, f) in fs.withIndex()) for (i in 0 until seg + tail) {
            val t = i / RATE.toFloat(); val idx = k * seg + i
            if (idx < buf.size) buf[idx] += sin(tau(f * t)) * exp(-t * (if (tailT > 0.15f) 14f else 60f)) * 0.6f
        }
        return toShorts(buf, 0.5f)
    }

    private fun discover(): ShortArray {
        val notes = floatArrayOf(329.6f, 415.3f, 493.9f, 659.3f)
        val n = (RATE * 1.6f).toInt(); val buf = FloatArray(n)
        for ((k, f) in notes.withIndex()) {
            val st = (k * 0.11f * RATE).toInt()
            for (i in 0 until n - st) {
                val t = i / RATE.toFloat()
                val v = (sin(tau(f * t)) + 0.4f * sin(tau(f * 2f * t)) + 0.15f * sin(tau(f * 3f * t))) * exp(-t * 2.6f)
                buf[st + i] += v * 0.3f
                val d = (0.18f * RATE).toInt()
                if (st + i + d < n) buf[st + i + d] += v * 0.12f
            }
        }
        for (i in 0 until n) buf[i] += sin(tau(82f * i / RATE)) * exp(-i / RATE.toFloat() * 3f) * 0.2f
        return toShorts(buf, 0.6f)
    }

    private fun buzz(): ShortArray {
        val n = (RATE * 0.2f).toInt(); val buf = FloatArray(n)
        for (i in 0 until n) { val t = i / RATE.toFloat(); buf[i] = (if (sin(tau(130f * t)) > 0) 1f else -1f) * (1f - t / 0.2f) * 0.4f }
        return toShorts(buf, 0.35f)
    }

    private fun ring(): ShortArray {
        val n = (RATE * 1.6f).toInt(); val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i / RATE.toFloat()
            val on = (t < 0.4f) || (t in 0.6f..1.0f)
            if (on) buf[i] = (sin(tau(440f * t)) + sin(tau(480f * t))) * (0.6f + 0.4f * sin(tau(20f * t))) * 0.35f
        }
        return toShorts(buf, 0.45f)
    }

    private fun typeSfx(): ShortArray {
        val rng = Rng(3)
        val n = (RATE * 0.04f).toInt(); val buf = FloatArray(n)
        for (i in 0 until n) { val t = i / RATE.toFloat(); buf[i] = noise(rng) * exp(-t * 160f) }
        return toShorts(buf, 0.25f)
    }

    private fun rain(): ShortArray {
        val rng = Rng(31)
        val fade = RATE / 2; val n = RATE * 6 + fade; val buf = FloatArray(n)
        var y = 0f; var z = 0f
        for (i in 0 until n) {
            val x = noise(rng)
            y += 0.35f * (x - y); z += 0.02f * (x - z)
            buf[i] = (y - z * 0.4f) * 0.5f
        }
        for (k in 0 until 140) { val st = rng.int(n - 400); for (i in 0 until 300) buf[st + i] += sin(tau((1800f + rng.int(1200)) * i / RATE)) * exp(-i / 40f) * 0.03f }
        return toShorts(makeLoop(buf, fade), 0.5f)
    }

    private fun wind(): ShortArray {
        val rng = Rng(44)
        val fade = RATE / 2; val n = RATE * 8 + fade; val buf = FloatArray(n)
        var y = 0f; var y2 = 0f
        for (i in 0 until n) {
            val t = i / RATE.toFloat()
            val a = 0.01f + 0.03f * (0.5f + 0.5f * sin(tau(0.25f * t)))
            val x = noise(rng); y += a * (x - y); y2 += a * 0.6f * (y - y2)
            buf[i] = y2 * 6f * (0.6f + 0.4f * sin(tau(0.125f * t + 1f)))
        }
        return toShorts(makeLoop(buf, fade), 0.45f)
    }

    private fun street(): ShortArray {
        val rng = Rng(55)
        val fade = RATE / 2; val n = RATE * 8 + fade; val buf = FloatArray(n)
        var y = 0f
        for (i in 0 until n) { y += 0.004f * (noise(rng) - y); buf[i] = y * 8f }
        for (carStart in intArrayOf(RATE * 2, RATE * 5)) {
            var z = 0f
            for (i in 0 until RATE * 2) {
                val t = i / (RATE * 2f)
                z += 0.05f * (noise(rng) - z)
                if (carStart + i < n) buf[carStart + i] += z * sin(t * PI.toFloat()).pow(2) * 1.4f
            }
        }
        for (i in 0 until n) buf[i] += sin(tau(55f * i / RATE)) * 0.05f
        return toShorts(makeLoop(buf, fade), 0.4f)
    }

    private fun office(): ShortArray {
        val rng = Rng(66)
        val fade = RATE / 2; val n = RATE * 6 + fade; val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i / RATE.toFloat()
            buf[i] = sin(tau(50f * t)) * 0.12f + sin(tau(100f * t)) * 0.06f + sin(tau(7000f * t)) * 0.004f + noise(rng) * 0.01f
        }
        for (k in 0 until 18) { val st = rng.int(n - 400); for (i in 0 until 200) buf[st + i] += noise(rng) * exp(-i / 30f) * 0.12f }
        return toShorts(makeLoop(buf, fade), 0.3f)
    }

    private fun room(): ShortArray {
        val rng = Rng(77)
        val fade = RATE / 2; val n = RATE * 6 + fade; val buf = FloatArray(n)
        var y = 0f
        for (i in 0 until n) { y += 0.003f * (noise(rng) - y); buf[i] = y * 5f + sin(tau(60f * i / RATE)) * 0.03f }
        for (k in 0 until 6) { val st = k * RATE; for (i in 0 until 700) buf[st + i] += sin(tau(1900f * i / RATE)) * exp(-i / 90f) * 0.08f }
        return toShorts(makeLoop(buf, fade), 0.28f)
    }
}
