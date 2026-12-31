package com.quienesmasprobable.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CountdownOverlay(
    countdownValue: Int?,
    accentColor: Color,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = countdownValue != null,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(180))
    ) {
        val current = countdownValue ?: return@AnimatedVisibility
        val scale = remember(current) { Animatable(0.5f) }
        val sweep = remember(current) { Animatable(360f) }

        LaunchedEffect(current) {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        LaunchedEffect(current) {
            if (current > 0) {
                sweep.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 740, easing = FastOutSlowInEasing)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .scale(scale.value),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            style = Stroke(width = 12.dp.toPx())
                        )
                        if (current > 0) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(accentColor, Color.White, accentColor)
                                ),
                                startAngle = -90f,
                                sweepAngle = sweep.value,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                        } else {
                            drawCircle(
                                color = accentColor,
                                style = Stroke(width = 14.dp.toPx())
                            )
                        }
                    }

                    Text(
                        text = if (current > 0) current.toString() else "👉",
                        fontSize = if (current > 0) 92.sp else 78.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = if (current > 0) "Prepárate…" else "¡A señalar!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (current > 0) Color.White.copy(alpha = 0.9f) else accentColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Toca en cualquier parte para cerrar",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
        }
    }
}
