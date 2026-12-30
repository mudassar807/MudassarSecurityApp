package com.mudassar.securitypro

import android.app.KeyguardManager
import android.app.ActivityManager
import android.content.Context
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.StatFs
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.IDN
import java.net.URI
import java.util.Locale
import java.security.MessageDigest
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import com.example.mudassarsecuritypro.ui.components.CyberpunkBackground
import com.example.mudassarsecuritypro.ui.components.NeonGlowCard
import com.example.mudassarsecuritypro.ui.components.GlowingCircularScanner

private val Bg = Color(0xFF02090D)
private val Panel = Color(0xFF071820)
private val Green = Color(0xFF00FF88)
private val Cyan = Color(0xFF00D2FF)
private val Muted = Color(0xFF91ADB5)
private val Red = Color(0xFFFF3B5C)
private val Purple = Color(0xFFB042FF)
private val Amber = Color(0xFFFF9500)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(2, 9, 13)
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { MudassarApp() }
    }
}

private data class Module(val title: String, val subtitle: String, val color: Color, val symbol: String)

@Composable
private fun MudassarApp() {
    var page by remember { mutableStateOf("HOME") }
    var tab by remember { mutableStateOf("HOME") }
    val context = LocalContext.current
    // The home screen intentionally mirrors the requested eight core modules.
    // File and installed-app reviews remain available from the dedicated SCAN tab.
    val modules = listOf(
        Module("Security Check", "Device protection review", Red, "⚡"),
        Module("Link Checker", "Inspect links & messages", Cyan, "↗"),
        Module("Security Dashboard", "Device security status", Green, "盾"),
        Module("Device Info", "Hardware & Android", Purple, "▣"),
        Module("Privacy & OTP", "Protect private data", Amber, "◉"),
        Module("Screen Manager", "Screen & lock settings", Color(0xFFE45BDF), "▣"),
        Module("App Permissions", "This app's permissions", Cyan, "⬡"),
        Module("About Security Center", "App information", Color(0xFFFFD45C), "◆")
    )
    val activeGlow = when {
        page.contains("Security Check", true) -> Red
        page.contains("Link Checker", true) -> Cyan
        page.contains("Device Info", true) -> Purple
        page.contains("Privacy", true) -> Amber
        page.contains("Permission", true) -> Cyan
        else -> Green
    }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Green, secondary = Cyan,
        onBackground = Color.White, onSurface = Color.White
    )) {
        CyberpunkBackground(glowColor = activeGlow) {
        Surface(Modifier.fillMaxSize(), color = Color.Transparent) {
            Column(Modifier.fillMaxSize().padding(horizontal = 15.dp)) {
                if (page == "HOME" && tab == "HOME") {
                    LazyColumn(
                        Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 8.dp)
                    ) {
                        item { HomeHeader() }
                        item { SecurityHero() }
                        item { QuickDeviceMetrics() }
                        item {
                            Text("CYBER DEFENSE CENTER", color = Cyan, fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 2.dp, bottom = 1.dp))
                        }
                        items(modules.chunked(2)) { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                pair.forEach { module ->
                                    ModuleTile(module, Modifier.weight(1f)) { page = module.title }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else if (page != "HOME") {
                    Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("‹  BACK", color = Cyan, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { page = "HOME"; tab = "HOME" }.padding(8.dp))
                        Spacer(Modifier.weight(1f))
                        Text("MUDASSAR SECURITY PRO", color = Green, fontSize = 10.sp)
                    }
                    Text(page.uppercase(Locale.ROOT), color = Green, fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (page) {
                            "Security Check" -> SecurityCheckPage()
                            "Link Checker" -> LinkCheckerPage()
                            "File Scanner" -> FileScannerPage()
                            "App Scanner" -> AppScannerPage()
                            "Security Dashboard" -> DashboardPage()
                            "Device Info" -> DeviceInfoPage()
                            "Privacy & OTP" -> PrivacyPage()
                            "Screen Manager" -> ScreenManagerPage()
                            "App Permissions" -> PermissionsPage()
                            else -> AboutPage()
                        }
                    }
                } else {
                    OtherTab(tab) { page = it }
                    Spacer(Modifier.weight(1f))
                }
                BottomBar(tab) { selected ->
                    tab = selected
                    page = "HOME"
                }
            }
        }
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("♛", color = Color(0xFFFFD84D), fontSize = 29.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text("MUDASSAR SECURITY PRO", color = Color.White, fontSize = 17.sp,
                fontWeight = FontWeight.Black, lineHeight = 20.sp)
            Text("CYBER DEFENSE CENTER  •  v5.1.0", color = Green,
                fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
        }
        Box(Modifier.size(39.dp).border(1.4.dp, Green, RoundedCornerShape(13.dp))
            .background(Color(0xFF05251F), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Text("⚙", color = Green, fontSize = 22.sp)
        }
    }
}
@Composable
private fun SecurityHero() {
    val context = LocalContext.current
    val secure = remember { context.getSystemService(KeyguardManager::class.java).isDeviceSecure }
    val spin by rememberInfiniteTransition(label = "heroPulse").animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "heroRotation"
    )
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .border(1.8.dp, Green.copy(alpha = .95f), CutCornerShape(22.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF062D20), Color(0xFF031A20), Color(0xFF010609))),
                CutCornerShape(22.dp)
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("♛  MUDASSAR SECURITY PRO", color = Color(0xFFFFD84D),
            fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = .5.sp)
        Text("CYBER DEFENSE CENTER", color = Color.White, fontSize = 9.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(2.dp))
        Canvas(Modifier.fillMaxWidth().height(148.dp)) {
            val sw = 2.2.dp.toPx()
            val cx = size.width / 2f
            val cy = size.height * .50f
            // Circuit-board traces behind the shield.
            val trace = Green.copy(alpha = .30f)
            for (side in listOf(-1f, 1f)) {
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(cx + side * size.width * .12f, cy - size.height * .36f)
                    lineTo(cx + side * size.width * .30f, cy - size.height * .18f)
                    lineTo(cx + side * size.width * .43f, cy - size.height * .18f)
                    lineTo(cx + side * size.width * .49f, cy - size.height * .02f)
                    lineTo(cx + side * size.width * .43f, cy + size.height * .13f)
                    lineTo(cx + side * size.width * .30f, cy + size.height * .13f)
                }
                drawPath(p, trace, style = Stroke(sw, cap = StrokeCap.Round))
                drawCircle(Cyan.copy(alpha = .55f), 2.5.dp.toPx(),
                    androidx.compose.ui.geometry.Offset(cx + side * size.width * .49f, cy - size.height * .02f))
            }
            drawCircle(Green.copy(alpha = .08f), size.height * .48f, androidx.compose.ui.geometry.Offset(cx, cy))
            drawCircle(Cyan.copy(alpha = .28f), size.height * .42f,
                androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(sw))
            rotate(spin, androidx.compose.ui.geometry.Offset(cx, cy)) {
                drawArc(Green, -65f, 105f, false,
                    androidx.compose.ui.geometry.Offset(cx - size.height*.44f, cy - size.height*.44f),
                    androidx.compose.ui.geometry.Size(size.height*.88f, size.height*.88f),
                    style = Stroke(sw*1.8f, cap = StrokeCap.Round))
                drawArc(Cyan, 120f, 75f, false,
                    androidx.compose.ui.geometry.Offset(cx - size.height*.44f, cy - size.height*.44f),
                    androidx.compose.ui.geometry.Size(size.height*.88f, size.height*.88f),
                    style = Stroke(sw*1.8f, cap = StrokeCap.Round))
            }
            val shield = androidx.compose.ui.graphics.Path().apply {
                moveTo(cx, cy - size.height*.43f)
                lineTo(cx + size.height*.29f, cy - size.height*.29f)
                lineTo(cx + size.height*.25f, cy + size.height*.12f)
                quadraticTo(cx, cy + size.height*.43f, cx - size.height*.25f, cy + size.height*.12f)
                lineTo(cx - size.height*.29f, cy - size.height*.29f)
                close()
            }
            drawPath(shield, Brush.verticalGradient(listOf(Color(0xFF0CFF8B).copy(alpha=.32f), Color(0xFF063B4C).copy(alpha=.85f))))
            drawPath(shield, Green, style = Stroke(sw*2f, cap = StrokeCap.Round))
            // Lock symbol and keyhole.
            drawRoundRect(Cyan, androidx.compose.ui.geometry.Offset(cx-size.height*.105f,cy-size.height*.025f),
                androidx.compose.ui.geometry.Size(size.height*.21f,size.height*.16f),
                androidx.compose.ui.geometry.CornerRadius(size.height*.025f), style=Stroke(sw*1.8f))
            drawArc(Cyan,180f,180f,false,
                androidx.compose.ui.geometry.Offset(cx-size.height*.065f,cy-size.height*.13f),
                androidx.compose.ui.geometry.Size(size.height*.13f,size.height*.19f),
                style=Stroke(sw*1.8f))
            drawCircle(Cyan, sw*1.2f, androidx.compose.ui.geometry.Offset(cx,cy+size.height*.035f))
        }
        Text("MUDASSAR SECURITY PRO", color = Color.White, fontSize = 19.sp,
            fontWeight = FontWeight.Black, letterSpacing = .2.sp)
        Text("Your Cyber Defense Center", color = Cyan, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Row(
            Modifier.fillMaxWidth().border(1.4.dp, Green, CutCornerShape(12.dp))
                .background(Color(0xFF03120F), CutCornerShape(12.dp)).padding(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("LOCAL DEVICE STATUS", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Black)
                Text(if (secure) "SCREEN LOCK: ENABLED" else "SCREEN LOCK: NOT SET",
                    color = if (secure) Color(0xFF8CFFB8) else Amber, fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("No fake protection score • No false antivirus claim",
                    color = Muted, fontSize = 8.sp)
            }
            Text(if (secure) "✓" else "!", color = if (secure) Green else Amber,
                fontSize = 30.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun StatusPill(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Row(modifier.border(1.dp, tint.copy(alpha = .40f), RoundedCornerShape(8.dp))
        .background(Color(0xFF06131B), RoundedCornerShape(8.dp)).padding(vertical = 5.dp, horizontal = 5.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.width(4.dp))
        Text(value, color = tint, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}
@Composable
private fun ModuleTile(module: Module, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "tileGlow").animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "tilePulse"
    )
    Box(
        modifier.height(126.dp)
            .border(4.dp, module.color.copy(alpha = .10f + pulse * .10f), CutCornerShape(19.dp))
            .background(
                Brush.verticalGradient(
                    listOf(module.color.copy(alpha = .25f), Color(0xFF071820), Color(0xFF010609))
                ), CutCornerShape(19.dp)
            )
            .border(1.8.dp, module.color.copy(alpha = .82f + pulse * .18f), CutCornerShape(19.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val faint = module.color.copy(alpha = .20f + pulse * .12f)
            val sw = 1.4.dp.toPx()
            val cy = size.height * .43f
            val left = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, cy + 10.dp.toPx())
                lineTo(size.width * .12f, cy + 10.dp.toPx())
                lineTo(size.width * .25f, cy - 9.dp.toPx())
                lineTo(size.width * .38f, cy - 9.dp.toPx())
            }
            val right = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width, cy + 10.dp.toPx())
                lineTo(size.width * .88f, cy + 10.dp.toPx())
                lineTo(size.width * .75f, cy - 9.dp.toPx())
                lineTo(size.width * .62f, cy - 9.dp.toPx())
            }
            drawPath(left, faint, style = Stroke(sw))
            drawPath(right, faint, style = Stroke(sw))
            drawCircle(faint, 2.5.dp.toPx(), androidx.compose.ui.geometry.Offset(2.dp.toPx(), cy + 10.dp.toPx()))
            drawCircle(faint, 2.5.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width - 2.dp.toPx(), cy + 10.dp.toPx()))
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * .43f)
            drawCircle(module.color.copy(alpha = .07f + pulse * .07f), size.minDimension * .31f, center)
            drawCircle(module.color.copy(alpha = .18f + pulse * .16f), size.minDimension * .29f,
                center, style = Stroke(1.2.dp.toPx()))
            rotate(pulse * 18f - 9f, center) {
                drawArc(module.color.copy(alpha = .72f), -35f, 82f, false,
                    androidx.compose.ui.geometry.Offset(center.x - size.minDimension * .31f, center.y - size.minDimension * .31f),
                    androidx.compose.ui.geometry.Size(size.minDimension * .62f, size.minDimension * .62f),
                    style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
            // Short circuit-board traces give each tile the neon cyber-panel treatment.
            val bottomY = size.height - 5.dp.toPx()
            drawLine(faint, androidx.compose.ui.geometry.Offset(size.width * .12f, bottomY),
                androidx.compose.ui.geometry.Offset(size.width * .38f, bottomY), sw)
            drawLine(faint, androidx.compose.ui.geometry.Offset(size.width * .62f, bottomY),
                androidx.compose.ui.geometry.Offset(size.width * .88f, bottomY), sw)
        }
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NeonModuleIcon(module.title, module.color, Modifier.size(72.dp), pulse)
            Spacer(Modifier.height(3.dp))
            Text(
                module.title.uppercase(Locale.ROOT),
                color = Color.White,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                lineHeight = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                module.subtitle,
                color = module.color.copy(alpha = .92f),
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun NeonModuleIcon(
    title: String,
    tint: Color,
    modifier: Modifier = Modifier,
    pulse: Float = 0.7f
) {
    val orbit by rememberInfiniteTransition(label = "moduleIconOrbit").animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "moduleIconOrbitAngle"
    )
    Canvas(modifier) {
        val s = size.minDimension
        val sw = 2.8.dp.toPx()
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val glow = (.12f + pulse * .16f).coerceIn(.12f, .30f)
        drawCircle(
            Brush.radialGradient(listOf(tint.copy(alpha = glow), tint.copy(alpha = .035f), Color.Transparent),
                center = center, radius = s * .56f),
            radius = s * .56f, center = center
        )
        drawCircle(tint.copy(alpha = .13f), s * .47f, center)
        drawCircle(tint.copy(alpha = .32f), s * .43f, center, style = Stroke(sw * .55f))
        drawCircle(tint.copy(alpha = .88f), s * .36f, center, style = Stroke(sw * .85f))
        rotate(orbit, center) {
            drawArc(tint.copy(alpha = .95f), -62f, 72f, false,
                androidx.compose.ui.geometry.Offset(center.x - s*.47f, center.y - s*.47f),
                androidx.compose.ui.geometry.Size(s*.94f, s*.94f),
                style = Stroke(sw*1.15f, cap = StrokeCap.Round))
            drawArc(Color.White.copy(alpha = .65f), 128f, 24f, false,
                androidx.compose.ui.geometry.Offset(center.x - s*.47f, center.y - s*.47f),
                androidx.compose.ui.geometry.Size(s*.94f, s*.94f),
                style = Stroke(sw*.8f, cap = StrokeCap.Round))
        }
        for (angle in listOf(orbit, orbit + 180f)) {
            val rad = Math.toRadians(angle.toDouble())
            val point = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(rad).toFloat() * s * .47f,
                center.y + kotlin.math.sin(rad).toFloat() * s * .47f
            )
            drawCircle(tint, s*.035f, point)
        }
        when {
            title.contains("Security Check") -> {
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x,s*.13f); lineTo(s*.79f,s*.28f); lineTo(s*.73f,s*.61f)
                    quadraticTo(center.x,s*.90f,s*.27f,s*.61f); lineTo(s*.21f,s*.28f); close()
                }
                drawPath(p,tint.copy(alpha=.23f))
                drawPath(p,tint,style=Stroke(sw*1.55f,cap=StrokeCap.Round))
                drawLine(Color.White,androidx.compose.ui.geometry.Offset(center.x,s*.31f),
                    androidx.compose.ui.geometry.Offset(center.x,s*.55f),sw*1.7f,cap=StrokeCap.Round)
                drawCircle(Color.White,sw*.85f,androidx.compose.ui.geometry.Offset(center.x,s*.68f))
                val bolt=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.68f,s*.20f); lineTo(s*.54f,s*.42f); lineTo(s*.65f,s*.42f); lineTo(s*.48f,s*.65f)
                }
                drawPath(bolt,Color.White.copy(alpha=.88f),style=Stroke(sw*.9f,cap=StrokeCap.Round))
            }
            title.contains("Link Checker") -> {
                rotate(-42f,center) {
                    drawRoundRect(tint,androidx.compose.ui.geometry.Offset(s*.14f,s*.32f),
                        androidx.compose.ui.geometry.Size(s*.43f,s*.25f),androidx.compose.ui.geometry.CornerRadius(s*.12f),
                        style=Stroke(sw*1.9f))
                    drawRoundRect(tint,androidx.compose.ui.geometry.Offset(s*.43f,s*.43f),
                        androidx.compose.ui.geometry.Size(s*.43f,s*.25f),androidx.compose.ui.geometry.CornerRadius(s*.12f),
                        style=Stroke(sw*1.9f))
                    drawLine(Color.White,androidx.compose.ui.geometry.Offset(s*.39f,s*.57f),
                        androidx.compose.ui.geometry.Offset(s*.61f,s*.43f),sw*1.7f,cap=StrokeCap.Round)
                }
            }
            title.contains("Dashboard") -> {
                val p=androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x,s*.12f); lineTo(s*.80f,s*.27f); lineTo(s*.74f,s*.62f)
                    quadraticTo(center.x,s*.91f,s*.26f,s*.62f); lineTo(s*.20f,s*.27f); close()
                }
                drawPath(p,tint.copy(alpha=.22f)); drawPath(p,tint,style=Stroke(sw*1.5f))
                val check=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.34f,s*.50f); lineTo(s*.46f,s*.62f); lineTo(s*.69f,s*.37f)
                }
                drawPath(check,Color.White,style=Stroke(sw*2f,cap=StrokeCap.Round))
            }
            title.contains("Device Info") -> {
                drawRoundRect(tint.copy(alpha=.18f),androidx.compose.ui.geometry.Offset(s*.25f,s*.10f),
                    androidx.compose.ui.geometry.Size(s*.50f,s*.80f),androidx.compose.ui.geometry.CornerRadius(s*.09f))
                drawRoundRect(tint,androidx.compose.ui.geometry.Offset(s*.25f,s*.10f),
                    androidx.compose.ui.geometry.Size(s*.50f,s*.80f),androidx.compose.ui.geometry.CornerRadius(s*.09f),
                    style=Stroke(sw*1.5f))
                drawLine(Color.White,androidx.compose.ui.geometry.Offset(s*.37f,s*.23f),
                    androidx.compose.ui.geometry.Offset(s*.63f,s*.23f),sw*1.3f)
                drawLine(tint,androidx.compose.ui.geometry.Offset(s*.36f,s*.43f),
                    androidx.compose.ui.geometry.Offset(s*.64f,s*.43f),sw)
                drawLine(tint,androidx.compose.ui.geometry.Offset(s*.36f,s*.54f),
                    androidx.compose.ui.geometry.Offset(s*.64f,s*.54f),sw)
                drawCircle(tint,sw,androidx.compose.ui.geometry.Offset(center.x,s*.78f))
            }
            title.contains("Privacy") -> {
                val eye=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.10f,center.y); quadraticTo(center.x,s*.12f,s*.90f,center.y)
                    quadraticTo(center.x,s*.88f,s*.10f,center.y)
                }
                drawPath(eye,tint.copy(alpha=.18f)); drawPath(eye,tint,style=Stroke(sw*1.7f))
                drawCircle(tint,s*.17f,center); drawCircle(Color(0xFF071820),s*.07f,center)
                drawCircle(Color.White.copy(alpha=.8f),s*.025f,
                    androidx.compose.ui.geometry.Offset(center.x-s*.035f,center.y-s*.035f))
            }
            title.contains("Screen Manager") -> {
                drawRoundRect(tint.copy(alpha=.18f),androidx.compose.ui.geometry.Offset(s*.27f,s*.08f),
                    androidx.compose.ui.geometry.Size(s*.46f,s*.84f),androidx.compose.ui.geometry.CornerRadius(s*.10f))
                drawRoundRect(tint,androidx.compose.ui.geometry.Offset(s*.27f,s*.08f),
                    androidx.compose.ui.geometry.Size(s*.46f,s*.84f),androidx.compose.ui.geometry.CornerRadius(s*.10f),
                    style=Stroke(sw*1.5f))
                drawArc(tint,180f,180f,false,androidx.compose.ui.geometry.Offset(s*.40f,s*.33f),
                    androidx.compose.ui.geometry.Size(s*.20f,s*.22f),style=Stroke(sw*1.7f))
                drawRoundRect(tint,androidx.compose.ui.geometry.Offset(s*.38f,s*.47f),
                    androidx.compose.ui.geometry.Size(s*.24f,s*.22f),androidx.compose.ui.geometry.CornerRadius(s*.04f))
                drawCircle(Color.White,sw*.65f,androidx.compose.ui.geometry.Offset(center.x,s*.57f))
            }
            title.contains("Permissions") -> {
                val box=s*.22f
                listOf(androidx.compose.ui.geometry.Offset(s*.18f,s*.18f),androidx.compose.ui.geometry.Offset(s*.53f,s*.18f),
                    androidx.compose.ui.geometry.Offset(s*.18f,s*.53f),androidx.compose.ui.geometry.Offset(s*.53f,s*.53f))
                    .forEach { drawRoundRect(tint,it,androidx.compose.ui.geometry.Size(box,box),
                        androidx.compose.ui.geometry.CornerRadius(s*.035f)) }
                val shield=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.72f,s*.46f); lineTo(s*.91f,s*.54f); lineTo(s*.88f,s*.73f)
                    quadraticTo(s*.81f,s*.88f,s*.69f,s*.73f); lineTo(s*.66f,s*.54f); close()
                }
                drawPath(shield,Color(0xFF06131B)); drawPath(shield,tint,style=Stroke(sw*1.25f))
                val check=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.71f,s*.65f); lineTo(s*.77f,s*.71f); lineTo(s*.86f,s*.59f)
                }
                drawPath(check,Color.White,style=Stroke(sw,cap=StrokeCap.Round))
            }
            else -> {
                val crown=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.16f,s*.69f); lineTo(s*.10f,s*.30f); lineTo(s*.34f,s*.48f)
                    lineTo(center.x,s*.16f); lineTo(s*.66f,s*.48f); lineTo(s*.90f,s*.30f); lineTo(s*.84f,s*.69f); close()
                }
                drawPath(crown,tint.copy(alpha=.22f)); drawPath(crown,tint,style=Stroke(sw*1.5f,cap=StrokeCap.Round))
                drawLine(tint,androidx.compose.ui.geometry.Offset(s*.20f,s*.79f),
                    androidx.compose.ui.geometry.Offset(s*.80f,s*.79f),sw*1.5f,cap=StrokeCap.Round)
            }
        }
        val scanY=s*(.22f+.56f*pulse)
        drawLine(tint.copy(alpha=.38f),androidx.compose.ui.geometry.Offset(s*.25f,scanY),
            androidx.compose.ui.geometry.Offset(s*.75f,scanY),sw*.65f)
    }
}
@Composable
private fun SectionCard(title: String, body: String, tint: Color = Cyan) {
    NeonGlowCard(
        neonColor = tint,
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        cornerRadius = 15.dp
    ) {
        Text(title, color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))
        Text(body, color = Color.White, fontSize = 13.sp, lineHeight = 19.sp)
    }
}
@Composable
private fun ActionButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
        .border(1.3.dp, Cyan, RoundedCornerShape(15.dp)),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF062B3C), contentColor = Cyan),
        shape = RoundedCornerShape(15.dp)) { Text(label, fontWeight = FontWeight.ExtraBold) }
}
@Composable
private fun CyberEmblem(kind: String, tint: Color, modifier: Modifier = Modifier) {
    val glyph = when (kind) {
        "link" -> "🔗"
        "eye" -> "◎"
        "apps" -> "▦"
        "phone" -> "▣"
        "crown" -> "♛"
        else -> "🛡"
    }
    Box(
        modifier = modifier
            .border(2.dp, tint.copy(alpha = .9f), RoundedCornerShape(50))
            .background(tint.copy(alpha = .10f), RoundedCornerShape(50)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.fillMaxSize(.78f)
                .border(1.dp, tint.copy(alpha = .45f), RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Text(glyph, color = tint, fontSize = 42.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun CyberHero(title: String, subtitle: String, symbol: String, tint: Color) {
    val kind = when {
        title.contains("LINK") -> "link"
        title.contains("PRIVACY") -> "eye"
        title.contains("PERMISSION") -> "apps"
        title.contains("SCREEN") -> "phone"
        title.contains("ABOUT") -> "crown"
        title.contains("DEVICE") -> "phone"
        else -> "shield"
    }
    val pulse by rememberInfiniteTransition(label = "cyberHero").animateFloat(
        initialValue = .45f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "heroPulse"
    )
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)
        .border(1.6.dp, tint.copy(alpha = pulse), RoundedCornerShape(18.dp))
        .background(Brush.verticalGradient(listOf(tint.copy(alpha = .20f), Color(0xFF06151D), Color(0xFF02090D))), RoundedCornerShape(18.dp))
        .padding(vertical = 13.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(142.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val mid = size.height*.5f
                for (side in listOf(-1f,1f)) {
                    val p=androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width*.5f+side*size.width*.13f,mid)
                        lineTo(size.width*.5f+side*size.width*.29f,mid)
                        lineTo(size.width*.5f+side*size.width*.38f,mid-size.height*.20f)
                        lineTo(size.width*.5f+side*size.width*.48f,mid-size.height*.20f)
                    }
                    drawPath(p,tint.copy(alpha=.35f),style=Stroke(1.2.dp.toPx()))
                    drawCircle(tint.copy(alpha=.5f),2.dp.toPx(),androidx.compose.ui.geometry.Offset(size.width*.5f+side*size.width*.48f,mid-size.height*.20f))
                }
            }
            CyberEmblem(kind,tint,Modifier.size(100.dp))
        }
        Text(title, color = tint, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Text(subtitle, color = Color(0xFFE4F3F7), fontSize = 11.sp)
    }
}

@Composable
private fun NeonProgress(label: String, progress: Float, tint: Color, detail: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)
        .border(1.dp, tint.copy(alpha = .65f), RoundedCornerShape(13.dp))
        .background(tint.copy(alpha = .08f), RoundedCornerShape(13.dp)).padding(12.dp)) {
        Text(label, color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).background(Color(0xFF180E18), RoundedCornerShape(8.dp))) {
            Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(tint.copy(alpha = .65f), tint)), RoundedCornerShape(8.dp)))
        }
        Spacer(Modifier.height(6.dp))
        Text(detail, color = Color.White, fontSize = 10.sp)
    }
}
@Composable
private fun MetricCard(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier.border(1.dp, tint.copy(alpha = .75f), RoundedCornerShape(12.dp))
        .background(tint.copy(alpha = .08f), RoundedCornerShape(12.dp)).padding(vertical = 12.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = tint, fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}
@Composable
private fun DeviceHealthGraph() {
    val phase by rememberInfiniteTransition(label = "healthGraph").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "graphPhase"
    )
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)
        .border(1.dp, Green.copy(alpha = .65f), RoundedCornerShape(13.dp))
        .background(Color(0xFF04150E), RoundedCornerShape(13.dp)).padding(9.dp)) {
        Text("DEVICE METRICS VISUAL", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Canvas(Modifier.fillMaxWidth().height(68.dp)) {
            val points = 24
            val path = androidx.compose.ui.graphics.Path()
            for (i in 0 until points) {
                val x = size.width * i / (points - 1)
                val wave = ((i * 37 % 19) / 19f)
                val y = size.height * (.25f + wave * .55f + if (i / 4f < phase * 6) .04f else 0f)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, Green, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            for (i in 1..3) drawLine(Green.copy(alpha = .14f), androidx.compose.ui.geometry.Offset(0f, size.height*i/4),
                androidx.compose.ui.geometry.Offset(size.width, size.height*i/4), 1.dp.toPx())
        }
    }
}

private data class SecurityFinding(
    val title: String,
    val status: String,
    val detail: String,
    val recommendation: String,
    val passed: Boolean,
    val informational: Boolean = false
)

private fun openGooglePlayProtect(context: Context) {
    // Google Play Services exposes this settings destination on supported devices.
    // It is not a malware-scan API; the user starts the official scan in Google's UI.
    val playProtectIntent = Intent("com.google.android.gms.settings.VERIFY_APPS_SETTINGS")
        .setPackage("com.google.android.gms")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        if (playProtectIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(playProtectIntent)
        } else {
            context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            // Keep the app stable if the device manufacturer has no matching settings screen.
        }
    }
}

@Composable
private fun SecurityCheckPage() {
    val context = LocalContext.current
    val keyguard = context.getSystemService(KeyguardManager::class.java)
    val locked = keyguard?.isDeviceSecure == true
    val adbEnabled = Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
    val developerOptions = Settings.Global.getInt(
        context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
    ) == 1
    val automaticTime = Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME, 0) == 1

    val patch = Build.VERSION.SECURITY_PATCH
    val patchTime = runCatching {
        java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(patch)?.time
    }.getOrNull()
    val patchAgeDays = patchTime?.let {
        ((System.currentTimeMillis() - it).coerceAtLeast(0L) / 86_400_000L).toInt()
    }
    val patchOld = patchAgeDays == null || patchAgeDays > 365
    val patchLabel = when {
        patchAgeDays == null -> "Android did not report a security patch date ($patch)"
        patchAgeDays > 365 -> "$patch • $patchAgeDays days old"
        else -> "$patch • $patchAgeDays days ago"
    }

    val findings = listOf(
        SecurityFinding(
            "SCREEN LOCK",
            if (locked) "PASS" else "WARNING",
            if (locked) "A secure PIN, password or pattern is configured." else "No secure screen lock was detected.",
            if (locked) "Keep your PIN or password private." else "Open Android Security settings and set a PIN, password or pattern.",
            locked
        ),
        SecurityFinding(
            "USB DEBUGGING",
            if (adbEnabled) "WARNING" else "PASS",
            if (adbEnabled) "USB debugging is enabled. A trusted computer may receive debugging access after authorization." else "USB debugging is off.",
            if (adbEnabled) "Turn USB debugging off when you are not actively developing or debugging." else "No action needed.",
            !adbEnabled
        ),
        SecurityFinding(
            "DEVICE ENCRYPTION", "INFO",
            "This app cannot independently verify the live encryption state on this Android device.",
            "Review Security or Privacy settings on your phone, or check the device manufacturer's security documentation. This app cannot enable or change encryption.",
            true, informational = true
        ),
        SecurityFinding(
            "SECURITY PATCH",
            if (patchOld) "ATTENTION" else "PASS",
            if (patchOld) "$patchLabel. This app cannot confirm whether a newer update is available for your exact model." else patchLabel,
            if (patchOld) "Open System update and check for an update from your phone maker or carrier. Install it if one is offered; availability is model- and region-dependent." else "Keep automatic system updates enabled.",
            !patchOld
        ),
        SecurityFinding(
            "AUTOMATIC DATE & TIME",
            if (automaticTime) "PASS" else "WARNING",
            if (automaticTime) "Automatic network-provided date and time is enabled." else "Automatic date and time is turned off.",
            if (automaticTime) "No action needed." else "Enable automatic date and time in Android Date & time settings.",
            automaticTime
        ),
        SecurityFinding(
            "DEVELOPER OPTIONS",
            if (developerOptions) "INFO" else "PASS",
            if (developerOptions) "Developer options are enabled. This is not automatically unsafe." else "Developer options are off.",
            if (developerOptions) "If you do not use developer tools, review these settings and turn them off if appropriate." else "No action needed.",
            true, informational = developerOptions
        ),
        SecurityFinding(
            "ANDROID VERSION", "INFO",
            "Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}.",
            "Install system updates provided for your device.",
            true, informational = true
        )
    )

    val stages = listOf(
        "Checking screen lock configuration",
        "Reviewing USB debugging setting",
        "Checking automatic date and time",
        "Reviewing Android security patch",
        "Reviewing visible installed apps and sensitive permissions",
        "Preparing the local security report"
    )
    var scanning by remember { mutableStateOf(true) }
    var scanStep by remember { mutableIntStateOf(0) }
    var scanComplete by remember { mutableStateOf(false) }
    var wasCancelled by remember { mutableStateOf(false) }
    var appReview by remember { mutableStateOf<List<AppPermissionFinding>?>(null) }
    var appReviewError by remember { mutableStateOf("") }
    LaunchedEffect(scanning) {
        if (scanning) {
            scanStep = 0
            scanComplete = false
            wasCancelled = false
            appReview = null
            appReviewError = ""
            try {
                for (step in 1..stages.size) {
                    if (step == 5) {
                        appReview = withContext(Dispatchers.IO) { inspectLaunchableApps(context) }
                    }
                    delay(650)
                    scanStep = step
                }
                scanComplete = true
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                appReviewError = error.message ?: "Android did not allow the installed-app review."
                scanComplete = true
            } finally {
                scanning = false
            }
        }
    }

    val rotation by rememberInfiniteTransition(label = "securityScanShield").animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart),
        label = "securityShieldRotation"
    )
    val lightningPulse by rememberInfiniteTransition(label = "securityLightning").animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "securityLightningPulse"
    )
    val progressShimmer by rememberInfiniteTransition(label = "securityProgressShimmer").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "securityProgressShimmerOffset"
    )
    val warningCount = findings.count { !it.passed }
    val statusTitle = if (warningCount == 0) "ALL AVAILABLE CHECKS PASSED" else "$warningCount ITEM${if (warningCount == 1) "" else "S"} NEED ATTENTION"
    val statusTint = if (warningCount == 0) Green else Amber

    LazyColumn(
        modifier = Modifier.fillMaxSize().drawBehind {
            // Full-screen cyber HUD: circuit traces, side rails and a subtle radar ring.
            val redRail = Color(0xFFFF173F).copy(alpha = .62f)
            val cyanRail = Color(0xFF13DFFF).copy(alpha = .48f)
            val greenRail = Color(0xFF13F58A).copy(alpha = .42f)
            val sw = 1.6.dp.toPx()
            val left = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height*.02f); lineTo(size.width*.10f, size.height*.02f)
                lineTo(size.width*.16f, size.height*.06f); lineTo(size.width*.16f, size.height*.13f)
                lineTo(size.width*.08f, size.height*.17f); lineTo(0f, size.height*.21f)
            }
            val right = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width, size.height*.02f); lineTo(size.width*.90f, size.height*.02f)
                lineTo(size.width*.84f, size.height*.06f); lineTo(size.width*.84f, size.height*.13f)
                lineTo(size.width*.92f, size.height*.17f); lineTo(size.width, size.height*.21f)
            }
            drawPath(left, redRail, style = Stroke(sw*1.5f))
            drawPath(right, cyanRail, style = Stroke(sw*1.5f))
            for (i in 0..5) {
                val y = size.height*(.28f + i*.105f)
                drawLine(if (i%2==0) greenRail else cyanRail,
                    androidx.compose.ui.geometry.Offset(0f,y),
                    androidx.compose.ui.geometry.Offset(size.width*.035f,y), sw)
                drawLine(if (i%2==0) cyanRail else redRail,
                    androidx.compose.ui.geometry.Offset(size.width*.965f,y),
                    androidx.compose.ui.geometry.Offset(size.width,y), sw)
            }
            val radar = androidx.compose.ui.geometry.Offset(size.width*.82f,size.height*.62f)
            for (ring in 1..5) drawCircle(redRail.copy(alpha=.12f), size.minDimension*(.035f*ring),
                radar, style=Stroke(sw))
            for (tick in 0..31) {
                val a = tick * (Math.PI*2/32)
                val r = size.minDimension*.19f
                val p1 = androidx.compose.ui.geometry.Offset(radar.x+kotlin.math.cos(a).toFloat()*r,
                    radar.y+kotlin.math.sin(a).toFloat()*r)
                val p2 = androidx.compose.ui.geometry.Offset(radar.x+kotlin.math.cos(a).toFloat()*(r+5.dp.toPx()),
                    radar.y+kotlin.math.sin(a).toFloat()*(r+5.dp.toPx()))
                drawLine(if(tick%4==0) redRail else cyanRail,p1,p2,if(tick%4==0) 2.dp.toPx() else 1.dp.toPx())
            }
        },
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF10030A).copy(alpha=.92f),
                        Color(0xFF02070B).copy(alpha=.96f), Color.Black.copy(alpha=.94f))))
                    .padding(horizontal = 7.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("╲━━━━━━━━━━  ◈  ━━━━━━━━━━╱",
                    color = Cyan.copy(alpha=.75f), fontSize=10.sp, fontWeight=FontWeight.Bold)
                Text("SECURITY CHECK", color = Green, fontSize=24.sp,
                    fontWeight=FontWeight.Black, letterSpacing=1.1.sp)
                Text("╲━━━━━━━ CYBER DEFENSE SYSTEM ━━━━━━━╱",
                    color = Green.copy(alpha=.78f), fontSize=8.sp, fontWeight=FontWeight.Bold)
                Box(Modifier.fillMaxWidth().height(148.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val sw = 3.dp.toPx()
                        val cx = size.width*.5f
                        val cy = size.height*.5f
                        val glow = Color(0xFFFF173F).copy(alpha=lightningPulse*.22f)
                        val leftCircuit = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f,cy); lineTo(size.width*.22f,cy)
                            lineTo(size.width*.31f,cy-size.height*.18f)
                            lineTo(size.width*.39f,cy-size.height*.18f)
                        }
                        val rightCircuit = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width,cy); lineTo(size.width*.78f,cy)
                            lineTo(size.width*.69f,cy-size.height*.18f)
                            lineTo(size.width*.61f,cy-size.height*.18f)
                        }
                        drawPath(leftCircuit,glow,style=Stroke(sw*5f,cap=StrokeCap.Round))
                        drawPath(rightCircuit,glow,style=Stroke(sw*5f,cap=StrokeCap.Round))
                        drawPath(leftCircuit,Color(0xFFFF284B).copy(alpha=lightningPulse),
                            style=Stroke(sw,cap=StrokeCap.Round))
                        drawPath(rightCircuit,Color(0xFF12DFFF).copy(alpha=.72f),
                            style=Stroke(sw,cap=StrokeCap.Round))
                        val boltL = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width*.04f,cy+size.height*.30f)
                            lineTo(size.width*.18f,cy+size.height*.12f)
                            lineTo(size.width*.14f,cy-size.height*.02f)
                            lineTo(size.width*.31f,cy+size.height*.12f)
                        }
                        val boltR = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width*.96f,cy+size.height*.30f)
                            lineTo(size.width*.82f,cy+size.height*.12f)
                            lineTo(size.width*.86f,cy-size.height*.02f)
                            lineTo(size.width*.69f,cy+size.height*.12f)
                        }
                        drawPath(boltL,Color(0xFFFF173F).copy(alpha=lightningPulse),
                            style=Stroke(sw*2.2f,cap=StrokeCap.Round))
                        drawPath(boltR,Color(0xFFFF173F).copy(alpha=lightningPulse),
                            style=Stroke(sw*2.2f,cap=StrokeCap.Round))
                        rotate(rotation,androidx.compose.ui.geometry.Offset(cx,cy)) {
                            drawArc(Color(0xFFFF173F),-72f,95f,false,
                                androidx.compose.ui.geometry.Offset(cx-size.minDimension*.43f,cy-size.minDimension*.43f),
                                androidx.compose.ui.geometry.Size(size.minDimension*.86f,size.minDimension*.86f),
                                style=Stroke(sw*2f,cap=StrokeCap.Round))
                            drawArc(Color(0xFFFFA0B0),110f,45f,false,
                                androidx.compose.ui.geometry.Offset(cx-size.minDimension*.37f,cy-size.minDimension*.37f),
                                androidx.compose.ui.geometry.Size(size.minDimension*.74f,size.minDimension*.74f),
                                style=Stroke(sw,cap=StrokeCap.Round))
                        }
                        val shield = androidx.compose.ui.graphics.Path().apply {
                            moveTo(cx,cy-size.height*.47f)
                            cubicTo(cx+size.width*.15f,cy-size.height*.39f,cx+size.width*.27f,cy-size.height*.28f,cx+size.width*.25f,cy-size.height*.15f)
                            lineTo(cx+size.width*.21f,cy+size.height*.16f)
                            cubicTo(cx+size.width*.18f,cy+size.height*.37f,cx+size.width*.07f,cy+size.height*.46f,cx,cy+size.height*.48f)
                            cubicTo(cx-size.width*.07f,cy+size.height*.46f,cx-size.width*.18f,cy+size.height*.37f,cx-size.width*.21f,cy+size.height*.16f)
                            lineTo(cx-size.width*.25f,cy-size.height*.15f)
                            cubicTo(cx-size.width*.27f,cy-size.height*.28f,cx-size.width*.15f,cy-size.height*.39f,cx,cy-size.height*.47f)
                            close()
                        }
                        drawPath(shield,Brush.verticalGradient(listOf(Color(0xFF790019),Color(0xFF26030D),Color.Black)))
                        drawPath(shield,Color(0xFFFF143D).copy(alpha=lightningPulse*.30f),
                            style=Stroke(sw*12f,cap=StrokeCap.Round))
                        drawPath(shield,Color(0xFFFF234C),style=Stroke(sw*5f,cap=StrokeCap.Round))
                        drawPath(shield,Color(0xFFFF9EAD),style=Stroke(sw*2f,cap=StrokeCap.Round))
                        drawPath(shield,Color(0xFFFFE0E5),style=Stroke(sw*.8f))
                    }
                    Text("!", color=Color(0xFFFFB0BD), fontSize=56.sp,fontWeight=FontWeight.Black)
                }
                Text(if(scanning) "SCANNING DEVICE SETTINGS..." else if(scanComplete) "SECURITY CHECK COMPLETE" else "SCAN CANCELLED",
                    color=Color(0xFFFF344F),fontSize=19.sp,fontWeight=FontWeight.Black,
                    letterSpacing=.5.sp,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                Text(if(scanning) "Reviewing security settings available to this app"
                    else if(scanComplete) "Your local device check is ready"
                    else "The local check was stopped before completion",
                    color=Color.White,fontSize=12.sp,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(Modifier.height(9.dp))
                Row(Modifier.fillMaxWidth().height(66.dp),verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).height(48.dp)
                        .background(Color(0xFF21000A),CutCornerShape(9.dp))
                        .border(2.5.dp,Color(0xFFFF385C),CutCornerShape(9.dp))
                        .padding(4.dp).clip(CutCornerShape(6.dp))) {
                        val progress = if(scanComplete) 1f else (scanStep/stages.size.toFloat()).coerceIn(0f,1f)
                        Box(Modifier.fillMaxWidth(progress).fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF8A001D),
                                Color(0xFFFF123F),Color(0xFFFF4A66))),CutCornerShape(5.dp)))
                        Canvas(Modifier.fillMaxSize()) {
                            var x = -size.height
                            while(x<size.width) {
                                drawLine(Color(0xFFFFD2DA).copy(alpha=.46f),
                                    androidx.compose.ui.geometry.Offset(x,size.height),
                                    androidx.compose.ui.geometry.Offset(x+size.height,0f),2.3.dp.toPx())
                                x += 17.dp.toPx()
                            }
                            for(t in 1..23) {
                                val tx=size.width*t/24f
                                drawLine(Color.White.copy(alpha=.30f),
                                    androidx.compose.ui.geometry.Offset(tx,size.height*.12f),
                                    androidx.compose.ui.geometry.Offset(tx,size.height*.88f),1.dp.toPx())
                            }
                        }
                        if(scanning || scanComplete) {
                            Box(Modifier.align(Alignment.CenterStart)
                                .offset(x=(progressShimmer*220).dp)
                                .width(24.dp).fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(Color.Transparent,
                                    Color.White.copy(alpha=.95f),Color(0xFFFFD7DE),Color.Transparent))))
                        }
                    }
                    Spacer(Modifier.width(7.dp))
                    Box(Modifier.width(78.dp).height(57.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFF294B),Color(0xFF710018))),CutCornerShape(12.dp))
                        .border(2.dp,Color(0xFFFFA0AF),CutCornerShape(12.dp)),
                        contentAlignment=Alignment.Center) {
                        Text("${if(scanComplete) 100 else scanStep*100/stages.size}%",
                            color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Black)
                    }
                }
                Text("${if(scanComplete) 100 else scanStep*100/stages.size}%",
                    color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Black)
                Spacer(Modifier.height(5.dp))
                stages.forEachIndexed { index, stage ->
                    Row(Modifier.fillMaxWidth().padding(vertical=3.dp),
                        verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(25.dp).border(2.dp,
                            when { index<scanStep -> Green; scanning && index==scanStep -> Color.White; else -> Muted.copy(alpha=.65f) },
                            RoundedCornerShape(50)).background(
                            if(index<scanStep) Green.copy(alpha=.16f) else Color.Transparent,RoundedCornerShape(50)),
                            contentAlignment=Alignment.Center) {
                            if(index<scanStep) {
                                Canvas(Modifier.fillMaxSize().padding(5.dp)) {
                                    val p=androidx.compose.ui.graphics.Path().apply {
                                        moveTo(size.width*.10f,size.height*.52f)
                                        lineTo(size.width*.40f,size.height*.82f)
                                        lineTo(size.width*.92f,size.height*.15f)
                                    }
                                    drawPath(p,Green,style=Stroke(3.dp.toPx(),cap=StrokeCap.Round))
                                }
                            } else if(scanning && index==scanStep) {
                                CircularProgressIndicator(Modifier.size(15.dp),color=Color.White,strokeWidth=2.dp)
                            } else {
                                Box(Modifier.size(5.dp).background(Muted,RoundedCornerShape(50)))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(stage,color=if(index<scanStep) Color.White else Muted,
                            fontSize=12.sp,lineHeight=15.sp,fontWeight=FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().heightIn(min=88.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF26000A),Color(0xFF090208))),CutCornerShape(8.dp))
                    .border(2.dp,Color(0xFFFF2348),CutCornerShape(8.dp))
                    .padding(horizontal=12.dp,vertical=10.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(56.dp),contentAlignment=Alignment.Center) {
                            Canvas(Modifier.fillMaxSize()) {
                                val p=androidx.compose.ui.graphics.Path().apply {
                                    moveTo(size.width*.5f,size.height*.06f)
                                    lineTo(size.width*.96f,size.height*.92f)
                                    lineTo(size.width*.04f,size.height*.92f);close()
                                }
                                drawPath(p,Color(0xFFFF163E).copy(alpha=.16f))
                                drawPath(p,Color(0xFFFF385A),style=Stroke(3.dp.toPx()))
                                drawLine(Color(0xFFFFB7C3),
                                    androidx.compose.ui.geometry.Offset(size.width*.5f,size.height*.28f),
                                    androidx.compose.ui.geometry.Offset(size.width*.5f,size.height*.61f),4.dp.toPx(),cap=StrokeCap.Round)
                                drawCircle(Color(0xFFFFB7C3),2.5.dp.toPx(),
                                    androidx.compose.ui.geometry.Offset(size.width*.5f,size.height*.76f))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.width(2.dp).height(64.dp).background(Color(0xFFFF2348)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("STAY ALERT",color=Color(0xFFFF344F),fontSize=18.sp,fontWeight=FontWeight.Black)
                            Text("Keep your device safe!",color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold)
                            Text("For malware checks, use Google Play Protect.",
                                color=Color(0xFFFFB8C4),fontSize=10.sp,lineHeight=13.sp)
                        }
                        Box(Modifier.size(44.dp).border(2.dp,Green,CutCornerShape(8.dp))
                            .background(Color(0xFF032A20),CutCornerShape(8.dp)),contentAlignment=Alignment.Center) {
                            Text("⬡",color=Green,fontSize=30.sp,fontWeight=FontWeight.Black)
                        }
                    }
                }
                Spacer(Modifier.height(9.dp))
                if(scanning) {
                    Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
                        Button(onClick={scanning=false;scanComplete=false;wasCancelled=true},
                            modifier=Modifier.fillMaxWidth(.76f).height(58.dp)
                                .background(Brush.horizontalGradient(listOf(Color(0xFF5B0015),Color(0xFFFF123F),Color(0xFF5B0015))),CutCornerShape(8.dp))
                                .border(3.dp,Color(0xFFFF7188),CutCornerShape(8.dp)),
                            colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent,contentColor=Color.White),
                            shape=CutCornerShape(8.dp),contentPadding=PaddingValues(8.dp),
                            elevation=ButtonDefaults.buttonElevation(defaultElevation=7.dp)) {
                            Text("■   CANCEL SCAN",fontSize=16.sp,fontWeight=FontWeight.Black,letterSpacing=.7.sp)
                        }
                    }
                } else if(scanComplete) {
                    Button(onClick={openGooglePlayProtect(context)},
                        modifier=Modifier.fillMaxWidth().height(48.dp).border(2.dp,Green,CutCornerShape(8.dp)),
                        colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF043A2B),contentColor=Green),
                        shape=CutCornerShape(8.dp)) {
                        Text("OPEN GOOGLE PLAY PROTECT",fontWeight=FontWeight.Black,fontSize=12.sp)
                    }
                    Spacer(Modifier.height(7.dp))
                    Button(onClick={scanning=true},
                        modifier=Modifier.fillMaxWidth().height(50.dp).border(2.dp,Cyan,CutCornerShape(8.dp)),
                        colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF042B3B),contentColor=Cyan),
                        shape=CutCornerShape(8.dp)) {
                        Text("↻  RUN SECURITY CHECK AGAIN",fontWeight=FontWeight.Black,fontSize=12.sp)
                    }
                }
            }
        }
        if (scanComplete) {
            item {
                Row(
                    Modifier.fillMaxWidth()
                        .border(1.4.dp, statusTint, RoundedCornerShape(14.dp))
                        .background(statusTint.copy(alpha=.10f), RoundedCornerShape(14.dp))
                        .padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (warningCount == 0) "✓" else "!", color = statusTint, fontSize = 26.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(statusTitle, color = statusTint, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Text("${findings.size} local checks reviewed • No fake security score",
                            color = Color.White, fontSize = 11.sp)
                    }
                }
            }
            item {
                val passedCount = findings.count { it.passed && !it.informational }
                val attentionCount = findings.count { !it.passed }
                val infoCount = findings.count { it.informational }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricCard("PASSED", passedCount.toString(), Green, Modifier.weight(1f))
                    MetricCard("ATTENTION", attentionCount.toString(), Amber, Modifier.weight(1f))
                    MetricCard("INFO", infoCount.toString(), Cyan, Modifier.weight(1f))
                }
            }
            item {
                Text("CHECK RESULTS", color = Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            item {
                val reviewedCount = appReview?.size ?: 0
                SectionCard(
                    "INSTALLED APP PERMISSION REVIEW",
                    when {
                        appReviewError.isNotBlank() -> "App review could not complete: $appReviewError"
                        appReview == null -> "Android did not return an app review result."
                        reviewedCount == 0 -> "No visible launcher apps with declared dangerous permissions were returned. Android may hide some installed apps."
                        else -> "$reviewedCount visible apps request one or more Android dangerous permissions. Review the app names and permissions below; a sensitive permission does not prove an app is malicious."
                    },
                    if (appReviewError.isNotBlank()) Amber else Cyan
                )
            }
            if (appReview != null) {
                if (appReview!!.isNotEmpty()) {
                    items(appReview!!.take(20)) { app ->
                        SectionCard(
                            app.appName,
                            app.packageName + "\nSensitive permissions: " + app.permissions.joinToString(", "),
                            Amber
                        )
                    }
                }
            }
            item {
                SectionCard(
                    "GOOGLE PLAY PROTECT",
                    "Use Google's built-in protection to scan installed apps for harmful behavior. Tap the button, then choose Scan in the Google Play Protect screen. Mudassar Security Pro cannot read or invent Google's scan result.",
                    Green
                )
                ActionButton("OPEN GOOGLE PLAY PROTECT  →") {
                    openGooglePlayProtect(context)
                }
                SectionCard(
                    "MALWARE SCAN LIMITATION",
                    "This app's local review is not an antivirus scan. The official Play Protect scan runs separately inside Google Play services / Google Play Store.",
                    Red
                )
            }
            items(findings) { finding ->
                val tint = when {
                    finding.informational -> Cyan
                    finding.passed -> Green
                    else -> Amber
                }
                Column(
                    Modifier.fillMaxWidth()
                        .border(1.2.dp, tint.copy(alpha=.85f), RoundedCornerShape(13.dp))
                        .background(Brush.verticalGradient(listOf(tint.copy(alpha=.12f), Panel, Bg)), RoundedCornerShape(13.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(finding.title, color = tint, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f))
                        Text(finding.status, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(finding.detail, color = Color.White, fontSize = 12.sp, lineHeight = 17.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("RECOMMENDATION", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(finding.recommendation, color = Color(0xFFD6E5E8), fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
            item {
                ActionButton("OPEN ANDROID SECURITY SETTINGS") {
                    context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                }
            }
            item {
                ActionButton("OPEN DATE & TIME SETTINGS") {
                    context.startActivity(Intent(Settings.ACTION_DATE_SETTINGS))
                }
            }
            item {
                ActionButton("OPEN SECURITY SETTINGS / PLAY PROTECT") {
                    runCatching { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) }
                        .onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                }
            }
            item {
                ActionButton("CHECK SYSTEM UPDATE") {
                    runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                }
            }
            item {
                SectionCard(
                    "IMPORTANT LIMITATION",
                    "This module checks readable Android settings and reviews dangerous permissions declared by visible launcher apps. Android package-visibility rules may hide apps. Permission requests are not proof of malware. This app does not inspect other apps' private code or replace Google Play Protect; run Play Protect from Android Security settings for malware protection.",
                    Amber
                )
            }
            item { ActionButton("RUN CHECK AGAIN") { scanning = true } }
        } else if (wasCancelled) {
            item { SectionCard("SCAN CANCELLED", "No full report was generated. You can run the local security check again.", Amber) }
        }
    }
}

private data class LinkFinding(val title: String, val detail: String, val risky: Boolean)

private fun inspectLink(raw: String): List<LinkFinding> {
    val input = raw.trim()
    if (input.isEmpty()) return listOf(LinkFinding("Enter a link first", "Paste a URL or message to inspect.", false))

    // Find web addresses inside either a pasted URL or a longer message.
    val urlPattern = Regex(
        "(?i)(?:(?:https?://|www\\.)[^\\s<>]+|(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,}(?:/[^\\s<>]*)?)"
    )
    val candidates = urlPattern.findAll(input)
        .map { it.value.trimEnd('.', ',', ')', ']', '!', '?', ';', ':') }
        .distinct()
        .take(5)
        .toList()

    if (candidates.isEmpty()) {
        return listOf(LinkFinding("No web link found", "The text does not contain a recognizable website address. Check the message manually and do not share OTPs or passwords.", false))
    }

    val findings = mutableListOf<LinkFinding>()
    candidates.forEachIndexed { index, candidate ->
        val normalized = when {
            candidate.startsWith("www.", true) -> "https://$candidate"
            candidate.startsWith("http://", true) || candidate.startsWith("https://", true) -> candidate
            else -> "https://$candidate"
        }
        val uri = try { URI(normalized) } catch (_: Exception) { null }
        val host = uri?.host?.lowercase(Locale.ROOT)
        val prefix = if (candidates.size > 1) "Link ${index + 1}: " else ""

        if (uri == null || host.isNullOrBlank() || host.startsWith(".") || host.endsWith(".")) {
            findings.add(LinkFinding(prefix + "Could not validate this address", candidate, true))
            return@forEachIndexed
        }

        var warnings = 0
        if (uri.scheme.equals("http", true)) {
            findings.add(LinkFinding(prefix + "Unencrypted HTTP", "The connection does not use HTTPS. Avoid entering passwords or payment details.", true)); warnings++
        }
        if (host.matches(Regex("\\d{1,3}(\\.\\d{1,3}){3}"))) {
            findings.add(LinkFinding(prefix + "IP-address destination", "The link points directly to an IP address rather than a normal domain.", true)); warnings++
        }
        if (host.split('.').any { it.startsWith("xn--") }) {
            findings.add(LinkFinding(prefix + "Encoded international domain", "This domain uses encoded characters. Check carefully for look-alike characters.", true)); warnings++
        }
        if (host.count { it == '-' } >= 3 || host.length > 45) {
            findings.add(LinkFinding(prefix + "Unusual domain format", "The domain has patterns sometimes used in deceptive links.", true)); warnings++
        }
        if (Regex("(?i)(login|verify|secure|account|wallet|bank|update|otp)").containsMatchIn(candidate)) {
            findings.add(LinkFinding(prefix + "Sensitive-action wording", "The address mentions account verification or credentials. Never share OTPs or passwords.", true)); warnings++
        }
        if (uri.rawAuthority?.contains("@") == true) {
            findings.add(LinkFinding(prefix + "Misleading address format", "An @ symbol in the address section can hide the real destination.", true)); warnings++
        }
        if (warnings == 0) findings.add(LinkFinding(prefix + "No obvious warning pattern found", "This limited offline check found no common red flags. It does NOT prove the link is safe.", false))
    }
    return findings
}

@Composable
private fun LinkCheckerPage() {
    val clipboardManager = LocalClipboardManager.current
    var text by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<List<LinkFinding>>(emptyList()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        item { CyberHero("LINK CHECKER", "Inspect suspicious links and messages", "↗", Cyan) }
        item {
            Text("PASTE A URL OR SUSPICIOUS MESSAGE", color = Cyan, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
            Text("Analysis stays on this device.", color = Muted, fontSize = 12.sp)
        }
        item {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                label = { Text("URL or message") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Cyan, focusedLabelColor = Cyan, cursorColor = Green,
                    unfocusedBorderColor = Muted, focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { text = clipboardManager.getText()?.text.orEmpty() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)
                ) { Text("PASTE") }
                OutlinedButton(
                    onClick = { text = ""; result = emptyList() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Muted)
                ) { Text("CLEAR") }
            }
        }
        item { ActionButton("ANALYZE LINK") { result = inspectLink(text) } }
        if (result.isNotEmpty()) {
            val risky = result.any { it.risky }
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GlowingCircularScanner(
                        progress = 1f,
                        neonColor = if (risky) Red else Cyan,
                        centerText = if (risky) "REVIEW" else "CHECK"
                    )
                }
            }
            item {
                NeonProgress(
                    if (risky) "REVIEW WARNINGS" else "LOCAL PATTERN CHECK",
                    1f, if (risky) Red else Cyan,
                    if (risky) "Potential warning patterns found" else "No obvious warning pattern found"
                )
            }
            items(result) { finding ->
                SectionCard(finding.title, finding.detail, if (finding.risky) Red else Green)
            }
        }
        item {
            SectionCard(
                "IMPORTANT LIMITATION",
                "This offline check looks for common suspicious URL patterns only. It does not query a live threat-intelligence database or guarantee safety. A clean result does not prove a link is safe.",
                Amber
            )
        }
    }
}
private data class FileScanResult(val name: String, val size: Long, val sha256: String, val findings: List<String>, val status: String, val safe: Boolean)

private fun scanSelectedFile(context: android.content.Context, uri: Uri): FileScanResult {
    val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: "Selected file"
    val findings = mutableListOf<String>()
    val digest = MessageDigest.getInstance("SHA-256")
    val preview = ByteArrayOutputStream()
    var total = 0L
    context.contentResolver.openInputStream(uri)?.use { stream ->
        val buffer = ByteArray(8192)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            total += count
            if (total > 100L * 1024L * 1024L) throw IllegalArgumentException("File is larger than the 100 MB scan limit.")
            digest.update(buffer, 0, count)
            if (preview.size() < 512 * 1024) {
                val keep = minOf(count, 512 * 1024 - preview.size())
                preview.write(buffer, 0, keep)
            }
        }
    } ?: throw IllegalArgumentException("Could not open the selected file.")
    val previewBytes = preview.toByteArray()
    val sample = previewBytes.toString(Charsets.UTF_8).lowercase(Locale.ROOT)
    val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
    val header = when {
        previewBytes.size >= 4 && previewBytes[0] == 0x7f.toByte() && previewBytes[1] == 0x45.toByte() && previewBytes[2] == 0x4c.toByte() && previewBytes[3] == 0x46.toByte() -> "ELF executable"
        previewBytes.size >= 2 && previewBytes[0] == 0x4d.toByte() && previewBytes[1] == 0x5a.toByte() -> "Windows executable (MZ)"
        previewBytes.size >= 4 && previewBytes.copyOfRange(0, 4).contentEquals(byteArrayOf(0x64, 0x65, 0x78, 0x0a)) -> "Android DEX bytecode"
        previewBytes.size >= 5 && previewBytes.copyOfRange(0, 5).toString(Charsets.US_ASCII) == "%PDF-" -> "PDF document"
        previewBytes.size >= 8 && previewBytes.copyOfRange(0, 8).contentEquals(byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)) -> "PNG image"
        previewBytes.size >= 3 && previewBytes[0] == 0xff.toByte() && previewBytes[1] == 0xd8.toByte() && previewBytes[2] == 0xff.toByte() -> "JPEG image"
        previewBytes.size >= 4 && previewBytes[0] == 0x50.toByte() && previewBytes[1] == 0x4b.toByte() -> "ZIP archive"
        previewBytes.size >= 2 && previewBytes[0] == 0x1f.toByte() && previewBytes[1] == 0x8b.toByte() -> "GZIP archive"
        else -> "Unknown or text-based format"
    }
    if (header.contains("executable") || header.contains("bytecode")) {
        findings.add("File signature indicates $header. Do not install or run it unless you trust the source.")
    }
    val expected = when (ext) {
        "pdf" -> "PDF document"
        "png" -> "PNG image"
        "jpg", "jpeg" -> "JPEG image"
        "apk", "zip" -> "ZIP archive"
        "dex" -> "Android DEX bytecode"
        "exe", "dll" -> "Windows executable (MZ)"
        else -> null
    }
    if (expected != null && header != expected) {
        findings.add("File extension says .$ext but the detected header is $header. The extension may be misleading.")
    }
    if (ext in listOf("apk", "exe", "bat", "cmd", "com", "scr", "js", "vbs", "ps1", "sh")) {
        findings.add("Executable or script file type: .$ext. Only open it if you trust its source.")
    }
    val patterns = listOf(
        "powershell -enc" to "Encoded PowerShell command pattern",
        "cmd.exe /c" to "Windows command execution pattern",
        "chmod +x" to "Shell executable permission command",
        "runtime.getruntime().exec" to "Java process execution pattern",
        "http://" to "Unencrypted web address found in file content",
        "eval(" to "Dynamic code evaluation pattern"
    )
    patterns.forEach { (pattern, label) -> if (sample.contains(pattern)) findings.add(label) }
    if (total == 0L) findings.add("The selected file is empty.")
    val hash = digest.digest().joinToString("") { "%02x".format(it) }
    val safe = findings.isEmpty()
    return FileScanResult(name, total, hash, findings, if (safe) "No configured warning patterns detected" else "Review recommended", safe)
}

@Composable
private fun FileScannerPage() {
    val context = LocalContext.current
    var error by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<FileScanResult?>(null) }
    var scanning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            error = ""
            result = null
            scanning = true
            scope.launch {
                try { result = withContext(Dispatchers.IO) { scanSelectedFile(context, uri) } }
                catch (e: Exception) { error = e.message ?: "Could not scan this file." }
                finally { scanning = false }
            }
        }
    }
    Text("Choose a file on your phone. The app reads the selected file locally and calculates its SHA-256 fingerprint.", color = Muted, fontSize = 13.sp)
    Spacer(Modifier.height(12.dp))
    ActionButton(if (scanning) "SCANNING FILE…" else "CHOOSE FILE & SCAN") { if (!scanning) picker.launch(arrayOf("*/*")) }
    if (scanning) SectionCard("Scanning", "Reading file and calculating SHA-256 fingerprint…", Cyan)
    if (error.isNotBlank()) SectionCard("Scan error", error, Red)
    result?.let { scan ->
        SectionCard("File", scan.name)
        SectionCard("Size", scan.size.toString() + " bytes")
        SectionCard("SHA-256 fingerprint", scan.sha256, Cyan)
        SectionCard("Local result", scan.status, if (scan.safe) Green else Amber)
        scan.findings.forEach { SectionCard("Warning", it, Amber) }
        SectionCard("Important limitation", "This is a real local file inspection with hashing and basic pattern checks, not a full antivirus engine. It does not compare against a global malware database or prove a file is safe. Use Google Play Protect for Android app malware checks.", Red)
    }
}

private data class AppPermissionFinding(val appName: String, val packageName: String, val permissions: List<String>)

private fun inspectLaunchableApps(context: android.content.Context): List<AppPermissionFinding> {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val activities = if (Build.VERSION.SDK_INT >= 33)
        pm.queryIntentActivities(launcher, android.content.pm.PackageManager.ResolveInfoFlags.of(0))
    else @Suppress("DEPRECATION") pm.queryIntentActivities(launcher, 0)
    return activities.mapNotNull { resolve ->
        val appInfo = resolve.activityInfo?.applicationInfo ?: return@mapNotNull null
        if (appInfo.packageName == context.packageName) return@mapNotNull null
        try {
            val pkg = if (Build.VERSION.SDK_INT >= 33)
                pm.getPackageInfo(appInfo.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(android.content.pm.PackageManager.GET_PERMISSIONS.toLong()))
            else @Suppress("DEPRECATION") pm.getPackageInfo(appInfo.packageName, android.content.pm.PackageManager.GET_PERMISSIONS)
            val risky = pkg.requestedPermissions.orEmpty().mapIndexedNotNull { index, permission ->
                val isDangerous = try {
                    val p = pm.getPermissionInfo(permission, 0)
                    (p.protectionLevel and android.content.pm.PermissionInfo.PROTECTION_MASK_BASE) == android.content.pm.PermissionInfo.PROTECTION_DANGEROUS
                } catch (_: Exception) { false }
                if (!isDangerous) null else {
                    val granted = (pkg.requestedPermissionsFlags?.getOrNull(index) ?: 0) and android.content.pm.PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
                    permission.substringAfterLast('.') + if (granted) " — GRANTED" else " — NOT GRANTED"
                }
            }.distinct().sorted()
            if (risky.isEmpty()) null else AppPermissionFinding(
                pm.getApplicationLabel(appInfo).toString(), appInfo.packageName, risky
            )
        } catch (_: Exception) { null }
    }.distinctBy { it.packageName }.sortedBy { it.appName.lowercase(Locale.ROOT) }
}

@Composable
private fun AppScannerPage() {
    val context = LocalContext.current
    var findings by remember { mutableStateOf<List<AppPermissionFinding>?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    ActionButton(if (scanning) "REVIEWING APPS…" else "REVIEW APP PERMISSIONS") {
        if (!scanning) {
            scanning = true
            error = ""
            findings = null
            scope.launch {
                try { findings = withContext(Dispatchers.IO) { inspectLaunchableApps(context) } }
                catch (e: Exception) { error = e.message ?: "Could not review apps." }
                finally { scanning = false }
            }
        }
    }
    if (scanning) SectionCard("Review in progress", "Reading permission declarations for apps visible to Android…", Cyan)
    if (error.isNotBlank()) SectionCard("Review error", error, Red)
    findings?.let { list ->
        SectionCard("Apps reviewed", "Reviewed " + list.size + " launchable apps with declared dangerous permissions. This is a permission review, not a malware scan.", Cyan)
        if (list.isEmpty()) SectionCard("No findings in visible apps", "No launchable apps with declared dangerous permissions were returned by Android. Some apps may not be visible because of Android package-visibility rules.", Green)
        list.forEach { app ->
            SectionCard(app.appName, app.packageName + "\nSensitive permission declarations: " + app.permissions.joinToString(", "), Amber)
        }
    }
    SectionCard("Important limitation", "Android limits which installed apps this app can see. This review checks declared dangerous permissions for visible launchable apps; it does not inspect app code, prove malware presence, or replace Google Play Protect.", Red)
    ActionButton("OPEN GOOGLE PLAY PROTECT") {
        openGooglePlayProtect(context)
    }
}

private data class DeviceMetrics(
    val batteryPercent: Int,
    val charging: Boolean,
    val storageUsedPercent: Int,
    val storageFree: String,
    val ramUsedPercent: Int,
    val network: String
)

private fun readDeviceMetrics(context: Context): DeviceMetrics {
    val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val batteryPercent = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else 0
    val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

    val stat = StatFs(android.os.Environment.getDataDirectory().path)
    val totalBytes = stat.totalBytes.coerceAtLeast(1L)
    val freeBytes = stat.availableBytes.coerceAtLeast(0L)
    val usedPercent = (((totalBytes - freeBytes).toDouble() / totalBytes) * 100).toInt().coerceIn(0, 100)
    val freeGb = String.format(Locale.ROOT, "%.1f GB", freeBytes / (1024.0 * 1024.0 * 1024.0))

    val activity = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo()
    activity.getMemoryInfo(memory)
    val totalRam = memory.totalMem.coerceAtLeast(1L)
    val ramUsed = (((totalRam - memory.availMem).toDouble() / totalRam) * 100).toInt().coerceIn(0, 100)

    val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val active = connectivity.activeNetwork
        val caps = active?.let { connectivity.getNetworkCapabilities(it) }
        when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }
    } else "Status unavailable"

    return DeviceMetrics(batteryPercent, charging, usedPercent, freeGb, ramUsed, network)
}

@Composable
private fun QuickDeviceMetrics() {
    val context = LocalContext.current
    val metrics = remember { readDeviceMetrics(context) }
    Column(Modifier.fillMaxWidth().padding(bottom = 3.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusPill("BATTERY", "${metrics.batteryPercent}%", Green, Modifier.weight(1f))
            StatusPill("STORAGE", "${metrics.storageUsedPercent}%", Cyan, Modifier.weight(1f))
            StatusPill("RAM", "${metrics.ramUsedPercent}%", Amber, Modifier.weight(1f))
        }
        Text("NETWORK: ${metrics.network}", color = Muted, fontSize = 8.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp, start = 3.dp))
    }
}
@Composable
private fun DashboardPage() {
    val context = LocalContext.current
    val km = context.getSystemService(KeyguardManager::class.java)
    var refresh by remember { mutableIntStateOf(0) }
    val metrics = remember(refresh) { readDeviceMetrics(context) }
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item { CyberHero("SECURITY DASHBOARD", "Live device status • actual local readings", "⬡", Green) }
        item { SectionCard("SCREEN LOCK: ${if (km.isDeviceSecure) "ENABLED" else "NOT CONFIGURED"}",
            if (km.isDeviceSecure) "A secure screen lock is enabled on Android." else "Set a PIN, password or pattern in Android Security settings.",
            if (km.isDeviceSecure) Green else Amber) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MetricCard("BATTERY", "${metrics.batteryPercent}%", Green, Modifier.weight(1f))
                MetricCard("STORAGE USED", "${metrics.storageUsedPercent}%", Cyan, Modifier.weight(1f))
                MetricCard("RAM USED", "${metrics.ramUsedPercent}%", Amber, Modifier.weight(1f))
            }
        }
        item { SectionCard("AVAILABLE STORAGE", metrics.storageFree, Cyan) }
        item { SectionCard("NETWORK", metrics.network, Green) }
        item { SectionCard("ANDROID", "Version ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}") }
        item { SectionCard("SECURITY PATCH", Build.VERSION.SECURITY_PATCH.ifBlank { "Not reported" }) }
        item { SectionCard("IMPORTANT", "These are device readings and local settings, not an antivirus scan or an overall security score. Use Google Play Protect to check for malware.", Amber) }
        item { ActionButton("REFRESH DEVICE STATUS") { refresh++ } }
        item { ActionButton("OPEN GOOGLE PLAY PROTECT") {
            val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.gms")
            if (intent != null) context.startActivity(intent) else context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
        } }
    }
}

@Composable
private fun DeviceInfoPage() {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val metrics = remember(refresh) { readDeviceMetrics(context) }
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = remember(refresh) {
        ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }
    }
    val totalRam = String.format(Locale.ROOT, "%.1f GB", memory.totalMem / (1024.0 * 1024.0 * 1024.0))
    val stat = remember(refresh) { StatFs(android.os.Environment.getDataDirectory().path) }
    val totalStorage = String.format(Locale.ROOT, "%.1f GB", stat.totalBytes / (1024.0 * 1024.0 * 1024.0))
    val display = context.resources.displayMetrics
    val resolution = "${display.widthPixels} × ${display.heightPixels} pixels"
    val processor = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL.takeIf { it.isNotBlank() } ?: Build.HARDWARE else Build.HARDWARE
    val appVersion = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "Unknown"
    }
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        item { CyberHero("DEVICE INFORMATION", "Your actual phone specifications", "▣", Purple) }
        item { SectionCard("DEVICE MODEL", "${Build.MANUFACTURER} ${Build.MODEL}", Purple) }
        item { SectionCard("BRAND / DEVICE", "${Build.BRAND} • ${Build.DEVICE}", Purple) }
        item { SectionCard("ANDROID VERSION", "Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}", Purple) }
        item { SectionCard("SECURITY PATCH LEVEL", Build.VERSION.SECURITY_PATCH.ifBlank { "Not reported by Android" }, Purple) }
        item { SectionCard("PROCESSOR / HARDWARE", processor, Purple) }
        item { SectionCard("SUPPORTED CPU", Build.SUPPORTED_ABIS.joinToString(", "), Purple) }
        item { SectionCard("TOTAL RAM", totalRam, Purple) }
        item { SectionCard("RAM CURRENTLY USED", "${metrics.ramUsedPercent}% • Android system estimate", Purple) }
        item { SectionCard("INTERNAL STORAGE", "${totalStorage} total • ${metrics.storageFree} available", Purple) }
        item { SectionCard("STORAGE USED", "${metrics.storageUsedPercent}%", Purple) }
        item { SectionCard("SCREEN RESOLUTION", resolution, Purple) }
        item { SectionCard("SCREEN DENSITY", "${display.densityDpi} dpi", Purple) }
        item { SectionCard("BATTERY", "${metrics.batteryPercent}% • ${if (metrics.charging) "Charging / full" else "Not charging"}", Purple) }
        item { SectionCard("NETWORK", metrics.network, Purple) }
        item { SectionCard("APP VERSION", "Mudassar Security Pro • $appVersion", Amber) }
        item { ActionButton("REFRESH DEVICE INFORMATION") { refresh++ } }
        item { SectionCard("NOTE", "All specifications above are read from Android on this phone. Some processor or hardware names may be reported by the manufacturer rather than the exact commercial chipset name.", Amber) }
    }
}

@Composable
private fun PrivacyPage() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var protectScreens by remember { mutableStateOf(false) }
    val activity = context as? android.app.Activity
    DisposableEffect(protectScreens, activity) {
        val window = activity?.window
        if (protectScreens) window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        else window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item { CyberHero("PRIVACY & OTP PROTECTION", "Practical privacy controls on this device", "◉", Amber) }
        item { SectionCard("OTP SAFETY", "Never share a one-time password with callers, messages or anyone claiming to be bank support. This app does not read or intercept your SMS messages.", Amber) }
        item { SectionCard("PASSWORDS & PINS", "Use unique passwords. Never send a PIN, password or recovery code in a chat or phone call.", Cyan) }
        item {
            Row(Modifier.fillMaxWidth().border(1.4.dp, Amber, RoundedCornerShape(14.dp))
                .background(Color(0xFF211407), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("BLOCK SCREEN CAPTURES", color = Amber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Prevents screenshots and screen recording of this app while enabled.", color = Color.White, fontSize = 11.sp)
                }
                Switch(checked = protectScreens, onCheckedChange = { protectScreens = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Bg, checkedTrackColor = Green))
            }
        }
        item { SectionCard("SCREEN PRIVACY", "For lock-screen notification previews, use Android Settings to hide sensitive notification content. The switch above protects only this app's own screen.", Cyan) }
        item { ActionButton("OPEN NOTIFICATION SETTINGS") {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            }.onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
        } }
        item { SectionCard("CLIPBOARD SAFETY", "Avoid copying OTPs and passwords into unknown apps. Use the button below to clear text currently copied to the clipboard.", Cyan) }
        item { ActionButton("CLEAR CLIPBOARD") { clipboard.setText(androidx.compose.ui.text.AnnotatedString("")) } }
        item { SectionCard("SCAM WARNING", "Banks and legitimate support teams should never ask you to read out your OTP, PIN or password.", Red) }
    }
}

@Composable
private fun ScreenManagerPage() {
    val context = LocalContext.current
    val keyguard = context.getSystemService(KeyguardManager::class.java)
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item { CyberHero("SCREEN MANAGER", "Open genuine Android screen controls", "▣", Color(0xFFE45BDF)) }
        item { SectionCard("CURRENT SCREEN LOCK", if (keyguard.isDeviceSecure) "A secure PIN, password or pattern is configured." else "No secure screen lock is configured.", if (keyguard.isDeviceSecure) Green else Amber) }
        item { ActionButton("OPEN DISPLAY & SCREEN SETTINGS") { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) } }
        item { ActionButton("OPEN LOCK SCREEN / SECURITY SETTINGS") { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) } }
        item { ActionButton("OPEN APP NOTIFICATION SETTINGS") {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            }.onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
        } }
        item { ActionButton("OPEN THIS APP'S SYSTEM SETTINGS") {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
        } }
        item { SectionCard("APP LOCK LIMITATION", "Android does not allow an ordinary app to lock other apps or remotely control the screen. Use built-in Samsung Secure Folder, screen pinning or manufacturer-provided app-lock controls if available on your phone.", Amber) }
    }
}

@Composable
private fun PermissionsPage() {
    val context = LocalContext.current
    val pm = context.packageManager
    var refresh by remember { mutableIntStateOf(0) }
    val permissions = remember(refresh) {
        try {
            val info = if (Build.VERSION.SDK_INT >= 33)
                pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(android.content.pm.PackageManager.GET_PERMISSIONS.toLong()))
            else @Suppress("DEPRECATION") pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.GET_PERMISSIONS)
            info.requestedPermissions?.mapIndexed { index, name ->
                val granted = (info.requestedPermissionsFlags?.getOrNull(index) ?: 0) and android.content.pm.PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
                name.substringAfterLast('.') to granted
            } ?: emptyList()
        } catch (_: Exception) { emptyList() }
    }
    var appFindings by remember { mutableStateOf<List<AppPermissionFinding>?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        item { CyberHero("APP PERMISSIONS", "Review this app and visible installed apps", "⬡", Cyan) }
        item { SectionCard("THIS APP'S PERMISSIONS", "These are permissions requested by Mudassar Security Pro itself. Android decides which are granted.", Cyan) }
        if (permissions.isEmpty()) item { SectionCard("NO PERMISSIONS DECLARED", "No runtime permissions are currently declared by this app.", Green) }
        else items(permissions) { (name, granted) ->
            SectionCard(name, if (granted) "GRANTED" else "NOT GRANTED / NORMAL PERMISSION", if (granted) Green else Muted)
        }
        item { ActionButton(if (scanning) "REVIEWING VISIBLE APPS…" else "REVIEW VISIBLE INSTALLED APPS") {
            if (!scanning) {
                scanning = true
                scanError = ""
                appFindings = null
                scope.launch {
                    try { appFindings = withContext(Dispatchers.IO) { inspectLaunchableApps(context) } }
                    catch (e: Exception) { scanError = e.message ?: "Android did not allow this review." }
                    finally { scanning = false }
                }
            }
        } }
        if (scanning) item { SectionCard("REVIEW IN PROGRESS", "Reading declared dangerous permissions for apps visible to Android…", Cyan) }
        if (scanError.isNotBlank()) item { SectionCard("REVIEW ERROR", scanError, Red) }
        appFindings?.let { findings ->
            item { SectionCard("VISIBLE APPS REVIEWED", "${findings.size} visible apps with one or more dangerous permission declarations were found. This is not a malware scan.", Cyan) }
            if (findings.isEmpty()) item { SectionCard("NO MATCHING APPS RETURNED", "No visible launchable apps with dangerous permission declarations were returned by Android.", Green) }
            items(findings) { finding ->
                SectionCard(finding.appName, finding.permissions.joinToString(", "), Amber)
            }
        }
        item { ActionButton("OPEN ANDROID APP PERMISSION SETTINGS") {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
        } }
        item { ActionButton("REFRESH THIS APP'S PERMISSIONS") { refresh++ } }
        item { SectionCard("ANDROID LIMITATION", "Android 11 and later restrict installed-app visibility. This page reviews only apps visible to this app and declared dangerous permissions; it cannot prove an app is safe or malicious.", Amber) }
    }
}

@Composable
private fun AboutPage() {
    val context = LocalContext.current
    val appVersion = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "Unknown"
    }
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item { CyberHero("MUDASSAR SECURITY PRO", "Cyber Defense Center • Native Android", "♛", Green) }
        item { SectionCard("VERSION", "$appVersion • Native Android", Cyan) }
        item { SectionCard("DEVELOPER", "Mudassar Farooq", Green) }
        item { SectionCard("SECURITY CHECK", "Local Android settings review: screen lock, USB debugging, automatic time, security patch and visible-app permission declarations.", Red) }
        item { SectionCard("LINK CHECKER", "Offline URL and message pattern analysis. It does not query a live threat-intelligence service or guarantee a link is safe.", Cyan) }
        item { SectionCard("FILE & APP REVIEW", "Selected-file metadata and SHA-256 inspection, plus declared dangerous permissions for apps visible to Android. These features are not full antivirus scans.", Amber) }
        item { SectionCard("DEVICE DASHBOARD", "Displays actual device readings such as battery, storage, RAM, network and Android patch information. No invented protection score.", Green) }
        item { SectionCard("MALWARE PROTECTION", "Use Google Play Protect for Android malware checks. This app does not claim to replace it.", Amber) }
        item { SectionCard("STAY SAFE • STAY SECURE", "Never share OTPs, PINs or recovery codes. Keep Android and apps updated.", Green) }
    }
}

@Composable
private fun OtherTab(tab: String, open: (String) -> Unit) {
    Text(tab, color = Green, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 26.dp))
    when (tab) {
        "INBOX" -> {
            SectionCard("Message safety", "Paste suspicious links or messages into Link Checker. Never share an OTP.")
            ActionButton("OPEN LINK CHECKER") { open("Link Checker") }
        }
        "EXPLORE" -> {
            SectionCard("Security guidance", "Learn about OTP protection, passwords and screen privacy.")
            ActionButton("OPEN PRIVACY & OTP") { open("Privacy & OTP") }
        }
        "SCAN" -> {
            SectionCard("Device checks", "Review Android lock and patch information. For malware scanning, use Google Play Protect.", Amber)
            ActionButton("OPEN SECURITY CHECK") { open("Security Check") }
            ActionButton("SCAN A FILE") { open("File Scanner") }
            ActionButton("REVIEW INSTALLED APPS") { open("App Scanner") }
        }
        else -> {
            SectionCard("App controls", "Review app permissions and open Android screen settings.")
            ActionButton("APP PERMISSIONS") { open("App Permissions") }
            ActionButton("SCREEN MANAGER") { open("Screen Manager") }
            ActionButton("ABOUT") { open("About Security Center") }
        }
    }
}

@Composable
private fun BottomBar(selected: String, onSelect: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF02070B), Color(0xFF000000))))
            .padding(horizontal = 4.dp, vertical = 5.dp)
    ) {
        Canvas(Modifier.fillMaxWidth().height(8.dp)) {
            val y = size.height*.55f
            drawLine(Color(0xFFFF1744).copy(alpha=.8f), androidx.compose.ui.geometry.Offset(0f,y),
                androidx.compose.ui.geometry.Offset(size.width*.22f,y), 2.dp.toPx())
            drawLine(Color(0xFF12D9F5).copy(alpha=.8f), androidx.compose.ui.geometry.Offset(size.width*.78f,y),
                androidx.compose.ui.geometry.Offset(size.width,y), 2.dp.toPx())
            drawLine(Color(0xFF16F58A).copy(alpha=.65f), androidx.compose.ui.geometry.Offset(size.width*.22f,y),
                androidx.compose.ui.geometry.Offset(size.width*.78f,y), 1.dp.toPx())
            for (x in listOf(.22f,.50f,.78f)) {
                drawCircle(Color(0xFF12D9F5), 2.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width*x,y))
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("HOME", "INBOX", "EXPLORE", "COPILOT").forEachIndexed { index, item ->
                val active = selected == item
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f).clickable { onSelect(item) }.padding(vertical = 2.dp)
                ) {
                    Text(
                        listOf("⌂", "✉", "🚀", "♧")[index],
                        color = if (active) Green else Color(0xFFD7E8F4),
                        fontSize = 23.sp,
                        fontWeight = if (active) FontWeight.Black else FontWeight.Normal
                    )
                    Text(item, color = if (active) Green else Color(0xFFD7E8F4), fontSize = 9.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}