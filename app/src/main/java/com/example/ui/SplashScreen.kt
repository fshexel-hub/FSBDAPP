package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BadmintonGold
import com.example.ui.theme.BadmintonYellow
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToHome: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onNavigateToHome()
    }

    // Animation values
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    
    val racketRotation by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "racketRotation"
    )

    val shuttleY by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutBack),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shuttleY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF061A12),
                        Color(0xFF0F3D2E)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Court Backdrop Graphic with Racket and Shuttle
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Drawing modern Badminton Racket & Shuttlecock on Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    
                    // Draw court outline (subtle)
                    drawRect(
                        color = Color(0x33D8F3DC),
                        topLeft = Offset(w * 0.1f, h * 0.1f),
                        size = Size(w * 0.8f, h * 0.8f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawLine(
                        color = Color(0x33D8F3DC),
                        start = Offset(w * 0.1f, h * 0.5f),
                        end = Offset(w * 0.9f, h * 0.5f),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = Color(0x33D8F3DC),
                        start = Offset(w * 0.5f, h * 0.1f),
                        end = Offset(w * 0.5f, h * 0.9f),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Draw Racket (rotating slightly)
                    val rotationRad = Math.toRadians(racketRotation.toDouble())
                    val cosR = Math.cos(rotationRad).toFloat()
                    val sinR = Math.sin(rotationRad).toFloat()

                    val rx = w * 0.45f
                    val ry = h * 0.65f

                    // Function to rotate a coordinate around (rx, ry)
                    fun rot(x: Float, y: Float): Offset {
                        val dx = x - rx
                        val dy = y - ry
                        val nx = rx + (dx * cosR - dy * sinR)
                        val ny = ry + (dx * sinR + dy * cosR)
                        return Offset(nx, ny)
                    }

                    // Racket handle
                    drawLine(
                        color = Color.White,
                        start = rot(w * 0.45f, h * 0.9f),
                        end = rot(w * 0.45f, h * 0.55f),
                        strokeWidth = 4.dp.toPx()
                    )
                    
                    // Racket shaft & joint
                    drawLine(
                        color = BadmintonYellow,
                        start = rot(w * 0.45f, h * 0.55f),
                        end = rot(w * 0.45f, h * 0.45f),
                        strokeWidth = 3.dp.toPx()
                    )

                    // Racket head (Oval)
                    drawOval(
                        color = BadmintonYellow,
                        topLeft = rot(w * 0.3f, h * 0.15f) - Offset(w * 0.15f, h * 0.35f) * 0.05f, // adjusting center
                        size = Size(w * 0.3f, w * 0.45f),
                        style = Stroke(width = 4.dp.toPx()),
                        alpha = 1f
                    )
                    
                    // Racket strings (simple grids)
                    drawOval(
                        color = Color(0x77FFFFFF),
                        topLeft = rot(w * 0.3f, h * 0.15f) - Offset(w * 0.15f, h * 0.35f) * 0.05f,
                        size = Size(w * 0.3f, w * 0.45f),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Draw Shuttlecock floating up and down
                    val sy = h * 0.35f + shuttleY
                    val sx = w * 0.55f
                    
                    // Cork
                    drawArc(
                        color = Color.White,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(sx - 10f, sy),
                        size = Size(20f, 20f)
                    )

                    // Feathers
                    val featherPath = Path().apply {
                        moveTo(sx - 8f, sy + 10f)
                        lineTo(sx - 20f, sy - 15f)
                        lineTo(sx + 20f, sy - 15f)
                        lineTo(sx + 8f, sy + 10f)
                        close()
                    }
                    drawPath(
                        path = featherPath,
                        color = Color(0xE1FFFFFF)
                    )
                    
                    // Strings on feathers (details)
                    drawLine(
                        color = BadmintonYellow,
                        start = Offset(sx - 14f, sy - 2f),
                        end = Offset(sx + 14f, sy - 2f),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Branding labels using high contrast display headings
            Text(
                text = "FAIZ",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BadmintonYellow,
                letterSpacing = 6.sp,
                fontFamily = FontFamily.SansSerif
            )
            
            Text(
                text = "BADMINTON",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 4.sp,
                fontFamily = FontFamily.SansSerif
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Doubles Tournament Organizer",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFFD8F3DC),
                letterSpacing = 1.sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}
