package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FocusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.userPreferences.collectAsState()
    val scrollState = rememberScrollState()

    var selectedTone by remember(prefs) { mutableStateOf(prefs.interventionTone) }
    var selectedFreq by remember(prefs) { mutableStateOf(prefs.notificationFrequency) }
    var monitoredAppsText by remember(prefs) { mutableStateOf(prefs.monitoredApps) }
    var dailyGoalMinutes by remember(prefs) { mutableStateOf(prefs.dailyFocusGoalMinutes) }

    var saveConfirmationVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        Column(modifier = Modifier.padding(bottom = 6.dp)) {
            Text(
                text = "Intervention Configuration",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Personalize your coach engine behavior",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Save confirmation toast/tag
        if (saveConfirmationVisible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MintPrimary.copy(alpha = 0.2f))
                    .border(0.5.dp, MintLight, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Saved", tint = MintLight)
                    Text(
                        "Settings saved successfully! AI content updated.",
                        color = MintLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ==========================================
        // 1. Selector of Tone Coach
        // ==========================================
        SettingSection(title = "AI Coach Tone Style") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Gentle", "Energetic", "Strict").forEach { tone ->
                    val active = selectedTone == tone
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) MintPrimary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedTone = tone }
                            .padding(vertical = 12.dp)
                            .testTag("tone_option_$tone"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tone,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // ==========================================
        // 2. Monitoring Alerts frequency
        // ==========================================
        SettingSection(title = "Intervention Frequency") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Low", "Medium", "High").forEach { freq ->
                    val active = selectedFreq == freq
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) MintPrimary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedFreq = freq }
                            .padding(vertical = 12.dp)
                            .testTag("frequency_option_$freq"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = freq,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // ==========================================
        // 3. Monitored Applications config
        // ==========================================
        SettingSection(title = "Apps Tracked for Doomscrolling") {
            OutlinedTextField(
                value = monitoredAppsText,
                onValueChange = { monitoredAppsText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("monitored_apps_input"),
                placeholder = { Text("E.g., Instagram, Twitter/X") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MintLight,
                    unfocusedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp)
            )
            Text(
                text = "Standard comma-separated names of apps your phone monitors.",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // ==========================================
        // 4. Daily Focus Goal Minutes
        // ==========================================
        SettingSection(title = "Daily Screen-Time Limit Goals") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${dailyGoalMinutes} Minutes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { if (dailyGoalMinutes > 15) dailyGoalMinutes -= 15 },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    IconButton(
                        onClick = { if (dailyGoalMinutes < 240) dailyGoalMinutes += 15 },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
        }

        // Save Settings Action Button
        Button(
            onClick = {
                viewModel.updateSettings(
                    selectedTone,
                    selectedFreq,
                    monitoredAppsText,
                    dailyGoalMinutes
                )
                saveConfirmationVisible = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_settings_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Save, contentDescription = "Save Settings")
                Text("Apply Interventions Profile", fontWeight = FontWeight.Bold)
            }
        }

        // ==========================================
        // 5. Data Privacy Transparencies Statement
        // ==========================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Privacy Check",
                        tint = MintLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Privacy Shield & Offline First",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "All scroll interaction analyses, tracked dwell metrics, gratitude lists, and progress logs are saved purely on your physical device via offline-first SQLite databases.\n\nOnly the micro-resets generated uses standard AI coaching logic, and we never share your screen usage logs with anyone. Your data remains completely yours.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun SettingSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.1.sp
        )
        content()
    }
}
