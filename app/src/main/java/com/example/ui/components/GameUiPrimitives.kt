package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile 3D glossy casual-game button with top specular sheen, darker 3D bottom lip,
 * and spring press-bounce animation.
 */
@Composable
fun GlossyGameButton(
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp,
    lipHeight: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "glossy_btn_scale"
    )
    val effectiveTop = if (enabled) topColor else Color(0xFFBDB6AE)
    val effectiveBottom = if (enabled) bottomColor else Color(0xFF9E968D)
    val effectiveLip = if (enabled) lipColor else Color(0xFF7D766F)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(pressScale)
            .shadow(if (pressed) 2.dp else 6.dp, shape)
            .clip(shape)
            .background(effectiveLip)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(bottom = if (pressed) 1.dp else lipHeight)
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(effectiveTop, effectiveBottom)))
                .border(1.5.dp, Color.White.copy(alpha = if (enabled) 0.55f else 0.25f), shape)
        ) {
            // Top glossy specular highlight band
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
                    ),
                    topLeft = Offset(size.width * 0.06f, 2f),
                    size = Size(size.width * 0.88f, size.height * 0.44f),
                    cornerRadius = CornerRadius(size.height * 0.35f)
                )
            }
            Box(
                modifier = Modifier.padding(contentPadding),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    }
}

data class BurstEffect(
    val id: Long,
    val normX: Float,
    val normY: Float,
    val primaryColor: Color,
    val createdAtMs: Long
)

/**
 * Lightweight 60fps Canvas starburst particle fireworks overlay for merges, spawns, and renovations.
 */
@Composable
fun StarburstParticleOverlay(
    bursts: List<BurstEffect>,
    modifier: Modifier = Modifier
) {
    if (bursts.isEmpty()) return

    var frameTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(bursts.size) {
        while (true) {
            withFrameNanos {
                frameTimeMs = System.currentTimeMillis()
            }
        }
    }

    Canvas(modifier = modifier) {
        val durationMs = 750f
        bursts.forEach { burst ->
            val age = (frameTimeMs - burst.createdAtMs).coerceAtLeast(0L)
            if (age > durationMs) return@forEach
            val t = age / durationMs
            val alpha = (1f - t).coerceIn(0f, 1f)
            val originX = burst.normX * size.width
            val originY = burst.normY * size.height

            // Expanding golden shockwave ring
            val ringRadius = (18f + t * 95f)
            drawCircle(
                color = burst.primaryColor.copy(alpha = alpha * 0.55f),
                radius = ringRadius,
                center = Offset(originX, originY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = (5f * alpha).coerceAtLeast(1f))
            )

            // 14 radial sparkles + stars
            val count = 14
            for (i in 0 until count) {
                val angle = (2.0 * PI * i / count) + (burst.id % 7) * 0.2
                val speed = if (i % 2 == 0) 115f else 72f
                val dist = speed * t * (1.2f - 0.35f * t)
                val gravity = 65f * t * t
                val px = originX + (cos(angle) * dist).toFloat()
                val py = originY + (sin(angle) * dist).toFloat() + gravity
                val pSize = ((if (i % 2 == 0) 9f else 6f) * (1f - t * 0.6f)).coerceAtLeast(2f)
                val pColor = if (i % 3 == 0) Color.White else burst.primaryColor

                if (i % 2 == 0) {
                    // 4-point diamond sparkle star
                    val star = Path().apply {
                        moveTo(px, py - pSize)
                        lineTo(px + pSize * 0.35f, py - pSize * 0.35f)
                        lineTo(px + pSize, py)
                        lineTo(px + pSize * 0.35f, py + pSize * 0.35f)
                        lineTo(px, py + pSize)
                        lineTo(px - pSize * 0.35f, py + pSize * 0.35f)
                        lineTo(px - pSize, py)
                        lineTo(px - pSize * 0.35f, py - pSize * 0.35f)
                        close()
                    }
                    drawPath(star, color = pColor.copy(alpha = alpha))
                } else {
                    drawCircle(
                        color = pColor.copy(alpha = alpha),
                        radius = pSize * 0.55f,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}
