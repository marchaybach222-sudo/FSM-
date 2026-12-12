package com.fsm.crosshair

import android.content.Context

class Cfg {
    var style = 0
    var length = 10
    var thickness = 2
    var gap = 5
    var dot = 3
    var circle = 16
    var outline = true
    var color = 0xFF19FF3C.toInt()
    var opacity = 100
    var pulse = false
    var breathe = false
    var spin = false
    var rainbow = false
    var offX = 0
    var offY = 0

    fun save(c: Context) {
        c.getSharedPreferences("cfg", 0).edit()
            .putInt("style", style).putInt("length", length).putInt("thickness", thickness)
            .putInt("gap", gap).putInt("dot", dot).putInt("circle", circle)
            .putBoolean("outline", outline).putInt("color", color).putInt("opacity", opacity)
            .putBoolean("pulse", pulse).putBoolean("breathe", breathe)
            .putBoolean("spin", spin).putBoolean("rainbow", rainbow)
            .putInt("offX", offX).putInt("offY", offY).apply()
    }

    companion object {
        val STYLES = arrayOf("Kreuz + Punkt", "Kreuz", "Punkt", "Kreis", "Kreis + Punkt", "T-Form")
        fun load(c: Context): Cfg {
            val s = c.getSharedPreferences("cfg", 0)
            return Cfg().apply {
                style = s.getInt("style", style); length = s.getInt("length", length)
                thickness = s.getInt("thickness", thickness); gap = s.getInt("gap", gap)
                dot = s.getInt("dot", dot); circle = s.getInt("circle", circle)
                outline = s.getBoolean("outline", outline); color = s.getInt("color", color)
                opacity = s.getInt("opacity", opacity); pulse = s.getBoolean("pulse", pulse)
                breathe = s.getBoolean("breathe", breathe); spin = s.getBoolean("spin", spin)
                rainbow = s.getBoolean("rainbow", rainbow)
                offX = s.getInt("offX", offX); offY = s.getInt("offY", offY)
            }
        }
    }
}
