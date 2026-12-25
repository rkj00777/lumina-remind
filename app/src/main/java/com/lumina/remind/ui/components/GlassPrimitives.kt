package com.lumina.remind.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumina.remind.ui.theme.LuminaColors

@Composable
fun AuroraMeshBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "aurora_mesh")
    val drift1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift1"
    )
    val drift2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift2"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(LuminaColors.DeepObsidian)
    ) {
        val w = size.width
        val h = size.height

        // Top-left cyan/indigo aurora orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x4038BDF8),
                    Color(0x1438BDF8),
                    Color.Transparent
                ),
                center = Offset(w * (0.15f + 0.12f * drift1), h * (0.12f + 0.08f * drift2)),
                radius = w * 0.72f
            ),
            center = Offset(w * (0.15f + 0.12f * drift1), h * (0.12f + 0.08f * drift2)),
            radius = w * 0.72f
        )

        // Mid-right cosmic violet orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x3CA78BFA),
                    Color(0x12A78BFA),
                    Color.Transparent
                ),
                center = Offset(w * (0.88f - 0.14f * drift2), h * (0.38f + 0.1f * drift1)),
                radius = w * 0.68f
            ),
            center = Offset(w * (0.88f - 0.14f * drift2), h * (0.38f + 0.1f * drift1)),
            radius = w * 0.68f
        )

        // Lower-left warm rose/amber orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x30F472B6),
                    Color(0x14FBBF24),
                    Color.Transparent
                ),
                center = Offset(w * (0.22f + 0.15f * drift2), h * (0.78f - 0.08f * drift1)),
                radius = w * 0.65f
            ),
            center = Offset(w * (0.22f + 0.15f * drift2), h * (0.78f - 0.08f * drift1)),
            radius = w * 0.65f
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    accentGlow: Color = Color.Transparent,
    strong: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            if (strong) Color(0x2EFFFFFF) else Color(0x1FFFFFFF),
            if (strong) Color(0x18FFFFFF) else Color(0x0DFFFFFF),
            if (accentGlow != Color.Transparent) accentGlow.copy(alpha = 0.08f) else Color(0x08FFFFFF)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            if (accentGlow != Color.Transparent) accentGlow.copy(alpha = 0.45f) else LuminaColors.GlassBorderTop,
            LuminaColors.GlassBorderBottom
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassChip(
    selected: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chip_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.24f) else Color(0x14FFFFFF),
        animationSpec = tween(220),
        label = "chip_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.75f) else Color(0x29FFFFFF),
        animationSpec = tween(220),
        label = "chip_border"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun GlowingOrbFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fab_scale"
    )

    val pulseTransition = rememberInfiniteTransition(label = "orb_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        LuminaColors.TaskCyan.copy(alpha = glowAlpha),
                        LuminaColors.FutureViolet.copy(alpha = glowAlpha + 0.15f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0x99FFFFFF), Color(0x26FFFFFF))
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}
