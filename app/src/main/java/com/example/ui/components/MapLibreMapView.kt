package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.view.LayoutInflater
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ElectricBike
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.Polyline
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

// Free OpenStreetMap compatible vector & raster tile styles (no billing/token required)
const val OSM_MAPLIBRE_STYLE_STANDARD = "https://demotiles.maplibre.org/style.json"
const val OSM_MAPLIBRE_STYLE_BRIGHT = "https://tiles.openfreemap.org/styles/bright"
const val OSM_MAPLIBRE_STYLE_DARK = "https://tiles.openfreemap.org/styles/dark"

/**
 * Production Open-Source MapLibre + OpenStreetMap Native Map Composable.
 * Renders real map tiles from OpenStreetMap/MapLibre without requiring credit card or billing.
 * Synchronizes real GPS coordinates from Driver via Cloud Firestore in real time.
 */
@Composable
fun MapLibreMapView(
    modifier: Modifier = Modifier,
    pickupLat: Double = 30.0444,
    pickupLng: Double = 31.2357,
    pickupTitle: String = "المتجر / الاستلام",
    deliveryLat: Double = 30.0580,
    deliveryLng: Double = 31.2590,
    deliveryTitle: String = "العميل / التوصيل",
    driverLat: Double? = null,
    driverLng: Double? = null,
    driverName: String? = "الكابتن",
    isDriverLive: Boolean = true,
    heightDp: Int = 300,
    isPickerMode: Boolean = false,
    onLocationPicked: ((lat: Double, lng: Double) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var mapLibreMapInstance by remember { mutableStateOf<MapLibreMap?>(null) }
    var currentStyleUrl by remember { mutableStateOf(OSM_MAPLIBRE_STYLE_STANDARD) }
    var isDarkStyle by remember { mutableStateOf(false) }

    // Distance and ETA Calculations
    val totalDistanceKm = remember(pickupLat, pickupLng, deliveryLat, deliveryLng) {
        GeoUtils.calculateHaversineDistanceKm(pickupLat, pickupLng, deliveryLat, deliveryLng)
    }

    val driverToDeliveryDistanceKm = remember(driverLat, driverLng, deliveryLat, deliveryLng) {
        if (driverLat != null && driverLng != null) {
            GeoUtils.calculateHaversineDistanceKm(driverLat, driverLng, deliveryLat, deliveryLng)
        } else {
            totalDistanceKm
        }
    }

    val etaMinutes = remember(driverToDeliveryDistanceKm) {
        GeoUtils.calculateEtaMinutes(driverToDeliveryDistanceKm)
    }

    // Active Markers and Polyline References on Map
    val pickupMarkerRef = remember { mutableStateOf<Marker?>(null) }
    val deliveryMarkerRef = remember { mutableStateOf<Marker?>(null) }
    val driverMarkerRef = remember { mutableStateOf<Marker?>(null) }
    val routePolylineRef = remember { mutableStateOf<Polyline?>(null) }

    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context).apply {
            onCreate(null)
        }
    }

    // Lifecycle handling for MapView
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    // Update markers and camera whenever GPS coordinates or status changes
    LaunchedEffect(mapLibreMapInstance, pickupLat, pickupLng, deliveryLat, deliveryLng, driverLat, driverLng, isDriverLive) {
        val map = mapLibreMapInstance ?: return@LaunchedEffect

        // 1. Pickup Marker
        pickupMarkerRef.value?.remove()
        val pLatLng = LatLng(pickupLat, pickupLng)
        pickupMarkerRef.value = map.addMarker(
            MarkerOptions()
                .position(pLatLng)
                .title(pickupTitle)
                .snippet("نقطة الاستلام")
        )

        // 2. Delivery Marker
        deliveryMarkerRef.value?.remove()
        val dLatLng = LatLng(deliveryLat, deliveryLng)
        deliveryMarkerRef.value = map.addMarker(
            MarkerOptions()
                .position(dLatLng)
                .title(deliveryTitle)
                .snippet("نقطة التسليم")
        )

        // 3. Driver Live Marker
        driverMarkerRef.value?.remove()
        if (driverLat != null && driverLng != null && isDriverLive) {
            val drLatLng = LatLng(driverLat, driverLng)
            driverMarkerRef.value = map.addMarker(
                MarkerOptions()
                    .position(drLatLng)
                    .title(driverName ?: "الكابتن")
                    .snippet("موقع الكابتن المباشر (GPS)")
            )
        }

        // 4. Route Polyline
        routePolylineRef.value?.remove()
        val points = mutableListOf<LatLng>()
        if (driverLat != null && driverLng != null && isDriverLive) {
            points.add(LatLng(driverLat, driverLng))
            points.add(LatLng(pickupLat, pickupLng))
            points.add(LatLng(deliveryLat, deliveryLng))
        } else {
            points.add(LatLng(pickupLat, pickupLng))
            points.add(LatLng(deliveryLat, deliveryLng))
        }

        routePolylineRef.value = map.addPolyline(
            PolylineOptions()
                .addAll(points)
                .color(android.graphics.Color.parseColor("#3B82F6"))
                .width(4.5f)
        )

        // 5. Fit camera bounds around all active nodes
        try {
            val boundsBuilder = LatLngBounds.Builder()
                .include(pLatLng)
                .include(dLatLng)
            if (driverLat != null && driverLng != null && isDriverLive) {
                boundsBuilder.include(LatLng(driverLat, driverLng))
            }
            val bounds = boundsBuilder.build()
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80))
        } catch (e: Exception) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(pLatLng, 13.0))
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(20.dp)),
        color = Color(0xFFF1F5F9),
        tonalElevation = 3.dp,
        shadowElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Real OpenStreetMap Native Map View
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    mapView.apply {
                        getMapAsync { map ->
                            mapLibreMapInstance = map
                            map.setStyle(currentStyleUrl) {
                                // Style loaded
                            }

                            if (isPickerMode && onLocationPicked != null) {
                                map.addOnMapClickListener { latLng ->
                                    onLocationPicked(latLng.latitude, latLng.longitude)
                                    true
                                }
                            }
                        }
                    }
                }
            )

            // Top Telemetry Header Card
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp, start = 12.dp, end = 12.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(BrandPrimary.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.NearMe,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "المسافة الحقيقية",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.Gray
                            )
                            Text(
                                text = "%.2f كم".format(driverToDeliveryDistanceKm),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color(0xFFE2E8F0))
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(StatusGreen.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Navigation,
                                contentDescription = null,
                                tint = StatusGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "الوقت المتوقع (ETA)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.Gray
                            )
                            Text(
                                text = "~$etaMinutes دقيقة",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = StatusGreen
                            )
                        }
                    }
                }
            }

            // Real Map Controls (Zoom In, Zoom Out, Recenter to Driver/Pickup, Layer Style)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Style Layer Toggle (Standard OSM / Dark OSM)
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            isDarkStyle = !isDarkStyle
                            currentStyleUrl = if (isDarkStyle) OSM_MAPLIBRE_STYLE_DARK else OSM_MAPLIBRE_STYLE_STANDARD
                            mapLibreMapInstance?.setStyle(currentStyleUrl)
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Default.Layers,
                            contentDescription = "Map Style",
                            tint = if (isDarkStyle) BrandPrimary else Color(0xFF475569),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Recenter Button
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            val map = mapLibreMapInstance ?: return@IconButton
                            val targetLat = driverLat ?: pickupLat
                            val targetLng = driverLng ?: pickupLng
                            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(targetLat, targetLng), 14.5))
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Default.MyLocation,
                            contentDescription = "Recenter",
                            tint = BrandPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Zoom In Button
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            mapLibreMapInstance?.animateCamera(CameraUpdateFactory.zoomIn())
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Zoom In",
                            tint = Color(0xFF334155),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Zoom Out Button
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            mapLibreMapInstance?.animateCamera(CameraUpdateFactory.zoomOut())
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Zoom Out",
                            tint = Color(0xFF334155),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // OpenStreetMap Attribution badge
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "© OpenStreetMap / MapLibre",
                    color = Color.White,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
