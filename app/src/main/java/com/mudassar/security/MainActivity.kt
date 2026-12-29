package com.mudassar.security

import android.app.Activity
import android.app.ActivityManager
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.*
import java.util.Locale
import kotlin.math.sin

private object Cyber {
    val bg = Color.rgb(2, 10, 13)
    val panel = Color.rgb(4, 20, 25)
    val green = Color.rgb(0, 245, 145)
    val cyan = Color.rgb(0, 210, 245)
    val red = Color.rgb(255, 48, 83)
    val blue = Color.rgb(25, 135, 255)
    val purple = Color.rgb(205, 65, 255)
    val amber = Color.rgb(255, 174, 45)
    val gold = Color.rgb(255, 218, 70)
    val white = Color.rgb(235, 247, 248)
    val muted = Color.rgb(142, 174, 181)
}

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private var currentPage = "HOME"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Cyber.bg
        window.navigationBarColor = Color.BLACK
        window.decorView.systemUiVisibility = 0
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        showPage("HOME")
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun panel(color: Int, radius: Float = 18f): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(Color.rgb(5, 29, 36), Cyber.panel, Color.rgb(2, 13, 18))).apply {
            cornerRadius = dp(radius.toInt()).toFloat()
            setStroke(dp(2), color)
        }

    private fun addSpace(parent: LinearLayout, h: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(h)))
    }

    private fun baseColumn(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(12), dp(18), dp(18))
        setBackgroundColor(Cyber.bg)
    }

    private fun showPage(page: String) {
        currentPage = page
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Cyber.bg)
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        content = baseColumn()
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottomNav(), LinearLayout.LayoutParams(-1, dp(76)))
        setContentView(root)
        when (page) {
            "HOME" -> home()
            "INBOX" -> simplePage("SECURITY INBOX", "Security notices and scan history", "Your scan history will appear here after you run local checks.")
            "EXPLORE" -> simplePage("EXPLORE", "Cyber safety center", "Learn how to identify phishing, fake prizes, OTP theft and suspicious links.")
            "SCAN" -> securityCheck()
            "MORE" -> simplePage("MORE", "Mudassar Security Pro", "Version 6.0.0 • Native Android edition")
            "LINK CHECKER" -> linkChecker()
            "SECURITY DASHBOARD" -> dashboard()
            "DEVICE INFO" -> deviceInfo()
            "PRIVACY & OTP" -> privacy()
            "SCREEN MANAGER" -> screenManager()
            "APP PERMISSIONS" -> appPermissions()
            "ABOUT SECURITY CENTER" -> about()
            else -> home()
        }
    }

    private fun bottomNav(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(dp(4), dp(8), dp(4), dp(8))
        setBackgroundColor(Color.rgb(1, 13, 17))
        val items = listOf("⌂\nHOME", "✉\nINBOX", "🚀\nEXPLORE", "⌁\nSCAN", "☷\nMORE")
        items.forEach { item ->
            val label = text(item, 12f, if (item.substringAfter('\n') == currentPage) Cyber.green else Cyber.muted, true)
            label.gravity = Gravity.CENTER
            label.setOnClickListener { showPage(item.substringAfter('\n')) }
            addView(label, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    private fun heading(title: String, subtitle: String? = null, accent: Int = Cyber.green) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val back = text(if (currentPage == "HOME") "♛" else "‹ BACK", 19f, Cyber.cyan, true)
        back.setOnClickListener { showPage("HOME") }
        row.addView(back)
        val name = text("MUDASSAR SECURITY PRO", 12f, Cyber.green, true).apply { gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL }
        row.addView(name, LinearLayout.LayoutParams(0, dp(42), 1f))
        content.addView(row)
        addSpace(content, 10)
        content.addView(text(title, 25f, accent, true))
        if (subtitle != null) {
            addSpace(content, 4)
            content.addView(text(subtitle, 14f, Cyber.muted))
        }
        addSpace(content, 14)
    }

    private fun home() {
        heading("CYBER DEFENSE CENTER", "Cyber Defense Center  •  v6.0.0")
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = panel(Cyber.green, 22f)
            elevation = dp(12).toFloat()
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        hero.addView(text("♛  MUDASSAR SECURITY PRO", 19f, Cyber.gold, true).apply { gravity = Gravity.CENTER })
        hero.addView(text("CYBER DEFENSE CENTER  •  STAY ALERT", 10f, Cyber.white, true).apply { gravity = Gravity.CENTER })
        hero.addView(HackerHeroView(this), LinearLayout.LayoutParams(-1, dp(172)))
        hero.addView(text("LOCAL SECURITY CHECKS", 13f, Cyber.green, true).apply { gravity = Gravity.CENTER })
        hero.addView(text("Real device checks • No fake protection score", 9f, Cyber.muted).apply { gravity = Gravity.CENTER })
        hero.minimumHeight = dp(300)
        content.addView(hero, LinearLayout.LayoutParams(-1, -2))
        addSpace(content, 8)
        content.addView(text("LIVE NETWORK & TELEMETRY", 11f, Cyber.cyan, true))
        addSpace(content, 4)
        content.addView(WaveView(this), LinearLayout.LayoutParams(-1, dp(48)))
        addSpace(content, 8)

        val cards = listOf(
            Triple("SECURITY CHECK", "Review device security settings", Cyber.red),
            Triple("LINK CHECKER", "Scan URLs & messages", Cyber.blue),
            Triple("SECURITY DASHBOARD", "System health", Cyber.green),
            Triple("DEVICE INFO", "Hardware & OS", Cyber.purple),
            Triple("PRIVACY & OTP", "Keep data safe", Cyber.amber),
            Triple("SCREEN MANAGER", "App & screen lock", Cyber.purple),
            Triple("APP PERMISSIONS", "Review app access", Cyber.cyan),
            Triple("ABOUT SECURITY CENTER", "About this application", Cyber.gold)
        )
        val grid = GridLayout(this).apply { columnCount = 2; useDefaultMargins = false }
        cards.forEachIndexed { i, item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(6), dp(6), dp(6))
                background = panel(item.third, 15f)
                elevation = dp(9).toFloat()
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val destination = when (i) {
                        0 -> "SCAN"; 1 -> "LINK CHECKER"; 2 -> "SECURITY DASHBOARD"; 3 -> "DEVICE INFO"
                        4 -> "PRIVACY & OTP"; 5 -> "SCREEN MANAGER"; 6 -> "APP PERMISSIONS"; else -> "ABOUT SECURITY CENTER"
                    }
                    showPage(destination)
                }
            }
            val glyphs = listOf("shield", "link", "check", "device", "eye", "lock", "grid", "crown")
            card.addView(CyberGlyphView(this@MainActivity, glyphs[i], item.third), LinearLayout.LayoutParams(-1, dp(42)))
            card.addView(text(item.first, 11f, Cyber.white, true).apply { gravity = Gravity.CENTER; maxLines = 2 })
            card.addView(text(item.second, 9f, Cyber.muted).apply { gravity = Gravity.CENTER; maxLines = 2 })
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = dp(122); columnSpec = GridLayout.spec(i % 2, 1f)
                setMargins(dp(4), dp(5), dp(4), dp(5))
            }
            grid.addView(card, lp)
        }
        content.addView(grid)
    }

    private fun heroPanel(title: String, subtitle: String, color: Int, symbol: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            background = panel(color, 20f); setPadding(dp(12), dp(18), dp(12), dp(18))
        }
        val glyph = when (symbol) { "🛡" -> "shield"; "🔗" -> "link"; "▣" -> "device"; "◉" -> "eye"; "▦" -> "grid"; "♛" -> "crown"; else -> "shield" }
        box.addView(CyberGlyphView(this, glyph, color), LinearLayout.LayoutParams(-1, dp(82)))
        box.addView(text(title, 22f, color, true).apply { gravity = Gravity.CENTER })
        box.addView(text(subtitle, 14f, Cyber.white).apply { gravity = Gravity.CENTER })
        box.minimumHeight = dp(164)
        content.addView(box, LinearLayout.LayoutParams(-1, -2))
        addSpace(content, 14)
    }

    private fun securityCheck() {
        heading("SECURITY CHECK", "Local device settings review • no full malware scan", Cyber.red)
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = panel(Cyber.red, 22f)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        hero.addView(text("⚠", 58f, Cyber.red, true).apply { gravity = Gravity.CENTER })
        hero.addView(text("SCANNING FOR SECURITY RISKS", 17f, Cyber.red, true).apply { gravity = Gravity.CENTER })
        hero.addView(text("Checking Android settings available to this app", 11f, Cyber.white).apply { gravity = Gravity.CENTER })
        hero.minimumHeight = dp(158)
        content.addView(hero, LinearLayout.LayoutParams(-1, -2))
        addSpace(content, 12)
        val progressLabel = text("Preparing local checks…", 13f, Cyber.white, true)
        content.addView(progressLabel)
        addSpace(content, 6)
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(Cyber.red)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(55, 25, 35))
        }
        content.addView(progress, LinearLayout.LayoutParams(-1, dp(12)))
        addSpace(content, 10)
        val checksBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(checksBox)
        val alert = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = panel(Cyber.red, 13f)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        alert.addView(text("⚠  STAY ALERT", 15f, Cyber.red, true))
        alert.addView(text("Never share OTP, PIN or passwords. This check does not scan every installed app.", 12f, Cyber.white))
        addSpace(content, 10)
        content.addView(alert)
        addSpace(content, 10)
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val cancel = Button(this).apply {
            text = "CANCEL"
            setTextColor(Color.WHITE)
            background = panel(Cyber.muted)
        }
        val again = Button(this).apply {
            text = "RUN CHECK AGAIN"
            setTextColor(Color.WHITE)
            background = panel(Cyber.red)
            isEnabled = false
        }
        controls.addView(cancel, LinearLayout.LayoutParams(0, dp(50), 1f).apply { rightMargin = dp(6) })
        controls.addView(again, LinearLayout.LayoutParams(0, dp(50), 1f).apply { leftMargin = dp(6) })
        content.addView(controls)
        var value = 0
        var cancelled = false
        val ticker = object : Runnable {
            override fun run() {
                if (cancelled) return
                value = (value + 10).coerceAtMost(100)
                progress.progress = value
                progressLabel.text = if (value < 100) "Checking device settings…  $value%" else "Local checks completed"
                if (value < 100) {
                    progress.postDelayed(this, 140)
                } else {
                    checksBox.removeAllViews()
                    getSecurityChecks().forEach { (name, ok) ->
                        val row = text((if (ok) "✓  " else "⚠  ") + name,
                            13f, if (ok) Cyber.green else Cyber.amber, true)
                        row.setPadding(dp(10), dp(7), dp(8), dp(7))
                        checksBox.addView(row)
                    }
                    again.isEnabled = true
                    again.alpha = 1f
                }
            }
        }
        again.alpha = .45f
        cancel.setOnClickListener {
            cancelled = true
            progress.removeCallbacks(ticker)
            progressLabel.text = "Check cancelled by user"
            cancel.isEnabled = false
            again.isEnabled = true
            again.alpha = 1f
        }
        again.setOnClickListener { showPage("SCAN") }
        progress.postDelayed(ticker, 180)
    }

    private fun getSecurityChecks(): List<Pair<String, Boolean>> {
        val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val lock = keyguard.isDeviceSecure
        val dev = runCatching { Settings.Global.getInt(contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 0 }.getOrDefault(true)
        val autoTime = runCatching { Settings.Global.getInt(contentResolver, Settings.Global.AUTO_TIME, 0) == 1 }.getOrDefault(false)
        return listOf("Secure screen lock enabled", lock, "USB / developer settings not enabled", dev, "Automatic date and time enabled", autoTime).let {
            listOf(it[0] as String to (it[1] as Boolean), it[2] as String to (it[3] as Boolean), it[4] as String to (it[5] as Boolean))
        }
    }

    private fun statusRow(label: String, ok: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = panel(if (ok) Cyber.green else Cyber.amber, 12f)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        row.addView(text(if (ok) "✓" else "!", 22f, if (ok) Cyber.green else Cyber.amber, true))
        row.addView(text(label, 14f, Cyber.white).apply { setPadding(dp(10), 0, 0, 0) }, LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(row, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(8) })
    }

    private fun dashboard() {
        heading("SECURITY DASHBOARD", "Live device status • actual local readings")
        heroPanel("DEVICE STATUS", "Actual Android device readings", Cyber.green, "🛡")
        val battery = (getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes.toDouble()
        val free = stat.availableBytes.toDouble()
        val usedPct = if (total > 0) ((total - free) / total * 100).toInt() else 0
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val ramUsed = if (mi.totalMem > 0) ((mi.totalMem - mi.availMem).toDouble() / mi.totalMem * 100).toInt() else -1
        metric("BATTERY", "$battery%", Cyber.green)
        metric("STORAGE USED", "$usedPct%", Cyber.cyan)
        metric("RAM USED", if (ramUsed >= 0) "$ramUsed%" else "N/A", Cyber.amber)
        metric("AVAILABLE STORAGE", String.format(Locale.US, "%.1f GB", free / 1_073_741_824.0), Cyber.blue)
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        statusRow("Screen lock: " + if (km.isDeviceSecure) "ENABLED" else "NOT SET", km.isDeviceSecure)
        statusRow("Battery saver: " + if (mi.lowMemory) "System low-memory state" else "Normal memory state", !mi.lowMemory)
    }

    private fun metric(label: String, value: String, color: Int) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); background = panel(color, 14f) }
        box.addView(text(label, 12f, Cyber.muted, true))
        box.addView(text(value, 24f, color, true))
        content.addView(box, LinearLayout.LayoutParams(-1, dp(76)).apply { bottomMargin = dp(8) })
    }

    private fun deviceInfo() {
        heading("DEVICE INFORMATION", "Hardware and Android details", Cyber.purple)
        heroPanel("ANDROID DEVICE", "Locally reported system information", Cyber.purple, "▣")
        listOf("Manufacturer" to Build.MANUFACTURER, "Model" to Build.MODEL, "Android version" to Build.VERSION.RELEASE,
            "SDK level" to Build.VERSION.SDK_INT.toString(), "Device" to Build.DEVICE, "Product" to Build.PRODUCT).forEach { (k,v) -> infoRow(k,v) }
    }

    private fun infoRow(k: String, v: String) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = panel(Cyber.cyan, 12f); setPadding(dp(12), dp(10), dp(12), dp(10)) }
        box.addView(text(k.uppercase(Locale.US), 11f, Cyber.cyan, true))
        box.addView(text(v, 16f, Cyber.white).apply { setPadding(0, dp(2), 0, dp(2)) })
        box.minimumHeight = dp(64)
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun linkChecker() {
        heading("LINK CHECKER", "Inspect suspicious links and messages", Cyber.cyan)
        heroPanel("LINK CHECKER", "Offline warning checks on this device", Cyber.cyan, "🔗")
        content.addView(text("PASTE A URL OR SUSPICIOUS MESSAGE", 15f, Cyber.cyan, true))
        addSpace(content, 8)
        val input = EditText(this).apply {
            hint = "URL or message"; setHintTextColor(Cyber.muted); setTextColor(Cyber.white)
            textSize = 16f; minLines = 4; gravity = Gravity.TOP
            setPadding(dp(12), dp(12), dp(12), dp(12)); background = panel(Cyber.muted, 12f)
        }
        content.addView(input, LinearLayout.LayoutParams(-1, dp(150)))
        addSpace(content, 10)
        val result = text("Analysis stays on this device. This is a heuristic warning, not a live reputation lookup.", 14f, Cyber.white, true).apply {
            setPadding(dp(12), dp(14), dp(12), dp(14))
            background = panel(Cyber.cyan, 14f)
        }
        content.addView(result, LinearLayout.LayoutParams(-1, -2))
        addSpace(content, 12)
        val analyze = Button(this).apply {
            text = "ANALYZE LINK"; setTextColor(Color.WHITE); background = panel(Cyber.cyan)
            setOnClickListener {
                val value = input.text.toString().lowercase(Locale.US)
                if (value.isBlank()) result.text = "Please paste a link or message first."
                else {
                    val flags = listOf("verify your account", "urgent", "otp", "pin", "password", "prize", "won", "bank", "easypaisa", "jazzcash", "bit.ly", "tinyurl", "free gift", "account blocked")
                    val hits = flags.filter { value.contains(it) }
                    val hasLink = value.contains("http://") || value.contains("https://") || value.contains("www.")
                    val warning = hits.isNotEmpty() || hasLink
                    result.setTextColor(if (warning) Cyber.amber else Cyber.green)
                    result.background = panel(if (warning) Cyber.amber else Cyber.green, 14f)
                    result.text = if (hits.isNotEmpty()) "WARNING: suspicious wording detected: " + hits.joinToString(", ") + "\nDo not share OTP, PIN or password. Verify using the official app or website."
                    else if (hasLink) "CAUTION: a link was found. This offline check cannot confirm whether the website is safe. Do not enter credentials unless you independently verify the domain."
                    else "No listed scam keywords detected. This does not guarantee the message is safe."
                }
            }
        }
        content.addView(analyze, LinearLayout.LayoutParams(-1, dp(54)))
    }

    private fun privacy() {
        heading("PRIVACY & OTP PROTECTION", "Keep personal information safe", Cyber.amber)
        heroPanel("YOUR DATA MATTERS", "Never share OTP, PIN or passwords", Cyber.amber, "◉")
        listOf("Never tell an OTP to a caller or chat contact.", "Banks and wallets do not need your PIN to reverse a payment.", "Avoid unknown APK files and screen-sharing requests.", "Hide OTP previews on your lock screen where supported.", "Use unique passwords and enable a secure screen lock.").forEach { infoRow("SAFETY TIP", it) }
    }

    private fun screenManager() {
        heading("SCREEN MANAGER", "Android security settings shortcuts", Cyber.purple)
        heroPanel("LOCK & MANAGE", "This app does not change your lock without permission", Cyber.purple, "▣")
        actionButton("OPEN SCREEN LOCK SETTINGS", Cyber.purple) { startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) }
        actionButton("OPEN DISPLAY SETTINGS", Cyber.cyan) { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
    }

    private fun appPermissions() {
        heading("APP PERMISSIONS", "Permissions requested by this app", Cyber.cyan)
        heroPanel("PERMISSION CENTER", "Transparent permission information", Cyber.cyan, "▦")
        infoRow("NETWORK STATE", "Used only to read connection status when needed.")
        infoRow("SENSITIVE ACCESS", "This starter build does not request contacts, SMS, microphone, camera or location access.")
        actionButton("OPEN ANDROID APP SETTINGS", Cyber.cyan) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply { data = android.net.Uri.parse("package:$packageName") })
        }
    }

    private fun about() {
        heading("MUDASSAR SECURITY PRO", "CYBER DEFENSE CENTER • v6.0.0", Cyber.gold)
        val art = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = panel(Cyber.green, 20f)
            setPadding(dp(8), dp(8), dp(8), dp(12))
        }
        art.addView(HackerHeroView(this), LinearLayout.LayoutParams(-1, dp(250)))
        art.addView(text("MUDASSAR SECURITY PRO", 21f, Cyber.white, true).apply { gravity = Gravity.CENTER })
        art.addView(text("CYBER DEFENSE CENTER", 17f, Cyber.white, true).apply { gravity = Gravity.CENTER })
        content.addView(art, LinearLayout.LayoutParams(-1, -2))
        addSpace(content, 12)
        infoRow("VERSION", "6.0.0")
        infoRow("DEVELOPER", "Mudassar Farooq")
        infoRow("BUILD", "Native Android • Kotlin • Final design update")
        infoRow("PRIVACY", "Local checks only. No fake antivirus claim or invented protection score.")
        addSpace(content, 8)
        actionButton("⌂  BACK TO HOME", Cyber.blue) { showPage("HOME") }
        content.addView(text("STAY SAFE  •  STAY SECURE", 16f, Cyber.green, true).apply { gravity = Gravity.CENTER })
    }

    private fun simplePage(title: String, subtitle: String, body: String) {
        heading(title, subtitle)
        infoRow("INFORMATION", body)
    }

    private fun actionButton(label: String, color: Int, action: () -> Unit) {
        val b = Button(this).apply { text = label; setTextColor(Color.WHITE); background = panel(color); setOnClickListener { action() } }
        content.addView(b, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(10) })
    }

    override fun onResume() {
        super.onResume()
        if (::root.isInitialized && currentPage == "SECURITY DASHBOARD") showPage("SECURITY DASHBOARD")
    }
}

private class CyberGlyphView(context: Context, private val kind: String, private val tint: Int) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    init { post(object : Runnable { override fun run() { phase += .07f; invalidate(); postDelayed(this, 42) } }) }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val x = width / 2f; val y = height / 2f; val u = minOf(width, height) * .34f
        p.style = Paint.Style.STROKE; p.strokeWidth = 3.5f; p.color = tint
        p.setShadowLayer(10f + (sin(phase.toDouble()).toFloat()+1f)*5f, 0f, 0f, tint)
        c.drawCircle(x,y,u*1.12f,p); p.clearShadowLayer()
        p.strokeWidth = 4f; p.strokeCap = Paint.Cap.ROUND; p.strokeJoin = Paint.Join.ROUND
        val path = Path()
        when(kind) {
            "shield", "check" -> {
                path.moveTo(x,y-u); path.lineTo(x+u*.78f,y-u*.58f); path.lineTo(x+u*.62f,y+u*.45f)
                path.lineTo(x,y+u); path.lineTo(x-u*.62f,y+u*.45f); path.lineTo(x-u*.78f,y-u*.58f); path.close(); c.drawPath(path,p)
                if(kind=="check") { path.reset(); path.moveTo(x-u*.38f,y); path.lineTo(x-u*.08f,y+u*.28f); path.lineTo(x+u*.42f,y-u*.3f); c.drawPath(path,p) }
            }
            "link" -> { c.save(); c.rotate(-42f,x,y); c.drawRoundRect(x-u*.82f,y-u*.22f,x+u*.08f,y+u*.22f,u*.22f,u*.22f,p); c.drawRoundRect(x-u*.08f,y-u*.22f,x+u*.82f,y+u*.22f,u*.22f,u*.22f,p); c.restore() }
            "device" -> { c.drawRoundRect(x-u*.58f,y-u,x+u*.58f,y+u,u*.13f,u*.13f,p); c.drawLine(x-u*.25f,y+u*.68f,x+u*.25f,y+u*.68f,p) }
            "eye" -> { path.moveTo(x-u,y); path.quadTo(x,y-u*.9f,x+u,y); path.quadTo(x,y+u*.9f,x-u,y); c.drawPath(path,p); c.drawCircle(x,y,u*.28f,p) }
            "lock" -> { c.drawRoundRect(x-u*.58f,y-u*.1f,x+u*.58f,y+u*.75f,u*.12f,u*.12f,p); c.drawArc(x-u*.4f,y-u*.9f,x+u*.4f,y+u*.25f,180f,180f,false,p) }
            "grid" -> { for(a in -1..1) for(b in -1..1) c.drawRect(x+a*u*.55f-u*.18f,y+b*u*.55f-u*.18f,x+a*u*.55f+u*.18f,y+b*u*.55f+u*.18f,p) }
            "crown" -> { path.moveTo(x-u,y+u*.55f); path.lineTo(x-u*.78f,y-u*.45f); path.lineTo(x-u*.25f,y+u*.05f); path.lineTo(x,y-u*.85f); path.lineTo(x+u*.25f,y+u*.05f); path.lineTo(x+u*.78f,y-u*.45f); path.lineTo(x+u,y+u*.55f); path.close(); c.drawPath(path,p); c.drawLine(x-u,y+u*.75f,x+u,y+u*.75f,p) }
        }
    }
}

private class ShieldView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var angle = 0f
    private val green = Cyber.green
    private val cyan = Cyber.cyan
    init { post(object : Runnable { override fun run() { angle = (angle + 2.2f) % 360f; invalidate(); postDelayed(this, 32) } }) }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f; val cy = height / 2f; val r = minOf(width, height) * .39f
        paint.style = Paint.Style.STROKE; paint.strokeWidth = 4f; paint.color = green; paint.setShadowLayer(18f,0f,0f,green)
        canvas.drawCircle(cx, cy, r, paint); paint.clearShadowLayer()
        paint.color = cyan; canvas.save(); canvas.rotate(angle,cx,cy); canvas.drawArc(cx-r-10,cy-r-10,cx+r+10,cy+r+10,205f,105f,false,paint); canvas.restore()
        val path = Path().apply { moveTo(cx,cy-r*.88f); lineTo(cx+r*.68f,cy-r*.52f); lineTo(cx+r*.55f,cy+r*.43f); lineTo(cx,cy+r*.83f); lineTo(cx-r*.55f,cy+r*.43f); lineTo(cx-r*.68f,cy-r*.52f); close() }
        paint.style = Paint.Style.FILL; paint.color = Color.rgb(0,65,48); canvas.drawPath(path,paint)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = 7f; paint.color = green; paint.setShadowLayer(16f,0f,0f,green); canvas.drawPath(path,paint); paint.clearShadowLayer()
        paint.style = Paint.Style.FILL; paint.color = cyan; canvas.drawRoundRect(cx-15,cy-5,cx+15,cy+28,9f,9f,paint)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = 7f; canvas.drawArc(cx-12,cy-25,cx+12,cy+7,180f,180f,false,paint)
    }
}

private class WaveView(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    init { post(object : Runnable { override fun run() { phase += .13f; invalidate(); postDelayed(this,45) } }) }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w=width.toFloat(); val h=height.toFloat()
        p.style=Paint.Style.STROKE; p.strokeWidth=2f; p.color=Cyber.cyan; p.alpha=110
        c.drawRoundRect(2f,2f,w-2f,h-2f,16f,16f,p)
        p.strokeWidth=5f; p.alpha=255; p.setShadowLayer(12f,0f,0f,Cyber.cyan)
        val path=Path()
        for(i in 0..100) { val x=w*i/100f; val y=h*.5f + ((sin(i*.18+phase.toDouble())*.26 + sin(i*.07+phase.toDouble()*1.4)*.13)*h).toFloat()
            if(i==0) path.moveTo(x,y) else path.lineTo(x,y) }
        c.drawPath(path,p); p.clearShadowLayer()
    }
}


private class HackerHeroView(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    init { post(object : Runnable { override fun run() { phase += .045f; invalidate(); postDelayed(this, 38) } }) }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w=width.toFloat(); val h=height.toFloat()
        val cx=w/2f; val cy=h*.52f
        val glow=Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader=RadialGradient(cx,cy,h*.72f,intArrayOf(Color.argb(90,0,255,75),Color.argb(25,0,190,90),Color.TRANSPARENT),null,Shader.TileMode.CLAMP)
        }
        c.drawRect(0f,0f,w,h,glow)
        p.shader=null; p.style=Paint.Style.STROKE; p.strokeWidth=2f
        for(i in 0..9) {
            val x=(i-4.5f)*w*.105f
            p.color=Color.argb(95,0,255,95)
            val path=Path().apply { moveTo(cx+x, h*.08f); lineTo(cx+x, h*.2f); lineTo(cx+x*1.45f,h*.3f); lineTo(cx+x*1.45f,h*.58f) }
            c.drawPath(path,p)
            c.drawCircle(cx+x,h*.08f,3f,p)
        }
        p.style=Paint.Style.STROKE; p.strokeWidth=5f; p.color=Cyber.green
        p.setShadowLayer(15f,0f,0f,Cyber.green)
        val hex=Path().apply {
            moveTo(cx, h*.08f); lineTo(cx+w*.29f,h*.22f); lineTo(cx+w*.27f,h*.57f)
            lineTo(cx,h*.76f); lineTo(cx-w*.27f,h*.57f); lineTo(cx-w*.29f,h*.22f); close()
        }
        c.drawPath(hex,p); p.clearShadowLayer()
        // Hood silhouette
        val hood=Path().apply {
            moveTo(cx-w*.24f,h*.77f); lineTo(cx-w*.20f,h*.42f)
            quadTo(cx-w*.17f,h*.12f,cx,h*.14f); quadTo(cx+w*.17f,h*.12f,cx+w*.20f,h*.42f)
            lineTo(cx+w*.24f,h*.77f); quadTo(cx+w*.12f,h*.88f,cx,h*.86f); quadTo(cx-w*.12f,h*.88f,cx-w*.24f,h*.77f); close()
        }
        p.style=Paint.Style.FILL
        p.shader=LinearGradient(cx-w*.2f,h*.2f,cx+w*.2f,h*.85f,Color.rgb(0,45,29),Color.rgb(0,8,14),Shader.TileMode.CLAMP)
        c.drawPath(hood,p); p.shader=null
        p.style=Paint.Style.STROKE; p.strokeWidth=5f; p.color=Color.rgb(0,255,95); p.setShadowLayer(13f,0f,0f,Cyber.green)
        c.drawPath(hood,p); p.clearShadowLayer()
        // Face shadow and glowing eyes
        p.style=Paint.Style.FILL
        p.shader=LinearGradient(cx,h*.38f,cx,h*.68f,Color.rgb(0,5,9),Color.rgb(0,20,18),Shader.TileMode.CLAMP)
        c.drawOval(cx-w*.125f,h*.34f,cx+w*.125f,h*.69f,p); p.shader=null
        p.color=Cyber.green; p.setShadowLayer(12f,0f,0f,Cyber.green)
        c.drawOval(cx-w*.075f,h*.49f,cx-w*.025f,h*.515f,p)
        c.drawOval(cx+w*.025f,h*.49f,cx+w*.075f,h*.515f,p); p.clearShadowLayer()
        // Laptop and lock
        p.style=Paint.Style.FILL
        p.color=Color.rgb(1,18,22)
        c.drawRoundRect(cx-w*.19f,h*.69f,cx+w*.19f,h*.91f,10f,10f,p)
        p.style=Paint.Style.STROKE; p.strokeWidth=4f; p.color=Cyber.cyan; p.setShadowLayer(10f,0f,0f,Cyber.cyan)
        c.drawRoundRect(cx-w*.19f,h*.69f,cx+w*.19f,h*.91f,10f,10f,p); p.clearShadowLayer()
        p.style=Paint.Style.FILL; p.color=Cyber.green
        c.drawRoundRect(cx-9f,h*.76f,cx+9f,h*.82f,5f,5f,p)
        p.style=Paint.Style.STROKE; p.strokeWidth=3f
        c.drawArc(cx-7f,h*.72f,cx+7f,h*.79f,180f,180f,false,p)
        // Animated side sparks
        p.color=Cyber.green; p.strokeWidth=2f
        val pulse=7f+(sin(phase.toDouble()).toFloat()+1f)*5f
        c.drawCircle(cx-w*.31f,h*.44f,pulse,p); c.drawCircle(cx+w*.31f,h*.44f,pulse,p)
    }
}
