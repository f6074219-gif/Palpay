package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WalletDatabase
import com.example.data.WalletRepository
import com.example.ui.WalletViewModel
import com.example.ui.WalletViewModelFactory
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.SendReceiveScreen
import com.example.ui.theme.MyApplicationTheme

enum class WalletTab(val label: String, val icon: ImageVector, val tag: String) {
    HOME("Home", Icons.Default.Home, "tab_home"),
    TRANSFER("Transfer", Icons.Default.SwapHoriz, "tab_transfer"),
    CARDS("Cards", Icons.Default.CreditCard, "tab_cards"),
    INSIGHTS("Insights", Icons.Default.TrendingUp, "tab_insights")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize Room Database & Repositories securely inside Activity context
                val context = LocalContext.current.applicationContext
                val database = WalletDatabase.getDatabase(context)
                val repository = WalletRepository(database.walletDao())
                
                // Construct WalletViewModel
                val viewModel: WalletViewModel = viewModel(
                    factory = WalletViewModelFactory(application, repository)
                )

                var activeTab by remember { mutableStateOf(WalletTab.HOME) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                                .border(
                                    width = 1.dp,
                                    color = Color(0x0DFFFFFF), // 5% Transparent White
                                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                                )
                                .testTag("bottom_nav_bar")
                        ) {
                            WalletTab.values().forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    label = { Text(tab.label) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = "${tab.label} Navigation Icon"
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "MainTabTransition"
                        ) { targetTab ->
                            when (targetTab) {
                                WalletTab.HOME -> DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToSend = { activeTab = WalletTab.TRANSFER },
                                    onNavigateToCards = { activeTab = WalletTab.CARDS },
                                    onNavigateToInsights = { activeTab = WalletTab.INSIGHTS }
                                )
                                WalletTab.TRANSFER -> SendReceiveScreen(
                                    viewModel = viewModel
                                )
                                WalletTab.CARDS -> CardsScreen(
                                    viewModel = viewModel
                                )
                                WalletTab.INSIGHTS -> InsightsScreen(
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
