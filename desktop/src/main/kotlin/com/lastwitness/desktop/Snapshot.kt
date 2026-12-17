package com.lastwitness.desktop

import com.lastwitness.core.PlatformServices
import com.lastwitness.dialogue.Dialogues
import com.lastwitness.engine.Engine
import com.lastwitness.investigation.Cases
import com.lastwitness.levels.Campaign
import com.lastwitness.ui.DialogueScreen
import com.lastwitness.ui.EvidenceScreen
import com.lastwitness.ui.InterrogationScreen
import com.lastwitness.ui.LevelSelectScreen
import com.lastwitness.ui.NotebookScreen
import com.lastwitness.ui.PuzzleScreen
import com.lastwitness.ui.SettingsScreen
import com.lastwitness.ui.AboutScreen
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/** Headless QA tool: renders levels and UI screens to PNG files using the real game code. */
object Snapshot {
    private const val W = 1280
    private const val H = 720

    @JvmStatic
    fun main(args: Array<String>) {
        System.setProperty("java.awt.headless", "true")
        val out = File(args.getOrElse(0) { "/tmp/shots" }); out.mkdirs()
        val what = args.getOrElse(1) { "all" }
        val tmp = File.createTempFile("lwx", "dir"); tmp.delete()
        val eng = Engine(PlatformServices(FileStorage(tmp), NullAudio(), exit = {}))
        eng.settings.quality = 2
        eng.resize(W.toFloat(), H.toFloat())
        eng.init()
        val gfx = JavaGfx(W.toFloat(), H.toFloat())
        fun shot(name: String, frames: Int = 1) {
            var img = BufferedImage(W, H, BufferedImage.TYPE_INT_RGB)
            for (i in 0 until frames) {
                eng.update(1f / 30f)
                if (i == frames - 1) {
                    val g = img.createGraphics(); gfx.begin(g); eng.render(gfx); g.dispose()
                }
            }
            ImageIO.write(img, "png", File(out, "$name.png"))
        }
        fun settle(n: Int = 60) { for (i in 0 until n) eng.update(1f / 30f) }

        if (what == "all" || what == "ui") {
            shot("00_title", 90)
            eng.push(LevelSelectScreen(false)); shot("01_levelselect")
            eng.pop(); eng.push(SettingsScreen()); shot("02_settings"); eng.pop()
            eng.push(AboutScreen()); shot("03_about"); eng.pop()
        }
        if (what == "all" || what == "levels") {
            for (n in 1..15) {
                eng.state = com.lastwitness.game.GameState()
                eng.state.flag("intro:$n")
                // give plausible progress so hidden items show
                for (f in listOf("l6_hint", "l5_scraps", "l14_message", "l15_hatch")) if (n >= 5) eng.state.flag(f)
                eng.startLevel(n)
                settle(160)
                shot("L%02d".format(n), 25)
                // walk right a bit
            }
        }
        if (what == "all" || what == "screens") {
            eng.state = com.lastwitness.game.GameState()
            for (e in listOf("e_file", "e_report", "e_teacups", "e_receipt", "e_note", "e_key", "e_photo", "e_phonelog", "e_lighter")) eng.state.addEvidence(e)
            eng.state.flag("met_fazeli"); eng.state.flag("met_mahdavi"); eng.state.flag("lk_guest"); eng.state.flag("lk:lk_guest")
            eng.state.unlocked = 6; eng.state.completed.addAll(listOf(1, 2, 3, 4, 5))
            eng.state.note("مدرک: دو فنجان چای"); eng.state.note("هدف: بررسی خانه")
            eng.startLevel(1); settle(60)
            eng.state.flag("intro:1"); settle(120)
            eng.push(DialogueScreen(Dialogues.get("d_l1_fazeli")!!) {}); shot("S01_dialogue", 60)
            eng.pop(); eng.push(EvidenceScreen()); shot("S02_evidence")
            eng.pop(); eng.push(NotebookScreen()); shot("S03_notebook")
            eng.pop(); eng.push(PuzzleScreen(Cases.puzzle("pz_drawer")!!) {}); shot("S04_puzzle_code")
            eng.pop(); eng.push(PuzzleScreen(Cases.puzzle("pz_calls")!!) {}); shot("S05_puzzle_order")
            eng.pop(); eng.push(InterrogationScreen(Cases.interrogation("int_mehri")!!) {}); shot("S06_interrogation")
            eng.pop(); eng.push(DialogueScreen(Dialogues.get("d_l15_nasrin")!!) {}); shot("S07_dialogue2", 40)
        }
        println("snapshots written to $out")
        System.exit(0)
    }
}
