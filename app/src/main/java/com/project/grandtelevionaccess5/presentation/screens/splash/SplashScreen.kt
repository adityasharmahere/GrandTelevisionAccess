package com.project.grandtelevionaccess5.presentation.screens.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import kotlinx.coroutines.delay

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2500)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0F)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alphaAnim.value)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "GTA ",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "V",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF4CAF50) // Classic GTA Green accent
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "GRAND TELEVISION ACCESS",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB0B0B0)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "â˜… â˜… â˜… â˜… â˜…  A 5-Star Binge Experience",
                fontSize = 14.sp,
                color = Color(0xFFFFD700)
            )
        }
    }
}
