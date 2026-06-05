package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.HikeRecordEntity
import com.example.ui.TrailViewModel
import java.util.Date

@Composable
fun HistoryLogScreen(
    viewModel: TrailViewModel,
    modifier: Modifier = Modifier
) {
    val hikeRecords by viewModel.hikeRecords.collectAsState()
    val trails by viewModel.trails.collectAsState()

    // Calculations of cumulative metrics
    val totalHikes = hikeRecords.size
    val totalElevGain = hikeRecords.sumOf { it.elevationGainMeters }
    
    // Total distance is the sum of coordinates or let's associate they match trail length
    val totalDistance = hikeRecords.sumOf { h ->
        val matchingTrail = trails.find { it.id == h.trailId }
        matchingTrail?.lengthKm ?: 0.0
    }

    val avgHr = if (hikeRecords.isNotEmpty()) {
        hikeRecords.sumOf { h -> h.avgHeartRate } / hikeRecords.size
    } else 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("history_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. Core Summary Metrics Bar (Grid-like columns)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth().testTag("stats_summary_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🏆 Trail Career Achievements",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatCard("Completed", "$totalHikes", "routes", Modifier.weight(1f))
                        StatCard("Distance", String.format("%.1f", totalDistance), "total km", Modifier.weight(1f))
                        StatCard("Ascent", "${totalElevGain.toInt()} m", "cumulative", Modifier.weight(1f))
                        StatCard("Avg Pulse", if (avgHr > 0) "$avgHr" else "--", "bpm", Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. Chronological Lists Header
        item {
            Text(
                text = "Chronological Completed Loops",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // 3. Hike card entries
        if (hikeRecords.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No recorded trail completions yet.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Try triggering 'Start active GPS Trail Tracker' on the explore panel!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        } else {
            items(hikeRecords) { record ->
                HikeRecordItemCard(record = record, trails = trails)
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(1.dp))
        Text(text = unit, fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun HikeRecordItemCard(
    record: HikeRecordEntity,
    trails: List<com.example.data.database.TrailEntity>
) {
    val matchingTrail = trails.find { it.id == record.trailId }
    val dist = matchingTrail?.lengthKm ?: 0.0

    val dateStr = DateFormat.format("MMM d, yyyy  h:mm a", Date(record.dateMillis)).toString()

    Card(
        modifier = Modifier.fillMaxWidth().testTag("hike_record_${record.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: title & weather
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = record.trailName,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = dateStr,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Weather badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    val weatherIcon = when (record.weatherConditions.lowercase()) {
                        "sunny" -> Icons.Default.WbSunny
                        "cloudy" -> Icons.Default.Cloud
                        "rainy" -> Icons.Default.Umbrella
                        else -> Icons.Default.Thunderstorm
                    }
                    Icon(
                        imageVector = weatherIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = record.weatherConditions,
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Trail and watch readings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem("DISTANCE", "${dist}k", Icons.Default.DirectionsRun)
                MetricItem("DURATION", String.format("%.1f m", record.durationMinutes), Icons.Default.Schedule)
                MetricItem("CLIMBED", "+${record.elevationGainMeters.toInt()}m", Icons.Default.Terrain)
                
                if (record.avgHeartRate > 0) {
                    MetricItem("WATCH HR", "${record.avgHeartRate} bpm", Icons.Default.Favorite, Color(0xFFE53935))
                } else {
                    MetricItem("GPS SPEED", String.format("%.1fm/k", record.paceMinPerKm), Icons.Default.TrendingUp)
                }
            }

            if (record.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.NoteAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = record.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color = MaterialTheme.colorScheme.primary) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(text = label, fontSize = 7.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp)
        }
    }
}
