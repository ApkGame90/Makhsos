package com.lastwitness.desktop

import com.lastwitness.core.Align
import com.lastwitness.core.Gfx
import java.awt.Color
import java.awt.Font
import java.awt.GradientPaint
import java.awt.Graphics2D
import java.awt.RadialGradientPaint
import java.awt.RenderingHints
import java.awt.font.TextLayout
import java.awt.geom.Ellipse2D
import java.awt.geom.Line2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage

/** Java2D implementation of [Gfx] used by the Windows build (and by the headless screenshot tool). */
class JavaGfx(override var width: Float, override var height: Float) : Gfx {
    lateinit var g2: Graphics2D
    private val regular: Font = loadFont("/fonts/Vazirmatn-Regular.ttf")
    private val bold: Font = loadFont("/fonts/Vazirmatn-Bold.ttf")
    private val fonts = HashMap<Long, Font>()
    private var img: BufferedImage? = null

    private fun loadFont(path: String): Font = try {
        JavaGfx::class.java.getResourceAsStream(path).use { Font.createFont(Font.TRUETYPE_FONT, it) }
    } catch (e: Exception) { Font("SansSerif", Font.PLAIN, 12) }

    fun begin(g: Graphics2D) {
        g2 = g
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
    }

    private fun col(c: Int) = Color(c, true)
    private fun font(size: Float, b: Boolean): Font {
        val key = (size * 4).toLong() * 2 + (if (b) 1 else 0)
        return fonts.getOrPut(key) { (if (b) bold else regular).deriveFont(size) }
    }

    override fun rect(x: Float, y: Float, w: Float, h: Float, color: Int) { g2.color = col(color); g2.fill(java.awt.geom.Rectangle2D.Float(x, y, w, h)) }
    override fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float, color: Int) { g2.color = col(color); g2.fill(RoundRectangle2D.Float(x, y, w, h, r * 2, r * 2)) }
    override fun strokeRoundRect(x: Float, y: Float, w: Float, h: Float, r: Float, stroke: Float, color: Int) {
        g2.color = col(color); g2.stroke = java.awt.BasicStroke(stroke)
        g2.draw(RoundRectangle2D.Float(x, y, w, h, r * 2, r * 2))
    }
    override fun circle(cx: Float, cy: Float, r: Float, color: Int) { g2.color = col(color); g2.fill(Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2)) }
    override fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Int) {
        g2.color = col(color); g2.stroke = java.awt.BasicStroke(stroke, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND)
        g2.draw(Line2D.Float(x1, y1, x2, y2))
    }
    override fun vgrad(x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int) {
        g2.paint = GradientPaint(x, y, col(top), x, y + h, col(bottom)); g2.fill(java.awt.geom.Rectangle2D.Float(x, y, w, h))
    }
    override fun glow(cx: Float, cy: Float, r: Float, color: Int) {
        if (r < 1f) return
        val c = col(color); val t = Color(c.red, c.green, c.blue, 0)
        g2.paint = RadialGradientPaint(cx, cy, r, floatArrayOf(0f, 1f), arrayOf(c, t))
        g2.fill(Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2))
    }
    override fun text(s: String, x: Float, y: Float, size: Float, color: Int, align: Int, bold: Boolean) {
        if (s.isEmpty()) return
        val l = TextLayout(s, font(size, bold), g2.fontRenderContext)
        val adv = l.advance
        val dx = when (align) { Align.CENTER -> x - adv / 2; Align.RIGHT -> x - adv; else -> x }
        g2.color = col(color)
        l.draw(g2, dx, y)
    }
    override fun measure(s: String, size: Float, bold: Boolean): Float =
        if (s.isEmpty()) 0f else TextLayout(s, font(size, bold), g2.fontRenderContext).advance
    override fun image(px: IntArray, w: Int, h: Int, dx: Float, dy: Float, dw: Float, dh: Float) {
        var b = img
        if (b == null || b.width != w || b.height != h) { b = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); img = b }
        b!!.setRGB(0, 0, w, h, px, 0, w)
        val old = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION)
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR)
        g2.drawImage(b, dx.toInt(), dy.toInt(), Math.ceil(dw.toDouble()).toInt(), Math.ceil(dh.toDouble()).toInt(), null)
        if (old != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old)
    }
    override fun clip(x: Float, y: Float, w: Float, h: Float) { g2.clip = java.awt.geom.Rectangle2D.Float(x, y, w, h) }
    override fun unclip() { g2.clip = null }
}
