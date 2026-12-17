package com.lastwitness.ui

import com.lastwitness.core.Align
import com.lastwitness.core.Col
import com.lastwitness.core.Gfx
import com.lastwitness.core.wrapText
import kotlin.math.max
import kotlin.math.min

/** Colour palette of the noir user interface. */
object UiCol {
    val BG = Col.hex(0x0A0C11)
    val PANEL = Col.withA(0x121823, 238)
    val PANEL2 = Col.withA(0x1B2230, 240)
    val EDGE = Col.hex(0x3A4254)
    val GOLD = Col.hex(0xD9A441)
    val GOLD_D = Col.hex(0x8A6A28)
    val TEXT = Col.hex(0xE8E2D0)
    val DIM = Col.hex(0x8C92A0)
    val RED = Col.hex(0xC0504A)
    val GREEN = Col.hex(0x5FA86A)
    val BLUE = Col.hex(0x6A9AD8)
    val PAPER = Col.hex(0xE6DCC0)
}

class Btn(var x: Float, var y: Float, var w: Float, var h: Float, var label: String, var enabled: Boolean = true,
          var accent: Int = UiCol.GOLD, var size: Float = 18f, val onTap: () -> Unit)

/** Routes pointer events to buttons. A tap = press and release over the same button. */
class BtnGroup {
    val list = ArrayList<Btn>()
    private var pressed: Btn? = null
    private var pid = -1

    fun clear() { list.clear(); pressed = null }
    fun add(b: Btn): Btn { list.add(b); return b }

    private fun hit(x: Float, y: Float): Btn? = list.lastOrNull { it.enabled && x >= it.x && x <= it.x + it.w && y >= it.y && y <= it.y + it.h }

    fun down(id: Int, x: Float, y: Float): Boolean {
        val b = hit(x, y) ?: return false
        pressed = b; pid = id
        return true
    }

    fun up(id: Int, x: Float, y: Float): Boolean {
        if (id != pid) return false
        val b = pressed; pressed = null; pid = -1
        if (b != null && b.enabled && x >= b.x && x <= b.x + b.w && y >= b.y && y <= b.y + b.h) { b.onTap(); return true }
        return b != null
    }

    fun draw(g: Gfx) { for (b in list) Ui.button(g, b, b === pressed) }
}

object Ui {
    fun panel(g: Gfx, x: Float, y: Float, w: Float, h: Float, fill: Int = UiCol.PANEL, edge: Int = UiCol.EDGE) {
        g.roundRect(x + 2, y + 4, w, h, 10f, Col.withA(0x000000, 90))
        g.roundRect(x, y, w, h, 10f, fill)
        g.strokeRoundRect(x, y, w, h, 10f, 1.5f, edge)
    }

    fun button(g: Gfx, b: Btn, pressed: Boolean) {
        val a = if (b.enabled) 1f else 0.4f
        val fill = if (pressed) Col.mix(UiCol.PANEL2, b.accent, 0.35f) else UiCol.PANEL2
        g.roundRect(b.x + 1, b.y + 3, b.w, b.h, 9f, Col.withA(0x000000, 100))
        g.roundRect(b.x, b.y + (if (pressed) 2f else 0f), b.w, b.h, 9f, Col.withAf(fill, a))
        g.strokeRoundRect(b.x, b.y + (if (pressed) 2f else 0f), b.w, b.h, 9f, 1.6f, Col.withAf(b.accent, a))
        g.rect(b.x + 10, b.y + (if (pressed) 2f else 0f) + 1.5f, b.w - 20, 1f, Col.withAf(Col.lighten(b.accent, 0.5f), 0.35f * a))
        g.text(b.label, b.x + b.w / 2, b.y + b.h / 2 + b.size * 0.34f + (if (pressed) 2f else 0f), b.size, Col.withAf(UiCol.TEXT, a), Align.CENTER, true)
    }

    /** Right-aligned wrapped Persian paragraph; returns the height used. */
    fun paragraph(g: Gfx, text: String, rightX: Float, top: Float, maxW: Float, size: Float, color: Int, lineH: Float = size * 1.55f, bold: Boolean = false): Float {
        val lines = wrapText(g, text, size, maxW, bold)
        var y = top + size
        for (l in lines) { g.text(l, rightX, y, size, color, Align.RIGHT, bold); y += lineH }
        return lines.size * lineH
    }

    fun paragraphCentered(g: Gfx, text: String, cx: Float, top: Float, maxW: Float, size: Float, color: Int, lineH: Float = size * 1.6f): Float {
        val lines = wrapText(g, text, size, maxW)
        var y = top + size
        for (l in lines) { g.text(l, cx, y, size, color, Align.CENTER); y += lineH }
        return lines.size * lineH
    }

    fun bar(g: Gfx, x: Float, y: Float, w: Float, h: Float, frac: Float, color: Int) {
        g.roundRect(x, y, w, h, h / 2, Col.withA(0x000000, 160))
        if (frac > 0.01f) g.roundRect(x, y, max(h, w * min(1f, frac)), h, h / 2, color)
        g.strokeRoundRect(x, y, w, h, h / 2, 1f, UiCol.EDGE)
    }

    fun title(g: Gfx, s: String, x: Float, y: Float, size: Float, align: Int = Align.CENTER) {
        g.text(s, x + 2, y + 3, size, Col.withA(0x000000, 160), align, true)
        g.text(s, x, y, size, UiCol.GOLD, align, true)
    }

    fun toFa(n: Int): String = com.lastwitness.core.fa(n)
}

/** Vector icons for evidence cards (drawn with Gfx primitives, no image files). */
object EvIcon {
    fun draw(g: Gfx, kind: String, cx: Float, cy: Float, s: Float) {
        val k = s / 40f
        fun r(dx: Float, dy: Float, w: Float, h: Float, c: Int) = g.rect(cx + dx * k, cy + dy * k, w * k, h * k, c)
        val paper = UiCol.PAPER; val dark = Col.hex(0x23262c)
        when (kind) {
            "photo" -> { r(-17f, -14f, 34f, 28f, Col.hex(0xe8e4d8)); r(-14f, -11f, 28f, 20f, Col.hex(0x5a6068)); r(-9f, -2f, 6f, 11f, Col.hex(0x2a2e34)); r(-1f, -6f, 6f, 15f, Col.hex(0x2a2e34)); r(7f, -3f, 5f, 12f, Col.hex(0x2a2e34)); r(-15f, 10f, 30f, 2f, Col.hex(0xb8b4a8)) }
            "key" -> { g.circle(cx - 8 * k, cy, 9 * k, Col.hex(0xc89a3a)); g.circle(cx - 8 * k, cy, 4 * k, dark); r(-1f, -3f, 24f, 6f, Col.hex(0xc89a3a)); r(16f, 3f, 4f, 8f, Col.hex(0xc89a3a)); r(9f, 3f, 4f, 6f, Col.hex(0xc89a3a)) }
            "phone" -> { r(-16f, -10f, 32f, 22f, Col.hex(0x2a2c30)); r(-13f, -7f, 26f, 8f, Col.hex(0x6a8a6a)); for (i in 0..2) for (j in 0..1) r(-11f + i * 8f, 4f + j * 4f, 5f, 3f, Col.hex(0x9a9ea6)); r(-18f, -14f, 36f, 5f, Col.hex(0x1c1e22)) }
            "tape" -> { r(-17f, -11f, 34f, 22f, Col.hex(0x2a2c30)); r(-13f, -7f, 26f, 11f, Col.hex(0xd0c8a8)); g.circle(cx - 6 * k, cy - 1 * k, 4 * k, dark); g.circle(cx + 6 * k, cy - 1 * k, 4 * k, dark); r(-9f, 6f, 18f, 4f, Col.hex(0x6a6e74)) }
            "cup" -> { r(-10f, -6f, 20f, 16f, Col.hex(0xe0dccf)); r(-8f, -4f, 16f, 3f, Col.hex(0x8a4a22)); g.strokeRoundRect(cx + 8 * k, cy - 2 * k, 10 * k, 9 * k, 4 * k, 2f * k, Col.hex(0xe0dccf)); r(-14f, 10f, 28f, 3f, Col.hex(0xb8b4a8)) }
            "receipt" -> { r(-10f, -16f, 20f, 32f, Col.hex(0xf0ece0)); for (i in 0..6) r(-7f, -12f + i * 4f, if (i % 3 == 0) 8f else 14f, 1.5f, Col.hex(0x6a6e74)); r(-7f, 12f, 14f, 2f, UiCol.RED) }
            "card" -> { r(-17f, -11f, 34f, 22f, Col.hex(0xd8d0a8)); r(-17f, -11f, 34f, 6f, Col.hex(0x2a6a4a)); r(-13f, -1f, 18f, 2f, Col.hex(0x4a4e54)); r(-13f, 4f, 24f, 2f, Col.hex(0x4a4e54)) }
            "lighter" -> { r(-8f, -4f, 16f, 18f, Col.hex(0xb8bcc4)); r(-8f, -4f, 3f, 18f, Col.hex(0xe0e4ea)); r(-8f, -10f, 16f, 6f, Col.hex(0x8a8e96)); g.circle(cx, cy - 15 * k, 3 * k, Col.hex(0xe8a030)) }
            "footprint" -> { r(-9f, -14f, 18f, 24f, Col.hex(0x3a3228)); for (i in 0..3) r(-7f, -10f + i * 5f, 14f, 1.5f, Col.hex(0x5a5040)); r(-9f, 12f, 18f, 4f, Col.hex(0x3a3228)) }
            "tire" -> { g.circle(cx, cy, 16 * k, Col.hex(0x1c1e22)); g.circle(cx, cy, 9 * k, Col.hex(0x5a5e66)); g.circle(cx, cy, 3 * k, dark); for (i in 0..7) { val a = i * 0.785f; g.line(cx + kotlin.math.cos(a) * 12 * k, cy + kotlin.math.sin(a) * 12 * k, cx + kotlin.math.cos(a) * 16 * k, cy + kotlin.math.sin(a) * 16 * k, 2f * k, Col.hex(0x6a6e74)) } }
            "envelope" -> { r(-17f, -11f, 34f, 22f, Col.hex(0xd8cca0)); g.line(cx - 17 * k, cy - 11 * k, cx, cy + 3 * k, 1.5f * k, Col.hex(0x8a7a4a)); g.line(cx + 17 * k, cy - 11 * k, cx, cy + 3 * k, 1.5f * k, Col.hex(0x8a7a4a)); g.circle(cx, cy + 3 * k, 3 * k, UiCol.RED) }
            "badge" -> { g.circle(cx, cy, 15 * k, Col.hex(0xb89a3a)); g.circle(cx, cy, 11 * k, Col.hex(0x6a5a24)); r(-4f, -7f, 8f, 14f, Col.hex(0xd8c070)); r(-7f, -3f, 14f, 6f, Col.hex(0xd8c070)) }
            "ledger" -> { r(-15f, -15f, 30f, 30f, Col.hex(0x5a2e26)); r(-12f, -12f, 24f, 24f, paper); for (i in 0..4) r(-9f, -8f + i * 5f, 18f, 1.5f, Col.hex(0x6a6e74)); r(-15f, -15f, 4f, 30f, Col.hex(0x3a1c16)) }
            "cig" -> { r(-16f, -3f, 24f, 6f, Col.hex(0xe0dccf)); r(8f, -3f, 8f, 6f, Col.hex(0xc89a3a)); r(-16f, -3f, 4f, 6f, Col.hex(0x4a4a4a)); g.circle(cx + 18 * k, cy - 8 * k, 2 * k, Col.withA(0xAAAAAA, 120)) }
            "deed" -> { r(-14f, -16f, 28f, 32f, paper); r(-14f, -16f, 28f, 5f, Col.hex(0x8a2a2a)); for (i in 0..4) r(-10f, -7f + i * 4f, 20f, 1.5f, Col.hex(0x6a6e74)); g.circle(cx + 7 * k, cy + 11 * k, 4 * k, Col.hex(0xb83a3a)) }
            else -> { r(-12f, -16f, 24f, 32f, paper); r(-12f, -16f, 24f, 3f, Col.hex(0xb0a482)); for (i in 0..5) r(-8f, -9f + i * 4.5f, if (i == 5) 10f else 16f, 1.5f, Col.hex(0x6a6e74)); r(5f, 7f, 5f, 5f, Col.withA(0xB83A3A, 190)) }
        }
    }
}

/** Vertical drag-scroll helper for lists. */
class Scroller {
    var offset = 0f
    var content = 0f
    var view = 0f
    private var lastY = 0f
    var dragging = false
    var moved = 0f
    fun begin(y: Float) { lastY = y; dragging = true; moved = 0f }
    fun drag(y: Float) { if (!dragging) return; val d = y - lastY; lastY = y; moved += kotlin.math.abs(d); offset -= d; clampOffset() }
    fun end() { dragging = false }
    fun clampOffset() { offset = offset.coerceIn(0f, max(0f, content - view)) }
    val isDrag: Boolean get() = moved > 8f
}
