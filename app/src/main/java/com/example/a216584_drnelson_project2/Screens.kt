package com.example.a216584_drnelson_project2

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216584_drnelson_project2.data.TripEntity

// --- SCREEN 1: HOME ---
@Composable
fun HomeScreen(onTypeSelected: (String) -> Unit, onMenuClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF1B5E20)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            IconButton(onClick = onMenuClick, modifier = Modifier.padding(16.dp)) {
                Icon(Icons.Default.Menu, contentDescription = null, tint = Color.White)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "TransitMate",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                ElevatedCard(
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bus_map),
                        contentDescription = "Public Transport Map",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Choose your transport", color = Color.White.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onTypeSelected("Bus") },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bus Tracker", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onTypeSelected("Train") },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81C784)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.List, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Train Tracker", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- SCREEN 2 & 3: SEARCH
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    type: String,
    uiState: TransitUiState,
    historyList: List<TripEntity>,
    onSearch: (String) -> Unit,
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }

    val filteredHistory = remember(historyList, type) {
        historyList.filter { it.transitType.equals(type, ignoreCase = true) }
    }

    val displayList = if (filteredHistory.isNotEmpty()) {
        filteredHistory.map { it.destination }.distinct()
    } else {
        if (type == "Bus") {
            listOf("UKM Bangi", "IOI City Mall", "Midvalley KL", "Kampung Baru")
        } else {
            listOf("KL Sentral", "Wangsa Maju", "Seksyen 4 Bangi", "Kajang")
        }
    }


    val activeAlerts = remember(uiState.communityAlerts, type) {
        uiState.communityAlerts.filter { it.transitType.equals(type, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Track $type", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF1B5E20))
            )
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.fillMaxSize().padding(innerPadding), color = Color(0xFF1B5E20)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(top = 20.dp, bottom = 40.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    TextField(
                        value = input, onValueChange = { input = it },
                        placeholder = { Text("Where to?") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (input.isNotEmpty()) {
                                onSearch(input)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Find $type Routes", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (filteredHistory.isNotEmpty()) Icons.Default.List else Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (filteredHistory.isNotEmpty()) "Recent Searches" else "Recommended Locations",
                            color = Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                items(displayList) { location ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onSearch(location) },
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(location, color = Color.White)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
                        }
                    }
                }


                item {
                    Spacer(modifier = Modifier.height(32.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📢 Live Community Alerts",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeAlerts.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
                        ) {
                            Text(
                                text = "✅ Clear routes. No issues reported by community.",
                                color = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.padding(16.dp),
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                items(activeAlerts) { alert ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD32F2F).copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = alert.issueType,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFCDD2),
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "Live 🌐",
                                    color = Color.Red,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Affected Destination: ${alert.destination}",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 4 & 5: ROUTES ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutePreviewScreen(uiState: TransitUiState, type: String, onRouteSelected: (String, String, String) -> Unit, onBack: () -> Unit) {
    val routes = if (type == "Bus") {
        listOf(Triple("Terminal Bangi", "25 min", "18.2 km"), Triple("Terminal Kajang", "15 min", "10.5 km"), Triple("Terminal Rawang", "40 min", "25.2 km"), Triple("Terminal KL", "10 min", "6.7 km"), Triple("Terminal Cheras", "20 min", "12.8 km"), Triple("Kelana Jaya", "14 min", "2.8 km"), Triple("Terminal Putrajaya", "45 min", "32.5 km"), Triple("Terminal Damansara", "20 min", "12.8 km"))
    } else {
        listOf(Triple("MRT Kajang", "30 min", "20.0 km"), Triple("KTM UKM", "12 min", "8.5 km"), Triple("KTM Bangi", "1 hrs 25 min", "60 km"), Triple("LRT Pudu", "45 min", "32.9 km"), Triple("LRT Cheras", "2 hrs 10 min", "56 km"), Triple("LRT Ampang", "3 hrs 20 min", "79 km"), Triple("LRT Kajang", "1 hrs", "38 km"), Triple("LRT Klang", "40 mins", "21 km"), Triple("LRT Putrajaya", "20 min", "12.8 km"))
    }
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("$type Routes", color = Color.White, fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White) } }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF1B5E20))) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp)) {
            Text("To: ${uiState.destination}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B5E20))
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(routes) { route ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onRouteSelected(route.first, route.second, route.third) },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(route.first, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color(0xFF1B5E20), modifier = Modifier.size(24.dp).padding(horizontal = 4.dp))
                                    Text(uiState.destination, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                                }
                                Text("${route.second} | ${route.third}", color = Color.Gray, fontSize = 14.sp)
                            }
                            Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFF1B5E20))
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 6: DETAILS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    uiState: TransitUiState,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Route Details", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF1B5E20))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Info, null, modifier = Modifier.size(60.dp), tint = Color(0xFF1B5E20))
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Step 1: Book GrabCar or Walk to ${uiState.selectedTerminal}", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Step 2: Take ${uiState.transitType} to ${uiState.destination} (Platform 2A)", color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Step 3: Arrive at destination", color = Color.DarkGray)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)), shape = RoundedCornerShape(12.dp)) {
                Text("Start Journey", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- SCREEN 7: LIVE TRACKING
@Composable
fun LiveTrackingScreen(
    uiState: TransitUiState,
    onReportIssue: (String) -> Unit,
    onEnd: () -> Unit
) {
    var selectedReportedIssue by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Journey in Progress...", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
        Spacer(modifier = Modifier.height(32.dp))
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(8.dp), color = Color(0xFF4CAF50))
        Spacer(modifier = Modifier.height(16.dp))

        Text("Heading to ${uiState.destination}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
        Text("Remaining: ${uiState.estimatedDistance}", color = Color.White.copy(alpha = 0.7f))

        Spacer(modifier = Modifier.height(32.dp))

        // ☁️ FIREBASE COMPONENT
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Is your transit delayed or crowded? 🤔",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Help your community by sharing live updates!",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val issues = listOf("Heavy Crowd 👥", "15m Delay ⏳", "30m Delay ⏳")
                    issues.forEach { issue ->
                        val isThisSelected = selectedReportedIssue == issue
                        Button(
                            onClick = {
                                selectedReportedIssue = issue
                                onReportIssue(issue)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isThisSelected) Color(0xFFFFB300) else Color.White.copy(alpha = 0.2f)
                            ),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            shape = RoundedCornerShape(8.dp),
                            enabled = selectedReportedIssue == null
                        ) {
                            Text(
                                text = issue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isThisSelected) Color.Black else Color.White
                            )
                        }
                    }
                }

                if (selectedReportedIssue != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "✓ Reported to Cloud Database!",
                        color = Color(0xFF81C784),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
        Button(
            onClick = onEnd,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("End Trip", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// --- SCREEN 8: SUMMARY ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    uiState: TransitUiState,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Trip Summary", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF1B5E20))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(80.dp), tint = Color(0xFF1B5E20))
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Destination: ${uiState.destination}", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    Text("Total Time: ${uiState.estimatedTime}", color = Color.Gray)
                    Text("Fare: RM 20.00", color = Color.Gray)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)), shape = RoundedCornerShape(12.dp)) {
                Text("Back to Home", fontWeight = FontWeight.Bold)
            }
        }
    }
}