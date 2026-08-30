package com.example.varimitra.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ============================================================
// MICROPHONE ICON
// ============================================================
@Composable
fun MicrophoneIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.5.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Mic capsule head
        val capsuleW = w * 0.36f
        val capsuleH = h * 0.44f
        val capsuleLeft = (w - capsuleW) / 2f
        val capsuleTop = h * 0.12f

        drawRoundRect(
            color = color,
            topLeft = Offset(capsuleLeft, capsuleTop),
            size = Size(capsuleW, capsuleH),
            cornerRadius = CornerRadius(capsuleW / 2f, capsuleW / 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // Mic horizontal grid lines inside capsule head
        drawLine(
            color = color,
            start = Offset(capsuleLeft + stroke, capsuleTop + capsuleH * 0.35f),
            end = Offset(capsuleLeft + capsuleW - stroke, capsuleTop + capsuleH * 0.35f),
            strokeWidth = stroke * 0.75f
        )
        drawLine(
            color = color,
            start = Offset(capsuleLeft + stroke, capsuleTop + capsuleH * 0.65f),
            end = Offset(capsuleLeft + capsuleW - stroke, capsuleTop + capsuleH * 0.65f),
            strokeWidth = stroke * 0.75f
        )

        // U-shaped stand curve around mic
        val arcW = w * 0.58f
        val arcH = h * 0.38f
        val arcLeft = (w - arcW) / 2f
        val arcTop = capsuleTop + capsuleH * 0.28f

        val path = Path().apply {
            moveTo(arcLeft, arcTop)
            cubicTo(
                arcLeft, arcTop + arcH * 1.15f,
                arcLeft + arcW, arcTop + arcH * 1.15f,
                arcLeft + arcW, arcTop
            )
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // Vertical stem line
        val stemTop = arcTop + arcH * 0.82f
        val stemBottom = h * 0.85f
        drawLine(
            color = color,
            start = Offset(w / 2f, stemTop),
            end = Offset(w / 2f, stemBottom),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        // Base horizontal line
        val baseW = w * 0.42f
        drawLine(
            color = color,
            start = Offset((w - baseW) / 2f, stemBottom),
            end = Offset((w + baseW) / 2f, stemBottom),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}


// ============================================================
// 1. WOMEN SAFETY ICON (Shield + Female Symbol)
// ============================================================
@Composable
fun WomenSafetyIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Shield outer path
        val shieldPath = Path().apply {
            moveTo(w * 0.16f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.48f)
            cubicTo(
                w * 0.84f, h * 0.78f,
                w * 0.5f, h * 0.92f,
                w * 0.5f, h * 0.96f
            )
            cubicTo(
                w * 0.5f, h * 0.92f,
                w * 0.16f, h * 0.78f,
                w * 0.16f, h * 0.48f
            )
            close()
        }
        drawPath(
            path = shieldPath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Female head circle inside shield
        val headRadius = w * 0.12f
        val headCenter = Offset(w * 0.5f, h * 0.38f)
        drawCircle(
            color = color,
            radius = headRadius,
            center = headCenter,
            style = Stroke(width = stroke)
        )

        // Female cross body line
        val bodyTop = headCenter.y + headRadius
        val bodyBottom = h * 0.76f
        drawLine(
            color = color,
            start = Offset(w * 0.5f, bodyTop),
            end = Offset(w * 0.5f, bodyBottom),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        // Cross horizontal arms
        val armW = w * 0.14f
        val armY = bodyTop + (bodyBottom - bodyTop) * 0.52f
        drawLine(
            color = color,
            start = Offset(w * 0.5f - armW, armY),
            end = Offset(w * 0.5f + armW, armY),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}


// ============================================================
// 2. WATER AVAILABILITY ICON (Water Bottle)
// ============================================================
@Composable
fun WaterBottleIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Bottle Cap
        val capW = w * 0.34f
        val capH = h * 0.1f
        drawRoundRect(
            color = color,
            topLeft = Offset((w - capW) / 2f, h * 0.08f),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke)
        )

        // Bottle Outline
        val bottleW = w * 0.48f
        val bottleLeft = (w - bottleW) / 2f
        val bottleTop = h * 0.28f
        val bottleH = h * 0.62f

        val bottlePath = Path().apply {
            moveTo((w - capW) / 2f + 2.dp.toPx(), h * 0.18f)
            lineTo((w - capW) / 2f + 2.dp.toPx(), bottleTop)
            lineTo(bottleLeft, bottleTop + h * 0.06f)
            lineTo(bottleLeft, bottleTop + bottleH)
            lineTo(bottleLeft + bottleW, bottleTop + bottleH)
            lineTo(bottleLeft + bottleW, bottleTop + h * 0.06f)
            lineTo((w + capW) / 2f - 2.dp.toPx(), bottleTop)
            lineTo((w + capW) / 2f - 2.dp.toPx(), h * 0.18f)
        }
        drawPath(
            path = bottlePath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Side measurement markers
        val lineX1 = bottleLeft + stroke * 1.5f
        val lineX2 = bottleLeft + bottleW * 0.28f
        val lineY1 = bottleTop + bottleH * 0.32f
        val lineY2 = bottleTop + bottleH * 0.52f
        val lineY3 = bottleTop + bottleH * 0.72f

        drawLine(color = color, start = Offset(lineX1, lineY1), end = Offset(lineX2, lineY1), strokeWidth = stroke * 0.8f)
        drawLine(color = color, start = Offset(lineX1, lineY2), end = Offset(lineX2, lineY2), strokeWidth = stroke * 0.8f)
        drawLine(color = color, start = Offset(lineX1, lineY3), end = Offset(lineX2, lineY3), strokeWidth = stroke * 0.8f)
    }
}


// ============================================================
// 3. FOOD ICON (Plate, Fork & Spoon Cutlery)
// ============================================================
@Composable
fun FoodCutleryIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Center Plate
        val centerRadius = w * 0.24f
        val center = Offset(w * 0.5f, h * 0.5f)
        drawCircle(
            color = color,
            radius = centerRadius,
            center = center,
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = centerRadius * 0.65f,
            center = center,
            style = Stroke(width = stroke * 0.75f)
        )

        // Left Fork
        val forkX = w * 0.18f
        drawLine(
            color = color,
            start = Offset(forkX, h * 0.18f),
            end = Offset(forkX, h * 0.82f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Fork tines
        drawLine(color = color, start = Offset(forkX - w * 0.08f, h * 0.18f), end = Offset(forkX - w * 0.08f, h * 0.38f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(forkX + w * 0.08f, h * 0.18f), end = Offset(forkX + w * 0.08f, h * 0.38f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(forkX - w * 0.08f, h * 0.38f), end = Offset(forkX + w * 0.08f, h * 0.38f), strokeWidth = stroke)

        // Right Spoon
        val spoonX = w * 0.82f
        drawLine(
            color = color,
            start = Offset(spoonX, h * 0.42f),
            end = Offset(spoonX, h * 0.82f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawOval(
            color = color,
            topLeft = Offset(spoonX - w * 0.08f, h * 0.18f),
            size = Size(w * 0.16f, h * 0.26f),
            style = Stroke(width = stroke)
        )
    }
}


// ============================================================
// 5. MEDICINE ICON (Bottle + Cross + Pills)
// ============================================================
@Composable
fun MedicineIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Cap
        val capW = w * 0.38f
        val capH = h * 0.12f
        drawRoundRect(
            color = color,
            topLeft = Offset((w - capW) / 2f, h * 0.08f),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke)
        )

        // Bottle body
        val bottleW = w * 0.52f
        val bottleLeft = (w - bottleW) / 2f
        val bottleTop = h * 0.23f
        val bottleH = h * 0.65f

        drawRoundRect(
            color = color,
            topLeft = Offset(bottleLeft, bottleTop),
            size = Size(bottleW, bottleH),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = Stroke(width = stroke)
        )

        // Cross symbol inside bottle
        val crossCenter = Offset(w * 0.5f, bottleTop + bottleH * 0.48f)
        val crossSize = w * 0.14f

        drawLine(
            color = color,
            start = Offset(crossCenter.x - crossSize, crossCenter.y),
            end = Offset(crossCenter.x + crossSize, crossCenter.y),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(crossCenter.x, crossCenter.y - crossSize),
            end = Offset(crossCenter.x, crossCenter.y + crossSize),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        // Capsule pill overlay
        val pillW = w * 0.28f
        val pillH = h * 0.14f
        drawRoundRect(
            color = color,
            topLeft = Offset(bottleLeft + bottleW - pillW * 0.4f, bottleTop + bottleH - pillH * 0.8f),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
            style = Stroke(width = stroke * 0.9f)
        )
    }
}


// ============================================================
// 6. EMERGENCY SOS ICON (Siren Beacon & Alarm Light Rays)
// ============================================================
@Composable
fun EmergencySosIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Base rectangle of siren
        val baseW = w * 0.62f
        val baseH = h * 0.22f
        val baseLeft = (w - baseW) / 2f
        val baseTop = h * 0.68f

        drawRoundRect(
            color = color,
            topLeft = Offset(baseLeft, baseTop),
            size = Size(baseW, baseH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = stroke)
        )

        drawLine(
            color = color,
            start = Offset(baseLeft + baseW * 0.15f, baseTop + baseH * 0.5f),
            end = Offset(baseLeft + baseW * 0.85f, baseTop + baseH * 0.5f),
            strokeWidth = stroke * 0.8f
        )

        // Siren dome
        val domeW = w * 0.46f
        val domeLeft = (w - domeW) / 2f
        val domeTop = h * 0.35f
        val domeH = baseTop - domeTop

        val domePath = Path().apply {
            moveTo(domeLeft, baseTop)
            lineTo(domeLeft, domeTop + domeH * 0.4f)
            cubicTo(
                domeLeft, domeTop,
                domeLeft + domeW, domeTop,
                domeLeft + domeW, domeTop + domeH * 0.4f
            )
            lineTo(domeLeft + domeW, baseTop)
            close()
        }
        drawPath(
            path = domePath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Alarm light rays
        val rayLength = w * 0.12f
        val rayOffset = w * 0.08f

        // Top ray
        drawLine(color = color, start = Offset(w * 0.5f, domeTop - rayOffset), end = Offset(w * 0.5f, domeTop - rayOffset - rayLength), strokeWidth = stroke, cap = StrokeCap.Round)
        // Top-left ray
        drawLine(color = color, start = Offset(domeLeft - rayOffset * 0.5f, domeTop + domeH * 0.2f), end = Offset(domeLeft - rayOffset * 0.5f - rayLength * 0.7f, domeTop + domeH * 0.2f - rayLength * 0.7f), strokeWidth = stroke, cap = StrokeCap.Round)
        // Top-right ray
        drawLine(color = color, start = Offset(domeLeft + domeW + rayOffset * 0.5f, domeTop + domeH * 0.2f), end = Offset(domeLeft + domeW + rayOffset * 0.5f + rayLength * 0.7f, domeTop + domeH * 0.2f - rayLength * 0.7f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}


// ============================================================
// 7. STAY NEAR BY ICON (House + Location Pin)
// ============================================================
@Composable
fun StayNearbyIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // House
        val houseLeft = w * 0.16f
        val houseRight = w * 0.65f
        val houseTop = h * 0.48f
        val houseBottom = h * 0.88f
        val roofApexX = (houseLeft + houseRight) / 2f
        val roofApexY = h * 0.28f

        val housePath = Path().apply {
            moveTo(houseLeft, houseTop)
            lineTo(roofApexX, roofApexY)
            lineTo(houseRight, houseTop)
            lineTo(houseRight, houseBottom)
            lineTo(houseLeft, houseBottom)
            close()
        }
        drawPath(
            path = housePath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Door
        val doorW = (houseRight - houseLeft) * 0.32f
        val doorH = (houseBottom - houseTop) * 0.52f
        val doorLeft = roofApexX - doorW / 2f

        drawRoundRect(
            color = color,
            topLeft = Offset(doorLeft, houseBottom - doorH),
            size = Size(doorW, doorH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke)
        )

        // Location Pin icon at top right
        val pinCenterX = w * 0.76f
        val pinCenterY = h * 0.28f
        val pinRadius = w * 0.13f

        val pinPath = Path().apply {
            addOval(Rect(pinCenterX - pinRadius, pinCenterY - pinRadius, pinCenterX + pinRadius, pinCenterY + pinRadius))
            moveTo(pinCenterX - pinRadius * 0.8f, pinCenterY + pinRadius * 0.5f)
            lineTo(pinCenterX, pinCenterY + pinRadius * 1.8f)
            lineTo(pinCenterX + pinRadius * 0.8f, pinCenterY + pinRadius * 0.5f)
        }
        drawPath(
            path = pinPath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = color,
            radius = pinRadius * 0.35f,
            center = Offset(pinCenterX, pinCenterY),
            style = Stroke(width = stroke)
        )
    }
}


// ============================================================
// BOTTOM NAV: HOME ICON
// ============================================================
@Composable
fun HomeNavIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        val houseLeft = w * 0.2f
        val houseRight = w * 0.8f
        val houseTop = h * 0.48f
        val houseBottom = h * 0.88f
        val roofApexX = w * 0.5f
        val roofApexY = h * 0.18f

        val path = Path().apply {
            moveTo(houseLeft, houseTop)
            lineTo(roofApexX, roofApexY)
            lineTo(houseRight, houseTop)
            lineTo(houseRight, houseBottom)
            lineTo(houseLeft, houseBottom)
            close()
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}


// ============================================================
// BOTTOM NAV: ROUTES ICON
// ============================================================
@Composable
fun RoutesNavIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Folded map panels
        val mapPath = Path().apply {
            moveTo(w * 0.15f, h * 0.22f)
            lineTo(w * 0.4f, h * 0.12f)
            lineTo(w * 0.65f, h * 0.22f)
            lineTo(w * 0.88f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.78f)
            lineTo(w * 0.65f, h * 0.88f)
            lineTo(w * 0.4f, h * 0.78f)
            lineTo(w * 0.15f, h * 0.88f)
            close()
        }
        drawPath(
            path = mapPath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Vertical fold lines
        drawLine(
            color = color,
            start = Offset(w * 0.4f, h * 0.12f),
            end = Offset(w * 0.4f, h * 0.78f),
            strokeWidth = stroke
        )
        drawLine(
            color = color,
            start = Offset(w * 0.65f, h * 0.22f),
            end = Offset(w * 0.65f, h * 0.88f),
            strokeWidth = stroke
        )
    }
}


// ============================================================
// BOTTOM NAV: INFO ICON
// ============================================================
@Composable
fun InfoNavIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = strokeWidth.toPx()

        // Outer circle
        drawCircle(
            color = color,
            radius = w * 0.42f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = stroke)
        )

        // Info 'i' dot
        drawCircle(
            color = color,
            radius = stroke * 1.2f,
            center = Offset(w * 0.5f, h * 0.32f)
        )

        // Info 'i' vertical line
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.45f),
            end = Offset(w * 0.5f, h * 0.72f),
            strokeWidth = stroke * 1.2f,
            cap = StrokeCap.Round
        )
    }
}
