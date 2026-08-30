package com.example.varimitra

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class RouteDestination(
    val titleRes: Int,
    val descRes: Int,
    val distance: String,
    val icon: String,
    val latitude: Double,
    val longitude: Double
)

@Composable
fun RoutesScreen(
    onRouteSelected: (RouteDestination) -> Unit
) {
    val routes = listOf(
        RouteDestination(
            titleRes = R.string.to_temple,
            descRes = R.string.temple_desc,
            distance = "1.2 km",
            icon = "🛕",
            latitude = 17.6770,
            longitude = 75.9080
        ),
        RouteDestination(
            titleRes = R.string.to_rest_area,
            descRes = R.string.rest_area_desc,
            distance = "800 m",
            icon = "🏡",
            latitude = 17.6800,
            longitude = 75.9110
        ),
        RouteDestination(
            titleRes = R.string.to_medical_help,
            descRes = R.string.medical_desc,
            distance = "1.5 km",
            icon = "🏥",
            latitude = 17.6810,
            longitude = 75.9040
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {

        Text(
            text = stringResource(R.string.routes_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF0F172A)
        )

        Text(
            text = stringResource(R.string.routes_title_sub),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0056C6)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(routes) { route ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRouteSelected(route) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE2EFFC)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = route.icon, fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(route.titleRes),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = stringResource(route.descRes),
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "📍 ${route.distance}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0056C6)
                            )
                        }

                        Text(
                            text = "›",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0056C6)
                        )
                    }
                }
            }
        }
    }
}
