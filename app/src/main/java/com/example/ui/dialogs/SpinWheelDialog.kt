package com.example.ui.dialogs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantBlue
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SpinReward(
    val id: Int,
    val text: String,
    val coinAmount: Int,
    val color: Color,
    val isJackpot: Boolean = false
)

val SpinRewardsList = listOf(
    SpinReward(0, "100 🪙", 100, Color(0xFF00E5FF)),
    SpinReward(1, "250 🪙", 250, Color(0xFF7C4DFF)),
    SpinReward(2, "500 🪙", 500, Color(0xFFFFD600)),
    SpinReward(3, "1,000 🪙", 1000, Color(0xFFFF1744)),
    SpinReward(4, "300 🪙", 300, Color(0xFF00E676)),
    SpinReward(5, "2,000 🪙", 2000, Color(0xFFFF9100)),
    SpinReward(6, "5,000 🪙", 5000, Color(0xFFE040FB)),
    SpinReward(7, "JACKPOT 10K", 10000, Color(0xFFFFD700), isJackpot = true)
)

@Composable
fun SpinWheelDialog(
    userCoins: Int,
    freeSpins: Int,
    onDismiss: () -> Unit,
    onSpinClaim: (Int) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonReward by remember { mutableStateOf<SpinReward?>(null) }
    var remainingSpins by remember { mutableStateOf(freeSpins) }

    val segmentCount = SpinRewardsList.size
    val sweepAngle = 360f / segmentCount

    fun spinWheel() {
        if (isSpinning) return
        isSpinning = true
        wonReward = null

        coroutineScope.launch {
            // Pick winning index
            val targetIndex = Random.nextInt(segmentCount)
            val selectedReward = SpinRewardsList[targetIndex]

            // Calculate target rotation angle: 5 to 8 full spins + offset to target index
            val extraRounds = Random.nextInt(5, 8) * 360f
            // Pointer is at the top (270 degrees or -90 deg). Sector centers: index * sweepAngle + sweepAngle/2
            val targetSegmentAngle = targetIndex * sweepAngle + (sweepAngle / 2f)
            val finalAngle = (rotation.value + extraRounds + (360f - (targetSegmentAngle % 360f)) + 270f)

            rotation.animateTo(
                targetValue = finalAngle,
                animationSpec = tween(
                    durationMillis = 4200,
                    easing = LinearOutSlowInEasing
                )
            )

            isSpinning = false
            wonReward = selectedReward
            if (remainingSpins > 0) {
                remainingSpins--
            }
            onSpinClaim(selectedReward.coinAmount)
        }
    }

    Dialog(onDismissRequest = { if (!isSpinning) onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, Brush.linearGradient(listOf(GoldenYellow, NeonCyan)), RoundedCornerShape(24.dp))
                .shadow(16.dp)
                .testTag("spin_wheel_dialog"),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🎡 Lucky Spin Wheel",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = GoldenYellow
                        )
                        Text(
                            text = "Spin & Win Free Realtime Coins!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    IconButton(
                        onClick = { if (!isSpinning) onDismiss() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats Bar: Balance & Free Spins
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkCard)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Balance: ", color = TextSecondary, fontSize = 12.sp)
                        Text("🪙 $userCoins", color = GoldenYellow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (remainingSpins > 0) Color(0x3300E5FF) else Color(0x33FF1744))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (remainingSpins > 0) "✨ $remainingSpins Free Spins" else "🪙 50 Coins / Spin",
                            color = if (remainingSpins > 0) NeonCyan else Color(0xFFFF8A80),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Wheel Container
                Box(
                    modifier = Modifier
                        .size(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer Golden Ring
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .clip(CircleShape)
                            .background(Brush.sweepGradient(listOf(GoldenYellow, NeonCyan, Color(0xFFFF1744), GoldenYellow)))
                    )

                    // Canvas Wheel with rotation
                    Canvas(
                        modifier = Modifier
                            .size(224.dp)
                            .rotate(rotation.value)
                    ) {
                        val canvasSize = size.minDimension
                        val radius = canvasSize / 2f
                        val center = Offset(radius, radius)

                        SpinRewardsList.forEachIndexed { index, item ->
                            val startAngle = index * sweepAngle

                            // Draw slice
                            drawArc(
                                color = item.color.copy(alpha = if (item.isJackpot) 1f else 0.85f),
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                size = Size(canvasSize, canvasSize)
                            )

                            // Draw sector border
                            drawArc(
                                color = Color.White.copy(alpha = 0.35f),
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                style = Stroke(width = 2f),
                                size = Size(canvasSize, canvasSize)
                            )
                        }

                        // Inner Center Hub
                        drawCircle(
                            color = Color(0xFF1E293B),
                            radius = radius * 0.28f,
                            center = center
                        )
                        drawCircle(
                            color = GoldenYellow,
                            radius = radius * 0.28f,
                            center = center,
                            style = Stroke(width = 4f)
                        )
                    }

                    // Needle / Pointer at Top
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-8).dp)
                            .size(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(24.dp)) {
                            val path = Path().apply {
                                moveTo(size.width / 2f, size.height)
                                lineTo(0f, 0f)
                                lineTo(size.width, 0f)
                                close()
                            }
                            drawPath(path, color = Color(0xFFFF1744), style = Fill)
                            drawPath(path, color = Color.White, style = Stroke(width = 2f))
                        }
                    }

                    // Center Spin Button
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(GoldenYellow, Color(0xFFFF9100))))
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SPIN",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Won Reward Notification
                if (wonReward != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (wonReward!!.isJackpot) Brush.horizontalGradient(listOf(GoldenYellow, Color(0xFFFF1744)))
                                else Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF)))
                            )
                            .padding(vertical = 10.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (wonReward!!.isJackpot) "🎉 JACKPOT UNLOCKED! 🎉" else "🎉 CONGRATULATIONS! 🎉",
                                color = if (wonReward!!.isJackpot) Color.Black else Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Received +${wonReward!!.coinAmount} Free Coins in Realtime!",
                                color = if (wonReward!!.isJackpot) Color.Black else GoldenYellow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Spin Action Button
                Button(
                    onClick = { spinWheel() },
                    enabled = !isSpinning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("spin_wheel_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldenYellow,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Spin",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSpinning) "SPINNING WHEEL..." else if (remainingSpins > 0) "SPIN FREE NOW ($remainingSpins left)" else "SPIN FOR 50 COINS",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
