package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** کارت استاندارد برنامه: سطح تمیز، حاشیه ظریف، گوشه‌های نرم. */
@Composable
fun AppCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  accent: Color? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(20.dp)
  val borderColor = accent?.copy(alpha = 0.40f) ?: MaterialTheme.colorScheme.outlineVariant
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = shape,
    modifier =
      modifier
        .clip(shape)
        .border(1.dp, borderColor, shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
  ) {
    Column(content = content)
  }
}

/** عنوان بخش با اکشن اختیاری در انتها. */
@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (actionLabel != null && onAction != null) {
      Row(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onAction).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

/** آیکون داخل مربع رنگی نرم. */
@Composable
fun IconBadge(
  icon: ImageVector,
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  contentDescription: String? = null,
) {
  Box(
    modifier = modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(tint.copy(alpha = 0.15f)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(size * 0.52f),
    )
  }
}

/** قرص کوچک اطلاعاتی (سطح، زمان، تعداد…). */
@Composable
fun InfoPill(
  text: String,
  color: Color,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(50))
        .background(color.copy(alpha = 0.14f))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
      Spacer(modifier = Modifier.width(4.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = color,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

/** حلقه پیشرفت دایره‌ای با متن وسط. */
@Composable
fun ProgressRing(
  progress: Float,
  centerText: String,
  modifier: Modifier = Modifier,
  size: Dp = 76.dp,
  strokeWidth: Dp = 8.dp,
  trackColor: Color = Color.White.copy(alpha = 0.22f),
  progressColor: Color = Color.White,
  textColor: Color = Color.White,
) {
  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(size)) {
      val sw = strokeWidth.toPx()
      val inset = sw / 2f
      val arcSize = Size(this.size.width - sw, this.size.height - sw)
      drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
      drawArc(
        color = progressColor,
        startAngle = -90f,
        sweepAngle = 360f * progress.coerceIn(0f, 1f),
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
    }
    Text(
      text = centerText,
      style = MaterialTheme.typography.titleSmall,
      color = textColor,
      fontWeight = FontWeight.Bold,
    )
  }
}

/** گرادیان برند برای هدرها. */
fun brandBrush(start: Color, end: Color): Brush =
  Brush.linearGradient(colors = listOf(start, end))
