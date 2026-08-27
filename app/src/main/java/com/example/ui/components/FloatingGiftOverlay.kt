package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GiftEvent
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.NeonCyan

@Composable
fun FloatingGiftOverlay(
    giftEvent: GiftEvent?,
    modifier: Modifier = Modifier
) {
    if (giftEvent == null) return

    var animateTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(giftEvent) {
        animateTrigger = true
    }

    val scale by animateFloatAsState(
        targetValue = if (animateTrigger) 1.15f else 0.4f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "gift_scale"
    )

    val offsetY by animateFloatAsState(
        targetValue = if (animateTrigger) -30f else 80f,
        animationSpec = tween(durationMillis = 2400, easing = LinearOutSlowInEasing),
        label = "gift_offset"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = animateTrigger,
            enter = fadeIn(tween(300)) + scaleIn(tween(300)),
            exit = fadeOut(tween(500)) + scaleOut(tween(500))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(y = offsetY.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xF01E1B4B),
                                Color(0xEE312E81),
                                Color(0xF50F172A)
                            )
                        )
                    )
                    .border(2.dp, Brush.linearGradient(listOf(GoldenYellow, NeonCyan, Color(0xFFFF1744))), RoundedCornerShape(24.dp))
                    .shadow(24.dp)
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                // Sender -> Victim Banner with Avatar Frames
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Sender
                    AvatarWithFrame(
                        avatarUrl = giftEvent.sender.avatarUrl,
                        frameId = giftEvent.sender.equippedFrameId,
                        size = 38.dp,
                        contentDescription = giftEvent.sender.name
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = giftEvent.sender.name,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "👉", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))

                    if (giftEvent.victim != null) {
                        AvatarWithFrame(
                            avatarUrl = giftEvent.victim.avatarUrl,
                            frameId = giftEvent.victim.equippedFrameId,
                            size = 38.dp,
                            contentDescription = giftEvent.victim.name
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = giftEvent.victim.name,
                            color = GoldenYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = "🌟 Whole Room",
                            color = GoldenYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Giant Animated Gift Emoji
                Text(
                    text = giftEvent.gift.emoji,
                    fontSize = 68.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = giftEvent.gift.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    ),
                    color = Color.White
                )

                Text(
                    text = "🎉 REALTIME GIFT BROADCAST 🎉",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ),
                    color = GoldenYellow
                )
            }
        }
    }
}
