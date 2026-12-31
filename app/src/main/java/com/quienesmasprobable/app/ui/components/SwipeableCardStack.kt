package com.quienesmasprobable.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quienesmasprobable.app.data.PromptCard
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SwipeableCardStack(
    currentCard: PromptCard,
    upcomingCards: List<PromptCard>,
    accentColor: Color,
    isFavorite: Boolean,
    showDeckBadge: Boolean,
    onSwipedNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val swipeThreshold = screenWidthPx * 0.27f

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Background stacked cards (depth 2 then 1)
        val backCards = upcomingCards.take(2).reversed()
        backCards.forEachIndexed { revIdx, card ->
            val depth = backCards.size - revIdx // 2 = farthest, 1 = just behind top
            val scale = 1f - (depth * 0.055f)
            val translateY = depth * 18f
            val alpha = 1f - (depth * 0.22f)

            PromptCardSurface(
                card = card,
                accentColor = accentColor,
                isFavorite = false,
                showDeckBadge = showDeckBadge,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationY = with(density) { translateY.dp.toPx() }
                        this.alpha = alpha
                    }
            )
        }

        // Foreground interactive card keyed by id so each new card resets cleanly
        key(currentCard.id) {
            val offsetX = remember { Animatable(0f) }
            val offsetY = remember { Animatable(0f) }
            val entryScale = remember { Animatable(0.95f) }
            val scope = rememberCoroutineScope()

            LaunchedEffect(Unit) {
                entryScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }

            val rotation = (offsetX.value / screenWidthPx) * 18f
            val swipeProgress = (abs(offsetX.value) / swipeThreshold).coerceIn(0f, 1f)

            PromptCardSurface(
                card = currentCard,
                accentColor = accentColor,
                isFavorite = isFavorite,
                showDeckBadge = showDeckBadge,
                swipeHintAlpha = swipeProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                    .graphicsLayer {
                        rotationZ = rotation
                        scaleX = entryScale.value
                        scaleY = entryScale.value
                    }
                    .pointerInput(currentCard.id) {
                        detectDragGestures(
                            onDragEnd = {
                                if (abs(offsetX.value) > swipeThreshold) {
                                    val direction = if (offsetX.value >= 0f) 1f else -1f
                                    scope.launch {
                                        offsetX.animateTo(
                                            targetValue = direction * screenWidthPx * 1.45f,
                                            animationSpec = tween(durationMillis = 220)
                                        )
                                        onSwipedNext()
                                    }
                                } else {
                                    scope.launch {
                                        launch {
                                            offsetX.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                        launch {
                                            offsetY.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    offsetX.animateTo(0f, spring())
                                    offsetY.animateTo(0f, spring())
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                    offsetY.snapTo((offsetY.value + dragAmount.y * 0.45f).coerceIn(-120f, 120f))
                                }
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = -screenWidthPx * 1.35f,
                                animationSpec = tween(durationMillis = 230)
                            )
                            onSwipedNext()
                        }
                    }
            )
        }
    }
}

@Composable
private fun PromptCardSurface(
    card: PromptCard,
    accentColor: Color,
    isFavorite: Boolean,
    showDeckBadge: Boolean,
    swipeHintAlpha: Float = 0f,
    modifier: Modifier = Modifier
) {
    val cardBg = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1F1938),
            Color(0xFF141026)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = 24.dp,
                shape = RoundedCornerShape(32.dp),
                ambientColor = accentColor.copy(alpha = 0.4f),
                spotColor = accentColor.copy(alpha = 0.5f)
            )
            .clip(RoundedCornerShape(32.dp))
            .background(cardBg)
            .border(
                width = 1.4.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        accentColor.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.06f)
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(28.dp)
    ) {
        // Subtle glow top right
        Box(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-50).dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f))
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showDeckBadge || card.isCustom) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (card.isCustom) "✍️" else card.deckId.emoji,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (card.isCustom) "Propia" else card.deckId.title,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = accentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = card.deckId.title.uppercase(),
                            color = accentColor.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                    }
                }

                if (isFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Favorita",
                        tint = Color(0xFFFB7185),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Main prompt text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "¿Quién es más probable que…",
                    color = accentColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = card.text,
                    color = Color.White,
                    fontSize = when {
                        card.text.length > 78 -> 24.sp
                        card.text.length > 52 -> 27.sp
                        else -> 30.sp
                    },
                    lineHeight = when {
                        card.text.length > 78 -> 32.sp
                        card.text.length > 52 -> 35.sp
                        else -> 38.sp
                    },
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            // Subtle gesture hint at bottom
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.alpha(0.45f + swipeHintAlpha * 0.5f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Swipe,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (swipeHintAlpha > 0.35f) "¡Suelta para la siguiente!" else "Desliza o toca para pasar",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
