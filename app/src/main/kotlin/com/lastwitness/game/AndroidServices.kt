package com.lastwitness.game

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.lastwitness.core.Align
import com.lastwitness.core.AudioBackend
import com.lastwitness.core.Gfx
import com.lastwitness.core.Storage
import java.io.File

/** Android Canvas implementation of the shared [Gfx] interface. */
class AndroidGfx(assets: AssetManager) : Gfx {
    private lateinit var c: Canvas
    override var width = 1f
    override var height = 1f
    private val regular = Typeface.createFromAsset(assets, "fonts/Vazirmatn-Regular.ttf")
    private val bold = Typeface.createFromAsset(assets, "fonts/Vazirmatn-Bold.ttf")
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)
    private val ip = Paint().apply { isFilterBitmap = false; isDither = false }
    private val rf = RectF()
    private val src = Rect()
    private var bmp: Bitmap? = null
    private var clipped = 0

    fun begin(canvas: Canvas, w: Float, h: Float) { c = canvas; width = w; height = h; clipped = 0 }

    override fun rect(x: Float, y: Float, w: Float, h: Float, color: Int) {
        p.reset(); p.style = Paint.Style.FILL; p.color = color; c.drawRect(x, y, x + w, y + h, p)
    }
    override fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float, color: Int) {
        p.reset(); p.isAntiAlias = true; p.color = color; rf.set(x, y, x + w, y + h); c.drawRoundRect(rf, r, r, p)
    }
    override fun strokeRoundRect(x: Float, y: Float, w: Float, h: Float, r: Float, stroke: Float, color: Int) {
        p.reset(); p.isAntiAlias = true; p.style = Paint.Style.STROKE; p.strokeWidth = stroke; p.color = color
        rf.set(x, y, x + w, y + h); c.drawRoundRect(rf, r, r, p)
    }
    override fun circle(cx: Float, cy: Float, r: Float, color: Int) {
        p.reset(); p.isAntiAlias = true; p.color = color; c.drawCircle(cx, cy, r, p)
    }
    override fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Int) {
        p.reset(); p.isAntiAlias = true; p.style = Paint.Style.STROKE; p.strokeWidth = stroke; p.strokeCap = Paint.Cap.ROUND; p.color = color
        c.drawLine(x1, y1, x2, y2, p)
    }
    override fun vgrad(x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int) {
        p.reset(); p.shader = LinearGradient(x, y, x, y + h, top, bottom, Shader.TileMode.CLAMP)
        c.drawRect(x, y, x + w, y + h, p); p.shader = null
    }
    override fun glow(cx: Float, cy: Float, r: Float, color: Int) {
        if (r < 1f) return
        p.reset(); p.shader = RadialGradient(cx, cy, r, color, color and 0xFFFFFF, Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, p); p.shader = null
    }
    override fun text(s: String, x: Float, y: Float, size: Float, color: Int, align: Int, bold: Boolean) {
        if (s.isEmpty()) return
        tp.typeface = if (bold) this.bold else regular
        tp.textSize = size; tp.color = color
        tp.textAlign = when (align) { Align.CENTER -> Paint.Align.CENTER; Align.RIGHT -> Paint.Align.RIGHT; else -> Paint.Align.LEFT }
        c.drawText(s, x, y, tp)
    }
    override fun measure(s: String, size: Float, bold: Boolean): Float {
        tp.typeface = if (bold) this.bold else regular; tp.textSize = size
        return tp.measureText(s)
    }
    override fun image(px: IntArray, w: Int, h: Int, dx: Float, dy: Float, dw: Float, dh: Float) {
        var b = bmp
        if (b == null || b.width != w || b.height != h) { b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); bmp = b }
        b!!.setPixels(px, 0, w, 0, 0, w, h)
        src.set(0, 0, w, h); rf.set(dx, dy, dx + dw, dy + dh)
        c.drawBitmap(b, src, rf, ip)
    }
    override fun clip(x: Float, y: Float, w: Float, h: Float) { c.save(); clipped++; c.clipRect(x, y, x + w, y + h) }
    override fun unclip() { if (clipped > 0) { c.restore(); clipped-- } }
}

/** One AudioTrack per generated sound (static mode); looping sounds use setLoopPoints. */
class AndroidAudio : AudioBackend {
    private class Snd(val track: AudioTrack, val frames: Int) { var looping = false }
    private val sounds = HashMap<String, Snd>()
    private val pausedLoops = HashSet<String>()

    @Synchronized
    override fun load(id: String, pcm: ShortArray, sampleRate: Int) {
        try {
            val t = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(pcm.size * 2).setTransferMode(AudioTrack.MODE_STATIC).build()
            t.write(pcm, 0, pcm.size)
            sounds[id] = Snd(t, pcm.size)
        } catch (e: Throwable) { }
    }

    @Synchronized
    override fun play(id: String, volume: Float) {
        val s = sounds[id] ?: return
        try { s.track.stop(); s.track.reloadStaticData(); s.track.setVolume(volume.coerceIn(0f, 1f)); s.track.play() } catch (e: Throwable) { }
    }

    @Synchronized
    override fun loop(id: String, volume: Float) {
        val s = sounds[id] ?: return
        try {
            if (!s.looping) {
                s.track.stop(); s.track.reloadStaticData(); s.track.setLoopPoints(0, s.frames, -1)
                s.track.setVolume(volume.coerceIn(0f, 1f)); s.track.play(); s.looping = true
            } else s.track.setVolume(volume.coerceIn(0f, 1f))
        } catch (e: Throwable) { }
    }

    @Synchronized override fun stop(id: String) { val s = sounds[id] ?: return; try { s.track.stop() } catch (e: Throwable) { }; s.looping = false }
    @Synchronized override fun setVolume(id: String, volume: Float) { try { sounds[id]?.track?.setVolume(volume.coerceIn(0f, 1f)) } catch (e: Throwable) { } }
    @Synchronized override fun pauseAll() { for ((id, s) in sounds) if (s.looping) { try { s.track.pause(); pausedLoops.add(id) } catch (e: Throwable) { } } }
    @Synchronized override fun resumeAll() { for (id in pausedLoops) try { sounds[id]?.track?.play() } catch (e: Throwable) { }; pausedLoops.clear() }
    @Synchronized override fun release() { for (s in sounds.values) try { s.track.release() } catch (e: Throwable) { }; sounds.clear() }
}

class AndroidStorage(private val dir: File) : Storage {
    init { dir.mkdirs() }
    override fun read(name: String): String? = try { File(dir, name).takeIf { it.exists() }?.readText(Charsets.UTF_8) } catch (e: Exception) { null }
    override fun write(name: String, data: String) { try { File(dir, name).writeText(data, Charsets.UTF_8) } catch (e: Exception) { } }
}
