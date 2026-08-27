package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.GiftEvent
import com.example.data.model.GiftItem
import com.example.data.model.MusicEffect
import com.example.data.model.MusicTrack
import com.example.data.model.NowPlayingMusic
import com.example.data.model.RoomBackgroundPreset
import com.example.data.model.Seat
import com.example.data.model.SocialPost
import com.example.data.model.User
import com.example.data.repository.VoiceRoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VoiceRoomViewModel(
    private val repository: VoiceRoomRepository = VoiceRoomRepository(kotlinx.coroutines.GlobalScope)
) : ViewModel() {

    // Real-time Audio Engine
    val audioEngine = com.example.ui.util.RealtimeAudioEngine(viewModelScope)
    val micDecibels: StateFlow<Float> = audioEngine.micDecibels
    val waveformAmplitudes: StateFlow<List<Float>> = audioEngine.waveformAmplitudes
    val currentVoiceMode: StateFlow<com.example.ui.util.VoiceAudioMode> = audioEngine.currentVoiceMode
    val currentBgm: StateFlow<com.example.ui.util.AmbientBgm> = audioEngine.currentBgm
    val bgmVolume: StateFlow<Float> = audioEngine.bgmVolume
    val lastTriggeredFx: StateFlow<com.example.ui.util.SoundEffect?> = audioEngine.lastTriggeredFx

    // Persistent Repositories
    val currentUser: StateFlow<User> = repository.currentUser
    val chatRooms: StateFlow<List<ChatRoom>> = repository.chatRooms
    val currentRoom: StateFlow<ChatRoom?> = repository.currentRoom
    val seats: StateFlow<List<Seat>> = repository.seats
    val messages: StateFlow<List<ChatMessage>> = repository.messages
    val socialPosts: StateFlow<List<SocialPost>> = repository.socialPosts
    val giftEvents: SharedFlow<GiftEvent> = repository.giftEvents

    val backgroundPresets: List<RoomBackgroundPreset> = repository.backgroundPresets
    val availableGifts: List<GiftItem> = repository.availableGifts
    val availableTracks: List<MusicTrack> = repository.availableTracks

    // Realtime Music Player State
    val nowPlayingMusic: StateFlow<NowPlayingMusic?> = repository.nowPlayingMusic
    val isMusicPlaying: StateFlow<Boolean> = audioEngine.isMusicPlaying
    val musicProgressSeconds: StateFlow<Int> = audioEngine.musicProgressSeconds
    val musicEqualizerBands: StateFlow<List<Float>> = audioEngine.musicEqualizerBands

    // UI Navigation Tab: 0 = Rooms / Live Audio, 1 = Social Media Feed, 2 = My Profile
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Room ID Join Error banner
    private val _joinError = MutableStateFlow<String?>(null)
    val joinError: StateFlow<String?> = _joinError.asStateFlow()

    // Active Gift Floating Animation item
    private val _activeFloatingGiftEvent = MutableStateFlow<GiftEvent?>(null)
    val activeFloatingGiftEvent: StateFlow<GiftEvent?> = _activeFloatingGiftEvent.asStateFlow()

    // Selected seat for modal action
    private val _selectedSeatForAction = MutableStateFlow<Seat?>(null)
    val selectedSeatForAction: StateFlow<Seat?> = _selectedSeatForAction.asStateFlow()

    // Toast/Snackbar notifications
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.giftEvents.collect { giftEvent ->
                _activeFloatingGiftEvent.value = giftEvent
                kotlinx.coroutines.delay(3500)
                _activeFloatingGiftEvent.value = null
            }
        }
    }

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun clearJoinError() {
        _joinError.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // Spin Wheel Game Reward
    fun claimSpinReward(coins: Int) {
        repository.claimSpinCoins(coins)
        _toastMessage.value = "🎉 +$coins Free Coins added to your balance!"
    }

    // ID Frame Store Actions
    fun claimFrame(frameId: String) {
        repository.claimFrame(frameId)
        _toastMessage.value = "🎁 Free ID Frame claimed successfully!"
    }

    fun equipFrame(frameId: String) {
        repository.equipFrame(frameId)
        _toastMessage.value = "✨ ID Frame equipped live in all chatrooms!"
    }

    // Join room by ID input
    fun joinRoomById(roomId: String) {
        if (roomId.isBlank()) {
            _joinError.value = "Please enter a Room ID"
            return
        }
        val success = repository.joinRoomById(roomId)
        if (!success) {
            _joinError.value = "Room not found.\nCheck the Room ID."
        } else {
            _joinError.value = null
        }
    }

    fun joinRoom(room: ChatRoom) {
        repository.joinRoom(room)
        _joinError.value = null
    }

    fun createRoom(title: String, backgroundRes: String = "bg_sports_car_1787818117838", category: String = "Live Voice 🎙️") {
        val room = repository.createRoom(title, backgroundRes, category)
        _toastMessage.value = "Voice room '${room.title}' created!"
    }

    fun deleteRoom(roomId: String) {
        repository.deleteRoom(roomId)
        _toastMessage.value = "Chatroom deleted successfully"
    }

    fun leaveRoom() {
        repository.leaveCurrentRoom()
    }

    // Profile updates in real-time
    fun updateProfile(name: String, avatarUrl: String, bio: String) {
        repository.updateUserProfile(name, avatarUrl, bio)
        _toastMessage.value = "Profile photo & name updated in realtime!"
    }

    // Background update in real-time
    fun updateRoomBackground(bgRes: String) {
        repository.updateRoomBackground(bgRes)
        _toastMessage.value = "Chatroom background changed in realtime!"
    }

    fun updateRoomTitle(newTitle: String) {
        repository.updateRoomTitle(newTitle)
        _toastMessage.value = "Room title updated!"
    }

    // Seat Actions
    fun onSeatClicked(seat: Seat) {
        val me = currentUser.value
        if (seat.user == null) {
            if (!seat.isLocked) {
                repository.takeSeat(seat.index)
            } else {
                _toastMessage.value = "Seat No.${seat.index + 1} is locked by Host"
            }
        } else {
            _selectedSeatForAction.value = seat
        }
    }

    fun closeSeatActionDialog() {
        _selectedSeatForAction.value = null
    }

    fun leaveSeat(seatIndex: Int) {
        repository.leaveSeat(seatIndex)
        _selectedSeatForAction.value = null
    }

    fun toggleSeatMute(seatIndex: Int) {
        repository.toggleSeatMute(seatIndex)
        _selectedSeatForAction.value = null
    }

    fun toggleSeatLock(seatIndex: Int) {
        repository.toggleSeatLock(seatIndex)
        _selectedSeatForAction.value = null
    }

    fun kickUser(seatIndex: Int) {
        repository.kickUserFromSeat(seatIndex)
        _selectedSeatForAction.value = null
    }

    fun toggleMyMic() {
        repository.toggleMyMic()
        val me = currentUser.value
        audioEngine.setMicActive(!me.isMuted)
    }

    // Audio Engine Controls
    fun setVoiceMode(mode: com.example.ui.util.VoiceAudioMode) {
        audioEngine.setVoiceMode(mode)
        _toastMessage.value = "🎙️ Voice Audio Mode set to ${mode.title}!"
    }

    fun setBgm(bgm: com.example.ui.util.AmbientBgm) {
        audioEngine.setBgm(bgm)
        _toastMessage.value = "🎵 BGM set to ${bgm.title}"
    }

    fun setBgmVolume(volume: Float) {
        audioEngine.setBgmVolume(volume)
    }

    fun playSoundEffect(effect: com.example.ui.util.SoundEffect) {
        audioEngine.playSoundEffect(effect)
        val me = currentUser.value
        repository.sendMessage(
            ChatMessage(
                senderId = me.id,
                senderName = me.name,
                senderAvatar = me.avatarUrl,
                senderFrameId = me.equippedFrameId,
                text = "played Sound FX ${effect.emoji} ${effect.title}!"
            )
        )
        _toastMessage.value = "🔊 Triggered ${effect.emoji} ${effect.title} live!"
    }

    // Chat actions
    fun sendTextMessage(text: String) {
        if (text.isBlank()) return
        val me = currentUser.value
        val isHost = currentRoom.value?.hostId == me.id
        val message = ChatMessage(
            senderId = me.id,
            senderName = me.name,
            senderAvatar = me.avatarUrl,
            senderFrameId = me.equippedFrameId,
            text = text.trim(),
            isHost = isHost
        )
        repository.sendMessage(message)
    }

    fun sendImageMessage(imageRes: String) {
        val me = currentUser.value
        val isHost = currentRoom.value?.hostId == me.id
        val message = ChatMessage(
            senderId = me.id,
            senderName = me.name,
            senderAvatar = me.avatarUrl,
            senderFrameId = me.equippedFrameId,
            text = "Shared an image 📷",
            imageUrl = imageRes,
            isHost = isHost
        )
        repository.sendMessage(message)
    }

    fun sendGift(gift: GiftItem, victimUser: User? = null) {
        val success = repository.sendGift(gift, victimUser)
        if (!success) {
            _toastMessage.value = "⚠️ Not enough coins (${gift.coins} required)! Play Spin Wheel to win free coins! 🎡"
        } else {
            val victimText = if (victimUser != null) " to ${victimUser.name}" else ""
            _toastMessage.value = "🎁 Sent ${gift.name} $victimText!"
        }
    }

    // Social Media actions
    fun createPost(content: String, imageRes: String? = null) {
        if (content.isBlank()) return
        repository.createPost(content, imageRes)
        _toastMessage.value = "Post shared successfully!"
    }

    fun toggleLikePost(postId: String) {
        repository.toggleLikePost(postId)
    }

    // Realtime Music Player Operations
    fun playMusicTrack(track: MusicTrack, victimUser: User? = null, effect: MusicEffect = MusicEffect.NORMAL) {
        repository.playMusicTrack(track, victimUser, effect)
        audioEngine.playMusicTrack(track, effect)
        val victimLabel = if (victimUser != null) " (Dedicated to ${victimUser.name} 💖)" else ""
        _toastMessage.value = "🎵 Playing '${track.title}'$victimLabel live in room!"
    }

    fun togglePlayPauseMusic() {
        val nowPlaying = nowPlayingMusic.value
        if (nowPlaying == null) {
            val first = availableTracks.first()
            playMusicTrack(first)
        } else if (nowPlaying.isPlaying) {
            repository.pauseMusic()
            audioEngine.pauseMusic()
            _toastMessage.value = "⏸️ Music paused"
        } else {
            repository.resumeMusic()
            audioEngine.resumeMusic()
            _toastMessage.value = "▶️ Music playing: ${nowPlaying.track.title}"
        }
    }

    fun nextMusicTrack() {
        repository.nextTrack()
        val current = repository.nowPlayingMusic.value
        if (current != null) {
            audioEngine.playMusicTrack(current.track, current.activeEffect)
            _toastMessage.value = "⏭️ Playing next: ${current.track.title}"
        }
    }

    fun previousMusicTrack() {
        repository.previousTrack()
        val current = repository.nowPlayingMusic.value
        if (current != null) {
            audioEngine.playMusicTrack(current.track, current.activeEffect)
            _toastMessage.value = "⏮️ Playing: ${current.track.title}"
        }
    }

    fun stopMusic() {
        repository.stopMusic()
        audioEngine.stopMusic()
        _toastMessage.value = "⏹️ Music stopped"
    }

    fun setMusicVolume(vol: Float) {
        repository.setMusicVolume(vol)
        audioEngine.setMusicVolume(vol)
    }

    fun setMusicEffect(effect: MusicEffect) {
        repository.setMusicEffect(effect)
        audioEngine.setMusicEffect(effect)
        _toastMessage.value = "✨ Music Audio FX: ${effect.title}"
    }

    fun seekMusic(seconds: Int) {
        repository.seekMusic(seconds)
        audioEngine.seekMusic(seconds)
    }

    fun dedicateSongToVictim(victimUser: User, track: MusicTrack? = null) {
        val selectedTrack = track ?: nowPlayingMusic.value?.track ?: availableTracks.first()
        playMusicTrack(selectedTrack, victimUser)
        _toastMessage.value = "💖 Song '${selectedTrack.title}' dedicated to ${victimUser.name}!"
    }
}
