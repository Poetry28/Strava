package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.AppDatabase
import com.example.data.repository.TrailRepository
import com.example.ui.TrailViewModel
import com.example.ui.TrailViewModelFactory
import com.example.ui.screens.AiTrainingScreen
import com.example.ui.screens.HistoryLogScreen
import com.example.ui.screens.TrailsDashboardScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: TrailViewModel

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Bootstrap database, repository, & viewmodel
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TrailRepository(database.trailDao())
        val factory = TrailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[TrailViewModel::class.java]

        setContent {
            MyApplicationTheme {
                var selectedTab by remember { mutableIntStateOf(0) }
                val isOffline by viewModel.isOfflineMode.collectAsState()
                val userProfile by viewModel.userProfile.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize().testTag("app_scaffold"),
                    containerColor = Color(0xFF1A1C1E),
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = "ACTIVE TREK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                        letterSpacing = 1.5.sp
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Terrain,
                                            contentDescription = "TrailPace",
                                            tint = if (isOffline) Color(0xFFA5D6A7) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "TrailPace",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            },
                            actions = {
                                // Status Pills with rounded badge
                                if (isOffline) {
                                    Row(
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .background(Color(0xFF3F2D2D), CircleShape)
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.OfflineBolt,
                                            contentDescription = "Off-grid",
                                            tint = Color(0xFFFFDAD6),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "OFFLINE ACTIVE",
                                            color = Color(0xFFFFDAD6),
                                            fontSize = 9.sp,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                } else {
                                    userProfile?.let { pf ->
                                        if (pf.mockWatchConnected) {
                                            Row(
                                                modifier = Modifier
                                                    .padding(end = 12.dp)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .background(Color(0xFFA5D6A7), CircleShape)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = pf.pairedWatchName,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 9.sp,
                                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF1A1C1E)
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xFF212427),
                            tonalElevation = 8.dp,
                            modifier = Modifier.testTag("bottom_nav")
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Terrain, contentDescription = "Trails") },
                                label = { Text("Explore Trails", fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1A371E),
                                    selectedTextColor = Color(0xFFE2E2E6),
                                    indicatorColor = Color(0xFFD0E8D0),
                                    unselectedIconColor = Color(0xFFE2E2E6).copy(alpha = 0.6f),
                                    unselectedTextColor = Color(0xFFE2E2E6).copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_explore")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Coaching") },
                                label = { Text("AI Coach", fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1A371E),
                                    selectedTextColor = Color(0xFFE2E2E6),
                                    indicatorColor = Color(0xFFD0E8D0),
                                    unselectedIconColor = Color(0xFFE2E2E6).copy(alpha = 0.6f),
                                    unselectedTextColor = Color(0xFFE2E2E6).copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_coaching")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Default.History, contentDescription = "Logs") },
                                label = { Text("History logs", fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1A371E),
                                    selectedTextColor = Color(0xFFE2E2E6),
                                    indicatorColor = Color(0xFFD0E8D0),
                                    unselectedIconColor = Color(0xFFE2E2E6).copy(alpha = 0.6f),
                                    unselectedTextColor = Color(0xFFE2E2E6).copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("tab_history")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1A1C1E))
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> TrailsDashboardScreen(viewModel = viewModel)
                            1 -> AiTrainingScreen(viewModel = viewModel)
                            2 -> HistoryLogScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
