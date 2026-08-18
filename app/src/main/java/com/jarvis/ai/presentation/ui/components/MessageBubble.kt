package com.jarvis.ai.presentation.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.ai.domain.model.Message
import com.jarvis.ai.presentation.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MessageBubble(message: Message, modifier: Modifier = Modifier) {
    val isUser = message.isUser
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!isUser) {
            Text(
                text = "J.A.R.V.I.S",
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                color = JarvisBlue.copy(alpha = 0.7f),
                modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
            )
        }

        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = if (isUser) 20.dp else 4.dp,
                        topEnd = if (isUser) 4.dp else 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
                .background(
                    if (isUser) {
                        Brush.linearGradient(
                            colors = listOf(JarvisBlue.copy(alpha = 0.3f), JarvisCyan.copy(alpha = 0.2f))
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(JarvisCardBg, JarvisNavy)
                        )
                    }
                )
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column {
                Text(
                    text = message.content,
                    color = if (isUser) JarvisTextPrimary else JarvisTextPrimary.copy(alpha = 0.95f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = if (!isUser) FontFamily.Monospace else FontFamily.Default
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timeFormat.format(Date(message.timestamp)),
                    fontSize = 10.sp,
                    color = JarvisTextDim,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

// Streaming response bubble
@Composable
fun StreamingBubble(text: String, modifier: Modifier = Modifier) {
    if (text.isBlank()) return

    val infiniteTransition = rememberInfiniteTransition(label = "cursor")
    val cursorVisible by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(500), RepeatMode.Reverse
        ), label = "cursor_blink"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "J.A.R.V.I.S",
            fontSize = 10.sp,
            letterSpacing = 2.sp,
            color = JarvisBlue.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
        )
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(Brush.linearGradient(listOf(JarvisCardBg, JarvisNavy)))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = text + if (cursorVisible > 0.5f) "▋" else " ",
                color = JarvisTextPrimary.copy(alpha = 0.95f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
