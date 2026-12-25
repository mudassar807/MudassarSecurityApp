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

private val Bg = Color(0xFF02090D)
private val Panel = Color(0xFF071820)
private val Green = Color(0xFF16F58A)
private val Cyan = Color(0xFF12D9F5)
private val Muted = Color(0xFF91ADB5)
private val Red = Color(0xFFFF5268)
private val Amber = Color(0xFFFFB547)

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
        Module("Device Info", "Hardware & Android", Color(0xFFB66BFF), "▣"),
        Module("Privacy & OTP", "Protect private data", Amber, "◉"),
        Module("Screen Manager", "Screen & lock settings", Color(0xFFE45BDF), "▣"),
        Module("App Permissions", "This app's permissions", Cyan, "⬡"),
        Module("About Security Center", "App information", Color(0xFFFFD45C), "◆")
    )
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Green, secondary = Cyan,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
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

@Composable
private fun HomeHeader() {
    Row(Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("MUDASSAR", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Black, lineHeight = 20.sp)
            Text("SECURITY PRO", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 21.sp)
            Text("CYBER DEFENSE CENTER  •  v5.1.0", color = Cyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.size(42.dp).border(1.3.dp, Green, RoundedCornerShape(13.dp))
            .background(Color(0xFF05251F), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Text("⚙", color = Green, fontSize = 24.sp)
        }
    }
}
@Composable
private fun SecurityHero() {
    val context = LocalContext.current
    val secure = remember { context.getSystemService(KeyguardManager::class.java).isDeviceSecure }
    val spin by rememberInfiniteTransition(label = "shieldPulse").animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "shieldRotation"
    )
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .border(1.8.dp, Green, RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF06432C), Color(0xFF05252B), Color(0xFF030D14))),
                RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(66.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val sw = 3.dp.toPx()
                drawCircle(Green.copy(alpha = .10f), radius = size.minDimension * .49f)
                drawCircle(Cyan.copy(alpha = .25f), radius = size.minDimension * .41f, style = Stroke(sw))
                rotate(spin) {
                    drawArc(Green, -92f, 126f, false, style = Stroke(sw * 2.2f, cap = StrokeCap.Round))
                    drawArc(Cyan, 95f, 112f, false, style = Stroke(sw * 2.2f, cap = StrokeCap.Round))
                }
                val cx = size.width / 2f
                val shield = androidx.compose.ui.graphics.Path().apply {
                    moveTo(cx, size.height * .10f)
                    lineTo(size.width * .80f, size.height * .25f)
                    lineTo(size.width * .74f, size.height * .62f)
                    quadraticTo(cx, size.height * .91f, size.width * .26f, size.height * .62f)
                    lineTo(size.width * .20f, size.height * .25f)
                    close()
                }
                drawPath(shield, Brush.verticalGradient(listOf(Color(0xFF12F58A).copy(alpha=.30f), Color(0xFF063D52))))
                drawPath(shield, Green, style = Stroke(sw * 1.8f, cap = StrokeCap.Round))
                drawRoundRect(Cyan, androidx.compose.ui.geometry.Offset(cx-size.width*.15f,size.height*.43f),
                    androidx.compose.ui.geometry.Size(size.width*.30f,size.height*.22f),
                    androidx.compose.ui.geometry.CornerRadius(size.width*.04f), style=Stroke(sw*1.8f))
                drawArc(Cyan,180f,180f,false,
                    androidx.compose.ui.geometry.Offset(cx-size.width*.10f,size.height*.29f),
                    androidx.compose.ui.geometry.Size(size.width*.20f,size.height*.28f),
                    style=Stroke(sw*1.8f))
                drawCircle(Cyan, sw*.9f, androidx.compose.ui.geometry.Offset(cx,size.height*.53f))
            }
        }
        Spacer(Modifier.width(7.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text("SECURITY STATUS", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Black,
                maxLines = 1)
            Text(if (secure) "DEVICE LOCK: SECURE" else "DEVICE LOCK: NOT SET",
                color = if (secure) Color(0xFF8CFFB8) else Amber,
                fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text("Local device protection check", color = Muted, fontSize = 8.sp, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().border(1.2.dp, Green, RoundedCornerShape(10.dp))
                .background(Color(0xFF03120F), RoundedCornerShape(10.dp))
                .padding(horizontal = 7.dp, vertical = 3.dp)) {
                Column {
                    Text(if (secure) "SCREEN LOCK ENABLED" else "ENABLE SCREEN LOCK",
                        color = Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(if (secure) "✓  Device lock verified" else "⚠  Add a secure screen lock",
                        color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                StatusPill("ANDROID", Build.VERSION.RELEASE, Cyan, Modifier.weight(1f))
                StatusPill("PATCH", Build.VERSION.SECURITY_PATCH.take(7).ifBlank { "N/A" },
                    Green, Modifier.weight(1f))
            }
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
    Box(
        modifier.height(66.dp)
            .border(3.dp, module.color.copy(alpha = .16f), RoundedCornerShape(17.dp))
            .background(
                Brush.verticalGradient(listOf(module.color.copy(alpha = .23f), Color(0xFF071820), Color(0xFF02090D))),
                RoundedCornerShape(17.dp)
            )
            .border(1.7.dp, module.color.copy(alpha = .96f), RoundedCornerShape(17.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val faint = module.color.copy(alpha = .24f)
            val midY = size.height * .42f
            val left = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, midY); lineTo(size.width * .16f, midY)
                lineTo(size.width * .25f, midY - 13.dp.toPx())
                lineTo(size.width * .38f, midY - 13.dp.toPx())
            }
            val right = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width, midY); lineTo(size.width * .84f, midY)
                lineTo(size.width * .75f, midY - 13.dp.toPx())
                lineTo(size.width * .62f, midY - 13.dp.toPx())
            }
            drawPath(left, faint, style = Stroke(1.2.dp.toPx()))
            drawPath(right, faint, style = Stroke(1.2.dp.toPx()))
            drawCircle(faint, 2.dp.toPx(), androidx.compose.ui.geometry.Offset(3.dp.toPx(), midY))
            drawCircle(faint, 2.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width - 3.dp.toPx(), midY))
        }
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            NeonModuleIcon(module.title, module.color, Modifier.size(26.dp))
            Spacer(Modifier.height(1.dp))
            Text(module.title, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 2, lineHeight = 9.5.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun NeonModuleIcon(title: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        val sw = 2.5.dp.toPx()
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val glow = tint.copy(alpha = .16f)
        drawCircle(glow, radius = s * .48f)
        drawCircle(tint.copy(alpha = .28f), radius = s * .43f, style = Stroke(sw * .65f))
        drawCircle(tint.copy(alpha = .85f), radius = s * .36f, style = Stroke(sw * .85f))
        when {
            title.contains("Security Check") -> {
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x, s*.16f); lineTo(s*.78f, s*.29f); lineTo(s*.74f, s*.60f)
                    quadraticTo(center.x, s*.91f, s*.26f, s*.60f); lineTo(s*.22f, s*.29f); close()
                }
                drawPath(p, tint, style = Stroke(sw, cap = StrokeCap.Round))
                drawLine(tint, androidx.compose.ui.geometry.Offset(center.x, s*.34f),
                    androidx.compose.ui.geometry.Offset(center.x, s*.57f), sw*1.35f, cap = StrokeCap.Round)
                drawCircle(tint, sw*.7f, androidx.compose.ui.geometry.Offset(center.x, s*.68f))
            }
            title.contains("Link Checker") -> {
                rotate(-42f, center) {
                    drawRoundRect(tint, androidx.compose.ui.geometry.Offset(s*.19f,s*.34f),
                        androidx.compose.ui.geometry.Size(s*.39f,s*.23f), androidx.compose.ui.geometry.CornerRadius(s*.11f),
                        style = Stroke(sw*1.5f))
                    drawRoundRect(tint, androidx.compose.ui.geometry.Offset(s*.43f,s*.43f),
                        androidx.compose.ui.geometry.Size(s*.39f,s*.23f), androidx.compose.ui.geometry.CornerRadius(s*.11f),
                        style = Stroke(sw*1.5f))
                }
            }
            title.contains("Dashboard") -> {
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x,s*.17f); lineTo(s*.78f,s*.29f); lineTo(s*.74f,s*.61f)
                    quadraticTo(center.x,s*.88f,s*.26f,s*.61f); lineTo(s*.22f,s*.29f); close()
                }
                drawPath(p,tint,style=Stroke(sw))
                val check=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.37f,s*.49f); lineTo(s*.47f,s*.59f); lineTo(s*.66f,s*.39f)
                }
                drawPath(check,tint,style=Stroke(sw*1.5f,cap=StrokeCap.Round))
            }
            title.contains("Device Info") -> {
                drawRoundRect(tint, androidx.compose.ui.geometry.Offset(s*.31f,s*.16f),
                    androidx.compose.ui.geometry.Size(s*.38f,s*.68f), androidx.compose.ui.geometry.CornerRadius(s*.07f),
                    style=Stroke(sw*1.3f))
                drawLine(tint, androidx.compose.ui.geometry.Offset(s*.40f,s*.25f),
                    androidx.compose.ui.geometry.Offset(s*.60f,s*.25f), sw)
                drawCircle(tint, sw*.7f, androidx.compose.ui.geometry.Offset(center.x,s*.74f))
            }
            title.contains("Privacy") -> {
                val eye=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.15f,center.y); quadraticTo(center.x,s*.18f,s*.85f,center.y)
                    quadraticTo(center.x,s*.82f,s*.15f,center.y)
                }
                drawPath(eye,tint,style=Stroke(sw*1.3f))
                drawCircle(tint,radius=s*.12f,center=center)
            }
            title.contains("Screen Manager") -> {
                drawRoundRect(tint, androidx.compose.ui.geometry.Offset(s*.30f,s*.13f),
                    androidx.compose.ui.geometry.Size(s*.40f,s*.72f), androidx.compose.ui.geometry.CornerRadius(s*.08f),
                    style=Stroke(sw*1.25f))
                drawArc(tint,180f,180f,false,androidx.compose.ui.geometry.Offset(s*.41f,s*.39f),
                    androidx.compose.ui.geometry.Size(s*.18f,s*.18f),style=Stroke(sw))
                drawRoundRect(tint,androidx.compose.ui.geometry.Offset(s*.39f,s*.48f),
                    androidx.compose.ui.geometry.Size(s*.22f,s*.18f),androidx.compose.ui.geometry.CornerRadius(s*.03f))
            }
            title.contains("Permissions") -> {
                val box = s*.20f
                listOf(
                    androidx.compose.ui.geometry.Offset(s*.23f,s*.23f),
                    androidx.compose.ui.geometry.Offset(s*.53f,s*.23f),
                    androidx.compose.ui.geometry.Offset(s*.23f,s*.53f),
                    androidx.compose.ui.geometry.Offset(s*.53f,s*.53f)
                ).forEach { drawRoundRect(tint,it,androidx.compose.ui.geometry.Size(box,box),
                    androidx.compose.ui.geometry.CornerRadius(s*.035f)) }
                val check=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.51f,s*.68f); lineTo(s*.61f,s*.77f); lineTo(s*.82f,s*.51f)
                }
                drawPath(check,Color(0xFF02090D),style=Stroke(sw*2.4f,cap=StrokeCap.Round))
            }
            else -> {
                val crown=androidx.compose.ui.graphics.Path().apply {
                    moveTo(s*.20f,s*.68f); lineTo(s*.14f,s*.32f); lineTo(s*.37f,s*.48f)
                    lineTo(center.x,s*.20f); lineTo(s*.63f,s*.48f); lineTo(s*.86f,s*.32f)
                    lineTo(s*.80f,s*.68f); close()
                }
                drawPath(crown,tint,style=Stroke(sw,cap=StrokeCap.Round))
                drawLine(tint,androidx.compose.ui.geometry.Offset(s*.23f,s*.77f),
                    androidx.compose.ui.geometry.Offset(s*.77f,s*.77f),sw*1.3f,cap=StrokeCap.Round)
            }
        }
    }
}
@Composable
private fun SectionCard(title: String, body: String, tint: Color = Cyan) {
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)
        .border(1.2.dp, tint.copy(alpha = .85f), RoundedCornerShape(15.dp))
        .background(Brush.verticalGradient(listOf(tint.copy(alpha = .13f), Color(0xFF06131B))), RoundedCornerShape(15.dp))
        .padding(14.dp)) {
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
            // Full-screen cyber HUD rails, corner traces and a rotating-style radar motif.
            val redLine = Color(0xFFFF1744).copy(alpha = .42f)
            val cyanLine = Color(0xFF13CBEF).copy(alpha = .42f)
            val greenLine = Color(0xFF16F58A).copy(alpha = .36f)
            val sw = 1.4.dp.toPx()
            val left = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height*.10f); lineTo(size.width*.07f, size.height*.10f)
                lineTo(size.width*.12f, size.height*.13f); lineTo(size.width*.12f, size.height*.22f)
                lineTo(size.width*.045f, size.height*.25f); lineTo(0f, size.height*.29f)
            }
            val right = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width, size.height*.10f); lineTo(size.width*.93f, size.height*.10f)
                lineTo(size.width*.88f, size.height*.13f); lineTo(size.width*.88f, size.height*.22f)
                lineTo(size.width*.955f, size.height*.25f); lineTo(size.width, size.height*.29f)
            }
            drawPath(left, redLine, style=Stroke(sw*1.8f))
            drawPath(right, cyanLine, style=Stroke(sw*1.8f))
            drawLine(greenLine, androidx.compose.ui.geometry.Offset(0f,size.height*.47f),
                androidx.compose.ui.geometry.Offset(size.width*.055f,size.height*.47f),sw*2,cap=StrokeCap.Round)
            drawLine(greenLine, androidx.compose.ui.geometry.Offset(size.width*.945f,size.height*.47f),
                androidx.compose.ui.geometry.Offset(size.width,size.height*.47f),sw*2,cap=StrokeCap.Round)
            val radar = androidx.compose.ui.geometry.Offset(size.width*.82f,size.height*.62f)
            for (ring in 1..4) drawCircle(redLine.copy(alpha=.12f), size.minDimension*(.045f*ring),
                radar, style=Stroke(sw))
            for (tick in 0..23) {
                val angle = tick * (Math.PI*2/24)
                val radius = size.minDimension*.20f
                val x1 = radar.x + kotlin.math.cos(angle).toFloat()*radius
                val y1 = radar.y + kotlin.math.sin(angle).toFloat()*radius
                val x2 = radar.x + kotlin.math.cos(angle).toFloat()*(radius+if(tick%3==0) 7.dp.toPx() else 3.dp.toPx())
                val y2 = radar.y + kotlin.math.sin(angle).toFloat()*(radius+if(tick%3==0) 7.dp.toPx() else 3.dp.toPx())
                drawLine(if(tick%3==0) redLine else cyanLine,
                    androidx.compose.ui.geometry.Offset(x1,y1), androidx.compose.ui.geometry.Offset(x2,y2),
                    if(tick%3==0) 2.dp.toPx() else 1.dp.toPx())
            }
            // Subtle hex-tech floor pattern.
            for (row in 0..9) for (col in 0..5) {
                val x = size.width*(col/5f) + (if(row%2==0) 0f else size.width*.045f)
                val y = size.height*(.78f + row*.025f)
                drawCircle(cyanLine.copy(alpha=.10f), 1.2.dp.toPx(), androidx.compose.ui.geometry.Offset(x,y))
            }
        },
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF260B15), Color(0xFF090E17), Color.Black)),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.fillMaxWidth().height(136.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val sw = 3.dp.toPx()
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val glow = Red.copy(alpha = lightningPulse * .38f)
                        // Neon circuit rails and branching electric-bolt traces behind the shield.
                        val leftRail = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width*.03f, cy-size.height*.22f)
                            lineTo(size.width*.19f, cy-size.height*.22f)
                            lineTo(size.width*.27f, cy-size.height*.08f)
                            lineTo(size.width*.34f, cy-size.height*.08f)
                            lineTo(size.width*.39f, cy-size.height*.18f)
                        }
                        val rightRail = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width*.97f, cy-size.height*.22f)
                            lineTo(size.width*.81f, cy-size.height*.22f)
                            lineTo(size.width*.73f, cy-size.height*.08f)
                            lineTo(size.width*.66f, cy-size.height*.08f)
                            lineTo(size.width*.61f, cy-size.height*.18f)
                        }
                        drawPath(leftRail, glow, style = Stroke(sw*1.8f, cap = StrokeCap.Round))
                        drawPath(rightRail, glow, style = Stroke(sw*1.8f, cap = StrokeCap.Round))
                        val boltLeft = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width*.08f, cy+size.height*.24f)
                            lineTo(size.width*.18f, cy+size.height*.12f)
                            lineTo(size.width*.14f, cy+size.height*.02f)
                            lineTo(size.width*.29f, cy+size.height*.10f)
                            lineTo(size.width*.24f, cy+size.height*.23f)
                        }
                        val boltRight = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width*.92f, cy+size.height*.24f)
                            lineTo(size.width*.82f, cy+size.height*.12f)
                            lineTo(size.width*.86f, cy+size.height*.02f)
                            lineTo(size.width*.71f, cy+size.height*.10f)
                            lineTo(size.width*.76f, cy+size.height*.23f)
                        }
                        // Layered electric arcs create a brighter pulsing neon lightning effect.
                        drawPath(boltLeft, Red.copy(alpha = lightningPulse * .16f), style = Stroke(sw*5.5f, cap = StrokeCap.Round))
                        drawPath(boltRight, Red.copy(alpha = lightningPulse * .16f), style = Stroke(sw*5.5f, cap = StrokeCap.Round))
                        drawPath(boltLeft, Color(0xFFFF243F).copy(alpha = lightningPulse), style = Stroke(sw*1.8f, cap = StrokeCap.Round))
                        drawPath(boltRight, Color(0xFFFF243F).copy(alpha = lightningPulse), style = Stroke(sw*1.8f, cap = StrokeCap.Round))
                        drawCircle(Red.copy(alpha = .18f), size.minDimension*.45f,
                            androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(sw))
                        rotate(rotation, androidx.compose.ui.geometry.Offset(cx, cy)) {
                            drawArc(Red, -78f, 92f, false,
                                androidx.compose.ui.geometry.Offset(cx-size.minDimension*.45f,cy-size.minDimension*.45f),
                                androidx.compose.ui.geometry.Size(size.minDimension*.90f,size.minDimension*.90f),
                                style = Stroke(sw*1.8f, cap = StrokeCap.Round))
                            drawArc(Color(0xFFFF9AA5), 102f, 48f, false,
                                androidx.compose.ui.geometry.Offset(cx-size.minDimension*.39f,cy-size.minDimension*.39f),
                                androidx.compose.ui.geometry.Size(size.minDimension*.78f,size.minDimension*.78f),
                                style = Stroke(sw, cap = StrokeCap.Round))
                        }
                        // Bold red cyber shield: broad shoulders, curved sides and a rounded lower point.
                        val shield = androidx.compose.ui.graphics.Path().apply {
                            moveTo(cx, cy-size.height*.46f)
                            cubicTo(cx+size.width*.10f, cy-size.height*.39f,
                                cx+size.width*.22f, cy-size.height*.32f,
                                cx+size.width*.22f, cy-size.height*.27f)
                            lineTo(cx+size.width*.19f, cy+size.height*.08f)
                            cubicTo(cx+size.width*.17f, cy+size.height*.29f,
                                cx+size.width*.07f, cy+size.height*.43f,
                                cx, cy+size.height*.46f)
                            cubicTo(cx-size.width*.07f, cy+size.height*.43f,
                                cx-size.width*.17f, cy+size.height*.29f,
                                cx-size.width*.19f, cy+size.height*.08f)
                            lineTo(cx-size.width*.22f, cy-size.height*.27f)
                            cubicTo(cx-size.width*.22f, cy-size.height*.32f,
                                cx-size.width*.10f, cy-size.height*.39f,
                                cx, cy-size.height*.46f)
                            close()
                        }
                        drawPath(shield, Brush.verticalGradient(
                            listOf(Color(0xFF87051D), Color(0xFF3B0612), Color(0xFF17040A)),
                            startY = cy-size.height*.46f, endY = cy+size.height*.46f
                        ))
                        drawPath(shield, Color(0xFFFF123B).copy(alpha = lightningPulse * .48f),
                            style = Stroke(sw*12f, cap = StrokeCap.Round))
                        drawPath(shield, Color(0xFFFF234B).copy(alpha = lightningPulse * .92f),
                            style = Stroke(sw*5.8f, cap = StrokeCap.Round))
                        drawPath(shield, Color(0xFFFF647F), style = Stroke(sw*3.1f, cap = StrokeCap.Round))
                        drawPath(shield, Color(0xFFFFD0D8).copy(alpha = .96f),
                            style = Stroke(sw*1.1f, cap = StrokeCap.Round))
                        // Inner illuminated rim gives the emblem a layered neon edge.
                        val innerShield = androidx.compose.ui.graphics.Path().apply {
                            moveTo(cx, cy-size.height*.39f)
                            lineTo(cx+size.width*.17f, cy-size.height*.24f)
                            lineTo(cx+size.width*.145f, cy+size.height*.07f)
                            cubicTo(cx+size.width*.13f, cy+size.height*.25f,
                                cx+size.width*.055f, cy+size.height*.35f, cx, cy+size.height*.38f)
                            cubicTo(cx-size.width*.055f, cy+size.height*.35f,
                                cx-size.width*.13f, cy+size.height*.25f, cx-size.width*.145f, cy+size.height*.07f)
                            lineTo(cx-size.width*.17f, cy-size.height*.24f)
                            close()
                        }
                        drawPath(innerShield, Color(0xFFFF7A91).copy(alpha = .72f),
                            style = Stroke(sw*1.1f, cap = StrokeCap.Round))
                    }
                    Text("!", color = Color(0xFFFFA0AD), fontSize = 49.sp, fontWeight = FontWeight.Black)
                }
                Text(
                    if (scanning) "SCANNING DEVICE SETTINGS..." else if (scanComplete) "SECURITY CHECK COMPLETE" else "SCAN CANCELLED",
                    color = Red, fontSize = 15.sp, fontWeight = FontWeight.Black
                )
                Text(
                    if (scanning) "Reviewing security settings available to this app"
                    else if (scanComplete) "Your local device check is ready"
                    else "The local check was stopped before completion",
                    color = Color.White, fontSize = 10.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().height(58.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.weight(1f).height(40.dp)
                            .background(Color(0xFF21030A), CutCornerShape(9.dp))
                            .border(2.5.dp, Color(0xFFFF3658), CutCornerShape(9.dp))
                            .padding(4.dp).clip(CutCornerShape(5.dp))
                    ) {
                        BoxWithConstraints(Modifier.fillMaxSize().clip(CutCornerShape(5.dp))) {
                            val progressWidth = if (scanComplete) 1f else
                                (scanStep / stages.size.toFloat()).coerceIn(0f, 1f)
                            Box(
                                Modifier.fillMaxWidth(progressWidth).fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(listOf(
                                            Color(0xFF8A001D), Color(0xFFE90035),
                                            Color(0xFFFF1744), Color(0xFFFF5274)
                                        )), CutCornerShape(4.dp)
                                    )
                            )
                            Canvas(Modifier.fillMaxSize()) {
                                // Diagonal hazard stripes across the scan rail.
                                val stripe = Color(0xFFFFB5C2).copy(alpha = .32f)
                                var x = -size.height
                                while (x < size.width) {
                                    drawLine(stripe, androidx.compose.ui.geometry.Offset(x, size.height),
                                        androidx.compose.ui.geometry.Offset(x + size.height, 0f), 2.dp.toPx())
                                    x += 15.dp.toPx()
                                }
                                for (tick in 1..19) {
                                    val tx = size.width * tick / 20f
                                    drawLine(Color.White.copy(alpha = .25f),
                                        androidx.compose.ui.geometry.Offset(tx, size.height*.18f),
                                        androidx.compose.ui.geometry.Offset(tx, size.height*.82f), 1.dp.toPx())
                                }
                            }
                            if (scanning || scanComplete) {
                                Box(
                                    Modifier.align(Alignment.CenterStart)
                                        .offset(x = (maxWidth * progressShimmer) - 28.dp)
                                        .width(28.dp).fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(listOf(
                                                Color.Transparent, Color.White.copy(alpha = .95f),
                                                Color(0xFFFFD6DE).copy(alpha = .70f), Color.Transparent
                                            )), RoundedCornerShape(50.dp)
                                        )
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(7.dp))
                    Box(
                        Modifier.width(82.dp).height(48.dp)
                            .background(Brush.verticalGradient(listOf(Color(0xFFFF263F), Color(0xFF650014))),
                                CutCornerShape(13.dp))
                            .border(2.dp, Color(0xFFFF7185), CutCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${if (scanComplete) 100 else (scanStep * 100 / stages.size)}%",
                            color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black
                        )
                    }
                }
                Text(
                    "${if (scanComplete) 100 else (scanStep * 100 / stages.size)}%",
                    color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(Modifier.height(3.dp))
                stages.forEachIndexed { index, stage ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(21.dp)
                                .background(
                                    if (index < scanStep) Green.copy(alpha = .20f)
                                    else if (scanning && index == scanStep) Color.White.copy(alpha = .08f)
                                    else Color.Transparent,
                                    RoundedCornerShape(50)
                                )
                                .border(
                                    1.7.dp,
                                    when {
                                        index < scanStep -> Green
                                        scanning && index == scanStep -> Color.White
                                        else -> Muted.copy(alpha = .55f)
                                    },
                                    RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (index < scanStep) {
                                Canvas(Modifier.fillMaxSize().padding(4.dp)) {
                                    val check = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(size.width * .12f, size.height * .52f)
                                        lineTo(size.width * .40f, size.height * .80f)
                                        lineTo(size.width * .90f, size.height * .18f)
                                    }
                                    drawPath(check, Green, style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round))
                                }
                            } else if (scanning && index == scanStep) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    color = Color.White,
                                    strokeWidth = 1.8.dp
                                )
                            } else {
                                Box(Modifier.size(4.dp).background(Muted, RoundedCornerShape(50)))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(stage, color = if (index < scanStep) Color.White else Muted,
                            fontSize = 10.5.sp, lineHeight = 13.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 76.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFF260008), Color(0xFF080308))),
                            CutCornerShape(13.dp))
                        .border(2.dp, Color(0xFFFF263F).copy(alpha = lightningPulse), CutCornerShape(13.dp))
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Canvas(Modifier.fillMaxSize()) {
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(size.width*.5f, size.height*.08f)
                                    lineTo(size.width*.94f, size.height*.88f)
                                    lineTo(size.width*.06f, size.height*.88f)
                                    close()
                                }
                                drawPath(path, Color(0xFFFF1744).copy(alpha=.18f))
                                drawPath(path, Color(0xFFFF3C59), style=Stroke(2.8.dp.toPx()))
                                drawLine(Color(0xFFFFB2BF),
                                    androidx.compose.ui.geometry.Offset(size.width*.5f,size.height*.30f),
                                    androidx.compose.ui.geometry.Offset(size.width*.5f,size.height*.59f),3.dp.toPx(),cap=StrokeCap.Round)
                                drawCircle(Color(0xFFFFB2BF),2.dp.toPx(),
                                    androidx.compose.ui.geometry.Offset(size.width*.5f,size.height*.73f))
                            }
                        }
                        Spacer(Modifier.width(9.dp))
                        Box(Modifier.width(2.dp).height(53.dp).background(Color(0xFFFF263F)))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("STAY ALERT", color = Color(0xFFFF344F), fontSize = 15.sp, fontWeight = FontWeight.Black)
                            Text("Keep your device safe!", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("For malware checks, use Google Play Protect.", color = Color(0xFFD9DDE4), fontSize = 9.sp, lineHeight = 12.sp)
                        }
                        Spacer(Modifier.width(5.dp))
                        Box(Modifier.size(38.dp).border(2.dp, Green, CutCornerShape(10.dp))
                            .background(Color(0xFF042A20), CutCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                            Text("⬡", color = Green, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (scanning) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Button(
                            onClick = {
                                scanning = false
                                scanComplete = false
                                wasCancelled = true
                            },
                            modifier = Modifier.fillMaxWidth(.78f).height(52.dp)
                                .border(2.dp, Color(0xFFFF7185), CutCornerShape(15.dp)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFB5092C),
                                contentColor = Color.White
                            ),
                            shape = CutCornerShape(15.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp)
                        ) {
                            Text("▣  CANCEL SCAN", fontWeight = FontWeight.Black, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                } else if (scanComplete) {
                    Button(
                        onClick = { openGooglePlayProtect(context) },
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                            .border(1.5.dp, Green, RoundedCornerShape(24.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF063A2B),
                            contentColor = Green
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("OPEN GOOGLE PLAY PROTECT", fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(9.dp))
                    Button(
                        onClick = { scanning = true },
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                            .border(1.5.dp, Cyan, RoundedCornerShape(24.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF062B3C),
                            contentColor = Cyan
                        ),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        Text(
                            "↻  RUN SECURITY CHECK AGAIN",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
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
    val metrics = remember { readDeviceMetrics(context) }
    val health = if (km.isDeviceSecure) 100 else 65
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item { CyberHero("SECURITY DASHBOARD", "Live device status • local information only", "⬡", Green) }
        item { SectionCard("DEVICE STATUS: ${if (km.isDeviceSecure) "SECURE" else "CHECK LOCK"}",
            if (km.isDeviceSecure) "A secure screen lock is enabled." else "A secure screen lock is not configured.", if (km.isDeviceSecure) Green else Amber) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MetricCard("BATTERY", "${metrics.batteryPercent}%", Green, Modifier.weight(1f))
                MetricCard("STORAGE", "${metrics.storageUsedPercent}%", Cyan, Modifier.weight(1f))
                MetricCard("RAM", "${metrics.ramUsedPercent}%", Amber, Modifier.weight(1f))
            }
        }
        item { SectionCard("NETWORK", metrics.network, Cyan) }
        item { DeviceHealthGraph() }
        item { NeonProgress("SYSTEM HEALTH • LOCK STATUS INDICATOR", health / 100f, Green, "Based only on secure screen-lock configuration; not an antivirus score.") }
        item { SectionCard("ANDROID", "Version ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}") }
        item { SectionCard("SECURITY PATCH", Build.VERSION.SECURITY_PATCH.ifBlank { "Not reported" }) }
        item { SectionCard("THREAT MONITORING", "This dashboard reports device metrics and local settings only. It does not monitor network traffic or detect threats in real time.", Amber) }
        item { ActionButton("OPEN GOOGLE PLAY PROTECT") {
            val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.gms")
            if (intent != null) context.startActivity(intent) else context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
        } }
    }
}

@Composable
private fun DeviceInfoPage() {
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item { CyberHero("DEVICE INFO", "Hardware and Android system details", "▣", Color(0xFFB66BFF)) }
        item { SectionCard("MANUFACTURER", Build.MANUFACTURER, Color(0xFFB66BFF)) }
        item { SectionCard("DEVICE MODEL", Build.MODEL, Cyan) }
        item { SectionCard("BRAND", Build.BRAND, Green) }
        item { SectionCard("ANDROID VERSION", "Version ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}", Cyan) }
        item { SectionCard("SECURITY PATCH", Build.VERSION.SECURITY_PATCH.ifBlank { "Not reported" }, Green) }
        item { SectionCard("APP VERSION", "Mudassar Security Pro • 5.1.0", Amber) }
    }
}

@Composable
private fun PrivacyPage() {
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item { CyberHero("PRIVACY & OTP", "Protect private messages and account access", "◉", Amber) }
        item { SectionCard("OTP PROTECTION", "Never share a one-time password with callers, messages, support agents or anyone claiming to verify your account.", Amber) }
        item { SectionCard("PASSWORDS AND PINS", "Use a unique password for each important account. Never send your PIN, password or recovery code in chat.", Cyan) }
        item { SectionCard("SCREEN PRIVACY", "Hide sensitive notification previews on the lock screen and review app access regularly.", Cyan) }
        item { SectionCard("CLIPBOARD SAFETY", "Avoid copying OTPs and passwords into unknown apps. Clear sensitive copied text when finished.", Cyan) }
        item { SectionCard("SCAM WARNING", "Banks and legitimate support teams should not ask you to read out an OTP to them.", Red) }
    }
}

@Composable
private fun ScreenManagerPage() {
    val context = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item { CyberHero("SCREEN MANAGER", "Manage screen and lock settings safely", "▣", Color(0xFFE45BDF)) }
        item { SectionCard("SCREEN LOCK", "Android controls your screen-lock security. This app can open system settings but cannot silently set, bypass or remotely control your lock.", Color(0xFFE45BDF)) }
        item { ActionButton("OPEN DISPLAY SETTINGS") { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) } }
        item { ActionButton("OPEN SECURITY SETTINGS") { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) } }
        item { SectionCard("APP LOCK", "Use Android's built-in screen pinning, app lock or secure folder features when your device manufacturer provides them.", Color(0xFFE45BDF)) }
        item { ActionButton("OPEN DEVICE SETTINGS") { context.startActivity(Intent(Settings.ACTION_SETTINGS)) } }
    }
}

@Composable
private fun PermissionsPage() {
    val context = LocalContext.current
    val pm = context.packageManager
    val permissions = remember {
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
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item { CyberHero("APP PERMISSIONS", "Review access declared by this app", "⬡", Cyan) }
        item { SectionCard("PERMISSIONS UNDER CONTROL", "This page reports permissions requested by Mudassar Security Pro itself. Android limits visibility into permissions of other installed apps.", Cyan) }
        if (permissions.isEmpty()) item { SectionCard("NO PERMISSIONS DECLARED", "This version currently does not request sensitive Android permissions.", Green) }
        else items(permissions) { (name, granted) ->
            SectionCard(name, if (granted) "GRANTED" else "NOT GRANTED", if (granted) Green else Muted)
        }
        item { ActionButton("OPEN APP SETTINGS") {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
        } }
    }
}

@Composable
private fun AboutPage() {
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item { CyberHero("MUDASSAR SECURITY PRO", "Cyber Defense Center • Native Android", "♛", Green) }
        item { SectionCard("VERSION", "5.1.0 • Android native edition", Cyan) }
        item { SectionCard("DEVELOPER", "Mudassar Security Pro", Green) }
        item { SectionCard("PURPOSE", "Device security checks, local file inspection, visible-app permission review, and offline URL pattern checks.", Cyan) }
        item { SectionCard("TRANSPARENCY", "This app does not claim to be antivirus software and does not perform hidden scans of other applications. Use Google Play Protect for Android malware checks.", Amber) }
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
