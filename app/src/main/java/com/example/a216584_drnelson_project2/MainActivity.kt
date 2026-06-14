package com.example.a216584_drnelson_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: TransitViewModel by viewModels {
        TransitViewModel.Factory((application as TransitApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val uiState by viewModel.uiState.collectAsState()
                    val searchHistory by viewModel.searchHistory.collectAsState()

                    var currentScreen by rememberSaveable { mutableStateOf("home") }

                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    when (currentScreen) {
                        "home" -> {
                            ModalNavigationDrawer(
                                drawerState = drawerState,
                                drawerContent = {
                                    ModalDrawerSheet {
                                        Surface(
                                            modifier = Modifier
                                                .requiredWidth(280.dp)
                                                .fillMaxSize(),
                                            color = Color(0xFFE8F5E9)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Text(
                                                    text = "TransitMate Menu",
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1B5E20),
                                                    modifier = Modifier.padding(16.dp)
                                                )
                                                HorizontalDivider(color = Color(0xFF1B5E20).copy(alpha = 0.2f))
                                                Spacer(modifier = Modifier.height(16.dp))

                                                // Menu 1: Home
                                                NavigationDrawerItem(
                                                    label = { Text("Home", fontWeight = FontWeight.Bold) },
                                                    selected = currentScreen == "home",
                                                    colors = NavigationDrawerItemDefaults.colors(
                                                        selectedContainerColor = Color(0xFF1B5E20).copy(alpha = 0.15f),
                                                        selectedTextColor = Color(0xFF1B5E20)
                                                    ),
                                                    onClick = {
                                                        scope.launch { drawerState.close() }
                                                    }
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))

                                                // Menu 2: Reset Trip & Clear History
                                                NavigationDrawerItem(
                                                    label = { Text("Reset Current Trip", fontWeight = FontWeight.Bold) },
                                                    selected = false,
                                                    colors = NavigationDrawerItemDefaults.colors(
                                                        unselectedTextColor = Color.DarkGray
                                                    ),
                                                    onClick = {
                                                        viewModel.clearAllHistory()
                                                        viewModel.resetTrip()
                                                        scope.launch { drawerState.close() }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            ) {
                                HomeScreen(
                                    onTypeSelected = { transportType ->
                                        viewModel.setTransitType(transportType)
                                        currentScreen = "search"
                                    },
                                    onMenuClick = {
                                        scope.launch { drawerState.open() }
                                    }
                                )
                            }
                        }

                        // STEP 1: Masukkan Destination
                        "search" -> {
                            SearchScreen(
                                type = uiState.transitType,
                                uiState = uiState,
                                historyList = searchHistory,
                                onSearch = { destinationName ->
                                    viewModel.updateDestination(destinationName)

                                    currentScreen = "weather_gps_activation"
                                },
                                onBack = { currentScreen = "home" }
                            )
                        }

                        // STEP 2: Weather & GPS Check (TransitEtaScreen)
                        "weather_gps_activation" -> {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = Color(0xFF1B5E20)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    TransitEtaScreen(
                                        uiState = uiState,
                                        onTripFinished = {

                                            currentScreen = "route_selection"
                                        }
                                    )
                                }
                            }
                        }

                        // STEP 3: Pilih Route (RoutePreviewScreen)
                        "route_selection" -> {
                            RoutePreviewScreen(
                                uiState = uiState,
                                type = uiState.transitType,
                                onRouteSelected = { terminal, time, distance ->
                                    viewModel.selectRoute(terminal, time, distance)
                                    currentScreen = "route_details"
                                },
                                onBack = { currentScreen = "weather_gps_activation" }
                            )
                        }

                        // STEP 4: Route Details (DetailsScreen)
                        "route_details" -> {
                            DetailsScreen(
                                uiState = uiState,
                                onStart = {
                                    viewModel.startJourney()
                                    currentScreen = "journey_in_progress"
                                },
                                onBack = { currentScreen = "route_selection" }
                            )
                        }

                        // STEP 5: Journey In Progress (LiveTrackingScreen)
                        "journey_in_progress" -> {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = Color(0xFF1B5E20)
                            ) {
                                LiveTrackingScreen(
                                    uiState = uiState,
                                    onReportIssue = { issueType ->

                                        viewModel.reportTransitIssue(issueType)
                                    },
                                    onEnd = {
                                        currentScreen = "summary"
                                    }
                                )
                            }
                        }

                        // STEP 6: Trip Summary (SummaryScreen)
                        "summary" -> {
                            SummaryScreen(
                                uiState = uiState,
                                onFinish = {
                                    viewModel.resetTrip()
                                    currentScreen = "home"
                                },
                                onBack = {
                                    viewModel.resetTrip()
                                    currentScreen = "home"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}