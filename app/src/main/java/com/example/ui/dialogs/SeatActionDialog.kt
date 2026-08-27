package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Seat
import com.example.data.model.User
import com.example.ui.theme.DarkCard
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.LiveRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.ImageUtil

@Composable
fun SeatActionDialog(
    seat: Seat,
    currentUser: User,
    isRoomHost: Boolean,
    onDismiss: () -> Unit,
    onLeaveSeat: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLock: () -> Unit,
    onKickUser: () -> Unit,
    onDedicateMusic: ((User) -> Unit)? = null
) {
    val context = LocalContext.current
    val isMySeat = seat.user?.id == currentUser.id

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            border = BorderStroke(1.dp, Color(0x4400E5FF))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Seat ${seat.displayName} Controls",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = NeonCyan
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (seat.user != null) {
                    val avatarResId = ImageUtil.getDrawableResId(context, seat.user.avatarUrl)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, NeonCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = avatarResId),
                            contentDescription = seat.user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = seat.user.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = seat.user.bio,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Dedicate Music button for any other seated member
                    if (seat.user != null && !isMySeat && onDedicateMusic != null) {
                        Button(
                            onClick = {
                                onDedicateMusic(seat.user)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth().testTag("dedicate_music_user_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF4081),
                                contentColor = Color.White
                            )
                        ) {
                            Text("💖 Dedicate Live Song 🎵", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isMySeat) {
                        Button(
                            onClick = onLeaveSeat,
                            modifier = Modifier.fillMaxWidth().testTag("leave_seat_action_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF37474F),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Leave Seat", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Leave Seat Mic")
                        }
                    }

                    if (isRoomHost || isMySeat) {
                        OutlinedButton(
                            onClick = onToggleMute,
                            modifier = Modifier.fillMaxWidth().testTag("mute_seat_action_button"),
                            border = BorderStroke(1.dp, if (seat.isMuted) LiveGreen else NeonCyan)
                        ) {
                            Icon(
                                if (seat.isMuted) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = "Mute Toggle",
                                tint = if (seat.isMuted) LiveGreen else NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (seat.isMuted) "Unmute Seat" else "Mute Seat Mic",
                                color = if (seat.isMuted) LiveGreen else NeonCyan
                            )
                        }
                    }

                    if (isRoomHost && !isMySeat && seat.user != null && seat.index != 0) {
                        Button(
                            onClick = onKickUser,
                            modifier = Modifier.fillMaxWidth().testTag("kick_user_seat_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LiveRed.copy(alpha = 0.85f),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Block, contentDescription = "Kick", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Move User Off Seat", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isRoomHost && seat.index != 0) {
                        OutlinedButton(
                            onClick = onToggleLock,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, Color(0xFFB0BEC5))
                        ) {
                            Icon(
                                if (seat.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = "Lock",
                                tint = Color(0xFFB0BEC5),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (seat.isLocked) "Unlock Seat" else "Lock Seat",
                                color = Color(0xFFB0BEC5)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close", color = Color(0xFFB0BEC5))
                }
            }
        }
    }
}
