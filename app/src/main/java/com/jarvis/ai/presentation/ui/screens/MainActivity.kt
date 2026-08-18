package com.jarvis.ai.presentation.ui.screens

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.*
import com.jarvis.ai.presentation.ui.components.*
import com.jarvis.ai.presentation.ui.theme.*
import com.jarvis.ai.presentation.viewmodel.JarvisViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JarvisAITheme {
                JarvisMainScreen()
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun JarvisMainScreen(viewModel: JarvisViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val streamingResponse by viewModel.streamingResponse.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val amplitude by viewModel.amplitude.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }
    var showChat by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    // Permissions
    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
    )

    LaunchedEffect(Unit) {
        if (!permissionsState.allPermissionsGranted) {
            permissionsState.launchMultiplePermissionRequest()
        }
    }

    LaunchedEffect(messages.size, streamingResponse) {
        if (messages.isNotEmpty() || streamingResponse.isNotBlank()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisDark)
    ) {
        // Particle Background
        ParticleBackground()

        // Background gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            JarvisNavy.copy(alpha = 0.4f),
                            Color.Transparent
                        ),
                        radius = 800f
                    )
                )
        )

        // HUD corners
        HudCorners()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            // Top Bar
            JarvisTopBar(
                onClearChat = { viewModel.clearHistory() },
                onToggleChat = { showChat = !showChat },
                showChat = showChat
            )

            // Chat messages (collapsible)
            AnimatedVisibility(
                visible = showChat,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(0.4f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(messages) { message ->
                        MessageBubble(message = message)
                    }
                    if (streamingResponse.isNotBlank()) {
                        item {
                            StreamingBubble(text = streamingResponse)
                        }
                    }
                }
            }

            // Main Orb Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Radar behind orb
                RadarAnimation(
                    modifier = Modifier.size(320.dp).alpha(0.4f),
                    size = 320.dp
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Status text
                    AnimatedContent(
                        targetState = when {
                            isListening -> "सुन रहा हूँ..."
                            isSpeaking -> "बोल रहा हूँ..."
                            uiState.isThinking -> "सोच रहा हूँ..."
                            else -> "तैयार हूँ, सर"
                        },
                        label = "status"
                    ) { status ->
                        Text(
                            text = status,
                            fontSize = 11.sp,
                            letterSpacing = 3.sp,
                            color = when {
                                isListening -> JarvisCyan
                                isSpeaking -> JarvisGold
                                uiState.isThinking -> JarvisOrange
                                else -> JarvisTextDim
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Main Orb - tap to listen
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) {
                            if (isListening) viewModel.stopListening()
                            else viewModel.startListening()
                        }
                    ) {
                        JarvisOrb(
                            isListening = isListening,
                            isSpeaking = isSpeaking,
                            isThinking = uiState.isThinking,
                            amplitude = amplitude,
                            size = 200.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Voice waveform
                    VoiceWaveform(
                        amplitude = amplitude,
                        isActive = isListening || isSpeaking,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(50.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isListening) "\"${uiState.currentInput}\"" else "बोलने के लिए orb दबाएँ",
                        fontSize = 12.sp,
                        color = JarvisTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }

            // Text Input Area
            JarvisTextInput(
                value = textInput,
                onValueChange = { textInput = it },
                onSend = {
                    if (textInput.isNotBlank()) {
                        viewModel.sendMessage(textInput)
                        textInput = ""
                        showChat = true
                        keyboardController?.hide()
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun JarvisTopBar(
    onClearChat: () -> Unit,
    onToggleChat: () -> Unit,
    showChat: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "J.A.R.V.I.S",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                color = JarvisBlue
            )
            Text(
                text = "AI सहायक v1.0",
                fontSize = 9.sp,
                letterSpacing = 2.sp,
                color = JarvisTextDim
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onToggleChat,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(JarvisCardBg)
            ) {
                Icon(
                    imageVector = if (showChat) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle Chat",
                    tint = JarvisBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onClearChat,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(JarvisCardBg)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Clear",
                    tint = JarvisRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun JarvisTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text(
                    text = "कुछ पूछिए, सर...",
                    color = JarvisTextDim,
                    fontSize = 13.sp
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisBlue,
                unfocusedBorderColor = JarvisBlue.copy(alpha = 0.3f),
                cursorColor = JarvisBlue,
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary,
                focusedContainerColor = JarvisCardBg.copy(alpha = 0.7f),
                unfocusedContainerColor = JarvisCardBg.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
        )

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(JarvisBlue, JarvisCyan.copy(alpha = 0.8f))
                    )
                )
                .clickable { onSend() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Send",
                tint = JarvisDark,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
