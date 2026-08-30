package com.example.varimitra

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.varimitra.data.Facility
import com.example.varimitra.data.FacilityRepository
import com.example.varimitra.data.RouteResult
import com.example.varimitra.data.RoutingRepository
import com.example.varimitra.ui.theme.RouteMapView
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint

enum class FacilityType {
    WOMEN_SAFETY,
    WATER,
    FOOD,
    MEDICINE,
    EMERGENCY_SOS,
    STAY_NEARBY,
    TOILET
}

@Composable
fun NearbyFacilitiesScreen(
    type: FacilityType,
    onBack: () -> Unit
) {
    var selectedFacility by remember { mutableStateOf<Facility?>(null) }
    var isDetailView by remember { mutableStateOf(false) }

    val facilities = remember(type) {
        FacilityRepository.getFacilitiesForCategory(type)
    }

    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    BackHandler {
        if (isDetailView) {
            isDetailView = false
        } else {
            onBack()
        }
    }

    val title = when (type) {
        FacilityType.WOMEN_SAFETY -> "Women Safety"
        FacilityType.WATER -> "Water Availability"
        FacilityType.FOOD -> "Food Points"
        FacilityType.MEDICINE -> "Medicine & First Aid"
        FacilityType.EMERGENCY_SOS -> "Emergency SOS"
        FacilityType.STAY_NEARBY -> "Stay Near By"
        FacilityType.TOILET -> "Nearby Toilets"
    }

    val titleMr = when (type) {
        FacilityType.WOMEN_SAFETY -> "(महिला सुरक्षा)"
        FacilityType.WATER -> "(पाणी उपलब्धता)"
        FacilityType.FOOD -> "(अन्न मदत)"
        FacilityType.MEDICINE -> "(औषध मदत)"
        FacilityType.EMERGENCY_SOS -> "(आपत्कालीन मदत)"
        FacilityType.STAY_NEARBY -> "(मुक्कामाची ठिकाणे)"
        FacilityType.TOILET -> "(शौचालय)"
    }

    if (isDetailView && selectedFacility != null) {
        FacilityDetailScreen(
            facility = selectedFacility!!,
            onBack = { isDetailView = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
        ) {
            // 1. TOP HEADER (Fixed height 56dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.White)
                    .border(width = 1.dp, color = Color(0xFFE2E8F0))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Text(text = "←", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = titleMr,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0056C6)
                    )
                }
            }

            // 2. BOUNDED MAP CONTAINER (35% screen height ~ 230dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .border(width = 1.dp, color = Color(0xFFCBD5E1))
            ) {
                RouteMapView(
                    modifier = Modifier.fillMaxSize(),
                    facilities = facilities,
                    selectedFacility = selectedFacility,
                    onFacilitySelected = { clickedFacility ->
                        selectedFacility = clickedFacility
                        // Scroll to corresponding card in list
                        val index = facilities.indexOfFirst { it.id == clickedFacility.id }
                        if (index >= 0) {
                            coroutineScope.launch {
                                lazyListState.animateScrollToItem(index)
                            }
                        }
                    },
                    showRouteLine = false
                )
            }

            // 3. FACILITY LIST HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nearby " + title + " Points",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )

                Text(
                    text = "${facilities.size} found",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0056C6)
                )
            }

            // 4. SCROLLABLE FACILITY LIST (Weight 1f fills remaining space without overlap)
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(facilities) { index, facility ->
                    val isSelected = selectedFacility?.id == facility.id

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedFacility = facility
                            }
                            .border(
                                width = if (isSelected) 2.5.dp else 0.dp,
                                color = if (isSelected) Color(0xFF0056C6) else Color.Transparent,
                                shape = RoundedCornerShape(18.dp)
                            ),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFEFF6FF) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${facility.name}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF0F172A)
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = "${facility.distance} • ${facility.address}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF475569)
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = facility.availability,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF059669)
                                )
                            }

                            // ARROW BUTTON -> MAP DETAILS
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0056C6))
                                    .clickable {
                                        selectedFacility = facility
                                        isDetailView = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "➢", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun FacilityDetailScreen(
    facility: Facility,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var routeResult by remember { mutableStateOf<RouteResult?>(null) }
    var isRouting by remember { mutableStateOf(false) }

    val userLocation = remember { GeoPoint(17.6770, 75.9080) }
    val facilityLocation = remember(facility) { GeoPoint(facility.latitude, facility.longitude) }

    LaunchedEffect(facility) {
        routeResult = RoutingRepository.calculateRoute(userLocation, facilityLocation, facility.name)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // TOP HEADER BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .border(width = 1.dp, color = Color(0xFFE2E8F0))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text(text = "←", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = facility.name,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A)
            )
        }

        // BOUNDED ROUTE MAP
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .border(width = 1.dp, color = Color(0xFFCBD5E1))
        ) {
            RouteMapView(
                modifier = Modifier.fillMaxSize(),
                facilities = listOf(facility),
                selectedFacility = facility,
                showRouteLine = true,
                routeWaypoints = routeResult?.waypoints
            )
        }

        // DETAILS CARD & GET DIRECTIONS
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = facility.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE0F2FE), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "📍 ${routeResult?.distanceText ?: facility.distance} away",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0056C6)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFD1FAE5), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = routeResult?.estimatedTimeText ?: facility.availability,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF059669)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Address: ${facility.address}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569)
                    )

                    if (isRouting && routeResult != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Turn-by-Turn Directions:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0056C6)
                        )
                        routeResult?.steps?.forEachIndexed { i, step ->
                            Text(
                                text = "${i + 1}. $step",
                                fontSize = 12.sp,
                                color = Color(0xFF334155),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            // ACTION BUTTONS
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        isRouting = true
                        Toast.makeText(context, "Navigating to ${facility.name} (${routeResult?.estimatedTimeText ?: "3 mins"})", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0056C6))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isRouting) "Navigating Route..." else stringResource(R.string.start_navigation),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.start_route_map),
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${facility.phone}"))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Calling ${facility.phone}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFCBD5E1))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📞", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.call_for_help),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }
        }
    }
}
