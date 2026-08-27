package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChatRoom
import com.example.ui.components.BottomControlsComponent
import com.example.ui.components.FloatingGiftOverlay
import com.example.ui.components.RealtimeChatComponent
import com.example.ui.components.RoomHeaderComponent
import com.example.ui.components.RoomMusicMiniBar
import com.example.ui.components.SeatGridComponent
import com.example.ui.dialogs.EditProfileDialog
import com.example.ui.dialogs.FrameStoreDialog
import com.example.ui.dialogs.GiftBottomSheet
import com.example.ui.dialogs.MusicPlayerSheet
import com.example.ui.dialogs.RoomBackgroundDialog
import com.example.ui.dialogs.RoomSettingsDialog
import com.example.ui.dialogs.SeatActionDialog
import com.example.ui.dialogs.SpinWheelDialog
import com.example.ui.dialogs.SoundboardSheet
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.NeonCyan
import com.example.ui.util.AppImage
import com.example.ui.viewmodel.VoiceRoomViewModel

@Composable
fun ActiveVoiceRoomScreen(
    room: ChatRoom,
    viewModel: VoiceRoomViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val seats by viewModel.seats.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val activeGiftEvent by viewModel.activeFloatingGiftEvent.collectAsStateWithLifecycle()
    val selectedSeatForAction by viewModel.selectedSeatForAction.collectAsStateWithLifecycle()

    // Realtime Audio Engine States
    val micDecibels by viewModel.micDecibels.collectAsStateWithLifecycle()
    val waveformAmplitudes by viewModel.waveformAmplitudes.collectAsStateWithLifecycle()
    val currentVoiceMode by viewModel.currentVoiceMode.collectAsStateWithLifecycle()
    val currentBgm by viewModel.currentBgm.collectAsStateWithLifecycle()
    val bgmVolume by viewModel.bgmVolume.collectAsStateWithLifecycle()
    val lastTriggeredFx by viewModel.lastTriggeredFx.collectAsStateWithLifecycle()

    // Realtime Chatroom Music Player States
    val nowPlayingMusic by viewModel.nowPlayingMusic.collectAsStateWithLifecycle()
    val isMusicPlaying by viewModel.isMusicPlaying.collectAsStateWithLifecycle()
    val musicProgressSeconds by viewModel.musicProgressSeconds.collectAsStateWithLifecycle()
    val musicEqualizerBands by viewModel.musicEqualizerBands.collectAsStateWithLifecycle()

    var showBackgroundDialog by remember { mutableStateOf(false) }
    var showRoomSettingsDialog by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showSpinWheelDialog by remember { mutableStateOf(false) }
    var showFrameStoreDialog by remember { mutableStateOf(false) }
    var showSoundboardSheet by remember { mutableStateOf(false) }
    var showMusicPlayerSheet by remember { mutableStateOf(false) }

    val isHost = room.hostId == currentUser.id

    // Full-bleed live voice room with dynamic background image
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("active_voice_room_screen")
    ) {
        // Room Background Wallpaper (Realtime reactive, supports custom photo uploads & presets)
        AppImage(
            model = room.backgroundRes,
            contentDescription = "Room Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Semi-transparent dark gradient overlay for optimal readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xCC050B14),
                            Color(0x88050B14),
                            Color(0xBB050B14),
                            Color(0xF0050B14)
                        )
                    )
                )
        )

        // Main Room Content Column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Room Header
            RoomHeaderComponent(
                room = room,
                onBackClick = { viewModel.leaveRoom() },
                onMenuClick = { showRoomSettingsDialog = true },
                onShareClick = {
                    viewModel.showToast("Room ID ${room.id} link copied to share!")
                },
                onCopyRoomId = { roomId ->
                    viewModel.showToast("Room ID $roomId copied to clipboard")
                }
            )

            // VIP / SVIP Entry Chatroom Animation
            com.example.ui.components.VipEntryBanner(
                user = currentUser
            )

            // Realtime Feature Action Bar: Spin Game & ID Frame Store & Coin Balance
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 🎡 Spin Game Shortcut
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF))
                            )
                        )
                        .clickable { showSpinWheelDialog = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("open_spin_wheel_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎡", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Spin Free Coins",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                // ✨ ID Frame Store Shortcut
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF4081), Color(0xFFFFAB00))
                            )
                        )
                        .clickable { showFrameStoreDialog = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("open_frame_store_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✨", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Free ID Frames",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                // User Coin Balance Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x44000000))
                        .border(1.dp, GoldenYellow, RoundedCornerShape(16.dp))
                        .clickable { showSpinWheelDialog = true }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🪙 ${currentUser.coins}",
                            color = GoldenYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 15-Seat Multi-seat Grid with animated ID Frames
            SeatGridComponent(
                seats = seats,
                onSeatClick = { seat ->
                    viewModel.onSeatClicked(seat)
                },
                victimUserId = nowPlayingMusic?.victimUser?.id,
                isMusicPlaying = isMusicPlaying,
                modifier = Modifier.weight(1f)
            )

            // Realtime Floating Chatroom Music Mini Bar (Docked above visualizer)
            RoomMusicMiniBar(
                nowPlaying = nowPlayingMusic,
                equalizerBands = musicEqualizerBands,
                onTogglePlayPause = { viewModel.togglePlayPauseMusic() },
                onNextTrack = { viewModel.nextMusicTrack() },
                onOpenFullPlayer = { showMusicPlayerSheet = true }
            )

            // Realtime Live Audio Visualizer & Frequency Spectrum Bar
            com.example.ui.components.LiveAudioVisualizerBar(
                isMicActive = !currentUser.isMuted,
                decibels = micDecibels,
                amplitudes = waveformAmplitudes,
                voiceMode = currentVoiceMode,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )

            // Realtime Live Chat Component
            RealtimeChatComponent(
                messages = messages,
                onSendMessage = { text ->
                    viewModel.sendTextMessage(text)
                },
                onSendImage = { imgRes ->
                    viewModel.sendImageMessage(imgRes)
                }
            )

            // Bottom Mic & Control Bar
            BottomControlsComponent(
                isMuted = currentUser.isMuted,
                onToggleMic = { viewModel.toggleMyMic() },
                onQuickChatClick = {
                    viewModel.sendTextMessage("👋 Hello everyone in room!")
                },
                onOpenGifts = { showGiftSheet = true },
                onOpenSoundboard = { showSoundboardSheet = true },
                onOpenMusicPlayer = { showMusicPlayerSheet = true },
                isMusicPlaying = isMusicPlaying,
                onOpenMenu = { showRoomSettingsDialog = true },
                onLeaveRoom = { viewModel.leaveRoom() }
            )
        }

        // Floating Super Gift Overlay (Animated sender -> gift -> victim broadcast)
        FloatingGiftOverlay(giftEvent = activeGiftEvent)

        // Realtime Chatroom Music Player Modal Sheet
        if (showMusicPlayerSheet) {
            MusicPlayerSheet(
                nowPlaying = nowPlayingMusic,
                availableTracks = viewModel.availableTracks,
                progressSeconds = musicProgressSeconds,
                seats = seats,
                currentUser = currentUser,
                equalizerBands = musicEqualizerBands,
                onPlayTrack = { track, victim, effect ->
                    viewModel.playMusicTrack(track, victim, effect)
                },
                onTogglePlayPause = { viewModel.togglePlayPauseMusic() },
                onNextTrack = { viewModel.nextMusicTrack() },
                onPreviousTrack = { viewModel.previousMusicTrack() },
                onStopMusic = { viewModel.stopMusic() },
                onVolumeChange = { vol -> viewModel.setMusicVolume(vol) },
                onEffectChange = { effect -> viewModel.setMusicEffect(effect) },
                onSeek = { sec -> viewModel.seekMusic(sec) },
                onDedicateSong = { victim, track ->
                    viewModel.dedicateSongToVictim(victim, track)
                },
                onDismiss = { showMusicPlayerSheet = false }
            )
        }

        // Live Audio Soundboard & Voice Effects Sheet
        if (showSoundboardSheet) {
            com.example.ui.dialogs.SoundboardSheet(
                activeVoiceMode = currentVoiceMode,
                activeBgm = currentBgm,
                bgmVolume = bgmVolume,
                onSelectVoiceMode = { mode -> viewModel.setVoiceMode(mode) },
                onSelectBgm = { bgm -> viewModel.setBgm(bgm) },
                onBgmVolumeChange = { vol -> viewModel.setBgmVolume(vol) },
                onPlayEffect = { effect -> viewModel.playSoundEffect(effect) },
                onDismiss = { showSoundboardSheet = false }
            )
        }

        // Dialogs & Bottom Sheets
        if (showSpinWheelDialog) {
            SpinWheelDialog(
                userCoins = currentUser.coins,
                freeSpins = currentUser.freeSpinsAvailable,
                onDismiss = { showSpinWheelDialog = false },
                onSpinClaim = { rewardCoins ->
                    viewModel.claimSpinReward(rewardCoins)
                }
            )
        }

        if (showFrameStoreDialog) {
            FrameStoreDialog(
                currentUser = currentUser,
                onDismiss = { showFrameStoreDialog = false },
                onEquipFrame = { frameId ->
                    viewModel.equipFrame(frameId)
                },
                onClaimFrame = { frameId ->
                    viewModel.claimFrame(frameId)
                }
            )
        }

        if (showRoomSettingsDialog) {
            RoomSettingsDialog(
                room = room,
                isHost = isHost,
                onDismiss = { showRoomSettingsDialog = false },
                onOpenBackgroundDialog = { showBackgroundDialog = true },
                onUpdateTitle = { newTitle ->
                    viewModel.updateRoomTitle(newTitle)
                },
                onDeleteRoom = { roomId ->
                    viewModel.deleteRoom(roomId)
                }
            )
        }

        if (showBackgroundDialog) {
            RoomBackgroundDialog(
                currentBackground = room.backgroundRes,
                presets = viewModel.backgroundPresets,
                onDismiss = { showBackgroundDialog = false },
                onSaveBackground = { selectedBg ->
                    viewModel.updateRoomBackground(selectedBg)
                }
            )
        }

        if (showGiftSheet) {
            GiftBottomSheet(
                gifts = viewModel.availableGifts,
                userCoins = currentUser.coins,
                seats = seats,
                onDismiss = { showGiftSheet = false },
                onOpenSpinWheel = { showSpinWheelDialog = true },
                onSendGift = { gift, victim ->
                    viewModel.sendGift(gift, victim)
                }
            )
        }

        if (selectedSeatForAction != null) {
            SeatActionDialog(
                seat = selectedSeatForAction!!,
                currentUser = currentUser,
                isRoomHost = isHost,
                onDismiss = { viewModel.closeSeatActionDialog() },
                onLeaveSeat = { viewModel.leaveSeat(selectedSeatForAction!!.index) },
                onToggleMute = { viewModel.toggleSeatMute(selectedSeatForAction!!.index) },
                onToggleLock = { viewModel.toggleSeatLock(selectedSeatForAction!!.index) },
                onKickUser = { viewModel.kickUser(selectedSeatForAction!!.index) },
                onDedicateMusic = { victimUser ->
                    viewModel.dedicateSongToVictim(victimUser)
                    showMusicPlayerSheet = true
                }
            )
        }

        if (showProfileDialog) {
            EditProfileDialog(
                currentUser = currentUser,
                onDismiss = { showProfileDialog = false },
                onSave = { name, avatar, bio ->
                    viewModel.updateProfile(name, avatar, bio)
                }
            )
        }
    }
}
