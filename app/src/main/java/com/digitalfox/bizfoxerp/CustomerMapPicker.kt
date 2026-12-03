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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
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

private data class MapSearchResult(val title: String, val subtitle: String, val point: GeoPoint)

private fun addressSelection(address: Address?, point: GeoPoint): MapAddressSelection {
    val lines = address?.getAddressLine(0).orEmpty()
    val area = address?.subLocality?.takeIf { it.isNotBlank() }
        ?: address?.subAdminArea?.takeIf { it.isNotBlank() }
        ?: address?.locality.orEmpty()
    val city = address?.locality?.takeIf { it.isNotBlank() }
        ?: address?.subAdminArea.orEmpty()
    return MapAddressSelection(
        latitude = point.latitude,
        longitude = point.longitude,
        formattedAddress = lines,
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
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<MapSearchResult>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var locating by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Move the map to place the pin on the exact address.") }
    var searchToken by remember { mutableIntStateOf(0) }
    val startPoint = remember(initialLatitude, initialLongitude) {
        if (initialLatitude != null && initialLongitude != null) GeoPoint(initialLatitude, initialLongitude)
        else GeoPoint(20.5937, 78.9629)
    }
    val map = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(if (initialLatitude != null) 17.0 else 5.0)
            controller.setCenter(startPoint)
        }
    }
    DisposableEffect(map) {
        map.onResume()
        onDispose {
            map.onPause()
            map.onDetach()
        }
    }

    fun reverseGeocode(point: GeoPoint, done: (MapAddressSelection) -> Unit) {
        scope.launch {
            try {
                val selected = withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    val address = Geocoder(context, Locale.getDefault())
                        .getFromLocation(point.latitude, point.longitude, 1)?.firstOrNull()
                    addressSelection(address, point)
                }
                done(selected)
            } catch (_: Exception) {
                done(addressSelection(null, point))
            }
        }
    }

    fun moveToCurrentLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            message = "Allow location permission to centre the map on your current location."
            return
        }
        locating = true
        try {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val provider = if (fine) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
            if (Build.VERSION.SDK_INT >= 30) {
                manager.getCurrentLocation(provider, CancellationSignal(), context.mainExecutor) { location ->
                    val resolved = location ?: try {
                        manager.getLastKnownLocation(provider)
                    } catch (_: Exception) { null }
                    if (resolved == null) {
                        message = "Current GPS fix is unavailable. Search or move the map to select another location."
                    } else {
                        map.controller.animateTo(GeoPoint(resolved.latitude, resolved.longitude))
                        map.controller.setZoom(18.0)
                        message = "Map centred on your current location. Move the map if needed."
                    }
                    locating = false
                }
            } else {
                @Suppress("DEPRECATION")
                val location: Location? = manager.getLastKnownLocation(provider)
                    ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (location == null) {
                    message = "Current GPS fix is unavailable on this Android version. Search or move the map to select another location."
                } else {
                    map.controller.animateTo(GeoPoint(location.latitude, location.longitude))
                    map.controller.setZoom(18.0)
                    message = "Map centred on your last known current location. Move the map if needed."
                }
                locating = false
            }
        } catch (_: SecurityException) {
            message = "Location permission is required. You can still search or move the map."
            locating = false
        } catch (e: Exception) {
            message = e.message ?: "Unable to read the current location."
            locating = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true) moveToCurrentLocation()
        else message = "Location permission denied. Search or move the map to choose an address."
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF5F6FA)) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                    Text("Select customer location", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF17253B))
                }
                Row(
                    Modifier.fillMaxWidth().padding(12.dp).background(Color.White, RoundedCornerShape(28.dp)).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.DarkGray)
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Search an area or address") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    if (query.isNotBlank()) IconButton(onClick = { query = ""; results = emptyList() }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                    TextButton(enabled = query.isNotBlank() && !searching, onClick = {
                        val token = ++searchToken
                        searching = true
                        results = emptyList()
                        scope.launch {
                            val found = withContext(Dispatchers.IO) {
                                try {
                                    @Suppress("DEPRECATION")
                                    Geocoder(context, Locale.getDefault()).getFromLocationName(query, 8)
                                        ?.mapNotNull { a ->
                                            val lat = a.latitude
                                            val lon = a.longitude
                                            if (lat.isFinite() && lon.isFinite()) MapSearchResult(
                                                a.featureName?.takeIf { it.isNotBlank() } ?: query,
                                                a.getAddressLine(0).orEmpty(),
                                                GeoPoint(lat, lon)
                                            ) else null
                                        }.orEmpty()
                                } catch (_: Exception) { emptyList() }
                            }
                            if (token == searchToken) {
                                results = found
                                searching = false
                                if (found.isEmpty()) message = "No matching places found. Try another search or move the map."
                            }
                        }
                    }) { Text("Search") }
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(factory = { map }, modifier = Modifier.fillMaxSize())
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Map pin",
                        tint = Color(0xFFC2185B),
                        modifier = Modifier.align(Alignment.Center).size(54.dp).offset(y = (-22).dp)
                    )
                    if (results.isNotEmpty()) {
                        Surface(
                            Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                                .heightIn(max = 220.dp),
                            shape = RoundedCornerShape(16.dp), shadowElevation = 8.dp, color = Color.White
                        ) {
                            LazyColumn {
                                items(results) { item ->
                                    Column(Modifier.fillMaxWidth().clickable {
                                        map.controller.animateTo(item.point)
                                        map.controller.setZoom(18.0)
                                        query = item.title
                                        results = emptyList()
                                        message = "Place selected. Move the map to fine-tune the pin."
                                    }.padding(14.dp)) {
                                        Text(item.title, fontWeight = FontWeight.Bold, color = Color(0xFF17253B))
                                        if (item.subtitle.isNotBlank()) Text(item.subtitle, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                    Surface(
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                        shape = CircleShape, shadowElevation = 5.dp, color = Color.White
                    ) {
                        TextButton(onClick = {
                            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (fine || coarse) moveToCurrentLocation()
                            else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        }) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFFC2185B))
                            Spacer(Modifier.width(8.dp))
                            Text(if (locating) "Locating..." else "Current location", color = Color(0xFF17253B), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Surface(color = Color.White, shadowElevation = 8.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("MOVE MAP TO SET PIN", color = Color.Gray, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(message, color = Color(0xFF66758A), style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = {
                                val centre = map.mapCenter as GeoPoint
                                reverseGeocode(centre, onConfirm)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Confirm this location", modifier = Modifier.padding(vertical = 8.dp), fontWeight = FontWeight.Bold)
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
