package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TrailViewModel
import com.example.ui.components.ElevationGainChart
import com.example.ui.components.ElevationTopoMap
import com.example.ui.components.WatchCompanionPanel

@Composable
fun TrailsDashboardScreen(
    viewModel: TrailViewModel,
    modifier: Modifier = Modifier
) {
    val trails by viewModel.trails.collectAsState()
    val selectedTrailId by viewModel.selectedTrailId.collectAsState()
    val selectedTrail by viewModel.selectedTrail.collectAsState()
    
    val isOffline by viewModel.isOfflineMode.collectAsState()
    val weather by viewModel.selectedWeather.collectAsState()

    val prediction by viewModel.predictionResult.collectAsState()
    val isPredicting by viewModel.isAnalyzingPrediction.collectAsState()

    // Active Hike states
    val isHikeActive by viewModel.isHikeActive.collectAsState()
    val activeMinutes by viewModel.activeElapsedMinutes.collectAsState()
    val activeElevClimbed by viewModel.activeElevationClimbed.collectAsState()
    val liveHr by viewModel.activeHeartRate.collectAsState()
    val liveCadence by viewModel.activeCadence.collectAsState()
    val activeProgress by viewModel.activeProgress.collectAsState()

    val userProfile by viewModel.userProfile.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // 1. Off-grid offline Mode Banner Trigger
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isOffline) Color(0xFF2E7D32).copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BoxBorder(isOffline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isOffline) Icons.Default.SignalWifiOff else Icons.Default.NetworkWifi,
                            contentDescription = null,
                            tint = if (isOffline) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isOffline) "Trail Offline Mode Active" else "Hybrid Satellite Sync",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (isOffline) "Running local topological estimations." else "Using active weather data and Gemini model predictions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = isOffline,
                        onCheckedChange = { viewModel.setOfflineMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF4CAF50)
                        ),
                        modifier = Modifier.testTag("offline_toggle")
                    )
                }
            }
        }

        // 2. Active Hike Tracking Panel (Dynamic visibility overlay)
        if (isHikeActive) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1B241C),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("active_tracker_panel")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF4CAF50)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ACTIVE HIKE SENSOR IN PROGRESS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF81C784)
                                )
                            }
                            CircularProgressIndicator(
                                progress = { activeProgress.toFloat() },
                                color = Color(0xFF4CAF50),
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Clock Minutes",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = String.format("%.1f min", activeMinutes),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Column {
                                Text(
                                    text = "Elevation Gain",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = String.format("+%.1f m", activeElevClimbed),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFFFB74D)
                                )
                            }
                            Column {
                                Text(
                                    text = "Watch Pulse",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = if (userProfile?.mockWatchConnected == true) "$liveHr bpm" else "Phone (Est)",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFE57373)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LinearProgressIndicator(
                            progress = { activeProgress.toFloat() },
                            color = Color(0xFF4CAF50),
                            trackColor = Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { viewModel.finishHikeAndLog() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.weight(1.3f).testTag("finish_hike_button")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Complete & Log")
                            }

                            OutlinedButton(
                                onClick = { viewModel.cancelActiveHike() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BoxBorder(true),
                                modifier = Modifier.weight(1f).testTag("cancel_hike_button")
                            ) {
                                Text("Discard")
                            }
                        }
                    }
                }
            }
        }

        // 3. Selection of Legend Trails (Horizontal lazy row)
        item {
            Column {
                Text(
                    text = "Select Trail Route",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(trails) { trail ->
                        val isSelected = trail.id == selectedTrailId
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectTrail(trail.id) },
                            label = {
                                Text(
                                    text = "${trail.name} (${trail.lengthKm}k)",
                                    fontSize = 12.sp
                                )
                            },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("trail_chip_${trail.id}")
                        )
                    }
                }
            }
        }

        // 4. Detailed Selected Trail specs
        selectedTrail?.let { trail ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1.3f)) {
                                Text(
                                    text = trail.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = trail.terrainType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Badge(
                                    containerColor = when (trail.difficulty.lowercase()) {
                                        "easy" -> Color(0xFF4CAF50)
                                        "moderate" -> Color(0xFFFF9800)
                                        else -> Color(0xFFE53935)
                                    }
                                ) {
                                    Text(
                                        text = "${trail.difficulty.uppercase()} ACCLIVITY",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // Cache Status Download button
                            Column(
                                modifier = Modifier.weight(0.7f),
                                horizontalAlignment = Alignment.End
                            ) {
                                if (trail.isCachedOffline) {
                                    IconButton(
                                        onClick = { viewModel.removeOfflineMap(trail.id) },
                                        modifier = Modifier.testTag("remove_map_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDone,
                                            contentDescription = "Map Saved",
                                            tint = Color(0xFF4CAF50)
                                        )
                                    }
                                    Text(
                                        "Offline Map OK",
                                        fontSize = 8.sp,
                                        color = Color(0xFF4CAF50)
                                    )
                                } else {
                                    IconButton(
                                        onClick = { viewModel.downloadOfflineMap(trail.id) },
                                        modifier = Modifier.testTag("download_map_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDownload,
                                            contentDescription = "Download Map",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        "Download Map",
                                        fontSize = 8.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = trail.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextCol("DISTANCE", "${trail.lengthKm} KM")
                            TextCol("ELEV GAIN", "+${trail.elevationGainMeters.toInt()} M")
                            TextCol("BASE ELEV", "${trail.baseElevationMeters.toInt()} M")
                            TextCol("PEAK ALT", "${trail.maxElevationMeters.toInt()} M")
                        }
                    }
                }
            }

            // 5. Weather environment modifier setting (Chips row)
            item {
                Column {
                    Text(
                        text = "Trail Weather Simulation",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val conditions = listOf("Sunny", "Cloudy", "Rainy", "Stormy")
                        items(conditions) { cond ->
                            val isSelected = cond == weather
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectWeather(cond) },
                                label = { Text(cond) },
                                leadingIcon = {
                                    val icon = when (cond) {
                                        "Sunny" -> Icons.Default.WbSunny
                                        "Cloudy" -> Icons.Default.Cloud
                                        "Rainy" -> Icons.Default.Umbrella
                                        else -> Icons.Default.Thunderstorm
                                    }
                                    Icon(icon, null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("weather_chip_${cond.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 6. Interactive Drawing: Elevation Topo Map & Elevation Progress
            item {
                Column {
                    Text(
                        text = "Topo Map Contour Display",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ElevationTopoMap(
                        trailPointsJson = trail.coordinatesJson,
                        currentProgress = activeProgress,
                        isOffline = isOffline
                    )
                }
            }

            // 7. Interactive Elevation Chart
            item {
                ElevationGainChart(
                    baseElevM = trail.baseElevationMeters,
                    maxElevM = trail.maxElevationMeters,
                    progress = activeProgress
                )
            }

            // 8. Dynamic Predictors Info Box (The core Strava AI feature)
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOffline) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("ai_prediction_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⏱️ TRAILPACE EXPECTED COMPLETION TIME",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(
                                    text = prediction?.modelSource ?: "Unknown Model",
                                    fontSize = 8.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (isPredicting) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Analyzing slope gradient & weather bounds...", fontSize = 12.sp)
                            }
                        } else {
                            prediction?.let { pred ->
                                // Hours decomposition for clean hours & minutes output
                                val totalHrs = pred.predictedHours
                                val hh = totalHrs.toInt()
                                val mm = ((totalHrs - hh) * 60).toInt()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Text(
                                        text = "${hh}h ${mm}m",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "at (${String.format("%.1f", pred.predictedPaceMinPerKm)} min/km)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Advisory Box
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.Top) {
                                            Icon(
                                                imageVector = if (weather == "Stormy" || weather == "Rainy") Icons.Default.Warning else Icons.Default.Info,
                                                contentDescription = null,
                                                tint = if (weather == "Stormy") Color(0xFFC62828) else MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = pred.safetyAdvice,
                                                fontSize = 11.sp,
                                                style = MaterialTheme.typography.bodySmall,
                                                lineHeight = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 9. Watch Telemetry panel
            item {
                userProfile?.let { pf ->
                    WatchCompanionPanel(
                        pairedWatchName = pf.pairedWatchName,
                        isConnected = pf.mockWatchConnected,
                        liveHeartRate = if (isHikeActive) liveHr else 72,
                        liveCadence = if (isHikeActive) liveCadence else 0
                    )
                }
            }

            // 10. Big floating-style trigger button at the end to start/stop
            if (!isHikeActive) {
                item {
                    Button(
                        onClick = { viewModel.startHikeTracking() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)), // Strava Red Orange
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("start_tracking_button")
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Start active GPS Trail Tracker", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun TextCol(label: String, valStr: String) {
    Column {
        Text(
            text = label,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valStr,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp
        )
    }
}

@Composable
fun BoxBorder(isTrue: Boolean) = if (isTrue) {
    androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF4CAF50))
} else null
