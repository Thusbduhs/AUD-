package com.example.data.repository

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class VoiceRoomRepository(private val scope: CoroutineScope) {

    // Current logged in User (Persisted & Synced Real-time)
    private val _currentUser = MutableStateFlow(
        User(
            id = "user_me_001",
            name = "Toxic 🔥",
            avatarUrl = "avatar_user_default_1787818140452",
            bio = "👑 Official SVIP 1009 Account | Realtime Voice Host 🎙️✨",
            isHost = true,
            isMuted = false,
            isSpeaking = false,
            level = 10,
            vipLevel = 10,
            svipId = "1009",
            isOfficial = true,
            isVerified = true,
            badge = "👑 OFFICIAL VIP 10",
            followersCount = "609M",
            followingCount = "2",
            postsCount = "798",
            coins = 999999,
            equippedFrameId = "frame_official_svip",
            freeSpinsAvailable = 99
        )
    )
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    // Active Chatrooms in the network
    private val _chatRooms = MutableStateFlow<List<ChatRoom>>(emptyList())
    val chatRooms: StateFlow<List<ChatRoom>> = _chatRooms.asStateFlow()

    // Currently joined room (null if in explorer screen)
    private val _currentRoom = MutableStateFlow<ChatRoom?>(null)
    val currentRoom: StateFlow<ChatRoom?> = _currentRoom.asStateFlow()

    // 15 Seats for current active room (0 is Host, 1..14 are No.2 to No.15)
    private val _seats = MutableStateFlow<List<Seat>>(List(15) { index -> Seat(index = index) })
    val seats: StateFlow<List<Seat>> = _seats.asStateFlow()

    // Realtime Chat Messages
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    // Social Media Posts (ShareChat style)
    private val _socialPosts = MutableStateFlow<List<SocialPost>>(emptyList())
    val socialPosts: StateFlow<List<SocialPost>> = _socialPosts.asStateFlow()

    // Realtime Floating Gift Events
    private val _giftEvents = MutableSharedFlow<GiftEvent>()
    val giftEvents: SharedFlow<GiftEvent> = _giftEvents.asSharedFlow()

    // Realtime Music Player State
    private val _nowPlayingMusic = MutableStateFlow<NowPlayingMusic?>(null)
    val nowPlayingMusic: StateFlow<NowPlayingMusic?> = _nowPlayingMusic.asStateFlow()

    // Available High-Quality Chatroom Music Tracks
    val availableTracks = listOf(
        MusicTrack(
            id = "track_cyberpunk",
            title = "Cyberpunk City Nights",
            artist = "DJ Neon ⚡",
            durationSeconds = 210,
            genre = "Synthwave 128 BPM",
            emoji = "🏙️",
            bpm = 128,
            coverGradient = listOf(0xFF00E5FF, 0xFF7C4DFF, 0xFFFF007F),
            melodyPattern = listOf(
                Pair(440.0, 180), Pair(493.88, 180), Pair(523.25, 240), Pair(659.25, 300),
                Pair(587.33, 180), Pair(523.25, 180), Pair(440.0, 360), Pair(392.00, 200),
                Pair(440.0, 180), Pair(523.25, 180), Pair(659.25, 180), Pair(783.99, 360),
                Pair(659.25, 200), Pair(587.33, 200), Pair(523.25, 400), Pair(440.0, 300)
            )
        ),
        MusicTrack(
            id = "track_trap_drop",
            title = "Trap King Bass Drop",
            artist = "DJ Thunder 🔥",
            durationSeconds = 185,
            genre = "EDM Trap 140 BPM",
            emoji = "🔥",
            bpm = 140,
            coverGradient = listOf(0xFFFF1744, 0xFFFF9100, 0xFFFFD700),
            melodyPattern = listOf(
                Pair(220.0, 150), Pair(220.0, 150), Pair(246.94, 150), Pair(261.63, 220),
                Pair(329.63, 150), Pair(293.66, 150), Pair(261.63, 150), Pair(220.0, 300),
                Pair(440.0, 150), Pair(440.0, 150), Pair(523.25, 200), Pair(659.25, 350),
                Pair(587.33, 150), Pair(523.25, 150), Pair(440.0, 300), Pair(220.0, 250)
            )
        ),
        MusicTrack(
            id = "track_romantic_love",
            title = "Romantic Rose Melody",
            artist = "Acoustic Love 🌹",
            durationSeconds = 240,
            genre = "Romantic 80 BPM",
            emoji = "💖",
            bpm = 80,
            coverGradient = listOf(0xFFFF4081, 0xFFFF80AB, 0xFFFFD700),
            melodyPattern = listOf(
                Pair(523.25, 260), Pair(659.25, 260), Pair(783.99, 320), Pair(1046.50, 450),
                Pair(880.00, 260), Pair(783.99, 260), Pair(659.25, 400), Pair(523.25, 300),
                Pair(587.33, 260), Pair(659.25, 260), Pair(783.99, 260), Pair(880.00, 420),
                Pair(783.99, 260), Pair(659.25, 260), Pair(523.25, 500), Pair(440.00, 350)
            )
        ),
        MusicTrack(
            id = "track_lofi_chill",
            title = "Midnight Lofi Chillout",
            artist = "Luna Vibes 🌙",
            durationSeconds = 200,
            genre = "Lofi HipHop 75 BPM",
            emoji = "☕",
            bpm = 75,
            coverGradient = listOf(0xFF7C4DFF, 0xFF536DFE, 0xFF00E5FF),
            melodyPattern = listOf(
                Pair(329.63, 300), Pair(392.00, 300), Pair(493.88, 380), Pair(440.00, 300),
                Pair(392.00, 300), Pair(329.63, 450), Pair(261.63, 300), Pair(293.66, 350),
                Pair(329.63, 300), Pair(440.00, 300), Pair(523.25, 380), Pair(493.88, 300),
                Pair(440.00, 300), Pair(392.00, 400), Pair(329.63, 500), Pair(261.63, 350)
            )
        ),
        MusicTrack(
            id = "track_vip_lounge",
            title = "Golden VIP Deep Lounge",
            artist = "Royal Club 👑",
            durationSeconds = 225,
            genre = "Deep House 124 BPM",
            emoji = "👑",
            bpm = 124,
            coverGradient = listOf(0xFFFFD700, 0xFFFFAB00, 0xFFFF6D00),
            melodyPattern = listOf(
                Pair(261.63, 190), Pair(329.63, 190), Pair(392.00, 240), Pair(523.25, 320),
                Pair(493.88, 190), Pair(392.00, 190), Pair(329.63, 300), Pair(261.63, 200),
                Pair(349.23, 190), Pair(440.00, 190), Pair(523.25, 240), Pair(659.25, 320),
                Pair(587.33, 190), Pair(440.00, 190), Pair(349.23, 350), Pair(261.63, 250)
            )
        ),
        MusicTrack(
            id = "track_galaxy_edm",
            title = "Cosmic Galaxy Festival",
            artist = "Astro Beat 🌌",
            durationSeconds = 195,
            genre = "Future Bass 135 BPM",
            emoji = "🚀",
            bpm = 135,
            coverGradient = listOf(0xFFE040FB, 0xFF7C4DFF, 0xFF00E5FF),
            melodyPattern = listOf(
                Pair(587.33, 160), Pair(659.25, 160), Pair(880.00, 220), Pair(1174.66, 320),
                Pair(1046.50, 160), Pair(880.00, 160), Pair(659.25, 280), Pair(587.33, 180),
                Pair(659.25, 160), Pair(783.99, 160), Pair(1046.50, 220), Pair(1318.51, 350),
                Pair(1174.66, 160), Pair(1046.50, 160), Pair(880.00, 320), Pair(587.33, 250)
            )
        )
    )

    // Preset Backgrounds
    val backgroundPresets = listOf(
        RoomBackgroundPreset(
            id = "sports_car",
            name = "Luxury Sports Car",
            drawableResName = "bg_sports_car_1787818117838",
            previewEmoji = "🏎️"
        ),
        RoomBackgroundPreset(
            id = "cosmic_space",
            name = "Cosmic Galaxy Nebula",
            drawableResName = "bg_cosmic_space_1787818162655",
            previewEmoji = "🌌"
        ),
        RoomBackgroundPreset(
            id = "neon_cyber",
            name = "Neon Cyber Lounge",
            drawableResName = "bg_neon_cyber_lounge_1787819391170",
            previewEmoji = "🏙️"
        ),
        RoomBackgroundPreset(
            id = "golden_vip",
            name = "Golden VIP Lounge",
            drawableResName = "bg_golden_vip_lounge_1787819408816",
            previewEmoji = "👑"
        )
    )

    // Preset Gifts
    val availableGifts = listOf(
        GiftItem("gift_1", "Luxury Sports Car", "🏎️", 500, "car_zoom"),
        GiftItem("gift_2", "Space Rocket", "🚀", 1000, "rocket_launch"),
        GiftItem("gift_3", "Royal Crown", "👑", 200, "crown_sparkle"),
        GiftItem("gift_4", "Diamond Ring", "💎", 150, "diamond_shine"),
        GiftItem("gift_5", "Red Rose Bouquet", "🌹", 50, "rose_fall"),
        GiftItem("gift_6", "Golden Trophy", "🏆", 300, "trophy_burst"),
        GiftItem("gift_7", "Fire Heart", "💖", 20, "heart_float"),
        GiftItem("gift_8", "Magic Fireworks", "🎆", 450, "firework_boom")
    )

    init {
        // Initialize default sample room matching screenshot
        val initialHost = _currentUser.value
        val defaultRoom = ChatRoom(
            id = "51819548",
            title = "Toxic 🔥",
            hostId = initialHost.id,
            hostName = initialHost.name,
            hostAvatar = initialHost.avatarUrl,
            backgroundRes = "bg_sports_car_1787818117838",
            onlineCount = 1,
            category = "Chat & Chill 💬"
        )

        val musicRoom = ChatRoom(
            id = "799462",
            title = "Night Vibes 🎵",
            hostId = "host_002",
            hostName = "DJ Alex 🎧",
            hostAvatar = "avatar_user_default_1787818140452",
            backgroundRes = "bg_cosmic_space_1787818162655",
            onlineCount = 8,
            category = "Late Night Club 🌙"
        )

        _chatRooms.value = listOf(defaultRoom, musicRoom)

        // Seed social posts
        _socialPosts.value = listOf(
            SocialPost(
                id = "post_1",
                authorId = initialHost.id,
                authorName = initialHost.name,
                authorAvatar = initialHost.avatarUrl,
                content = "Welcome to our live voice room! Jump on mic and say hi! 🔥🎤 #VoiceRoom #4Fun #Realtime",
                imageUrl = "bg_sports_car_1787818117838",
                likesCount = 42,
                commentsCount = 6,
                isLiked = true
            ),
            SocialPost(
                id = "post_2",
                authorId = "user_003",
                authorName = "Sophia 🌸",
                authorAvatar = "avatar_user_default_1787818140452",
                content = "Great conversation in room 51819548 today! Sending love to everyone 💖",
                likesCount = 18,
                commentsCount = 3,
                isLiked = false
            )
        )

        // Start background voice speaking simulation loop
        startVoiceSpeakingSimulation()
    }

    // Realtime Profile Photo and Name Update (Synchronized across active room, seats, posts, and chat)
    fun updateUserProfile(newName: String, newAvatarUrl: String, newBio: String) {
        val updatedUser = _currentUser.value.copy(
            name = newName.trim().ifEmpty { _currentUser.value.name },
            avatarUrl = newAvatarUrl.ifEmpty { _currentUser.value.avatarUrl },
            bio = newBio
        )
        _currentUser.value = updatedUser

        // Reflect in current active room if current user is host
        _currentRoom.update { room ->
            if (room != null && room.hostId == updatedUser.id) {
                room.copy(
                    hostName = updatedUser.name,
                    hostAvatar = updatedUser.avatarUrl
                )
            } else room
        }

        // Reflect in chat rooms list
        _chatRooms.update { list ->
            list.map { room ->
                if (room.hostId == updatedUser.id) {
                    room.copy(
                        hostName = updatedUser.name,
                        hostAvatar = updatedUser.avatarUrl
                    )
                } else room
            }
        }

        // Reflect in active seats
        _seats.update { currentSeats ->
            currentSeats.map { seat ->
                if (seat.user?.id == updatedUser.id) {
                    seat.copy(user = updatedUser)
                } else seat
            }
        }

        // Reflect in social posts authored by current user
        _socialPosts.update { posts ->
            posts.map { post ->
                if (post.authorId == updatedUser.id) {
                    post.copy(
                        authorName = updatedUser.name,
                        authorAvatar = updatedUser.avatarUrl
                    )
                } else post
            }
        }

        // Add a system notice in active chat
        if (_currentRoom.value != null) {
            sendMessage(
                ChatMessage(
                    senderId = "system",
                    senderName = "System",
                    senderAvatar = "",
                    text = "👤 ${updatedUser.name} updated their profile info in realtime.",
                    isSystem = true
                )
            )
        }
    }

    // Change Chatroom Background Image in Real-time
    fun updateRoomBackground(newBackgroundResOrUri: String) {
        val activeRoom = _currentRoom.value ?: return
        val updatedRoom = activeRoom.copy(backgroundRes = newBackgroundResOrUri)
        _currentRoom.value = updatedRoom

        // Update in chat rooms list
        _chatRooms.update { list ->
            list.map { if (it.id == updatedRoom.id) updatedRoom else it }
        }

        sendMessage(
            ChatMessage(
                senderId = "system",
                senderName = "System",
                senderAvatar = "",
                text = "🎨 Chatroom background image updated live!",
                isSystem = true
            )
        )
    }

    // Change Room Title
    fun updateRoomTitle(newTitle: String) {
        val activeRoom = _currentRoom.value ?: return
        val updatedRoom = activeRoom.copy(title = newTitle.trim().ifEmpty { activeRoom.title })
        _currentRoom.value = updatedRoom

        _chatRooms.update { list ->
            list.map { if (it.id == updatedRoom.id) updatedRoom else it }
        }
    }

    // Join room by Room ID or ChatRoom instance
    fun joinRoom(room: ChatRoom): Boolean {
        _currentRoom.value = room
        // Reset and populate seats
        val isMeHost = room.hostId == _currentUser.value.id
        val newSeats = List(15) { index ->
            when (index) {
                0 -> {
                    // Host Seat (Seat No. 1)
                    val hostUser = if (isMeHost) {
                        _currentUser.value.copy(isHost = true)
                    } else {
                        User(
                            id = room.hostId,
                            name = room.hostName,
                            avatarUrl = room.hostAvatar,
                            isHost = true
                        )
                    }
                    Seat(index = 0, user = hostUser, isLocked = false, isMuted = false)
                }
                1 -> {
                    val user2 = User(
                        id = "user_002",
                        name = "Alex 🎧",
                        avatarUrl = "avatar_user_default_1787818140452",
                        equippedFrameId = "frame_cosmic_aurora",
                        level = 18,
                        badge = "VIP"
                    )
                    Seat(index = 1, user = user2, isLocked = false, isMuted = false)
                }
                2 -> {
                    val user3 = User(
                        id = "user_003",
                        name = "Sophia 🌸",
                        avatarUrl = "bg_neon_cyber_lounge_1787819391170",
                        equippedFrameId = "frame_ruby_phoenix",
                        level = 14,
                        badge = "VIP"
                    )
                    Seat(index = 2, user = user3, isLocked = false, isMuted = false)
                }
                else -> Seat(index = index)
            }
        }
        _seats.value = newSeats

        // Initial messages for room
        _messages.value = listOf(
            ChatMessage(
                senderId = "system",
                senderName = "System",
                senderAvatar = "",
                text = "Welcome to ${room.title} (ID: ${room.id})! Say hi to start chatting.",
                isSystem = true
            ),
            ChatMessage(
                senderId = "guest_1",
                senderName = "Guest",
                senderAvatar = "avatar_user_default_1787818140452",
                text = "👋 Hello everyone!"
            ),
            ChatMessage(
                senderId = "guest_2",
                senderName = "Guest",
                senderAvatar = "avatar_user_default_1787818140452",
                text = "👋 Hello everyone!"
            ),
            ChatMessage(
                senderId = room.hostId,
                senderName = room.hostName,
                senderAvatar = room.hostAvatar,
                text = "😂😂😂😂",
                isHost = true
            )
        )

        return true
    }

    fun joinRoomById(roomId: String): Boolean {
        val found = _chatRooms.value.find { it.id.trim() == roomId.trim() }
        return if (found != null) {
            joinRoom(found)
            true
        } else {
            false
        }
    }

    // Create a new Chatroom
    fun createRoom(title: String, backgroundRes: String = "bg_sports_car_1787818117838", category: String = "Live Talk 🎙️"): ChatRoom {
        val randomId = (10000000..99999999).random().toString()
        val me = _currentUser.value
        val newRoom = ChatRoom(
            id = randomId,
            title = title.trim().ifEmpty { "${me.name}'s Room" },
            hostId = me.id,
            hostName = me.name,
            hostAvatar = me.avatarUrl,
            backgroundRes = backgroundRes,
            onlineCount = 1,
            category = category
        )

        _chatRooms.update { listOf(newRoom) + it }
        joinRoom(newRoom)
        return newRoom
    }

    // Delete Chatroom (Requested: old Chatrom delete button)
    fun deleteRoom(roomId: String) {
        _chatRooms.update { list -> list.filter { it.id != roomId } }
        if (_currentRoom.value?.id == roomId) {
            _currentRoom.value = null
        }
    }

    fun leaveCurrentRoom() {
        _currentRoom.value = null
    }

    // Seat Management
    fun takeSeat(seatIndex: Int) {
        val me = _currentUser.value
        _seats.update { list ->
            list.map { seat ->
                if (seat.index == seatIndex && !seat.isLocked) {
                    seat.copy(user = me, isMuted = false)
                } else if (seat.user?.id == me.id && seat.index != seatIndex && seat.index != 0) {
                    // Vacate previous non-host seat
                    seat.copy(user = null, isSpeaking = false)
                } else seat
            }
        }

        sendMessage(
            ChatMessage(
                senderId = "system",
                senderName = "System",
                senderAvatar = "",
                text = "🎙️ ${me.name} joined Seat No.${seatIndex + 1}",
                isSystem = true
            )
        )
    }

    fun leaveSeat(seatIndex: Int) {
        val me = _currentUser.value
        _seats.update { list ->
            list.map { seat ->
                if (seat.index == seatIndex && seat.user?.id == me.id && seat.index != 0) {
                    seat.copy(user = null, isSpeaking = false)
                } else seat
            }
        }
    }

    fun toggleSeatMute(seatIndex: Int) {
        _seats.update { list ->
            list.map { seat ->
                if (seat.index == seatIndex) {
                    seat.copy(isMuted = !seat.isMuted)
                } else seat
            }
        }
    }

    fun toggleSeatLock(seatIndex: Int) {
        _seats.update { list ->
            list.map { seat ->
                if (seat.index == seatIndex) {
                    seat.copy(isLocked = !seat.isLocked)
                } else seat
            }
        }
    }

    fun kickUserFromSeat(seatIndex: Int) {
        _seats.update { list ->
            list.map { seat ->
                if (seat.index == seatIndex && seat.index != 0) {
                    val kicked = seat.user?.name ?: "User"
                    sendMessage(
                        ChatMessage(
                            senderId = "system",
                            senderName = "System",
                            senderAvatar = "",
                            text = "🚫 $kicked was moved from Seat No.${seatIndex + 1} by Host",
                            isSystem = true
                        )
                    )
                    seat.copy(user = null, isSpeaking = false)
                } else seat
            }
        }
    }

    // Toggle Current User Mic
    fun toggleMyMic() {
        val me = _currentUser.value
        val newMuted = !me.isMuted
        _currentUser.value = me.copy(isMuted = newMuted)

        _seats.update { list ->
            list.map { seat ->
                if (seat.user?.id == me.id) {
                    seat.copy(isMuted = newMuted, isSpeaking = !newMuted && seat.isSpeaking)
                } else seat
            }
        }
    }

    // Send Realtime Chat Message
    fun sendMessage(message: ChatMessage) {
        _messages.update { it + message }
    }

    // Claim Free Coins from Lucky Spin Wheel
    fun claimSpinCoins(amount: Int) {
        _currentUser.update { user ->
            user.copy(
                coins = user.coins + amount,
                freeSpinsAvailable = (user.freeSpinsAvailable - 1).coerceAtLeast(0)
            )
        }
        // Update user in seat if seated
        val updatedMe = _currentUser.value
        _seats.update { list ->
            list.map { if (it.user?.id == updatedMe.id) it.copy(user = updatedMe) else it }
        }
    }

    // Free ID Frame Store: Claim Free Frame
    fun claimFrame(frameId: String) {
        _currentUser.update { user ->
            if (!user.unlockedFrames.contains(frameId)) {
                user.copy(unlockedFrames = user.unlockedFrames + frameId)
            } else user
        }
    }

    // Free ID Frame Store: Equip Frame in Realtime
    fun equipFrame(frameId: String) {
        claimFrame(frameId)
        _currentUser.update { user ->
            user.copy(equippedFrameId = frameId)
        }

        val updatedMe = _currentUser.value

        // Reflect in active seats
        _seats.update { currentSeats ->
            currentSeats.map { seat ->
                if (seat.user?.id == updatedMe.id) {
                    seat.copy(user = updatedMe)
                } else seat
            }
        }

        // Reflect in room chat if active
        if (_currentRoom.value != null) {
            sendMessage(
                ChatMessage(
                    senderId = "system",
                    senderName = "System",
                    senderAvatar = "",
                    text = "✨ ${updatedMe.name} equipped a new ID Frame in realtime!",
                    isSystem = true
                )
            )
        }
    }

    // Send Gift to Target User (Victim) with Realtime Coin Deduction
    fun sendGift(gift: GiftItem, victimUser: User? = null): Boolean {
        val me = _currentUser.value
        if (me.coins < gift.coins) {
            return false // Insufficient coins, user can play spin wheel to earn more!
        }

        // Deduct coins in real-time
        _currentUser.update { it.copy(coins = it.coins - gift.coins) }

        val giftEvent = GiftEvent(
            gift = gift,
            sender = me,
            victim = victimUser
        )

        scope.launch {
            _giftEvents.emit(giftEvent)
        }

        val victimNotice = if (victimUser != null) " to ${victimUser.name}" else " to the room"
        sendMessage(
            ChatMessage(
                senderId = me.id,
                senderName = me.name,
                senderAvatar = me.avatarUrl,
                senderFrameId = me.equippedFrameId,
                text = "sent ${gift.name} ${gift.emoji}$victimNotice! 🎁✨",
                giftName = gift.name,
                giftIcon = gift.emoji,
                victimName = victimUser?.name,
                victimAvatar = victimUser?.avatarUrl
            )
        )
        return true
    }

    // Social Media Feed Actions
    fun createPost(content: String, imageResOrUri: String? = null) {
        val me = _currentUser.value
        val newPost = SocialPost(
            id = "post_" + System.currentTimeMillis(),
            authorId = me.id,
            authorName = me.name,
            authorAvatar = me.avatarUrl,
            content = content,
            imageUrl = imageResOrUri,
            likesCount = 0,
            commentsCount = 0,
            isLiked = false
        )
        _socialPosts.update { listOf(newPost) + it }
    }

    fun toggleLikePost(postId: String) {
        _socialPosts.update { list ->
            list.map { post ->
                if (post.id == postId) {
                    val willLike = !post.isLiked
                    post.copy(
                        isLiked = willLike,
                        likesCount = if (willLike) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
                    )
                } else post
            }
        }
    }

    // Realtime Music Player Operations & Victim Dedication
    fun playMusicTrack(track: MusicTrack, victimUser: User? = null, effect: MusicEffect = MusicEffect.NORMAL) {
        val me = _currentUser.value
        val existingState = _nowPlayingMusic.value
        val newVolume = existingState?.volume ?: 0.8f

        _nowPlayingMusic.value = NowPlayingMusic(
            track = track,
            isPlaying = true,
            progressSeconds = 0,
            volume = newVolume,
            dedicatedBy = me,
            victimUser = victimUser,
            activeEffect = effect,
            isLooping = true
        )

        // Broadcast to chat in real-time
        if (_currentRoom.value != null) {
            val announcement = if (victimUser != null) {
                "🎵 ${me.name} is playing '${track.title}' dedicated to ${victimUser.name}! 💖✨"
            } else {
                "🎵 ${me.name} started playing '${track.title}' ${track.emoji} live in chatroom!"
            }

            sendMessage(
                ChatMessage(
                    senderId = me.id,
                    senderName = me.name,
                    senderAvatar = me.avatarUrl,
                    senderFrameId = me.equippedFrameId,
                    text = announcement,
                    victimName = victimUser?.name,
                    victimAvatar = victimUser?.avatarUrl
                )
            )
        }
    }

    fun pauseMusic() {
        _nowPlayingMusic.update { it?.copy(isPlaying = false) }
    }

    fun resumeMusic() {
        val current = _nowPlayingMusic.value ?: return
        _nowPlayingMusic.value = current.copy(isPlaying = true)
    }

    fun stopMusic() {
        _nowPlayingMusic.value = null
    }

    fun nextTrack() {
        val current = _nowPlayingMusic.value
        val currentIndex = if (current != null) availableTracks.indexOfFirst { it.id == current.track.id } else -1
        val nextIndex = (currentIndex + 1) % availableTracks.size
        val next = availableTracks[nextIndex]
        playMusicTrack(next, current?.victimUser, current?.activeEffect ?: MusicEffect.NORMAL)
    }

    fun previousTrack() {
        val current = _nowPlayingMusic.value
        val currentIndex = if (current != null) availableTracks.indexOfFirst { it.id == current.track.id } else 0
        val prevIndex = if (currentIndex <= 0) availableTracks.size - 1 else currentIndex - 1
        val prev = availableTracks[prevIndex]
        playMusicTrack(prev, current?.victimUser, current?.activeEffect ?: MusicEffect.NORMAL)
    }

    fun setMusicVolume(vol: Float) {
        _nowPlayingMusic.update { it?.copy(volume = vol.coerceIn(0f, 1f)) }
    }

    fun setMusicEffect(effect: MusicEffect) {
        _nowPlayingMusic.update { it?.copy(activeEffect = effect) }
    }

    fun seekMusic(seconds: Int) {
        _nowPlayingMusic.update {
            if (it != null) it.copy(progressSeconds = seconds.coerceIn(0, it.track.durationSeconds)) else null
        }
    }

    fun dedicateCurrentTrackToVictim(victimUser: User) {
        val me = _currentUser.value
        val current = _nowPlayingMusic.value
        if (current != null) {
            _nowPlayingMusic.value = current.copy(victimUser = victimUser, dedicatedBy = me)
            sendMessage(
                ChatMessage(
                    senderId = me.id,
                    senderName = me.name,
                    senderAvatar = me.avatarUrl,
                    senderFrameId = me.equippedFrameId,
                    text = "💖 Dedicated currently playing song '${current.track.title}' to ${victimUser.name}! 🌹✨",
                    victimName = victimUser.name,
                    victimAvatar = victimUser.avatarUrl
                )
            )
        } else {
            // Play first track dedicated to victim
            val firstTrack = availableTracks.first()
            playMusicTrack(firstTrack, victimUser)
        }
    }

    // Simulated Realtime Voice Waves / Speaking Animations
    private fun startVoiceSpeakingSimulation() {
        scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(1200)
                _seats.update { currentSeats ->
                    currentSeats.map { seat ->
                        if (seat.user != null && !seat.isMuted) {
                            // Fluctuate speaking state
                            seat.copy(isSpeaking = (0..10).random() > 4)
                        } else {
                            seat.copy(isSpeaking = false)
                        }
                    }
                }
            }
        }
    }
}
