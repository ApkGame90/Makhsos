package com.lastwitness.scenes

import com.lastwitness.animation.Anim
import com.lastwitness.animation.Animator
import com.lastwitness.animation.Pose
import com.lastwitness.characters.CharacterRenderer
import com.lastwitness.characters.Look
import com.lastwitness.characters.Looks
import com.lastwitness.core.Col
import com.lastwitness.core.lerp
import com.lastwitness.game.GameState
import com.lastwitness.levels.Hotspot
import com.lastwitness.levels.LevelDef
import com.lastwitness.levels.Theme
import com.lastwitness.levels.Weather
import com.lastwitness.renderer.Atmosphere
import com.lastwitness.renderer.GY
import com.lastwitness.renderer.Light
import com.lastwitness.renderer.Lighting
import com.lastwitness.renderer.PixelCanvas
import com.lastwitness.renderer.Props
import com.lastwitness.renderer.SceneArt
import com.lastwitness.renderer.WORLD_H
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Runtime wrapper for a hotspot (interactable object or NPC). */
class HS(val d: Hotspot, val isExit: Boolean = false) {
    val look: Look? = d.npc?.let { Looks.get(it) }
    var face = d.facing
    var openAmt = 0f
    var opening = false
    var t = 0f
    val pose = Pose()
}

/**
 * Simulation + rendering of one level: player movement/animation, camera, parallax, lighting and weather.
 * UI-agnostic: [PlayScreen] drives it with input and performs interactions.
 */
class LevelScene(val def: LevelDef, val state: GameState, val quality: Int, val vw: Int, val demo: Boolean = false) {
    val art = SceneArt(def, vw)
    val pc = PixelCanvas(vw, WORLD_H)
    private val lighting = Lighting(vw, WORLD_H, quality)
    private val atmos = Atmosphere(vw, WORLD_H, quality, def.id * 977L + 3)
    val exitDef = Hotspot("__exit", def.exitX, "door", def.exitLabel, v = exitDoorVariant(), open = true)
    val spots: List<HS> = def.hotspots.map { HS(it) } + HS(exitDef, true)
    private val arash = Looks.get("arash")
    private val lights = ArrayList<Light>()
    private val pose = Pose()

    var px = def.spawnX.toFloat()
    var vx = 0f
    var face = 1
    var anim = Anim.IDLE
    var animT = 0f
    var walkPhase = 0f
    var busyT = 0f
    var busyAnim = Anim.IDLE
    var pending: (() -> Unit)? = null
    var camX = 0f
    var time = 0f
    var stepSide = 0
    var onStep: (Int) -> Unit = {}
    var speakerId: String? = null
    private var turnT = 0f
    private val rings = ArrayList<FloatArray>()
    var wind = 0.6f

    init {
        px = px.coerceIn(20f, def.width - 20f)
        camX = (px - vw / 2f).coerceIn(0f, max(0, def.width - vw).toFloat())
        buildLights()
    }

    private fun exitDoorVariant(): Int = when (def.theme) {
        Theme.POLICE, Theme.WAREHOUSE, Theme.ARCHIVE, Theme.INTERROGATION, Theme.OFFICE -> 1
        Theme.ALLEY, Theme.STREET, Theme.ABANDONED -> 2
        Theme.SHOP -> 3
        else -> 0
    }

    private fun ambientColor(): Int {
        val c = def.ambient ?: when (def.theme) {
            Theme.POLICE -> 0xC8D0D0; Theme.HOME -> 0x8A7C78; Theme.STREET -> 0x4C5A80; Theme.ALLEY -> 0x6A6478
            Theme.ABANDONED -> 0x56606A; Theme.WAREHOUSE -> 0x5C6068; Theme.ARCHIVE -> 0x9AA8A0
            Theme.INTERROGATION -> 0x56606A; Theme.SHOP -> 0xB4AA96; Theme.OFFICE -> 0x70728A; Theme.CELLAR -> 0x4A4142
        }
        return Col.shade(Col.hex(c), def.dark)
    }

    private fun buildLights() {
        val warm = Col.hex(0xFFD890); val cool = Col.hex(0xDDEBFF); val lamp = Col.hex(0xFFE2A0)
        fun addKind(kind: String, x: Int, v: Int) {
            when (kind) {
                "ceilamp" -> lights.add(Light(x.toFloat(), 26f, if (v == 1) 120f else 100f, if (v == 1) cool else warm, if (v == 1) 0.8f else 0.95f, if (v == 1) 0.06f else 0.03f, false, x))
                "lamp" -> lights.add(Light(x.toFloat(), 108f, 84f, warm, 0.9f, 0.04f, false, x))
                "streetlamp" -> { lights.add(Light(x + 8f, 78f, 120f, lamp, 1.05f, 0.04f, false, x)); lights.add(Light(x + 8f, 80f, 100f, lamp, 0.8f, 0f, true, x)) }
                "window" -> lights.add(Light(x.toFloat(), 82f, 110f, if (v == 2) Col.hex(0xFFC890) else Col.hex(0x9ABCF0), if (def.theme == Theme.OFFICE) 0.75f else 0.55f, 0f, true, x))
                "tv" -> lights.add(Light(x.toFloat(), 138f, 60f, Col.hex(0x7A9CFF), 0.55f, 0.25f, false, x))
                "booth" -> lights.add(Light(x.toFloat(), 110f, 64f, Col.hex(0xCFEFFF), 0.8f, 0.05f, false, x))
                "heater" -> lights.add(Light(x.toFloat(), 150f, 46f, Col.hex(0xFF9A40), 0.7f, 0.2f, false, x))
                "sign" -> lights.add(Light(x.toFloat(), 46f, 60f, Col.hex(0xFFE0A0), 0.4f, 0f, false, x))
                "tape" -> lights.add(Light(x.toFloat(), 150f, 26f, Col.hex(0xFF5040), 0.3f, 0.3f, false, x))
            }
        }
        for (p in def.props) addKind(p.kind, p.x, p.v)
        for (h in def.hotspots) if (h.npc == null) addKind(h.kind, h.x, h.v)
        for (l in def.lights) lights.add(Light(l.x.toFloat(), l.y.toFloat(), l.r.toFloat(), l.color, l.intensity, l.flicker, l.cone, l.x))
    }

    fun visible(s: HS): Boolean = s.isExit || state.has(s.d.showIf)
    fun isDone(s: HS): Boolean = state.has("hs:" + s.d.id)

    fun nearest(): HS? {
        var best: HS? = null; var bd = 9999f
        for (s in spots) {
            if (!visible(s)) continue
            val d = abs(s.d.x - px)
            val rad = if (s.isExit) 34f else s.d.radius.toFloat()
            if (d <= rad && d < bd) { bd = d; best = s }
        }
        return best
    }

    fun faceTo(x: Int) { val f = if (x >= px) 1 else -1; if (f != face) { face = f; turnT = 0.2f } }

    /** Starts a one-shot animation; [then] runs when it finishes. */
    fun play(a: Anim, then: (() -> Unit)?) {
        busyAnim = a; busyT = max(0.35f, Animator.duration(a)).coerceAtMost(1.0f); animT = 0f
        pending = then
        vx = 0f
    }

    val busy: Boolean get() = busyT > 0f

    fun discoverRing() { rings.add(floatArrayOf(px, GY - 20f, 0f)) }

    fun update(dt: Float, axis: Float, run: Boolean) {
        time += dt
        animT += dt
        var target = 0f
        if (!busy && !demo) target = axis * (if (run) 112f else 62f)
        vx += (target - vx) * min(1f, dt * 12f)
        if (abs(vx) < 2f && target == 0f) vx = 0f
        if (abs(vx) > 3f) {
            val nf = if (vx > 0) 1 else -1
            if (nf != face) { face = nf; turnT = 0.14f }
        }
        px = (px + vx * dt).coerceIn(18f, (def.width - 18).toFloat())
        if (turnT > 0f) turnT -= dt

        if (busy) {
            busyT -= dt
            anim = busyAnim
            if (busyT <= 0f) { busyT = 0f; val p = pending; pending = null; p?.invoke() }
        } else if (abs(vx) > 6f) {
            anim = if (abs(vx) > 85f) Anim.RUN else Anim.WALK
            val before = sin(walkPhase)
            walkPhase += abs(vx) * dt * (if (anim == Anim.RUN) 0.17f else 0.19f)
            val after = sin(walkPhase)
            if ((before < 0f && after >= 0f) || (before > 0f && after <= 0f)) { stepSide = 1 - stepSide; onStep(stepSide) }
        } else if (turnT > 0f) {
            anim = Anim.TURN
        } else {
            anim = if (speakerId == "arash") Anim.TALK else Anim.IDLE
            walkPhase = 0f
        }

        val tx = px - vw / 2f + face * 26f
        camX += (tx - camX) * min(1f, dt * 3.2f)
        camX = camX.coerceIn(0f, max(0, def.width - vw).toFloat())

        for (s in spots) {
            s.t += dt
            if (s.d.open || s.isExit) {
                val want = s.opening
                s.openAmt = if (want) min(1f, s.openAmt + dt * 2.5f) else max(0f, s.openAmt - dt * 2f)
            }
            if (s.look != null && visible(s)) {
                if (abs(s.d.x - px) < 110f) s.face = if (px > s.d.x) 1 else -1
            }
        }
        val rain = def.weather == Weather.RAIN || def.weather == Weather.HEAVY_RAIN
        atmos.update(dt, wind, rain, def.weather == Weather.HEAVY_RAIN)
        var i = 0
        while (i < rings.size) { rings[i][2] += dt; if (rings[i][2] > 1.1f) rings.removeAt(i) else i++ }
    }

    private fun drawShadow(cx: Int, w: Int) {
        var nearest = -9999f; var bd = 9999f
        for (l in lights) { val d = abs(l.x - cx); if (d < bd) { bd = d; nearest = l.x } }
        val off = if (bd < 200f) ((cx - nearest) * 0.07f).toInt().coerceIn(-8, 8) else 0
        pc.ellipse(cx - camX.toInt() + off, GY + 3, w + abs(off) / 2, 3, Col.withA(0x000000, 95))
    }

    fun render() {
        val cam = camX.toInt()
        pc.clear(0xFF000000.toInt())
        art.far?.let { pc.drawLayer(it, (camX * art.farFactor).toInt()) }
        art.mid?.let { pc.drawLayer(it, (camX * art.midFactor).toInt()) }
        pc.drawLayer(art.main, cam)

        val rain = def.weather == Weather.RAIN || def.weather == Weather.HEAVY_RAIN
        // dynamic back props
        for (p in def.props) if (!p.front && p.kind in art.dynamicKinds && p.x - cam in -90..vw + 90) Props.draw(pc, p.kind, p.x - cam, p.v, time)
        // hotspot objects
        for (s in spots) {
            if (!visible(s)) continue
            val x = s.d.x - cam + (if (s.look != null) 36 else 0)
            if (x < -90 || x > vw + 90) continue
            val open = if (s.d.open || s.isExit) s.openAmt else 0f
            Props.draw(pc, s.d.kind, x, s.d.v, time, open)
        }
        // shadows + characters
        for (s in spots) {
            val l = s.look ?: continue
            if (!visible(s)) continue
            val x = s.d.x - cam
            if (x < -40 || x > vw + 40) continue
            drawShadow(s.d.x, 8)
            val a = if (speakerId == s.d.npc) Anim.TALK else Anim.IDLE
            Animator.compute(a, time + s.d.x * 0.01f, 0f, s.pose)
            CharacterRenderer.draw(pc, l, x, GY, s.face, s.pose)
        }
        drawShadow(px.toInt(), 8)
        Animator.compute(anim, if (anim == Anim.TURN) max(0f, 0.14f - turnT) else animT, walkPhase, pose)
        if (anim == Anim.TURN) pose.turn = sin(((0.14f - turnT) / 0.14f).coerceIn(0f, 1f) * 3.14159f)
        CharacterRenderer.draw(pc, arash, px.toInt() - cam, GY, face, pose)
        for (p in def.props) if (p.front && p.x - cam in -90..vw + 90) Props.draw(pc, p.kind, p.x - cam, p.v, time)

        // lighting
        val ambient = ambientColor()
        val pl = Light(px, 120f, 58f, Col.hex(0xFFE8C0), if (def.dark < 0.95f) 0.5f else 0.22f, 0f, false, 1)
        lights.add(pl)
        lighting.apply(pc, ambient, lights, cam, time, 1f)
        lights.removeAt(lights.size - 1)

        // wet-road reflections
        if (quality >= 2 && art.outdoor && (rain || def.theme == Theme.STREET)) reflect(if (def.theme == Theme.STREET) 187 else 176)

        // atmosphere
        if (rain) atmos.drawRain(pc, def.weather == Weather.HEAVY_RAIN)
        if (def.weather == Weather.FOG) atmos.drawFog(pc, time, Col.hex(0x9AA8BC), 1f)
        else if (quality >= 2 && art.outdoor) atmos.drawFog(pc, time, Col.hex(0x707C94), 0.35f)
        if (def.weather == Weather.DUST || (!art.outdoor && quality >= 1)) atmos.drawDust(pc, time, if (quality == 2) 60 else if (quality == 1) 30 else 10)

        // discovery rings
        for (r in rings) {
            val t = r[2]; val rad = (t * 46f).toInt() + 3
            val a = ((1f - t / 1.1f) * 200f).toInt()
            for (k in 0 until 40) {
                val ang = k * 0.157f
                pc.put((r[0] - cam + kotlin.math.cos(ang) * rad).toInt(), (r[1] + kotlin.math.sin(ang) * rad * 0.6f).toInt(), Col.withA(0xFFE8A0, a))
            }
        }
    }

    /** Interactable hint glints are drawn after lighting so they stay visible in dark scenes. */
    fun drawGlints(showHints: Boolean) {
        if (!showHints) return
        val cam = camX.toInt()
        for (s in spots) {
            if (!visible(s) || s.isExit || isDone(s)) continue
            if (s.look != null && s.d.dialogue == null && s.d.interrogation == null) continue
            val x = s.d.x - cam
            if (x < -10 || x > vw + 10) continue
            val pulse = 0.5f + 0.5f * sin(time * 3f + s.d.x)
            val a = (70 + 150 * pulse).toInt()
            val y = GY - (if (s.look != null) 52 else 38) - (pulse * 2).toInt()
            pc.put(x, y, Col.withA(0xFFE8A0, a)); pc.put(x - 1, y, Col.withA(0xFFE8A0, a / 2)); pc.put(x + 1, y, Col.withA(0xFFE8A0, a / 2))
            pc.put(x, y - 1, Col.withA(0xFFE8A0, a / 2)); pc.put(x, y + 1, Col.withA(0xFFE8A0, a / 2))
        }
    }

    private fun reflect(y0: Int) {
        val p = pc.px; val w = pc.w
        val maxD = min(WORLD_H - 1 - y0, 28)
        for (d in 1..maxD) {
            val y = y0 + d; val sy = y0 - d * 2
            if (sy < 0) break
            val wob = (sin(d * 0.9f + time * 2f) * 2f).toInt()
            val a = 70 - d * 2
            if (a <= 6) break
            for (x in 0 until w) {
                val sx = x + wob
                if (sx < 0 || sx >= w) continue
                val s = p[sy * w + sx]
                val l = ((s shr 16) and 255) + ((s shr 8) and 255) + (s and 255)
                if (l < 300) continue
                p[y * w + x] = PixelCanvas.blend(p[y * w + x], s or (0xFF shl 24), a)
            }
        }
    }

    /** Screen X (0..vw) of a world position. */
    fun screenX(wx: Float): Float = wx - camX
}
