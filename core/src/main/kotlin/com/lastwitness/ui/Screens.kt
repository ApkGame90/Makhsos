package com.lastwitness.ui

import com.lastwitness.characters.CharacterRenderer
import com.lastwitness.characters.Looks
import com.lastwitness.core.Align
import com.lastwitness.core.Col
import com.lastwitness.core.Gfx
import com.lastwitness.core.fa
import com.lastwitness.core.faStr
import com.lastwitness.core.wrapText
import com.lastwitness.dialogue.Dialogue
import com.lastwitness.dialogue.DialogueRunner
import com.lastwitness.engine.Screen
import com.lastwitness.game.GameState
import com.lastwitness.levels.Campaign
import com.lastwitness.renderer.WORLD_H
import com.lastwitness.scenes.LevelScene
import com.lastwitness.scenes.PlayScreen
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private fun backBtn(s: Screen, onTap: () -> Unit) = Btn(16f, 16f, 120f, 42f, "بازگشت", size = 17f, onTap = onTap)

// ===================================================================================== Title
class TitleScreen : Screen() {
    private val btns = BtnGroup()
    private var scene: LevelScene? = null
    private var confirm = false
    private var lastVw = 0
    private val demoState = GameState()

    override fun onEnter() { layout() }

    private fun ensureScene() {
        val vw = (216f * eng.pw / eng.ph).toInt().coerceIn(340, 520)
        if (scene == null || vw != lastVw) {
            lastVw = vw
            scene = LevelScene(Campaign.level(6), demoState, eng.settings.quality, vw, demo = true).also { it.px = 468f; it.face = 1 }
        }
    }

    private fun layout() {
        btns.clear()
        val w = eng.uw
        val bw = 300f; val bx = w - bw - 56f
        val hasSave = eng.saves.hasSave()
        var y = 196f
        fun add(label: String, enabled: Boolean = true, t: () -> Unit) { btns.add(Btn(bx, y, bw, 46f, label, enabled, size = 19f, onTap = t)); y += 56f }
        if (confirm) {
            btns.clear()
            btns.add(Btn(w / 2 - 210f, 300f, 200f, 48f, "بله، بازی تازه", accent = UiCol.RED) { confirm = false; eng.newGame() })
            btns.add(Btn(w / 2 + 10f, 300f, 200f, 48f, "انصراف") { confirm = false; layout() })
            return
        }
        add("شروع بازی") { if (hasSave) { confirm = true; layout() } else eng.newGame() }
        add("ادامه بازی", hasSave) { eng.continueGame() }
        add("انتخاب مرحله") { eng.push(LevelSelectScreen(true)) }
        add("تنظیمات") { eng.push(SettingsScreen()) }
        add("درباره بازی") { eng.push(AboutScreen()) }
        add("خروج") { eng.quit() }
    }

    override fun update(dt: Float) {
        ensureScene()
        val s = scene!!
        s.update(dt, 0f, false)
        s.camX = (330f + sin(eng.time * 0.12f) * 70f + 40f).coerceIn(0f, (s.def.width - s.vw).toFloat())
    }

    override fun backgroundUpdate(dt: Float) { update(dt) }

    override fun render(g: Gfx) {
        ensureScene()
        val s = scene!!
        s.render()
        g.image(s.pc.px, s.vw, WORLD_H, 0f, 0f, g.width, g.height)
        // darken right side for the menu
        for (i in 0 until 24) { val a = (i / 24f); g.rect(g.width * 0.45f + i * g.width * 0.55f / 24f, 0f, g.width * 0.55f / 24f + 1f, g.height, Col.withAf(0x05070B, 0.15f + a * 0.7f)) }
        g.rect(0f, 0f, g.width, 40f, Col.withA(0x000000, 200)); g.rect(0f, g.height - 40f, g.width, 40f, Col.withA(0x000000, 200))
        val w = g.width
        val glow = 0.7f + 0.3f * sin(eng.time * 1.4f)
        g.glow(w - 210f, 100f, 200f, Col.withAf(0xD9A441, 0.14f * glow))
        Ui.title(g, "آخرین شاهد", w - 56f, 128f, 66f, Align.RIGHT)
        g.text("THE LAST WITNESS", w - 58f, 156f, 20f, UiCol.TEXT, Align.RIGHT, true)
        g.text("فصل اول: پرونده خاموش", w - 58f, 182f, 16f, UiCol.DIM, Align.RIGHT)
        g.text("نسخهٔ ۱٫۰ • ${eng.platform.platformName}", 20f, g.height - 52f, 13f, UiCol.DIM)
        if (confirm) {
            g.rect(0f, 0f, w, g.height, Col.withA(0x000000, 170))
            Ui.panel(g, w / 2 - 250f, 200f, 500f, 190f)
            Ui.paragraphCentered(g, "پیشرفت ذخیره‌شدهٔ قبلی با شروع بازی تازه جایگزین می‌شود. ادامه می‌دهید؟", w / 2, 222f, 440f, 18f, UiCol.TEXT)
        }
        btns.draw(g)
    }

    override fun down(id: Int, x: Float, y: Float) { btns.down(id, x, y) }
    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y) }
    override fun onBack(): Boolean { if (confirm) { confirm = false; layout(); return true }; return true }
}

// ===================================================================================== Level select
class LevelSelectScreen(private val fromTitle: Boolean) : Screen() {
    private val btns = BtnGroup()
    private lateinit var st: GameState

    override fun onEnter() {
        st = if (fromTitle) (eng.saves.latest() ?: eng.state) else eng.state
        btns.add(backBtn(this) { eng.pop() })
        val w = eng.uw
        val cw = 168f; val ch = 128f; val gap = 14f
        val total = 5 * cw + 4 * gap
        val right = w / 2 + total / 2
        for (i in 0 until Campaign.count) {
            val col = i % 5; val row = i / 5
            val x = right - cw - col * (cw + gap)
            val y = 110f + row * (ch + gap)
            val n = i + 1
            val def = Campaign.level(n)
            val unlocked = n <= st.unlocked
            val b = Btn(x, y, cw, ch, "", unlocked, if (n in st.completed) UiCol.GREEN else UiCol.GOLD) {
                eng.state = st
                eng.startLevel(n)
            }
            btns.add(b)
            cards.add(Triple(b, n, def.title))
        }
    }

    private val cards = ArrayList<Triple<Btn, Int, String>>()

    override fun render(g: Gfx) {
        g.vgrad(0f, 0f, g.width, g.height, Col.hex(0x0E1219), Col.hex(0x06070B))
        Ui.title(g, "انتخاب مرحله", g.width / 2, 74f, 36f)
        g.text("فصل اول: پرونده خاموش — ${fa(st.completed.size)} از ${fa(Campaign.count)} مرحله تکمیل شده", g.width / 2, 98f, 15f, UiCol.DIM, Align.CENTER)
        for ((b, n, title) in cards) {
            val unlocked = b.enabled
            val done = n in st.completed
            val col = if (done) UiCol.GREEN else UiCol.GOLD
            g.roundRect(b.x, b.y, b.w, b.h, 10f, if (unlocked) UiCol.PANEL2 else Col.withA(0x0D1016, 230))
            g.strokeRoundRect(b.x, b.y, b.w, b.h, 10f, 1.6f, if (unlocked) col else Col.hex(0x2A2F3A))
            val a = if (unlocked) 1f else 0.35f
            g.text(fa(n), b.x + b.w - 16f, b.y + 50f, 40f, Col.withAf(col, a), Align.RIGHT, true)
            val lines = wrapText(g, title, 17f, b.w - 24f, true)
            var y = b.y + 80f
            for (l in lines) { g.text(l, b.x + b.w - 14f, y, 17f, Col.withAf(UiCol.TEXT, a), Align.RIGHT, true); y += 22f }
            if (!unlocked) { g.rect(b.x + 18f, b.y + 22f, 18f, 14f, UiCol.DIM); g.strokeRoundRect(b.x + 20f, b.y + 10f, 14f, 16f, 6f, 2.4f, UiCol.DIM) }
            else if (done) { g.line(b.x + 18f, b.y + 24f, b.x + 25f, b.y + 32f, 3.5f, UiCol.GREEN); g.line(b.x + 25f, b.y + 32f, b.x + 40f, b.y + 14f, 3.5f, UiCol.GREEN) }
        }
        btns.list.firstOrNull()?.let { Ui.button(g, it, false) }
    }

    override fun down(id: Int, x: Float, y: Float) { btns.down(id, x, y) }
    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y) }
}

// ===================================================================================== Settings
class SettingsScreen : Screen() {
    private val btns = BtnGroup()
    private class Row(val label: String, val kind: Int) // 0 toggle, 1 slider, 2 quality
    private val rows = listOf(
        Row("موسیقی", 0), Row("صدای موسیقی", 1), Row("جلوه‌های صوتی", 0), Row("صدای جلوه‌ها", 1), Row("کیفیت گرافیک", 2),
        Row("اندازهٔ دکمه‌های کنترل", 1), Row("شفافیت جوی‌استیک", 1), Row("حالت چپ‌دست", 0), Row("جوی‌استیک شناور", 0), Row("درخشش اشیای قابل بررسی", 0)
    )
    private var dragRow = -1; private var dragId = -1
    private val pl get() = eng.uw / 2 - 330f
    private val rowY = 92f
    private val rowH = 40f

    override fun onEnter() { btns.add(backBtn(this) { eng.applySettings(); eng.pop() }) }

    private fun get(i: Int): Float {
        val s = eng.settings
        return when (i) { 0 -> if (s.musicOn) 1f else 0f; 1 -> s.music; 2 -> if (s.sfxOn) 1f else 0f; 3 -> s.sfx; 4 -> s.quality.toFloat()
            5 -> (s.controlScale - 0.7f) / 0.8f; 6 -> (s.joyOpacity - 0.2f) / 0.8f; 7 -> if (s.leftHanded) 1f else 0f; 8 -> if (s.floatingJoystick) 1f else 0f; else -> if (s.hints) 1f else 0f }
    }

    private fun set(i: Int, v: Float) {
        val s = eng.settings
        when (i) { 0 -> s.musicOn = v > 0.5f; 1 -> s.music = v.coerceIn(0f, 1f); 2 -> s.sfxOn = v > 0.5f; 3 -> s.sfx = v.coerceIn(0f, 1f); 4 -> s.quality = v.toInt().coerceIn(0, 2)
            5 -> s.controlScale = 0.7f + 0.8f * v.coerceIn(0f, 1f); 6 -> s.joyOpacity = 0.2f + 0.8f * v.coerceIn(0f, 1f); 7 -> s.leftHanded = v > 0.5f; 8 -> s.floatingJoystick = v > 0.5f; 9 -> s.hints = v > 0.5f }
        eng.audio.refresh()
    }

    override fun render(g: Gfx) {
        g.vgrad(0f, 0f, g.width, g.height, Col.hex(0x0E1219), Col.hex(0x06070B))
        Ui.title(g, "تنظیمات", g.width / 2, 62f, 34f)
        Ui.panel(g, pl, rowY - 8f, 660f, rowH * rows.size + 16f)
        for ((i, r) in rows.withIndex()) {
            val y = rowY + i * rowH
            if (i % 2 == 0) g.rect(pl + 6f, y, 648f, rowH, Col.withA(0xFFFFFF, 8))
            g.text(r.label, pl + 640f, y + 26f, 18f, UiCol.TEXT, Align.RIGHT)
            val cx = pl + 30f; val cw = 280f
            when (r.kind) {
                0 -> { val on = get(i) > 0.5f; g.roundRect(cx, y + 8f, 58f, 24f, 12f, if (on) UiCol.GOLD_D else Col.hex(0x2A2F3A)); g.circle(if (on) cx + 46f else cx + 12f, y + 20f, 9f, if (on) UiCol.GOLD else UiCol.DIM); g.text(if (on) "روشن" else "خاموش", cx + 72f, y + 26f, 15f, if (on) UiCol.GOLD else UiCol.DIM) }
                1 -> { val v = get(i); g.roundRect(cx, y + 17f, cw, 6f, 3f, Col.hex(0x2A2F3A)); g.roundRect(cx, y + 17f, cw * v, 6f, 3f, UiCol.GOLD_D); g.circle(cx + cw * v, y + 20f, 10f, UiCol.GOLD); g.text(fa((v * 100).toInt()) + "٪", cx + cw + 12f, y + 26f, 14f, UiCol.DIM) }
                2 -> { val q = get(i).toInt(); val names = listOf("کم", "متوسط", "بالا"); for (k in 0..2) { val x = cx + k * 94f; g.roundRect(x, y + 6f, 88f, 28f, 8f, if (q == k) UiCol.GOLD_D else Col.hex(0x1B2230)); g.strokeRoundRect(x, y + 6f, 88f, 28f, 8f, 1.4f, if (q == k) UiCol.GOLD else UiCol.EDGE); g.text(names[k], x + 44f, y + 26f, 16f, UiCol.TEXT, Align.CENTER) } }
            }
        }
        g.text("تغییر کیفیت گرافیک و دکمه‌ها از ورود بعدی به مرحله اعمال می‌شود.", g.width / 2, rowY + rowH * rows.size + 34f, 14f, UiCol.DIM, Align.CENTER)
        btns.draw(g)
    }

    private fun rowAt(y: Float): Int { val i = ((y - rowY) / rowH).toInt(); return if (y >= rowY && i in rows.indices) i else -1 }

    private fun apply(i: Int, x: Float) {
        val cx = pl + 30f
        when (rows[i].kind) {
            1 -> set(i, ((x - cx) / 280f).coerceIn(0f, 1f))
        }
    }

    override fun down(id: Int, x: Float, y: Float) {
        if (btns.down(id, x, y)) return
        val i = rowAt(y); if (i < 0 || x < pl || x > pl + 660f) return
        val cx = pl + 30f
        when (rows[i].kind) {
            0 -> { set(i, if (get(i) > 0.5f) 0f else 1f); eng.audio.sfx("click") }
            1 -> { dragRow = i; dragId = id; apply(i, x) }
            2 -> { val k = ((x - cx) / 94f).toInt(); if (x >= cx && k in 0..2) { set(i, k.toFloat()); eng.audio.sfx("click") } }
        }
    }

    override fun move(id: Int, x: Float, y: Float) { if (id == dragId && dragRow >= 0) apply(dragRow, x) }
    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y); if (id == dragId) { dragRow = -1; dragId = -1; eng.saves.saveSettings(eng.settings) } }
    override fun onBack(): Boolean { eng.applySettings(); return false }
}

// ===================================================================================== About
class AboutScreen : Screen() {
    private val btns = BtnGroup()
    override fun onEnter() { btns.add(backBtn(this) { eng.pop() }) }

    override fun render(g: Gfx) {
        g.vgrad(0f, 0f, g.width, g.height, Col.hex(0x0E1219), Col.hex(0x06070B))
        Ui.title(g, "درباره بازی", g.width / 2, 62f, 34f)
        val x = g.width / 2 - 340f
        Ui.panel(g, x, 90f, 680f, 400f)
        var y = 108f
        y += Ui.paragraph(g, "آخرین شاهد (THE LAST WITNESS) — فصل اول: پرونده خاموش", x + 660f, y, 620f, 20f, UiCol.GOLD, bold = true)
        y += 6f
        y += Ui.paragraph(g, "بازی جنایی، معمایی و داستان‌محور در قزوین سال ۱۳۸۷. تو آرش نادری هستی، کارآگاهی ۲۷ ساله که با یک پروندهٔ «مرده» روبه‌رو می‌شود و ردّ حقیقتی را می‌گیرد که کسی نمی‌خواهد پیدا شود.", x + 660f, y, 620f, 16.5f, UiCol.TEXT)
        y += 8f
        y += Ui.paragraph(g, "۱۵ مرحله • بازجویی و مواجهه با تناقض • دفترچهٔ تحقیقات • ارتباط مدارک • معماهای منطقی • تصمیم‌های مهم • کاملاً آفلاین.", x + 660f, y, 620f, 16.5f, UiCol.DIM)
        y += 8f
        y += Ui.paragraph(g, "توجه: این اثر صرفاً از یک رویداد واقعی الهام اولیه گرفته است. تمام شخصیت‌ها، نام‌ها، گفتگوها، سرنخ‌ها و روابط داستانی کاملاً تخیلی‌اند و ادعای بازسازی هیچ پروندهٔ واقعی را ندارند.", x + 660f, y, 620f, 15.5f, UiCol.RED)
        y += 8f
        y += Ui.paragraph(g, "فناوری: Kotlin بومی • رندر پیکسل‌آرت نرم‌افزاری با نورپردازی پویا • صدا و موسیقی تولیدشده با کد • فونت وزیرمتن (OFL).", x + 660f, y, 620f, 15f, UiCol.DIM)
        btns.draw(g)
    }

    override fun down(id: Int, x: Float, y: Float) { btns.down(id, x, y) }
    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y) }
}

// ===================================================================================== Pause
class PauseScreen(private val play: PlayScreen) : Screen() {
    override val opaque = false
    private val btns = BtnGroup()

    override fun onEnter() {
        val w = eng.uw; val bw = 340f; val x = w / 2 - bw / 2
        var y = 120f
        fun add(label: String, t: () -> Unit) { btns.add(Btn(x, y, bw, 44f, label, size = 18f, onTap = t)); y += 52f }
        add("ادامه") { eng.pop() }
        add("دفترچه تحقیقات") { eng.push(NotebookScreen()) }
        add("مدارک") { eng.push(EvidenceScreen()) }
        add("ذخیرهٔ بازی") { eng.manualSave() }
        add("تنظیمات") { eng.push(SettingsScreen()) }
        add("انتخاب مرحله") { eng.push(LevelSelectScreen(false)) }
        add("منوی اصلی") { eng.autosave(); eng.toTitle() }
    }

    override fun render(g: Gfx) {
        g.rect(0f, 0f, g.width, g.height, Col.withA(0x000000, 170))
        Ui.panel(g, g.width / 2 - 200f, 62f, 400f, 420f)
        Ui.title(g, "توقف", g.width / 2, 104f, 34f)
        btns.draw(g)
    }

    override fun down(id: Int, x: Float, y: Float) { btns.down(id, x, y) }
    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y) }
    override fun onBack(): Boolean { eng.pop(); return true }
}

// ===================================================================================== Cinematic card
class CardScreen(private val title: String, private val sub: String, private val lines: List<String>, private val auto: Boolean, private val onDone: () -> Unit) : Screen() {
    private var t = 0f
    private var finished = false
    private val total: Float get() = if (lines.isEmpty()) 2.6f else 1.4f + lines.size * 1.7f + 0.8f

    override fun update(dt: Float) {
        t += dt
        if (auto && lines.isEmpty() && t > total && !finished) { finished = true; onDone() }
    }

    override fun render(g: Gfx) {
        g.vgrad(0f, 0f, g.width, g.height, Col.hex(0x0B0E15), Col.hex(0x020305))
        for (i in 0 until 60) {
            val x = (i * 97 + (eng.time * (40 + i % 7 * 9)).toInt()) % g.width.toInt()
            val y = (i * 53 + (eng.time * (260 + i % 5 * 40)).toInt()) % g.height.toInt()
            g.line(x.toFloat(), y.toFloat(), x - 2f, y + 12f, 1f, Col.withA(0x9ABCE0, 22))
        }
        val a0 = (t / 0.9f).coerceIn(0f, 1f)
        g.rect(g.width / 2 - 120f, 112f, 240f, 1.5f, Col.withAf(0xD9A441, a0))
        g.text(title, g.width / 2, 100f, 34f, Col.withAf(0xD9A441, a0), Align.CENTER, true)
        g.text(sub, g.width / 2, 142f, 16f, Col.withAf(0x8C92A0, a0), Align.CENTER)
        var y = 196f
        for ((i, l) in lines.withIndex()) {
            val a = ((t - 1.4f - i * 1.7f) / 0.9f).coerceIn(0f, 1f)
            if (a <= 0f) { y += 52f; continue }
            val h = Ui.paragraphCentered(g, l, g.width / 2, y + (1f - a) * 8f, g.width - 220f, 21f, Col.withAf(0xE8E2D0, a))
            y += max(h, 30f) + 18f
        }
        g.rect(0f, 0f, g.width, 36f, 0xFF000000.toInt()); g.rect(0f, g.height - 36f, g.width, 36f, 0xFF000000.toInt())
        if (t > total && !auto || (t > total && lines.isNotEmpty())) {
            val a = 0.5f + 0.5f * sin(eng.time * 3f)
            g.text("برای ادامه لمس کنید", g.width / 2, g.height - 54f, 15f, Col.withAf(0x8C92A0, a), Align.CENTER)
        }
    }

    override fun down(id: Int, x: Float, y: Float) {
        if (finished) return
        if (t < total) { t = total; return }
        finished = true; onDone()
    }

    override fun key(code: String, down: Boolean) { if (down && (code == "enter" || code == "space" || code == "e")) down(0, 0f, 0f) }
    override fun onBack(): Boolean { if (!finished && t >= total) { finished = true; onDone() } else t = total; return true }
}

// ===================================================================================== Dialogue
class DialogueScreen(private val d: Dialogue, private val onDone: () -> Unit) : Screen() {
    override val opaque = false
    private lateinit var runner: DialogueRunner
    private var shown = 0f
    private var enteredId: String? = null
    private val btns = BtnGroup()
    private var finished = false

    override fun onEnter() { runner = DialogueRunner(d) { eng.state.has(it) }; enter() }

    private fun enter() {
        val l = runner.current
        if (l == null) { finish(); return }
        shown = 0f; enteredId = l.id
        for (f in l.flags) eng.setFlag(f)
        for (e in l.give) eng.giveEvidence(e)
        eng.speaker = if (l.who == "narr") null else l.who
        btns.clear()
        eng.audio.sfx("type")
    }

    private fun finish() { if (finished) return; finished = true; eng.speaker = null; eng.pop(); onDone() }

    override fun update(dt: Float) {
        val l = runner.current ?: return
        eng.speaker = if (l.who == "narr") null else l.who
        val before = shown.toInt()
        shown += dt * 55f
        if (shown.toInt() / 6 != before / 6 && shown < l.text.length) eng.audio.sfx("type")
    }

    private fun buildChoices(w: Float, panelTop: Float) {
        btns.clear()
        val ch = runner.visibleChoices()
        val bw = min(w - 90f, 880f)
        var y = panelTop - 10f
        for ((i, c) in ch.withIndex().reversed()) {
            y -= 50f
            btns.add(Btn(w - 40f - bw, y, bw, 44f, c.text, size = 16f) { eng.audio.sfx("click"); runner.choose(i); enter() })
        }
    }

    override fun render(g: Gfx) {
        val l = runner.current ?: return
        val w = g.width; val h = g.height
        val px = 34f; val pw = w - 68f; val ph = 160f; val py = h - ph - 18f
        g.vgrad(0f, py - 90f, w, h - py + 90f, Col.withA(0x000000, 0), Col.withA(0x000000, 190))
        Ui.panel(g, px, py, pw, ph)
        val narr = l.who == "narr"
        val look = Looks.get(l.who)
        var textRight = px + pw - 22f
        var textW = pw - 44f
        if (!narr) {
            val pc = CharacterRenderer.portrait(look)
            g.roundRect(px + pw - 142f, py - 22f, 126f, 140f, 8f, UiCol.PANEL2)
            g.image(pc.px, pc.w, pc.h, px + pw - 139f, py - 19f, 120f, 132f)
            g.strokeRoundRect(px + pw - 142f, py - 22f, 126f, 140f, 8f, 2f, UiCol.GOLD)
            textRight = px + pw - 158f; textW = pw - 190f
            g.text(look.name, textRight, py + 28f, 19f, UiCol.GOLD, Align.RIGHT, true)
        }
        val full = l.text
        val cut = min(full.length, shown.toInt())
        val lines = wrapText(g, full, 18.5f, textW)
        var remain = cut
        var y = py + (if (narr) 38f else 60f)
        for (ln in lines) {
            if (remain <= 0) break
            val part = if (remain >= ln.length) ln else ln.substring(0, remain)
            // reveal by characters: draw the full line faded when partially shown to keep RTL shaping stable
            g.text(part, textRight, y, 18.5f, if (narr) UiCol.DIM else UiCol.TEXT, Align.RIGHT)
            remain -= ln.length + 1
            y += 29f
        }
        val done = shown >= full.length
        if (done) {
            if (l.choices.isNotEmpty() && btns.list.isEmpty()) buildChoices(w, py)
            if (l.choices.isEmpty()) {
                val a = 0.5f + 0.5f * sin(eng.time * 5f)
                g.text("ادامه  ‹", px + 26f, py + ph - 16f, 15f, Col.withAf(0xD9A441, a))
            }
        }
        btns.draw(g)
    }

    override fun down(id: Int, x: Float, y: Float) {
        val l = runner.current ?: return
        if (btns.down(id, x, y)) return
        if (shown < l.text.length) { shown = l.text.length.toFloat(); return }
        if (l.choices.isEmpty()) { runner.advance(); enter() }
    }

    override fun up(id: Int, x: Float, y: Float) { btns.up(id, x, y) }
    override fun key(code: String, down: Boolean) { if (down && (code == "enter" || code == "space" || code == "e")) down(0, -1f, -1f) }
    override fun onBack(): Boolean { return true }
}
