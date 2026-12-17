package com.lastwitness.renderer

import com.lastwitness.core.Col
import com.lastwitness.core.Rng
import kotlin.math.max
import kotlin.math.sin

private fun h(v: Int) = Col.hex(v)

/** Shared pixel-art palette. */
object Pal {
    val WOOD = h(0x6B4426); val WOOD_D = h(0x442a16); val WOOD_L = h(0x94643a); val WOOD_LL = h(0xb88455)
    val METAL = h(0x6f7780); val METAL_D = h(0x464c54); val METAL_L = h(0xa3acb4)
    val PAPER = h(0xe6dcc0); val PAPER_D = h(0xb9ac8a)
    val BLACK = h(0x0c0c10); val GLASS = h(0x7fa6b8); val GOLD = h(0xd8a840)
    val RED = h(0x8a2a2a); val GREEN = h(0x3f6a4a); val BLUE = h(0x35527a); val CREAM = h(0xd9c9a0)
}

/** Draw helper: positions are relative to a prop centre [cx] and the world baseline [GY]; [up] is height above the floor. */
class Pen(val pc: PixelCanvas, val cx: Int) {
    fun r(dx: Int, up: Int, w: Int, hh: Int, c: Int) = pc.rect(cx + dx, GY - up, w, hh, c)
    fun p(dx: Int, up: Int, c: Int) = pc.put(cx + dx, GY - up, c)
    fun e(dx: Int, up: Int, rx: Int, ry: Int, c: Int) = pc.ellipse(cx + dx, GY - up, rx, ry, c)
    fun l(x0: Int, u0: Int, x1: Int, u1: Int, c: Int) = pc.line(cx + x0, GY - u0, cx + x1, GY - u1, c)
    /** Shaded box: base colour with light top edge and dark right/bottom edges. */
    fun box(dx: Int, up: Int, w: Int, hh: Int, base: Int) {
        r(dx, up, w, hh, base)
        r(dx, up, w, 1, Col.lighten(base, 0.25f))
        r(dx + w - 1, up, 1, hh, Col.darken(base, 0.3f))
        r(dx, up - hh + 1, w, 1, Col.darken(base, 0.4f))
    }
}

object Props {
    /** Draws a prop of [kind] centred at screen x [cx]. [open] animates doors (0..1). */
    fun draw(pc: PixelCanvas, kind: String, cx: Int, v: Int, t: Float, open: Float = 0f) {
        val p = Pen(pc, cx)
        when (kind) {
            "desk" -> desk(p, v)
            "chair" -> chair(p, v)
            "bookshelf" -> bookshelf(p, v)
            "cabinet" -> cabinet(p, v)
            "archive" -> archive(p, v)
            "door" -> door(p, v, open)
            "window" -> window(p, v, t)
            "rug" -> rug(p, v)
            "bed" -> bed(p)
            "sofa" -> sofa(p, v)
            "tv" -> tv(p, t)
            "samovar" -> samovar(p)
            "heater" -> heater(p)
            "phone" -> phoneTable(p)
            "tea" -> tea(p)
            "calendar" -> calendar(p, v)
            "poster" -> poster(p, v)
            "board" -> board(p, v)
            "clock" -> clock(p, t)
            "frame" -> frame(p, v)
            "lamp" -> lamp(p)
            "ceilamp" -> ceilLamp(p, v)
            "streetlamp" -> streetLamp(p)
            "crate" -> crate(p, v)
            "boxes" -> boxes(p, v)
            "barrel" -> barrel(p)
            "rack" -> rack(p, v)
            "trash" -> trash(p)
            "bench" -> bench(p)
            "car" -> car(p, v)
            "tree" -> tree(p, v, t)
            "booth" -> booth(p)
            "counter" -> counter(p, v)
            "goods" -> goods(p, v)
            "bookrack" -> bookrack(p, v)
            "puddle" -> puddle(p, t)
            "papers" -> papers(p, v)
            "safe" -> safe(p)
            "tape" -> tapePlayer(p)
            "mirror" -> oneWay(p)
            "table" -> table(p)
            "stool" -> stool(p)
            "locker" -> locker(p)
            "cot" -> cot(p)
            "prints" -> prints(p, v)
            "tracks" -> tracks(p)
            "newsstand" -> newsStand(p)
            "sign" -> sign(p, v)
            "fridge" -> fridge(p)
            "jars" -> jars(p)
            "pillar" -> pillar(p, v)
            "note" -> note(p)
            "dresser" -> dresser(p)
            "plant" -> plant(p, t)
            "shutter" -> shutter(p, v)
            "radio" -> radio(p)
            "stairs" -> stairs(p)
            "flag" -> flag(p)
            "ladder" -> ladder(p)
            else -> crate(p, v)
        }
    }

    private fun desk(p: Pen, v: Int) {
        val top = if (v == 2) Pal.METAL else Pal.WOOD_L
        p.box(-30, 27, 60, 4, top)
        p.r(-28, 23, 3, 23, Pal.WOOD_D); p.r(25, 23, 3, 23, Pal.WOOD_D)
        p.box(-26, 23, 22, 23, Pal.WOOD)
        for (i in 0..2) { p.r(-24, 21 - i * 7, 18, 1, Pal.WOOD_D); p.r(-17, 18 - i * 7, 4, 2, Pal.GOLD) }
        p.r(6, 22, 20, 1, Pal.WOOD_D)
        when (v) {
            0 -> { p.r(-8, 29, 14, 2, Pal.PAPER); p.r(-6, 31, 10, 1, Pal.PAPER_D); p.r(12, 31, 3, 4, Pal.BLACK); p.r(13, 34, 1, 2, Pal.GOLD) }
            1 -> { p.box(-4, 38, 12, 8, h(0x2c3036)); p.r(-3, 37, 10, 6, h(0x1c3a34)); p.r(-1, 30, 6, 2, h(0x2c3036)); p.r(12, 31, 12, 5, h(0x20232a)); p.r(14, 32, 8, 1, Pal.METAL_L) }
            2 -> { p.box(-10, 33, 18, 6, h(0x3a3f45)); p.r(-8, 32, 14, 1, Pal.METAL_L); p.r(14, 31, 8, 4, Pal.PAPER) }
            else -> { p.r(-14, 29, 12, 2, Pal.PAPER); p.r(-12, 30, 12, 2, Pal.PAPER_D); p.r(6, 31, 10, 5, Pal.GREEN); p.r(8, 32, 6, 1, Pal.PAPER) }
        }
    }

    private fun chair(p: Pen, v: Int) {
        val c = if (v == 1) h(0x2d3a4a) else Pal.WOOD
        p.r(-9, 14, 18, 3, c); p.r(-9, 14, 18, 1, Col.lighten(c, 0.3f))
        p.r(-8, 11, 2, 11, Pal.WOOD_D); p.r(6, 11, 2, 11, Pal.WOOD_D)
        p.r(-9, 33, 3, 20, c); p.r(-9, 33, 1, 20, Col.lighten(c, 0.25f))
        p.r(-9, 33, 14, 2, Col.darken(c, 0.2f))
    }

    private fun bookshelf(p: Pen, v: Int) {
        p.box(-22, 66, 44, 66, Pal.WOOD)
        p.r(-20, 64, 40, 62, h(0x24160c))
        val rng = Rng(v * 37L + 5)
        val cols = intArrayOf(h(0x7a2d2d), h(0x2e4a6e), h(0x3f6a4a), h(0xb88b3a), h(0x5a3a6e), h(0xcfc2a0), h(0x6d4a2a))
        for (row in 0 until 5) {
            val base = 61 - row * 12
            p.r(-20, base - 11, 40, 1, Pal.WOOD_L)
            var x = -19
            while (x < 18) {
                val bw = 2 + rng.int(3); val bh = 7 + rng.int(4)
                if (rng.chance(0.08f)) { x += 3; continue }
                p.r(x, base - 11 + bh + 1 - 1, bw, bh, cols[rng.int(cols.size)])
                p.r(x, base - 11 + bh, 1, bh, Col.withA(0xFFFFFF, 34))
                x += bw
            }
        }
    }

    private fun cabinet(p: Pen, v: Int) {
        val c = if (v == 1) h(0x59664f) else Pal.METAL
        p.box(-13, 52, 26, 52, c)
        for (i in 0..3) {
            val y = 49 - i * 12
            p.r(-11, y, 22, 10, Col.darken(c, 0.12f)); p.r(-11, y, 22, 1, Col.lighten(c, 0.3f))
            p.r(-4, y - 4, 8, 2, Pal.METAL_D); p.r(-3, y - 6, 6, 1, Pal.PAPER)
        }
    }

    private fun archive(p: Pen, v: Int) {
        p.r(-34, 86, 3, 86, Pal.METAL_D); p.r(31, 86, 3, 86, Pal.METAL_D)
        val rng = Rng(v * 11L + 2)
        for (s in 0..4) {
            val base = 80 - s * 17
            p.r(-34, base - 14, 68, 2, Pal.METAL)
            var x = -31
            while (x < 29) {
                val bw = 6 + rng.int(5)
                val c = intArrayOf(h(0x8a7a5a), h(0x6e6a58), h(0x9a8a68), h(0x5c6a5e))[rng.int(4)]
                p.box(x, base - 14 + 13, bw, 13, c)
                p.r(x + 1, base - 14 + 9, bw - 2, 3, Pal.PAPER)
                x += bw + 1
            }
        }
    }

    private fun door(p: Pen, v: Int, open: Float) {
        val frame = if (v == 1) Pal.METAL_D else Pal.WOOD_D
        p.r(-17, 62, 34, 62, frame)
        p.r(-15, 60, 30, 60, h(0x0b0a0e))
        val leafW = (30 * (1f - open * 0.85f)).toInt().coerceAtLeast(3)
        val leaf = when (v) { 1 -> h(0x4e5a52); 2 -> h(0x3d3f46); 3 -> h(0x55646c); else -> Pal.WOOD }
        if (open > 0.05f) { p.r(-15, 52, 30, 52, h(0x151218)) }
        p.r(-15, 60, leafW, 60, leaf)
        p.r(-15, 60, leafW, 1, Col.lighten(leaf, 0.3f))
        if (leafW > 12) {
            p.r(-11, 54, leafW - 8, 22, Col.darken(leaf, 0.2f)); p.r(-11, 26, leafW - 8, 18, Col.darken(leaf, 0.2f))
            p.r(-10, 53, leafW - 10, 1, Col.lighten(leaf, 0.15f))
            if (v == 3) p.r(-10, 54, leafW - 10, 20, Col.withA(Pal.GLASS, 200))
            if (v == 2) for (i in 0..4) p.r(-13 + i * 5, 58, 1, 56, Pal.BLACK)
        }
        p.r(-15 + leafW - 5, 28, 3, 3, Pal.GOLD)
    }

    private fun window(p: Pen, v: Int, t: Float) {
        p.r(-18, 98, 36, 52, Pal.WOOD_D)
        when (v) {
            2 -> {
                val cols = intArrayOf(h(0xb84a3a), h(0x3a6aa0), h(0xd8a840), h(0x3f8a5a))
                for (i in 0..2) for (j in 0..3) p.r(-16 + i * 11, 96 - j * 12, 10, 11, cols[(i + j) % 4])
            }
            3 -> {
                p.r(-16, 96, 32, 48, h(0x2a3a52))
                for (i in 0..9) p.r(-16, 96 - i * 5, 32, 3, h(0x8a9099))
            }
            else -> {
                p.pc.vgrad(p.cx - 16, GY - 96, 32, 48, if (v == 1) h(0x39485c) else h(0x14224a), if (v == 1) h(0x6d8196) else h(0x384a72))
                if (v == 0) { p.pc.circle(p.cx + 8, GY - 84, 3, h(0xf0e8c8)) }
                if (v == 1) for (i in 0..5) { val y = ((t * 40f + i * 17) % 46).toInt(); p.r(-14 + i * 5, 94 - y, 1, 5, h(0xaec4d8)) }
            }
        }
        p.r(-1, 96, 2, 48, Pal.WOOD_D); p.r(-16, 73, 32, 2, Pal.WOOD_D)
        p.r(-20, 47, 40, 3, Pal.WOOD_L)
    }

    private fun rug(p: Pen, v: Int) {
        val base = intArrayOf(h(0x7a2430), h(0x2f4a7a), h(0x6a3a22))[v % 3]
        val acc = intArrayOf(h(0xd8b060), h(0xc8a0a0), h(0xd8c090))[v % 3]
        val w = 74
        p.pc.rect(p.cx - w / 2, GY + 3, w, 15, base)
        p.pc.rect(p.cx - w / 2, GY + 3, w, 1, Col.lighten(base, 0.3f))
        p.pc.rect(p.cx - w / 2 + 3, GY + 5, w - 6, 11, Col.darken(base, 0.25f))
        p.pc.rect(p.cx - w / 2 + 5, GY + 7, w - 10, 7, base)
        p.pc.ellipse(p.cx, GY + 10, 14, 3, acc); p.pc.ellipse(p.cx, GY + 10, 9, 2, Col.darken(base, 0.3f))
        for (i in 0 until 8) { p.pc.put(p.cx - 30 + i * 8, GY + 10, acc); p.pc.put(p.cx - 28 + i * 8, GY + 8, acc) }
        for (i in 0 until 12) { p.pc.put(p.cx - w / 2 - 1, GY + 3 + i, acc); p.pc.put(p.cx + w / 2, GY + 3 + i, acc) }
    }

    private fun bed(p: Pen) {
        p.box(-36, 22, 72, 6, Pal.WOOD); p.r(-36, 36, 5, 36, Pal.WOOD_D); p.r(31, 30, 5, 30, Pal.WOOD_D)
        p.box(-31, 28, 62, 10, h(0x8a4a4a)); p.r(-31, 28, 62, 2, h(0xc8b8a0))
        p.box(-30, 36, 16, 6, h(0xddd4c0)); p.r(-8, 26, 30, 1, h(0x6a2a2a))
    }

    private fun sofa(p: Pen, v: Int) {
        val c = if (v == 1) h(0x2d4a5a) else h(0x6a3030)
        p.box(-30, 34, 60, 26, c); p.box(-32, 24, 8, 22, Col.darken(c, 0.1f)); p.box(24, 24, 8, 22, Col.darken(c, 0.1f))
        p.r(-24, 20, 48, 2, Col.lighten(c, 0.2f)); p.r(-23, 32, 21, 1, Col.darken(c, 0.4f)); p.r(2, 32, 21, 1, Col.darken(c, 0.4f))
        p.r(-30, 3, 3, 3, Pal.WOOD_D); p.r(27, 3, 3, 3, Pal.WOOD_D)
    }

    private fun tv(p: Pen, t: Float) {
        p.box(-14, 20, 28, 20, Pal.WOOD); p.r(-12, 17, 24, 2, Pal.WOOD_D)
        p.box(-12, 40, 24, 18, h(0x25272b))
        val fl = 0.7f + 0.3f * sin(t * 9f)
        p.r(-10, 38, 18, 14, Col.shade(h(0x6a8ca8), fl)); p.r(-9, 37, 6, 3, Col.shade(h(0xb0c8d8), fl))
        p.r(10, 36, 2, 2, Pal.RED)
    }

    private fun samovar(p: Pen) {
        p.box(-14, 24, 28, 3, Pal.WOOD_L); p.r(-12, 21, 3, 21, Pal.WOOD_D); p.r(9, 21, 3, 21, Pal.WOOD_D)
        p.e(0, 36, 6, 8, Pal.GOLD); p.r(-5, 30, 10, 1, h(0xfff0b0)); p.r(-2, 46, 4, 3, Pal.GOLD); p.r(7, 36, 4, 2, Pal.GOLD)
        p.e(-1, 34, 2, 5, h(0xf0d070))
    }

    private fun heater(p: Pen) {
        p.box(-9, 34, 18, 34, h(0x4a4f56)); p.r(-7, 30, 14, 10, h(0x1a1a1e)); p.r(-5, 28, 10, 6, h(0xc86a28))
        p.r(-2, 36, 4, 3, h(0xe8a040)); p.r(-3, 45, 6, 14, Pal.METAL_D); p.r(-1, 40, 2, 12, Pal.METAL)
    }

    private fun phoneTable(p: Pen) {
        p.box(-14, 22, 28, 3, Pal.WOOD_L); p.r(-12, 19, 3, 19, Pal.WOOD_D); p.r(9, 19, 3, 19, Pal.WOOD_D)
        p.box(-7, 28, 14, 6, h(0x1a1a1c)); p.r(-5, 31, 10, 2, h(0x35363a)); p.r(-6, 33, 12, 2, h(0x1a1a1c)); p.r(-4, 29, 2, 1, Pal.PAPER)
        p.r(-6, 29, 1, 5, h(0x1a1a1c))
    }

    private fun tea(p: Pen) {
        p.box(-18, 22, 36, 3, Pal.WOOD_L); p.r(-16, 19, 3, 19, Pal.WOOD_D); p.r(13, 19, 3, 19, Pal.WOOD_D)
        for (dx in intArrayOf(-9, 3)) { p.r(dx, 28, 7, 5, Pal.PAPER); p.r(dx + 1, 29, 5, 1, h(0x7a3a1a)); p.r(dx - 2, 24, 11, 2, Pal.PAPER_D) }
        p.r(10, 30, 6, 8, Pal.GOLD); p.r(9, 38, 8, 1, Pal.GOLD)
    }

    private fun calendar(p: Pen, v: Int) {
        p.r(-9, 100, 18, 24, Pal.PAPER); p.r(-9, 100, 18, 6, Pal.RED)
        for (i in 0..4) for (j in 0..3) p.r(-7 + i * 3, 92 - j * 4, 2, 2, Pal.PAPER_D)
        p.r(-2, 91, 4, 4, Pal.RED); p.r(-1, 92, 2, 2, Pal.PAPER)
        p.r(0, 102, 1, 3, Pal.BLACK)
    }

    private fun poster(p: Pen, v: Int) {
        val c = intArrayOf(h(0x6e2a2a), h(0x274a6a), h(0x3d5a3a), h(0x8a7a48))[v % 4]
        p.box(-11, 100, 22, 30, h(0xd8cfb8)); p.r(-9, 98, 18, 26, c)
        p.r(-6, 92, 12, 3, h(0xe8dcb0)); p.r(-7, 84, 14, 1, h(0xe8dcb0)); p.r(-7, 81, 10, 1, h(0xe8dcb0))
        p.pc.circle(p.cx, GY - 106, 3, h(0xe8dcb0))
    }

    private fun board(p: Pen, v: Int) {
        p.box(-36, 108, 72, 56, Pal.WOOD_D); p.r(-34, 106, 68, 52, h(0x8a6a44))
        val rng = Rng(v + 7L)
        for (i in 0..5) {
            val x = -30 + (i % 3) * 22; val y = 100 - (i / 3) * 26
            p.r(x, y, 16, 20, if (i % 2 == 0) Pal.PAPER else h(0xc8d0d8))
            p.r(x + 2, y - 2, 12, 9, h(0x555a60))
            p.r(x + 3, y - 12, 10, 1, Pal.BLACK); p.r(x + 3, y - 15, 8, 1, Pal.BLACK)
            p.r(x + 7, y + 1, 2, 2, Pal.RED)
        }
        p.l(-22, 92, -2, 70, Pal.RED); p.l(-2, 70, 20, 94, Pal.RED); p.l(20, 94, -22, 66, h(0xaa3030))
    }

    private fun clock(p: Pen, t: Float) {
        p.pc.circle(p.cx, GY - 118, 8, Pal.METAL_D); p.pc.circle(p.cx, GY - 118, 7, Pal.PAPER)
        p.l(0, 118, 0, 123, Pal.BLACK); p.l(0, 118, 4, 116, Pal.BLACK)
        p.p(0, 118, Pal.RED)
    }

    private fun frame(p: Pen, v: Int) {
        p.box(-9, 96, 18, 22, Pal.GOLD); p.r(-7, 94, 14, 18, intArrayOf(h(0x4a5a6a), h(0x6a5a44), h(0x3a4a3a))[v % 3])
        p.pc.circle(p.cx, GY - 90, 4, h(0xcab08a)); p.r(-5, 84, 10, 5, h(0x2a2a30))
    }

    private fun lamp(p: Pen) {
        p.r(-1, 50, 3, 50, Pal.METAL_D); p.r(-6, 3, 12, 3, Pal.METAL_D)
        p.r(-8, 66, 16, 12, h(0xe8c878)); p.r(-8, 66, 16, 1, h(0xfff0c0)); p.r(-6, 54, 12, 1, h(0xb89048))
    }

    private fun ceilLamp(p: Pen, v: Int) {
        p.pc.rect(p.cx, 0, 1, 18, Pal.METAL_D)
        if (v == 1) { p.pc.rect(p.cx - 24, 18, 48, 4, h(0xdfe6dc)); p.pc.rect(p.cx - 24, 18, 48, 1, h(0xffffff)); p.pc.rect(p.cx - 25, 17, 50, 1, Pal.METAL_D) }
        else { p.pc.rect(p.cx - 7, 18, 14, 3, Pal.METAL_D); p.pc.circle(p.cx, 24, 4, h(0xffe8a0)); p.pc.circle(p.cx, 24, 2, h(0xffffff)) }
    }

    private fun streetLamp(p: Pen) {
        p.r(-2, 100, 4, 100, h(0x2c3036)); p.r(-1, 100, 1, 100, h(0x4a5058))
        p.r(-2, 8, 8, 8, h(0x2c3036)); p.r(-4, 6, 12, 3, h(0x2c3036))
        p.r(-2, 100, 14, 3, h(0x2c3036))
        p.r(2, 98, 11, 3, h(0xfff4c0)); p.r(1, 101, 13, 1, h(0x1c1e22))
    }

    private fun crate(p: Pen, v: Int) {
        val s = 16 + (v % 3) * 4
        p.box(-s, s * 2, s * 2, s * 2, Pal.WOOD_L)
        p.r(-s, s, s * 2, 2, Pal.WOOD_D); p.r(-s, s * 2 - s, s * 2, 1, Pal.WOOD_D)
        p.r(-s + 1, 2 * s, 3, s * 2, Pal.WOOD_D); p.r(s - 4, 2 * s, 3, s * 2, Pal.WOOD_D)
        p.l(-s + 2, 2 * s - 1, s - 3, 2, Pal.WOOD_D)
    }

    private fun boxes(p: Pen, v: Int) {
        p.box(-22, 18, 24, 18, h(0x9a7a4a)); p.r(-22, 11, 24, 2, h(0xb89a68)); p.r(-12, 18, 4, 18, h(0xb89a68))
        p.box(4, 14, 20, 14, h(0x8a6a3c)); p.r(6, 8, 16, 2, h(0xb89a68))
        p.box(-14, 34, 18, 16, h(0xa8884e)); p.r(-8, 34, 5, 16, h(0xc8aa72))
    }

    private fun barrel(p: Pen) {
        p.e(0, 17, 11, 17, h(0x3a4a58)); p.r(-11, 26, 22, 2, h(0x252f38)); p.r(-11, 8, 22, 2, h(0x252f38))
        p.r(-8, 30, 3, 26, h(0x5c6e7e)); p.r(-12, 18, 24, 1, h(0x20282f))
        p.r(-6, 33, 12, 2, h(0x252f38))
    }

    private fun rack(p: Pen, v: Int) {
        p.r(-40, 90, 3, 90, Pal.METAL_D); p.r(37, 90, 3, 90, Pal.METAL_D)
        for (i in 0..3) {
            val y = 20 + i * 22
            p.box(-40, y, 80, 3, h(0xb8742a))
            if (v % 2 == 0 || i > 0) { p.box(-34, y + 14, 20, 14, h(0x9a7a4a)); p.box(-8, y + 10, 16, 10, h(0x8a6a3c)); p.box(16, y + 16, 18, 16, h(0xa8884e)) }
        }
    }

    private fun trash(p: Pen) {
        p.box(-9, 22, 18, 22, h(0x2d5a46)); p.r(-10, 24, 20, 3, h(0x1f3f30)); p.r(-8, 17, 16, 1, h(0x3d7a5a))
        p.r(-2, 28, 5, 4, Pal.PAPER_D)
    }

    private fun bench(p: Pen) {
        p.box(-26, 18, 52, 4, Pal.WOOD); p.box(-26, 32, 52, 4, Pal.WOOD); p.box(-26, 28, 52, 2, Pal.WOOD_D)
        p.r(-23, 16, 3, 16, Pal.METAL_D); p.r(20, 16, 3, 16, Pal.METAL_D); p.r(-23, 32, 3, 14, Pal.METAL_D); p.r(20, 32, 3, 14, Pal.METAL_D)
    }

    private fun car(p: Pen, v: Int) {
        val body = intArrayOf(h(0xd8d8d0), h(0xd8a020), h(0x3a5a46), h(0x6a2a2a), h(0x2a3a5a))[v % 5]
        val dark = Col.darken(body, 0.35f)
        p.pc.ellipse(p.cx, GY + 4, 44, 4, Col.withA(0x000000, 70))
        p.box(-42, 18, 84, 14, body); p.box(-22, 32, 44, 12, body)
        p.r(-19, 31, 18, 10, h(0x8fb0c0)); p.r(1, 31, 18, 10, h(0x8fb0c0)); p.r(-1, 31, 2, 10, dark)
        p.r(-19, 31, 5, 3, h(0xc8e0ee)); p.r(-42, 10, 84, 1, dark)
        p.r(-42, 14, 6, 3, h(0xffe8a0)); p.r(36, 14, 6, 3, h(0xa02020)); p.r(-42, 8, 84, 2, Pal.METAL_D)
        for (wx in intArrayOf(-26, 24)) { p.pc.circle(p.cx + wx, GY - 6, 8, Pal.BLACK); p.pc.circle(p.cx + wx, GY - 6, 4, Pal.METAL); p.pc.circle(p.cx + wx, GY - 6, 1, Pal.METAL_D) }
        if (v == 1) { p.r(-6, 48, 12, 5, h(0xfff4b0)); p.r(-4, 47, 8, 3, Pal.BLACK) }
    }

    private fun tree(p: Pen, v: Int, t: Float) {
        p.r(-3, 40, 6, 40, h(0x3d2a1c)); p.r(-1, 40, 2, 40, h(0x5a3e28))
        val rng = Rng(p.cx * 31L + v)
        val cols = intArrayOf(h(0x8a4a1a), h(0xa86a22), h(0x6a3a14), h(0xc88a2c))
        val sway = (sin(t * 1.4f) * 1.5f).toInt()
        for (i in 0 until 26) {
            val dx = rng.int(40) - 20 + sway; val up = 36 + rng.int(34)
            p.r(dx, up, 4 + rng.int(4), 3 + rng.int(3), cols[rng.int(4)])
        }
        p.l(0, 50, -14, 64, h(0x3d2a1c)); p.l(0, 54, 14, 68, h(0x3d2a1c))
    }

    private fun booth(p: Pen) {
        p.box(-14, 62, 28, 62, h(0x3a5a78)); p.r(-12, 56, 24, 38, h(0x9ec4d8)); p.r(-12, 56, 8, 38, h(0xc8e4f0))
        p.r(-12, 18, 24, 12, h(0x2a4258)); p.r(-8, 26, 16, 6, Pal.BLACK); p.r(-5, 25, 10, 2, Pal.GOLD)
        p.r(-6, 64, 12, 6, h(0xf0f0e8)); p.r(-4, 63, 8, 2, h(0x2a4a8a)); p.r(2, 46, 5, 8, h(0x1a1a1c))
    }

    private fun counter(p: Pen, v: Int) {
        p.box(-40, 34, 80, 4, Pal.WOOD_LL); p.box(-38, 30, 76, 30, Pal.WOOD)
        for (i in 0..4) p.r(-34 + i * 15, 26, 10, 22, Pal.WOOD_D)
        p.box(8, 44, 14, 10, h(0x3a3f45)); p.r(10, 42, 10, 3, h(0x7a9a6a)); p.r(-30, 38, 12, 3, Pal.PAPER)
        if (v == 1) { p.r(-22, 40, 8, 6, Pal.GOLD) }
    }

    private fun goods(p: Pen, v: Int) {
        p.r(-30, 70, 3, 70, Pal.METAL_D); p.r(27, 70, 3, 70, Pal.METAL_D)
        val rng = Rng(v + 91L)
        val cs = intArrayOf(h(0xb83a3a), h(0x3a7ab8), h(0xd8b030), h(0x4a9a5a), h(0xe8e0d0), h(0x8a3a8a))
        for (s in 0..3) {
            val y = 62 - s * 18
            p.r(-30, y - 12, 60, 2, Pal.METAL)
            var x = -27
            while (x < 25) { val bw = 4 + rng.int(4); val bh = 7 + rng.int(5); p.box(x, y - 12 + bh + 1, bw, bh, cs[rng.int(6)]); x += bw + 1 }
        }
    }

    private fun bookrack(p: Pen, v: Int) {
        p.box(-26, 70, 52, 70, h(0x5a3a22))
        val rng = Rng(v + 3L)
        val cs = intArrayOf(h(0x8a2a2a), h(0x2a4a7a), h(0x3a6a4a), h(0xc8a040), h(0xe0d8c0), h(0x5a3a7a), h(0x2a2a30))
        for (s in 0..5) {
            val y = 66 - s * 11
            p.r(-24, y - 9, 48, 1, h(0x3a2414))
            var x = -23
            while (x < 21) { val bw = 2 + rng.int(3); val bh = 6 + rng.int(3); p.r(x, y - 9 + bh, bw, bh, cs[rng.int(7)]); x += bw }
        }
    }

    private fun puddle(p: Pen, t: Float) {
        p.pc.ellipse(p.cx, GY + 8, 22, 3, Col.withA(0x1a2a3a, 130)); p.pc.ellipse(p.cx, GY + 8, 16, 2, Col.withA(0x6a8aa8, 120))
        val a = ((t * 1.5f) % 1f)
        p.pc.hline(p.cx - (3 + (a * 9).toInt()), GY + 8, 1, Col.withA(0xC8DCF0, ((1 - a) * 160).toInt()))
    }

    private fun papers(p: Pen, v: Int) {
        p.r(-10, 3, 18, 2, Pal.PAPER); p.r(-8, 4, 18, 1, Pal.PAPER_D); p.r(-4, 5, 12, 1, Pal.PAPER); p.r(2, 2, 10, 1, Pal.PAPER_D)
        p.p(-2, 5, h(0x555555)); p.p(0, 5, h(0x555555))
    }

    private fun safe(p: Pen) {
        p.box(-14, 34, 28, 34, h(0x3a4048)); p.r(-11, 31, 22, 28, h(0x4a525a)); p.pc.circle(p.cx + 2, GY - 18, 6, h(0x2a3036))
        p.pc.circle(p.cx + 2, GY - 18, 3, Pal.METAL_L); p.r(-9, 8, 3, 3, Pal.METAL_D); p.r(8, 8, 3, 3, Pal.METAL_D)
    }

    private fun tapePlayer(p: Pen) {
        p.box(-14, 22, 28, 3, Pal.WOOD_L); p.r(-12, 19, 3, 19, Pal.WOOD_D); p.r(9, 19, 3, 19, Pal.WOOD_D)
        p.box(-9, 31, 18, 9, h(0x2a2c30)); p.pc.circle(p.cx - 4, GY - 27, 2, Pal.PAPER_D); p.pc.circle(p.cx + 4, GY - 27, 2, Pal.PAPER_D)
        p.r(-7, 24, 14, 2, h(0x1a1a1c)); p.p(6, 31, Pal.RED)
    }

    private fun oneWay(p: Pen) {
        p.box(-36, 92, 72, 48, h(0x24282e)); p.pc.vgrad(p.cx - 33, GY - 90, 66, 42, h(0x4a6270), h(0x2a3a46))
        p.r(-30, 86, 14, 3, h(0x6a8898)); p.r(-26, 80, 8, 2, h(0x6a8898))
    }

    private fun table(p: Pen) {
        p.box(-30, 26, 60, 4, h(0x6a6e70)); p.r(-27, 22, 3, 22, Pal.METAL_D); p.r(24, 22, 3, 22, Pal.METAL_D)
        p.r(-2, 30, 14, 1, Pal.PAPER); p.r(-20, 29, 6, 3, h(0x20232a))
    }

    private fun stool(p: Pen) {
        p.box(-8, 18, 16, 3, Pal.WOOD); p.r(-7, 15, 2, 15, Pal.WOOD_D); p.r(5, 15, 2, 15, Pal.WOOD_D)
    }

    private fun locker(p: Pen) {
        p.box(-14, 62, 28, 62, h(0x4a5a6a)); p.r(-12, 58, 24, 2, h(0x2a3640))
        for (i in 0..3) p.r(-8, 54 - i * 3, 14, 1, h(0x2a3640))
        p.r(8, 30, 2, 8, Pal.METAL_L); p.r(-8, 18, 14, 14, h(0x3a4856))
    }

    private fun cot(p: Pen) {
        p.box(-26, 14, 52, 3, h(0x5a6a4a)); p.r(-24, 11, 2, 11, Pal.METAL_D); p.r(22, 11, 2, 11, Pal.METAL_D)
        p.box(-24, 20, 20, 6, h(0x8a7a5a)); p.box(-2, 17, 24, 4, h(0x5a4a3a))
    }

    private fun prints(p: Pen, v: Int) {
        val c = h(0x2a2418)
        for (i in 0 until 6) {
            val x = -24 + i * 9
            p.pc.rect(p.cx + x, GY + 4 + (i % 2) * 3, 5, 3, Col.withA(0x1a1610, 190))
            p.pc.rect(p.cx + x + 5, GY + 5 + (i % 2) * 3, 2, 2, Col.withA(0x1a1610, 190))
        }
        p.pc.rect(p.cx - 24, GY + 12, 5, 3, c)
    }

    private fun tracks(p: Pen) {
        for (k in 0..1) for (i in 0 until 12) p.pc.rect(p.cx - 36 + i * 6, GY + 6 + k * 7, 4, 2, Col.withA(0x1a1610, 170))
    }

    private fun newsStand(p: Pen) {
        p.box(-18, 40, 36, 40, h(0x2a5a7a)); p.r(-16, 28, 32, 16, h(0x1a3a52))
        for (i in 0..3) p.r(-14 + i * 8, 26, 6, 11, intArrayOf(h(0xe8dcc0), h(0xd8b0a0), h(0xc8d8e0), h(0xe8d890))[i])
        p.r(-20, 46, 40, 6, h(0xd84a2a)); p.r(-12, 45, 24, 2, Pal.PAPER)
    }

    private fun sign(p: Pen, v: Int) {
        val c = intArrayOf(h(0x2a6a4a), h(0x8a2a2a), h(0x2a4a8a), h(0x8a6a2a))[v % 4]
        p.box(-26, 128, 52, 14, c); p.r(-24, 126, 48, 10, Col.lighten(c, 0.12f))
        for (i in 0..6) p.r(-20 + i * 6, 122, 3, 6, Pal.PAPER)
        p.r(-1, 140, 2, 6, Pal.METAL_D)
    }

    private fun fridge(p: Pen) {
        p.box(-14, 64, 28, 64, h(0xd8dad4)); p.r(-14, 38, 28, 1, h(0x8a8e88)); p.r(10, 56, 2, 12, h(0x6a6e68)); p.r(10, 30, 2, 8, h(0x6a6e68))
    }

    private fun jars(p: Pen) {
        p.box(-30, 56, 60, 3, Pal.WOOD); p.r(-28, 53, 3, 53, Pal.WOOD_D); p.r(25, 53, 3, 53, Pal.WOOD_D); p.box(-30, 30, 60, 3, Pal.WOOD)
        val cs = intArrayOf(h(0xa85a2a), h(0x7a8a3a), h(0xb89a3a), h(0x8a3a3a))
        for (i in 0..4) { p.box(-26 + i * 11, 68, 8, 11, cs[i % 4]); p.r(-26 + i * 11, 57, 8, 2, h(0x3a2a1a)) }
        for (i in 0..3) { p.box(-22 + i * 13, 42, 9, 12, cs[(i + 1) % 4]); p.r(-22 + i * 13, 31, 9, 2, h(0x3a2a1a)) }
    }

    private fun pillar(p: Pen, v: Int) {
        val c = if (v == 1) h(0x6a6a62) else h(0x5a5650)
        p.r(-8, 176, 16, 176, c); p.r(-8, 176, 3, 176, Col.lighten(c, 0.15f)); p.r(5, 176, 3, 176, Col.darken(c, 0.35f))
        p.r(-10, 8, 20, 8, Col.darken(c, 0.2f))
    }

    private fun note(p: Pen) {
        p.r(-4, 78, 9, 11, h(0xf0e8a0)); p.r(-3, 75, 7, 1, h(0x6a6a50)); p.r(-3, 72, 5, 1, h(0x6a6a50)); p.p(0, 79, Pal.RED)
    }

    private fun dresser(p: Pen) {
        p.box(-24, 38, 48, 38, Pal.WOOD); for (i in 0..2) { p.r(-22, 35 - i * 11, 44, 9, Pal.WOOD_D); p.r(-3, 32 - i * 11, 6, 2, Pal.GOLD) }
        p.r(-18, 42, 8, 5, Pal.PAPER); p.r(2, 44, 10, 6, h(0x5a6a7a))
    }

    private fun plant(p: Pen, t: Float) {
        p.box(-7, 16, 14, 16, h(0x8a4a2a))
        val s = (sin(t * 1.3f) * 1.2f).toInt()
        for (i in 0..6) { p.l(0, 16, -12 + i * 4 + s, 40 + (i % 3) * 8, h(0x3a7a3a)); p.r(-12 + i * 4 + s, 42 + (i % 3) * 8, 4, 4, h(0x4a9a4a)) }
    }

    private fun shutter(p: Pen, v: Int) {
        val c = intArrayOf(h(0x5a6a5a), h(0x6a5a4a), h(0x4a5a6a))[v % 3]
        p.box(-30, 66, 60, 66, c)
        for (i in 0..15) p.r(-30, 64 - i * 4, 60, 1, Col.darken(c, 0.3f))
        p.r(-3, 6, 6, 2, Pal.METAL_L)
    }

    private fun radio(p: Pen) {
        p.box(-9, 14, 18, 12, h(0x6a4a2a)); p.r(-7, 12, 8, 7, h(0xc8b078)); p.pc.circle(p.cx + 4, GY - 8, 2, Pal.GOLD); p.r(-5, 26, 1, 8, Pal.METAL_L)
    }

    private fun stairs(p: Pen) {
        for (i in 0..6) p.box(-24 + i * 4, 4 + i * 6, 52 - i * 4, 6, h(0x5a5650))
    }

    private fun flag(p: Pen) {
        p.r(-1, 112, 2, 40, Pal.METAL_D)
        p.r(1, 112, 22, 5, h(0x3a8a4a)); p.r(1, 107, 22, 5, Pal.PAPER); p.r(1, 102, 22, 5, h(0xb83a3a)); p.r(10, 108, 4, 3, h(0xb83a3a))
    }

    private fun ladder(p: Pen) {
        p.r(-8, 70, 2, 70, Pal.WOOD_D); p.r(6, 70, 2, 70, Pal.WOOD_D)
        for (i in 0..8) p.r(-8, 66 - i * 8, 16, 2, Pal.WOOD)
    }
}
