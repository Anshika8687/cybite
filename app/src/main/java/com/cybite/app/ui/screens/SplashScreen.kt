package com.cybite.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.ui.components.CybiteLogo
import com.cybite.app.ui.theme.CybiteBlush
import com.cybite.app.ui.theme.CybiteBlush2
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.ui.theme.CybiteRedDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.5f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(700)) }
        launch {
            logoScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch { progress.animateTo(1f, tween(2400, easing = LinearEasing)) }
        delay(900)
        textAlpha.animateTo(1f, tween(600))
        delay(1300)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CybiteBlush, Color.White, CybiteBlush2)))
    ) {
        // decorative waves
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val topBlob = Path().apply {
                moveTo(w * 0.55f, 0f)
                cubicTo(w * 0.75f, h * 0.06f, w * 0.9f, h * 0.02f, w, h * 0.10f)
                lineTo(w, 0f)
                close()
            }
            drawPath(topBlob, Brush.horizontalGradient(listOf(CybiteRedDark, CybiteRed)))

            val red = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.30f, h * 0.74f, w * 0.60f, h * 0.96f, w, h * 0.84f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(red, Brush.horizontalGradient(listOf(CybiteRedDark, CybiteRed)))

            val black = Path().apply {
                moveTo(0f, h * 0.90f)
                cubicTo(w * 0.35f, h * 0.83f, w * 0.65f, h * 1.02f, w, h * 0.93f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(black, Color(0xFF111111))
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.scale(logoScale.value).alpha(logoAlpha.value)) {
                CybiteLogo(markSize = 96.dp, showTagline = false)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Shop Smart. Live Better",
                color = CybiteRed,
                fontSize = 15.sp,
                modifier = Modifier.alpha(textAlpha.value)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier.width(140.dp).height(4.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(10.dp))
            Text("Loading your world...", color = Color.White, fontSize = 12.sp)
        }
    }
}