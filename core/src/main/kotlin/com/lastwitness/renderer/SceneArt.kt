package com.lastwitness.renderer

import com.lastwitness.core.Col
import com.lastwitness.core.Rng
import com.lastwitness.levels.LevelDef
import com.lastwitness.levels.Theme

private fun h(v: Int) = Col.hex(v)

/**
 * Pre-renders the static parallax layers of a level (sky/mountains, mid skyline, main walls/floor/decor).
 * Layers are cached once per level load so per-frame cost is only a copy.
 */
class SceneArt(val def: LevelDef, val vw: Int) {
    val worldW = def.width
    val outdoor = def.theme == Theme.STREET || def.theme == Theme.ALLEY
    val farFactor = 0.25f
    val midFactor = 0.55f
    var far: PixelCanvas? = null
    var mid: PixelCanvas? = null
    val main = PixelCanvas(worldW, WORLD_H)
    val dynamicKinds = setOf("tv", "puddle", "tree", "plant", "window", "clock")

    init {
        val rng = Rng(def.id * 7919L + 13)
        if (outdoor) {
            far = PixelCanvas(((worldW - vw) * farFactor).toInt() + vw + 2, WORLD_H).also { buildFar(it, rng) }
            mid = PixelCanvas(((worldW - vw) * midFactor).toInt() + vw + 2, WORLD_H).also { buildMid(it, Rng(def.id * 31L + 5)) }
        }
        buildMain(rng)
        for (p in def.props) if (!p.front && p.kind !in dynamicKinds) Props.draw(main, p.kind, p.x, p.v, 0f)
    }

    // ---------- far / mid layers ----------
    private fun buildFar(pc: PixelCanvas, rng: Rng) {
        val night = def.tone != 9
        pc.vgrad(0, 0, pc.w, WORLD_H, if (night) h(0x0b1224) else h(0x6a8aa8), if (night) h(0x3a3a58) else h(0xd8c8a8))
        if (night) for (i in 0 until pc.w / 6) pc.put(rng.int(pc.w), rng.int(90), Col.withA(0xFFFFFF, 60 + rng.int(150)))
        if (def.weather != com.lastwitness.levels.Weather.RAIN && def.weather != com.lastwitness.levels.Weather.HEAVY_RAIN) {
            pc.circle(pc.w - 70, 40, 9, h(0xe8e0c0)); pc.circle(pc.w - 67, 38, 8, h(0x0f1830))
        } else {
            for (i in 0 until 10) pc.ellipse(rng.int(pc.w), 20 + rng.int(40), 40 + rng.int(40), 6 + rng.int(5), Col.withA(0x2a3048, 140))
        }
        // Alborz mountains
        var x = 0
        var y = 118
        while (x < pc.w) {
            y = (y + rng.int(13) - 6).coerceIn(86, 140)
            pc.rect(x, y, 3, WORLD_H - y, h(0x1c2440)); x += 3
        }
        x = 0; y = 140
        while (x < pc.w) {
            y = (y + rng.int(9) - 4).coerceIn(118, 156)
            pc.rect(x, y, 3, WORLD_H - y, h(0x161c34)); x += 3
        }
    }

    private fun buildMid(pc: PixelCanvas, rng: Rng) {
        var x = -10
        while (x < pc.w) {
            val bw = 26 + rng.int(40); val bh = 50 + rng.int(60)
            val c = intArrayOf(h(0x141a2c), h(0x1a2036), h(0x10162a))[rng.int(3)]
            pc.rect(x, 168 - bh, bw, bh + 48, c)
            pc.rect(x, 168 - bh, bw, 1, Col.lighten(c, 0.15f))
            var wy = 168 - bh + 6
            while (wy < 160) { var wx = x + 4; while (wx < x + bw - 5) { if (rng.chance(0.28f)) pc.rect(wx, wy, 3, 4, Col.withA(0xE8B860, 170)); wx += 7 }; wy += 9 }
            if (rng.chance(0.18f)) { // minaret / dome
                pc.rect(x + bw / 2 - 2, 168 - bh - 30, 4, 30, c); pc.circle(x + bw / 2, 168 - bh - 32, 3, c)
            }
            if (rng.chance(0.14f)) pc.ellipse(x + bw / 2, 168 - bh, bw / 3, 10, h(0x1a3a5a))
            x += bw + rng.int(8)
        }
    }

    // ---------- main layer ----------
    private fun noise(pc: PixelCanvas, x0: Int, y0: Int, x1: Int, y1: Int, c: Int, n: Int, rng: Rng) {
        for (i in 0 until n) pc.put(x0 + rng.int(x1 - x0), y0 + rng.int(y1 - y0), c)
    }

    private fun bricks(pc: PixelCanvas, x0: Int, y0: Int, x1: Int, y1: Int, cols: IntArray, mortar: Int, rng: Rng) {
        pc.rect(x0, y0, x1 - x0, y1 - y0, mortar)
        var row = 0; var y = y0
        while (y < y1) {
            var x = x0 - (if (row % 2 == 0) 0 else 6)
            while (x < x1) {
                val c = cols[rng.int(cols.size)]
                val bw = 11; val bh = 5
                pc.rect(x + 1, y + 1, bw, bh, c)
                pc.rect(x + 1, y + 1, bw, 1, Col.lighten(c, 0.12f))
                x += 12
            }
            y += 6; row++
        }
    }

    private fun floorTiles(pc: PixelCanvas, y0: Int, a: Int, b: Int, line: Int) {
        pc.vgrad(0, y0, worldW, WORLD_H - y0, a, Col.darken(a, 0.35f))
        var y = y0 + 4; var step = 5
        while (y < WORLD_H) { pc.hline(0, y, worldW, line); y += step; step += 2 }
        var x = 0
        while (x < worldW) { for (yy in y0 until WORLD_H) { if (((x / 20) + (yy / 12)) % 2 == 0) pc.put(x, yy, Col.withA(b, 40)) }; x += 1 }
        var vx = 0
        while (vx < worldW) { pc.rect(vx, y0, 1, WORLD_H - y0, Col.withA(0x000000, 36)); vx += 24 }
    }

    private fun planks(pc: PixelCanvas, y0: Int, base: Int, rng: Rng) {
        pc.vgrad(0, y0, worldW, WORLD_H - y0, base, Col.darken(base, 0.4f))
        var y = y0 + 3; var step = 4
        while (y < WORLD_H) { pc.hline(0, y, worldW, Col.withA(0x000000, 90)); y += step; step += 2 }
        for (i in 0 until worldW / 6) pc.rect(rng.int(worldW), y0 + rng.int(WORLD_H - y0), 1, 6 + rng.int(14), Col.withA(0x000000, 40))
    }

    private fun trim(pc: PixelCanvas, y: Int, c: Int) {
        pc.rect(0, y, worldW, 5, c); pc.rect(0, y, worldW, 1, Col.lighten(c, 0.25f)); pc.rect(0, y + 5, worldW, 2, Col.withA(0x000000, 90))
    }

    private fun ceiling(pc: PixelCanvas, c: Int) {
        pc.vgrad(0, 0, worldW, 16, Col.darken(c, 0.55f), Col.darken(c, 0.25f)); pc.rect(0, 16, worldW, 1, Col.darken(c, 0.6f))
    }

    private fun stains(pc: PixelCanvas, rng: Rng, count: Int, y1: Int = 160) {
        for (i in 0 until count) {
            val x = rng.int(worldW); val y = 20 + rng.int(y1 - 20)
            pc.ellipse(x, y, 3 + rng.int(14), 2 + rng.int(8), Col.withA(0x000000, 14 + rng.int(20)))
        }
    }

    private fun cracks(pc: PixelCanvas, rng: Rng, count: Int) {
        for (i in 0 until count) {
            var x = rng.int(worldW); var y = 20 + rng.int(60)
            for (k in 0 until 6 + rng.int(14)) { pc.put(x, y, Col.withA(0x000000, 150)); x += rng.int(3) - 1; y += 1 + rng.int(2) }
        }
    }

    private fun buildMain(rng: Rng) {
        val pc = main
        when (def.theme) {
            Theme.POLICE -> {
                pc.vgrad(0, 0, worldW, 168, h(0xcdc6a6), h(0xb0a888)); ceiling(pc, h(0xcdc6a6))
                pc.rect(0, 108, worldW, 60, h(0x486a56)); pc.rect(0, 108, worldW, 2, h(0x2c4034)); pc.rect(0, 110, worldW, 1, h(0x6a8a74))
                for (x in 0 until worldW step 3) pc.rect(x, 111, 1, 57, Col.withA(0x000000, 30))
                trim(pc, 163, h(0x2e3a34)); floorTiles(pc, 168, h(0x9a9482), h(0xb8b29c), Col.withA(0x000000, 70))
                stains(pc, rng, 18)
            }
            Theme.HOME -> {
                val wp = if (def.tone == 1) h(0x7a6a58) else h(0xcfbf98)
                pc.vgrad(0, 0, worldW, 168, wp, Col.darken(wp, 0.2f)); ceiling(pc, wp)
                pc.rect(0, 112, worldW, 56, if (def.tone == 1) h(0x4a3a30) else h(0x6a3a34)); pc.rect(0, 110, worldW, 3, h(0x3a2218))
                for (x in 0 until worldW step 6) { pc.rect(x, 114, 1, 52, Col.withA(0xE0B080, 50)); pc.put(x + 3, 130, Col.withA(0xE0B080, 90)); pc.put(x + 3, 150, Col.withA(0xE0B080, 90)) }
                var nx = 90
                while (nx < worldW - 40) { // arched niches (tāqcheh)
                    pc.rect(nx, 66, 14, 30, h(0x3a2a22)); pc.ellipse(nx + 7, 66, 7, 6, h(0x3a2a22)); pc.rect(nx + 1, 68, 12, 26, h(0x5a4636))
                    pc.rect(nx + 3, 90, 3, 5, h(0x4a7a8a)); nx += 210
                }
                trim(pc, 163, h(0x3a2218)); planks(pc, 168, if (def.tone == 1) h(0x5a4030) else h(0x7a5230), rng)
                stains(pc, rng, 10)
            }
            Theme.STREET -> buildStreet(pc, rng)
            Theme.ALLEY -> buildAlley(pc, rng)
            Theme.ABANDONED -> {
                pc.vgrad(0, 0, worldW, 168, h(0x6e7068), h(0x4e5048)); ceiling(pc, h(0x6e7068))
                for (i in 0 until worldW / 70) { val x = rng.int(worldW - 40); bricks(pc, x, 40 + rng.int(60), x + 20 + rng.int(40), 110 + rng.int(40), intArrayOf(h(0x8a4a38), h(0x7a3e2e), h(0x9a5a44)), h(0x5a5448), rng) }
                stains(pc, rng, 60); cracks(pc, rng, 14); trim(pc, 163, h(0x3a3a34))
                pc.vgrad(0, 168, worldW, 48, h(0x4a4a44), h(0x24241f)); noise(pc, 0, 168, worldW, WORLD_H, h(0x6a6a60), worldW / 2, rng); noise(pc, 0, 168, worldW, WORLD_H, h(0x1a1a16), worldW / 2, rng)
                for (i in 0 until worldW / 90) { pc.rect(rng.int(worldW), 160, 10 + rng.int(14), 8, h(0x34342e)) }
            }
            Theme.WAREHOUSE -> {
                pc.vgrad(0, 0, worldW, 168, h(0x5a6068), h(0x3e444c)); ceiling(pc, h(0x5a6068))
                for (x in 0 until worldW step 5) { pc.rect(x, 17, 1, 151, Col.withA(0x000000, 70)); pc.rect(x + 2, 17, 1, 151, Col.withA(0xFFFFFF, 14)) }
                var bx = 0
                while (bx < worldW) { pc.rect(bx, 0, 6, 168, h(0x2c3238)); pc.rect(bx + 1, 0, 1, 168, h(0x4a525a)); bx += 130 }
                pc.rect(0, 18, worldW, 5, h(0x2c3238)); stains(pc, rng, 30); trim(pc, 163, h(0x24282c))
                pc.vgrad(0, 168, worldW, 48, h(0x6a6a66), h(0x34342f)); noise(pc, 0, 168, worldW, WORLD_H, h(0x2a2a26), worldW, rng)
                for (i in 0 until worldW / 100) pc.ellipse(rng.int(worldW), 190 + rng.int(18), 10 + rng.int(16), 2 + rng.int(3), Col.withA(0x000000, 70))
            }
            Theme.ARCHIVE -> {
                pc.vgrad(0, 0, worldW, 168, h(0x8fa08a), h(0x6e7f6a)); ceiling(pc, h(0x8fa08a))
                pc.rect(0, 120, worldW, 48, h(0x5a6a58)); pc.rect(0, 118, worldW, 2, h(0x3a463a))
                trim(pc, 163, h(0x3a4638)); floorTiles(pc, 168, h(0x7a7a70), h(0x9a9a8e), Col.withA(0x000000, 60)); stains(pc, rng, 16)
            }
            Theme.INTERROGATION -> {
                pc.vgrad(0, 0, worldW, 168, h(0x6a7270), h(0x4e5654)); ceiling(pc, h(0x6a7270))
                pc.rect(0, 96, worldW, 72, h(0x44504c)); for (x in 0 until worldW step 14) pc.rect(x, 96, 1, 72, h(0x34403c))
                for (y in 96 until 168 step 12) pc.rect(0, y, worldW, 1, h(0x34403c))
                trim(pc, 163, h(0x242c2a)); pc.vgrad(0, 168, worldW, 48, h(0x3a3e3c), h(0x1c1e1d)); stains(pc, rng, 22)
            }
            Theme.SHOP -> {
                val book = def.tone == 1
                pc.vgrad(0, 0, worldW, 168, if (book) h(0x7a5a3c) else h(0xc8c4b0), if (book) h(0x5a3e28) else h(0xa8a48e)); ceiling(pc, if (book) h(0x7a5a3c) else h(0xc8c4b0))
                if (book) for (x in 0 until worldW step 4) pc.rect(x, 20, 1, 148, Col.withA(0x000000, 40))
                pc.rect(0, 118, worldW, 50, if (book) h(0x3e2a1a) else h(0x5a6a7a)); trim(pc, 163, h(0x2a2018))
                floorTiles(pc, 168, if (book) h(0x6a5238) else h(0xa8a896), if (book) h(0x8a6a48) else h(0xd0d0c0), Col.withA(0x000000, 60))
                stains(pc, rng, 12)
            }
            Theme.OFFICE -> {
                pc.vgrad(0, 0, worldW, 168, h(0x4a4e5a), h(0x363a46)); ceiling(pc, h(0x4a4e5a))
                pc.rect(0, 104, worldW, 64, h(0x3a2a22)); for (x in 0 until worldW step 16) pc.rect(x, 104, 1, 64, h(0x2a1c16)); pc.rect(0, 102, worldW, 3, h(0x1c120e))
                trim(pc, 163, h(0x1c120e)); planks(pc, 168, h(0x5a3a26), rng); stains(pc, rng, 8)
            }
            Theme.CELLAR -> {
                pc.vgrad(0, 0, worldW, 168, h(0x4a3a32), h(0x34281f))
                bricks(pc, 0, 14, worldW, 168, intArrayOf(h(0x6a4030), h(0x7a4a36), h(0x5a3628), h(0x704434)), h(0x2a1c16), rng)
                var ax = 60
                while (ax < worldW) { pc.ellipse(ax, 60, 36, 40, h(0x1c1410)); pc.ellipse(ax, 62, 32, 38, h(0x2a1e18)); ax += 170 }
                stains(pc, rng, 40); pc.vgrad(0, 168, worldW, 48, h(0x3a2e24), h(0x1c1510)); noise(pc, 0, 168, worldW, WORLD_H, h(0x5a4a38), worldW, rng)
            }
        }
    }

    private fun buildStreet(pc: PixelCanvas, rng: Rng) {
        var x = -10
        while (x < worldW) {
            val bw = 80 + rng.int(60)
            if (rng.chance(0.18f)) { x += 26; continue } // side-street gap showing parallax
            val top = 30 + rng.int(40)
            val base = intArrayOf(h(0x6a5a4c), h(0x7a6a58), h(0x5c5a56), h(0x6e5648))[rng.int(4)]
            pc.vgrad(x, top, bw, 168 - top, base, Col.darken(base, 0.3f))
            pc.rect(x, top, bw, 3, Col.lighten(base, 0.2f))
            noise(pc, x, top, x + bw, 168, Col.darken(base, 0.3f), bw * 3, rng)
            var wy = top + 10
            while (wy < 96) {
                var wx = x + 8
                while (wx < x + bw - 14) {
                    val lit = rng.chance(0.4f)
                    pc.rect(wx - 1, wy - 1, 12, 17, h(0x2a2018)); pc.rect(wx, wy, 10, 15, if (lit) h(0xe0b868) else h(0x1c2434))
                    if (lit) { pc.rect(wx + 4, wy, 1, 15, h(0x6a4a20)); pc.rect(wx, wy + 6, 10, 1, h(0x6a4a20)) }
                    pc.rect(wx - 2, wy + 15, 14, 2, h(0x3a3028))
                    wx += 22
                }
                wy += 26
            }
            // shop front
            val shopCol = intArrayOf(h(0x2a3a4a), h(0x3a2a2a), h(0x2a4036))[rng.int(3)]
            pc.rect(x + 4, 104, bw - 8, 64, h(0x1a1816))
            pc.rect(x + 8, 116, bw - 16, 50, if (rng.chance(0.6f)) h(0xc89a50) else h(0x2a3038))
            pc.rect(x + 4, 100, bw - 8, 12, shopCol); for (i in 0 until (bw - 16) / 7) pc.rect(x + 10 + i * 7, 103, 3, 5, h(0xe8dcb0))
            pc.rect(x + 4, 112, bw - 8, 2, Col.withA(0x000000, 120))
            x += bw + rng.int(6)
        }
        // sidewalk and road
        pc.vgrad(0, 168, worldW, 18, h(0x8a8a86), h(0x6e6e6a)); pc.rect(0, 168, worldW, 2, h(0xa8a8a2)); pc.rect(0, 184, worldW, 3, h(0x4a4a48))
        pc.vgrad(0, 187, worldW, 29, h(0x2c2f36), h(0x1a1c22))
        var dx = 0; while (dx < worldW) { pc.rect(dx, 202, 22, 2, h(0x8a8a70)); dx += 44 }
        for (i in 0 until worldW / 6) pc.put(rng.int(worldW), 188 + rng.int(28), Col.withA(0x000000, 70))
        for (i in 0 until worldW / 14) pc.rect(rng.int(worldW), 170 + rng.int(12), 6 + rng.int(8), 1, Col.withA(0x000000, 40))
    }

    private fun buildAlley(pc: PixelCanvas, rng: Rng) {
        // jagged roofline over sky strip
        val brick = intArrayOf(h(0x8a5a3e), h(0x7a4e36), h(0x946446), h(0x6e4630))
        bricks(pc, 0, 34, worldW, 168, brick, h(0x4a3226), rng)
        var x = 0; var top = 26
        while (x < worldW) { top = (top + rng.int(7) - 3).coerceIn(18, 40); pc.rect(x, top, 4, 34 - top + 2, h(0x5a3a2a)); pc.rect(x, top, 4, 1, h(0xa8744e)); x += 4 }
        stains(pc, rng, 40); cracks(pc, rng, 8)
        // plaster patches
        for (i in 0 until worldW / 90) { val px = rng.int(worldW - 50); pc.rect(px, 60 + rng.int(60), 24 + rng.int(26), 18 + rng.int(20), Col.withA(0xC8B890, 140)) }
        pc.rect(0, 150, worldW, 18, h(0x5a4638)); pc.rect(0, 150, worldW, 2, h(0x8a7258))
        pc.vgrad(0, 168, worldW, 48, h(0x4a4640), h(0x1e1c1a))
        for (yy in 172 until WORLD_H step 7) { var cx = (yy * 3) % 9; while (cx < worldW) { pc.ellipse(cx, yy, 4, 2, Col.withA(0x000000, 50)); pc.hline(cx - 3, yy - 2, 5, Col.withA(0xFFFFFF, 14)); cx += 9 } }
        pc.rect(0, 206, worldW, 4, h(0x14161a)); pc.rect(0, 206, worldW, 1, h(0x3a4048))
        // overhead wires
        var wx = 0; while (wx < worldW) { for (i in 0..40) pc.put(wx + i, 36 + (Math.sin(i / 40.0 * Math.PI) * 5).toInt(), h(0x16161a)); wx += 40 }
    }
}
