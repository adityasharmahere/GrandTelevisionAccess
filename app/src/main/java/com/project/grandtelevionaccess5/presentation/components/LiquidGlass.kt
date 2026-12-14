package com.project.grandtelevionaccess5.presentation.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.cos
import kotlin.math.sin

object LiquidGlassPresets {
    // True iOS 26 / tvOS 26 Crystal-Clear Liquid Glass Styles (high blur, luminous tint)
    val navPillStyle = HazeStyle(
        backgroundColor = Color(0xFF0A0F1D),
        tints = listOf(
            HazeTint(Color(0x2A0E1528)),
            HazeTint(Color(0x28FFFFFF))
        ),
        blurRadius = 32.dp,
        noiseFactor = 0.04f
    )

    val crystalGlassStyle = HazeStyle(
        backgroundColor = Color(0xFF0E1526),
        tints = listOf(
            HazeTint(Color(0x24FFFFFF)),
            HazeTint(Color(0x2E0A1020))
        ),
        blurRadius = 26.dp,
        noiseFactor = 0.035f
    )

    val cardGlassStyle = HazeStyle(
        backgroundColor = Color(0xFF0B1120),
        tints = listOf(
            HazeTint(Color(0x360C1426)),
            HazeTint(Color(0x1EFFFFFF))
        ),
        blurRadius = 28.dp,
        noiseFactor = 0.04f
    )

    val modalGlassStyle = HazeStyle(
        backgroundColor = Color(0xFF090E1A),
        tints = listOf(
            HazeTint(Color(0x5A0A1020)),
            HazeTint(Color(0x24FFFFFF))
        ),
        blurRadius = 38.dp,
        noiseFactor = 0.05f
    )
}

val AppleSpringSpec = spring<Float>(
    dampingRatio = 0.64f,
    stiffness = 380f
)

/**
 * True iOS 26 / tvOS 26 Liquid Glass Modifier:
 * 1. Real-time hardware backdrop blur via Haze (when hazeState is provided)
 * 2. Curved glass dome meniscus (top catchlight + bottom caustic bounce)
 * 3. AGSL Fresnel refraction sheen (API 33+)
 * 4. Dual-layer bevel rim (outer prismatic specular + inner dark refraction groove)
 * 5. Focus-reactive outer ambient halo & animated light sweep
 */
fun Modifier.liquidGlassSurface(
    hazeState: HazeState? = null,
    shape: Shape = RoundedCornerShape(22.dp),
    style: HazeStyle = LiquidGlassPresets.crystalGlassStyle,
    isFocused: Boolean = false,
    isSelected: Boolean = false,
    accentColor: Color = GtaViolet,
    cornerRadius: Dp = 22.dp,
    glassTint: Color = Color.Transparent
): Modifier = composed {
    val focusProgress by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "glassFocusProgress"
    )
    val sheenSweep by animateFloatAsState(
        targetValue = if (isFocused) 1.35f else -0.45f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "glassSheenSweep"
    )

    val lensShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimeShader(
                """
                uniform float2 resolution;
                uniform float focus;
                half4 main(float2 fragCoord) {
                    float2 uv = fragCoord / max(resolution, float2(1.0));
                    // Curved liquid glass dome catchlight (top arc + subtle bottom caustic)
                    float topArc = smoothstep(0.42, 0.0, uv.y) * (1.0 - abs(uv.x - 0.5) * 0.65);
                    float bottomBounce = smoothstep(0.72, 1.0, uv.y) * (1.0 - abs(uv.x - 0.5) * 0.9);
                    // Edge Fresnel glass thickness
                    float edgeX = smoothstep(0.08, 0.0, min(uv.x, 1.0 - uv.x));
                    float edgeY = smoothstep(0.14, 0.0, min(uv.y, 1.0 - uv.y));
                    float fresnel = max(edgeX * 0.45, edgeY * 0.75);
                    float alpha = topArc * (0.20 + 0.12 * focus) + bottomBounce * (0.10 + 0.08 * focus) + fresnel * (0.12 + 0.10 * focus);
                    return half4(0.92, 0.96, 1.0, clamp(alpha, 0.0, 0.45));
                }
                """.trimIndent()
            )
        } else null
    }

    val hazeOrFallback = if (hazeState != null) {
        Modifier.hazeEffect(state = hazeState, style = style)
    } else {
        Modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x4DFFFFFF),
                    Color(0x1EFFFFFF),
                    Color(0x380A1020)
                )
            ),
            shape = shape
        )
    }

    this
        // Outer glow halo ONLY when focused (never bleeds inside translucent glass)
        .drawBehind {
            if (focusProgress > 0.02f) {
                val r = cornerRadius.toPx()
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.28f * focusProgress),
                    topLeft = Offset(-3.dp.toPx(), -3.dp.toPx()),
                    size = Size(size.width + 6.dp.toPx(), size.height + 6.dp.toPx()),
                    cornerRadius = CornerRadius(r + 3.dp.toPx(), r + 3.dp.toPx()),
                    style = Stroke(width = 5.dp.toPx())
                )
            }
        }
        .clip(shape)
        .then(hazeOrFallback)
        .drawWithContent {
            val r = cornerRadius.toPx()

            // Optional semantic tint wash
            if (glassTint != Color.Transparent) {
                drawRoundRect(
                    color = glassTint,
                    cornerRadius = CornerRadius(r, r)
                )
            }

            // AGSL Curved Glass Dome + Fresnel Refraction OR Compose fallback meniscus
            if (lensShader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lensShader.setFloatUniform("resolution", size.width, size.height)
                lensShader.setFloatUniform("focus", focusProgress)
                drawRoundRect(
                    brush = ShaderBrush(lensShader),
                    cornerRadius = CornerRadius(r, r)
                )
            } else {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.28f + 0.10f * focusProgress),
                        0.35f to Color.White.copy(alpha = 0.05f),
                        0.75f to Color.Transparent,
                        1.0f to Color.White.copy(alpha = 0.14f)
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }

            drawContent()

            // Focus-triggered diagonal specular sheen sweep
            if (focusProgress > 0.01f && sheenSweep > -0.35f && sheenSweep < 1.3f) {
                val startX = size.width * (sheenSweep - 0.35f)
                val endX = size.width * (sheenSweep + 0.22f)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.24f * focusProgress),
                            Color.Transparent
                        ),
                        start = Offset(startX, 0f),
                        end = Offset(endX, size.height)
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }

            // Inner dark bevel groove for physical glass depth
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size((size.width - 2.dp.toPx()).coerceAtLeast(1f), (size.height - 2.dp.toPx()).coerceAtLeast(1f)),
                cornerRadius = CornerRadius((r - 1.dp.toPx()).coerceAtLeast(0f), (r - 1.dp.toPx()).coerceAtLeast(0f)),
                style = Stroke(width = 1.dp.toPx())
            )

            // Outer Prismatic Specular Rim (white -> accent -> cyan)
            val rimStrokePx = (1.15f + 1.45f * focusProgress).dp.toPx()
            val topLeftRim = when {
                isFocused -> Color.White.copy(alpha = 0.96f)
                isSelected -> accentColor.copy(alpha = 0.88f)
                else -> Color.White.copy(alpha = 0.56f)
            }
            val midRim = when {
                isFocused -> accentColor.copy(alpha = 0.80f)
                isSelected -> Color.White.copy(alpha = 0.36f)
                else -> Color.White.copy(alpha = 0.14f)
            }
            val bottomRightRim = when {
                isFocused -> GtaCyan.copy(alpha = 0.88f)
                isSelected -> accentColor.copy(alpha = 0.60f)
                else -> Color.White.copy(alpha = 0.38f)
            }

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(topLeftRim, midRim, bottomRightRim),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                ),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = rimStrokePx)
            )
        }
}

/**
 * TV Remote & Touch Unified Liquid Glass Capsule Pill Button.
 * Uses ONLY .clickable (no duplicate .focusable()) so D-Pad Center / Enter triggers reliably 100% of the time!
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun LiquidGlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    leadingIcon: ImageVector? = null,
    isPrimary: Boolean = false,
    isSelected: Boolean = false,
    accentColor: Color = GtaViolet,
    fontSize: TextUnit = 14.sp,
    horizontalPadding: Dp = 20.dp,
    verticalPadding: Dp = 11.dp
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = AppleSpringSpec,
        label = "pillScale"
    )

    val tintOverlay by animateColorAsState(
        targetValue = when {
            isPrimary && isFocused -> Color(0xF2FFFFFF)
            isPrimary -> Color(0xDDF1F5F9)
            isFocused -> Color.White.copy(alpha = 0.20f)
            isSelected -> accentColor.copy(alpha = 0.26f)
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "pillTint"
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            isPrimary -> Color(0xFF06090F)
            isFocused -> Color.White
            isSelected -> Color.White
            else -> Color(0xFFF1F5F9)
        },
        animationSpec = tween(200),
        label = "pillContent"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                hazeState = hazeState,
                shape = CircleShape,
                style = LiquidGlassPresets.crystalGlassStyle,
                isFocused = isFocused,
                isSelected = isSelected || isPrimary,
                accentColor = if (isPrimary) GtaCyan else accentColor,
                cornerRadius = 50.dp,
                glassTint = tintOverlay
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (isSelected && !isPrimary && !isFocused) accentColor else contentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = if (isPrimary || isSelected || isFocused) FontWeight.Bold else FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Ambient breathing Rexomi Sunset & Aurora Mesh Backdrop.
 */
@Composable
fun AmbientAuroraBackdrop(
    modifier: Modifier = Modifier,
    primaryOrb: Color = GtaViolet,
    secondaryOrb: Color = GtaCyan,
    tertiaryOrb: Color = GtaMagenta
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aurora")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraPhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        val w = size.width
        val h = size.height

        val orb1Center = Offset(
            x = w * (0.20f + 0.08f * cos(phase)),
            y = h * (0.22f + 0.07f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryOrb.copy(alpha = 0.22f), Color.Transparent),
                center = orb1Center,
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = w * (0.78f + 0.07f * sin(phase * 0.8f)),
            y = h * (0.30f + 0.09f * cos(phase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryOrb.copy(alpha = 0.18f), Color.Transparent),
                center = orb2Center,
                radius = w * 0.44f
            ),
            radius = w * 0.44f,
            center = orb2Center
        )

        val orb3Center = Offset(
            x = w * (0.50f + 0.10f * cos(phase * 0.5f + 1.2f)),
            y = h * (0.85f + 0.06f * sin(phase * 0.5f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiaryOrb.copy(alpha = 0.14f), Color.Transparent),
                center = orb3Center,
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = orb3Center
        )
    }
}
