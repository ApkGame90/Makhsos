package com.lastwitness.ui

import com.lastwitness.characters.CharacterRenderer
import com.lastwitness.characters.Looks
import com.lastwitness.core.Align
import com.lastwitness.core.Col
import com.lastwitness.core.Gfx
import com.lastwitness.core.fa
import com.lastwitness.core.wrapText
import com.lastwitness.engine.Screen
import com.lastwitness.evidence.EvidenceDb
import com.lastwitness.investigation.Interrogation
import com.lastwitness.investigation.InterrogationState
import com.lastwitness.investigation.Puzzle
import com.lastwitness.levels.Campaign
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

// ===================================================================================== Evidence
/** Evidence inventory with details and the evidence-connection tool (select two items → examine relation). */
class EvidenceScreen : Screen() {
    private val btns = BtnGroup()
    private val selected = ArrayList<String>()
    private var result: String = "برای بررسی ارتباط، دو مدرک را انتخاب کن و «بررسی ارتباط» را بزن."
    private var resultOk = false
    private val scroll = Scroller()
    private lateinit var linkBtn: Btn
    private var downY = 0f; private var downId = -1; private var downX = 0f

    private val cw = 112f; private val ch = 104f; private val gap = 8f
    private val gridTop = 84f
    private val gridBottom = 430f

    override fun onEnter() {
        btns.add(Btn(16f, 16f, 120f, 42f, "بازگشت", size = 17f) { eng.pop() })
        linkBtn = btns.add(Btn(24f, 456f, 220f, 48f, "بررسی ارتباط", false, size = 18f) { doLink() })
    }

    private fun items() = eng.state.evidence.mapNotNull { EvidenceDb.get(it) }

    private fun doLink() {
        if (selected.size != 2) return
        val known = EvidenceDb.linkFor(selected[0], selected[1])
        result = eng.linkEvidence(selected[0], selected[1])
        resultOk = known != null
        if (known == null) eng.audio.sfx("error")
    }

    private fun gridRight() = eng.uw - 24f
    private fun cols() = 4
    private fun gridLeft() = gridRight() - cols() * (cw + gap) + gap

    override fun render(g: Gfx) {
        g.vgrad(0f, 0f, g.width, g.height, Col.hex(0x0E1219), Col.hex(0x06070B))
        val list = items()
        Ui.title(g, "مدارک", g.width / 2, 60f, 32f)
        g.text(fa(list.size) + " مدرک جمع‌آوری شده", g.width - 24f, 66f, 15f, UiCol.DIM, Align.RIGHT)
        // grid
        val rows = (list.size + cols() - 1) / cols()
        scroll.content = rows * (ch + gap); scroll.view = gridBottom - gridTop; scroll.clampOffset()
        g.clip(gridLeft() - 6f, gridTop, cols() * (cw + gap) + 12f, gridBottom - gridTop)
        for ((i, e) in list.withIndex()) {
            val col = i % cols(); val row = i / cols()
            val x = gridRight() - cw - col * (cw + gap)
            val y = gridTop + row * (ch + gap) - scroll.offset
            val sel = e.id in selected
            g.roundRect(x, y, cw, ch, 9f, if (sel) Col.mix(UiCol.PANEL2, UiCol.GOLD, 0.25f) else UiCol.PANEL2)
            g.strokeRoundRect(x, y, cw, ch, 9f, if (sel) 2.6f else 1.2f, if (sel) UiCol.GOLD else UiCol.EDGE)
            EvIcon.draw(g, e.icon, x + cw / 2, y + 36f, 44f)
            val lines = wrapText(g, e.title, 12.5f, cw - 10f, true).take(2)
            var ty = y + 76f
            for (l in lines) { g.text(l, x + cw / 2, ty, 12.5f, UiCol.TEXT, Align.CENTER, true); ty += 15f }
            if (sel) g.text(fa(selected.indexOf(e.id) + 1), x + cw - 8f, y + 16f, 14f, UiCol.GOLD, Align.RIGHT, true)
        }
        g.unclip()
        if (list.isEmpty()) g.text("هنوز مدرکی جمع نکرده‌ای.", (gridLeft() + gridRight()) / 2, 240f, 18f, UiCol.DIM, Align.CENTER)
        // detail
        val dx = 24f; val dw = gridLeft() - 24f - 24f
        Ui.panel(g, dx, gridTop, dw, gridBottom - gridTop)
        val focus = selected.lastOrNull()?.let { EvidenceDb.get(it) }
        if (focus != null) {
            EvIcon.draw(g, focus.icon, dx + dw - 46f, gridTop + 48f, 62f)
            g.text(focus.title, dx + dw - 90f, gridTop + 40f, 21f, UiCol.GOLD, Align.RIGHT, true)
            g.text("از مرحلهٔ " + fa(focus.level), dx + dw - 90f, gridTop + 64f, 14f, UiCol.DIM, Align.RIGHT)
            g.rect(dx + 14f, gridTop + 82f, dw - 28f, 1f, UiCol.EDGE)
            Ui.paragraph(g, focus.desc, dx + dw - 18f, gridTop + 92f, dw - 36f, 16.5f, UiCol.TEXT)
        } else {
            Ui.paragraph(g, "یک مدرک را لمس کن تا جزئیاتش را ببینی.\n\nبرای کشف ارتباط، دو مدرک را انتخاب کن؛ گاهی دو سرنخ ظاهراً بی‌ربط، یک دروغ یا یک حقیقت را آشکار می‌کنند.", dx + dw - 18f, gridTop + 20f, dw - 36f, 16.5f, UiCol.DIM)
        }
        // result strip
        val rx = 262f; val rw = gridRight() - rx
        Ui.panel(g, rx, 446f, rw, 70f, edge = if (resultOk) UiCol.GREEN else UiCol.EDGE)
        Ui.paragraph(g, result, rx + rw - 14f, 450f, rw - 28f, 15.5f, if (resultOk) UiCol.TEXT else UiCol.DIM, 22f)
        linkBtn.enabled = selected.size == 2
        btns.draw(g)
    }

    override fun down(id: Int, x: Float, y: Float) {
        if (btns.down(id, x, y)) return
        downId = id; downY = y; downX = x; scroll.begin(y)
    }

    override fun move(id: Int, x: Float, y: Float) { if (id == downId) scroll.drag(y) }

    override fun up(id: Int, x: Float, y: Float) {
        if (btns.up(id, x, y)) return
        if (id != downId) return
        downId = -1
        val wasDrag = scroll.isDrag; scroll.end()
        if (wasDrag) return
        if (y < gridTop || y > gridBottom) return
        val list = items()
        for ((i, e) in list.withIndex()) {
            val col = i % cols(); val row = i / cols()
            val cx = gridRight() - cw - col * (cw + gap)
            val cy = gridTop + row * (ch + gap) - scroll.offset
            if (x >= cx && x <= cx + cw && y >= cy && y <= cy + ch) {
                eng.audio.sfx("click")
                if (e.id in selected) selected.remove(e.id) else { if (selected.size >= 2) selected.removeAt(0); selected.add(e.id) }
                if (selected.size < 2) { result = "برای بررسی ارتباط، دو مدرک را انتخاب کن و «بررسی ارتباط» را بزن."; resultOk = false }
                return
            }
        }
    }
}

// ===================================================================================== Notebook
/** Detective notebook: people, places, theories, discovered connections and case notes. */
class NotebookScreen : Screen() {
    private val btns = BtnGroup()
    private val scroll = Scroller()
    private var tab = 0
    private val tabNames = listOf("افراد", "مکان‌ها", "نظریه‌ها", "ارتباط‌ها", "یادداشت‌ها")
    private var downId = -1

    override fun onEnter() {
        btns.add(Btn(16f, 16f, 120f, 42f, "بازگشت", size = 17f) { eng.pop() })
    }

    private class Entry(val title: String, val body: String, val dim: Boolean = false)

    private fun entries(): List<Entry> {
        val st = eng.state
        val out = ArrayList<Entry>()
        when (tab) {
            0 -> for (p in EvidenceDb.people) if (st.has(p.flag)) out.add(Entry(p.name + " — " + p.role, p.desc))
            1 -> for (n in 1..Campaign.count) if (n <= st.unlocked) { val d = Campaign.level(n); out.add(Entry("مرحلهٔ " + fa(n) + ": " + d.place, d.time + " — «" + d.title + "»")) }
            2 -> for (t in EvidenceDb.theories) if (st.has(t.flag)) out.add(Entry("نظریه", t.text)) else out.add(Entry("نظریهٔ بسته", "؟؟؟ — شواهد هنوز کافی نیست.", true))
            3 -> for (l in EvidenceDb.links) if (st.has("lk:" + l.flag)) out.add(Entry(EvidenceDb.title(l.a) + "  ↔  " + EvidenceDb.title(l.b), l.insight))
            4 -> for (s in st.log.reversed()) out.add(Entry("", s))
        }
        if (out.isEmpty()) out.add(Entry("", if (tab == 3) "هنوز ارتباطی کشف نکرده‌ای. از بخش «مدارک»، دو مدرک را انتخاب و بررسی کن." else "هنوز چیزی ثبت نشده است.", true))
        return out
    }

    override fun render(g: Gfx) {
        g.vgrad(0f, 0f, g.width, g.height, Col.hex(0x14100C), Col.hex(0x070605))
        Ui.title(g, "دفترچه تحقیقات", g.width / 2, 58f, 32f)
        val tw = 128f
        var tx = g.width - 24f - tw
        for ((i, n) in tabNames.withIndex()) {
            val sel = i == tab
            g.roundRect(tx, 74f, tw - 6f, 38f, 8f, if (sel) UiCol.GOLD_D else UiCol.PANEL2)
            g.strokeRoundRect(tx, 74f, tw - 6f, 38f, 8f, 1.5f, if (sel) UiCol.GOLD else UiCol.EDGE)
            g.text(n, tx + (tw - 6f) / 2, 99f, 17f, UiCol.TEXT, Align.CENTER, true)
            tx -= tw
        }
        val top = 124f; val bottom = g.height - 16f
        val px = 40f; val pw = g.width - 80f
        Ui.panel(g, px, top, pw, bottom - top, fill = Col.withA(0x1E1812, 238), edge = Col.hex(0x5A4630))
        val list = entries()
        var total = 14f
        val heights = list.map { e ->
            val bh = wrapText(g, e.body, 16f, pw - 80f).size * 24f
            (if (e.title.isEmpty()) 0f else 28f) + bh + 20f
        }
        for (h in heights) total += h + 8f
        scroll.content = total; scroll.view = bottom - top - 8f; scroll.clampOffset()
        g.clip(px, top + 4f, pw, bottom - top - 8f)
        var y = top + 14f - scroll.offset
        for ((i, e) in list.withIndex()) {
            val h = heights[i]
            if (y + h > top && y < bottom) {
                g.roundRect(px + 14f, y, pw - 28f, h, 8f, Col.withA(0xE6DCC0, if (e.dim) 10 else 22))
                g.rect(px + pw - 20f, y + 4f, 3f, h - 8f, if (e.dim) UiCol.DIM else UiCol.GOLD)
                var yy = y + 12f
                if (e.title.isNotEmpty()) { g.text(e.title, px + pw - 34f, yy + 16f, 18f, if (e.dim) UiCol.DIM else UiCol.GOLD, Align.RIGHT, true); yy += 28f }
                Ui.paragraph(g, e.body, px + pw - 34f, yy - 2f, pw - 80f, 16f, if (e.dim) UiCol.DIM else UiCol.TEXT, 24f)
            }
            y += h + 8f
        }
        g.unclip()
        btns.draw(g)
    }

    override fun down(id: Int, x: Float, y: Float) {
        if (btns.down(id, x, y)) return
        if (y in 74f..112f) {
            val tw = 128f
            for (i in tabNames.indices) { val tx = eng.uw - 24f - tw - i * tw; if (x >= tx && x <= tx + tw - 6f) { tab = i; scroll.offset = 0f; eng.audio.sfx("paper"); return } }
        }
        downId = id; scroll.begin(y)
    }

    override fun move(id: Int, x: Float, y: Float) { if (id == downId) scroll.drag(y) }
    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y); if (id == downId) { scroll.end(); downId = -1 } }
}

// ===================================================================================== Puzzle
class PuzzleScreen(private val pz: Puzzle, private val onDone: (Boolean) -> Unit) : Screen() {
    override val opaque = false
    private val btns = BtnGroup()
    private var input = ""
    private val order = ArrayList<Int>()
    private var sel = -1
    private var msg = ""
    private var msgBad = false
    private var solved = false
    private var showHint = false
    private var shake = 0f
    private val px get() = eng.uw / 2 - 380f
    private val py = 40f

    override fun onEnter() {
        for (i in pz.options.indices) order.add(i)
        if (pz.type == "order" && order.joinToString(",") == pz.answer) order.reverse()
        rebuild()
    }

    private fun rebuild() {
        btns.clear()
        val x = px; val w = 760f
        if (solved) { btns.add(Btn(x + w / 2 - 110f, py + 380f, 220f, 46f, "ادامه", size = 19f) { eng.pop(); onDone(true) }); return }
        btns.add(Btn(x + 20f, py + 388f, 110f, 42f, "بستن", accent = UiCol.DIM, size = 16f) { eng.pop(); onDone(false) })
        if (eng.settings.hints) btns.add(Btn(x + 140f, py + 388f, 130f, 42f, "راهنمایی", size = 16f, accent = UiCol.BLUE) { showHint = !showHint })
        when (pz.type) {
            "code" -> {
                for (n in 0..11) {
                    val col = n % 3; val row = n / 3
                    val label = when (n) { 9 -> "حذف"; 10 -> "0"; 11 -> "تأیید"; else -> (n + 1).toString() }
                    val bx = x + 60f + col * 84f; val by = py + 226f + row * 40f
                    btns.add(Btn(bx, by, 78f, 36f, label, size = 19f, accent = if (n == 11) UiCol.GREEN else UiCol.GOLD) { press(n) })
                }
            }
            else -> btns.add(Btn(x + w - 190f, py + 388f, 170f, 42f, "تأیید", size = 18f, accent = UiCol.GREEN) { confirm() })
        }
    }

    private fun press(n: Int) {
        eng.audio.sfx("click")
        when (n) {
            9 -> if (input.isNotEmpty()) input = input.dropLast(1)
            11 -> confirm()
            else -> { if (input.length < 4) input += (if (n == 10) "0" else (n + 1).toString()); if (input.length == 4) confirm() }
        }
    }

    private fun confirm() {
        val ok = when (pz.type) {
            "code" -> pz.check(input)
            "order" -> pz.check(order.joinToString(","))
            else -> sel >= 0 && pz.check(sel.toString())
        }
        if (ok) { solved = true; msg = pz.solvedText.ifEmpty { "درست بود." }; msgBad = false; eng.audio.sfx("discover"); rebuild() }
        else { msg = if (pz.type == "choice" && sel < 0) "یک گزینه را انتخاب کن." else "درست نیست. دوباره فکر کن."; msgBad = true; shake = 0.4f; eng.audio.sfx("error"); if (pz.type == "code") input = "" }
    }

    override fun update(dt: Float) { if (shake > 0f) shake -= dt }

    override fun render(g: Gfx) {
        g.rect(0f, 0f, g.width, g.height, Col.withA(0x000000, 185))
        val x = px; val w = 760f
        val sh = if (shake > 0f) sin(shake * 60f) * 6f else 0f
        Ui.panel(g, x + sh, py, w, 450f)
        g.text(pz.title, x + w - 24f + sh, py + 40f, 26f, UiCol.GOLD, Align.RIGHT, true)
        g.rect(x + 24f, py + 54f, w - 48f, 1f, UiCol.EDGE)
        var y = py + 64f
        y += Ui.paragraph(g, pz.prompt, x + w - 26f, y, w - 52f, 16.5f, UiCol.TEXT, 25f)
        if (showHint) Ui.paragraph(g, "راهنمایی: " + pz.hint, x + w - 26f, y + 2f, w - 52f, 15f, UiCol.BLUE, 22f)
        if (solved) {
            g.glow(x + w / 2, py + 270f, 160f, Col.withA(0x5FA86A, 60))
            Ui.paragraphCentered(g, msg, x + w / 2, py + 250f, w - 120f, 19f, UiCol.GREEN)
            btns.draw(g)
            return
        }
        when (pz.type) {
            "code" -> {
                for (i in 0..3) {
                    val bx = x + w - 60f - i * 62f - 50f
                    g.roundRect(bx + sh, py + 228f, 54f, 66f, 8f, Col.hex(0x0A0D12))
                    g.strokeRoundRect(bx + sh, py + 228f, 54f, 66f, 8f, 2f, if (msgBad) UiCol.RED else UiCol.GOLD)
                    val ch = input.getOrNull(3 - i) ?: ' '
                }
                // digits entered left to right in reading order of digits (LTR numerals)
                for (i in 0..3) {
                    val bx = x + w - 60f - (3 - i) * 62f - 50f
                    val ch = input.getOrNull(i)
                    if (ch != null) g.text(fa(ch - '0'), bx + 27f + sh, py + 274f, 36f, UiCol.TEXT, Align.CENTER, true)
                    else g.rect(bx + 17f, py + 268f, 20f, 3f, UiCol.DIM)
                }
                g.text("رمز چهاررقمی را وارد کن", x + w - 60f, py + 322f, 15f, UiCol.DIM, Align.RIGHT)
            }
            "order" -> for ((i, idx) in order.withIndex()) {
                val ry = py + 150f + i * 54f
                val s = i == sel
                g.roundRect(x + 40f, ry, w - 80f, 46f, 9f, if (s) Col.mix(UiCol.PANEL2, UiCol.GOLD, 0.3f) else UiCol.PANEL2)
                g.strokeRoundRect(x + 40f, ry, w - 80f, 46f, 9f, if (s) 2.4f else 1.2f, if (s) UiCol.GOLD else UiCol.EDGE)
                g.circle(x + w - 66f, ry + 23f, 15f, UiCol.GOLD_D); g.text(fa(i + 1), x + w - 66f, ry + 30f, 18f, UiCol.TEXT, Align.CENTER, true)
                g.text(pz.options[idx], x + w - 94f, ry + 29f, 17f, UiCol.TEXT, Align.RIGHT)
            }
            else -> for ((i, o) in pz.options.withIndex()) {
                val ry = py + 150f + i * 54f
                val s = i == sel
                g.roundRect(x + 40f, ry, w - 80f, 46f, 9f, if (s) Col.mix(UiCol.PANEL2, UiCol.GOLD, 0.3f) else UiCol.PANEL2)
                g.strokeRoundRect(x + 40f, ry, w - 80f, 46f, 9f, if (s) 2.4f else 1.2f, if (s) UiCol.GOLD else UiCol.EDGE)
                g.circle(x + w - 66f, ry + 23f, 9f, if (s) UiCol.GOLD else Col.hex(0x2A2F3A))
                g.text(o, x + w - 94f, ry + 29f, 17f, UiCol.TEXT, Align.RIGHT)
            }
        }
        if (msg.isNotEmpty()) g.text(msg, x + w / 2, py + 372f, 16f, if (msgBad) UiCol.RED else UiCol.GREEN, Align.CENTER, true)
        btns.draw(g)
    }

    override fun down(id: Int, x: Float, y: Float) {
        if (btns.down(id, x, y)) return
        if (solved) return
        if (pz.type == "order" || pz.type == "choice") {
            val i = ((y - (py + 150f)) / 54f).toInt()
            if (y >= py + 150f && i in pz.options.indices && x > px + 40f && x < px + 720f) {
                eng.audio.sfx("click")
                if (pz.type == "choice") sel = i
                else if (sel < 0) sel = i
                else { val t = order[sel]; order[sel] = order[i]; order[i] = t; sel = -1 }
            }
        }
    }

    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y) }
    override fun onBack(): Boolean { eng.pop(); onDone(false); return true }
}

// ===================================================================================== Interrogation
class InterrogationScreen(private val def: Interrogation, private val onDone: (Boolean) -> Unit) : Screen() {
    private val st = InterrogationState(def)
    private val btns = BtnGroup()
    private val scroll = Scroller()
    private var tab = 0
    private var picking: String? = null   // statement id awaiting evidence
    private var downId = -1
    private var finished = false
    private val look = Looks.get(def.subject)

    override fun onEnter() {
        for (s in def.statements) {
            if (eng.state.has("iv:${def.id}:${s.id}")) st.revealed.add(s.id)
            if (eng.state.has("if:${def.id}:${s.id}")) st.found.add(s.id)
        }
        rebuild()
    }

    private fun leave() {
        if (finished) return
        finished = true
        eng.speaker = null
        eng.pop()
        onDone(st.done)
    }

    private fun rebuild() {
        btns.clear()
        btns.add(Btn(16f, 16f, 150f, 42f, if (st.done) "پایان بازجویی" else "ترک بازجویی", size = 16f, accent = if (st.done) UiCol.GREEN else UiCol.DIM) { leave() })
    }

    override fun update(dt: Float) { eng.speaker = def.subject }

    private fun askQ(i: Int) {
        val q = def.questions[i]
        if (!st.canAsk(q)) { st.lastReply = if (st.shutdown) def.shutdownText else "او هنوز آمادهٔ پاسخ به این پرسش نیست. شاید با مهربانی بیشتر..."; eng.audio.sfx("error"); return }
        st.ask(q)
        eng.audio.sfx("paper")
        q.reveals?.let { eng.state.flag("iv:${def.id}:$it") }
        if (st.shutdown) eng.audio.sfx("error")
    }

    private fun confront(sid: String, eid: String) {
        val s = st.confront(sid, eid)
        picking = null
        if (s != null) {
            eng.state.flag("if:${def.id}:$sid")
            s.flag?.let { eng.setFlag(it) }
            eng.audio.sfx("discover"); eng.flashC = 0xFFFFC0A0.toInt(); eng.flashA = 0.5f; eng.shakeT = 0.35f
            eng.state.note("تناقض: " + s.text)
            eng.toast("تناقض کشف شد!", 0)
            if (st.done) { st.lastReply = s.reaction + "\n\n" + def.doneText; rebuild() }
        } else eng.audio.sfx("error")
    }

    override fun render(g: Gfx) {
        g.vgrad(0f, 0f, g.width, g.height, Col.hex(0x10151C), Col.hex(0x050608))
        val w = g.width
        g.text(def.title, w / 2, 48f, 24f, UiCol.GOLD, Align.CENTER, true)
        // subject card
        val pc = CharacterRenderer.portrait(look)
        g.roundRect(w - 170f, 66f, 146f, 160f, 10f, UiCol.PANEL2)
        g.image(pc.px, pc.w, pc.h, w - 164f, 72f, 134f, 148f)
        g.strokeRoundRect(w - 170f, 66f, 146f, 160f, 10f, 2f, UiCol.GOLD)
        g.text(look.name, w - 97f, 244f, 16f, UiCol.TEXT, Align.CENTER, true)
        // reply
        val rx = 190f; val rw = w - 190f - 190f
        Ui.panel(g, rx, 66f, rw, 160f)
        g.glow(rx + rw - 20f, 80f, 40f, Col.withA(0xD9A441, 25))
        val reply = st.lastReply
        val lines = wrapText(g, reply, 17f, rw - 36f)
        var y = 92f
        for (l in lines.take(5)) { g.text(l, rx + rw - 18f, y, 17f, UiCol.TEXT, Align.RIGHT); y += 26f }
        if (def.usesOpenness) {
            g.text("آمادگی برای صحبت", rx + rw - 18f, 214f, 13f, UiCol.DIM, Align.RIGHT)
            Ui.bar(g, rx + 18f, 205f, rw - 190f, 10f, st.openness / 6f, if (st.openness <= 1) UiCol.RED else UiCol.GREEN)
        }
        // tabs
        val tabs = listOf("پرسش‌ها", "اظهارات و مواجهه با مدرک")
        for ((i, n) in tabs.withIndex()) {
            val tx = w - 24f - 220f - i * 228f
            g.roundRect(tx, 262f, 218f, 36f, 8f, if (i == tab) UiCol.GOLD_D else UiCol.PANEL2)
            g.strokeRoundRect(tx, 262f, 218f, 36f, 8f, 1.5f, if (i == tab) UiCol.GOLD else UiCol.EDGE)
            g.text(n, tx + 109f, 286f, 16f, UiCol.TEXT, Align.CENTER, true)
        }
        val top = 308f; val bottom = g.height - 12f
        g.clip(24f, top, w - 48f, bottom - top)
        var cy = top - scroll.offset
        var total = 0f
        if (tab == 0) {
            for ((i, q) in def.questions.withIndex()) {
                val h = 44f
                val ok = st.canAsk(q)
                val asked = q.id in st.asked
                g.roundRect(24f, cy, w - 48f, h, 8f, UiCol.PANEL2)
                g.strokeRoundRect(24f, cy, w - 48f, h, 8f, 1.3f, if (ok) UiCol.EDGE else Col.hex(0x2A2F3A))
                val tone = when (q.tone) { "همدلانه" -> UiCol.GREEN; "فشار" -> UiCol.RED; "سکوت" -> UiCol.BLUE; else -> UiCol.GOLD }
                g.roundRect(w - 24f - 86f, cy + 9f, 74f, 26f, 6f, Col.withA(tone and 0xFFFFFF, 60)); g.text(q.tone, w - 24f - 49f, cy + 27f, 14f, tone, Align.CENTER, true)
                g.text(q.text, w - 24f - 98f, cy + 28f, 16.5f, if (ok) UiCol.TEXT else UiCol.DIM, Align.RIGHT)
                if (asked) g.text("پرسیده شد", 44f, cy + 28f, 14f, UiCol.GREEN, Align.LEFT)
                cy += h + 7f; total += h + 7f
                if (i < 0) break
            }
        } else {
            val shown = def.statements.filter { it.id in st.revealed }
            if (shown.isEmpty()) g.text("هنوز اظهار مهمی ثبت نشده. پرسش‌هایت را بپرس.", w / 2, top + 40f, 17f, UiCol.DIM, Align.CENTER)
            for (s in shown) {
                val lh = wrapText(g, s.text, 16.5f, w - 48f - 190f).size * 24f + 20f
                hmap[s.id] = lh
                val found = s.id in st.found
                g.roundRect(24f, cy, w - 48f, lh, 8f, if (picking == s.id) Col.mix(UiCol.PANEL2, UiCol.GOLD, 0.25f) else UiCol.PANEL2)
                g.strokeRoundRect(24f, cy, w - 48f, lh, 8f, 1.4f, if (found) UiCol.GREEN else if (picking == s.id) UiCol.GOLD else UiCol.EDGE)
                Ui.paragraph(g, s.text, w - 24f - 16f, cy + 5f, w - 48f - 190f, 16.5f, if (found) UiCol.DIM else UiCol.TEXT, 24f)
                if (found) g.text("تناقض ثابت شد", 44f, cy + lh / 2 + 6f, 15f, UiCol.GREEN, Align.LEFT, true)
                else g.text(if (picking == s.id) "مدرک را انتخاب کن" else "لمس برای مواجهه", 44f, cy + lh / 2 + 6f, 14f, UiCol.GOLD, Align.LEFT)
                cy += lh + 7f; total += lh + 7f
            }
        }
        g.unclip()
        scroll.content = total; scroll.view = bottom - top; scroll.clampOffset()
        btns.draw(g)
        // evidence picker overlay
        val pk = picking
        if (pk != null) {
            g.rect(0f, 0f, w, g.height, Col.withA(0x000000, 190))
            val pw = 640f; val x0 = w / 2 - pw / 2
            Ui.panel(g, x0, 90f, pw, 380f)
            g.text("کدام مدرک با این اظهار در تناقض است؟", x0 + pw - 22f, 128f, 20f, UiCol.GOLD, Align.RIGHT, true)
            val ev = eng.state.evidence.mapNotNull { EvidenceDb.get(it) }
            val cols = 2; val cwid = (pw - 60f) / cols
            g.clip(x0, 144f, pw, 316f)
            for ((i, e) in ev.withIndex()) {
                val c = i % cols; val r = i / cols
                val ex = x0 + pw - 24f - cwid - c * (cwid + 12f) + 12f; val ey = 150f + r * 46f - pickScroll.offset
                g.roundRect(ex, ey, cwid - 12f, 40f, 8f, UiCol.PANEL2); g.strokeRoundRect(ex, ey, cwid - 12f, 40f, 8f, 1.2f, UiCol.EDGE)
                EvIcon.draw(g, e.icon, ex + cwid - 38f, ey + 20f, 24f)
                g.text(e.title, ex + cwid - 56f, ey + 26f, 14.5f, UiCol.TEXT, Align.RIGHT, true)
            }
            g.unclip()
            pickScroll.content = ((ev.size + 1) / 2) * 46f; pickScroll.view = 316f; pickScroll.clampOffset()
            g.text("برای انصراف، بیرون کادر را لمس کن", w / 2, 462f, 13f, UiCol.DIM, Align.CENTER)
        }
    }

    private val pickScroll = Scroller()
    private val hmap = HashMap<String, Float>()

    override fun down(id: Int, x: Float, y: Float) {
        if (picking != null) { downId = id; pickScroll.begin(y); return }
        if (btns.down(id, x, y)) return
        if (y in 262f..298f) {
            for (i in 0..1) { val tx = eng.uw - 24f - 220f - i * 228f; if (x >= tx && x <= tx + 218f) { tab = i; scroll.offset = 0f; picking = null; eng.audio.sfx("paper") } }
            return
        }
        downId = id; scroll.begin(y)
    }

    override fun move(id: Int, x: Float, y: Float) { if (id == downId) { if (picking != null) pickScroll.drag(y) else scroll.drag(y) } }

    override fun up(id: Int, x: Float, y: Float) {
        if (picking != null) {
            if (id != downId) return
            downId = -1
            val drag = pickScroll.isDrag; pickScroll.end(); if (drag) return
            val w = eng.uw; val pw = 640f; val x0 = w / 2 - pw / 2
            if (x < x0 || x > x0 + pw || y < 90f || y > 470f) { picking = null; return }
            val ev = eng.state.evidence.mapNotNull { EvidenceDb.get(it) }
            val cols = 2; val cwid = (pw - 60f) / cols
            for ((i, e) in ev.withIndex()) {
                val c = i % cols; val r = i / cols
                val ex = x0 + pw - 24f - cwid - c * (cwid + 12f) + 12f; val ey = 150f + r * 46f - pickScroll.offset
                if (x >= ex && x <= ex + cwid - 12f && y >= ey && y <= ey + 40f && y >= 144f) { confront(picking!!, e.id); return }
            }
            return
        }
        if (btns.up(id, x, y)) return
        if (id != downId) return
        downId = -1
        val drag = scroll.isDrag; scroll.end(); if (drag) return
        val top = 308f
        var cy = top - scroll.offset
        if (tab == 0) {
            for ((i, q) in def.questions.withIndex()) { if (y >= cy && y <= cy + 44f && y >= top) { askQ(i); return }; cy += 51f }
        } else {
            val w = eng.uw
            for (s in def.statements.filter { it.id in st.revealed }) {
                val lh = hmap[s.id] ?: 64f
                if (y >= cy && y <= cy + lh && y >= top) { if (s.id !in st.found) { picking = s.id; eng.audio.sfx("click") }; return }
                cy += lh + 7f
            }
        }
    }

    override fun onBack(): Boolean { if (picking != null) { picking = null; return true }; leave(); return true }
}
