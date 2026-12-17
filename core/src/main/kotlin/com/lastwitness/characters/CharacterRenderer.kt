package com.lastwitness.characters

import com.lastwitness.animation.Pose
import com.lastwitness.core.Col
import com.lastwitness.renderer.PixelCanvas

private fun h(v: Int) = Col.hex(v)

/** Draws layered pixel-art characters and dialogue portraits. */
object CharacterRenderer {
    private val portraits = HashMap<String, PixelCanvas>()

    fun draw(pc: PixelCanvas, look: Look, cx: Int, feet: Int, f: Int, pose: Pose) {
        val ex = look.legExtra
        val hipY = -14 - ex
        val shY = -27 - ex
        val lean = pose.lean.toInt()
        val bob = pose.bob.toInt()
        val front = pose.turn > 0.05f
        val skin = look.skin
        val acc = look.acc
        val coat = look.coat ?: look.top
        val pantsD = Col.darken(look.pants, 0.3f)
        val w = 8 + look.wide

        fun X(dx: Int, ww: Int = 1): Int = if (f > 0) cx + dx else cx - dx - ww + 1
        fun bx(dx: Int, dy: Int, ww: Int, hh: Int, c: Int) = pc.rect(X(dx, ww), feet + dy, ww, hh, c)
        fun limb(x0: Int, y0: Int, x1: Int, y1: Int, t: Int, c: Int) {
            val a = if (f > 0) cx + x0 else cx - x0
            val b = if (f > 0) cx + x1 else cx - x1
            pc.thick(a - t / 2, feet + y0, b - t / 2, feet + y1, t, c)
        }

        // soft contact shadow is drawn by the scene; here only the body.
        val legLen = 14 + ex
        val hipX = 0
        // ----- back arm & leg -----
        val bhx = pose.handBx.toInt(); val bhy = pose.handBy.toInt()
        val sleeveD = Col.darken(coat, 0.3f)
        if (!front) {
            limb(-1, shY + 1 - bob, -1 + bhx / 2, shY + 6 + bhy / 2 - bob, 3, sleeveD)
            limb(-1 + bhx / 2, shY + 6 + bhy / 2 - bob, -1 + bhx, shY + bhy - bob, 3, sleeveD)
            bx(-1 + bhx, shY + bhy - 1 - bob, 3, 3, Col.darken(skin, 0.2f))
        }
        val fbx = pose.footBx.toInt(); val fby = pose.footBy.toInt()
        limb(hipX, hipY, hipX + fbx / 2 + 1, hipY + legLen / 2 + fby / 2, 4, pantsD)
        limb(hipX + fbx / 2 + 1, hipY + legLen / 2 + fby / 2, hipX + fbx, -2 + fby, 4, pantsD)
        bx(fbx - 1, -2 + fby, 6, 3, Col.darken(look.shoes, 0.2f))

        // ----- torso -----
        val coatLong = look.coat != null && (look.female || look.id == "arash" || look.id == "hamid" || look.id == "unknown" || look.id == "doctor" || look.id == "bahram")
        val bodyBottom = if (look.female) -6 else hipY + 3
        val tw = if (front) w - 2 else w
        val tx = -tw / 2 + lean / 2 + (if (front) 0 else 0)
        val torsoTop = shY - 1 - bob
        val torsoH = bodyBottom - torsoTop
        bx(tx, torsoTop, tw, torsoH, coat)
        bx(tx, torsoTop, tw, 1, Col.lighten(coat, 0.3f))
        bx(tx, torsoTop + 1, 1, torsoH - 1, Col.lighten(coat, 0.12f))
        bx(tx + tw - 1, torsoTop + 1, 1, torsoH - 1, Col.darken(coat, 0.3f))
        if (coatLong) { bx(tx, bodyBottom - 6, tw, 6, Col.darken(coat, 0.1f)); bx(tx + tw / 2, torsoTop + 3, 1, torsoH - 3, Col.darken(coat, 0.45f)) }
        if (look.coat != null && !look.female && look.top != coat) { // shirt V
            bx(tx + tw / 2 - 1, torsoTop + 1, 3, 6, look.top)
            if ("tie" in acc) bx(tx + tw / 2, torsoTop + 2, 1, 7, h(0x6a1e24))
        }
        if ("vest" in acc) { bx(tx + 1, torsoTop + 2, tw - 2, torsoH - 8, look.coat ?: look.top); bx(tx + tw / 2, torsoTop + 2, 1, torsoH - 8, Col.darken(look.coat ?: look.top, 0.4f)) }
        if ("badge" in acc) bx(tx + tw - 3, torsoTop + 4, 2, 2, h(0xd8b440))
        if ("floral" in acc) for (i in 0 until 6) bx(tx + 1 + (i * 3) % (tw - 1), torsoTop + 3 + i * 3, 1, 1, h(0x8a5a6a))
        if ("scarf" in acc) { bx(tx - 1, torsoTop - 1, tw + 2, 3, h(0x8a3a30)); bx(tx + 1, torsoTop + 2, 2, 5, h(0x8a3a30)) }
        if ("hood" in acc) bx(tx - 2, torsoTop - 3, 4, 5, Col.darken(look.top, 0.2f))
        if ("chador" in acc) {
            bx(tx - 3, torsoTop - 2, tw + 5, torsoH + 8, coat); bx(tx - 3, torsoTop - 2, 2, torsoH + 8, Col.darken(coat, 0.3f))
            bx(tx + tw, torsoTop + 3, 2, torsoH, Col.lighten(coat, 0.1f))
        }

        // ----- front leg -----
        val ffx = pose.footFx.toInt(); val ffy = pose.footFy.toInt()
        val pants = look.pants
        limb(hipX, hipY, hipX + ffx / 2 + 1, hipY + legLen / 2 + ffy / 2, 4, pants)
        limb(hipX + ffx / 2 + 1, hipY + legLen / 2 + ffy / 2, hipX + ffx, -2 + ffy, 4, pants)
        bx(ffx - 1, -2 + ffy, 6, 3, look.shoes)
        bx(ffx - 1, -2 + ffy, 6, 1, Col.lighten(look.shoes, 0.3f))
        if (look.female && "chador" !in acc) bx(tx, -8, tw, 3, Col.darken(coat, 0.15f))

        // ----- head -----
        val dip = pose.headDip.toInt()
        val hx = -3 + lean + (if (front) 0 else 0)
        val hy = shY - 11 - bob + dip
        val covered = look.style == 1
        if (front) {
            bx(hx, hy, 8, 10, skin); bx(hx, hy, 8, 1, Col.lighten(skin, 0.15f))
            if (!pose.blink) { bx(hx + 1, hy + 4, 2, 1, h(0x141010)); bx(hx + 5, hy + 4, 2, 1, h(0x141010)) }
            bx(hx + 3, hy + 6, 2, 1, Col.darken(skin, 0.3f)); bx(hx + 3, hy + 8, 2, 1, Col.darken(skin, 0.4f))
        } else {
            bx(hx, hy, 8, 10, skin)
            bx(hx, hy, 8, 1, Col.lighten(skin, 0.15f))
            bx(hx + 7, hy + 4, 1, 3, Col.lighten(skin, 0.12f))       // nose bridge highlight
            bx(hx + 8, hy + 5, 1, 2, skin)                              // nose
            bx(hx + 7, hy + 8, 1, 1, Col.darken(skin, 0.3f))
            if (!pose.blink) bx(hx + 5, hy + 4, 2, 1, h(0x141010))
            if (pose.mouth) bx(hx + 6, hy + 8, 2, 2, h(0x3a1414)) else bx(hx + 6, hy + 8, 2, 1, Col.darken(skin, 0.35f))
            bx(hx + 1, hy + 4, 1, 2, Col.darken(skin, 0.2f))            // ear
        }
        if ("hidden" in acc) bx(hx, hy, 9, 10, h(0x0a0a0e))
        // hair / head wear
        when (look.style) {
            0 -> { bx(hx - 1, hy - 2, 10, 4, look.hair); bx(hx - 1, hy + 1, 3, 6, look.hair); bx(hx + 2, hy - 2, 5, 1, Col.lighten(look.hair, 0.3f)) }
            3 -> { bx(hx - 1, hy - 1, 6, 3, look.hair); bx(hx - 1, hy + 1, 2, 5, look.hair) }
            1 -> {
                val sc = if ("chador" in acc) coat else if ("roosari" in acc) (if (look.id == "nasrin") h(0x8a4a6a) else h(0x2a2a30)) else look.top
                bx(hx - 2, hy - 2, 12, 5, sc); bx(hx - 2, hy + 1, 3, 12, sc); bx(hx - 1, hy - 2, 7, 1, Col.lighten(sc, 0.25f))
                bx(hx + 6, hy + 2, 2, 1, sc)
                if (!front) bx(hx + 6, hy + 2, 1, 2, look.hair)
            }
        }
        if ("cap" in acc) { val cc = look.top; bx(hx - 1, hy - 3, 10, 4, Col.darken(cc, 0.2f)); bx(hx + 5, hy, 6, 1, h(0x101014)); bx(hx + 3, hy - 2, 2, 2, h(0xd8b440)) }
        if ("hat" in acc) { bx(hx - 3, hy - 1, 14, 2, h(0x0a0a0e)); bx(hx, hy - 6, 8, 6, h(0x0e0e12)) }
        if ("mustache" in acc && !front) bx(hx + 5, hy + 7, 3, 1, h(0x1a1410))
        if ("beard" in acc && !front) { bx(hx + 3, hy + 7, 5, 3, if (look.id == "bahram") h(0xd0d0cc) else h(0x2a241c)); bx(hx + 1, hy + 6, 2, 3, if (look.id == "bahram") h(0xd0d0cc) else h(0x2a241c)) }
        if ("glasses" in acc && !front) { bx(hx + 4, hy + 3, 4, 3, h(0x20202a)); bx(hx + 5, hy + 4, 2, 1, h(0xaac8d8)); bx(hx + 1, hy + 4, 3, 1, h(0x20202a)) }

        // ----- front arm + item -----
        val fhx = pose.handFx.toInt(); val fhy = pose.handFy.toInt()
        val sx = 1 + lean / 2
        val sy = shY + 1 - bob
        if (front) {
            limb(tx - 1, sy, tx - 2, sy + 12, 3, coat); limb(tx + tw, sy, tx + tw + 1, sy + 12, 3, coat)
        } else {
            limb(sx, sy, sx + fhx / 2, sy + 5 + fhy / 2, 3, coat)
            limb(sx + fhx / 2, sy + 5 + fhy / 2, sx + fhx, sy + fhy, 3, Col.lighten(coat, 0.05f))
            bx(sx + fhx, sy + fhy - 1, 3, 3, skin)
            if ("chador" in acc) bx(sx + fhx - 1, sy + fhy - 2, 3, 3, coat)
            when (pose.item) {
                1, 3 -> { bx(sx + fhx - 1, sy + fhy - 4, 6, 8, h(0xe0d8c0)); bx(sx + fhx - 1, sy + fhy - 4, 1, 8, h(0x6a3a2a)); if (pose.item == 3) bx(sx + fhx + 4, sy + fhy - 5, 1, 4, h(0x202030)) }
                2 -> { val lx = sx + fhx + 2; val ly = sy + fhy - 5; bx(lx - 2, ly + 3, 3, 1, h(0x3a2a1a)); pc.ellipse(if (f > 0) cx + lx + 3 else cx - lx - 3, feet + ly, 3, 3, Col.withA(0xBEE4F0, 190)); bx(lx + 1, ly - 1, 1, 1, h(0xffffff)) }
            }
            if (look.id == "arash" && pose.item == 0 && "notebook" in acc) bx(-5, hipY + 1 - bob, 3, 5, h(0x3a2a22))
            if (look.id == "bahram" && pose.item == 0) bx(sx + fhx + 1, sy + fhy - 12, 1, 22, h(0x4a3220))
        }
    }

    /** Large front-facing portrait used in dialogue; cached per character. */
    fun portrait(look: Look): PixelCanvas = portraits.getOrPut(look.id) { buildPortrait(look) }

    private fun buildPortrait(look: Look): PixelCanvas {
        val pc = PixelCanvas(40, 44)
        val skin = look.skin; val acc = look.acc
        val coat = look.coat ?: look.top
        pc.vgrad(0, 0, 40, 44, h(0x1c2030), h(0x0e1018))
        for (i in 0 until 6) pc.put(3 + i * 7, 3 + (i * 5) % 10, Col.withA(0xFFFFFF, 30))
        // shoulders
        pc.rect(3, 34, 34, 10, coat); pc.rect(3, 34, 34, 1, Col.lighten(coat, 0.25f)); pc.rect(1, 38, 38, 6, coat)
        pc.rect(1, 38, 3, 6, Col.darken(coat, 0.25f)); pc.rect(36, 38, 3, 6, Col.darken(coat, 0.25f))
        if (look.coat != null && look.top != coat && !look.female) { pc.rect(16, 34, 8, 10, look.top); if ("tie" in acc) pc.rect(19, 35, 2, 9, h(0x6a1e24)) }
        if ("scarf" in acc) { pc.rect(10, 32, 20, 5, h(0x8a3a30)); pc.rect(22, 36, 4, 8, h(0x8a3a30)) }
        if ("badge" in acc) pc.rect(28, 38, 3, 3, h(0xd8b440))
        if ("chador" in acc) { pc.rect(2, 22, 36, 22, coat); pc.rect(2, 22, 4, 22, Col.darken(coat, 0.3f)) }
        // neck + head
        pc.rect(16, 29, 8, 6, Col.darken(skin, 0.2f))
        pc.rect(11, 10, 18, 21, skin); pc.rect(11, 10, 18, 1, Col.lighten(skin, 0.15f)); pc.rect(11, 18, 2, 5, Col.darken(skin, 0.1f)); pc.rect(27, 12, 2, 18, Col.darken(skin, 0.12f))
        pc.rect(9, 18, 2, 5, skin); pc.rect(29, 18, 2, 5, skin)
        // face
        val eye = h(0x151010)
        pc.rect(14, 18, 4, 2, h(0xe8e0d8)); pc.rect(22, 18, 4, 2, h(0xe8e0d8)); pc.rect(15, 18, 2, 2, eye); pc.rect(23, 18, 2, 2, eye)
        pc.rect(14, 15, 5, 1, Col.darken(look.hair, 0.1f)); pc.rect(21, 15, 5, 1, Col.darken(look.hair, 0.1f))
        pc.rect(19, 20, 2, 5, Col.darken(skin, 0.15f)); pc.rect(18, 25, 4, 1, Col.darken(skin, 0.3f))
        pc.rect(16, 27, 8, 1, Col.darken(skin, if (look.female) 0.5f else 0.35f)); if (look.female) pc.rect(17, 27, 6, 1, h(0x9a3a44))
        // hair / coverings
        when (look.style) {
            0 -> { pc.rect(10, 7, 20, 6, look.hair); pc.rect(9, 9, 3, 10, look.hair); pc.rect(28, 9, 3, 9, look.hair); pc.rect(14, 7, 10, 1, Col.lighten(look.hair, 0.3f)) }
            3 -> { pc.rect(10, 8, 20, 3, look.hair); pc.rect(9, 10, 3, 9, look.hair); pc.rect(28, 10, 3, 8, look.hair) }
            1 -> {
                val sc = if ("chador" in acc) coat else if (look.id == "nasrin") h(0x8a4a6a) else if ("roosari" in acc) h(0x2a2a30) else look.top
                pc.rect(8, 5, 24, 8, sc); pc.rect(7, 8, 5, 26, sc); pc.rect(28, 8, 5, 26, sc); pc.rect(12, 5, 14, 1, Col.lighten(sc, 0.25f)); pc.rect(12, 13, 16, 2, sc)
                pc.rect(12, 11, 5, 2, look.hair)
            }
        }
        if ("cap" in acc) { pc.rect(8, 4, 24, 8, Col.darken(look.top, 0.15f)); pc.rect(8, 11, 24, 2, h(0x101014)); pc.rect(18, 6, 4, 4, h(0xd8b440)) }
        if ("hat" in acc) { pc.rect(5, 9, 30, 3, h(0x0a0a0e)); pc.rect(10, 1, 20, 9, h(0x0e0e12)) }
        if ("hidden" in acc) { pc.rect(11, 12, 18, 19, h(0x07070a)); pc.rect(16, 19, 3, 1, h(0xc8a040)); pc.rect(22, 19, 3, 1, h(0xc8a040)) }
        if ("mustache" in acc) { pc.rect(15, 24, 10, 2, h(0x1a1410)) }
        if ("beard" in acc) { val bc = if (look.id == "bahram") h(0xd0d0cc) else h(0x2a241c); pc.rect(12, 24, 16, 8, bc); pc.rect(16, 27, 8, 1, Col.darken(skin, 0.4f)) }
        if ("glasses" in acc) { pc.rect(13, 17, 6, 5, h(0x20202a)); pc.rect(21, 17, 6, 5, h(0x20202a)); pc.rect(14, 18, 4, 3, h(0x9ab8c8)); pc.rect(22, 18, 4, 3, h(0x9ab8c8)); pc.rect(19, 18, 2, 1, h(0x20202a)); pc.rect(15, 18, 2, 2, eye); pc.rect(23, 18, 2, 2, eye) }
        if ("hood" in acc) { pc.rect(8, 28, 24, 4, Col.darken(look.top, 0.2f)) }
        return pc
    }
}
