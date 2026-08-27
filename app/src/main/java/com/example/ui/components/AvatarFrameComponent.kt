package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarFrame
import com.example.ui.util.AppImage

// Master list of available ID Avatar Frames (Available for free in the Store!)
val DefaultAvatarFrames = listOf(
    AvatarFrame(
        id = "frame_official_svip",
        name = "👑 Official SVIP 1009 Frame",
        emoji = "👑",
        description = "Exclusive Official Verified SVIP 1009 Avatar Frame with Golden-Rainbow Glow & Crown.",
        gradientColors = listOf(0xFFFFD700, 0xFFFF007F, 0xFF00E5FF, 0xFFFFD700),
        glowColor = 0xFFFFD700,
        frameBadge = "👑",
        isFree = true,
        requiredLevel = 10
    ),
    AvatarFrame(
        id = "frame_neon_cyber",
        name = "Neon Cyber Ring",
        emoji = "⚡",
        description = "High-tech animated cyber pulse frame with radiant cyan glow.",
        gradientColors = listOf(0xFF00E5FF, 0xFF00B0FF, 0xFF7C4DFF, 0xFF00E5FF),
        glowColor = 0xFF00E5FF,
        frameBadge = "⚡",
        isFree = true,
        requiredLevel = 1
    ),
    AvatarFrame(
        id = "frame_golden_crown",
        name = "Golden Royal Crown",
        emoji = "👑",
        description = "Majestic pure gold royal frame designed for top stage hosts and VIPs.",
        gradientColors = listOf(0xFFFFD700, 0xFFFFAB00, 0xFFFFF176, 0xFFFFD700),
        glowColor = 0xFFFFD700,
        frameBadge = "👑",
        isFree = true,
        requiredLevel = 1
    ),
    AvatarFrame(
        id = "frame_ruby_phoenix",
        name = "Ruby Phoenix Fire",
        emoji = "🔥",
        description = "Blazing mystical phoenix flame frame radiating warm fire particles.",
        gradientColors = listOf(0xFFFF1744, 0xFFFF5722, 0xFFFF9100, 0xFFFF1744),
        glowColor = 0xFFFF1744,
        frameBadge = "🔥",
        isFree = true,
        requiredLevel = 1
    ),
    AvatarFrame(
        id = "frame_cosmic_aurora",
        name = "Cosmic Galaxy Aurora",
        emoji = "🌌",
        description = "Deep space starlight and cosmic aurora borealis gradient frame.",
        gradientColors = listOf(0xFFE040FB, 0xFF7C4DFF, 0xFF00E5FF, 0xFFE040FB),
        glowColor = 0xFFE040FB,
        frameBadge = "🌌",
        isFree = true,
        requiredLevel = 1
    ),
    AvatarFrame(
        id = "frame_diamond_prism",
        name = "Diamond Crystal Prism",
        emoji = "💎",
        description = "Reflective iced diamond prism frame sparkling with crystal reflections.",
        gradientColors = listOf(0xFFB388FF, 0xFF80D8FF, 0xFFFFFFFF, 0xFFB388FF),
        glowColor = 0xFF80D8FF,
        frameBadge = "💎",
        isFree = true,
        requiredLevel = 1
    ),
    AvatarFrame(
        id = "frame_imperial_dragon",
        name = "Imperial Dragon Aura",
        emoji = "🐉",
        description = "Mythical jade dragon aura frame radiating golden prosperity.",
        gradientColors = listOf(0xFF00E676, 0xFFFFD600, 0xFF00B0FF, 0xFF00E676),
        glowColor = 0xFF00E676,
        frameBadge = "🐉",
        isFree = true,
        requiredLevel = 1
    ),
    AvatarFrame(
        id = "frame_toxic_neon",
        name = "Toxic Acid Glow",
        emoji = "☣️",
        description = "Vibrant electric toxic biohazard aura frame with high contrast glow.",
        gradientColors = listOf(0xFF76FF03, 0xFF00E5FF, 0xFFC6FF00, 0xFF76FF03),
        glowColor = 0xFF76FF03,
        frameBadge = "☣️",
        isFree = true,
        requiredLevel = 1
    )
)

fun getFrameById(frameId: String?): AvatarFrame? {
    if (frameId.isNullOrBlank()) return null
    return DefaultAvatarFrames.find { it.id == frameId }
}

@Composable
fun AvatarWithFrame(
    avatarUrl: String,
    frameId: String? = null,
    size: Dp = 54.dp,
    isSpeaking: Boolean = false,
    isHost: Boolean = false,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val frame = getFrameById(frameId) ?: DefaultAvatarFrames[0]

    val infiniteTransition = rememberInfiniteTransition(label = "frame_anim")
    
    // Rotating gradient angle for dynamic live shine
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Speaking pulse animation
    val speakingScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking) 1.14f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaking"
    )

    val frameColors = frame.gradientColors.map { Color(it) }
    val glowColor = Color(frame.glowColor)

    Box(
        modifier = modifier
            .size(size)
            .scale(if (isSpeaking) speakingScale else 1f),
        contentAlignment = Alignment.Center
    ) {
        // Outer Speaking Ripple Glow if speaking
        if (isSpeaking) {
            Box(
                modifier = Modifier
                    .size(size * 1.25f)
                    .clip(CircleShape)
                    .background(glowColor.copy(alpha = 0.28f))
            )
        }

        // Animated ID Frame Gradient Ring
        Box(
            modifier = Modifier
                .size(size)
                .rotate(rotationAngle)
                .clip(CircleShape)
                .background(Brush.sweepGradient(frameColors))
                .padding(3.dp)
        )

        // Inner Avatar Image DP
        AppImage(
            model = avatarUrl,
            contentDescription = contentDescription ?: "Avatar DP",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size - 6.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color(0xFF1E293B), CircleShape)
        )

        // Frame Top Badge Icon (e.g. 👑, ⚡, 🔥, 🐉)
        if (frame.frameBadge.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size((size * 0.38f).coerceAtLeast(16.dp))
                    .clip(CircleShape)
                    .background(Color(0xDD0F172A))
                    .border(1.dp, glowColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = frame.frameBadge,
                    fontSize = (size.value * 0.22f).coerceAtLeast(9f).sp
                )
            }
        }
    }
}
