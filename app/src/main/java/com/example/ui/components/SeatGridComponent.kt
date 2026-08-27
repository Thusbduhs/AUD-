package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Seat
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.LiveRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.util.AppImage
import com.example.ui.util.ImageUtil

@Composable
fun SeatGridComponent(
    seats: List<Seat>,
    onSeatClick: (Seat) -> Unit,
    victimUserId: String? = null,
    isMusicPlaying: Boolean = false,
    modifier: Modifier = Modifier
) {
    // 15 seats arranged in 4-column grid (last row has 3 items centered)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // First 3 rows (4 items each = 12 items)
        for (rowIndex in 0..2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (colIndex in 0..3) {
                    val seatIndex = rowIndex * 4 + colIndex
                    if (seatIndex < seats.size) {
                        val seat = seats[seatIndex]
                        SeatItem(
                            seat = seat,
                            onSeatClick = onSeatClick,
                            isVictimOfMusic = isMusicPlaying && seat.user?.id == victimUserId,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4th row (3 items: seats 12, 13, 14)
        Row(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            for (seatIndex in 12..14) {
                if (seatIndex < seats.size) {
                    val seat = seats[seatIndex]
                    SeatItem(
                        seat = seat,
                        onSeatClick = onSeatClick,
                        isVictimOfMusic = isMusicPlaying && seat.user?.id == victimUserId,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun SeatItem(
    seat: Seat,
    onSeatClick: (Seat) -> Unit,
    isVictimOfMusic: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val infiniteTransition = rememberInfiniteTransition(label = "speaking_wave")
    val waveScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_scale"
    )

    Column(
        modifier = modifier
            .padding(horizontal = 4.dp)
            .clickable { onSeatClick(seat) }
            .testTag("seat_item_${seat.index}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            // Ripple wave for active speaker
            if (seat.isSpeaking && seat.user != null) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .scale(waveScale)
                        .clip(CircleShape)
                        .border(1.5.dp, NeonCyan, CircleShape)
                        .background(Color(0x2200E5FF), CircleShape)
                )

                // Mini Audio Equalizer bars floating above avatar
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xCC0F172A))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(6.dp)
                            .background(Color(0xFF00E5FF), RoundedCornerShape(1.dp))
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(10.dp)
                            .background(Color(0xFFFFD600), RoundedCornerShape(1.dp))
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(5.dp)
                            .background(Color(0xFF00E5FF), RoundedCornerShape(1.dp))
                    )
                }
            }

            if (seat.user != null) {
                // Occupied Seat - Render with Realtime ID Frame
                AvatarWithFrame(
                    avatarUrl = seat.user.avatarUrl,
                    frameId = seat.user.equippedFrameId,
                    size = 50.dp,
                    isSpeaking = seat.isSpeaking,
                    isHost = seat.index == 0,
                    contentDescription = seat.user.name
                )

                // Musical dedication badge if this user has dedicated song playing
                if (isVictimOfMusic) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(CircleShape)
                            .background(Color(0xFFFF4081))
                            .border(1.dp, Color.White, CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎵", fontSize = 9.sp)
                    }
                }

                // Mic Off indicator if muted
                if (seat.isMuted) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(LiveRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MicOff,
                            contentDescription = "Muted",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            } else {
                // Empty or Locked Seat
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (seat.isLocked) Color(0x33FF1744) else Color(0x2200E5FF)
                        )
                        .border(
                            1.dp,
                            if (seat.isLocked) LiveRed.copy(alpha = 0.6f) else Color(0x4400E5FF),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (seat.isLocked) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = LiveRed,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        // Cyan translucent mic icon matching screenshot
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Empty Mic Seat",
                            tint = Color(0xBB00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Seat Label
        if (seat.user != null) {
            Text(
                text = seat.user.name,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (seat.index == 0) {
                Text(
                    text = "Host",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = LiveGreen,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                text = seat.displayName,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = Color(0xCCB0BEC5),
                textAlign = TextAlign.Center
            )
        }
    }
}
