package com.lastwitness.desktop

import com.lastwitness.core.PlatformServices
import com.lastwitness.engine.Engine
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GraphicsEnvironment
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.io.File
import javax.swing.JFrame
import javax.swing.JPanel
import javax.swing.SwingUtilities
import javax.swing.Timer

/** Windows/desktop entry point: same shared game core as Android, rendered with Java2D. */
fun main() {
    SwingUtilities.invokeLater {
        val storage = FileStorage(File(System.getProperty("user.home"), ".lastwitness"))
        val frame = JFrame("آخرین شاهد — The Last Witness")
        val engine = Engine(PlatformServices(storage, JavaAudio(), exit = { System.exit(0) }, platformName = "Windows"))
        val gfx = JavaGfx(1280f, 720f)
        var last = System.nanoTime()

        val panel = object : JPanel() {
            override fun paintComponent(g: Graphics) {
                super.paintComponent(g)
                val g2 = g as Graphics2D
                gfx.width = width.toFloat(); gfx.height = height.toFloat()
                gfx.begin(g2)
                engine.resize(width.toFloat(), height.toFloat())
                engine.render(gfx)
            }
        }
        panel.background = Color.BLACK
        panel.preferredSize = Dimension(1280, 720)
        panel.isFocusable = true
        val m = object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) { engine.pointerDown(0, e.x.toFloat(), e.y.toFloat()) }
            override fun mouseDragged(e: MouseEvent) { engine.pointerMove(0, e.x.toFloat(), e.y.toFloat()) }
            override fun mouseReleased(e: MouseEvent) { engine.pointerUp(0, e.x.toFloat(), e.y.toFloat()) }
        }
        panel.addMouseListener(m); panel.addMouseMotionListener(m)
        fun code(e: KeyEvent): String? = when (e.keyCode) {
            KeyEvent.VK_LEFT -> "left"; KeyEvent.VK_RIGHT -> "right"; KeyEvent.VK_A -> "a"; KeyEvent.VK_D -> "d"
            KeyEvent.VK_SHIFT -> "shift"; KeyEvent.VK_E -> "e"; KeyEvent.VK_SPACE -> "space"; KeyEvent.VK_ENTER -> "enter"
            KeyEvent.VK_N -> "n"; KeyEvent.VK_I -> "i"; KeyEvent.VK_TAB -> "tab"; KeyEvent.VK_P -> "p"; KeyEvent.VK_ESCAPE -> "escape"
            else -> null
        }
        panel.addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                if (e.keyCode == KeyEvent.VK_F11) { toggleFullscreen(frame); return }
                if (e.keyCode == KeyEvent.VK_ESCAPE && !e.isShiftDown) { engine.back(); return }
                code(e)?.let { engine.key(it, true) }
            }
            override fun keyReleased(e: KeyEvent) { code(e)?.let { engine.key(it, false) } }
        })
        panel.setFocusTraversalKeysEnabled(false)
        frame.contentPane.add(panel)
        frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
        frame.addWindowListener(object : WindowAdapter() {
            override fun windowClosing(e: WindowEvent) { engine.autosave(); engine.audio.release(); System.exit(0) }
        })
        frame.pack(); frame.setLocationRelativeTo(null); frame.isVisible = true
        panel.requestFocusInWindow()
        engine.resize(1280f, 720f)
        engine.init()
        Timer(8) {
            val now = System.nanoTime()
            val dt = ((now - last) / 1e9f)
            last = now
            engine.update(dt)
            panel.repaint()
            java.awt.Toolkit.getDefaultToolkit().sync()
        }.start()
    }
}

private fun toggleFullscreen(frame: JFrame) {
    val dev = GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice
    if (dev.fullScreenWindow == frame) { dev.fullScreenWindow = null }
    else { dev.fullScreenWindow = frame }
}
