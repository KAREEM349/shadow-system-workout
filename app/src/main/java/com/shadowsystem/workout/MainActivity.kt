package com.shadowsystem.workout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shadowsystem.workout.service.MidnightAlarmReceiver
import com.shadowsystem.workout.ui.screens.PenaltyScreen
import com.shadowsystem.workout.ui.screens.SettingsScreen
import com.shadowsystem.workout.ui.screens.StatusScreen
import com.shadowsystem.workout.ui.theme.*
import com.shadowsystem.workout.ui.viewmodel.SystemViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MidnightAlarmReceiver.scheduleNextMidnight(this)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ShadowSystemTheme {
                    ShadowSystemApp()
                }
            }
        }
    }
}

@Composable
fun ShadowSystemApp(viewModel: SystemViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.refreshDateCheck()
    }

    Scaffold(
        containerColor = ShadowBackground,
        bottomBar = {
            NavigationBar(containerColor = ShadowSurfaceCard) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "الحالة") },
                    label = { Text("الحالة") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = MonarchPurpleGlow, selectedTextColor = MonarchPurpleGlow)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Warning, contentDescription = "العقاب") },
                    label = { Text("العقاب") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PenaltyCrimson, selectedTextColor = PenaltyCrimson)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "الإعدادات") },
                    label = { Text("الإعدادات") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemCyan, selectedTextColor = SystemCyan)
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> StatusScreen(
                    state = state,
                    quests = viewModel.getTodayQuests(),
                    onToggleQuest = { viewModel.onToggleQuest(it) }
                )
                1 -> PenaltyScreen(state = state)
                2 -> SettingsScreen()
            }
        }
    }
}
