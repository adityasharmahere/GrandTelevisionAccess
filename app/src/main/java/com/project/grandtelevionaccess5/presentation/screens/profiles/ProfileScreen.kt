package com.project.grandtelevionaccess5.presentation.screens.profiles

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.presentation.components.*
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfileScreen(
    profiles: List<ProfileEntity>,
    onProfileSelected: (ProfileEntity) -> Unit,
    onCreateProfile: (name: String, colorHex: String, tagline: String) -> Unit,
    onDeleteProfile: (ProfileEntity) -> Unit
) {
    val hazeState = rememberHazeState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var manageMode by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState),
            contentAlignment = Alignment.Center
        ) {
            AmbientAuroraBackdrop(
                primaryOrb = GtaViolet,
                secondaryOrb = GtaMagenta,
                tertiaryOrb = GtaGold
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 36.dp, vertical = 28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .liquidGlassSurface(
                            hazeState = null,
                            shape = CircleShape,
                            accentColor = GtaViolet,
                            cornerRadius = 50.dp
                        )
                        .padding(horizontal = 18.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = GtaGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "REXOMI  •  GTA V CHARACTER SELECT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        color = GtaTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (manageMode) "Select Fighter to Remove" else "Choose Your Player",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.6).sp,
                    color = GtaTextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (manageMode) {
                        "Use TV Remote D-Pad & OK to delete a profile"
                    } else {
                        "Use TV Remote D-Pad & OK to enter 4K Liquid Glass Cinema"
                    },
                    fontSize = 14.sp,
                    color = GtaTextSecondary
                )

                Spacer(modifier = Modifier.height(32.dp))

                val firstProfileFocus = remember { FocusRequester() }
                LaunchedEffect(profiles.size, showCreateDialog) {
                    if (profiles.isNotEmpty() && !showCreateDialog) {
                        runCatching { firstProfileFocus.requestFocus() }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    items(profiles.size) { idx ->
                        val profile = profiles[idx]
                        val rankTag = when (idx) {
                            0 -> "LVL 99"
                            1 -> "ACE 5★"
                            2 -> "PRO"
                            else -> "VIP"
                        }
                        CircularBrawlerProfileCard(
                            profile = profile,
                            rankTag = rankTag,
                            manageMode = manageMode,
                            hazeState = null,
                            modifier = if (idx == 0) Modifier.focusRequester(firstProfileFocus) else Modifier,
                            onClick = {
                                if (manageMode) {
                                    onDeleteProfile(profile)
                                } else {
                                    onProfileSelected(profile)
                                }
                            }
                        )
                    }

                    item {
                        CircularAddProfileCard(onClick = { showCreateDialog = true })
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                if (profiles.size > 1) {
                    LiquidGlassPillButton(
                        text = if (manageMode) "Done Managing" else "Manage Squad",
                        leadingIcon = if (manageMode) Icons.Rounded.Check else Icons.Rounded.Tune,
                        isSelected = manageMode,
                        accentColor = if (manageMode) GtaCrimson else GtaViolet,
                        onClick = { manageMode = !manageMode }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showCreateDialog,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                CreateProfileGlassModal(
                    hazeState = hazeState,
                    onDismiss = { showCreateDialog = false },
                    onSave = { name, color, tagline ->
                        onCreateProfile(name, color, tagline)
                        showCreateDialog = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CircularBrawlerProfileCard(
    profile: ProfileEntity,
    rankTag: String,
    manageMode: Boolean,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val avatarColor = remember(profile.avatarColorHex) {
        try {
            Color(android.graphics.Color.parseColor(profile.avatarColorHex))
        } catch (_: Exception) {
            GtaViolet
        }
    }
    val activeAccent = if (manageMode) GtaCrimson else avatarColor

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.13f else 1f,
        animationSpec = AppleSpringSpec,
        label = "brawlerScale"
    )

    val ringSpin = rememberInfiniteTransition(label = "ringSpin")
    val ringAngle by ringSpin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAngle"
    )

    Column(
        modifier = modifier
            .width(182.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circular Gamified Medallion Orb
        Box(
            modifier = Modifier.size(168.dp),
            contentAlignment = Alignment.Center
        ) {
            // Rotating Brawl-Style Energy Ring + Soft Unclipped Radial Glow on Focus
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxR = size.minDimension / 2f
                val ringR = maxR - 12.dp.toPx()
                if (isFocused) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                activeAccent.copy(alpha = 0.48f),
                                activeAccent.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxR
                        ),
                        radius = maxR
                    )
                }

                rotate(degrees = if (isFocused) ringAngle else 0f) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = if (isFocused) {
                                listOf(Color.White, activeAccent, GtaGold, GtaCyan, Color.White)
                            } else {
                                listOf(
                                    Color.White.copy(alpha = 0.55f),
                                    activeAccent.copy(alpha = 0.45f),
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.55f)
                                )
                            }
                        ),
                        radius = ringR,
                        style = Stroke(width = if (isFocused) 4.dp.toPx() else 2.dp.toPx())
                    )
                }
            }

            // Inner Liquid Glass Medallion Sphere
            Box(
                modifier = Modifier
                    .size(134.dp)
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = CircleShape,
                        style = LiquidGlassPresets.crystalGlassStyle,
                        isFocused = isFocused,
                        accentColor = activeAccent,
                        cornerRadius = 100.dp,
                        glassTint = activeAccent.copy(alpha = if (isFocused) 0.42f else 0.25f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Glossy top-arc glass dome highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .fillMaxHeight(0.42f)
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.42f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Text(
                    text = profile.name.take(1).uppercase(),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            // Floating Gamified Rank Pill overlapping top-right arc
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 4.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (manageMode) listOf(GtaCrimson, GtaMagenta)
                            else listOf(GtaGold, Color(0xFFF59E0B))
                        ),
                        CircleShape
                    )
                    .border(1.5.dp, Color.White, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = if (manageMode) Icons.Rounded.Delete else Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = if (manageMode) "DEL" else rankTag,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Floating Liquid Glass Nameplate Pill
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(
                    hazeState = hazeState,
                    shape = RoundedCornerShape(18.dp),
                    style = LiquidGlassPresets.crystalGlassStyle,
                    isFocused = isFocused,
                    accentColor = activeAccent,
                    cornerRadius = 18.dp
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = profile.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = when {
                    manageMode -> "PRESS OK TO REMOVE"
                    isFocused -> "PRESS OK TO PLAY"
                    else -> profile.tagline
                },
                fontSize = 10.sp,
                fontWeight = if (isFocused || manageMode) FontWeight.ExtraBold else FontWeight.Medium,
                letterSpacing = if (isFocused || manageMode) 0.8.sp else 0.sp,
                color = when {
                    manageMode -> GtaCrimson
                    isFocused -> GtaGold
                    else -> GtaTextSecondary
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CircularAddProfileCard(onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.13f else 1f,
        animationSpec = AppleSpringSpec,
        label = "addProfileScale"
    )

    Column(
        modifier = Modifier
            .width(182.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(168.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = (size.minDimension / 2f) - 12.dp.toPx()
                drawCircle(
                    color = if (isFocused) GtaCyan else Color.White.copy(alpha = 0.35f),
                    radius = radius,
                    style = Stroke(
                        width = if (isFocused) 3.dp.toPx() else 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                    )
                )
            }

            Box(
                modifier = Modifier
                    .size(134.dp)
                    .liquidGlassSurface(
                        hazeState = null,
                        shape = CircleShape,
                        isFocused = isFocused,
                        accentColor = GtaCyan,
                        cornerRadius = 100.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Profile",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(
                    hazeState = null,
                    shape = RoundedCornerShape(18.dp),
                    isFocused = isFocused,
                    accentColor = GtaCyan,
                    cornerRadius = 18.dp
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Recruit Player",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isFocused) "PRESS OK TO CREATE" else "Add New Profile",
                fontSize = 10.sp,
                fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isFocused) GtaCyan else GtaTextSecondary
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CreateProfileGlassModal(
    hazeState: HazeState,
    onDismiss: () -> Unit,
    onSave: (name: String, colorHex: String, tagline: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#8B5CF6") }
    val presetNames = listOf("Rajorshi", "Aditya", "Kavitha", "Kiran", "Leeladri")
    val colorOptions = listOf("#8B5CF6", "#EC4899", "#38BDF8", "#34D399", "#FBBF24", "#F97316")
    val firstPresetFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { firstPresetFocus.requestFocus() }
    }

    Column(
        modifier = Modifier
            .width(620.dp)
            .liquidGlassSurface(
                hazeState = hazeState,
                shape = RoundedCornerShape(30.dp),
                style = LiquidGlassPresets.modalGlassStyle,
                isFocused = true,
                accentColor = Color(android.graphics.Color.parseColor(selectedColor)),
                cornerRadius = 30.dp
            )
            .padding(34.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Recruit New Player",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = GtaTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pick a preset with TV Remote or type your custom handle",
            fontSize = 13.sp,
            color = GtaTextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.09f))
                .border(1.2.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            if (name.isEmpty()) {
                Text(
                    text = "Enter player name or choose below...",
                    color = GtaTextSecondary,
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                textStyle = TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(GtaCyan),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presetNames.forEachIndexed { index, preset ->
                LiquidGlassPillButton(
                    text = preset,
                    isSelected = name == preset,
                    fontSize = 12.sp,
                    horizontalPadding = 14.dp,
                    verticalPadding = 8.dp,
                    modifier = if (index == 0) Modifier.focusRequester(firstPresetFocus) else Modifier,
                    onClick = { name = preset }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(text = "Medallion Aura Color", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GtaTextSecondary)
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            colorOptions.forEach { hex ->
                val parsed = Color(android.graphics.Color.parseColor(hex))
                var swatchFocused by remember { mutableStateOf(false) }
                val swatchScale by animateFloatAsState(
                    targetValue = if (swatchFocused) 1.22f else 1f,
                    animationSpec = AppleSpringSpec,
                    label = "swatchScale"
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer {
                            scaleX = swatchScale
                            scaleY = swatchScale
                        }
                        .clip(CircleShape)
                        .background(parsed, CircleShape)
                        .border(
                            width = if (selectedColor == hex || swatchFocused) 3.dp else 1.dp,
                            color = if (selectedColor == hex || swatchFocused) Color.White else Color.White.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                        .onFocusChanged { swatchFocused = it.isFocused }
                        .clickable { selectedColor = hex },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedColor == hex) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LiquidGlassPillButton(
                text = "Save Player",
                leadingIcon = Icons.Rounded.Check,
                isPrimary = true,
                onClick = { if (name.isNotBlank()) onSave(name, selectedColor, "VIP Binger") }
            )
            LiquidGlassPillButton(
                text = "Cancel",
                leadingIcon = Icons.Rounded.Close,
                onClick = onDismiss
            )
        }
    }
}
