package com.jarvis.ai.presentation.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.ai.presentation.ui.components.JarvisOrb
import com.jarvis.ai.presentation.ui.components.RadarAnimation
import com.jarvis.ai.presentation.ui.theme.*
import kotlinx.coroutines.delay

@SuppressLint("CustomSplashScreen")
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JarvisAITheme {
                SplashScreen {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var bootStep by remember { mutableIntStateOf(0) }
    val bootMessages = listOf(
        "जार्विस सिस्टम शुरू हो रहा है...",
        "न्यूरल नेटवर्क लोड हो रहा है...",
        "AI कोर कैलिब्रेट हो रहा है...",
        "सुरक्षित कनेक्शन स्थापित हो रहा है...",
        "सिस्टम तैयार है। नमस्कार, सर।"
    )

    val alpha by animateFloatAsState(
        targetValue = if (bootStep > 0) 1f else 0f,
        animationSpec = tween(1000),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        delay(500)
        for (i in bootMessages.indices) {
            bootStep = i + 1
            delay(700)
        }
        delay(800)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(JarvisNavy, JarvisDark),
                    radius = 1500f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        RadarAnimation(
            modifier = Modifier.align(Alignment.Center).alpha(0.3f),
            size = 400.dp
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.alpha(alpha)
        ) {
            JarvisOrb(
                isListening = false,
                isSpeaking = false,
                isThinking = bootStep in 2..4,
                amplitude = 0f,
                size = 160.dp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "J.A.R.V.I.S",
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 8.sp,
                color = JarvisBlue,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Just A Rather Very Intelligent System",
                fontSize = 12.sp,
                letterSpacing = 2.sp,
                color = JarvisTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Boot messages
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                bootMessages.take(bootStep).forEach { msg ->
                    Text(
                        text = "> $msg",
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = if (msg == bootMessages.getOrNull(bootStep - 1))
                            JarvisCyan else JarvisTextDim,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
