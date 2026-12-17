package com.lastwitness.game

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import com.lastwitness.core.PlatformServices
import com.lastwitness.engine.Engine
import com.lastwitness.ui.TitleScreen
import java.util.concurrent.ConcurrentLinkedQueue

/** Single-activity host: creates the shared [Engine] and drives it from a SurfaceView render thread. */
class MainActivity : Activity() {
    private lateinit var engine: Engine
    private lateinit var view: GameView
    private var lastBack = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= 28) window.attributes.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        val services = PlatformServices(
            AndroidStorage(filesDir), AndroidAudio(), exit = { runOnUiThread { finish() } },
            vibrate = { ms -> vibrate(ms) }, platformName = "Android"
        )
        engine = Engine(services)
        engine.init()
        view = GameView(this, engine)
        setContentView(view)
        hideSystemUi()
    }

    private fun vibrate(ms: Int) {
        try {
            val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE)) else @Suppress("DEPRECATION") v.vibrate(ms.toLong())
        } catch (e: Exception) { }
    }

    private fun hideSystemUi() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideSystemUi() }

    override fun onResume() { super.onResume(); hideSystemUi(); view.resumeLoop(); engine.audio.resume() }

    override fun onPause() {
        super.onPause()
        view.pauseLoop()
        engine.audio.pause()
        engine.autosave()
        engine.saves.saveSettings(engine.settings)
    }

    override fun onDestroy() { super.onDestroy(); engine.audio.release() }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        if (engine.top is TitleScreen) {
            val now = System.currentTimeMillis()
            if (now - lastBack < 2000) finish() else { lastBack = now; Toast.makeText(this, "برای خروج دوباره بازگشت را بزنید", Toast.LENGTH_SHORT).show() }
        } else view.post { view.queue(Runnable { engine.back() }) }
    }
}

class GameView(private val act: Activity, private val engine: Engine) : SurfaceView(act), SurfaceHolder.Callback, Runnable {
    private val gfx = AndroidGfx(act.assets)
    private val events = ConcurrentLinkedQueue<Runnable>()
    @Volatile private var running = false
    private var thread: Thread? = null
    private var hasSurface = false

    init { holder.addCallback(this); isFocusable = true; keepScreenOn = true }

    fun queue(r: Runnable) { events.add(r) }

    override fun surfaceCreated(h: SurfaceHolder) { hasSurface = true; resumeLoop() }
    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) { val ww = w.toFloat(); val hf = hh.toFloat(); events.add(Runnable { engine.resize(ww, hf) }) }
    override fun surfaceDestroyed(h: SurfaceHolder) { hasSurface = false; pauseLoop() }

    fun resumeLoop() {
        if (running || !hasSurface) return
        running = true
        thread = Thread(this, "lw-render").also { it.start() }
    }

    fun pauseLoop() {
        running = false
        try { thread?.join(1500) } catch (e: InterruptedException) { }
        thread = null
    }

    override fun run() {
        var last = System.nanoTime()
        engine.resize(width.toFloat().coerceAtLeast(1f), height.toFloat().coerceAtLeast(1f))
        while (running) {
            val start = System.nanoTime()
            val dt = (start - last) / 1e9f
            last = start
            while (true) { val r = events.poll() ?: break; r.run() }
            engine.update(dt)
            var canvas: android.graphics.Canvas? = null
            try {
                canvas = if (Build.VERSION.SDK_INT >= 26) holder.lockHardwareCanvas() else holder.lockCanvas()
                if (canvas != null) {
                    gfx.begin(canvas, canvas.width.toFloat(), canvas.height.toFloat())
                    engine.render(gfx)
                }
            } catch (e: Exception) {
            } finally {
                if (canvas != null) try { holder.unlockCanvasAndPost(canvas) } catch (e: Exception) { }
            }
            val spent = (System.nanoTime() - start) / 1_000_000L
            if (spent < 15L) try { Thread.sleep(15L - spent) } catch (e: InterruptedException) { }
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val idx = e.actionIndex
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> { val id = e.getPointerId(idx); val x = e.getX(idx); val y = e.getY(idx); events.add(Runnable { engine.pointerDown(id, x, y) }) }
            MotionEvent.ACTION_MOVE -> for (i in 0 until e.pointerCount) { val id = e.getPointerId(i); val x = e.getX(i); val y = e.getY(i); events.add(Runnable { engine.pointerMove(id, x, y) }) }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> { val id = e.getPointerId(idx); val x = e.getX(idx); val y = e.getY(idx); events.add(Runnable { engine.pointerUp(id, x, y) }) }
            MotionEvent.ACTION_CANCEL -> for (i in 0 until e.pointerCount) { val id = e.getPointerId(i); val x = e.getX(i); val y = e.getY(i); events.add(Runnable { engine.pointerUp(id, x, y) }) }
        }
        return true
    }
}
