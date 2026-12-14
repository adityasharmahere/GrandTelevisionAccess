package com.project.grandtelevionaccess5.presentation.screens.splash

import android.view.KeyEvent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.project.grandtelevionaccess5.R
import com.project.grandtelevionaccess5.presentation.theme.GtaBlack
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    var revealed by remember { mutableStateOf(false) }
    var dismissed by remember { mutableStateOf(false) }
    val skipFocus = remember { FocusRequester() }

    val fadeAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "splashFade"
    )
    val kenBurnsScale by animateFloatAsState(
        targetValue = if (revealed) 1.05f else 1.0f,
        animationSpec = tween(durationMillis = 3500, easing = FastOutSlowInEasing),
        label = "splashZoom"
    )

    fun finishOnce() {
        if (!dismissed) {
            dismissed = true
            onSplashFinished()
        }
    }

    LaunchedEffect(Unit) {
        revealed = true
        runCatching { skipFocus.requestFocus() }
        delay(3000)
        finishOnce()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
            .focusRequester(skipFocus)
            .onPreviewKeyEvent {
                if (it.nativeKeyEvent.action == KeyEvent.ACTION_DOWN &&
                    (it.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
                        it.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ENTER)
                ) {
                    finishOnce()
                    true
                } else false
            }
            .clickable { finishOnce() }
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash_rexomi_gtav),
            contentDescription = "GTA V - Grand Television Access 5",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = fadeAlpha
                    scaleX = kenBurnsScale
                    scaleY = kenBurnsScale
                }
        )

        // Subtle atmospheric edge vignette framing the animated splash artwork
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x2204060A),
                            Color.Transparent,
                            Color(0x4404060A)
                        )
                    )
                )
        )
    }
}
