package com.example.varimitra.ui.theme

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.varimitra.FacilityType
import com.example.varimitra.data.Facility
import com.example.varimitra.data.FacilityRepository
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

// ============================================================
// CARTO DB VOYAGER TILE SOURCE (Compliant, high performance, no 403)
// ============================================================
val CARTO_VOYAGER_TILES = XYTileSource(
    "CartoDBVoyager",
    0, 19, 256, ".png",
    arrayOf(
        "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://c.basemaps.cartocdn.com/rastertiles/voyager/"
    )
)

// Legacy MapFacility data class for compatibility
data class MapFacility(
    val name: String,
    val type: FacilityType,
    val latitude: Double,
    val longitude: Double,
    val distance: String
)

// ============================================================
// ROUTE MAP VIEW (Reusable composable for maps & routes)
// ============================================================

@Composable
fun RouteMapView(
    modifier: Modifier = Modifier,
    facilities: List<Facility>,
    selectedFacility: Facility? = null,
    onFacilitySelected: ((Facility) -> Unit)? = null,
    showRouteLine: Boolean = false,
    routeWaypoints: List<GeoPoint>? = null
) {
    val context = LocalContext.current

    remember(context) {
        Configuration.getInstance().load(
            context,
            context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        )
        // Configure compliant User-Agent format
        Configuration.getInstance().userAgentValue =
            "com.example.varimitra/1.0 (Android; Mobile; VariMitra Senior Aid App)"
        Configuration.getInstance().userAgentHttpHeader = "User-Agent"
        true
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    // Use CartoDB Voyager tiles (Compliant, no 403 errors, high contrast)
                    setTileSource(CARTO_VOYAGER_TILES)
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    controller.setZoom(15.5)
                    controller.setCenter(GeoPoint(17.6770, 75.9080))
                }
            },
            update = { mapView ->
                mapView.overlays.clear()

                // User Location Marker
                val userLocation = GeoPoint(17.6770, 75.9080)
                val userMarker = Marker(mapView).apply {
                    position = userLocation
                    title = "📍 Your Location (आपले स्थान)"
                    snippet = "Pandharpur Wari Route"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                }
                mapView.overlays.add(userMarker)

                // Facility Markers
                for (facility in facilities) {
                    val point = GeoPoint(facility.latitude, facility.longitude)
                    val isSelected = selectedFacility?.id == facility.id

                    val marker = Marker(mapView).apply {
                        position = point
                        title = "${facilityIcon(facility.category)} ${facility.name}"
                        snippet = "${facility.distance} • ${facility.availability}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            onFacilitySelected?.invoke(facility)
                            true
                        }
                    }
                    mapView.overlays.add(marker)

                    if (isSelected) {
                        marker.showInfoWindow()
                    }
                }

                // Polyline Route Path Line
                if (showRouteLine || selectedFacility != null) {
                    val polyline = Polyline().apply {
                        outlinePaint.color = android.graphics.Color.parseColor("#0056C6")
                        outlinePaint.strokeWidth = 12f

                        if (!routeWaypoints.isNullOrEmpty()) {
                            for (p in routeWaypoints) {
                                addPoint(p)
                            }
                        } else if (selectedFacility != null) {
                            addPoint(userLocation)
                            addPoint(GeoPoint(selectedFacility.latitude, selectedFacility.longitude))
                        }
                    }
                    mapView.overlays.add(polyline)
                }

                // Center Map
                if (selectedFacility != null) {
                    mapView.controller.animateTo(GeoPoint(selectedFacility.latitude, selectedFacility.longitude))
                }

                mapView.invalidate()
            }
        )
    }
}

// ============================================================
// FULL ROUTE MAP SCREEN
// ============================================================

@Composable
fun MapScreen(
    onBack: () -> Unit
) {
    val allFacilities = remember {
        FacilityRepository.getFacilitiesForCategory(FacilityType.WATER) +
                FacilityRepository.getFacilitiesForCategory(FacilityType.MEDICINE) +
                FacilityRepository.getFacilitiesForCategory(FacilityType.FOOD) +
                FacilityRepository.getFacilitiesForCategory(FacilityType.WOMEN_SAFETY)
    }

    var selectedType by remember { mutableStateOf<FacilityType?>(null) }
    var selectedFacility by remember { mutableStateOf<Facility?>(null) }

    val filteredFacilities = if (selectedType == null) {
        allFacilities
    } else {
        allFacilities.filter { it.category == selectedType }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {

        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBack) {
                Text(text = "← Back")
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "🗺️ Wari Route Map",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        }

        // FILTER CHIPS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedType == FacilityType.WATER,
                onClick = { selectedType = if (selectedType == FacilityType.WATER) null else FacilityType.WATER },
                label = { Text("💧 Water") }
            )

            FilterChip(
                selected = selectedType == FacilityType.MEDICINE,
                onClick = { selectedType = if (selectedType == FacilityType.MEDICINE) null else FacilityType.MEDICINE },
                label = { Text("💊 Medicine") }
            )

            FilterChip(
                selected = selectedType == FacilityType.FOOD,
                onClick = { selectedType = if (selectedType == FacilityType.FOOD) null else FacilityType.FOOD },
                label = { Text("🍛 Food") }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // REUSABLE ROUTE MAP VIEW
        RouteMapView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            facilities = filteredFacilities,
            selectedFacility = selectedFacility,
            onFacilitySelected = { f -> selectedFacility = f },
            showRouteLine = true
        )

        // RESULT COUNT
        Text(
            text = "${filteredFacilities.size} facilities shown on map",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}

// FACILITY ICON
private fun facilityIcon(type: FacilityType): String {
    return when (type) {
        FacilityType.WOMEN_SAFETY -> "🛡️"
        FacilityType.WATER -> "💧"
        FacilityType.FOOD -> "🍛"
        FacilityType.MEDICINE -> "💊"
        FacilityType.EMERGENCY_SOS -> "🚨"
        FacilityType.STAY_NEARBY -> "🏠"
        FacilityType.TOILET -> "🚻"
    }
}
