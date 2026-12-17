package com.lastwitness.levels

/** The complete Chapter One campaign: exactly 15 levels. */
object Campaign {
    val levels: List<LevelDef> = listOf(
        Levels1.l1, Levels1.l2, Levels1.l3, Levels1.l4, Levels1.l5,
        Levels2.l6, Levels2.l7, Levels2.l8, Levels2.l9, Levels2.l10,
        Levels3.l11, Levels3.l12, Levels3.l13, Levels3.l14, Levels3.l15
    )
    val count: Int get() = levels.size
    fun level(n: Int): LevelDef = levels[(n - 1).coerceIn(0, levels.size - 1)]
}
