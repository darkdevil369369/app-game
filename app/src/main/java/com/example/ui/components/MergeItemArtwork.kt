package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HarborCatalog
import com.example.model.MergeChain
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EnergySky
import com.example.ui.theme.EspressoWood
import com.example.ui.theme.GemAmethyst
import com.example.ui.theme.HarborTeal
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WhitePure

@Composable
fun MergeItemArtwork(
    itemId: String,
    modifier: Modifier = Modifier,
    isCobwebbed: Boolean = false,
    isBubble: Boolean = false,
    showTierBadge: Boolean = true,
    iconPadding: Dp = 3.dp
) {
    val def = HarborCatalog.itemById[itemId] ?: return

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(iconPadding)
        ) {
            drawGlossyGameItem(itemId = itemId, cobwebbed = isCobwebbed)
            if (isCobwebbed) {
                drawCobwebSilkOverlay()
            }
            if (isBubble) {
                drawIridescentBubbleOverlay()
            }
        }

        if (def.isGenerator && !isCobwebbed && !isBubble) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF54C8FF), EnergySky)))
                    .border(1.5.dp, WhitePure, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = WhitePure,
                    modifier = Modifier.size(12.dp)
                )
            }
        } else if (showTierBadge && !def.isGenerator) {
            val badgeBg = when (def.chain) {
                MergeChain.COFFEE -> Color(0xFF5D3422)
                MergeChain.BAKERY -> SunsetCoral
                MergeChain.SEAFOOD -> HarborTeal
                MergeChain.GENERATOR -> EnergySky
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(1.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isBubble) GemAmethyst else badgeBg)
                    .border(1.dp, WhitePure.copy(alpha = 0.9f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 4.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = if (def.tier == def.maxTier) "★" else "${def.tier}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (def.tier == def.maxTier) CoinGold else WhitePure
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawGlossyGameItem(itemId: String, cobwebbed: Boolean) {
    val a = if (cobwebbed) 0.54f else 1f
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val outline = Color(0xFF3A1E14)
    val strokeW = (w * 0.036f).coerceAtLeast(1.5f)

    // Soft ambient shadow under every piece
    drawOval(
        color = Color(0x3828150E),
        topLeft = Offset(w * 0.14f, h * 0.80f),
        size = Size(w * 0.72f, h * 0.15f)
    )

    when (itemId) {
        // =================== GENERATORS ===================
        "gen_coffee" -> {
            // Retro Italian Teal & Brass Espresso Machine
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF2BC2CE), Color(0xFF0A6670))),
                topLeft = Offset(w * 0.12f, h * 0.14f),
                size = Size(w * 0.76f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.16f),
                alpha = a
            )
            drawRoundRect(
                color = outline,
                topLeft = Offset(w * 0.12f, h * 0.14f),
                size = Size(w * 0.76f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.16f),
                style = Stroke(strokeW),
                alpha = a
            )
            // Golden brass top crown + pressure dial
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFFFE580), Color(0xFFD99A26))),
                topLeft = Offset(w * 0.18f, h * 0.10f),
                size = Size(w * 0.64f, h * 0.16f),
                cornerRadius = CornerRadius(w * 0.08f),
                alpha = a
            )
            drawCircle(Color(0xFFFFFAF0), w * 0.09f, Offset(cx, h * 0.34f), alpha = a)
            drawCircle(outline, w * 0.09f, Offset(cx, h * 0.34f), style = Stroke(strokeW * 0.8f), alpha = a)
            drawLine(Color(0xFFD63447), Offset(cx, h * 0.34f), Offset(cx + w * 0.05f, h * 0.30f), strokeWidth = strokeW, cap = StrokeCap.Round, alpha = a)
            // Espresso bay + steaming mini white cup
            drawRoundRect(Color(0xFF2B1810), Offset(w * 0.22f, h * 0.47f), Size(w * 0.56f, h * 0.34f), CornerRadius(w * 0.08f), alpha = a)
            drawRoundRect(Color(0xFFFFF8EE), Offset(w * 0.34f, h * 0.58f), Size(w * 0.32f, h * 0.20f), CornerRadius(w * 0.06f), alpha = a)
            drawLine(Color(0xFFB56E3A), Offset(cx, h * 0.47f), Offset(cx, h * 0.59f), strokeWidth = strokeW * 1.1f, alpha = a)
        }

        "gen_bakery" -> {
            // Tuscan Brick Hearth Oven with Glowing Fire
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFE67753), Color(0xFFA83E24))),
                topLeft = Offset(w * 0.10f, h * 0.20f),
                size = Size(w * 0.80f, h * 0.66f),
                cornerRadius = CornerRadius(w * 0.24f),
                alpha = a
            )
            drawRoundRect(
                color = outline,
                topLeft = Offset(w * 0.10f, h * 0.20f),
                size = Size(w * 0.80f, h * 0.66f),
                cornerRadius = CornerRadius(w * 0.24f),
                style = Stroke(strokeW),
                alpha = a
            )
            // Chimney cap
            drawRoundRect(Color(0xFF7D2D1A), Offset(w * 0.38f, h * 0.08f), Size(w * 0.24f, h * 0.16f), CornerRadius(w * 0.06f), alpha = a)
            // Glowing hearth opening
            drawRoundRect(
                brush = Brush.radialGradient(listOf(Color(0xFFFFF39C), Color(0xFFFF8826), Color(0xFF5A1B0A))),
                topLeft = Offset(w * 0.22f, h * 0.38f),
                size = Size(w * 0.56f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.26f),
                alpha = a
            )
            // Flame tongues
            val flame = Path().apply {
                moveTo(w * 0.38f, h * 0.76f)
                quadraticTo(w * 0.44f, h * 0.50f, cx, h * 0.54f)
                quadraticTo(w * 0.56f, h * 0.46f, w * 0.62f, h * 0.76f)
                close()
            }
            drawPath(flame, Color(0xFFFFE066), alpha = a)
        }

        "gen_seafood" -> {
            // Wooden Marina Ice Crate packed with crushed ice & lobster
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF47BCE6), Color(0xFF156D99))),
                topLeft = Offset(w * 0.10f, h * 0.26f),
                size = Size(w * 0.80f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.14f),
                alpha = a
            )
            drawRoundRect(
                color = outline,
                topLeft = Offset(w * 0.10f, h * 0.26f),
                size = Size(w * 0.80f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.14f),
                style = Stroke(strokeW),
                alpha = a
            )
            // Sparkling ice bed
            drawOval(Color(0xFFE3F8FF), Offset(w * 0.16f, h * 0.14f), Size(w * 0.68f, h * 0.26f), alpha = a)
            // Bright coral prawn peeking out
            drawCircle(Color(0xFFFF644E), w * 0.13f, Offset(w * 0.44f, h * 0.24f), alpha = a)
            drawCircle(Color(0xFFFF8866), w * 0.10f, Offset(w * 0.60f, h * 0.26f), alpha = a)
            // Horizontal crate slats
            drawLine(Color(0xFF9DE6FF), Offset(w * 0.16f, h * 0.48f), Offset(w * 0.84f, h * 0.48f), strokeWidth = strokeW * 1.2f, alpha = a)
            drawLine(Color(0xFF9DE6FF), Offset(w * 0.16f, h * 0.66f), Offset(w * 0.84f, h * 0.66f), strokeWidth = strokeW * 1.2f, alpha = a)
        }

        // =================== COFFEE BAR CHAIN ===================
        "coffee_1" -> {
            // Glossy Roasted Espresso Beans with golden specular shine
            drawOval(Brush.radialGradient(listOf(Color(0xFF9C5E3B), Color(0xFF4E2716))), Offset(w * 0.16f, h * 0.28f), Size(w * 0.38f, h * 0.48f), alpha = a)
            drawOval(outline, Offset(w * 0.16f, h * 0.28f), Size(w * 0.38f, h * 0.48f), style = Stroke(strokeW), alpha = a)
            drawOval(Brush.radialGradient(listOf(Color(0xFFB36F46), Color(0xFF5D311C))), Offset(w * 0.46f, h * 0.20f), Size(w * 0.38f, h * 0.48f), alpha = a)
            drawOval(outline, Offset(w * 0.46f, h * 0.20f), Size(w * 0.38f, h * 0.48f), style = Stroke(strokeW), alpha = a)
            // Curved bean creases + shine
            drawLine(Color(0xFF281209), Offset(w * 0.35f, h * 0.34f), Offset(w * 0.35f, h * 0.70f), strokeWidth = strokeW, cap = StrokeCap.Round, alpha = a)
            drawLine(Color(0xFF281209), Offset(w * 0.65f, h * 0.26f), Offset(w * 0.65f, h * 0.62f), strokeWidth = strokeW, cap = StrokeCap.Round, alpha = a)
            drawCircle(Color(0x99FFF4E0), w * 0.05f, Offset(w * 0.56f, h * 0.32f), alpha = a)
        }

        "coffee_2" -> {
            // Steaming Ceramic Espresso Cup & Saucer
            drawOval(Color(0xFFEBD7C0), Offset(w * 0.12f, h * 0.64f), Size(w * 0.76f, h * 0.20f), alpha = a)
            drawOval(outline, Offset(w * 0.12f, h * 0.64f), Size(w * 0.76f, h * 0.20f), style = Stroke(strokeW * 0.85f), alpha = a)
            // Handle
            drawCircle(Color(0xFFFFFAF2), w * 0.11f, Offset(w * 0.74f, h * 0.52f), style = Stroke(w * 0.09f), alpha = a)
            // Cup body
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEEDCC8))), Offset(w * 0.22f, h * 0.34f), Size(w * 0.50f, h * 0.40f), CornerRadius(w * 0.16f), alpha = a)
            drawRoundRect(outline, Offset(w * 0.22f, h * 0.34f), Size(w * 0.50f, h * 0.40f), CornerRadius(w * 0.16f), style = Stroke(strokeW), alpha = a)
            // Crema top
            drawOval(Color(0xFF7A4122), Offset(w * 0.25f, h * 0.31f), Size(w * 0.44f, h * 0.14f), alpha = a)
            drawSteamWisp(cx - w * 0.07f, h * 0.26f, w, a)
            drawSteamWisp(cx + w * 0.08f, h * 0.24f, w, a)
        }

        "coffee_3" -> {
            // Coastal Teal Velvet Latte with Heart Foam Art
            drawOval(Color(0xFF0E7C86), Offset(w * 0.10f, h * 0.66f), Size(w * 0.80f, h * 0.19f), alpha = a)
            drawCircle(Color(0xFF28A4AF), w * 0.12f, Offset(w * 0.77f, h * 0.50f), style = Stroke(w * 0.09f), alpha = a)
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF3CC2CC), Color(0xFF0D717A))), Offset(w * 0.18f, h * 0.28f), Size(w * 0.56f, h * 0.48f), CornerRadius(w * 0.18f), alpha = a)
            drawRoundRect(outline, Offset(w * 0.18f, h * 0.28f), Size(w * 0.56f, h * 0.48f), CornerRadius(w * 0.18f), style = Stroke(strokeW), alpha = a)
            drawOval(Color(0xFFC9874E), Offset(w * 0.21f, h * 0.25f), Size(w * 0.50f, h * 0.16f), alpha = a)
            // Latte heart foam
            drawCircle(Color(0xFFFFFBF4), w * 0.07f, Offset(w * 0.42f, h * 0.32f), alpha = a)
            drawCircle(Color(0xFFFFFBF4), w * 0.07f, Offset(w * 0.50f, h * 0.32f), alpha = a)
            drawSteamWisp(cx, h * 0.20f, w, a)
        }

        "coffee_4" -> {
            // Layered Iced Caramel Macchiato with Teal Straw & Whipped Dome
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF5E6), Color(0xFFE39E56), Color(0xFF6B351A))),
                topLeft = Offset(w * 0.24f, h * 0.24f),
                size = Size(w * 0.52f, h * 0.60f),
                cornerRadius = CornerRadius(w * 0.14f),
                alpha = a
            )
            drawRoundRect(outline, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.60f), CornerRadius(w * 0.14f), style = Stroke(strokeW), alpha = a)
            // Ice cubes
            drawRoundRect(Color(0xAAFFFFFF), Offset(w * 0.31f, h * 0.42f), Size(w * 0.15f, h * 0.14f), CornerRadius(4f), alpha = a)
            drawRoundRect(Color(0xAAFFFFFF), Offset(w * 0.52f, h * 0.48f), Size(w * 0.15f, h * 0.14f), CornerRadius(4f), alpha = a)
            // Striped straw + dome lid
            drawLine(Color(0xFF0E7C86), Offset(w * 0.64f, h * 0.08f), Offset(w * 0.54f, h * 0.38f), strokeWidth = w * 0.08f, cap = StrokeCap.Round, alpha = a)
            drawOval(Color(0xFFFFFAF2), Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.16f), alpha = a)
        }

        "coffee_5" -> {
            // Sunset Whipped Mocha Frappe with Caramel Drizzle & Cherry
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF07B56), Color(0xFF9C4B2C), Color(0xFF431E12))),
                topLeft = Offset(w * 0.22f, h * 0.34f),
                size = Size(w * 0.56f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.16f),
                alpha = a
            )
            drawRoundRect(outline, Offset(w * 0.22f, h * 0.34f), Size(w * 0.56f, h * 0.50f), CornerRadius(w * 0.16f), style = Stroke(strokeW), alpha = a)
            // Tall whipped cream swirl
            drawCircle(Color(0xFFFFFBF4), w * 0.22f, Offset(cx, h * 0.32f), alpha = a)
            drawCircle(Color(0xFFFFFBF4), w * 0.15f, Offset(cx, h * 0.21f), alpha = a)
            drawCircle(Color(0xFFE63946), w * 0.08f, Offset(cx, h * 0.14f), alpha = a)
            drawCircle(Color(0xCCFFFFFF), w * 0.03f, Offset(cx - w * 0.03f, h * 0.12f), alpha = a)
        }

        "coffee_6" -> {
            // Royal Gold Leaf Cold Brew Carafe (Max Tier!)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF1A8), Color(0xFFF5B700), Color(0xFFB57800))),
                topLeft = Offset(w * 0.20f, h * 0.18f),
                size = Size(w * 0.60f, h * 0.66f),
                cornerRadius = CornerRadius(w * 0.24f),
                alpha = a
            )
            drawRoundRect(outline, Offset(w * 0.20f, h * 0.18f), Size(w * 0.60f, h * 0.66f), CornerRadius(w * 0.24f), style = Stroke(strokeW), alpha = a)
            drawRoundRect(Color(0xFF3A1D12), Offset(w * 0.29f, h * 0.34f), Size(w * 0.42f, h * 0.38f), CornerRadius(w * 0.12f), alpha = a)
            // Golden crown sparkle
            drawCircle(Color(0xFFFFE57F), w * 0.12f, Offset(cx, h * 0.14f), alpha = a)
            drawCircle(Color.White, w * 0.05f, Offset(w * 0.35f, h * 0.28f), alpha = a)
        }

        // =================== BAKERY OVEN CHAIN ===================
        "bakery_1" -> {
            // Tied Artisan Flour Sack with Wheat Emblem
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF4E3), Color(0xFFDFC4A0))),
                topLeft = Offset(w * 0.20f, h * 0.26f),
                size = Size(w * 0.60f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.22f),
                alpha = a
            )
            drawRoundRect(outline, Offset(w * 0.20f, h * 0.26f), Size(w * 0.60f, h * 0.58f), CornerRadius(w * 0.22f), style = Stroke(strokeW), alpha = a)
            drawOval(Color(0xFFF3E0C6), Offset(w * 0.28f, h * 0.14f), Size(w * 0.44f, h * 0.18f), alpha = a)
            drawLine(Color(0xFFE86A4A), Offset(w * 0.26f, h * 0.31f), Offset(w * 0.74f, h * 0.31f), strokeWidth = strokeW * 1.6f, cap = StrokeCap.Round, alpha = a)
            drawCircle(Color(0xFFF5B700), w * 0.11f, Offset(cx, h * 0.56f), alpha = a)
        }

        "bakery_2" -> {
            // Flaky Golden Butter Croissant (layered crescent silhouette!)
            drawOval(Brush.verticalGradient(listOf(Color(0xFFFFDC8A), Color(0xFFD97E1E))), Offset(w * 0.10f, h * 0.32f), Size(w * 0.80f, h * 0.44f), alpha = a)
            drawOval(outline, Offset(w * 0.10f, h * 0.32f), Size(w * 0.80f, h * 0.44f), style = Stroke(strokeW), alpha = a)
            // Center puff & golden folds
            drawOval(Brush.verticalGradient(listOf(Color(0xFFFFEAAD), Color(0xFFE8932C))), Offset(w * 0.28f, h * 0.24f), Size(w * 0.44f, h * 0.50f), alpha = a)
            drawOval(outline, Offset(w * 0.28f, h * 0.24f), Size(w * 0.44f, h * 0.50f), style = Stroke(strokeW * 0.9f), alpha = a)
            drawOval(Color(0xAAFFF8E0), Offset(w * 0.38f, h * 0.30f), Size(w * 0.22f, h * 0.10f), alpha = a)
        }

        "bakery_3" -> {
            // Bakery Wild-Berry Muffin in Pleated Liner
            val cup = Path().apply {
                moveTo(w * 0.22f, h * 0.50f)
                lineTo(w * 0.78f, h * 0.50f)
                lineTo(w * 0.70f, h * 0.84f)
                lineTo(w * 0.30f, h * 0.84f)
                close()
            }
            drawPath(cup, Color(0xFF0E7C86), alpha = a)
            drawPath(cup, outline, style = Stroke(strokeW, join = StrokeJoin.Round), alpha = a)
            // Fluffy dome top
            drawOval(Brush.verticalGradient(listOf(Color(0xFFFFD485), Color(0xFFD98B38))), Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.42f), alpha = a)
            drawOval(outline, Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.42f), style = Stroke(strokeW), alpha = a)
            // Juicy blueberries
            drawCircle(Color(0xFF423696), w * 0.065f, Offset(w * 0.36f, h * 0.36f), alpha = a)
            drawCircle(Color(0xFF423696), w * 0.065f, Offset(w * 0.60f, h * 0.34f), alpha = a)
            drawCircle(Color(0xFF423696), w * 0.055f, Offset(w * 0.49f, h * 0.44f), alpha = a)
        }

        "bakery_4" -> {
            // Strawberry Frosted Sprinkle Donut
            drawCircle(Color(0xFFE5A45C), w * 0.36f, Offset(cx, h * 0.52f), alpha = a)
            drawCircle(outline, w * 0.36f, Offset(cx, h * 0.52f), style = Stroke(strokeW), alpha = a)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8BB5), Color(0xFFFF4D8D))), w * 0.31f, Offset(cx, h * 0.50f), alpha = a)
            drawCircle(Color(0xFFFAF2E4), w * 0.11f, Offset(cx, h * 0.51f), alpha = a)
            drawCircle(outline, w * 0.11f, Offset(cx, h * 0.51f), style = Stroke(strokeW * 0.8f), alpha = a)
            // Rainbow sprinkles
            drawLine(Color(0xFFFFE57F), Offset(w * 0.32f, h * 0.35f), Offset(w * 0.39f, h * 0.32f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round, alpha = a)
            drawLine(Color(0xFF6CE5E8), Offset(w * 0.60f, h * 0.34f), Offset(w * 0.68f, h * 0.39f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round, alpha = a)
            drawLine(Color.White, Offset(w * 0.56f, h * 0.68f), Offset(w * 0.65f, h * 0.66f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round, alpha = a)
        }

        "bakery_5" -> {
            // Layered Berry Shortcake Slice with Strawberry Crown
            val slice = Path().apply {
                moveTo(w * 0.14f, h * 0.78f)
                lineTo(w * 0.86f, h * 0.78f)
                lineTo(w * 0.86f, h * 0.38f)
                lineTo(w * 0.22f, h * 0.28f)
                close()
            }
            drawPath(slice, Color(0xFFFFE4B5), alpha = a)
            drawPath(slice, outline, style = Stroke(strokeW, join = StrokeJoin.Round), alpha = a)
            drawLine(Color(0xFFFF5C8A), Offset(w * 0.17f, h * 0.56f), Offset(w * 0.85f, h * 0.58f), strokeWidth = w * 0.09f, alpha = a)
            drawLine(Color.White, Offset(w * 0.19f, h * 0.44f), Offset(w * 0.85f, h * 0.46f), strokeWidth = w * 0.06f, alpha = a)
            drawCircle(Color(0xFFD63447), w * 0.12f, Offset(w * 0.54f, h * 0.22f), alpha = a)
            drawCircle(Color(0xFF2EC4B6), w * 0.05f, Offset(w * 0.54f, h * 0.12f), alpha = a)
        }

        "bakery_6" -> {
            // 3-Tier Luxury Celebration Gala Cake
            drawRoundRect(Color(0xFFFFF8EE), Offset(w * 0.12f, h * 0.58f), Size(w * 0.76f, h * 0.24f), CornerRadius(w * 0.08f), alpha = a)
            drawRoundRect(outline, Offset(w * 0.12f, h * 0.58f), Size(w * 0.76f, h * 0.24f), CornerRadius(w * 0.08f), style = Stroke(strokeW), alpha = a)
            drawRoundRect(Color(0xFFFFC1D9), Offset(w * 0.22f, h * 0.38f), Size(w * 0.56f, h * 0.22f), CornerRadius(w * 0.08f), alpha = a)
            drawRoundRect(outline, Offset(w * 0.22f, h * 0.38f), Size(w * 0.56f, h * 0.22f), CornerRadius(w * 0.08f), style = Stroke(strokeW), alpha = a)
            drawRoundRect(Color(0xFFFFE082), Offset(w * 0.33f, h * 0.20f), Size(w * 0.34f, h * 0.19f), CornerRadius(w * 0.08f), alpha = a)
            drawRoundRect(outline, Offset(w * 0.33f, h * 0.20f), Size(w * 0.34f, h * 0.19f), CornerRadius(w * 0.08f), style = Stroke(strokeW), alpha = a)
            drawCircle(Color(0xFFD63447), w * 0.08f, Offset(cx, h * 0.13f), alpha = a)
        }

        // =================== DOCKSIDE SEAFOOD CHAIN ===================
        "seafood_1" -> {
            // Glossy Coral Harbor Shrimp
            drawArc(
                color = Color(0xFFFF7A6B),
                startAngle = -35f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(w * 0.18f, h * 0.20f),
                size = Size(w * 0.62f, h * 0.58f),
                style = Stroke(width = w * 0.20f, cap = StrokeCap.Round),
                alpha = a
            )
            drawArc(
                color = Color(0xFFFFC2B8),
                startAngle = -20f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(w * 0.21f, h * 0.23f),
                size = Size(w * 0.56f, h * 0.52f),
                style = Stroke(width = w * 0.06f, cap = StrokeCap.Round),
                alpha = a
            )
            drawCircle(outline, w * 0.045f, Offset(w * 0.64f, h * 0.33f), alpha = a)
        }

        "seafood_2" -> {
            // Char-Grilled Garlic Skewers with Lemon & Herbs
            drawLine(Color(0xFF9C6644), Offset(w * 0.14f, h * 0.82f), Offset(w * 0.86f, h * 0.16f), strokeWidth = strokeW * 1.8f, cap = StrokeCap.Round, alpha = a)
            drawCircle(Color(0xFFFF6B4A), w * 0.13f, Offset(w * 0.32f, h * 0.64f), alpha = a)
            drawCircle(outline, w * 0.13f, Offset(w * 0.32f, h * 0.64f), style = Stroke(strokeW * 0.85f), alpha = a)
            drawCircle(Color(0xFFFFE066), w * 0.11f, Offset(w * 0.50f, h * 0.48f), alpha = a)
            drawCircle(Color(0xFFFF6B4A), w * 0.13f, Offset(w * 0.68f, h * 0.32f), alpha = a)
            drawCircle(outline, w * 0.13f, Offset(w * 0.68f, h * 0.32f), style = Stroke(strokeW * 0.85f), alpha = a)
        }

        "seafood_3" -> {
            // Crispy Golden Calamari Rings + Aioli Dip
            drawOval(Color(0xFFF3F8F9), Offset(w * 0.10f, h * 0.30f), Size(w * 0.80f, h * 0.52f), alpha = a)
            drawOval(outline, Offset(w * 0.10f, h * 0.30f), Size(w * 0.80f, h * 0.52f), style = Stroke(strokeW * 0.8f), alpha = a)
            drawCircle(Color(0xFFEBA83A), w * 0.16f, Offset(w * 0.38f, h * 0.54f), style = Stroke(w * 0.11f), alpha = a)
            drawCircle(Color(0xFFF7C85C), w * 0.16f, Offset(w * 0.62f, h * 0.46f), style = Stroke(w * 0.11f), alpha = a)
            drawCircle(Color(0xFF4CAF50), w * 0.08f, Offset(w * 0.50f, h * 0.66f), alpha = a)
        }

        "seafood_4" -> {
            // Seared Citrus Salmon Fillet on Porcelain Dish
            drawOval(Color(0xFFEAF7F8), Offset(w * 0.08f, h * 0.24f), Size(w * 0.84f, h * 0.58f), alpha = a)
            drawOval(outline, Offset(w * 0.08f, h * 0.24f), Size(w * 0.84f, h * 0.58f), style = Stroke(strokeW), alpha = a)
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFFFF8C69), Color(0xFFDF4D36))), Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.34f), CornerRadius(w * 0.12f), alpha = a)
            drawRoundRect(outline, Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.34f), CornerRadius(w * 0.12f), style = Stroke(strokeW * 0.9f), alpha = a)
            drawLine(Color(0xAAFFE3D8), Offset(w * 0.30f, h * 0.38f), Offset(w * 0.40f, h * 0.64f), strokeWidth = strokeW, alpha = a)
            drawLine(Color(0xAAFFE3D8), Offset(w * 0.48f, h * 0.38f), Offset(w * 0.58f, h * 0.64f), strokeWidth = strokeW, alpha = a)
            drawCircle(Color(0xFFFFE156), w * 0.11f, Offset(w * 0.70f, h * 0.40f), alpha = a)
        }

        "seafood_5" -> {
            // Butter-Glazed Whole Lobster
            drawOval(Brush.verticalGradient(listOf(Color(0xFFFF5947), Color(0xFFC42719))), Offset(w * 0.28f, h * 0.22f), Size(w * 0.44f, h * 0.62f), alpha = a)
            drawOval(outline, Offset(w * 0.28f, h * 0.22f), Size(w * 0.44f, h * 0.62f), style = Stroke(strokeW), alpha = a)
            drawCircle(Color(0xFFFF5947), w * 0.13f, Offset(w * 0.22f, h * 0.28f), alpha = a)
            drawCircle(Color(0xFFFF5947), w * 0.13f, Offset(w * 0.78f, h * 0.28f), alpha = a)
            drawCircle(Color(0xFFFFE57F), w * 0.10f, Offset(cx, h * 0.54f), alpha = a)
        }

        else -> {
            // Captain's Golden Seafood Platter (Max Tier!)
            drawOval(Brush.linearGradient(listOf(Color(0xFFFFF0A8), Color(0xFFF5B700))), Offset(w * 0.06f, h * 0.22f), Size(w * 0.88f, h * 0.60f), alpha = a)
            drawOval(outline, Offset(w * 0.06f, h * 0.22f), Size(w * 0.88f, h * 0.60f), style = Stroke(strokeW), alpha = a)
            drawOval(Color(0xFFD93829), Offset(w * 0.24f, h * 0.30f), Size(w * 0.52f, h * 0.36f), alpha = a)
            drawCircle(Color(0xFFFFF8EE), w * 0.10f, Offset(w * 0.28f, h * 0.62f), alpha = a)
            drawCircle(Color(0xFF4CAF50), w * 0.09f, Offset(w * 0.72f, h * 0.60f), alpha = a)
        }
    }
}

private fun DrawScope.drawSteamWisp(x: Float, y: Float, w: Float, alpha: Float) {
    val path = Path().apply {
        moveTo(x, y)
        quadraticTo(x - w * 0.05f, y - w * 0.08f, x + w * 0.02f, y - w * 0.15f)
    }
    drawPath(path, Color(0xCCFFFFFF), style = Stroke(width = (w * 0.04f).coerceAtLeast(1.5f), cap = StrokeCap.Round), alpha = alpha)
}

private fun DrawScope.drawCobwebSilkOverlay() {
    val w = size.width
    val h = size.height
    val webColor = Color(0xD8FFFFFF)
    drawLine(webColor, Offset(0f, 0f), Offset(w, h), strokeWidth = 1.8f)
    drawLine(webColor, Offset(w, 0f), Offset(0f, h), strokeWidth = 1.8f)
    drawLine(webColor, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = 1.4f)
    drawLine(webColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1.4f)
    drawCircle(webColor, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(1.6f))
    drawCircle(webColor, radius = w * 0.44f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(1.3f))
}

private fun DrawScope.drawIridescentBubbleOverlay() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = size.minDimension * 0.49f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x18FFFFFF), Color(0x459B51E0), Color(0x756CE5E8)),
            center = Offset(cx, cy),
            radius = r
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(Color(0xEEFFFFFF), radius = r, center = Offset(cx, cy), style = Stroke(width = 2.6f))
    drawOval(Color(0xCCFFFFFF), topLeft = Offset(cx - r * 0.58f, cy - r * 0.62f), size = Size(r * 0.44f, r * 0.24f))
}
