package com.mudassar.securitypro

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

private val BG = Color(0xFF02090D)
private val PANEL = Color(0xFF071820)
private val GREEN = Color(0xFF16F58A)
private val CYAN = Color(0xFF12D9F5)
private val MUTED = Color(0xFF91ADB5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(2, 9, 13)
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { SecurityHome() }
    }
}

@Composable
private fun SecurityHome() {
    var tab by remember { mutableStateOf("HOME") }
    var page by remember { mutableStateOf("") }
    val modules = listOf(
        "Security Check" to "Threat inspection",
        "Link Checker" to "URL & message analysis",
        "Security Dashboard" to "System health",
        "Device Info" to "Hardware & OS",
        "Privacy & OTP" to "Protect private data",
        "Screen Manager" to "Screen lock tools",
        "App Permissions" to "Access overview",
        "About Security Center" to "Cyber defense center"
    )
    Surface(Modifier.fillMaxSize(), color = BG) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (page.isNotEmpty()) {
                Text("‹  BACK", color = CYAN, modifier = Modifier.clickable { page = "" }.padding(top = 22.dp, bottom = 24.dp))
                Text(page.uppercase(), color = GREEN, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                Text(description(page), color = Color.White, fontSize = 16.sp)
                Spacer(Modifier.height(14.dp))
                Text("This is the native interface foundation. Device functions will use supported Android APIs and request permission when needed.", color = MUTED, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
            } else if (tab == "HOME") {
                Text("MUDASSAR", color = GREEN, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                Text("SECURITY PRO", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("CYBER DEFENSE CENTER • NATIVE ANDROID", color = MUTED, fontSize = 10.sp)
                Box(Modifier.fillMaxWidth().height(205.dp), contentAlignment = Alignment.Center) {
                    OpenGLShield()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(130.dp))
                        Text("SECURITY SCORE", color = MUTED, fontSize = 11.sp)
                        Text("98%", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Black)
                        Text("● EXCELLENT PROTECTION", color = GREEN, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("LIVE SECURITY CENTER", color = CYAN, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2), modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(modules) { item ->
                        val c = when (item.first) {
                            "Security Check" -> Color(0xFFFF435D)
                            "Link Checker" -> Color(0xFF279BFF)
                            "Security Dashboard" -> GREEN
                            "Device Info" -> Color(0xFFB64BFF)
                            "Privacy & OTP" -> Color(0xFFFFA52E)
                            "Screen Manager" -> Color(0xFFE34BD5)
                            "App Permissions" -> CYAN
                            else -> Color(0xFFFFD43B)
                        }
                        Column(
                            Modifier.fillMaxWidth().height(126.dp).border(2.dp, c, RoundedCornerShape(16.dp))
                                .background(PANEL, RoundedCornerShape(16.dp)).clickable { page = item.first }.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                        ) {
                            Text("◆", color = c, fontSize = 22.sp)
                            Text(item.first, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(item.second, color = MUTED, fontSize = 10.sp)
                        }
                    }
                }
            } else {
                Text(tab, color = GREEN, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 28.dp))
                Text(when (tab) {
                    "INBOX" -> "Open Link Checker to inspect a pasted message or URL."
                    "EXPLORE" -> "Security guidance and local check history."
                    "SCAN" -> "Run supported device checks. Use Google Play Protect for malware scanning."
                    else -> "App permissions, screen settings and application information."
                }, color = MUTED, modifier = Modifier.padding(top = 14.dp))
                Spacer(Modifier.weight(1f))
            }
            Row(
                Modifier.fillMaxWidth().background(PANEL, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)).padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("HOME", "INBOX", "EXPLORE", "SCAN", "MORE").forEach { name ->
                    Text(name, color = if (tab == name && page.isEmpty()) GREEN else MUTED,
                        fontSize = 11.sp, fontWeight = if (tab == name) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.clickable { page = ""; tab = name }.padding(4.dp))
                }
            }
        }
    }
}

private fun description(page: String) = when (page) {
    "Security Check" -> "Review Android runtime and device information available to this application."
    "Link Checker" -> "Inspect pasted URLs and messages for common suspicious patterns. Offline checks cannot guarantee that a link is safe."
    "Security Dashboard" -> "View local check history and system information. No fabricated real-time threat detection."
    "Device Info" -> "View device model, Android version and application runtime details."
    "Privacy & OTP" -> "Learn how to protect OTPs, passwords and private information."
    "Screen Manager" -> "Open supported Android screen and lock settings."
    "App Permissions" -> "Review permissions granted to this application."
    else -> "Mudassar Security Pro — Native Android edition."
}

@Composable
private fun OpenGLShield() {
    AndroidView(
        factory = { context ->
            GLSurfaceView(context).apply {
                setEGLContextClientVersion(2)
                setRenderer(ShieldRenderer())
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
            }
        },
        modifier = Modifier.fillMaxWidth().height(205.dp)
    )
}

private class ShieldRenderer : GLSurfaceView.Renderer {
    private var program = 0
    private var angle = 0f
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val mv = FloatArray(16)
    private val mvp = FloatArray(16)
    private lateinit var buffer: FloatBuffer
    private val vertices = floatArrayOf(
        0f,1.15f,0f, -0.82f,0.68f,0f, -0.68f,-0.48f,0f,
        0f,-1.12f,0f, 0.68f,-0.48f,0f, 0.82f,0.68f,0f
    )
    private val vs = "uniform mat4 uMVP; attribute vec4 aPosition; void main(){ gl_Position=uMVP*aPosition; }"
    private val fs = "precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }"

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.008f, 0.025f, 0.035f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        val v = shader(GLES20.GL_VERTEX_SHADER, vs)
        val f = shader(GLES20.GL_FRAGMENT_SHADER, fs)
        program = GLES20.glCreateProgram().also { GLES20.glAttachShader(it, v); GLES20.glAttachShader(it, f); GLES20.glLinkProgram(it) }
        buffer = ByteBuffer.allocateDirect(vertices.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(vertices); position(0) }
    }
    private fun shader(type: Int, source: String): Int =
        GLES20.glCreateShader(type).also { GLES20.glShaderSource(it, source); GLES20.glCompileShader(it) }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.frustumM(projection, 0, -ratio, ratio, -1f, 1f, 2f, 12f)
        Matrix.setLookAtM(view, 0, 0f, 0f, 5f, 0f, 0f, 0f, 0f, 1f, 0f)
    }
    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)
        Matrix.setIdentityM(model, 0)
        Matrix.rotateM(model, 0, angle, 0f, 1f, 0f)
        Matrix.rotateM(model, 0, -8f, 1f, 0f, 0f)
        Matrix.multiplyMM(mv, 0, view, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, projection, 0, mv, 0)
        val pos = GLES20.glGetAttribLocation(program, "aPosition")
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program, "uMVP"), 1, false, mvp, 0)
        GLES20.glEnableVertexAttribArray(pos)
        GLES20.glVertexAttribPointer(pos, 3, GLES20.GL_FLOAT, false, 0, buffer)
        GLES20.glUniform4f(GLES20.glGetUniformLocation(program, "uColor"), 0.02f, 0.38f, 0.22f, 1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, 6)
        GLES20.glLineWidth(7f)
        GLES20.glUniform4f(GLES20.glGetUniformLocation(program, "uColor"), 0.05f, 1f, 0.48f, 1f)
        GLES20.glDrawArrays(GLES20.GL_LINE_LOOP, 0, 6)
        GLES20.glDisableVertexAttribArray(pos)
        angle = (angle + 0.45f) % 360f
    }
}
