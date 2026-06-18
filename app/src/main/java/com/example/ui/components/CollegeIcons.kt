package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun NotesIcon(modifier: Modifier = Modifier) {
    // Beautiful green book with yellow spine line and small red ribbon bookmark
    Box(
        modifier = modifier
            .size(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFE0E0E0)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Book front cover (Green)
            drawRoundRect(
                color = Color(0xFF00B0FF), // Soft background for the card
                size = Size(w, h),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // Inner cyan book card background
            drawRoundRect(
                color = Color.White,
                size = Size(w * 0.9f, h * 0.9f),
                topLeft = Offset(w * 0.05f, h * 0.05f),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // Book Cover
            val bookW = w * 0.5f
            val bookH = h * 0.6f
            val bookX = (w - bookW) / 2
            val bookY = (h - bookH) / 2

            // Base Book Green cover
            drawRoundRect(
                color = Color(0xFF10B981), // Emerald green
                topLeft = Offset(bookX, bookY),
                size = Size(bookW, bookH),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Yellow Spine Left
            drawRoundRect(
                color = Color(0xFFFBBF24), // Gold Spine
                topLeft = Offset(bookX, bookY),
                size = Size(bookW * 0.2f, bookH),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // White horizontal page lines on book
            val lineX = bookX + bookW * 0.35f
            val lineW = bookW * 0.5f
            drawLine(
                color = Color(0xFF34D399),
                start = Offset(lineX, bookY + bookH * 0.25f),
                end = Offset(lineX + lineW, bookY + bookH * 0.25f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color(0xFF34D399),
                start = Offset(lineX, bookY + bookH * 0.45f),
                end = Offset(lineX + lineW, bookY + bookH * 0.45f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color(0xFF34D399),
                start = Offset(lineX, bookY + bookH * 0.65f),
                end = Offset(lineX + lineW, bookY + bookH * 0.65f),
                strokeWidth = 3f
            )

            // Red bookmark hanging from bottom
            val ribbonW = bookW * 0.15f
            val ribbonH = bookH * 0.18f
            val ribbonX = bookX + bookW * 0.4f
            val ribbonY = bookY + bookH

            val path = Path().apply {
                moveTo(ribbonX, ribbonY - 2f)
                lineTo(ribbonX + ribbonW, ribbonY - 2f)
                lineTo(ribbonX + ribbonW, ribbonY + ribbonH)
                lineTo(ribbonX + ribbonW / 2, ribbonY + ribbonH * 0.7f)
                lineTo(ribbonX, ribbonY + ribbonH)
                close()
            }
            drawPath(path, Color(0xFFEF4444))
        }
    }
}

@Composable
fun WebsiteIcon(modifier: Modifier = Modifier) {
    // Beautiful school building (yellow structure, red roof, flag, green bushes)
    Box(
        modifier = modifier
            .size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base card soft background of icon
            drawRoundRect(
                color = Color.White,
                size = Size(w, h),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // School Building Coordinates
            val schoolW = w * 0.65f
            val schoolH = h * 0.42f
            val schoolX = (w - schoolW) / 2
            val schoolY = (h - schoolH) / 2 + h * 0.08f

            // Green bushes at ground
            drawCircle(
                color = Color(0xFF059669),
                radius = schoolW * 0.15f,
                center = Offset(schoolX, schoolY + schoolH)
            )
            drawCircle(
                color = Color(0xFF059669),
                radius = schoolW * 0.15f,
                center = Offset(schoolX + schoolW, schoolY + schoolH)
            )

            // Main Building Block (Yellow)
            drawRoundRect(
                color = Color(0xFFFCD34D), // Soft amber
                topLeft = Offset(schoolX, schoolY),
                size = Size(schoolW, schoolH),
                cornerRadius = CornerRadius(6f, 6f)
            )

            // Red Roof (Triangular center + side flats)
            val roofPath = Path().apply {
                moveTo(schoolX - 4f, schoolY)
                lineTo(schoolX + schoolW * 0.5f, schoolY - schoolH * 0.4f)
                lineTo(schoolX + schoolW + 4f, schoolY)
                close()
            }
            drawPath(roofPath, Color(0xFFEF4444))

            // Building Door (Brown)
            val doorW = schoolW * 0.22f
            val doorH = schoolH * 0.45f
            drawRoundRect(
                color = Color(0xFF78350F), // Dark brown
                topLeft = Offset(schoolX + (schoolW - doorW) / 2, schoolY + schoolH - doorH),
                size = Size(doorW, doorH),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Little yellow windows
            val winSize = schoolH * 0.2f
            drawRect(
                color = Color(0xFF1E3A8A),
                topLeft = Offset(schoolX + schoolW * 0.15f, schoolY + schoolH * 0.25f),
                size = Size(winSize, winSize)
            )
            drawRect(
                color = Color(0xFF1E3A8A),
                topLeft = Offset(schoolX + schoolW * 0.65f, schoolY + schoolH * 0.25f),
                size = Size(winSize, winSize)
            )

            // Flag pole & Red Flag
            val poleX = schoolX + schoolW * 0.5f
            drawLine(
                color = Color(0xFF9CA3AF),
                start = Offset(poleX, schoolY - schoolH * 0.35f),
                end = Offset(poleX, schoolY - schoolH * 0.8f),
                strokeWidth = 3f
            )

            val flagPath = Path().apply {
                moveTo(poleX, schoolY - schoolH * 0.8f)
                lineTo(poleX + schoolW * 0.25f, schoolY - schoolH * 0.68f)
                lineTo(poleX, schoolY - schoolH * 0.56f)
                close()
            }
            drawPath(flagPath, Color(0xFFEF4444))
        }
    }
}

@Composable
fun GroupChatIcon(modifier: Modifier = Modifier) {
    // Overlapping chatting people and dialogue bubble
    Box(
        modifier = modifier
            .size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Double overlapping student silhouettes
            // Student 1 (Turquoise / Left - foreground-ish)
            val s1CenterX = w * 0.32f
            val s1CenterY = h * 0.65f
            val s1Radius = w * 0.12f

            // Student 2 (Navy Blue / Right)
            val s2CenterX = w * 0.68f
            val s2CenterY = h * 0.65f
            val s2Radius = w * 0.12f

            // Draw Student 2 (Navy shadow background) first
            drawCircle(
                color = Color(0xFF1E293B),
                radius = s2Radius,
                center = Offset(s2CenterX, s2CenterY - s2Radius)
            )
            val body2Path = Path().apply {
                moveTo(s2CenterX - s2Radius * 1.8f, s2CenterY + s2Radius * 1.5f)
                quadraticBezierTo(
                    s2CenterX, s2CenterY - s2Radius * 0.2f,
                    s2CenterX + s2Radius * 1.8f, s2CenterY + s2Radius * 1.5f
                )
                close()
            }
            drawPath(body2Path, Color(0xFF1E293B))

            // Draw Student 1 (Vibrant Blue) in front
            drawCircle(
                color = Color(0xFF0EA5E9),
                radius = s1Radius,
                center = Offset(s1CenterX, s1CenterY - s1Radius)
            )
            val body1Path = Path().apply {
                moveTo(s1CenterX - s1Radius * 1.8f, s1CenterY + s1Radius * 1.5f)
                quadraticBezierTo(
                    s1CenterX, s1CenterY - s1Radius * 0.2f,
                    s1CenterX + s1Radius * 1.8f, s1CenterY + s1Radius * 1.5f
                )
                close()
            }
            drawPath(body1Path, Color(0xFF0EA5E9))

            // Chat bubble floating at top (Light blue/grey)
            val bubbleW = w * 0.42f
            val bubbleH = h * 0.24f
            val bubbleX = (w - bubbleW) / 2
            val bubbleY = h * 0.12f

            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(bubbleX, bubbleY),
                size = Size(bubbleW, bubbleH),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // Chat pointer
            val pointerPath = Path().apply {
                moveTo(bubbleX + bubbleW * 0.3f, bubbleY + bubbleH)
                lineTo(bubbleX + bubbleW * 0.45f, bubbleY + bubbleH + 8f)
                lineTo(bubbleX + bubbleW * 0.6f, bubbleY + bubbleH)
                close()
            }
            drawPath(pointerPath, Color(0xFFE2E8F0))

            // Message dots
            val dotRadius = 4f
            val dotY = bubbleY + bubbleH / 2
            drawCircle(Color(0xFF94A3B8), dotRadius, Offset(bubbleX + bubbleW * 0.3f, dotY))
            drawCircle(Color(0xFF94A3B8), dotRadius, Offset(bubbleX + bubbleW * 0.5f, dotY))
            drawCircle(Color(0xFF94A3B8), dotRadius, Offset(bubbleX + bubbleW * 0.7f, dotY))
        }
    }
}

@Composable
fun ClassTodoIcon(modifier: Modifier = Modifier) {
    // Beautiful cyan task page with diagonal yellow pencil overlapping
    Box(
        modifier = modifier
            .size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Cyan Sheet (Base)
            val sheetW = w * 0.52f
            val sheetH = h * 0.68f
            val sheetX = w * 0.18f
            val sheetY = h * 0.14f

            drawRoundRect(
                color = Color(0xFFE0F7FA), // Mint/Cyan
                topLeft = Offset(sheetX, sheetY),
                size = Size(sheetW, sheetH),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 4f)
            )

            // Solid background sheet color
            drawRoundRect(
                color = Color(0xFFE0F7FA),
                topLeft = Offset(sheetX, sheetY),
                size = Size(sheetW, sheetH),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // List lines
            val lineMargin = sheetW * 0.2f
            val lineW = sheetW * 0.6f
            val startX = sheetX + lineMargin
            drawLine(
                color = Color(0xFF26C6DA),
                start = Offset(startX, sheetY + sheetH * 0.25f),
                end = Offset(startX + lineW, sheetY + sheetH * 0.25f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF26C6DA),
                start = Offset(startX, sheetY + sheetH * 0.45f),
                end = Offset(startX + lineW, sheetY + sheetH * 0.45f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF26C6DA),
                start = Offset(startX, sheetY + sheetH * 0.65f),
                end = Offset(startX + lineW, sheetY + sheetH * 0.65f),
                strokeWidth = 4f
            )

            // Little checkboxes
            val boxSize = 8f
            val boxX = sheetX + 8f
            drawRoundRect(
                color = Color(0xFF00ACC1),
                topLeft = Offset(boxX, sheetY + sheetH * 0.25f - boxSize / 2),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Color(0xFF00ACC1),
                topLeft = Offset(boxX, sheetY + sheetH * 0.45f - boxSize / 2),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Color(0xFF00ACC1),
                topLeft = Offset(boxX, sheetY + sheetH * 0.65f - boxSize / 2),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(2f, 2f)
            )

            // 2. Yellow pencil overlapping diagonally (from top-right to bottom-center)
            val pencilPath = Path().apply {
                moveTo(w * 0.78f, h * 0.25f) // Eraser tip
                lineTo(w * 0.85f, h * 0.32f)
                lineTo(w * 0.48f, h * 0.78f) // Tip block
                lineTo(w * 0.40f, h * 0.72f)
                close()
            }
            drawPath(pencilPath, Color(0xFFFBBF24)) // Yellow pencil body

            // Pink eraser at tail
            val eraserPath = Path().apply {
                moveTo(w * 0.78f, h * 0.25f)
                lineTo(w * 0.85f, h * 0.32f)
                lineTo(w * 0.89f, h * 0.28f)
                lineTo(w * 0.82f, h * 0.21f)
                close()
            }
            drawPath(eraserPath, Color(0xFFF472B6)) // Pink

            // Black tip
            val tipPath = Path().apply {
                moveTo(w * 0.48f, h * 0.78f)
                lineTo(w * 0.40f, h * 0.72f)
                lineTo(w * 0.35f, h * 0.81f) // Pencil lead point
                close()
            }
            drawPath(tipPath, Color(0xFF374151))
        }
    }
}

@Composable
fun EventsIcon(modifier: Modifier = Modifier) {
    // Elegant turquoise calendar outline with clock overlapping
    Box(
        modifier = modifier
            .size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Calendar grid frame (Cyan)
            val calW = w * 0.62f
            val calH = h * 0.54f
            val calX = w * 0.12f
            val calY = h * 0.18f

            drawRoundRect(
                color = Color(0xFF22D3EE), // Cyan accent
                topLeft = Offset(calX, calY),
                size = Size(calW, calH),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 4f)
            )

            // Header binder rings
            drawRoundRect(
                color = Color(0xFF06B6D4),
                topLeft = Offset(calX + calW * 0.2f, calY - 10f),
                size = Size(6f, 15f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Color(0xFF06B6D4),
                topLeft = Offset(calX + calW * 0.5f, calY - 10f),
                size = Size(6f, 15f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Color(0xFF06B6D4),
                topLeft = Offset(calX + calW * 0.8f, calY - 10f),
                size = Size(6f, 15f),
                cornerRadius = CornerRadius(2f, 2f)
            )

            // Month sub-bar line
            drawLine(
                color = Color(0xFF06B6D4),
                start = Offset(calX, calY + calH * 0.3f),
                end = Offset(calX + calW, calY + calH * 0.3f),
                strokeWidth = 4f
            )

            // Calendar dates grid (Dots)
            val rowY1 = calY + calH * 0.5f
            val rowY2 = calY + calH * 0.75f
            val colSize = calW / 5
            for (i in 1..4) {
                val dx = calX + colSize * i
                drawCircle(Color(0xFF22D3EE), 3f, Offset(dx, rowY1))
                if (i < 3) { // Exclude bottom-right where clock is overlapping!
                    drawCircle(Color(0xFF22D3EE), 3f, Offset(dx, rowY2))
                }
            }

            // 2. Clock Overlap (Bottom-Right Blue Circle)
            val clockRadius = w * 0.21f
            val clockX = w * 0.70f
            val clockY = h * 0.68f

            // White clock face
            drawCircle(
                color = Color.White,
                radius = clockRadius,
                center = Offset(clockX, clockY)
            )
            // Clock border
            drawCircle(
                color = Color(0xFF0284C7),
                radius = clockRadius,
                center = Offset(clockX, clockY),
                style = Stroke(width = 4f)
            )

            // Hour hand and minute hand
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(clockX, clockY),
                end = Offset(clockX, clockY - clockRadius * 0.6f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(clockX, clockY),
                end = Offset(clockX + clockRadius * 0.5f, clockY),
                strokeWidth = 4f
            )
        }
    }
}

@Composable
fun ChatbotIcon(modifier: Modifier = Modifier) {
    // Beautiful metallic cute robot head outlines
    Box(
        modifier = modifier
            .size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val robotRadius = w * 0.22f
            val rx = w * 0.5f
            val ry = h * 0.54f

            // Antenna
            drawLine(
                color = Color(0xFF475569),
                start = Offset(rx, ry - robotRadius),
                end = Offset(rx, ry - robotRadius * 1.5f),
                strokeWidth = 4f
            )
            drawCircle(
                color = Color(0xFF0EA5E9),
                radius = 6f,
                center = Offset(rx, ry - robotRadius * 1.5f)
            )

            // Robot head (Grey/Blue face)
            drawCircle(
                color = Color(0xFFF1F5F9),
                radius = robotRadius,
                center = Offset(rx, ry)
            )
            drawCircle(
                color = Color(0xFF0284C7),
                radius = robotRadius,
                center = Offset(rx, ry),
                style = Stroke(width = 4f)
            )

            // Ears / headphones
            drawRoundRect(
                color = Color(0xFF0ea5e9),
                topLeft = Offset(rx - robotRadius - 8f, ry - 14f),
                size = Size(10f, 28f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xFF0ea5e9),
                topLeft = Offset(rx + robotRadius - 2f, ry - 14f),
                size = Size(10f, 28f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Blue digital eyes
            drawCircle(
                color = Color(0xFF0284C7),
                radius = 7f,
                center = Offset(rx - robotRadius * 0.4f, ry - 4f)
            )
            drawCircle(
                color = Color(0xFF0284C7),
                radius = 7f,
                center = Offset(rx + robotRadius * 0.4f, ry - 4f)
            )

            // Friendly mouth stripe
            val mouthW = robotRadius * 0.6f
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(rx - mouthW / 2, ry + robotRadius * 0.35f),
                size = Size(mouthW, 4f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}

@Composable
fun AttendanceIcon(modifier: Modifier = Modifier) {
    // Beautiful green check card with horizontal metric lists representing logged lectures
    Box(
        modifier = modifier.size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base Background card
            drawRoundRect(
                color = Color(0xFFECFDF5), // Extremely soft emerald
                size = Size(w, h),
                cornerRadius = CornerRadius(12f, 12f)
            )

            val rootW = w * 0.54f
            val rootH = h * 0.60f
            val rx = (w - rootW) / 2
            val ry = (h - rootH) / 2

            // Drawn card frame
            drawRoundRect(
                color = Color(0xFF10B981), // Emerald Green outline
                topLeft = Offset(rx, ry),
                size = Size(rootW, rootH),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 4f)
            )

            // Dynamic checkmark inside circular background
            val circR = rootW * 0.28f
            val circX = rx + rootW * 0.5f
            val circY = ry + rootH * 0.42f
            drawCircle(
                color = Color(0xFF34D399),
                radius = circR,
                center = Offset(circX, circY)
            )

            // Checkmark lines
            drawLine(
                color = Color.White,
                start = Offset(circX - circR * 0.4f, circY),
                end = Offset(circX - circR * 0.1f, circY + circR * 0.35f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color.White,
                start = Offset(circX - circR * 0.1f, circY + circR * 0.35f),
                end = Offset(circX + circR * 0.5f, circY - circR * 0.35f),
                strokeWidth = 4f
            )

            // Lower progress underline indicator
            drawLine(
                color = Color(0xFF047857),
                start = Offset(rx + rootW * 0.2f, ry + rootH * 0.82f),
                end = Offset(rx + rootW * 0.8f, ry + rootH * 0.82f),
                strokeWidth = 5f
            )
        }
    }
}

@Composable
fun NotificationsIcon(modifier: Modifier = Modifier) {
    // Beautiful polished golden ringing bell with a small red badge count circle
    Box(
        modifier = modifier.size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base Background card
            drawRoundRect(
                color = Color(0xFFFFFBEB), // Elegant soft amber
                size = Size(w, h),
                cornerRadius = CornerRadius(12f, 12f)
            )

            val bellX = w * 0.5f
            val bellY = h * 0.5f
            val bellH = h * 0.44f

            // Clapper of Bell (Bottom circle)
            drawCircle(
                color = Color(0xFFD97706),
                radius = 7f,
                center = Offset(bellX, bellY + bellH * 0.42f)
            )

            // Bell Dome shape
            val path = Path().apply {
                moveTo(bellX, bellY - bellH * 0.5f)
                // Curve left shoulder
                quadraticBezierTo(bellX - bellH * 0.35f, bellY - bellH * 0.3f, bellX - bellH * 0.4f, bellY + bellH * 0.2f)
                // Flat flare left bottom
                lineTo(bellX - bellH * 0.52f, bellY + bellH * 0.32f)
                lineTo(bellX + bellH * 0.52f, bellY + bellH * 0.32f)
                // Flat flare right bottom
                lineTo(bellX + bellH * 0.4f, bellY + bellH * 0.2f)
                quadraticBezierTo(bellX + bellH * 0.35f, bellY - bellH * 0.3f, bellX, bellY - bellH * 0.5f)
                close()
            }
            drawPath(path, Color(0xFFF59E0B)) // Royal Gold

            // Top hanger loop
            drawCircle(
                color = Color(0xFFD97706),
                radius = 6f,
                center = Offset(bellX, bellY - bellH * 0.5f),
                style = Stroke(width = 3.5f)
            )

            // Red Badge overlapping top right
            drawCircle(
                color = Color(0xFFEF4444),
                radius = 8f,
                center = Offset(w * 0.72f, h * 0.28f)
            )
        }
    }
}

@Composable
fun ProfileIcon(modifier: Modifier = Modifier) {
    // Elegant identity card layout containing a blue portrait and info lines
    Box(
        modifier = modifier.size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base background
            drawRoundRect(
                color = Color(0xFFEFF6FF), // Soft visual indigo
                size = Size(w, h),
                cornerRadius = CornerRadius(12f, 12f)
            )

            val cardW = w * 0.62f
            val cardH = h * 0.46f
            val cx = (w - cardW) / 2
            val cy = (h - cardH) / 2

            // Badge border
            drawRoundRect(
                color = Color(0xFF3B82F6), // Indigo outline
                topLeft = Offset(cx, cy),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 4f)
            )

            // Portrait block placeholder
            val portW = cardW * 0.32f
            val portH = cardH * 0.60f
            drawRoundRect(
                color = Color(0xFF93C5FD),
                topLeft = Offset(cx + 8f, cy + (cardH - portH) / 2),
                size = Size(portW, portH),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Horizontal info lines
            val lineStart = cx + portW + 16f
            val lineW = cardW - portW - 24f
            val lineH = 4f
            val lineY = cy + (cardH - portH) / 2 + 4f

            drawRoundRect(
                color = Color(0xFF3B82F6),
                topLeft = Offset(lineStart, lineY),
                size = Size(lineW, lineH),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Color(0xFF60A5FA),
                topLeft = Offset(lineStart, lineY + 14f),
                size = Size(lineW * 0.82f, lineH),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Color(0xFF93C5FD),
                topLeft = Offset(lineStart, lineY + 28f),
                size = Size(lineW * 0.58f, lineH),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}
