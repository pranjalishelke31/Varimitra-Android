package com.example.varimitra

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LanguageSelectionScreen(
    onLanguageSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        // Top Section: Icon & Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Speech Bubble Icon with A & अ
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2EFFC)),
                contentAlignment = Alignment.Center
            ) {
                LanguageBubbleIcon(modifier = Modifier.size(54.dp), color = Color(0xFF0056C6))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.choose_language),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.choose_language_mr),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF475569)
            )
        }

        // Middle Section: Large Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ENGLISH BUTTON
            Button(
                onClick = { onLanguageSelected("en") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0056C6)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.language_english),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.language_english_sub),
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // MARATHI BUTTON
            Button(
                onClick = { onLanguageSelected("mr") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.language_marathi),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.language_marathi_sub),
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Bottom Temple Illustration Graphic
        TempleIllustration(modifier = Modifier.fillMaxWidth().height(140.dp))
    }
}

@Composable
fun LanguageBubbleIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF0056C6)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 3.dp.toPx()

        val bubblePath = Path().apply {
            moveTo(w * 0.15f, h * 0.2f)
            lineTo(w * 0.85f, h * 0.2f)
            cubicTo(w * 0.95f, h * 0.2f, w * 0.95f, h * 0.7f, w * 0.85f, h * 0.7f)
            lineTo(w * 0.45f, h * 0.7f)
            lineTo(w * 0.25f, h * 0.9f)
            lineTo(w * 0.3f, h * 0.7f)
            lineTo(w * 0.15f, h * 0.7f)
            cubicTo(w * 0.05f, h * 0.7f, w * 0.05f, h * 0.2f, w * 0.15f, h * 0.2f)
            close()
        }

        drawPath(
            path = bubblePath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun TempleIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val templeColor = Color(0xFFEA580C)
        val skyColor = Color(0xFFFFF7ED)

        // Ground hill
        drawCircle(
            color = skyColor,
            radius = w * 0.8f,
            center = Offset(w * 0.5f, h * 1.3f)
        )

        // Temple Spires
        val spirePath = Path().apply {
            // Left small spire
            moveTo(w * 0.15f, h * 0.85f)
            lineTo(w * 0.22f, h * 0.45f)
            lineTo(w * 0.29f, h * 0.85f)

            // Center large spire
            moveTo(w * 0.38f, h * 0.85f)
            lineTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.62f, h * 0.85f)

            // Right small spire
            moveTo(w * 0.71f, h * 0.85f)
            lineTo(w * 0.78f, h * 0.45f)
            lineTo(w * 0.85f, h * 0.85f)
        }

        drawPath(
            path = spirePath,
            color = templeColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
