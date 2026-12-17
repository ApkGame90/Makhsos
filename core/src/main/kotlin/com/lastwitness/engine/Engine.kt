package com.lastwitness.engine

import com.lastwitness.audio.AudioDirector
import com.lastwitness.core.Col
import com.lastwitness.core.Gfx
import com.lastwitness.core.PlatformServices
import com.lastwitness.core.ScaledGfx
import com.lastwitness.core.faStr
import com.lastwitness.evidence.EvidenceDb
import com.lastwitness.game.GameState
import com.lastwitness.levels.Campaign
import com.lastwitness.save.SaveManager
import com.lastwitness.scenes.PlayScreen
import com.lastwitness.ui.CardScreen
import com.lastwitness.ui.TitleScreen
import com.lastwitness.ui.UiCol

/** One full-screen (or overlay) UI/game state. Coordinates are in the 540-unit-high design space. */
abstract class Screen {
    lateinit var eng: Engine
    open val opaque: Boolean = true
    open fun onEnter() {}
    open fun update(dt: Float) {}
    open fun backgroundUpdate(dt: Float) {}
    abstract fun render(g: Gfx)
    open fun down(id: Int, x: Float, y: Float) {}
    open fun move(id: Int, x: Float, y: Float) {}
    open fun up(id: Int, x: Float, y: Float) {}
    open fun key(code: String, down: Boolean) {}
    /** Return true when the back action was consumed. */
    open fun onBack(): Boolean = false
}

class Toast(val text: String, val kind: Int, var age: Float = 0f)

/** Central game object: screen stack, progress, settings, audio, save and cinematic transitions. */
class Engine(val platform: PlatformServices) {
    val saves = SaveManager(platform.storage)
    val settings = saves.loadSettings()
    var state = GameState()
    val audio = AudioDirector(platform.audio, settings)
    val stack = ArrayList<Screen>()
    val toasts = ArrayList<Toast>()
    var pw = 1280f; var ph = 720f; var u = 1f
    val uw: Float get() = pw / u
    val uh: Float get() = ph / u
    var time = 0f
    var fadeA = 0f
    private var fadePhase = 0
    private var pending: (() -> Unit)? = null
    var flashA = 0f; var flashC = 0xFFFFFFFF.toInt()
    var shakeT = 0f
    /** Look id of whoever is currently speaking (used to animate talking characters). */
    var speaker: String? = null
    var onDiscover: (() -> Unit)? = null
    private var saveClock = 0f

    fun init() {
        audio.init()
        push(TitleScreen())
        audio.music("menu"); audio.ambience(listOf("rainloop"))
    }

    fun resize(w: Float, h: Float) { pw = w; ph = h; u = h / 540f }

    // ------------------------------------------------------------- screen stack
    fun push(s: Screen) { s.eng = this; stack.add(s); s.onEnter() }
    fun pop() { if (stack.size > 1) stack.removeAt(stack.size - 1) }
    fun replaceAll(s: Screen) { stack.clear(); push(s) }
    val top: Screen get() = stack.last()

    fun back() { if (fadePhase != 0) return; if (!top.onBack()) pop() }

    fun transition(action: () -> Unit) {
        if (fadePhase != 0) return
        pending = action; fadePhase = 1
    }

    // ------------------------------------------------------------- frame loop
    fun update(dt0: Float) {
        val dt = dt0.coerceIn(0f, 0.05f)
        time += dt
        if (fadePhase == 1) {
            fadeA += dt * 3.4f
            if (fadeA >= 1f) { fadeA = 1f; pending?.invoke(); pending = null; fadePhase = 2 }
        } else if (fadePhase == 2) {
            fadeA -= dt * 2.4f
            if (fadeA <= 0f) { fadeA = 0f; fadePhase = 0 }
        }
        if (flashA > 0f) flashA = (flashA - dt * 1.8f).coerceAtLeast(0f)
        if (shakeT > 0f) shakeT = (shakeT - dt).coerceAtLeast(0f)
        var i = 0
        while (i < toasts.size) { toasts[i].age += dt; if (toasts[i].age > 3.6f) toasts.removeAt(i) else i++ }
        if (stack.isEmpty()) return
        for (k in 0 until stack.size - 1) stack[k].backgroundUpdate(dt)
        stack[stack.size - 1].update(dt)
        if (top is PlayScreen) { saveClock += dt; if (saveClock >= 1f) { saveClock -= 1f; state.playSeconds += 1 } }
    }

    fun render(g0: Gfx) {
        val g = ScaledGfx(g0, u)
        var start = stack.size - 1
        while (start > 0 && !stack[start].opaque) start--
        if (start < 0) return
        for (i in start until stack.size) stack[i].render(g)
        renderToasts(g)
        if (flashA > 0f) g.rect(0f, 0f, g.width, g.height, Col.withAf(flashC, flashA * 0.7f))
        if (fadeA > 0f) {
            g.rect(0f, 0f, g.width, g.height, Col.withAf(0x000000, fadeA))
            val bar = fadeA * 46f
            g.rect(0f, 0f, g.width, bar, 0xFF000000.toInt()); g.rect(0f, g.height - bar, g.width, bar, 0xFF000000.toInt())
        }
    }

    private fun renderToasts(g: Gfx) {
        var y = 14f
        for (t in toasts.takeLast(3)) {
            val a = if (t.age < 0.3f) t.age / 0.3f else if (t.age > 3.0f) (3.6f - t.age) / 0.6f else 1f
            val c = when (t.kind) { 0 -> UiCol.GOLD; 1 -> UiCol.GREEN; 2 -> UiCol.BLUE; else -> UiCol.DIM }
            val w = g.measure(t.text, 17f, true) + 44f
            val x = g.width / 2 - w / 2
            val oy = y - (1f - a) * 16f
            g.roundRect(x, oy, w, 34f, 9f, Col.withAf(0x0B0E14, 0.92f * a))
            g.strokeRoundRect(x, oy, w, 34f, 9f, 1.6f, Col.withAf(c, a))
            g.circle(x + 16f, oy + 17f, 4f, Col.withAf(c, a))
            g.text(t.text, g.width / 2, oy + 23f, 17f, Col.withAf(UiCol.TEXT, a), 1, true)
            y += 40f
        }
    }

    // ------------------------------------------------------------- input
    fun pointerDown(id: Int, x: Float, y: Float) { if (fadePhase == 1 || stack.isEmpty()) return; top.down(id, x / u, y / u) }
    fun pointerMove(id: Int, x: Float, y: Float) { if (stack.isEmpty()) return; top.move(id, x / u, y / u) }
    fun pointerUp(id: Int, x: Float, y: Float) { if (stack.isEmpty()) return; top.up(id, x / u, y / u) }
    fun key(code: String, down: Boolean) { if (fadePhase == 1 || stack.isEmpty()) return; top.key(code, down) }

    // ------------------------------------------------------------- progress helpers
    fun toast(text: String, kind: Int = 3) { toasts.add(Toast(text, kind)) }

    fun setFlag(f: String) { if (state.flag(f)) checkMeta() }

    fun giveEvidence(id: String): Boolean {
        if (!state.addEvidence(id)) return false
        val e = EvidenceDb.get(id)
        toast("مدرک جدید: " + (e?.title ?: id), 0)
        state.note("مدرک: " + (e?.title ?: id))
        audio.sfx("discover")
        flashC = 0xFFFFE8A0.toInt(); flashA = 0.45f
        onDiscover?.invoke()
        checkMeta()
        autosave()
        return true
    }

    /** Announces newly unlocked people and theories. */
    fun checkMeta() {
        for (p in EvidenceDb.people) if (state.has(p.flag) && state.flag("pp:" + p.id)) { toast("شخص جدید در دفترچه: " + p.name, 2); state.note("فرد: " + p.name + " — " + p.role) }
        for (t in EvidenceDb.theories) if (state.has(t.flag) && state.flag("th:" + t.id)) { toast("نظریهٔ جدید ثبت شد", 2); state.note("نظریه: " + t.text) }
    }

    fun linkEvidence(a: String, b: String): String {
        val l = EvidenceDb.linkFor(a, b) ?: return "ارتباط مشخصی میان این دو مدرک دیده نمی‌شود. شاید هنوز مدرک دیگری لازم باشد."
        val isNew = state.flag(l.flag)
        state.flag("lk:" + l.flag)
        if (isNew) {
            toast("ارتباط جدید کشف شد", 2); audio.sfx("discover"); flashC = 0xFFB8D8FF.toInt(); flashA = 0.35f
            state.note("ارتباط: " + l.insight)
            checkMeta(); autosave()
        }
        return l.insight
    }

    fun autosave() { saves.saveGame(state, "auto") }
    fun manualSave() { saves.saveGame(state, "manual"); toast("بازی ذخیره شد", 1) }
    fun applySettings() { saves.saveSettings(settings); audio.refresh() }

    // ------------------------------------------------------------- game flow
    fun newGame() {
        state = GameState()
        startLevel(1)
    }

    fun continueGame() {
        val s = saves.latest() ?: return
        state = s
        startLevel(s.currentLevel, s.playerX)
    }

    fun startLevel(n: Int, x: Int = -1) {
        val def = Campaign.level(n)
        state.currentLevel = n
        val first = !state.has("intro:$n")
        transition {
            val play = PlayScreen(def, x)
            stack.clear()
            push(play)
            audio.music(def.music)
            val amb = ArrayList<String>()
            when (def.ambience) { "street" -> amb.add("streetloop"); "office" -> amb.add("officeloop"); "room" -> amb.add("roomloop"); "rain" -> amb.add("streetloop") }
            if (def.weather == com.lastwitness.levels.Weather.RAIN || def.weather == com.lastwitness.levels.Weather.HEAVY_RAIN) amb.add("rainloop")
            if (def.weather == com.lastwitness.levels.Weather.FOG || def.theme == com.lastwitness.levels.Theme.ALLEY) amb.add("windloop")
            audio.ambience(amb)
            val card = CardScreen(
                title = faStr("مرحله " + n + " — " + def.title), sub = def.place + "  •  " + def.time,
                lines = if (first) def.intro else emptyList(), auto = !first
            ) { pop(); state.flag("intro:$n"); autosave() }
            push(card)
        }
    }

    fun toTitle() {
        transition { stack.clear(); push(TitleScreen()); audio.music("menu"); audio.ambience(listOf("rainloop")) }
    }

    fun quit() { autosave(); platform.exit() }
}
