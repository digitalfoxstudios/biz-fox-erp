package com.digitalfox.bizfoxerp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.util.Locale

data class MapAddressSelection(
    val latitude: Double,
    val longitude: Double,
    val formattedAddress: String,
    val flatNumber: String = "",
    val buildingName: String = "",
    val street: String = "",
    val area: String = "",
    val landmark: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val country: String = "India"
)

private fun addressSelection(address: Address?, point: GeoPoint): MapAddressSelection {
    val area = address?.subLocality?.takeIf { it.isNotBlank() }
        ?: address?.subAdminArea?.takeIf { it.isNotBlank() }
        ?: address?.locality.orEmpty()
    val city = address?.locality?.takeIf { it.isNotBlank() }
        ?: address?.subAdminArea.orEmpty()
    return MapAddressSelection(
        latitude = point.latitude,
        longitude = point.longitude,
        formattedAddress = address?.getAddressLine(0).orEmpty(),
        street = address?.thoroughfare.orEmpty(),
        area = area,
        landmark = address?.featureName?.takeIf { it.isNotBlank() && it != area }.orEmpty(),
        city = city,
        state = address?.adminArea.orEmpty(),
        pincode = address?.postalCode.orEmpty(),
        country = address?.countryName?.takeIf { it.isNotBlank() } ?: "India"
    )
}

@Composable
fun CustomerMapPicker(
    initialLatitude: Double?,
    initialLongitude: Double?,
    onDismiss: () -> Unit,
    onConfirm: (MapAddressSelection) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var locating by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<MapAddressSelection?>(null) }
    var message by remember { mutableStateOf("Drag the map to move the pin to the exact customer address.") }
    val startPoint = remember(initialLatitude, initialLongitude) {
        if (initialLatitude != null && initialLongitude != null) GeoPoint(initialLatitude, initialLongitude)
        else GeoPoint(20.5937, 78.9629)
    }
    val map = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(if (initialLatitude != null) 17.0 else 14.0)
            controller.setCenter(startPoint)
        }
    }

    suspend fun resolve(point: GeoPoint): MapAddressSelection {
        return withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                val address = Geocoder(context, Locale.getDefault())
                    .getFromLocation(point.latitude, point.longitude, 1)?.firstOrNull()
                addressSelection(address, point)
            } catch (_: Exception) {
                addressSelection(null, point)
            }
        }
    }

    LaunchedEffect(map) {
        selected = resolve(map.mapCenter as GeoPoint)
        message = "Map ready. Use your current location or move the map pin elsewhere."
    }

    DisposableEffect(map) {
        map.onResume()
        map.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                scope.launch {
                    delay(650)
                    val point = map.mapCenter as GeoPoint
                    selected = resolve(point)
                    message = "Location updated from the map pin."
                }
            }
            false
        }
        onDispose {
            map.setOnTouchListener(null)
            map.onPause()
            map.onDetach()
        }
    }

    fun centreOnCurrentLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            message = "Allow location access to use your current position."
            return
        }
        locating = true
        try {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val provider = if (fine) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
            if (Build.VERSION.SDK_INT >= 30) {
                manager.getCurrentLocation(provider, CancellationSignal(), context.mainExecutor) { location: Location? ->
                    val found = location ?: try { manager.getLastKnownLocation(provider) } catch (_: Exception) { null }
                    if (found == null) {
                        message = "Could not get a current location. Move the map to choose another place."
                        locating = false
                    } else {
                        val point = GeoPoint(found.latitude, found.longitude)
                        map.controller.animateTo(point)
                        map.controller.setZoom(18.0)
                        scope.launch { selected = resolve(point); message = "Current location selected. Adjust the map if needed." }
                        locating = false
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val found = manager.getLastKnownLocation(provider)
                    ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (found == null) {
                    message = "Current location is unavailable. Move the map to choose another place."
                } else {
                    val point = GeoPoint(found.latitude, found.longitude)
                    map.controller.animateTo(point)
                    map.controller.setZoom(18.0)
                    scope.launch { selected = resolve(point); message = "Current location selected. Adjust the map if needed." }
                }
                locating = false
            }
        } catch (_: SecurityException) {
            message = "Location permission is required."
            locating = false
        } catch (e: Exception) {
            message = e.message ?: "Unable to get the current location."
            locating = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true) centreOnCurrentLocation()
        else message = "Location permission denied. You can still move the map pin manually."
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF5F6FA)) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                    Column(Modifier.weight(1f)) {
                        Text("Select delivery address", color = Color(0xFF17253B), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Pin the exact customer location", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(factory = { map }, modifier = Modifier.fillMaxSize())
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Selected map pin",
                        tint = Color(0xFFC2185B),
                        modifier = Modifier.align(Alignment.Center).size(58.dp).offset(y = (-25).dp)
                    )
                    Surface(
                        Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
                        shape = CircleShape, shadowElevation = 5.dp, color = Color.White
                    ) {
                        TextButton(
                            enabled = !locating,
                            onClick = {
                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fine || coarse) centreOnCurrentLocation()
                                else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            }
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFFC2185B))
                            Spacer(Modifier.width(8.dp))
                            Text(if (locating) "Locating..." else "Current location", color = Color(0xFF17253B), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Surface(
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
                        shape = CircleShape, shadowElevation = 5.dp, color = Color.White
                    ) {
                        Row(Modifier.clickable { message = "Drag or zoom the map to any other address. The centre pin marks the selected place." }.padding(horizontal = 15.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Map, contentDescription = null, tint = Color(0xFFC2185B))
                            Spacer(Modifier.width(7.dp))
                            Text("Choose another location", color = Color(0xFF17253B), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Surface(color = Color.White, shadowElevation = 10.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("CURRENT SELECTION", color = Color.Gray, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        Text(
                            selected?.formattedAddress?.takeIf { it.isNotBlank() } ?: "Move the map pin to select the address",
                            color = Color(0xFF17253B), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium
                        )
                        val locationLine = selected?.let { listOf(it.area, it.city, it.state, it.pincode, it.country).filter { v -> v.isNotBlank() }.distinct().joinToString(", ") }.orEmpty()
                        if (locationLine.isNotBlank()) Text(locationLine, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                        Text(message, color = Color(0xFF718096), style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = {
                                scope.launch {
                                    val point = map.mapCenter as GeoPoint
                                    onConfirm(resolve(point))
                                }
                            },
                            enabled = selected != null,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add more address details", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IndianStateDropdown(value: String, onValueChange: (String) -> Unit, label: String = "State *") {
    val states = listOf(
        "Andhra Pradesh","Arunachal Pradesh","Assam","Bihar","Chhattisgarh","Goa","Gujarat",
        "Haryana","Himachal Pradesh","Jharkhand","Karnataka","Kerala","Madhya Pradesh",
        "Maharashtra","Manipur","Meghalaya","Mizoram","Nagaland","Odisha","Punjab",
        "Rajasthan","Sikkim","Tamil Nadu","Telangana","Tripura","Uttar Pradesh",
        "Uttarakhand","West Bengal","Andaman and Nicobar Islands","Chandigarh",
        "Dadra and Nagar Haveli and Daman and Diu","Delhi","Jammu and Kashmir",
        "Ladakh","Lakshadweep","Puducherry","Other"
    )
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text(if (value.isBlank()) label else value, modifier = Modifier.weight(1f), color = if (value.isBlank()) Color.Gray else Color(0xFF17253B))
            Text("⌄", color = Color(0xFF17253B))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 320.dp)) {
            states.forEach { state ->
                DropdownMenuItem(text = { Text(state) }, onClick = { onValueChange(if (state == "Other") "" else state); expanded = false })
            }
        }
    }
}
