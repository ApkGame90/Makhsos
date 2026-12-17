package com.lastwitness.scenes

import com.lastwitness.animation.Anim
import com.lastwitness.core.Align
import com.lastwitness.core.Col
import com.lastwitness.core.Gfx
import com.lastwitness.core.faStr
import com.lastwitness.dialogue.Dialogue
import com.lastwitness.dialogue.Dialogues
import com.lastwitness.dialogue.dlg
import com.lastwitness.engine.Screen
import com.lastwitness.investigation.Cases
import com.lastwitness.levels.Campaign
import com.lastwitness.levels.LevelDef
import com.lastwitness.renderer.GY
import com.lastwitness.renderer.WORLD_H
import com.lastwitness.ui.CardScreen
import com.lastwitness.ui.DialogueScreen
import com.lastwitness.ui.EvidenceScreen
import com.lastwitness.ui.InterrogationScreen
import com.lastwitness.ui.NotebookScreen
import com.lastwitness.ui.PauseScreen
import com.lastwitness.ui.PuzzleScreen
import com.lastwitness.ui.TouchControls
import com.lastwitness.ui.Ui
import com.lastwitness.ui.UiCol
import kotlin.math.roundToInt

/** The in-game screen: world view + HUD + touch/keyboard controls + interaction logic. */
class PlayScreen(val def: LevelDef, private val startX: Int) : Screen() {
    lateinit var scene: LevelScene
    private lateinit var tc: TouchControls
    private val announced = HashSet<String>()
    private var keyL = false; private var keyR = false; private var keyRun = false
    private var objOpen = true
    private var objTimer = 7f
    private var objTap = -1
    private var checkT = 0f
    private var posSave = 0f
    private var lastVw = 0
    private var allDone = false

    override fun onEnter() {
        tc = TouchControls(eng)
        tc.onInteract = { interact() }
        tc.onPause = { pause() }
        tc.onNotebook = { eng.push(NotebookScreen()) }
        tc.onEvidence = { eng.push(EvidenceScreen()) }
        build(startX)
        eng.onDiscover = { scene.discoverRing() }
    }

    private fun currentVw(): Int = (216f * eng.pw / eng.ph).roundToInt().coerceIn(340, 520)

    private fun build(x: Int) {
        lastVw = currentVw()
        scene = LevelScene(def, eng.state, eng.settings.quality, lastVw)
        if (x > 0) { scene.px = x.toFloat().coerceIn(20f, def.width - 20f); scene.camX = (scene.px - lastVw / 2f).coerceIn(0f, (def.width - lastVw).toFloat()) }
        scene.onStep = { side -> eng.audio.sfx(if (side == 0) "step" else "step2") }
        announced.clear()
        for (o in def.objectives) if (eng.state.has(o.flag)) announced.add(o.flag)
        allDone = def.objectives.all { eng.state.has(it.flag) }
    }

    private fun pause() { tc.reset(); eng.push(PauseScreen(this)) }

    override fun backgroundUpdate(dt: Float) {
        scene.speakerId = eng.speaker
        scene.update(dt, 0f, false)
    }

    override fun update(dt: Float) {
        if (currentVw() != lastVw) build(scene.px.toInt())
        scene.speakerId = null
        eng.speaker = null
        var axis = tc.axis
        if (keyL) axis -= 1f
        if (keyR) axis += 1f
        axis = axis.coerceIn(-1f, 1f)
        val run = tc.runHeld || keyRun || kotlin.math.abs(tc.axis) > 0.92f
        scene.update(dt, axis, run)
        eng.state.playerX = scene.px.toInt()
        objTimer -= dt
        checkT += dt
        if (checkT > 0.2f) { checkT = 0f; checkObjectives() }
        posSave += dt
        if (posSave > 20f) { posSave = 0f; eng.autosave() }
    }

    fun checkObjectives() {
        var any = false
        for (o in def.objectives) if (eng.state.has(o.flag) && announced.add(o.flag)) {
            eng.toast("هدف تکمیل شد: " + o.text, 1); eng.state.note("هدف: " + o.text); any = true
        }
        if (any) {
            eng.audio.sfx("pickup"); eng.autosave()
            objOpen = true; objTimer = 5f
            if (!allDone && def.objectives.all { eng.state.has(it.flag) }) { allDone = true; eng.toast("همهٔ اهداف کامل شد؛ به‌سوی خروج برو", 0) }
        }
    }

    // ------------------------------------------------------------------ interaction
    private fun interact() {
        if (scene.busy) return
        val s = scene.nearest() ?: return
        scene.faceTo(s.d.x)
        if (s.look != null) { eng.audio.sfx("click"); perform(s); return }
        val isDoor = s.isExit || s.d.kind == "door"
        val a = if (isDoor) Anim.OPEN_DOOR else Anim.parse(s.d.anim)
        eng.audio.sfx(if (isDoor) "door" else s.d.sfx)
        if (s.isExit) { tryExit(s); return }
        val locked = s.d.requires != null && !eng.state.has(s.d.requires)
        if (isDoor && !locked && s.d.open) s.opening = true
        scene.play(a) { perform(s) }
    }

    private fun mono(text: String, done: (() -> Unit)? = null) {
        val parts = text.split("|").filter { it.isNotBlank() }
        val items = if (parts.isEmpty()) arrayOf("arash|چیز مهمی پیدا نکردم.") else parts.map { "arash|$it" }.toTypedArray()
        val d = dlg("mono") { seq("m", null, *items) }
        eng.push(DialogueScreen(d) { done?.invoke() })
    }

    private fun reward(s: HS) {
        val d = s.d; val st = eng.state
        val key = "hs:" + d.id
        if (st.has(key)) return
        st.flag(key)
        for (e in d.evidence) eng.giveEvidence(e)
        for (f in d.flags) eng.setFlag(f)
        if (d.open) s.opening = true
        checkObjectives()
    }

    private fun perform(s: HS) {
        val d = s.d; val st = eng.state
        if (d.requires != null && !st.has(d.requires)) { mono(d.lockedText.ifEmpty { "فعلاً نمی‌توانم این کار را بکنم." }); return }
        val done = st.has("hs:" + d.id)
        if (d.puzzle != null && !st.has("puz:" + d.puzzle)) {
            val pz = Cases.puzzle(d.puzzle) ?: return
            eng.push(PuzzleScreen(pz) { ok ->
                if (ok) {
                    st.flag("puz:" + pz.id); for (f in pz.flags) eng.setFlag(f)
                    eng.audio.sfx("discover")
                    reward(s)
                    mono(d.text.ifEmpty { pz.solvedText })
                }
            })
            return
        }
        if (d.interrogation != null) {
            val it = Cases.interrogation(d.interrogation) ?: return
            if (st.has(it.doneFlag)) { reward(s); mono("بازجویی این فرد تمام شده است. هر چه لازم بود، گفت."); return }
            eng.push(InterrogationScreen(it) { ok -> if (ok) { eng.setFlag(it.doneFlag); reward(s) } else checkObjectives() })
            return
        }
        if (d.dialogue != null) {
            val dl: Dialogue = Dialogues.get(d.dialogue) ?: return
            if (done && s.look != null) { mono(d.repeat.ifEmpty { "قبلاً با او صحبت کرده‌ام. فعلاً حرف تازه‌ای ندارد." }); return }
            eng.push(DialogueScreen(dl) {
                if (d.flags.all { f -> st.has(f) }) reward(s)
                checkObjectives()
            })
            return
        }
        val text = if (done && d.repeat.isNotEmpty()) d.repeat else d.text
        reward(s)
        mono(text.ifEmpty { "چیز مهمی پیدا نکردم." })
    }

    private fun tryExit(s: HS) {
        val st = eng.state
        val missing = def.objectives.firstOrNull { !st.has(it.flag) }
        if (missing != null) {
            mono("هنوز کارم این‌جا تمام نشده است...|" + "باید " + missing.text.replace("را ", "را ") + ".")
            return
        }
        s.opening = true
        scene.play(Anim.OPEN_DOOR) {
            st.completeLevel(def.id, Campaign.count)
            eng.autosave()
            val n = def.id
            eng.push(CardScreen(title = faStr("پایان مرحله $n"), sub = def.title, lines = def.outro, auto = false) {
                if (n >= Campaign.count) ending() else eng.startLevel(n + 1)
            })
        }
    }

    private fun ending() {
        val st = eng.state
        val lines = ArrayList<String>()
        lines.add("تو " + faStr(st.evidence.size.toString()) + " مدرک جمع کردی و " + faStr(st.flags.count { it.startsWith("th:") }.toString()) + " نظریه ساختی.")
        if (st.has("d_hamid_trust")) lines.add("به حمید اعتماد کردی؛ او با اعتماد تو، ماجرای آن شب را گفت.") else if (st.has("d_hamid_press")) lines.add("حمید را تحت فشار گذاشتی؛ او ترسید، اما حرف زد.")
        if (st.has("d_bahram_trust")) lines.add("با بهرام صادقانه حرف زدی و پیش از همه نامهٔ پدر را گرفتی.") else if (st.has("d_bahram_press")) lines.add("بهرام را به‌تندی تحت فشار گذاشتی؛ نامه را از کشویش برداشتی.")
        if (st.has("d_fazeli_doubt")) lines.add("در برابر فاضلی ایستادی و پرونده را باز نگه داشتی.") else if (st.has("d_fazeli_accept")) lines.add("ظاهراً قبول کردی؛ اما در دلت هرگز باور نکردی.")
        if (st.has("d_nasrin_gentle")) lines.add("نسرین به تو اعتماد کرد چون اول گوش دادی.")
        lines.add("اما نام مرد آرام و سرد هنوز نامعلوم است.")
        lines.add("فصل اول: پرونده خاموش — پایان. ادامهٔ ماجرا در فصل دوم...")
        eng.push(CardScreen(title = "آخرین شاهد", sub = "THE LAST WITNESS — فصل اول", lines = lines, auto = false) { eng.toTitle() })
    }

    // ------------------------------------------------------------------ rendering
    override fun render(g: Gfx) {
        scene.render()
        scene.drawGlints(eng.settings.hints)
        var sx = 0f; var sy = 0f
        if (eng.shakeT > 0f) { sx = ((eng.time * 97f) % 1f - 0.5f) * 10f * eng.shakeT; sy = ((eng.time * 53f) % 1f - 0.5f) * 8f * eng.shakeT }
        g.image(scene.pc.px, scene.vw, WORLD_H, sx, sy, g.width, g.height)
        // letterbox bars (cinematic)
        g.rect(0f, 0f, g.width, 5f, Col.withA(0x000000, 200)); g.rect(0f, g.height - 5f, g.width, 5f, Col.withA(0x000000, 200))

        val near = if (!scene.busy) scene.nearest() else null
        val sxPx = g.width / scene.vw
        val syPx = g.height / WORLD_H
        if (near != null) {
            val bx = scene.screenX(near.d.x.toFloat()) * sxPx
            val by = (GY - (if (near.look != null) 64 else 58)) * syPx
            val label = near.d.label
            val w = g.measure(label, 17f, true) + 28f
            val bobY = kotlin.math.sin(eng.time * 4f) * 2f
            g.roundRect(bx - w / 2, by - 34f + bobY, w, 30f, 8f, Col.withA(0x0B0E14, 225))
            g.strokeRoundRect(bx - w / 2, by - 34f + bobY, w, 30f, 8f, 1.5f, UiCol.GOLD)
            g.text(label, bx, by - 13f + bobY, 17f, UiCol.TEXT, Align.CENTER, true)
            g.line(bx - 6f, by - 4f + bobY, bx, by + 3f + bobY, 2f, UiCol.GOLD); g.line(bx + 6f, by - 4f + bobY, bx, by + 3f + bobY, 2f, UiCol.GOLD)
        }
        val verb = when { near == null -> null; near.isExit -> "خروج"; near.look != null -> "گفتگو"; else -> "بررسی" }
        tc.draw(g, verb, near != null, eng.time)
        drawObjectives(g)
    }

    private fun objBounds(width: Float): FloatArray {
        val w = 300f
        val x = if (eng.settings.leftHanded) 14f else width - w - 14f
        return floatArrayOf(x, 12f, w)
    }

    private fun drawObjectives(g: Gfx) {
        val b = objBounds(g.width)
        val x = b[0]; val y = b[1]; val w = b[2]
        val doneN = def.objectives.count { eng.state.has(it.flag) }
        val expanded = objOpen || objTimer > 0f
        val rows = if (expanded) def.objectives.size else 1
        var heights = 0f
        val items = ArrayList<Pair<String, Boolean>>()
        if (expanded) for (o in def.objectives) items.add(o.text to eng.state.has(o.flag))
        else items.add((def.objectives.firstOrNull { !eng.state.has(it.flag) }?.text ?: "همهٔ اهداف کامل شد؛ به خروج برو") to false)
        val lineLists = items.map { com.lastwitness.core.wrapText(g, it.first, 14.5f, w - 46f) }
        for (l in lineLists) heights += l.size * 20f + 6f
        val h = 36f + heights + 4f
        g.roundRect(x, y, w, h, 10f, Col.withA(0x0B0E14, 205))
        g.strokeRoundRect(x, y, w, h, 10f, 1.4f, Col.withA(0xD9A441, 170))
        g.text("اهداف  " + faStr("$doneN/${def.objectives.size}"), x + w - 14f, y + 24f, 16f, UiCol.GOLD, Align.RIGHT, true)
        var yy = y + 40f
        for ((i, it) in items.withIndex()) {
            val done = it.second
            g.circle(x + w - 22f, yy + 9f, 6f, if (done) UiCol.GREEN else Col.withA(0x000000, 0))
            g.strokeRoundRect(x + w - 28f, yy + 3f, 12f, 12f, 6f, 1.6f, if (done) UiCol.GREEN else UiCol.DIM)
            var ly = yy + 14f
            for (line in lineLists[i]) { g.text(line, x + w - 38f, ly, 14.5f, if (done) UiCol.DIM else UiCol.TEXT, Align.RIGHT); ly += 20f }
            yy += lineLists[i].size * 20f + 6f
        }
    }

    // ------------------------------------------------------------------ input
    override fun down(id: Int, x: Float, y: Float) {
        val b = objBounds(eng.uw)
        if (x >= b[0] && x <= b[0] + b[2] && y >= 8f && y <= 70f) { objOpen = !objOpen; objTimer = 0f; return }
        tc.down(id, x, y)
    }

    override fun move(id: Int, x: Float, y: Float) = tc.move(id, x, y)
    override fun up(id: Int, x: Float, y: Float) { tc.up(id, x, y) }

    override fun key(code: String, down: Boolean) {
        when (code) {
            "left", "a" -> keyL = down
            "right", "d" -> keyR = down
            "shift" -> keyRun = down
            "e", "space", "enter" -> if (down) interact()
            "n" -> if (down) eng.push(NotebookScreen())
            "i", "tab" -> if (down) eng.push(EvidenceScreen())
            "escape", "p" -> if (down) pause()
        }
    }

    override fun onBack(): Boolean { pause(); return true }
}


