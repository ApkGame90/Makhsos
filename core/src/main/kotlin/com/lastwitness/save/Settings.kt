package com.lastwitness.save

import com.lastwitness.core.Storage
import com.lastwitness.game.GameState

/** User settings: audio, graphics quality and configurable touch controls. */
class Settings {
    var musicOn = true
    var sfxOn = true
    var music = 0.7f
    var sfx = 0.85f
    var quality = 2            // 0 low, 1 medium, 2 high
    var controlScale = 1.0f    // size of on-screen buttons
    var joyOpacity = 0.65f
    var leftHanded = false
    var floatingJoystick = false
    var hints = true

    fun serialize(): String =
        "musicOn=$musicOn\nsfxOn=$sfxOn\nmusic=$music\nsfx=$sfx\nquality=$quality\ncontrolScale=$controlScale\n" +
            "joyOpacity=$joyOpacity\nleftHanded=$leftHanded\nfloatingJoystick=$floatingJoystick\nhints=$hints\n"

    fun parse(text: String?) {
        if (text == null) return
        for (line in text.split("\n")) {
            val i = line.indexOf('='); if (i <= 0) continue
            val k = line.substring(0, i); val v = line.substring(i + 1)
            try {
                when (k) {
                    "musicOn" -> musicOn = v.toBoolean(); "sfxOn" -> sfxOn = v.toBoolean()
                    "music" -> music = v.toFloat().coerceIn(0f, 1f); "sfx" -> sfx = v.toFloat().coerceIn(0f, 1f)
                    "quality" -> quality = v.toInt().coerceIn(0, 2)
                    "controlScale" -> controlScale = v.toFloat().coerceIn(0.7f, 1.5f)
                    "joyOpacity" -> joyOpacity = v.toFloat().coerceIn(0.2f, 1f)
                    "leftHanded" -> leftHanded = v.toBoolean(); "floatingJoystick" -> floatingJoystick = v.toBoolean()
                    "hints" -> hints = v.toBoolean()
                }
            } catch (e: Exception) { /* ignore corrupt entry */ }
        }
    }
}

/** Auto-save and manual-save slots plus settings persistence on top of a platform [Storage]. */
class SaveManager(private val storage: Storage) {
    fun saveGame(state: GameState, slot: String) {
        state.savedAt = System.currentTimeMillis()
        try { storage.write("slot_$slot.sav", state.serialize()) } catch (e: Exception) { /* storage may be unavailable */ }
    }

    fun load(slot: String): GameState? = try { GameState.parse(storage.read("slot_$slot.sav")) } catch (e: Exception) { null }

    /** Most recently written of the auto and manual slots. */
    fun latest(): GameState? {
        val a = load("auto"); val m = load("manual")
        return if (a == null) m else if (m == null) a else if (m.savedAt > a.savedAt) m else a
    }

    fun hasSave(): Boolean = latest() != null

    fun saveSettings(s: Settings) { try { storage.write("settings.cfg", s.serialize()) } catch (e: Exception) { } }
    fun loadSettings(): Settings = Settings().also { it.parse(try { storage.read("settings.cfg") } catch (e: Exception) { null }) }
}
