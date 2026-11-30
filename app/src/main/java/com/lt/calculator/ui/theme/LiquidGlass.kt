package com.lt.calculator.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * GPU-friendly Liquid Glass backdrop with ambient neon cyan & electric purple lighting
 * plus optional low-cost floating particle canvas (no expensive RenderEffect blur loops).
 */
@Composable
fun AmbientLightingBackground(
    reducedMotion: Boolean,
    showParticles: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalLtColors.current
    val infinite = rememberInfiniteTransition(label = "ambientLight")
    val phase by if (!reducedMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 6.283185f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
    } else {
        remember { mutableStateOf(0.8f) }
    }

    val particles = remember {
        List(14) { i ->
            Triple(
                (i * 0.137f + 0.08f) % 1f,
                (i * 0.291f + 0.05f) % 1f,
                2.5f + (i % 3) * 1.4f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgPrimary)
            .drawBehind {
                val w = size.width
                val h = size.height
                val cyanCenter = Offset(
                    x = w * (0.22f + 0.08f * cos(phase)),
                    y = h * (0.16f + 0.06f * sin(phase))
                )
                val purpleCenter = Offset(
                    x = w * (0.82f - 0.08f * sin(phase)),
                    y = h * (0.68f + 0.08f * cos(phase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accentCyan.copy(alpha = if (colors.isDark) 0.16f else 0.11f),
                            Color.Transparent
                        ),
                        center = cyanCenter,
                        radius = w * 0.72f
                    ),
                    center = cyanCenter,
                    radius = w * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accentPurple.copy(alpha = if (colors.isDark) 0.15f else 0.09f),
                            Color.Transparent
                        ),
                        center = purpleCenter,
                        radius = w * 0.78f
                    ),
                    center = purpleCenter,
                    radius = w * 0.78f
                )
                if (showParticles && !reducedMotion) {
                    particles.forEachIndexed { idx, (px, py, radius) ->
                        val driftY = ((py + phase / 6.283f * (0.04f + (idx % 3) * 0.015f)) % 1f) * h
                        val driftX = (px + 0.015f * sin(phase + idx)) * w
                        val alpha = if (idx % 2 == 0) 0.22f else 0.15f
                        drawCircle(
                            color = if (idx % 2 == 0) colors.accentCyan.copy(alpha = alpha)
                            else colors.accentPurple.copy(alpha = alpha),
                            radius = radius,
                            center = Offset(driftX, driftY)
                        )
                    }
                }
            },
        content = content
    )
}

@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    glowAccent: Color? = null,
    backgroundColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalLtColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            (glowAccent ?: colors.highlight).copy(alpha = if (colors.isDark) 0.42f else 0.35f),
            colors.glassBorder.copy(alpha = 0.15f),
            colors.accentPurple.copy(alpha = 0.28f)
        )
    )
    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            (backgroundColor ?: colors.glassSurface).copy(alpha = if (colors.isDark) 0.88f else 0.94f),
            (backgroundColor ?: colors.bgSecondary).copy(alpha = if (colors.isDark) 0.78f else 0.88f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun GlassKeySurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    containerColor: Color? = null,
    borderColor: Color? = null,
    reducedMotion: Boolean = false,
    hapticEnabled: Boolean = true,
    onPlaySound: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalLtColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "keyScale"
    )

    val bg = containerColor ?: colors.glassKey
    val border = borderColor ?: colors.glassBorder

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = colors.accentCyan.copy(alpha = 0.45f)),
                onClick = {
                    if (hapticEnabled) {
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    onPlaySound?.invoke()
                    onClick()
                }
            ),
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

@Composable
fun AnimatedLtLogo(
    size: Dp = 76.dp,
    reducedMotion: Boolean = false
) {
    val colors = LocalLtColors.current
    val infinite = rememberInfiniteTransition(label = "ltLogoGlow")
    val pulse by if (!reducedMotion) {
        infinite.animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        remember { mutableStateOf(0.9f) }
    }

    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.44f

        // Outer glowing hexagon
        val hexPath = Path()
        for (i in 0 until 6) {
            val angle = Math.toRadians((60 * i - 30).toDouble())
            val px = cx + r * cos(angle).toFloat()
            val py = cy + r * sin(angle).toFloat()
            if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
        }
        hexPath.close()

        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.accentCyan.copy(alpha = 0.20f * pulse),
                    colors.accentPurple.copy(alpha = 0.20f * pulse)
                )
            )
        )
        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(colors.accentCyan, colors.accentPurple)
            ),
            style = Stroke(width = w * 0.045f, join = StrokeJoin.Round)
        )

        // Stylized 'L' and 'T' monogram
        val ltPath = Path().apply {
            // L
            moveTo(w * 0.30f, h * 0.33f)
            lineTo(w * 0.30f, h * 0.67f)
            lineTo(w * 0.48f, h * 0.67f)
            // T top bar
            moveTo(w * 0.50f, h * 0.36f)
            lineTo(w * 0.73f, h * 0.36f)
            // T stem
            moveTo(w * 0.615f, h * 0.36f)
            lineTo(w * 0.615f, h * 0.67f)
        }
        drawPath(
            path = ltPath,
            brush = Brush.linearGradient(
                colors = listOf(colors.highlight, colors.accentCyan, colors.accentPurple)
            ),
            style = Stroke(
                width = w * 0.068f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun CinematicSplashOverlay(
    reducedMotion: Boolean,
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }
    val colors = LocalLtColors.current

    LaunchedEffect(Unit) {
        delay(if (reducedMotion) 250L else 1150L)
        visible = false
        delay(260L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(260)) + scaleOut(targetScale = 1.06f, animationSpec = tween(260))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            colors.bgSecondary,
                            colors.bgPrimary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                AnimatedLtLogo(size = 108.dp, reducedMotion = reducedMotion)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "LT CALCULATOR",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "SCIENTIFIC ENGINE  •  fx-991X CLASS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                    color = colors.accentCyan
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "LT Tapu Sutradhar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }
    }
}
