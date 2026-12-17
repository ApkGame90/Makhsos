package com.lastwitness.dialogue

/** A player reply. [requires] hides the choice until a flag is set; [flag] records the decision. */
class Choice(val text: String, val next: String?, val flag: String? = null, val requires: String? = null)

/**
 * One dialogue node. [who] is a character look id ("arash", "fazeli"...) or "narr" for narration.
 * Entering the node applies [flags] and grants [give] evidence.
 */
class Line(
    val id: String,
    val who: String,
    val text: String,
    val next: String? = null,
    val choices: List<Choice> = emptyList(),
    val flags: List<String> = emptyList(),
    val give: List<String> = emptyList()
)

class Dialogue(val id: String, val start: String, val lines: Map<String, Line>)

fun c(text: String, next: String?, flag: String? = null, requires: String? = null) = Choice(text, next, flag, requires)

class DlgB(private val id: String) {
    private val lines = LinkedHashMap<String, Line>()

    fun say(label: String, who: String, text: String, next: String? = null, flags: List<String> = emptyList(), give: List<String> = emptyList()) {
        lines[label] = Line(label, who, text, next, emptyList(), flags, give)
    }

    fun ask(label: String, who: String, text: String, vararg choices: Choice) {
        lines[label] = Line(label, who, text, null, choices.toList())
    }

    /** Linear run of lines written as "who|text"; nodes are named prefix0, prefix1, ... and the last links to [then]. */
    fun seq(prefix: String, then: String?, vararg items: String) {
        for ((i, it) in items.withIndex()) {
            val sep = it.indexOf('|')
            val who = it.substring(0, sep); val text = it.substring(sep + 1)
            val next = if (i == items.size - 1) then else prefix + (i + 1)
            lines[prefix + i] = Line(prefix + i, who, text, next)
        }
    }

    fun build(): Dialogue = Dialogue(id, lines.keys.first(), lines)
}

fun dlg(id: String, f: DlgB.() -> Unit): Dialogue = DlgB(id).apply(f).build()

/** Plays a [Dialogue] by walking its nodes. UI-agnostic so it can be unit-tested. */
class DialogueRunner(val d: Dialogue, private val has: (String) -> Boolean) {
    var current: Line? = d.lines[d.start]
    val finished: Boolean get() = current == null

    fun visibleChoices(): List<Choice> = current?.choices?.filter { it.requires == null || has(it.requires) } ?: emptyList()

    /** Advance after a plain line (no choices). */
    fun advance() {
        val l = current ?: return
        current = if (l.next == null) null else d.lines[l.next]
    }

    fun choose(i: Int) {
        val ch = visibleChoices().getOrNull(i) ?: return
        current = if (ch.next == null) null else d.lines[ch.next]
    }
}
