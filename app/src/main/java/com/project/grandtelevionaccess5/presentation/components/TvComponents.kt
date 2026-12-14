package com.project.grandtelevionaccess5.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.local.WatchProgressEntity
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvTopNavigationBar(
    activeTab: String,
    activeProfile: ProfileEntity?,
    hazeState: HazeState? = null,
    onNavigateHome: () -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateMyList: () -> Unit,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
    navFocusRequester: FocusRequester? = null,
    downFocusRequester: FocusRequester? = null,
    switchOnTabFocus: Boolean = false
) {
    var currentTimeText by remember { mutableStateOf(formatClock()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeText = formatClock()
            delay(15_000L)
        }
    }

    val avatarColor = remember(activeProfile?.avatarColorHex) {
        try {
            Color(android.graphics.Color.parseColor(activeProfile?.avatarColorHex ?: "#8B5CF6"))
        } catch (_: Exception) {
            GtaViolet
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Brand Monogram Glass Pill
        Row(
            modifier = Modifier
                .liquidGlassSurface(
                    hazeState = hazeState,
                    shape = CircleShape,
                    style = LiquidGlassPresets.navPillStyle,
                    cornerRadius = 50.dp
                )
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(GtaCyan, GtaViolet)
                        )
                    )
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "GTA",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    color = GtaTextPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "V",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = GtaViolet
                )
            }
            Text(
                text = "TV+",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = GtaCyan
            )
        }

        // Center Floating Liquid Glass Tab Dock (tvOS 26 Segmented Pill)
        Row(
            modifier = Modifier
                .liquidGlassSurface(
                    hazeState = hazeState,
                    shape = CircleShape,
                    style = LiquidGlassPresets.navPillStyle,
                    cornerRadius = 50.dp
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            NavGlassTab(
                label = "Home",
                icon = Icons.Rounded.Home,
                isActive = activeTab == "home",
                modifier = Modifier
                    .then(if (navFocusRequester != null && activeTab == "home") Modifier.focusRequester(navFocusRequester) else Modifier)
                    .then(if (downFocusRequester != null) Modifier.focusProperties { down = downFocusRequester } else Modifier),
                onFocused = if (switchOnTabFocus) onNavigateHome else null,
                onClick = onNavigateHome
            )
            NavGlassTab(
                label = "Search & Filters",
                icon = Icons.Rounded.Search,
                isActive = activeTab == "search",
                modifier = Modifier
                    .then(if (navFocusRequester != null && activeTab == "search") Modifier.focusRequester(navFocusRequester) else Modifier)
                    .then(if (downFocusRequester != null) Modifier.focusProperties { down = downFocusRequester } else Modifier),
                onFocused = if (switchOnTabFocus) onNavigateSearch else null,
                onClick = onNavigateSearch
            )
            NavGlassTab(
                label = "My List",
                icon = Icons.Rounded.Bookmark,
                isActive = activeTab == "mylist",
                modifier = Modifier
                    .then(if (navFocusRequester != null && activeTab == "mylist") Modifier.focusRequester(navFocusRequester) else Modifier)
                    .then(if (downFocusRequester != null) Modifier.focusProperties { down = downFocusRequester } else Modifier),
                onFocused = if (switchOnTabFocus) onNavigateMyList else null,
                onClick = onNavigateMyList
            )
        }

        // Right Time + Profile Glass Pill
        var profileFocused by remember { mutableStateOf(false) }
        val profileScale by animateFloatAsState(
            targetValue = if (profileFocused) 1.08f else 1f,
            animationSpec = AppleSpringSpec,
            label = "navProfileScale"
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = CircleShape,
                        style = LiquidGlassPresets.navPillStyle,
                        cornerRadius = 50.dp
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    text = currentTimeText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GtaTextPrimary
                )
            }

            Row(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = profileScale
                        scaleY = profileScale
                    }
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = CircleShape,
                        style = LiquidGlassPresets.navPillStyle,
                        isFocused = profileFocused,
                        accentColor = avatarColor,
                        cornerRadius = 50.dp
                    )
                    .then(if (downFocusRequester != null) Modifier.focusProperties { down = downFocusRequester } else Modifier)
                    .onFocusChanged { profileFocused = it.isFocused }
                    .clickable(onClick = onSwitchProfile)
                    .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(avatarColor, avatarColor.copy(alpha = 0.65f))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (activeProfile?.name ?: "G").take(1).uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
                Text(
                    text = activeProfile?.name ?: "Guest",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GtaTextPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = "Switch Profile",
                    tint = GtaTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun NavGlassTab(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onFocused: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = AppleSpringSpec,
        label = "navTabScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color(0xF2FFFFFF)
            isActive -> Color.White.copy(alpha = 0.22f)
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "navTabBg"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color(0xFF06090F)
            isActive -> Color.White
            else -> Color(0xFFE2E8F0)
        },
        animationSpec = tween(200),
        label = "navTabText"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .then(
                if (isActive && !isFocused) {
                    Modifier.border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.65f), GtaViolet.copy(alpha = 0.45f))
                        ),
                        shape = CircleShape
                    )
                } else Modifier
            )
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive && !isFocused) GtaCyan else textColor,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isActive || isFocused) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvMediaPosterCard(
    media: TmdbMediaDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    onFocused: (() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = AppleSpringSpec,
        label = "posterScale"
    )

    Box(
        modifier = modifier
            .width(176.dp)
            .height(264.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                hazeState = hazeState,
                shape = RoundedCornerShape(18.dp),
                isFocused = isFocused,
                accentColor = if (media.resolvedMediaType == "tv") GtaCyan else GtaViolet,
                cornerRadius = 18.dp
            )
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = media.fullPosterUrl,
            contentDescription = media.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Seamless bottom dark vignette for crisp Apple-grade title readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x2204060A),
                            Color(0xE804060A)
                        ),
                        startY = 180f
                    )
                )
        )

        // Top-Left Frosted Type Capsule
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(CircleShape)
                .background(Color(0x7806090F), CircleShape)
                .border(0.9.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = if (media.resolvedMediaType == "tv") "SERIES" else "FILM",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = if (media.resolvedMediaType == "tv") GtaCyan else GtaGreen
            )
        }

        // Top-Right Frosted Rating Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(CircleShape)
                .background(Color(0x7806090F), CircleShape)
                .border(0.9.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = GtaGold,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = String.format(Locale.US, "%.1f", media.voteAverage),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Bottom Title + Year
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = media.displayTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${media.displayYear} • 4K HDR",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = GtaTextSecondary
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvContinueWatchingCard(
    progress: WatchProgressEntity,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val remainingSec = ((progress.durationMs - progress.positionMs).coerceAtLeast(0L)) / 1000L

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = AppleSpringSpec,
        label = "cwScale"
    )

    Box(
        modifier = Modifier
            .width(284.dp)
            .height(166.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                hazeState = null,
                shape = RoundedCornerShape(20.dp),
                isFocused = isFocused,
                accentColor = GtaGold,
                cornerRadius = 20.dp
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = progress.backdropUrl,
            contentDescription = progress.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x2204060A), Color(0xEE04060A))
                    )
                )
        )

        // Centered Frosted Liquid Glass Play Emblem
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-12).dp)
                .size(50.dp)
                .clip(CircleShape)
                .background(
                    if (isFocused) Color.White else Color(0x66FFFFFF),
                    CircleShape
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.9f), Color.White.copy(alpha = 0.3f))
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Resume",
                tint = Color(0xFF06090F),
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = progress.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${remainingSec}s remaining • Resume",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = GtaGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.progressFraction)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(GtaViolet, GtaCyan)
                            )
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GlassSectionTitle(
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    color = GtaTextPrimary
                )
                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GtaViolet.copy(alpha = 0.22f), CircleShape)
                            .border(0.9.dp, GtaCyan.copy(alpha = 0.65f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = GtaCyan
                        )
                    }
                }
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = GtaTextSecondary
                )
            }
        }
    }
}

private fun formatClock(): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
}
