package com.shadowsystem.workout

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shadowsystem.workout.service.MidnightAlarmReceiver
import com.shadowsystem.workout.service.WorkoutReminderReceiver
import com.shadowsystem.workout.ui.screens.*
import com.shadowsystem.workout.ui.theme.*
import com.shadowsystem.workout.ui.viewmodel.SystemViewModel

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        MidnightAlarmReceiver.scheduleNextMidnight(this)
        WorkoutReminderReceiver.scheduleAllReminders(this)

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
    var selectedQuestId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshDateCheck()
    }

    val todayQuests = remember(state) { viewModel.buildTodayQuests(state) }
    val nutritionQuests = remember(state) { viewModel.buildNutritionQuests(state) }
    val openedQuest = todayQuests.find { it.id == selectedQuestId }

    Scaffold(
        containerColor = ShadowBackground,
        bottomBar = {
            if (openedQuest == null) {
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
                        icon = { Icon(Icons.Default.Restaurant, contentDescription = "التغذية") },
                        label = { Text("التغذية") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemGreen, selectedTextColor = SystemGreen)
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Warning, contentDescription = "العقاب") },
                        label = { Text("العقاب") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = PenaltyCrimson, selectedTextColor = PenaltyCrimson)
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "الإعدادات") },
                        label = { Text("الإعدادات") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemCyan, selectedTextColor = SystemCyan)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (openedQuest != null) {
                QuestDetailScreen(
                    quest = openedQuest,
                    onBack = { selectedQuestId = null },
                    onToggleComplete = { viewModel.onToggleQuest(openedQuest) }
                )
            } else {
                when (selectedTab) {
                    0 -> StatusScreen(
                        state = state,
                        quests = todayQuests,
                        onToggleQuest = { viewModel.onToggleQuest(it) },
                        onOpenQuestDetail = { selectedQuestId = it.id },
                        onToggleStudyMode = { viewModel.onToggleStudyMode(it) }
                    )
                    1 -> NutritionScreen(
                        state = state,
                        nutritionQuests = nutritionQuests,
                        onToggleNutrition = { viewModel.onToggleNutrition(it) },
                        onToggleClaimReward = { viewModel.onToggleClaimReward(it) }
                    )
                    2 -> PenaltyScreen(state = state)
                    3 -> SettingsScreen()
                }
            }
        }
    }
}
