package com.fsm.crosshair

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var cfg: Cfg
    private lateinit var preview: CrosshairView
    private lateinit var toggle: Button
    private val acc = Color.parseColor("#19ff3c")
    private val txt = Color.parseColor("#cfe9d2")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun changed() {
        cfg.save(this); preview.cfg = cfg; preview.invalidate(); OverlayService.instance?.refresh()
    }

    private fun label(t: String) = TextView(this).apply { text = t; setTextColor(txt); setPadding(0, dp(12), 0, 0) }

    private fun slider(col: LinearLayout, name: String, min: Int, max: Int, get: () -> Int, set: (Int) -> Unit) {
        val tv = label(name + ": " + get())
        val sb = SeekBar(this)
        sb.max = max - min; sb.progress = get() - min
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                set(p + min); tv.text = name + ": " + (p + min); changed()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        col.addView(tv); col.addView(sb)
    }

    private fun check(col: LinearLayout, name: String, get: () -> Boolean, set: (Boolean) -> Unit) {
        col.addView(CheckBox(this).apply {
            text = name; setTextColor(txt); isChecked = get()
            setOnCheckedChangeListener { _, b -> set(b); changed() }
        })
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.decorView.setBackgroundColor(Color.parseColor("#050805"))
        cfg = Cfg.load(this)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(24), dp(16), dp(32)) }
        col.addView(TextView(this).apply { text = "FSM CROSSHAIR V12"; textSize = 22f; setTextColor(acc) })

        preview = CrosshairView(this).apply { zoom = 2.5f; bg = Color.parseColor("#161616") }
        col.addView(preview, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(220)).apply { topMargin = dp(12) })

        toggle = Button(this).apply { setOnClickListener { toggleOverlay() } }
        col.addView(toggle, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        col.addView(label("Form"))
        val sp = Spinner(this)
        sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Cfg.STYLES)
        sp.setSelection(cfg.style)
        sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { cfg.style = pos; changed() }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        col.addView(sp)

        col.addView(label("Farbe"))
        val row = LinearLayout(this)
        for (c in listOf("#19ff3c", "#00f0ff", "#ffffff", "#ff2a2a", "#ffee00", "#ff3df2", "#a43cff", "#ff8a00")) {
            val v = View(this).apply {
                setBackgroundColor(Color.parseColor(c))
                setOnClickListener { cfg.color = Color.parseColor(c); cfg.rainbow = false; changed() }
            }
            row.addView(v, LinearLayout.LayoutParams(0, dp(40), 1f).apply { rightMargin = dp(4) })
        }
        col.addView(row)

        slider(col, "Deckkraft %", 10, 100, { cfg.opacity }, { cfg.opacity = it })
        slider(col, "Länge", 1, 40, { cfg.length }, { cfg.length = it })
        slider(col, "Dicke", 1, 10, { cfg.thickness }, { cfg.thickness = it })
        slider(col, "Lücke", 0, 30, { cfg.gap }, { cfg.gap = it })
        slider(col, "Punktgröße", 1, 12, { cfg.dot }, { cfg.dot = it })
        slider(col, "Kreisradius", 4, 50, { cfg.circle }, { cfg.circle = it })
        slider(col, "Versatz X", -100, 100, { cfg.offX }, { cfg.offX = it })
        slider(col, "Versatz Y", -100, 100, { cfg.offY }, { cfg.offY = it })

        col.addView(label("Optionen"))
        check(col, "Umrandung", { cfg.outline }, { cfg.outline = it })
        check(col, "Pulsieren", { cfg.pulse }, { cfg.pulse = it })
        check(col, "Atmen", { cfg.breathe }, { cfg.breathe = it })
        check(col, "Drehen", { cfg.spin }, { cfg.spin = it })
        check(col, "Regenbogen", { cfg.rainbow }, { cfg.rainbow = it })

        val sv = ScrollView(this).apply { addView(col) }
        @Suppress("DEPRECATION")
        sv.setOnApplyWindowInsetsListener { v, i ->
            v.setPadding(i.systemWindowInsetLeft, i.systemWindowInsetTop, i.systemWindowInsetRight, i.systemWindowInsetBottom)
            i
        }
        setContentView(sv)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    private fun toggleOverlay() {
        val svc = Intent(this, OverlayService::class.java)
        if (OverlayService.instance != null) {
            stopService(svc); toggle.text = "Overlay starten"
        } else if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Bitte \"Über anderen Apps einblenden\" erlauben", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else {
            startForegroundService(svc); toggle.text = "Overlay stoppen"
        }
    }

    override fun onResume() {
        super.onResume()
        toggle.text = if (OverlayService.instance != null) "Overlay stoppen" else "Overlay starten"
    }
}
