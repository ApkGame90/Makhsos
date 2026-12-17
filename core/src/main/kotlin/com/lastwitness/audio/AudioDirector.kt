package com.lastwitness.audio

import com.lastwitness.core.AudioBackend
import com.lastwitness.save.Settings

/** Game-facing audio API: music, ambience loops and one-shot effects, all respecting [Settings]. */
class AudioDirector(private val backend: AudioBackend, private val settings: Settings) {
    @Volatile private var ready = false
    private var musicId: String? = null
    private var ambience: List<String> = emptyList()
    private val loopVol = mapOf("rainloop" to 0.55f, "windloop" to 0.35f, "streetloop" to 0.5f, "officeloop" to 0.6f, "roomloop" to 0.6f)
    private val sfxVol = mapOf("step" to 0.35f, "step2" to 0.35f, "door" to 0.8f, "drawer" to 0.7f, "paper" to 0.7f, "pickup" to 0.7f, "discover" to 0.9f, "click" to 0.5f, "error" to 0.5f, "ring" to 0.7f, "type" to 0.3f)

    /** Generates all audio on a background thread so start-up stays fast. */
    fun init() {
        Thread {
            try {
                for (m in Synth.musicIds) backend.load("m_$m", Synth.music(m), Synth.RATE)
                for (s in Synth.sfxIds) backend.load(s, Synth.sfx(s), Synth.RATE)
                for (l in Synth.loopIds) backend.load(l, Synth.sfx(l), Synth.RATE)
                ready = true
                refresh()
            } catch (e: Throwable) { /* audio is optional */ }
        }.also { it.isDaemon = true }.start()
    }

    fun sfx(id: String) {
        if (!ready || !settings.sfxOn) return
        backend.play(id, (sfxVol[id] ?: 0.6f) * settings.sfx)
    }

    fun music(id: String?) {
        if (musicId == id) return
        musicId?.let { backend.stop("m_$it") }
        musicId = id
        refresh()
    }

    fun ambience(ids: List<String>) {
        ambience.filter { it !in ids }.forEach { backend.stop(it) }
        ambience = ids
        refresh()
    }

    /** Re-applies volumes and on/off switches after a settings change or when loading finishes. */
    fun refresh() {
        if (!ready) return
        val m = musicId
        for (id in Synth.musicIds) if (id != m) backend.stop("m_$id")
        if (m != null) {
            if (settings.musicOn && settings.music > 0.01f) { backend.loop("m_$m", settings.music * 0.55f); backend.setVolume("m_$m", settings.music * 0.55f) } else backend.stop("m_$m")
        }
        for (id in Synth.loopIds) {
            if (id in ambience && settings.sfxOn && settings.sfx > 0.01f) { backend.loop(id, (loopVol[id] ?: 0.5f) * settings.sfx) ; backend.setVolume(id, (loopVol[id] ?: 0.5f) * settings.sfx) } else backend.stop(id)
        }
    }

    fun pause() = backend.pauseAll()
    fun resume() = backend.resumeAll()
    fun release() = backend.release()
}
