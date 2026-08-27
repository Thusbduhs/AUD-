package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.LiveRed
import com.example.ui.theme.NeonCyan

@Composable
fun BottomControlsComponent(
    isMuted: Boolean,
    onToggleMic: () -> Unit,
    onQuickChatClick: () -> Unit,
    onOpenGifts: () -> Unit,
    onOpenSoundboard: () -> Unit = {},
    onOpenMusicPlayer: () -> Unit = {},
    isMusicPlaying: Boolean = false,
    onOpenMenu: () -> Unit,
    onLeaveRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Mic Toggle Button
        Box(
            modifier = Modifier.size(52.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isMuted) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(Color(0x3300E5FF))
                )
            }

            val micBgModifier = if (isMuted) {
                Modifier.background(Color(0xFF37474F))
            } else {
                Modifier.background(Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF0091EA))))
            }

            IconButton(
                onClick = onToggleMic,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .then(micBgModifier)
                    .testTag("toggle_mic_button")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (isMuted) "Unmute Mic" else "Mute Mic",
                    tint = if (isMuted) Color(0xFFCFD8DC) else Color(0xFF00363A),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Quick "Say hi..." pill matching screenshot
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .height(46.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0x44263238))
                .clickable { onQuickChatClick() }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "💬",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Say hi...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color(0xFFB0BEC5)
                )
            }
        }

        // Soundboard & Audio FX Button
        IconButton(
            onClick = onOpenSoundboard,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x3300E5FF))
                .testTag("soundboard_button")
        ) {
            Text(
                text = "🔊",
                fontSize = 17.sp
            )
        }

        Spacer(modifier = Modifier.width(3.dp))

        // Chatroom Music Player Button (🎵) with glowing pulse if active
        IconButton(
            onClick = onOpenMusicPlayer,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (isMusicPlaying) Brush.linearGradient(
                        listOf(NeonCyan, Color(0xFF7C4DFF))
                    ) else Brush.linearGradient(
                        listOf(Color(0x337C4DFF), Color(0x337C4DFF))
                    )
                )
                .border(
                    if (isMusicPlaying) 1.5.dp else 0.dp,
                    if (isMusicPlaying) Color.White else Color.Transparent,
                    CircleShape
                )
                .testTag("music_player_button")
        ) {
            Text(
                text = "🎵",
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(3.dp))

        // Gift Button
        IconButton(
            onClick = onOpenGifts,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x33FFD600))
                .testTag("gift_button")
        ) {
            Text(
                text = "🎁",
                fontSize = 19.sp
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Menu Button (≡)
        IconButton(
            onClick = onOpenMenu,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0x4437474F))
                .testTag("menu_button")
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Room Settings",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Leave/End Call Red Button
        IconButton(
            onClick = onLeaveRoom,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(LiveRed, Color(0xFFC62828))))
                .testTag("leave_room_button")
        ) {
            Icon(
                imageVector = Icons.Default.CallEnd,
                contentDescription = "Leave Call",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
