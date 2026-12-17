package com.lastwitness.ui

import com.lastwitness.core.Align
import com.lastwitness.core.Col
import com.lastwitness.core.Gfx
import com.lastwitness.engine.Engine
import kotlin.math.hypot
import kotlin.math.min

/**
 * On-screen controls: virtual joystick, interact, run, notebook, evidence and pause buttons.
 * Size, opacity, handedness and joystick mode come from [com.lastwitness.save.Settings].
 */
class TouchControls(private val eng: Engine) {
    var axis = 0f
    var runHeld = false
    var onInteract: () -> Unit = {}
    var onPause: () -> Unit = {}
    var onNotebook: () -> Unit = {}
    var onEvidence: () -> Unit = {}
    var onObjectives: () -> Unit = {}

    private var joyId = -1; private var jbx = 0f; private var jby = 0f; private var jx = 0f; private var jy = 0f
    private var runId = -1; private var intId = -1; private var topId = -1; private var topKind = -1
    private val s: Float get() = eng.settings.controlScale
    private val left: Boolean get() = eng.settings.leftHanded
    private val w: Float get() = eng.uw
    private val h: Float get() = eng.uh

    private fun joyFixedX() = if (left) w - 125f * s else 125f * s
    private fun joyFixedY() = h - 115f * s
    private fun intX() = if (left) 100f * s else w - 100f * s
    private fun intY() = h - 105f * s
    private fun runX() = intX()
    private fun runY() = intY() - 96f * s
    private fun topX(i: Int) = if (left) w - (36f + i * 58f) else 36f + i * 58f
    private val topY = 36f
    private val joyR: Float get() = 62f * s

    fun reset() { axis = 0f; runHeld = false; joyId = -1; runId = -1; intId = -1; topId = -1 }

    private fun inCircle(x: Float, y: Float, cx: Float, cy: Float, r: Float) = hypot(x - cx, y - cy) <= r * 1.2f

    fun down(id: Int, x: Float, y: Float): Boolean {
        if (inCircle(x, y, intX(), intY(), 52f * s)) { intId = id; onInteract(); return true }
        if (inCircle(x, y, runX(), runY(), 34f * s)) { runId = id; runHeld = true; return true }
        for (i in 0..2) if (inCircle(x, y, topX(i), topY, 26f)) { topId = id; topKind = i; return true }
        val inZone = if (left) x > w * 0.5f else x < w * 0.5f
        if (joyId < 0 && inZone && y > h * 0.22f) {
            joyId = id
            if (eng.settings.floatingJoystick) { jbx = x; jby = y } else { jbx = joyFixedX(); jby = joyFixedY() }
            jx = x; jy = y; calc()
            return true
        }
        return false
    }

    fun move(id: Int, x: Float, y: Float) { if (id == joyId) { jx = x; jy = y; calc() } }

    fun up(id: Int, x: Float, y: Float): Boolean {
        var used = false
        if (id == joyId) { joyId = -1; axis = 0f; used = true }
        if (id == runId) { runId = -1; runHeld = false; used = true }
        if (id == intId) { intId = -1; used = true }
        if (id == topId) {
            if (inCircle(x, y, topX(topKind), topY, 26f)) when (topKind) { 0 -> onPause(); 1 -> onNotebook(); 2 -> onEvidence() }
            topId = -1; used = true
        }
        return used
    }

    private fun calc() {
        val dx = jx - jbx
        val a = (dx / joyR).coerceIn(-1f, 1f)
        axis = if (kotlin.math.abs(a) < 0.18f) 0f else a
        if (kotlin.math.abs(axis) > 0.85f) runHeld = runHeld || false
    }

    fun draw(g: Gfx, label: String?, ready: Boolean, time: Float) {
        val op = eng.settings.joyOpacity
        // joystick
        val bx = if (joyId >= 0) jbx else joyFixedX()
        val by = if (joyId >= 0) jby else joyFixedY()
        if (joyId >= 0 || !eng.settings.floatingJoystick) {
            g.circle(bx, by, joyR, Col.withAf(0x0B0E14, 0.45f * op))
            g.strokeRoundRect(bx - joyR, by - joyR, joyR * 2, joyR * 2, joyR, 2f, Col.withAf(0xD9A441, 0.7f * op))
            val dx = (jx - jbx).coerceIn(-joyR, joyR)
            val kx = if (joyId >= 0) bx + dx else bx
            g.circle(kx, by, 26f * s, Col.withAf(0xE8E2D0, 0.55f * op))
            g.circle(kx, by, 18f * s, Col.withAf(0xD9A441, 0.6f * op))
        }
        // run
        val rr = 34f * s
        val rc = if (runHeld) 0xD9A441 else 0x1B2230
        g.circle(runX(), runY(), rr, Col.withAf(rc, 0.7f * (0.4f + op * 0.6f)))
        g.strokeRoundRect(runX() - rr, runY() - rr, rr * 2, rr * 2, rr, 2f, Col.withAf(0xD9A441, 0.9f))
        for (k in 0..1) { val ox = runX() - 8f * s + k * 11f * s; g.line(ox, runY() - 10f * s, ox + 9f * s, runY(), 3f, UiCol.TEXT); g.line(ox + 9f * s, runY(), ox, runY() + 10f * s, 3f, UiCol.TEXT) }
        // interact
        val ir = 52f * s
        val pulse = if (ready) 0.5f + 0.5f * kotlin.math.sin(time * 5f) else 0f
        if (ready) g.glow(intX(), intY(), ir * 1.7f, Col.withAf(0xD9A441, 0.35f + 0.25f * pulse))
        g.circle(intX(), intY(), ir, Col.withAf(if (ready) 0x3A2E10 else 0x1B2230, 0.88f))
        g.strokeRoundRect(intX() - ir, intY() - ir, ir * 2, ir * 2, ir, 3f, Col.withAf(if (ready) 0xD9A441 else 0x5A6070, 1f))
        g.text(label ?: "بررسی", intX(), intY() + 6f * s, 19f * min(1.2f, s), if (ready) UiCol.GOLD else UiCol.DIM, Align.CENTER, true)
        // top row
        for (i in 0..2) {
            val cx = topX(i)
            g.circle(cx, topY, 26f, Col.withAf(0x0B0E14, 0.7f))
            g.strokeRoundRect(cx - 26f, topY - 26f, 52f, 52f, 26f, 2f, Col.withAf(0xD9A441, 0.8f))
            when (i) {
                0 -> { g.rect(cx - 8f, topY - 9f, 5f, 18f, UiCol.TEXT); g.rect(cx + 3f, topY - 9f, 5f, 18f, UiCol.TEXT) }
                1 -> { g.rect(cx - 10f, topY - 10f, 20f, 20f, Col.hex(0x6A3A2A)); g.rect(cx - 8f, topY - 8f, 16f, 16f, UiCol.PAPER); for (k in 0..2) g.rect(cx - 5f, topY - 5f + k * 5f, 10f, 1.5f, Col.hex(0x6A6E74)) }
                2 -> { g.circle(cx - 2f, topY - 2f, 8f, Col.withA(0xD9A441, 255)); g.circle(cx - 2f, topY - 2f, 5.5f, Col.hex(0x1B2230)); g.line(cx + 4f, topY + 4f, cx + 10f, topY + 10f, 3.5f, UiCol.GOLD) }
            }
        }
    }
}
