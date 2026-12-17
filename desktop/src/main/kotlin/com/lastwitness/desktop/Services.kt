package com.lastwitness.desktop

import com.lastwitness.core.AudioBackend
import com.lastwitness.core.Storage
import java.io.File
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl

/** Stores save files under the user's home directory. */
class FileStorage(private val dir: File) : Storage {
    init { dir.mkdirs() }
    override fun read(name: String): String? = try { File(dir, name).takeIf { it.exists() }?.readText(Charsets.UTF_8) } catch (e: Exception) { null }
    override fun write(name: String, data: String) { try { File(dir, name).writeText(data, Charsets.UTF_8) } catch (e: Exception) { } }
}

/** javax.sound based PCM playback. Fails silently on machines without audio devices. */
class JavaAudio : AudioBackend {
    private val clips = HashMap<String, Clip>()
    private val looping = HashSet<String>()

    @Synchronized
    override fun load(id: String, pcm: ShortArray, sampleRate: Int) {
        try {
            val bytes = ByteArray(pcm.size * 2)
            for (i in pcm.indices) { bytes[i * 2] = (pcm[i].toInt() and 0xFF).toByte(); bytes[i * 2 + 1] = (pcm[i].toInt() shr 8).toByte() }
            val fmt = AudioFormat(sampleRate.toFloat(), 16, 1, true, false)
            val clip = AudioSystem.getClip()
            clip.open(fmt, bytes, 0, bytes.size)
            clips[id] = clip
        } catch (e: Throwable) { }
    }

    private fun gain(c: Clip, v: Float) {
        try {
            val ctl = c.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
            val db = (20.0 * Math.log10(v.coerceIn(0.0001f, 1f).toDouble())).toFloat()
            ctl.value = db.coerceIn(ctl.minimum, ctl.maximum)
        } catch (e: Throwable) { }
    }

    @Synchronized override fun play(id: String, volume: Float) { val c = clips[id] ?: return; try { gain(c, volume); c.stop(); c.framePosition = 0; c.start() } catch (e: Throwable) { } }
    @Synchronized override fun loop(id: String, volume: Float) {
        val c = clips[id] ?: return
        try { gain(c, volume); if (id !in looping || !c.isRunning) { c.loop(Clip.LOOP_CONTINUOUSLY); looping.add(id) } } catch (e: Throwable) { }
    }
    @Synchronized override fun stop(id: String) { val c = clips[id] ?: return; try { c.stop() } catch (e: Throwable) { }; looping.remove(id) }
    @Synchronized override fun setVolume(id: String, volume: Float) { clips[id]?.let { gain(it, volume) } }
    @Synchronized override fun pauseAll() { for ((id, c) in clips) if (id in looping) try { c.stop() } catch (e: Throwable) { } }
    @Synchronized override fun resumeAll() { for (id in looping.toList()) clips[id]?.let { try { it.loop(Clip.LOOP_CONTINUOUSLY) } catch (e: Throwable) { } } }
    @Synchronized override fun release() { for (c in clips.values) try { c.close() } catch (e: Throwable) { }; clips.clear() }
}

/** Silent backend for headless runs and tests. */
class NullAudio : AudioBackend {
    override fun load(id: String, pcm: ShortArray, sampleRate: Int) {}
    override fun play(id: String, volume: Float) {}
    override fun loop(id: String, volume: Float) {}
    override fun stop(id: String) {}
    override fun setVolume(id: String, volume: Float) {}
    override fun pauseAll() {}
    override fun resumeAll() {}
    override fun release() {}
}
