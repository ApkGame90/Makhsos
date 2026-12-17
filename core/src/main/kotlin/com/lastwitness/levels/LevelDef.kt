package com.lastwitness.levels

enum class Theme { POLICE, HOME, STREET, ALLEY, ABANDONED, WAREHOUSE, ARCHIVE, INTERROGATION, SHOP, OFFICE, CELLAR }
enum class Weather { NONE, RAIN, HEAVY_RAIN, FOG, DUST }

/** A mission goal; it is complete once [flag] is set in the game state. */
class Objective(val flag: String, val text: String)

/** Decorative prop. [front] props are drawn in front of characters. */
class PropDef(val kind: String, val x: Int, val v: Int = 0, val front: Boolean = false)

/**
 * Anything the player can interact with: furniture, evidence spots and characters.
 * Rewards (evidence/flags) are granted once; [requires] gates the interaction behind a flag,
 * [showIf] hides the hotspot until a flag is set.
 */
class Hotspot(
    val id: String,
    val x: Int,
    val kind: String,
    val label: String,
    val text: String = "",
    val evidence: List<String> = emptyList(),
    val flags: List<String> = emptyList(),
    val requires: String? = null,
    val lockedText: String = "",
    val showIf: String? = null,
    val puzzle: String? = null,
    val dialogue: String? = null,
    val interrogation: String? = null,
    val npc: String? = null,
    val anim: String = "examine",
    val sfx: String = "paper",
    val repeat: String = "",
    val v: Int = 0,
    val facing: Int = -1,
    val radius: Int = 30,
    val open: Boolean = false
)

class LevelDef(
    val id: Int,
    val title: String,
    val place: String,
    val time: String,
    val theme: Theme,
    val weather: Weather,
    val width: Int,
    val spawnX: Int,
    val exitX: Int,
    val exitLabel: String,
    val intro: List<String>,
    val outro: List<String>,
    val objectives: List<Objective>,
    val props: List<PropDef>,
    val hotspots: List<Hotspot>,
    val music: String = "noir",
    val ambience: String = "office",
    val tone: Int = 0,
    val ambient: Int? = null,
    val dark: Float = 1f,
    val exitDoor: Int = 0,
    val lights: List<LightDef> = emptyList()
)

class LightDef(val x: Int, val y: Int, val r: Int, val color: Int, val intensity: Float = 1f, val flicker: Float = 0f, val cone: Boolean = false)
