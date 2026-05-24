package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.ChallengeState
import com.example.ui.viewmodel.FocusViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterventionOverlay(
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val challengeState by viewModel.activeChallengeState.collectAsState()
    val rawType by viewModel.currentChallengeType.collectAsState()

    AnimatedVisibility(
        visible = challengeState !is ChallengeState.Idle,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.93f)) // immersive background overlay
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            when (val state = challengeState) {
                is ChallengeState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = MintLight,
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("intervention_loading_spinner")
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Consulting your AI focus coach...",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tailoring a calming mindful reset for you",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                }
                is ChallengeState.Success -> {
                    ChallengeContainer(
                        type = state.type,
                        instructionText = state.content,
                        onComplete = { notes ->
                            viewModel.logChallengeCompleted(
                                type = state.type,
                                title = "AI ${state.type} Reset",
                                text = state.content,
                                points = 25,
                                notes = notes
                            )
                        },
                        onDismiss = {
                            viewModel.dismissIntervention()
                        }
                    )
                }
                is ChallengeState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error icon",
                            tint = ErrorCrimson,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Failed to connect to coaching server",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.error,
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { viewModel.dismissIntervention() },
                            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                        ) {
                            Text("Go Back")
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun ChallengeContainer(
    type: String,
    instructionText: String,
    onComplete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var notesText by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    val (icon, tint, title) = when (type.lowercase()) {
        "breathing" -> Triple(Icons.Filled.Spa, CalmBlue, "Deep Breathing Reset")
        "stretch" -> Triple(Icons.Filled.DirectionsRun, EnergyAmber, "Mindful Stretch Break")
        "hydration" -> Triple(Icons.Filled.WaterDrop, LightBg, "Hydration Mindset Check")
        "gratitude" -> Triple(Icons.Filled.Favorite, RelaxLilac, "1-Minute Gratitude Prompt")
        "focus" -> Triple(Icons.Filled.CenterFocusStrong, MintLight, "Productive Focus Reclaim")
        else -> Triple(Icons.Filled.SelfImprovement, MintLight, "Centering Challenge")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .wrapContentHeight()
            .verticalScroll(scrollState)
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.5.dp, tint.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dismiss button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_overlay_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            // Challenge Badge Icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(tint.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, tint.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$type icon",
                    tint = tint,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                fontSize = 22.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Embedded Interactive Section
            when (type.lowercase()) {
                "breathing" -> BreathingGuide()
                "stretch" -> StretchGuide()
                "hydration" -> HydrationGuide()
                "gratitude" -> GratitudeGuide(notesValue = notesText, onNotesChanged = { notesText = it })
                "focus" -> FocusResetGuide()
                else -> Spacer(modifier = Modifier.height(20.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI instruction box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(0.4f))
                    .border(0.5.dp, Color.White.copy(0.1f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Sparkle",
                            tint = MintLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "AI COACH ADAPTING TO INTAKE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintLight
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = instructionText,
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Start
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary action button
            Button(
                onClick = { onComplete(notesText) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("complete_challenge_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tint,
                    contentColor = if (tint == LightBg) Color.Black else Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Check"
                    )
                    Text(
                        text = "I Feel Centered (+25 Refocus XP)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// Specialized Interactive Challenge Guides
// ==========================================

@Composable
fun BreathingGuide() {
    val infiniteTransition = rememberInfiniteTransition()
    val scaleFactor by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Derived text from scale factor to let user synchronize breaths
    val guideText = if (scaleFactor > 0.87f) "Hold..." else if (scaleFactor > 0.6f && scaleFactor < 0.87f && scaleFactor > remember { mutableStateOf(0.6f) }.value) "Inhale deeply..." else "Exhale completely..."

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            // Ripple background
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scaleFactor)
                    .background(CalmBlue.copy(alpha = 0.15f), CircleShape)
                    .border(2.dp, CalmBlue.copy(alpha = 0.4f), CircleShape)
            )
            // Core breathing sphere
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .scale(scaleFactor * 0.9f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(CalmBlue, CalmBlue.copy(alpha = 0.5f))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Spa,
                    contentDescription = "Breathing active",
                    tint = Color.White.copy(0.85f),
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = guideText,
            color = CalmBlue,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("breathing_guide_instruction")
        )
        Text(
            text = "Sync your breath with the expanding sphere.",
            color = Color.White.copy(0.5f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun StretchGuide() {
    var secondsLeft by remember { mutableStateOf(15) }
    var running by remember { mutableStateOf(true) }

    LaunchedEffect(running) {
        if (running) {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
            running = false
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = "HOLD STRETCH FOR",
            fontSize = 11.sp,
            color = Color.White.copy(0.6f),
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = "00:${secondsLeft.toString().padStart(2, '0')}",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = EnergyAmber,
            modifier = Modifier.testTag("stretch_timer")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AssistButton(
                onClick = {
                    secondsLeft = 15
                    running = true
                },
                text = "Restart",
                icon = Icons.Default.Refresh
            )
            AssistButton(
                onClick = { running = !running },
                text = if (running) "Pause" else "Resume",
                icon = if (running) Icons.Default.Pause else Icons.Default.PlayArrow
            )
        }
    }
}

@Composable
fun HydrationGuide() {
    var waterCount by remember { mutableStateOf(1) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            repeat(4) { idx ->
                val filled = idx < waterCount
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = "Water drop representation",
                    tint = if (filled) CalmBlue else Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { waterCount = idx + 1 }
                )
            }
        }
        Text(
            text = "Logged: $waterCount of 4 Glasses today",
            color = Color.White.copy(0.8f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GratitudeGuide(
    notesValue: String,
    onNotesChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Reflective typing space:",
            fontSize = 12.sp,
            color = RelaxLilac,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = notesValue,
            onValueChange = onNotesChanged,
            placeholder = { Text("Describe one highlight of your day in detail...", color = Color.White.copy(alpha = 0.35f)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .testTag("gratitude_notes_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = RelaxLilac,
                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                focusedContainerColor = Color.Black.copy(0.3f),
                unfocusedContainerColor = Color.Black.copy(0.3f)
            ),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun FocusResetGuide() {
    var selectedFactor by remember { mutableStateOf<Int?>(null) }
    val factors = listOf(
        "Temperature of room",
        "Sounds surrounding you",
        "Your shoulders posture",
        "A distant building/tree",
        "Colors in your view"
    )

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Text(
            text = "Grounding checklist: Choose 1 sensory factor to focus on",
            fontSize = 12.sp,
            color = MintLight,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        factors.forEachIndexed { idx, item ->
            val active = selectedFactor == idx
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) MintPrimary.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.04f))
                    .border(0.5.dp, if (active) MintLight else Color.Transparent, RoundedCornerShape(8.dp))
                    .clickable { selectedFactor = idx }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${idx + 1}. $item",
                    color = if (active) MintLight else Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                )
                if (active) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = MintLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AssistButton(
    onClick: () -> Unit,
    text: String,
    icon: ImageVector
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(text = text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
