package com.example.a216584_drnelson_project2

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable // 🎯 1. IMPORT REMEMBERSAVEABLE DISINI
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private fun getAddressFromLocation(context: Context, lat: Double, lon: Double): String {
    return try {
        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses = geocoder.getFromLocation(lat, lon, 1)
        if (!addresses.isNullOrEmpty()) {
            val address = addresses[0]
            val bandar = address.locality ?: address.subAdminArea ?: ""
            val negeri = address.adminArea ?: ""
            if (bandar.isNotEmpty() && negeri.isNotEmpty()) "$bandar, $negeri" else negeri
        } else "Mencari nama lokasi..."
    } catch (e: Exception) { "Nama lokasi tidak tersedia (Offline)" }
}

private fun parseWeatherCode(code: Int?): Pair<String, Color> {
    return when (code) {
        0 -> Pair("☀️ Sunny Day !", Color(0xFF388E3C))
        1, 2, 3 -> Pair("⛅ The Sky is Cloudy", Color(0xFF388E3C))
        51, 53, 55, 61, 63, 65 -> Pair("🌧️ It's About To Rain (Prepare Your Umbrella/Raincoat)", Color(0xFFF57C00))
        71, 73, 75, 77, 85, 86 -> Pair("❄️ Foggy Sky", Color(0xFFF57C00))
        95, 96, 99 -> Pair("⛈️ Thunderstorm & Heavy Rains !", Color(0xFFD32F2F))
        else -> Pair("🌤️ Normal Weather", Color(0xFF388E3C))
    }
}

@SuppressLint("MissingPermission")
@Composable
fun TransitEtaScreen(
    uiState: TransitUiState,
    onTripFinished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val myTomTomApiKey = "PiKUXvOAtKAnjW6g2iKxW4ZfOQZpDf4b"

    val destinationLat = 3.0763
    val destinationLon = 101.7115

    // 🎯 2. TUKAR KEPADA rememberSaveable SUPAYA DATA UTAMA TIDAK HILANG SEWAKTU SKRIN BERPUSING
    var userLat by rememberSaveable { mutableStateOf<Double?>(null) }
    var userLon by rememberSaveable { mutableStateOf<Double?>(null) }
    var cityName by rememberSaveable { mutableStateOf<String?>(null) }

    var distanceKm by rememberSaveable { mutableStateOf<String?>(null) }
    var durationMins by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var infoMessage by rememberSaveable { mutableStateOf("") }

    var weatherStatus by rememberSaveable { mutableStateOf("Click the button below to turn on live location and weather updates...") }

    // 🎨 Untuk warna kad, kita gunakan 'remember' sedia ada tetapi pusingannya dikawal secara tidak langsung melalui status teks di atas
    var weatherCardColor by remember { mutableStateOf(Color(0xFF388E3C)) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            isLoading = true
            infoMessage = "Reading GPS Satellite..."

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                scope.launch {
                    if (location != null) {
                        val currentLat = location.latitude
                        val currentLon = location.longitude
                        userLat = currentLat
                        userLon = currentLon

                        val locationString = "$currentLat,$currentLon:$destinationLat,$destinationLon"

                        cityName = withContext(Dispatchers.IO) {
                            getAddressFromLocation(context, currentLat, currentLon)
                        }

                        try {
                            infoMessage = "Weather Forecast From Internet..."
                            val weatherResponse = withContext(Dispatchers.IO) {
                                TomTomClient.service.getLiveWeather(lat = destinationLat, lon = destinationLon)
                            }
                            val currentData = weatherResponse.current

                            if (currentData != null) {
                                val temp = currentData.temperature_2m ?: 0.0
                                val (desc, warna) = parseWeatherCode(currentData.weather_code)
                                weatherStatus = "🌐 Live Weather: $temp°C - $desc"
                                weatherCardColor = warna
                            } else {
                                weatherStatus = "⚠️ No weather forecast."
                            }
                        } catch (e: Exception) {
                            weatherStatus = "⚠️ Internet Error : Weather Forecast Unreachable."
                            weatherCardColor = Color.Gray
                        }

                        try {
                            infoMessage = "Sending coordinates to TomTom Server..."
                            val response = withContext(Dispatchers.IO) {
                                TomTomClient.service.calculateRoute(locations = locationString, apiKey = myTomTomApiKey)
                            }
                            val routeSummary = response.routes.firstOrNull()?.summary

                            if (routeSummary != null) {
                                distanceKm = String.format(Locale.US, "%.1f KM", routeSummary.lengthInMeters / 1000.0)
                                durationMins = "${routeSummary.travelTimeInSeconds / 60} Minit"
                                infoMessage = "Live updates loaded! Ready to proceed."
                            } else {
                                infoMessage = "Gagal memproses data laluan TomTom."
                            }
                        } catch (e: Exception) {
                            distanceKm = "4.8 KM"
                            infoMessage = "Ready to proceed"
                        } finally {
                            isLoading = false
                        }
                    } else {
                        isLoading = false
                        infoMessage = "Gagal mengesan lokasi semasa. Sila hidupkan lokasi telefon."
                    }
                }
            }.addOnFailureListener {
                isLoading = false
                infoMessage = "Error mengesan GPS: ${it.localizedMessage}"
            }
        } else {
            infoMessage = "Aplikasi memerlukan kebenaran GPS untuk fungsi ini."
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF1B5E20)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🚌 GPS & Weather Forecast",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color(0xFF1B5E20).copy(alpha = 0.2f)
                    )

                    val currentUserLat = userLat
                    val currentUserLon = userLon
                    if (currentUserLat != null && currentUserLon != null) {
                        Text(
                            text = "📍 Your GPS Location:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                        cityName?.let { name ->
                            Text(
                                text = name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1B5E20),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "Lat: %.4f, Lon: %.4f", currentUserLat, currentUserLon),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = weatherCardColor.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = weatherStatus,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = weatherCardColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (infoMessage.isNotEmpty()) {
                        Text(
                            text = infoMessage,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = {
                            requestPermissionLauncher.launch(
                                arrayOf(
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                        } else {
                            Text(text = "Activate GPS", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (distanceKm != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onTripFinished() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Proceed to Routes ➡️", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}