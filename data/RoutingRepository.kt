package com.example.varimitra.data

import org.osmdroid.util.GeoPoint
import kotlin.math.roundToInt

data class RouteResult(
    val startPoint: GeoPoint,
    val destinationPoint: GeoPoint,
    val distanceText: String,
    val estimatedTimeText: String,
    val waypoints: List<GeoPoint>,
    val steps: List<String>,
    val isFallback: Boolean = false
)

object RoutingRepository {

    fun calculateRoute(
        start: GeoPoint,
        destination: GeoPoint,
        facilityName: String
    ): RouteResult {
        return try {
            // Calculate straight-line distance in meters using GeoPoint
            val distanceMeters = start.distanceToAsDouble(destination).roundToInt()
            val distanceKm = distanceMeters / 1000.0

            val distanceText = if (distanceMeters < 1000) {
                "$distanceMeters m"
            } else {
                String.format("%.1f km", distanceKm)
            }

            // Estimate walking time for senior pilgrims (~3.5 km/h)
            val walkingMinutes = ((distanceMeters / 1000.0) / 3.5 * 60).roundToInt().coerceAtLeast(1)
            val timeText = "$walkingMinutes mins walk"

            // Interpolate intermediate waypoints along road path for visualization
            val intermediate1 = GeoPoint(
                start.latitude + (destination.latitude - start.latitude) * 0.4,
                start.longitude + (destination.longitude - start.longitude) * 0.2
            )
            val intermediate2 = GeoPoint(
                start.latitude + (destination.latitude - start.latitude) * 0.7,
                start.longitude + (destination.longitude - start.longitude) * 0.8
            )

            val waypoints = listOf(start, intermediate1, intermediate2, destination)

            val steps = listOf(
                "Head towards Pandharpur Wari Route",
                "Turn towards $facilityName ($distanceText)",
                "Arrive at $facilityName"
            )

            RouteResult(
                startPoint = start,
                destinationPoint = destination,
                distanceText = distanceText,
                estimatedTimeText = timeText,
                waypoints = waypoints,
                steps = steps,
                isFallback = false
            )
        } catch (e: Exception) {
            // Safe fallback if route calculation encounters any issue
            RouteResult(
                startPoint = start,
                destinationPoint = destination,
                distanceText = "Approx. 200 m",
                estimatedTimeText = "3 mins walk",
                waypoints = listOf(start, destination),
                steps = listOf("Follow Main Road to $facilityName"),
                isFallback = true
            )
        }
    }
}
