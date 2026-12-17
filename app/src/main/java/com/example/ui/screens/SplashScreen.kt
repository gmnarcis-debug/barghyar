package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
  var targetProgress by remember { mutableFloatStateOf(0f) }
  val animatedProgress by
    animateFloatAsState(
      targetValue = targetProgress,
      animationSpec = tween(durationMillis = 1900, easing = LinearEasing),
      label = "splash_progress",
    )

  var logoVisible by remember { mutableFloatStateOf(0f) }
  val logoScale by
    animateFloatAsState(
      targetValue = if (logoVisible > 0f) 1f else 0.8f,
      animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
      label = "logo_scale",
    )
  val logoAlpha by
    animateFloatAsState(
      targetValue = logoVisible,
      animationSpec = tween(durationMillis = 650),
      label = "logo_alpha",
    )

  val infinite = rememberInfiniteTransition(label = "pulse")
  val pulse by
    infinite.animateFloat(
      initialValue = 0.85f,
      targetValue = 1.2f,
      animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "pulse_ring",
    )

  // اسپلش ۲ ثانیه است و با لمس صفحه هم می‌شود از آن گذشت
  LaunchedEffect(Unit) {
    logoVisible = 1f
    targetProgress = 1f
    delay(2000L)
    onFinished()
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(NavyDeep, Color(0xFF0D1A30), Color(0xFF080E1A))))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onFinished() }
        .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val step = 44.dp.toPx()
      val gridColor = Color(0x1000E5FF)
      var x = 0f
      while (x < size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
      }
      var y = 0f
      while (y < size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
      }
      val center = Offset(size.width / 2f, size.height * 0.40f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(AmberVolt.copy(alpha = 0.26f), Color.Transparent),
            center = center,
            radius = 160.dp.toPx() * pulse,
          ),
        radius = 160.dp.toPx() * pulse,
        center = center,
      )
      drawCircle(
        color = CyanElectric.copy(alpha = 0.22f),
        radius = 90.dp.toPx() * pulse,
        center = center,
        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
      )
    }

    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        color = NavyElevated.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(1.dp, CyanElectric.copy(alpha = 0.3f), RoundedCornerShape(50)),
      ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.OfflineBolt, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.offline_badge),
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFE0F7FA),
          )
        }
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(logoScale).alpha(logoAlpha)) {
        Box(
          modifier = Modifier.size(136.dp).clip(CircleShape).border(3.dp, AmberVolt, CircleShape).background(NavyDeep),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.fillMaxSize().clip(CircleShape),
            contentScale = ContentScale.Crop,
          )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.displayLarge,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.app_subtitle),
          style = MaterialTheme.typography.titleMedium,
          color = AmberVolt,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "طراحی، اجرا و عیب‌یابی مدارهای برق از مبتدی تا حرفه‌ای",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFB6C6DC),
          textAlign = TextAlign.Center,
        )
      }

      Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        LinearProgressIndicator(
          progress = { animatedProgress },
          modifier = Modifier.fillMaxWidth(0.62f).height(5.dp).clip(RoundedCornerShape(50)),
          color = AmberVolt,
          trackColor = NavyElevated,
          strokeCap = StrokeCap.Round,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "توسعه‌دهنده: ${stringResource(R.string.dev_team_name)}",
          style = MaterialTheme.typography.labelLarge,
          color = Color(0xFFE4ECF7),
        )
        Text(
          text = "مدیریت: ${stringResource(R.string.manager_name)}",
          style = MaterialTheme.typography.bodySmall,
          color = CyanElectric.copy(alpha = 0.85f),
        )
      }
    }
  }
}
