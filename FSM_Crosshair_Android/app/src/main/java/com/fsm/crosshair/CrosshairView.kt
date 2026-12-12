package com.fsm.crosshair

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import kotlin.math.sin

class CrosshairView(c: Context) : View(c) {
    var cfg = Cfg.load(c)
    var zoom = 1f
    var bg: Int? = null
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val t0 = System.nanoTime()

    override fun onDraw(cv: Canvas) {
        bg?.let { cv.drawColor(it) }
        val t = (System.nanoTime() - t0) / 1e9f
        val k = resources.displayMetrics.density * zoom
        var l = cfg.length.toFloat(); var g = cfg.gap.toFloat()
        var r = cfg.circle.toFloat(); var d = cfg.dot.toFloat()
        val th = cfg.thickness.toFloat()
        if (cfg.pulse) { val a = sin(t * 4f) * 3f; l += a; g += a / 2f }
        if (cfg.breathe) { val s = 1f + sin(t * 2f) * 0.15f; l *= s; g *= s; r *= s; d *= s }
        val col = if (cfg.rainbow) Color.HSVToColor(floatArrayOf((t * 90f) % 360f, 1f, 1f)) else cfg.color
        val alpha = cfg.opacity * 255 / 100
        val st = cfg.style
        val arms = st == 0 || st == 1 || st == 5
        val top = st == 0 || st == 1
        val dotOn = st == 0 || st == 2 || st == 4
        val circ = st == 3 || st == 4

        cv.save()
        cv.translate(width / 2f + cfg.offX * k, height / 2f + cfg.offY * k)
        cv.scale(k, k)
        if (cfg.spin) cv.rotate(t * 115f)

        fun shapes(o: Float) {
            if (arms) {
                p.style = Paint.Style.FILL
                cv.drawRect(-g - l - o, -th / 2 - o, -g + o, th / 2 + o, p)
                cv.drawRect(g - o, -th / 2 - o, g + l + o, th / 2 + o, p)
                cv.drawRect(-th / 2 - o, g - o, th / 2 + o, g + l + o, p)
                if (top) cv.drawRect(-th / 2 - o, -g - l - o, th / 2 + o, -g + o, p)
            }
            if (dotOn) { p.style = Paint.Style.FILL; cv.drawCircle(0f, 0f, d / 2 + o, p) }
            if (circ) { p.style = Paint.Style.STROKE; p.strokeWidth = th + 2 * o; cv.drawCircle(0f, 0f, r, p) }
        }
        if (cfg.outline) { p.color = Color.BLACK; p.alpha = alpha; shapes(1.2f) }
        p.color = col; p.alpha = alpha; shapes(0f)
        cv.restore()

        if (cfg.pulse || cfg.breathe || cfg.spin || cfg.rainbow) postInvalidateOnAnimation()
    }
}
