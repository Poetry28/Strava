package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

/**
 * A beautiful topography map simulator with topographic contours, elevation profiles, and hiking path progress.
 * Demonstrates offline map packaging vividly under offline mode toggle.
 */
@Composable
fun ElevationTopoMap(
    trailPointsJson: String,
    currentProgress: Double,
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val progressAnim by animateFloatAsState(targetValue = currentProgress.toFloat(), label = "progress")

    // Define colors according to Material theme colors
    val gridColor = if (isOffline) Color(0xFF2E3E34) else Color(0xFF2C3539)
    val mapBackground = if (isOffline) Color(0xFF1B241C) else Color(0xFF121B1C)
    val contourColor = if (isOffline) Color(0x2F8FBC8F) else Color(0x3F4F7942)
    val pathColor = Color(0xFFFF5722) // vibrant orange
    val progressTrailColor = Color(0xFF22C55E) // lush green

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(mapBackground, RoundedCornerShape(12.dp))
            .border(2.dp, if (isOffline) Color(0xFF4CAF50) else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().testTag("elevation_map_canvas")) {
            val width = size.width
            val height = size.height

            // 1. Draw Grid Lines representing GPS lock lines
            val columns = 12
            val rows = 6
            val colWidth = width / columns
            val rowHeight = height / rows

            for (i in 1 until columns) {
                drawLine(
                    color = gridColor.copy(alpha = 0.3f),
                    start = Offset(i * colWidth, 0f),
                    end = Offset(i * colWidth, height),
                    strokeWidth = 1f
                )
            }
            for (j in 1 until rows) {
                drawLine(
                    color = gridColor.copy(alpha = 0.3f),
                    start = Offset(0f, j * rowHeight),
                    end = Offset(width, j * rowHeight),
                    strokeWidth = 1f
                )
            }

            // 2. Draw Simulated Contour Circles (topography)
            drawCircle(
                color = contourColor,
                radius = width * 0.45f,
                center = Offset(width * 0.5f, height * 0.5f),
                style = Stroke(width = 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
            )
            drawCircle(
                color = contourColor,
                radius = width * 0.32f,
                center = Offset(width * 0.5f, height * 0.5f),
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = contourColor,
                radius = width * 0.20f,
                center = Offset(width * 0.5f, height * 0.5f),
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = contourColor,
                radius = width * 0.08f,
                center = Offset(width * 0.5f, height * 0.5f),
                style = Stroke(width = 2f)
            )

            // Draw smaller summit contours
            drawCircle(
                color = contourColor,
                radius = width * 0.12f,
                center = Offset(width * 0.8f, height * 0.2f),
                style = Stroke(width = 1f)
            )

            // 3. Draw Hiking Route Path
            // We model path as a beautiful organic wave across the map
            val path = Path()
            val startX = width * 0.1f
            val startY = height * 0.8f
            path.moveTo(startX, startY)

            // Dynamic sine curve to mimic hiking bends
            val controlPoint1X = width * 0.3f
            val controlPoint1Y = height * 0.4f
            val controlPoint2X = width * 0.6f
            val controlPoint2Y = height * 0.7f
            val endX = width * 0.85f
            val endY = height * 0.15f

            path.cubicTo(controlPoint1X, controlPoint1Y, controlPoint2X, controlPoint2Y, endX, endY)

            // Draw full base trail
            drawPath(
                path = path,
                color = pathColor.copy(alpha = 0.5f),
                style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))
            )

            // Draw Completed Section of the trail
            val completedPath = Path()
            completedPath.moveTo(startX, startY)

            // Calculate active coordinates along the bezier curve
            val currT = progressAnim
            if (currT > 0f) {
                // Approximate intermediate steps for drawing progress segment
                for (p in 1..100) {
                    val t = (p / 100f) * currT
                    // Cubic bezier interpolation formula
                    val xt = (1 - t) * (1 - t) * (1 - t) * startX +
                            3 * t * (1 - t) * (1 - t) * controlPoint1X +
                            3 * t * t * (1 - t) * controlPoint2X +
                            t * t * t * endX
                    val yt = (1 - t) * (1 - t) * (1 - t) * startY +
                            3 * t * (1 - t) * (1 - t) * controlPoint1Y +
                            3 * t * t * (1 - t) * controlPoint2Y +
                            t * t * t * endY
                    completedPath.lineTo(xt, yt)
                }

                drawPath(
                    path = completedPath,
                    color = progressTrailColor,
                    style = Stroke(width = 6f)
                )

                // Current Hiker Pin Point
                val pinX = (1 - currT) * (1 - currT) * (1 - currT) * startX +
                        3 * currT * (1 - currT) * (1 - currT) * controlPoint1X +
                        3 * currT * currT * (1 - currT) * controlPoint2X +
                        currT * currT * currT * endX
                val pinY = (1 - currT) * (1 - currT) * (1 - currT) * startY +
                        3 * currT * (1 - currT) * (1 - currT) * controlPoint1Y +
                        3 * currT * currT * (1 - currT) * controlPoint2Y +
                        currT * currT * currT * endY

                drawCircle(
                    color = Color.White,
                    radius = 8f,
                    center = Offset(pinX, pinY)
                )
                drawCircle(
                    color = Color(0xFF3B82F6),
                    radius = 5f,
                    center = Offset(pinX, pinY)
                )
            } else {
                // Hiker is at standard starting point
                drawCircle(
                    color = Color(0xFFFF5722),
                    radius = 8f,
                    center = Offset(startX, startY)
                )
            }
        }

        // Offline Status Top Overlay
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .background(
                    if (isOffline) Color(0xFF2E7D32).copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.65f),
                    RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isOffline) "OFFLINE MAPS ACTIVE" else "ONLINE VECTOR MAPS",
                color = Color.White,
                fontSize = 9.sp,
                style = MaterialTheme.typography.labelSmall
            )
        }

        // Trail Start & Summit Labels
        Text(
            text = "START",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 9.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 12.dp)
        )
        Text(
            text = "🏔️ SUMMIT GATE",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 56.dp, top = 32.dp)
        )
    }
}

/**
 * Draw a beautiful elevation mountain profile line and area gradient.
 */
@Composable
fun ElevationGainChart(
    baseElevM: Double,
    maxElevM: Double,
    progress: Double,
    modifier: Modifier = Modifier
) {
    val progressAnim by animateFloatAsState(targetValue = progress.toColorScale(), label = "chart_progress")
    val displayRange = maxElevM - baseElevM

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Elevation Profile Tracker",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Gain: +${displayRange.toInt()} m",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    val linePath = Path()
                    val backgroundPath = Path()

                    val segments = 50
                    val stepX = width / segments

                    linePath.moveTo(0f, height)
                    backgroundPath.moveTo(0f, height)

                    // Draw alpine slope profile mathematically
                    for (i in 0..segments) {
                        val fraction = i.toFloat() / segments
                        // Sine-based mountain profile
                        val profileHeight = height - (height * fraction * 0.75f) - (height * 0.12f * sin(fraction * 6f))
                        val x = i * stepX
                        val y = profileHeight.coerceIn(5f, height - 5f)

                        linePath.lineTo(x, y)
                        backgroundPath.lineTo(x, y)
                    }

                    backgroundPath.lineTo(width, height)
                    backgroundPath.close()

                    // Draw mountain gradient fill under path
                    drawPath(
                        path = backgroundPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF64B5F6).copy(alpha = 0.5f),
                                Color(0x0064B5F6)
                            )
                        )
                    )

                    // Draw actual profile outline
                    drawPath(
                        path = linePath,
                        color = Color(0xFF1E88E5),
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Calculate hiker marker coordinates on chart
                    val markerX = width * progressAnim
                    val markerFrac = progressAnim
                    val markerY0 = height - (height * markerFrac * 0.75f) - (height * 0.12f * sin(markerFrac * 6f))
                    val markerY = markerY0.coerceIn(5f, height - 5f)

                    // Highlight traveled trail
                    val travelPath = Path()
                    travelPath.moveTo(0f, height)
                    for (i in 0..(segments * markerFrac).toInt()) {
                        val fraction = i.toFloat() / segments
                        val profileY = height - (height * fraction * 0.75f) - (height * 0.12f * sin(fraction * 6f))
                        val x = i * stepX
                        val y = profileY.coerceIn(5f, height - 5f)
                        travelPath.lineTo(x, y)
                    }
                    travelPath.lineTo(markerX, markerY)
                    
                    drawPath(
                        path = travelPath,
                        color = Color(0xFF4CAF50),
                        style = Stroke(width = 5.dp.toPx())
                    )

                    // Live Hiker Circle on Chart
                    drawCircle(
                        color = Color.White,
                        radius = 8f,
                        center = Offset(markerX, markerY)
                    )
                    drawCircle(
                        color = Color(0xFFE53935),
                        radius = 5f,
                        center = Offset(markerX, markerY)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Elev benchmarks labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${baseElevM.toInt()}m Base",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Current: ${(baseElevM + (displayRange * progress)).toInt()}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${maxElevM.toInt()}m Peak",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun Double.toColorScale(): Float = this.toFloat().coerceIn(0f, 1f)

/**
 * Smart Watch Pairing status panel.
 */
@Composable
fun WatchCompanionPanel(
    pairedWatchName: String,
    isConnected: Boolean,
    liveHeartRate: Int,
    liveCadence: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isConnected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Smartwatch Companion",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isConnected) "🔗 Sync active: $pairedWatchName" else "📡 Search watch bluetooth...",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Badge(
                    containerColor = if (isConnected) Color(0xFF4CAF50) else Color(0xFFFF9800),
                    modifier = Modifier.testTag("watch_badge")
                ) {
                    Text(
                        text = if (isConnected) "CONNECTED" else "DISCONNECTED",
                        color = Color.White,
                        fontSize = 8.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            if (isConnected) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$liveHeartRate BPM",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Heart Rate",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                        modifier = Modifier.weight(1f).padding(start = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Radar,
                                contentDescription = null,
                                tint = Color(0xFF1E88E5),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (liveCadence > 0) "$liveCadence SPM" else "STATIONARY",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Stride Cadence",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
