package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InterventionOverlay
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FocusViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FocusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf("dashboard") }
                
                val bgColors = listOf(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    MaterialTheme.colorScheme.background
                )

                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(bgColors)
                    )
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize().testTag("main_scaffold"),
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    bottomBar = {
                        AppBottomNavigationBar(
                            selectedTab = currentTab,
                            onTabSelected = { currentTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Current View Dispatcher
                        when (currentTab) {
                            "dashboard" -> DashboardScreen(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            "arena" -> ArenaScreen(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            "quests" -> QuestsScreen(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            "community" -> CommunityScreen(
                                modifier = Modifier.fillMaxSize()
                            )
                            "settings" -> SettingsScreen(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Immersive Wellness Intervention overlay popover on top
                        InterventionOverlay(viewModel = viewModel)
                    }
                }
            }
        }
    }
    }
}

@Composable
fun AppBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    val items = listOf(
        NavigationTabItem("dashboard", "Dashboard", Icons.Default.Dashboard),
        NavigationTabItem("arena", "Arena", Icons.Default.SportsEsports),
        NavigationTabItem("quests", "Quests", Icons.Default.EmojiEvents),
        NavigationTabItem("community", "Circles", Icons.Default.Group),
        NavigationTabItem("settings", "Settings", Icons.Default.Settings)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
        modifier = Modifier.testTag("app_bottom_nav_bar")
    ) {
        items.forEach { item ->
            val active = selectedTab == item.id
            NavigationBarItem(
                selected = active,
                onClick = { onTabSelected(item.id) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                modifier = Modifier.testTag("nav_item_${item.id}")
            )
        }
    }
}

data class NavigationTabItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)
