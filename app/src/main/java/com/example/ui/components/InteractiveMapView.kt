package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Real Geodesic Math Helper for real coordinate calculations.
 */
object GeoUtils {
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Calculates the true Haversine distance in kilometers between two GPS coordinates.
     */
    fun calculateHaversineDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    /**
     * Calculates Estimated Time of Arrival (ETA) in minutes.
     * Assumes an average urban delivery speed of 28 km/h + 2 min buffer for stops/traffic.
     */
    fun calculateEtaMinutes(distanceKm: Double, averageSpeedKmh: Double = 28.0): Int {
        if (distanceKm <= 0.05) return 1
        val timeHours = distanceKm / averageSpeedKmh
        val minutes = (timeHours * 60.0).toInt() + 2
        return minutes.coerceAtLeast(1)
    }
}

/**
 * Production-ready Interactive Real Map Composable for Delivery Platform.
 * Powered by MapLibre Native SDK + OpenStreetMap compatible map tiles.
 * Supports pan, pinch-zoom, real coordinate projection, live GPS driver marker,
 * route polyline, and real-time distance/ETA telemetry calculations via Firebase Firestore.
 */
@Composable
fun InteractiveMapView(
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
    // MapLibre OpenStreetMap Native Real Map Engine
    MapLibreMapView(
        modifier = modifier,
        pickupLat = pickupLat,
        pickupLng = pickupLng,
        pickupTitle = pickupTitle,
        deliveryLat = deliveryLat,
        deliveryLng = deliveryLng,
        deliveryTitle = deliveryTitle,
        driverLat = driverLat,
        driverLng = driverLng,
        driverName = driverName,
        isDriverLive = isDriverLive,
        heightDp = heightDp,
        isPickerMode = isPickerMode,
        onLocationPicked = onLocationPicked
    )
}
