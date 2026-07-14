package com.example.pawhome.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.pawhome.BuildConfig
import com.example.pawhome.ui.theme.*
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager

@Composable
fun MapboxLocationCard(
    latitude: Double,
    longitude: Double,
    address: String,
    city: String = "",
    province: String = "",
    distance: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column {
            // Map View
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        MapView(ctx).apply {
                            val mapViewInstance = this
                            getMapboxMap().apply {
                                // Set Mapbox token
                                loadStyleUri(Style.MAPBOX_STREETS)
                                
                                // Set camera position
                                setCamera(
                                    CameraOptions.Builder()
                                        .center(Point.fromLngLat(longitude, latitude))
                                        .zoom(14.0)
                                        .build()
                                )
                                
                                // Add marker
                                val annotationApi = mapViewInstance.annotations
                                annotationApi.createPointAnnotationManager().apply {
                                    val pointAnnotationOptions = PointAnnotationOptions()
                                        .withPoint(Point.fromLngLat(longitude, latitude))
                                    create(pointAnnotationOptions)
                                }
                            }
                        }
                    },
                    update = { view ->
                        view.getMapboxMap().setCamera(
                            CameraOptions.Builder()
                                .center(Point.fromLngLat(longitude, latitude))
                                .zoom(14.0)
                                .build()
                        )
                    }
                )
                
                // Floating Navigation Button
                FloatingActionButton(
                    onClick = {
                        openMapsNavigation(context, latitude, longitude, address)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .size(48.dp),
                    containerColor = PrimaryPurple,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Default.Navigation,
                        contentDescription = "Navigate",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            
            // Location Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .surface(
                                color = LightPurple,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Location",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = address,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                        
                        if (city.isNotEmpty() || province.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = buildString {
                                    if (city.isNotEmpty()) append(city)
                                    if (city.isNotEmpty() && province.isNotEmpty()) append(", ")
                                    if (province.isNotEmpty()) append(province)
                                },
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        
                        if (distance.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = LightPurple,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "📍 $distance away",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 11.sp,
                                    color = PrimaryPurple,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Open Maps Button
                Button(
                    onClick = {
                        openMapsNavigation(context, latitude, longitude, address)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple.copy(alpha = 0.12f),
                        contentColor = PrimaryPurple
                    )
                ) {
                    Icon(
                        Icons.Default.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Open in Maps",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// Helper function untuk buat Box dengan surface
private fun Modifier.surface(color: Color, shape: androidx.compose.ui.graphics.Shape): Modifier {
    return this.then(
        background(color, shape)
    )
}

private fun openMapsNavigation(context: Context, latitude: Double, longitude: Double, address: String) {
    val uri = if (latitude != 0.0 && longitude != 0.0) {
        // Try Google Maps first
        Uri.parse("google.navigation:q=$latitude,$longitude")
    } else {
        Uri.parse("https://maps.google.com/?q=${Uri.encode(address)}")
    }
    
    val intent = Intent(Intent.ACTION_VIEW, uri)
    intent.setPackage("com.google.android.apps.maps")
    
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback to browser
        val fallbackUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        val fallbackIntent = Intent(Intent.ACTION_VIEW, fallbackUri)
        context.startActivity(fallbackIntent)
    }
}
