package com.kingfebri.febriai.ui.chat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kingfebri.febriai.ui.theme.FebriThemeExtras

fun cardShapeForTheme(is3D: Boolean, radius: Dp = 20.dp): Shape {
    return if (is3D) {
        CutCornerShape(
            topStart = 8.dp,
            topEnd = 18.dp,
            bottomEnd = 8.dp,
            bottomStart = 18.dp
        )
    } else {
        RoundedCornerShape(radius)
    }
}

fun Modifier.depth3DHighlight(extras: FebriThemeExtras): Modifier {
    if (!extras.is3D) return this
    return this.drawWithContent {
        drawContent()
        // Garis kilau bevel atas tipis untuk efek kedalaman 3D tanpa blur
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    extras.depthHighlightColor,
                    extras.gradientStart.copy(alpha = 0.45f),
                    Color.Transparent
                )
            ),
            start = Offset(12f, 1.5f),
            end = Offset(size.width - 12f, 1.5f),
            strokeWidth = 2.2f
        )
        // Bayangan tipis sisi bawah agar kartu terasa terangkat
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    extras.accent.copy(alpha = 0.30f),
                    Color.Transparent
                )
            ),
            start = Offset(20f, size.height - 1.5f),
            end = Offset(size.width - 20f, size.height - 1.5f),
            strokeWidth = 2f
        )
    }
}

@Composable
fun PerspectiveGridBackdrop(
    extras: FebriThemeExtras,
    modifier: Modifier = Modifier
) {
    if (!extras.is3D) return

    val transition = rememberInfiniteTransition(label = "grid_3d")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grid_drift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.56f
        val vanishX = w * 0.5f

        // Cahaya cakrawala tipis
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    extras.gradientStart.copy(alpha = 0.14f),
                    extras.accent.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                startY = horizonY - h * 0.14f,
                endY = horizonY + h * 0.22f
            )
        )

        // Garis cakrawala utama
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    extras.gradientStart.copy(alpha = 0.45f),
                    extras.accent.copy(alpha = 0.55f),
                    extras.gradientStart.copy(alpha = 0.45f),
                    Color.Transparent
                )
            ),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 2f
        )

        // Garis vertikal perspektif menuju titik hilang
        val rayCount = 12
        for (i in -rayCount..rayCount) {
            val spread = i / rayCount.toFloat()
            val bottomX = vanishX + spread * w * 1.45f
            val alpha = (1f - kotlin.math.abs(spread) * 0.65f).coerceIn(0.18f, 1f)
            drawLine(
                color = extras.gridColor.copy(alpha = extras.gridColor.alpha * alpha),
                start = Offset(vanishX, horizonY),
                end = Offset(bottomX, h),
                strokeWidth = 1.4f
            )
        }

        // Garis horizontal perspektif bergerak halus ke arah pengguna
        val rowCount = 9
        for (r in 0 until rowCount) {
            val linearProgress = ((r + drift) / rowCount.toFloat()).coerceIn(0f, 1f)
            // Kurva kuadratik memberi kesan perspektif 3D yang nyata
            val depthT = linearProgress * linearProgress
            val y = horizonY + (h - horizonY) * depthT
            val rowAlpha = (0.12f + depthT * 0.88f).coerceIn(0f, 1f)
            drawLine(
                color = extras.gridColor.copy(alpha = extras.gridColor.alpha * rowAlpha),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.1f + depthT * 0.9f
            )
        }
    }
}

@Composable
fun FloatingLogoFrame(
    extras: FebriThemeExtras,
    size: Dp,
    cornerRadius: Dp,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current.density
    val transition = rememberInfiniteTransition(label = "logo_float")
    val tilt by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_tilt"
    )

    val containerSize = size + 64.dp
    Box(
        modifier = Modifier
            .size(containerSize)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            extras.logoGlowColor,
                            extras.accent.copy(alpha = if (extras.isNeon) 0.16f else 0.06f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = this.size.minDimension / 2f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (extras.is3D) {
            // Lapisan kedalaman 3D ringan di belakang logo (tanpa blur)
            val plateShape = RoundedCornerShape(cornerRadius)
            Box(
                modifier = Modifier
                    .size(size)
                    .offset(x = (tilt * 4f).dp, y = 7.dp)
                    .graphicsLayer {
                        cameraDistance = 12f * density
                        rotationX = 12f
                        rotationY = tilt * 10f
                        alpha = 0.55f
                    }
                    .clip(plateShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(extras.gradientStart, extras.accent)
                        )
                    )
            )
        }

        Box(
            modifier = Modifier.graphicsLayer {
                if (extras.is3D) {
                    cameraDistance = 12f * density
                    rotationX = 5f + tilt * 3f
                    rotationY = tilt * 8f
                    translationY = tilt * 5f
                }
            },
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
