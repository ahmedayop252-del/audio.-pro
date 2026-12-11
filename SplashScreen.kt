package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.SoundwaveVisualizer
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.EmeraldBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
  val strings = LocalStrings.current
  val scale = remember { Animatable(0.72f) }
  val alpha = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    launch {
      scale.animateTo(
        targetValue = 1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessLow
        )
      )
    }
    launch {
      alpha.animateTo(1f, animationSpec = tween(450, easing = FastOutSlowInEasing))
    }
    delay(1600L)
    onSplashFinished()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(
            Color(0xFF062917),
            Color(0xFF020C07),
            Color(0xFF010101)
          )
        )
      )
      .testTag("splash_screen")
  ) {
    // Centered App Logo
    Box(
      modifier = Modifier
        .align(Alignment.Center)
        .scale(scale.value)
        .alpha(alpha.value),
      contentAlignment = Alignment.Center
    ) {
      Box(
        modifier = Modifier
          .size(264.dp)
          .background(
            Brush.radialGradient(
              colors = listOf(
                EmeraldBright.copy(alpha = 0.28f),
                EmeraldBright.copy(alpha = 0.08f),
                Color.Transparent
              )
            )
          )
      )
      Image(
        painter = painterResource(id = R.drawable.ic_audio_pro_emblem),
        contentDescription = strings.appName,
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .size(220.dp)
          .clip(RoundedCornerShape(46.dp))
          .testTag("splash_logo_image")
      )
    }

    // Subtle animated soundwave & tagline anchored at bottom
    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .navigationBarsPadding()
        .padding(horizontal = 32.dp, vertical = 36.dp)
        .alpha(alpha.value),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      SoundwaveVisualizer(
        isAnimating = true,
        barCount = 24,
        barColor = EmeraldBright,
        modifier = Modifier
          .fillMaxWidth(0.55f)
          .height(30.dp)
      )
      Spacer(Modifier.height(14.dp))
      Text(
        text = strings.tagline,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium,
        color = Color(0xFFA7C4B5)
      )
    }
  }
}
