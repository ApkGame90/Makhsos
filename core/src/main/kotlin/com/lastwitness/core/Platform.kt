package com.lastwitness.core

/** Text alignment constants used by [Gfx.text]. Persian text is normally drawn with [Align.RIGHT]. */
object Align {
    const val LEFT = 0
    const val CENTER = 1
    const val RIGHT = 2
}

/** High-resolution 2D drawing surface implemented per platform (Android Canvas / Java2D). */
interface Gfx {
    val width: Float
    val height: Float
    fun rect(x: Float, y: Float, w: Float, h: Float, color: Int)
    fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float, color: Int)
    fun strokeRoundRect(x: Float, y: Float, w: Float, h: Float, r: Float, stroke: Float, color: Int)
    fun circle(cx: Float, cy: Float, r: Float, color: Int)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Int)
    fun vgrad(x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int)
    /** Radial glow: [color] at the centre fading to transparent at radius [r]. */
    fun glow(cx: Float, cy: Float, r: Float, color: Int)
    /** y is the text baseline. */
    fun text(s: String, x: Float, y: Float, size: Float, color: Int, align: Int = Align.LEFT, bold: Boolean = false)
    fun measure(s: String, size: Float, bold: Boolean = false): Float
    /** Draws an ARGB pixel buffer scaled with nearest-neighbour filtering. */
    fun image(px: IntArray, w: Int, h: Int, dx: Float, dy: Float, dw: Float, dh: Float)
    fun clip(x: Float, y: Float, w: Float, h: Float)
    fun unclip()
}

/** Scales every coordinate so UI code can be written in a fixed design space. */
class ScaledGfx(private val g: Gfx, val u: Float) : Gfx {
    override val width: Float get() = g.width / u
    override val height: Float get() = g.height / u
    override fun rect(x: Float, y: Float, w: Float, h: Float, color: Int) = g.rect(x * u, y * u, w * u, h * u, color)
    override fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float, color: Int) = g.roundRect(x * u, y * u, w * u, h * u, r * u, color)
    override fun strokeRoundRect(x: Float, y: Float, w: Float, h: Float, r: Float, stroke: Float, color: Int) =
        g.strokeRoundRect(x * u, y * u, w * u, h * u, r * u, stroke * u, color)
    override fun circle(cx: Float, cy: Float, r: Float, color: Int) = g.circle(cx * u, cy * u, r * u, color)
    override fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Int) = g.line(x1 * u, y1 * u, x2 * u, y2 * u, stroke * u, color)
    override fun vgrad(x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int) = g.vgrad(x * u, y * u, w * u, h * u, top, bottom)
    override fun glow(cx: Float, cy: Float, r: Float, color: Int) = g.glow(cx * u, cy * u, r * u, color)
    override fun text(s: String, x: Float, y: Float, size: Float, color: Int, align: Int, bold: Boolean) = g.text(s, x * u, y * u, size * u, color, align, bold)
    override fun measure(s: String, size: Float, bold: Boolean): Float = g.measure(s, size * u, bold) / u
    override fun image(px: IntArray, w: Int, h: Int, dx: Float, dy: Float, dw: Float, dh: Float) = g.image(px, w, h, dx * u, dy * u, dw * u, dh * u)
    override fun clip(x: Float, y: Float, w: Float, h: Float) = g.clip(x * u, y * u, w * u, h * u)
    override fun unclip() = g.unclip()
}

/** PCM audio output implemented per platform. All sounds are generated procedurally by [com.lastwitness.audio.Synth]. */
interface AudioBackend {
    fun load(id: String, pcm: ShortArray, sampleRate: Int)
    fun play(id: String, volume: Float)
    fun loop(id: String, volume: Float)
    fun stop(id: String)
    fun setVolume(id: String, volume: Float)
    fun pauseAll()
    fun resumeAll()
    fun release()
}

/** Tiny key/value file storage (SharedPreferences-like) implemented per platform. */
interface Storage {
    fun read(name: String): String?
    fun write(name: String, data: String)
}

class PlatformServices(
    val storage: Storage,
    val audio: AudioBackend,
    val exit: () -> Unit,
    val vibrate: (Int) -> Unit = {},
    val platformName: String = "Android"
)
