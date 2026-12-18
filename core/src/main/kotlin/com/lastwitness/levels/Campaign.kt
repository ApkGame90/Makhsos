package com.lastwitness.levels

/** Complete two-chapter campaign: 30 playable levels. */
object Campaign {
    val levels: List<LevelDef> = listOf(
        Levels1.l1, Levels1.l2, Levels1.l3, Levels1.l4, Levels1.l5,
        Levels2.l6, Levels2.l7, Levels2.l8, Levels2.l9, Levels2.l10,
        Levels3.l11, Levels3.l12, Levels3.l13, Levels3.l14, Levels3.l15,
        Levels4.l16, Levels4.l17, Levels4.l18, Levels4.l19, Levels4.l20,
        Levels4.l21, Levels4.l22, Levels4.l23, Levels4.l24, Levels4.l25,
        Levels4.l26, Levels4.l27, Levels4.l28, Levels4.l29, Levels4.l30
    )
    val count: Int get() = levels.size
    fun level(n: Int): LevelDef = levels[(n - 1).coerceIn(0, levels.size - 1)]
    fun chapter(n: Int): List<LevelDef> = when (n) {
        1 -> levels.filter { it.id in 1..15 }
        2 -> levels.filter { it.id in 16..30 }
        else -> emptyList()
    }
}
