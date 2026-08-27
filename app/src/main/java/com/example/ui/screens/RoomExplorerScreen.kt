package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChatRoom
import com.example.ui.dialogs.CreateRoomDialog
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.LiveRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantBlue
import com.example.ui.util.AppImage
import com.example.ui.util.ImageUtil
import com.example.ui.viewmodel.VoiceRoomViewModel

@Composable
fun RoomExplorerScreen(
    viewModel: VoiceRoomViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chatRooms by viewModel.chatRooms.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val joinError by viewModel.joinError.collectAsStateWithLifecycle()

    var roomNameInput by remember { mutableStateOf("Toxic 🔥") }
    var roomIdInput by remember { mutableStateOf("51819548") }
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF04101E),
                        Color(0xFF07192D),
                        Color(0xFF0A233F)
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Card matching screenshot 2
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_explorer_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x990A1A2C)),
                    border = BorderStroke(1.dp, Color(0x3300E5FF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        // Title Row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🎙️",
                                fontSize = 24.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Audio Voice Chatroom",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ),
                                color = TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Create a room or join an existing Room ID.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = Color(0xFF90A4AE)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Room Name Input
                        OutlinedTextField(
                            value = roomNameInput,
                            onValueChange = { roomNameInput = it },
                            placeholder = { Text("Enter room name...", color = Color(0xFF607D8B)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("explorer_room_name_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color(0x3300E5FF),
                                focusedContainerColor = Color(0x66061320),
                                unfocusedContainerColor = Color(0x66061320),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Room ID Input
                        OutlinedTextField(
                            value = roomIdInput,
                            onValueChange = {
                                roomIdInput = it
                                viewModel.clearJoinError()
                            },
                            placeholder = { Text("Enter Room ID to join...", color = Color(0xFF607D8B)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("explorer_room_id_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color(0x3300E5FF),
                                focusedContainerColor = Color(0x66061320),
                                unfocusedContainerColor = Color(0x66061320),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // + CREATE CHATROOM button
                        Button(
                            onClick = {
                                if (roomNameInput.isNotBlank()) {
                                    viewModel.createRoom(roomNameInput)
                                } else {
                                    showCreateDialog = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("create_chatroom_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00B0FF),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "+ CREATE CHATROOM",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 👑 CREATE SPECIAL CS CHATROOM (SVIP 1009 Only) button
                        Button(
                            onClick = {
                                viewModel.createRoom(
                                    title = "👑 SPECIAL CS ROOM (SVIP 1009)",
                                    backgroundRes = "bg_golden_vip_lounge_1787819408816",
                                    category = "👑 CS VIP Lounge"
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("create_special_cs_chatroom_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF8F00),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "👑 CREATE SPECIAL CS CHATROOM",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 🚪 JOIN CHATROOM button
                        Button(
                            onClick = {
                                viewModel.joinRoomById(roomIdInput)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("join_chatroom_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF006978),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "🚪 JOIN CHATROOM",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Active Chatrooms Section Header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🌐",
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Active Chatrooms",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = TextPrimary
                            )
                        }

                        if (chatRooms.isEmpty()) {
                            Text(
                                text = "No active rooms.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78909C),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            // List of Active Chatrooms with Real-time synchronization and Delete Room button
            items(chatRooms, key = { it.id }) { room ->
                ActiveChatRoomItem(
                    room = room,
                    isHost = room.hostId == currentUser.id,
                    onJoin = { viewModel.joinRoom(room) },
                    onDelete = { viewModel.deleteRoom(room.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Error Toast Pill matching screenshot 2 ("Room not found. Check the Room ID.")
        AnimatedVisibility(
            visible = joinError != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            if (joinError != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xE6081420))
                        .border(1.dp, Color(0x5500E5FF), RoundedCornerShape(20.dp))
                        .clickable { viewModel.clearJoinError() }
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = joinError!!,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // Create Room Dialog
        if (showCreateDialog) {
            CreateRoomDialog(
                presets = viewModel.backgroundPresets,
                onDismiss = { showCreateDialog = false },
                onCreateRoom = { title, bg, category ->
                    viewModel.createRoom(title, bg, category)
                }
            )
        }
    }
}

@Composable
fun ActiveChatRoomItem(
    room: ChatRoom,
    isHost: Boolean,
    onJoin: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onJoin() }
            .testTag("room_card_${room.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x880B1C30)),
        border = BorderStroke(1.dp, Color(0x3300E5FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Thumbnail & Host DP (Realtime dynamic image support)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AppImage(
                        model = room.backgroundRes,
                        contentDescription = "Room Background Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x55000000))
                    )
                    // Clean Host DP inside thumbnail
                    AppImage(
                        model = room.hostAvatar,
                        contentDescription = room.hostName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, NeonCyan, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Host: ${room.hostName} • ID: ${room.id}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = Color(0xFF90A4AE)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x3300E5FF))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = room.category,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = NeonCyan
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Online",
                            tint = Color(0xFF4FC3F7),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${room.onlineCount} online",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFFECEFF1)
                        )
                    }
                }
            }

            // Actions: Join & Delete Room
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Delete button (Requested: "old Chatrom delete button ad now realtime wark now application")
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FF1744))
                        .testTag("delete_room_item_button_${room.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Room",
                        tint = LiveRed,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onJoin,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.testTag("join_room_item_button_${room.id}")
                ) {
                    Text("Join", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
