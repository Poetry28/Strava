package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TrailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTrainingScreen(
    viewModel: TrailViewModel,
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val weather by viewModel.selectedWeather.collectAsState()
    val isOffline by viewModel.isOfflineMode.collectAsState()

    val guidance by viewModel.trainingAdvice.collectAsState()
    val isGuidanceLoading by viewModel.isAnalyzingTraining.collectAsState()

    // Editor local State properties
    var nameEdit by remember { mutableStateFlowOf("") }
    var fitnessEdit by remember { mutableStateFlowOf("Intermediate") }
    var weightEdit by remember { mutableStateFlowOf("75.0") }
    var watchEdit by remember { mutableStateFlowOf("") }

    // Synchronize local states when database profile updates on start
    LaunchedEffect(userProfile) {
        userProfile?.let { pf ->
            nameEdit = pf.name
            fitnessEdit = pf.fitnessLevel
            weightEdit = pf.weightKg.toString()
            watchEdit = pf.pairedWatchName
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_trainings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. Current Stats Summary Alert
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Dynamic Athlete Profile Status",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Level: $fitnessEdit  •  Watch: ${watchEdit.ifEmpty { "Disconnected" }}  •  Local: $weather",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Profile Editor Form Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("profile_form")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🛠️ Edit Athlete & Watch Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = nameEdit,
                        onValueChange = { nameEdit = it },
                        label = { Text("Runner / Hiker Full Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_text_field"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Athletic Rank Selection (Segmented-like buttons)
                    Column {
                        Text(
                            text = "Endurance Fitness level",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val fitnessRanks = listOf("Beginner", "Intermediate", "Advanced")
                            fitnessRanks.forEach { rank ->
                                val selected = fitnessEdit == rank
                                FilterChip(
                                    selected = selected,
                                    onClick = { fitnessEdit = rank },
                                    label = { Text(rank, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.weight(1f).testTag("fitness_chip_$rank")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = weightEdit,
                            onValueChange = { weightEdit = it },
                            label = { Text("Body Weight (kg)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weight_text_field"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = watchEdit,
                            onValueChange = { watchEdit = it },
                            label = { Text("Watch Device Name") },
                            placeholder = { Text("e.g. Garmin Fenix 8") },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("watch_text_field"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val w = weightEdit.toDoubleOrNull() ?: 75.0
                            viewModel.updateUserProfile(
                                name = nameEdit.ifEmpty { "Trailblazer" },
                                fitnessLevel = fitnessEdit,
                                weightKg = w,
                                watchName = watchEdit
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_button")
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Profile to SQLite Database")
                    }
                }
            }
        }

        // 3. AI Coach Recommendations Box (Gemini powered)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().testTag("ai_coach_box")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFECC94B) // gold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TRAILPACE AI ATHLETE COACH",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Badge showing model status
                        Badge(containerColor = if (isOffline) Color(0xFF555555) else Color(0x2F22C55E)) {
                            Text(
                                text = if (isOffline) "OFFLINE MODEL" else "GEMINI POWERED",
                                color = if (isOffline) Color.White else Color(0xFF22C55E),
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isGuidanceLoading) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Consulting artificial trail databases on local coordinates...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        guidance?.let { txt ->
                            androidx.compose.material3.Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Suggested Training Plan",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = txt,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(MaterialTheme.colorScheme.onPrimary, androidx.compose.foundation.shape.CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        } ?: Text(
                            text = "No customized recommendations found. Try hitting save above to trigger coaching predictions.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Advice refresh button
                    OutlinedButton(
                        onClick = { viewModel.fetchTrainingSuggestions() },
                        modifier = Modifier.align(Alignment.End).testTag("refresh_coach_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Recalculate advice", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// Simple text helper to avoid mutableStateOf generic imports in older systems
private fun <T> mutableStateFlowOf(init: T) = mutableStateOf(init)
