package com.example.data.model

data class AvatarFrame(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val gradientColors: List<Long>, // ARGB hex colors for gradient border
    val glowColor: Long,
    val frameBadge: String = "",
    val isFree: Boolean = true,
    val requiredLevel: Int = 1
)

data class User(
    val id: String,
    val name: String,
    val avatarUrl: String, // can be a drawable name e.g. "avatar_user_default_1787818140452" or image URI
    val bio: String = "Voice Room Enthusiast ✨",
    val isHost: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val level: Int = 10, // VIP 10
    val vipLevel: Int = 10, // VIP 10
    val svipId: String = "1009", // SVIP 1009
    val isOfficial: Boolean = true,
    val isVerified: Boolean = true,
    val badge: String = "👑 OFFICIAL VIP 10",
    val followersCount: String = "609M",
    val followingCount: String = "2",
    val postsCount: String = "798",
    val coins: Int = 999999,
    val equippedFrameId: String? = "frame_official_svip",
    val unlockedFrames: List<String> = listOf("frame_official_svip", "frame_neon_cyber", "frame_golden_crown", "frame_ruby_phoenix", "frame_cosmic_aurora", "frame_diamond_prism", "frame_imperial_dragon", "frame_toxic_neon"),
    val freeSpinsAvailable: Int = 99
)

data class Seat(
    val index: Int, // 0 is Host seat, 1 to 14 are No. 2 to No. 15
    val user: User? = null,
    val isLocked: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false
) {
    val displayName: String
        get() = when (index) {
            0 -> "Host"
            else -> "No.${index + 1}"
        }
}

data class ChatRoom(
    val id: String, // e.g. "51819548"
    val title: String, // e.g. "Toxic 🔥"
    val hostId: String,
    val hostName: String,
    val hostAvatar: String,
    val backgroundRes: String = "bg_sports_car_1787818117838", // drawable resource name or custom URI
    val onlineCount: Int = 1,
    val isLocked: Boolean = false,
    val isMutedAll: Boolean = false,
    val category: String = "Music & Chat 🎵",
    val notice: String = "Be respectful and keep the conversation friendly.",
    val createdAt: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString() + "_" + (100..999).random(),
    val senderId: String,
    val senderName: String,
    val senderAvatar: String,
    val senderFrameId: String? = null,
    val text: String,
    val imageUrl: String? = null,
    val giftName: String? = null,
    val giftIcon: String? = null,
    val victimName: String? = null,
    val victimAvatar: String? = null,
    val isSystem: Boolean = false,
    val isHost: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class GiftEvent(
    val gift: GiftItem,
    val sender: User,
    val victim: User? = null, // The recipient user in room
    val timestamp: Long = System.currentTimeMillis()
)

data class SocialPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val authorFrameId: String? = null,
    val content: String,
    val imageUrl: String? = null,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class GiftItem(
    val id: String,
    val name: String,
    val emoji: String,
    val coins: Int,
    val animationEffect: String
)

enum class MusicEffect(val title: String, val icon: String, val description: String) {
    NORMAL("Normal Studio", "🎧", "Clean studio acoustic audio output"),
    BASS_BOOST("Mega Bass Boost", "🔥", "Extra low-frequency sub-bass enhancement"),
    REVERB_3D("3D Room Reverb", "🌐", "Spatial stage concert hall ambience"),
    EIGHT_D_SPATIAL("8D Surround", "💫", "Rotating binaural 8D spatial motion"),
    VOCAL_BOOST("Vocal Enhance", "🎙️", "Bright vocal clarity & midrange lift")
}

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Int = 180,
    val genre: String = "EDM",
    val emoji: String = "🎵",
    val bpm: Int = 128,
    val coverGradient: List<Long> = listOf(0xFF7C4DFF, 0xFF00E5FF),
    val melodyPattern: List<Pair<Double, Int>> = emptyList() // Note frequency in Hz, duration in ms
)

data class NowPlayingMusic(
    val track: MusicTrack,
    val isPlaying: Boolean = false,
    val progressSeconds: Int = 0,
    val volume: Float = 0.8f,
    val dedicatedBy: User? = null,
    val victimUser: User? = null,
    val activeEffect: MusicEffect = MusicEffect.NORMAL,
    val isLooping: Boolean = true,
    val isShuffle: Boolean = false
)

data class RoomBackgroundPreset(
    val id: String,
    val name: String,
    val drawableResName: String,
    val previewEmoji: String
)

