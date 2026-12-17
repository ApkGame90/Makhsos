package com.lastwitness.game

/** All persistent campaign progress: flags, collected evidence, completed levels and notes. */
class GameState {
    val flags = LinkedHashSet<String>()
    val evidence = ArrayList<String>()
    val completed = HashSet<Int>()
    val log = ArrayList<String>()
    var unlocked = 1
    var currentLevel = 1
    var playerX = -1
    var playSeconds = 0L
    var savedAt = 0L

    fun has(f: String?): Boolean = f == null || f in flags
    fun flag(f: String): Boolean = flags.add(f)
    fun hasEvidence(id: String) = id in evidence
    fun addEvidence(id: String): Boolean { if (id in evidence) return false; evidence.add(id); flags.add("ev:$id"); return true }
    fun note(s: String) { if (s !in log) log.add(s) }

    fun completeLevel(n: Int, total: Int) {
        completed.add(n)
        if (n + 1 <= total && unlocked < n + 1) unlocked = n + 1
        currentLevel = minOf(n + 1, total)
        playerX = -1
    }

    fun serialize(): String {
        val sb = StringBuilder()
        sb.append("v=1\n")
        sb.append("ts=").append(savedAt).append('\n')
        sb.append("level=").append(currentLevel).append('\n')
        sb.append("x=").append(playerX).append('\n')
        sb.append("unlocked=").append(unlocked).append('\n')
        sb.append("done=").append(completed.joinToString(",")).append('\n')
        sb.append("play=").append(playSeconds).append('\n')
        sb.append("flags=").append(flags.joinToString("|")).append('\n')
        sb.append("evidence=").append(evidence.joinToString(",")).append('\n')
        for (l in log) sb.append("L=").append(l.replace("\n", " ")).append('\n')
        return sb.toString()
    }

    companion object {
        fun parse(text: String?): GameState? {
            if (text.isNullOrBlank() || !text.startsWith("v=1")) return null
            val s = GameState()
            try {
                for (line in text.split("\n")) {
                    val i = line.indexOf('=')
                    if (i <= 0) continue
                    val k = line.substring(0, i); val v = line.substring(i + 1)
                    when (k) {
                        "ts" -> s.savedAt = v.toLong()
                        "level" -> s.currentLevel = v.toInt()
                        "x" -> s.playerX = v.toInt()
                        "unlocked" -> s.unlocked = v.toInt()
                        "done" -> if (v.isNotEmpty()) v.split(",").forEach { s.completed.add(it.toInt()) }
                        "play" -> s.playSeconds = v.toLong()
                        "flags" -> if (v.isNotEmpty()) s.flags.addAll(v.split("|"))
                        "evidence" -> if (v.isNotEmpty()) s.evidence.addAll(v.split(","))
                        "L" -> s.log.add(v)
                    }
                }
            } catch (e: Exception) { return null }
            return s
        }
    }
}
