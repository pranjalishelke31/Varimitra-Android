package com.example.varimitra

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun InfoScreen() {
    val context = LocalContext.current

    var expandedDos by remember { mutableStateOf(false) }
    var expandedPlaces by remember { mutableStateOf(false) }
    var expandedHealth by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {

        Text(
            text = stringResource(R.string.info_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF0F172A)
        )

        Text(
            text = stringResource(R.string.info_title_sub),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0056C6)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Emergency Numbers Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.emergency_numbers),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFDC2626)
                )

                Text(
                    text = stringResource(R.string.emergency_numbers_sub),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF991B1B)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EmergencyCallChip(
                        title = stringResource(R.string.police),
                        number = "112",
                        icon = "📞",
                        modifier = Modifier.weight(1f)
                    ) {
                        dialNumber(context, "112")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    EmergencyCallChip(
                        title = stringResource(R.string.ambulance),
                        number = "108",
                        icon = "🚑",
                        modifier = Modifier.weight(1f)
                    ) {
                        dialNumber(context, "108")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    EmergencyCallChip(
                        title = stringResource(R.string.helpline),
                        number = "14567",
                        icon = "🆘",
                        modifier = Modifier.weight(1f)
                    ) {
                        dialNumber(context, "14567")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Do's and Don'ts Card
        InfoExpandableCard(
            icon = "📋",
            title = stringResource(R.string.dos_and_donts),
            subtitle = stringResource(R.string.dos_and_donts_sub),
            isExpanded = expandedDos,
            onToggle = { expandedDos = !expandedDos },
            content = "• Carry clean drinking water & essential medicines.\n• Keep emergency contact card in pocket.\n• Do not walk alone at night during the Wari.\n• Report lost items or missing elders immediately at nearest booth."
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Important Places Card
        InfoExpandableCard(
            icon = "🏛️",
            title = stringResource(R.string.important_places),
            subtitle = stringResource(R.string.important_places_sub),
            isExpanded = expandedPlaces,
            onToggle = { expandedPlaces = !expandedPlaces },
            content = "1. Pandharpur Vitthal Temple (1.2 km)\n2. Chandrabhaga River Ghat (800 m)\n3. Government Medical Hospital (1.5 km)\n4. Central Volunteer Pavilion (400 m)"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Health Tips Card
        InfoExpandableCard(
            icon = "💖",
            title = stringResource(R.string.health_tips),
            subtitle = stringResource(R.string.health_tips_sub),
            isExpanded = expandedHealth,
            onToggle = { expandedHealth = !expandedHealth },
            content = "• Stay hydrated by drinking water at regular intervals.\n• Use comfortable footwear and take 10 minute rest breaks every hour.\n• Check blood pressure and sugar levels at free medical camps."
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun EmergencyCallChip(
    title: String,
    number: String,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = number, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }
    }
}

@Composable
fun InfoExpandableCard(
    icon: String,
    title: String,
    subtitle: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                    Text(text = subtitle, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                }

                Text(text = if (isExpanded) "∧" else "›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = content, fontSize = 14.sp, color = Color(0xFF334155), lineHeight = 20.sp)
                }
            }
        }
    }
}

private fun dialNumber(context: android.content.Context, phoneNumber: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Calling $phoneNumber", Toast.LENGTH_SHORT).show()
    }
}
