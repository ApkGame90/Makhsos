package com.lastwitness

import com.lastwitness.dialogue.Dialogue
import com.lastwitness.dialogue.DialogueRunner
import com.lastwitness.dialogue.Dialogues
import com.lastwitness.evidence.EvidenceDb
import com.lastwitness.game.GameState
import com.lastwitness.investigation.Cases
import com.lastwitness.investigation.InterrogationState
import com.lastwitness.levels.Campaign
import com.lastwitness.save.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CampaignTest {
    @Test fun hasExactlyFifteenLevels() {
        assertEquals(30, Campaign.count)
        assertEquals((1..30).toList(), Campaign.levels.map { it.id })
        assertEquals(30, Campaign.levels.map { it.title }.toSet().size, "level titles must be unique")
    }

    @Test fun referencesAreValid() {
        for (l in Campaign.levels) {
            assertTrue(l.objectives.isNotEmpty(), "level ${l.id} has objectives")
            assertTrue(l.exitX < l.width && l.spawnX < l.width)
            for (h in l.hotspots) {
                assertTrue(h.x in 20 until l.width - 20, "hotspot ${h.id} inside level ${l.id}")
                h.evidence.forEach { assertNotNull(EvidenceDb.get(it), "evidence $it") }
                h.puzzle?.let { pz -> assertNotNull(Cases.puzzle(pz), "puzzle $pz") }
                h.dialogue?.let { assertNotNull(Dialogues.get(it), "dialogue $it") }
                h.interrogation?.let { assertNotNull(Cases.interrogation(it), "interrogation $it") }
                if (h.npc == null && h.dialogue == null && h.interrogation == null && h.puzzle == null) assertTrue(h.text.isNotBlank(), "hotspot ${h.id} needs text")
            }
        }
        for (d in Dialogues.all) for (line in d.lines.values) {
            line.next?.let { assertTrue(it in d.lines, "dialogue ${d.id}: missing ${it}") }
            line.choices.forEach { c -> c.next?.let { assertTrue(it in d.lines, "dialogue ${d.id}: missing $it") } }
            line.give.forEach { assertNotNull(EvidenceDb.get(it)) }
        }
        for (e in EvidenceDb.links) { assertNotNull(EvidenceDb.get(e.a)); assertNotNull(EvidenceDb.get(e.b)) }
        assertTrue(EvidenceDb.items.all { it.desc.isNotBlank() })
    }

    /** All possible (flags, evidence) outcomes along every path of a dialogue. */
    private fun paths(d: Dialogue, has: (String) -> Boolean): List<Pair<Set<String>, Set<String>>> {
        val out = ArrayList<Pair<Set<String>, Set<String>>>()
        fun walk(id: String?, visited: Set<String>, fl: Set<String>, ev: Set<String>) {
            if (id == null) { out.add(fl to ev); return }
            if (id in visited) return
            val l = d.lines.getValue(id)
            val f2 = fl + l.flags; val e2 = ev + l.give
            if (l.choices.isNotEmpty()) for (c in l.choices) {
                walk(c.next, visited + id, f2 + listOfNotNull(c.flag), e2)
            } else walk(l.next, visited + id, f2, e2)
        }
        walk(d.start, emptySet(), emptySet(), emptySet())
        return out
    }

    @Test fun fullPlaythroughCompletesEveryLevel() {
        val st = GameState()
        for (level in Campaign.levels) {
            var changed = true
            var guard = 0
            while (changed && guard++ < 50) {
                changed = false
                fun setF(f: String) { if (st.flag(f)) changed = true }
                fun give(e: String) { if (st.addEvidence(e)) changed = true }
                for (h in level.hotspots) {
                    if (!st.has(h.showIf)) continue
                    if (h.requires != null && !st.has(h.requires)) continue
                    if (st.has("hs:" + h.id)) continue
                    var ok = true
                    if (h.puzzle != null) {
                        val pz = Cases.puzzle(h.puzzle!!)!!
                        pz.flags.forEach { setF(it) }
                    }
                    if (h.interrogation != null) {
                        val def = Cases.interrogation(h.interrogation!!)!!
                        val s = InterrogationState(def)
                        repeat(3) { for (q in def.questions.sortedBy { -it.delta }) if (s.canAsk(q)) s.ask(q) }
                        for (stt in def.statements) if (stt.id in s.revealed && stt.contradict != null && st.hasEvidence(stt.contradict!!)) s.confront(stt.id, stt.contradict!!)
                        ok = s.done
                        if (ok) setF(def.doneFlag)
                    }
                    if (h.dialogue != null) {
                        val d = Dialogues.get(h.dialogue!!)!!
                        val ps = paths(d) { true }
                        val good = ps.filter { (fl, _) -> h.flags.all { it in fl || st.has(it) } }
                        assertTrue(good.isNotEmpty(), "dialogue ${d.id}: some path must complete ${h.flags}")
                        val (fl, ev) = good.first()
                        fl.forEach { setF(it) }; ev.forEach { give(it) }
                    }
                    if (ok) { setF("hs:" + h.id); h.evidence.forEach { give(it) }; h.flags.forEach { setF(it) } }
                }
                for (l in EvidenceDb.links) if (st.hasEvidence(l.a) && st.hasEvidence(l.b)) setF(l.flag)
            }
            for (o in level.objectives) assertTrue(st.has(o.flag), "level ${level.id}: objective '${o.flag}' unreachable")
            st.completeLevel(level.id, Campaign.count)
        }
        assertEquals(30, st.completed.size)
        assertTrue(st.hasEvidence("e_tape_full"))
        assertTrue(EvidenceDb.theories.all { st.has(it.flag) }, "all theories reachable")
    }

    @Test fun puzzlesHaveSolutions() {
        for (p in Cases.puzzles) {
            when (p.type) {
                "code" -> assertTrue(p.answer.length == 4 && p.answer.all { it.isDigit() })
                "order" -> { assertEquals(p.options.size, p.answer.split(",").size); assertEquals(p.options.indices.toSet(), p.answer.split(",").map { it.toInt() }.toSet()) }
                "choice" -> assertTrue(p.answer.toInt() in p.options.indices)
            }
            assertTrue(p.check(p.answer))
            assertTrue(!p.check("zzz"))
        }
    }

    @Test fun interrogationRules() {
        val def = Cases.interrogation("int_mehri")!!
        val s = InterrogationState(def)
        // pressure shuts her down
        s.ask(def.questions.first { it.tone == "فشار" }); s.ask(def.questions.first { it.tone == "فشار" })
        assertTrue(s.shutdown)
        // wrong evidence does not count
        val s2 = InterrogationState(def)
        s2.ask(def.questions[0])
        assertEquals(null, s2.confront("m1", "e_cassette_a"))
        assertTrue(s2.confront("m1", "e_sharifi_file") != null)
    }

    @Test fun saveRoundTrip() {
        val a = GameState()
        a.flag("x"); a.flag("l2_tea"); a.addEvidence("e_file"); a.completeLevel(1, 15); a.note("یادداشت"); a.playerX = 123; a.playSeconds = 77
        val b = GameState.parse(a.serialize())!!
        assertEquals(a.flags, b.flags); assertEquals(a.evidence, b.evidence); assertEquals(2, b.unlocked); assertEquals(listOf("یادداشت"), b.log); assertEquals(77, b.playSeconds)
        val s = Settings(); s.quality = 1; s.leftHanded = true; s.controlScale = 1.2f
        val t = Settings(); t.parse(s.serialize())
        assertEquals(1, t.quality); assertTrue(t.leftHanded); assertEquals(1.2f, t.controlScale)
        assertEquals(null, GameState.parse("garbage"))
    }

    @Test fun dialogueRunnerBranches() {
        val d = Dialogues.get("d_l1_fazeli")!!
        val r = DialogueRunner(d) { true }
        var n = 0
        while (r.visibleChoices().isEmpty() && !r.finished && n++ < 20) r.advance()
        assertEquals(2, r.visibleChoices().size)
        r.choose(0); r.advance(); r.advance(); assertTrue(r.finished)
    }
}
