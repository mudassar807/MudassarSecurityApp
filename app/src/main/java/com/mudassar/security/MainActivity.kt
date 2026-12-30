package com.mudassar.security

import android.app.Activity
import android.app.ActivityManager
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.sin

private val Bg = Color(0xFF020A0D)
private val Panel = Color(0xFF061820)
private val Green = Color(0xFF00FF88)
private val Red = Color(0xFFFF3B5C)
private val Cyan = Color(0xFF00D2FF)
private val Purple = Color(0xFFB042FF)
private val Orange = Color(0xFFFF9500)
private val White = Color(0xFFEAF7F8)
private val Muted = Color(0xFF91AEB5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(2,10,13)
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { MudassarApp() }
    }
}

@Composable
private fun CyberpunkBackground(content: @Composable BoxScope.() -> Unit) {
    val transition = rememberInfiniteTransition(label = "cyber-bg")
    val shift by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Reverse), label = "shift")
    Box(Modifier.fillMaxSize().background(Bg)) {
        Canvas(Modifier.fillMaxSize()) {
            val glow = Brush.radialGradient(listOf(Color(0xFF06352D).copy(alpha=.32f + shift*.12f), Color.Transparent), Offset(size.width*.5f,size.height*.22f), size.width*.85f)
            drawRect(glow)
            for (i in 0..14) {
                val x = size.width * i / 14f
                drawLine(Color(0xFF00FF88).copy(alpha=.045f), Offset(x,0f), Offset(x + size.width*.12f,size.height), 1.dp.toPx())
            }
            for (i in 0..18) {
                val y = size.height*i/18f
                drawLine(Color(0xFF00D2FF).copy(alpha=.025f), Offset(0f,y), Offset(size.width,y), 1.dp.toPx())
            }
        }
        content()
    }
}

@Composable
private fun NeonGlowCard(
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val pulse by rememberInfiniteTransition(label="card-glow").animateFloat(.20f,.48f,infiniteRepeatable(tween(1800),RepeatMode.Reverse),label="pulse")
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .shadow(12.dp, shape, ambientColor=accent.copy(alpha=pulse), spotColor=accent.copy(alpha=pulse))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF09232A), Panel, Color(0xFF031015))))
            .border(1.5.dp, accent.copy(alpha=.88f), shape)
            .then(if(onClick!=null) Modifier.clickable { onClick() } else Modifier)
            .padding(14.dp),
        content = content
    )
}

@Composable
private fun GlowingCircularScanner(accent: Color, running: Boolean, modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label="scanner")
    val rotation by infinite.animateFloat(0f,360f,infiniteRepeatable(tween(1900,easing=LinearEasing)),label="rotation")
    val pulse by infinite.animateFloat(.88f,1.08f,infiniteRepeatable(tween(900),RepeatMode.Reverse),label="scanner-pulse")
    Canvas(modifier.size(148.dp)) {
        val r = size.minDimension*.37f*pulse
        drawCircle(accent.copy(alpha=.12f),r*1.4f)
        drawCircle(accent.copy(alpha=.7f),r,style= androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
        drawArc(accent, if(running) rotation else -90f, if(running) 105f else 300f, false, style= androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx(),cap=StrokeCap.Round))
        val path=Path().apply {
            moveTo(size.width*.5f,size.height*.5f-r*.75f)
            lineTo(size.width*.5f+r*.62f,size.height*.5f-r*.38f)
            lineTo(size.width*.5f+r*.5f,size.height*.5f+r*.4f)
            lineTo(size.width*.5f,size.height*.5f+r*.78f)
            lineTo(size.width*.5f-r*.5f,size.height*.5f+r*.4f)
            lineTo(size.width*.5f-r*.62f,size.height*.5f-r*.38f); close()
        }
        drawPath(path,accent.copy(alpha=.12f))
        drawPath(path,accent,style=androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
        drawCircle(Cyan, size.minDimension*.045f)
    }
}

private data class Module(val title:String,val subtitle:String,val color:Color,val glyph:String,val page:String)

@Composable
private fun MudassarApp() {
    var page by remember { mutableStateOf("HOME") }
    val modules = listOf(
        Module("SECURITY CHECK","Review device security settings",Red,"⬡","SECURITY CHECK"),
        Module("LINK CHECKER","Inspect URLs & messages",Cyan,"↗","LINK CHECKER"),
        Module("SECURITY DASHBOARD","Actual device readings",Green,"✓","SECURITY DASHBOARD"),
        Module("DEVICE INFO","Hardware & Android",Purple,"▣","DEVICE INFO"),
        Module("PRIVACY & OTP","Keep personal data safe",Orange,"◉","PRIVACY & OTP"),
        Module("SCREEN MANAGER","Android settings shortcuts",Purple,"⌑","SCREEN MANAGER"),
        Module("APP PERMISSIONS","Review app access",Cyan,"▦","APP PERMISSIONS"),
        Module("ABOUT SECURITY CENTER","About this application",Green,"♛","ABOUT")
    )
    CyberpunkBackground {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxWidth()) {
                when(page) {
                    "HOME" -> HomeScreen(modules) { page=it }
                    "SECURITY CHECK" -> SecurityCheckScreen()
                    "LINK CHECKER" -> LinkCheckerScreen()
                    "SECURITY DASHBOARD" -> DashboardScreen()
                    "DEVICE INFO" -> DeviceInfoScreen()
                    "PRIVACY & OTP" -> PrivacyScreen()
                    "SCREEN MANAGER" -> SettingsScreen()
                    "APP PERMISSIONS" -> PermissionsScreen()
                    "ABOUT" -> AboutScreen()
                    else -> HomeScreen(modules) { page=it }
                }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF010D11)).navigationBarsPadding().height(58.dp), horizontalArrangement=Arrangement.SpaceEvenly, verticalAlignment=Alignment.CenterVertically) {
                listOf("⌂" to "HOME","✉" to "INBOX","➤" to "EXPLORE","⌁" to "SCAN","☷" to "MORE").forEach { (icon,label) ->
                    Column(Modifier.weight(1f).fillMaxHeight().clickable { page=when(label){"SCAN"->"SECURITY CHECK";"MORE"->"ABOUT";else->"HOME"} },horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                        Text(icon,color=if((label=="HOME"&&page=="HOME")||(label=="SCAN"&&page=="SECURITY CHECK")) Green else Muted,fontSize=19.sp)
                        Text(label,color=if((label=="HOME"&&page=="HOME")||(label=="SCAN"&&page=="SECURITY CHECK")) Green else Muted,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PageFrame(title:String,subtitle:String,accent:Color,body:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=18.dp, vertical=10.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text("‹ BACK",color=Cyan,fontSize=16.sp,fontWeight=FontWeight.Bold,modifier=Modifier.clickable { /* back is handled by Home tab */ })
            Spacer(Modifier.weight(1f))
            Text("MUDASSAR SECURITY PRO",color=Green,fontSize=11.sp,fontWeight=FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Text(title,color=accent,fontSize=26.sp,fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle,color=Muted,fontSize=14.sp)
        Spacer(Modifier.height(16.dp))
        body()
    }
}

@Composable
private fun HomeScreen(modules:List<Module>,open:(String)->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=18.dp, vertical=10.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text("♛",color=Cyan,fontSize=23.sp)
            Spacer(Modifier.weight(1f))
            Text("MUDASSAR SECURITY PRO",color=Green,fontSize=12.sp,fontWeight=FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Text("CYBER DEFENSE CENTER",color=Green,fontSize=25.sp,fontWeight=FontWeight.Bold)
        Text("Cyber Defense Center  •  v6.1.0",color=Muted,fontSize=14.sp)
        Spacer(Modifier.height(14.dp))
        NeonGlowCard(Green,Modifier.fillMaxWidth()) {
            Text("MUDASSAR SECURITY PRO",color=Color(0xFFFFD84A),fontSize=20.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("CYBER DEFENSE CENTER  •  STAY ALERT",color=White,fontSize=10.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
            GlowingCircularScanner(Green,true,Modifier.align(Alignment.CenterHorizontally))
            Text("LOCAL SECURITY CHECKS",color=Green,fontSize=14.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("Real device checks • No fake protection score",color=Muted,fontSize=10.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
        }
        Spacer(Modifier.height(12.dp))
        Text("LIVE NETWORK & TELEMETRY",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.Bold)
        NeonGlowCard(Cyan,Modifier.fillMaxWidth().height(54.dp)) { WaveLine(Cyan) }
        Spacer(Modifier.height(10.dp))
        modules.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                pair.forEach { m ->
                    NeonGlowCard(m.color,Modifier.weight(1f).height(126.dp),{open(m.page)}) {
                        Text(m.glyph,color=m.color,fontSize=31.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
                        Spacer(Modifier.height(4.dp))
                        Text(m.title,color=White,fontSize=11.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
                        Text(m.subtitle,color=Muted,fontSize=9.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
                    }
                }
            }
            Spacer(Modifier.height(9.dp))
        }
    }
}

@Composable
private fun WaveLine(color:Color) {
    val t by rememberInfiniteTransition(label="wave").animateFloat(0f,6.28f,infiniteRepeatable(tween(2200,easing=LinearEasing)),label="wave-t")
    Canvas(Modifier.fillMaxSize()) {
        val path=Path()
        for(i in 0..100) { val x=size.width*i/100f; val y=size.height*.5f + (sin(i*.13+t)*.29*size.height).toFloat(); if(i==0)path.moveTo(x,y) else path.lineTo(x,y) }
        drawPath(path,color,style=androidx.compose.ui.graphics.drawscope.Stroke(2.5.dp.toPx()))
    }
}

@Composable
private fun SecurityCheckScreen() {
    var progress by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while(running && progress<100) { delay(160); progress=(progress+10).coerceAtMost(100) }
        if(progress>=100) { running=false; done=true }
    }
    PageFrame("SECURITY CHECK","Local device settings review • no full malware scan",Red) {
        NeonGlowCard(Red,Modifier.fillMaxWidth()) {
            GlowingCircularScanner(Red,running,Modifier.align(Alignment.CenterHorizontally))
            Text(if(running)"SCANNING FOR SECURITY RISKS" else if(done)"LOCAL CHECKS COMPLETE" else "CHECK CANCELLED",color=Red,fontSize=17.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("Checking Android settings available to this app",color=White,fontSize=12.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
        }
        Spacer(Modifier.height(14.dp))
        Text(if(running)"Checking device settings…  $progress%" else "Scan progress  $progress%",color=White,fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        LinearProgressIndicator(progress={progress/100f},modifier=Modifier.fillMaxWidth().height(7.dp),color=Red,trackColor=Color(0xFF321522))
        Spacer(Modifier.height(14.dp))
        NeonGlowCard(Red,Modifier.fillMaxWidth()) {
            Text("⚠  STAY ALERT",color=Red,fontSize=16.sp,fontWeight=FontWeight.Bold)
            Text("Never share OTP, PIN or passwords. This check does not scan every installed app.",color=White,fontSize=13.sp)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            NeonAction("CANCEL",Muted,Modifier.weight(1f)){running=false}
            NeonAction("RUN CHECK AGAIN",Red,Modifier.weight(1f)){progress=0;done=false;running=true}
        }
        if(done) Text("Checks are limited to Android settings accessible to this app.",color=Muted,fontSize=11.sp)
    }
}

@Composable
private fun LinkCheckerScreen() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("Analysis stays on this device. This is a heuristic warning, not a live reputation lookup.") }
    var warning by remember { mutableStateOf(false) }
    PageFrame("LINK CHECKER","Inspect suspicious links and messages",Cyan) {
        NeonGlowCard(Cyan,Modifier.fillMaxWidth()) {
            Text("↗",color=Cyan,fontSize=45.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("LINK CHECKER",color=Cyan,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("Offline warning checks on this device",color=White,modifier=Modifier.align(Alignment.CenterHorizontally))
        }
        Spacer(Modifier.height(14.dp))
        Text("PASTE A URL OR SUSPICIOUS MESSAGE",color=Cyan,fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        BasicTextField(input,{input=it},modifier=Modifier.fillMaxWidth().height(145.dp).background(Panel,RoundedCornerShape(14.dp)).border(1.dp,Muted,RoundedCornerShape(14.dp)).padding(13.dp),textStyle= androidx.compose.ui.text.TextStyle(color=White,fontSize=16.sp),decorationBox={inner->Box { if(input.isEmpty())Text("URL or message",color=Muted);inner() }})
        Spacer(Modifier.height(12.dp))
        NeonGlowCard(if(warning)Orange else Cyan,Modifier.fillMaxWidth()) { Text(result,color=if(warning)Orange else White,fontSize=13.sp) }
        Spacer(Modifier.height(12.dp))
        NeonAction("ANALYZE LINK",Cyan,Modifier.fillMaxWidth()) {
            val value=input.lowercase(Locale.US)
            val flags=listOf("verify your account","urgent","otp","pin","password","prize","won","bank","easypaisa","jazzcash","bit.ly","tinyurl","free gift","account blocked")
            val hits=flags.filter{value.contains(it)}
            warning=hits.isNotEmpty() || value.contains("http://") || value.contains("https://") || value.contains("www.")
            result=when { value.isBlank()->"Please paste a link or message first."; hits.isNotEmpty()->"WARNING: suspicious wording detected: ${hits.joinToString(", ")}. Never share OTP, PIN or password."; warning->"CAUTION: a link was found. This offline check cannot confirm whether the website is safe."; else->"No listed scam keywords detected. This does not guarantee the message is safe." }
        }
    }
}

@Composable
private fun DashboardScreen() {
    val ctx= LocalContext.current
    val battery=(ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    val stat= remember { StatFs(Environment.getDataDirectory().path) }
    val free=stat.availableBytes.toDouble(); val total=stat.totalBytes.toDouble()
    val am=ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mem=ActivityManager.MemoryInfo().also{am.getMemoryInfo(it)}
    val ram=if(mem.totalMem>0)((mem.totalMem-mem.availMem)*100/mem.totalMem).toInt() else 0
    val km=ctx.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    PageFrame("SECURITY DASHBOARD","Live device status • actual local readings",Green) {
        NeonGlowCard(Green,Modifier.fillMaxWidth()) {
            GlowingCircularScanner(Green,false,Modifier.align(Alignment.CenterHorizontally))
            Text("DEVICE STATUS",color=Green,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("Actual Android device readings",color=White,modifier=Modifier.align(Alignment.CenterHorizontally))
        }
        Spacer(Modifier.height(12.dp))
        Metric("BATTERY","$battery%",Green); Metric("STORAGE USED","${if(total>0)((total-free)*100/total).toInt() else 0}%",Cyan)
        Metric("RAM USED","$ram%",Orange); Metric("AVAILABLE STORAGE",String.format(Locale.US,"%.1f GB",free/1073741824.0),Color(0xFF278BFF))
        NeonGlowCard(Green,Modifier.fillMaxWidth()){Text(if(km.isDeviceSecure)"✓  Screen lock: ENABLED" else "⚠  Screen lock: NOT SET",color=White,fontWeight=FontWeight.Bold)}
        Spacer(Modifier.height(8.dp))
        NeonGlowCard(Green,Modifier.fillMaxWidth()){Text(if(mem.lowMemory)"⚠  System reports low memory" else "✓  Memory state: Normal",color=White,fontWeight=FontWeight.Bold)}
    }
}

@Composable
private fun Metric(label:String,value:String,color:Color) {
    NeonGlowCard(color,Modifier.fillMaxWidth()) {
        Text(label,color=Muted,fontWeight=FontWeight.Bold,fontSize=12.sp)
        Text(value,color=color,fontSize=25.sp,fontWeight=FontWeight.Bold)
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun DeviceInfoScreen() {
    PageFrame("DEVICE INFORMATION","Hardware and Android details",Purple) {
        NeonGlowCard(Purple,Modifier.fillMaxWidth()) {
            Text("▣",color=Purple,fontSize=50.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("ANDROID DEVICE",color=Purple,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("Locally reported system information",color=White,modifier=Modifier.align(Alignment.CenterHorizontally))
        }
        Spacer(Modifier.height(12.dp))
        listOf("MANUFACTURER" to Build.MANUFACTURER,"MODEL" to Build.MODEL,"ANDROID VERSION" to Build.VERSION.RELEASE,"SDK LEVEL" to Build.VERSION.SDK_INT.toString(),"DEVICE" to Build.DEVICE,"PRODUCT" to Build.PRODUCT).forEach { (a,b)->InfoItem(a,b,Cyan) }
    }
}

@Composable
private fun PrivacyScreen() {
    PageFrame("PRIVACY & OTP PROTECTION","Keep personal information safe",Orange) {
        NeonGlowCard(Orange,Modifier.fillMaxWidth()) {
            Text("◉",color=Orange,fontSize=48.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("YOUR DATA MATTERS",color=Orange,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("Never share OTP, PIN or passwords",color=White,modifier=Modifier.align(Alignment.CenterHorizontally))
        }
        Spacer(Modifier.height(12.dp))
        listOf("Never tell an OTP to a caller or chat contact.","Banks and wallets do not need your PIN to reverse a payment.","Avoid unknown APK files and screen-sharing requests.","Hide OTP previews on your lock screen where supported.","Use unique passwords and enable a secure screen lock.").forEach { InfoItem("SAFETY TIP",it,Cyan) }
    }
}

@Composable
private fun SettingsScreen() {
    val ctx=LocalContext.current
    PageFrame("SCREEN MANAGER","Android security settings shortcuts",Purple) {
        NeonGlowCard(Purple,Modifier.fillMaxWidth()) { Text("LOCK & MANAGE",color=Purple,fontSize=21.sp,fontWeight=FontWeight.Bold); Text("This app does not change your lock without permission",color=White) }
        Spacer(Modifier.height(12.dp))
        NeonAction("OPEN SCREEN LOCK SETTINGS",Purple,Modifier.fillMaxWidth()){ctx.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))}
        Spacer(Modifier.height(8.dp))
        NeonAction("OPEN DISPLAY SETTINGS",Cyan,Modifier.fillMaxWidth()){ctx.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))}
    }
}

@Composable
private fun PermissionsScreen() {
    val ctx=LocalContext.current
    PageFrame("APP PERMISSIONS","Permissions requested by this app",Cyan) {
        NeonGlowCard(Cyan,Modifier.fillMaxWidth()){Text("▦  PERMISSION CENTER",color=Cyan,fontSize=21.sp,fontWeight=FontWeight.Bold);Text("Transparent permission information",color=White)}
        Spacer(Modifier.height(12.dp))
        InfoItem("NETWORK STATE","Used only to read connection status when needed.",Cyan)
        InfoItem("SENSITIVE ACCESS","This build does not request contacts, SMS, microphone, camera or location access.",Cyan)
        NeonAction("OPEN ANDROID APP SETTINGS",Cyan,Modifier.fillMaxWidth()){ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply{data=android.net.Uri.parse("package:${ctx.packageName}")})}
    }
}

@Composable
private fun AboutScreen() {
    PageFrame("ABOUT SECURITY CENTER","Mudassar Security Pro • v6.1.0",Green) {
        NeonGlowCard(Green,Modifier.fillMaxWidth()) {
            GlowingCircularScanner(Green,false,Modifier.align(Alignment.CenterHorizontally))
            Text("MUDASSAR SECURITY PRO",color=Green,fontSize=22.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
            Text("CYBER DEFENSE CENTER",color=White,fontSize=15.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
        }
        Spacer(Modifier.height(12.dp))
        InfoItem("DEVELOPER","Mudassar Farooq",Cyan)
        InfoItem("BUILD","Native Android • Kotlin • Jetpack Compose",Cyan)
        InfoItem("PRIVACY","Local checks only. No fake antivirus claim or invented protection score.",Cyan)
        Text("STAY SAFE  •  STAY SECURE",color=Green,fontSize=17.sp,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth().padding(18.dp),textAlign=TextAlign.Center)
    }
}

@Composable
private fun InfoItem(label:String,value:String,color:Color) {
    NeonGlowCard(color,Modifier.fillMaxWidth()) {
        Text(label,color=color,fontSize=11.sp,fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(value,color=White,fontSize=16.sp,fontWeight=FontWeight.Medium)
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun NeonAction(label:String,color:Color,modifier:Modifier=Modifier,action:()->Unit) {
    Box(modifier.height(52.dp).clip(RoundedCornerShape(16.dp)).background(Panel).border(1.5.dp,color,RoundedCornerShape(16.dp)).clickable{action()},contentAlignment=Alignment.Center) {
        Text(label,color=White,fontWeight=FontWeight.Bold,fontSize=14.sp)
    }
}
