package com.lastwitness.investigation

/** A claim made by a witness. It becomes a contradiction when confronted with [contradict] evidence. */
class Statement(
    val id: String, val text: String, val contradict: String? = null,
    val reaction: String = "", val flag: String? = null
)

/** A question in an interrogation. [tone] is shown to the player; [delta] changes the subject's openness. */
class Question(
    val id: String, val tone: String, val text: String, val answer: String,
    val reveals: String? = null, val delta: Int = 0, val minOpen: Int = 0
)

class Interrogation(
    val id: String, val subject: String, val title: String, val intro: String,
    val openStart: Int, val usesOpenness: Boolean,
    val statements: List<Statement>, val questions: List<Question>,
    val doneFlag: String, val needed: Int, val doneText: String, val shutdownText: String = "..."
)

/**
 * Runtime state for one interrogation session. Pure logic: [ask] reveals statements,
 * [confront] checks a statement against an evidence item.
 */
class InterrogationState(val def: Interrogation) {
    var openness = def.openStart
    val asked = HashSet<String>()
    val revealed = ArrayList<String>()
    val found = HashSet<String>()
    var lastReply: String = def.intro
    var lastSpeakerIsSubject = true

    val done: Boolean get() = found.size >= def.needed
    val shutdown: Boolean get() = def.usesOpenness && openness <= 0

    fun canAsk(q: Question): Boolean = !shutdown && (!def.usesOpenness || openness >= q.minOpen)

    fun ask(q: Question): String {
        if (!canAsk(q)) { lastReply = if (shutdown) def.shutdownText else "او هنوز آمادهٔ پاسخ به این پرسش نیست."; return lastReply }
        asked.add(q.id)
        if (def.usesOpenness) openness = (openness + q.delta).coerceIn(0, 6)
        if (q.reveals != null && q.reveals !in revealed) revealed.add(q.reveals)
        lastReply = if (shutdown) def.shutdownText else q.answer
        return lastReply
    }

    /** Returns the matching statement if [evidenceId] contradicts [statementId]; null otherwise. */
    fun confront(statementId: String, evidenceId: String): Statement? {
        val s = def.statements.firstOrNull { it.id == statementId } ?: return null
        if (s.contradict == evidenceId) {
            found.add(s.id)
            if (def.usesOpenness) openness = (openness + 1).coerceIn(0, 6)
            lastReply = s.reaction
            return s
        }
        lastReply = "این مدرک با گفتهٔ او ارتباطی ندارد. او خونسرد می‌ماند."
        if (def.usesOpenness) openness = (openness - 1).coerceIn(0, 6)
        return null
    }
}

/** Logic/environment puzzle. type: "code" (digits), "order" (sequence of option indices), "choice" (one option). */
class Puzzle(
    val id: String, val type: String, val title: String, val prompt: String, val hint: String,
    val answer: String, val options: List<String> = emptyList(), val solvedText: String = "",
    val flags: List<String> = emptyList()
) {
    fun check(input: String): Boolean = input == answer
}

class Evidence(val id: String, val title: String, val desc: String, val icon: String, val level: Int)

/** A discovered relationship between two evidence items. */
class Link(val a: String, val b: String, val insight: String, val flag: String, val theory: String? = null)

class Person(val id: String, val name: String, val role: String, val desc: String, val flag: String)
class Theory(val id: String, val text: String, val flag: String)
