package com.example.pawhome.ui.components

import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.pawhome.ui.theme.*
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.gestures.OnMapClickListener
import com.mapbox.maps.plugin.gestures.addOnMapClickListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerCard(
    currentLat: Double,
    currentLng: Double,
    currentAddress: String = "",
    onLocationSelected: (Double, Double) -> Unit,
    onGetCurrentLocation: () -> Unit,
    modifier: Modifier = Modifier,
    cameraTrigger: Int = 0
) {
    val context = LocalContext.current
    var selectedLat by remember { mutableStateOf(currentLat) }
    var selectedLng by remember { mutableStateOf(currentLng) }
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchTrigger by remember { mutableStateOf(0) }
    var searchError by remember { mutableStateOf("") }
    val hasSelectedLocation = selectedLat != 0.0 && selectedLng != 0.0

    var isMapExpanded by remember { mutableStateOf(false) }

    // Geocoding
    LaunchedEffect(searchTrigger) {
        if (searchTrigger == 0) return@LaunchedEffect
        searchError = ""
        val query = searchQuery.trim()
        if (query.isBlank()) return@LaunchedEffect
        val results = withContext(Dispatchers.IO) {
            try {
                Geocoder(context).getFromLocationName(query, 5)
            } catch (e: Exception) { null }
        }
        if (!results.isNullOrEmpty()) {
            val loc = results[0]
            selectedLat = loc.latitude
            selectedLng = loc.longitude
            showSearch = false
            searchQuery = ""
            searchError = ""
            mapViewRef.value?.getMapboxMap()?.setCamera(
                CameraOptions.Builder()
                    .center(Point.fromLngLat(selectedLng, selectedLat))
                    .zoom(15.0)
                    .build()
            )
        } else {
            searchError = "Alamat tidak ditemukan. Coba kata kunci lain."
        }
    }

    // Force Camera Trigger
    LaunchedEffect(cameraTrigger) {
        if (cameraTrigger > 0 && currentLat != 0.0 && currentLng != 0.0) {
            selectedLat = currentLat
            selectedLng = currentLng
            mapViewRef.value?.getMapboxMap()?.setCamera(
                CameraOptions.Builder()
                    .center(Point.fromLngLat(selectedLng, selectedLat))
                    .zoom(16.0)
                    .build()
            )
        }
    }

    // Initial load camera movement
    LaunchedEffect(currentLat, currentLng) {
        if (currentLat != 0.0 && currentLng != 0.0 && selectedLat == 0.0 && selectedLng == 0.0) {
            selectedLat = currentLat
            selectedLng = currentLng
            mapViewRef.value?.getMapboxMap()?.setCamera(
                CameraOptions.Builder()
                    .center(Point.fromLngLat(selectedLng, selectedLat))
                    .zoom(16.0)
                    .build()
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(LightPurple, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Lokasi Peta",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                }

                // Mini GPS Button
                IconButton(
                    onClick = onGetCurrentLocation,
                    modifier = Modifier
                        .background(LightPurple, RoundedCornerShape(10.dp))
                        .size(36.dp)
                ) {
                    Icon(
                        Icons.Default.GpsFixed,
                        contentDescription = "Gunakan Titik Anda",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Map Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color(0xFFF3F3F3), RoundedCornerShape(16.dp))
                    .clickable { isMapExpanded = true }
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        MapView(ctx).apply {
                            getMapboxMap().apply {
                                loadStyleUri(Style.MAPBOX_STREETS)
                                val initLat = if (selectedLat != 0.0) selectedLat else -6.2088
                                val initLng = if (selectedLng != 0.0) selectedLng else 106.8456
                                setCamera(
                                    CameraOptions.Builder()
                                        .center(Point.fromLngLat(initLng, initLat))
                                        .zoom(14.0)
                                        .build()
                                )
                            }
                            gestures.doubleTapToZoomInEnabled = false
                            gestures.pinchToZoomEnabled = false
                            gestures.pitchEnabled = false
                            gestures.scrollEnabled = false
                            gestures.rotateEnabled = false
                        }
                    },
                    update = { view ->
                        if (selectedLat != 0.0 && selectedLng != 0.0) {
                            view.getMapboxMap().setCamera(
                                CameraOptions.Builder()
                                    .center(Point.fromLngLat(selectedLng, selectedLat))
                                    .zoom(14.0)
                                    .build()
                            )
                        }
                    }
                )

                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(36.dp)
                        .offset(y = (-12).dp),
                    tint = PrimaryPurple
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.OpenInFull,
                            contentDescription = "Expand",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            "Perbesar Peta",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (currentAddress.isNotEmpty() || hasSelectedLocation) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = LightPurple,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (currentAddress.isNotEmpty()) currentAddress else "Titik lokasi sudah dipilih",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }

    // FULL SCREEN MAP DIALOG
    if (isMapExpanded) {
        Dialog(
            onDismissRequest = { isMapExpanded = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.White
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            MapView(ctx).apply {
                                mapViewRef.value = this
                                getMapboxMap().apply {
                                    loadStyleUri(Style.MAPBOX_STREETS)
                                    val initLat = if (selectedLat != 0.0) selectedLat else -6.2088
                                    val initLng = if (selectedLng != 0.0) selectedLng else 106.8456
                                    setCamera(
                                        CameraOptions.Builder()
                                            .center(Point.fromLngLat(initLng, initLat))
                                            .zoom(16.0)
                                            .build()
                                    )

                                    val clickListener = OnMapClickListener { point ->
                                        selectedLat = point.latitude()
                                        selectedLng = point.longitude()
                                        setCamera(
                                            CameraOptions.Builder()
                                                .center(Point.fromLngLat(selectedLng, selectedLat))
                                                .build()
                                        )
                                        true
                                    }
                                    addOnMapClickListener(clickListener)
                                }
                            }
                        },
                        update = {}
                    )

                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(52.dp)
                            .offset(y = (-22).dp),
                        tint = PrimaryPurple
                    )

                    // Close Button (Floating Top Left)
                    IconButton(
                        onClick = { isMapExpanded = false },
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(16.dp)
                            .size(40.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
                    }

                    // GPS Button (Floating Top Right)
                    IconButton(
                        onClick = onGetCurrentLocation,
                        modifier = Modifier
                            .statusBarsPadding()
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .size(40.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(Icons.Default.GpsFixed, contentDescription = "My Location", tint = PrimaryPurple)
                    }

                    // Search Button (Floating below Close Button)
                    IconButton(
                        onClick = { showSearch = !showSearch; searchError = "" },
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(top = 72.dp, start = 16.dp)
                            .size(40.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Cari Alamat", tint = PrimaryPurple)
                    }

                    // Search Bar Overlay
                    if (showSearch) {
                        Surface(
                            modifier = Modifier
                                .statusBarsPadding()
                                .fillMaxWidth()
                                .padding(horizontal = 72.dp, vertical = 16.dp),
                            color = Color.White.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 8.dp
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Search, null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    TextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it; searchError = "" },
                                        placeholder = { Text("Cari alamat...", fontSize = 13.sp) },
                                        modifier = Modifier.weight(1f),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                        colors = TextFieldDefaults.colors(
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent
                                        ),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(onSearch = { searchTrigger++ })
                                    )
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                if (searchError.isNotEmpty()) {
                                    Text(
                                        text = searchError,
                                        modifier = Modifier.padding(start = 12.dp, bottom = 6.dp),
                                        color = Color.Red,
                                        fontSize = 11.sp,
                                        fontFamily = PoppinsFontFamily
                                    )
                                }
                            }
                        }
                    }

                    // Bottom confirmation layout
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = "Geser peta atau ketuk untuk memindahkan pin lokasi rumah Anda secara akurat.",
                                modifier = Modifier.padding(14.dp),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        }

                        Button(
                            onClick = {
                                val center = mapViewRef.value?.getMapboxMap()?.cameraState?.center
                                val pickedLat = center?.latitude() ?: selectedLat
                                val pickedLng = center?.longitude() ?: selectedLng
                                if (pickedLat != 0.0 && pickedLng != 0.0) {
                                    selectedLat = pickedLat
                                    selectedLng = pickedLng
                                    onLocationSelected(pickedLat, pickedLng)
                                }
                                isMapExpanded = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Gunakan Lokasi Ini",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Sync MapView lifecycle inside Dialog
            val dialogLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(dialogLifecycleOwner) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    when (event) {
                        androidx.lifecycle.Lifecycle.Event.ON_START -> mapViewRef.value?.onStart()
                        androidx.lifecycle.Lifecycle.Event.ON_RESUME -> mapViewRef.value?.onStart()
                        androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> mapViewRef.value?.onStop()
                        androidx.lifecycle.Lifecycle.Event.ON_STOP -> mapViewRef.value?.onStop()
                        else -> {}
                    }
                }
                dialogLifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    dialogLifecycleOwner.lifecycle.removeObserver(observer)
                    mapViewRef.value?.onStop()
                    mapViewRef.value?.onDestroy()
                    mapViewRef.value = null
                }
            }
        }
    }
}
