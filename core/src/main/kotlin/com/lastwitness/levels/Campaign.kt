package com.lastwitness.levels

/** Standalone sequel campaign: 15 missions continuing the original story (story beats 16–30). */
object Campaign {
    val levels: List<LevelDef> = listOf(
        Levels4.l16, Levels4.l17, Levels4.l18, Levels4.l19, Levels4.l20,
        Levels4.l21, Levels4.l22, Levels4.l23, Levels4.l24, Levels4.l25,
        Levels4.l26, Levels4.l27, Levels4.l28, Levels4.l29, Levels4.l30
    )
    val count: Int get() = levels.size
    fun level(n: Int): LevelDef = levels[(n - 1).coerceIn(0, levels.size - 1)]
    fun chapter(n: Int): List<LevelDef> = if (n == 2 || n == 1) levels else emptyList()
}
