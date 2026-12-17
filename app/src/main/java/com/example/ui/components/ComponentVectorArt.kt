package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.simulator.ComponentType
import com.example.domain.tutorial.SchematicDiagramType
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.WirePalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom dedicated vector emblem drawn on Canvas for every electrical component & section,
 * giving crisp IEC engineering visuals rather than generic icons.
 */
@Composable
fun ElectricalComponentSymbol(
  type: ComponentType,
  modifier: Modifier = Modifier,
  size: Dp = 32.dp,
  tint: Color = MaterialTheme.colorScheme.primary,
  isEnergized: Boolean = false,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)

    when (type) {
      ComponentType.SOURCE_1P, ComponentType.SOURCE_3P -> {
        drawCircle(color = tint, radius = w * 0.36f, style = stroke)
        val wave = Path().apply {
          moveTo(w * 0.25f, h * 0.5f)
          quadraticTo(w * 0.37f, h * 0.26f, w * 0.5f, h * 0.5f)
          quadraticTo(w * 0.63f, h * 0.74f, w * 0.75f, h * 0.5f)
        }
        drawPath(wave, color = tint, style = stroke)
      }
      ComponentType.MCB_1P, ComponentType.RCD -> {
        drawRoundRect(
          color = tint,
          topLeft = Offset(w * 0.22f, h * 0.14f),
          size = Size(w * 0.56f, h * 0.72f),
          cornerRadius = CornerRadius(4.dp.toPx()),
          style = stroke,
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.28f), Offset(w * 0.34f, h * 0.58f), strokeWidth = 2.4.dp.toPx())
        drawLine(tint, Offset(w * 0.5f, h * 0.62f), Offset(w * 0.5f, h * 0.78f), strokeWidth = 2.dp.toPx())
      }
      ComponentType.THERMAL_OVERLOAD -> {
        drawRect(
          color = tint,
          topLeft = Offset(w * 0.16f, h * 0.2f),
          size = Size(w * 0.68f, h * 0.6f),
          style = stroke,
        )
        val zigzag = Path().apply {
          moveTo(w * 0.26f, h * 0.62f)
          lineTo(w * 0.4f, h * 0.38f)
          lineTo(w * 0.52f, h * 0.62f)
          lineTo(w * 0.66f, h * 0.38f)
          lineTo(w * 0.74f, h * 0.5f)
        }
        drawPath(zigzag, color = AmberVolt, style = stroke)
      }
      ComponentType.SWITCH_1P -> {
        drawCircle(tint, radius = 3.dp.toPx(), center = Offset(w * 0.26f, h * 0.7f))
        drawCircle(tint, radius = 3.dp.toPx(), center = Offset(w * 0.74f, h * 0.7f))
        drawLine(tint, Offset(w * 0.26f, h * 0.7f), Offset(w * 0.68f, h * 0.3f), strokeWidth = 2.5.dp.toPx())
      }
      ComponentType.SWITCH_2WAY -> {
        drawCircle(tint, radius = 3.dp.toPx(), center = Offset(w * 0.22f, h * 0.5f))
        drawCircle(tint, radius = 3.dp.toPx(), center = Offset(w * 0.78f, h * 0.28f))
        drawCircle(tint, radius = 3.dp.toPx(), center = Offset(w * 0.78f, h * 0.72f))
        drawLine(tint, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.72f, h * 0.30f), strokeWidth = 2.3.dp.toPx())
      }
      ComponentType.CROSS_SWITCH -> {
        drawRect(tint, Offset(w * 0.2f, h * 0.2f), Size(w * 0.6f, h * 0.6f), style = stroke)
        drawLine(AmberVolt, Offset(w * 0.26f, h * 0.26f), Offset(w * 0.74f, h * 0.74f), strokeWidth = 2.dp.toPx())
        drawLine(CyanElectric, Offset(w * 0.74f, h * 0.26f), Offset(w * 0.26f, h * 0.74f), strokeWidth = 2.dp.toPx())
      }
      ComponentType.PHASE_RELAY -> {
        drawRoundRect(
          color = if (isEnergized) EmeraldSafe else tint,
          topLeft = Offset(w * 0.16f, h * 0.18f),
          size = Size(w * 0.68f, h * 0.64f),
          cornerRadius = CornerRadius(4.dp.toPx()),
          style = stroke,
        )
        drawLine(WirePalette.PhaseL1, Offset(w * 0.30f, h * 0.32f), Offset(w * 0.30f, h * 0.68f), 2.dp.toPx())
        drawLine(WirePalette.PhaseL2, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.68f), 2.dp.toPx())
        drawLine(WirePalette.PhaseL3, Offset(w * 0.70f, h * 0.32f), Offset(w * 0.70f, h * 0.68f), 2.dp.toPx())
      }
      ComponentType.PUSH_NO -> {
        drawLine(tint, Offset(w * 0.14f, h * 0.65f), Offset(w * 0.36f, h * 0.65f), strokeWidth = 2.2.dp.toPx())
        drawLine(tint, Offset(w * 0.64f, h * 0.65f), Offset(w * 0.86f, h * 0.65f), strokeWidth = 2.2.dp.toPx())
        drawLine(EmeraldSafe, Offset(w * 0.32f, h * 0.42f), Offset(w * 0.68f, h * 0.42f), strokeWidth = 2.5.dp.toPx())
        drawLine(EmeraldSafe, Offset(w * 0.5f, h * 0.22f), Offset(w * 0.5f, h * 0.42f), strokeWidth = 2.2.dp.toPx())
      }
      ComponentType.PUSH_NC -> {
        drawLine(WirePalette.PhaseL1, Offset(w * 0.14f, h * 0.55f), Offset(w * 0.86f, h * 0.55f), strokeWidth = 2.4.dp.toPx())
        drawLine(WirePalette.PhaseL1, Offset(w * 0.5f, h * 0.25f), Offset(w * 0.5f, h * 0.55f), strokeWidth = 2.2.dp.toPx())
        drawLine(WirePalette.PhaseL1, Offset(w * 0.34f, h * 0.25f), Offset(w * 0.66f, h * 0.25f), strokeWidth = 2.5.dp.toPx())
      }
      ComponentType.CONTACTOR -> {
        drawRect(
          color = if (isEnergized) AmberVolt else tint,
          topLeft = Offset(w * 0.2f, h * 0.22f),
          size = Size(w * 0.6f, h * 0.56f),
          style = stroke,
        )
        drawLine(
          color = if (isEnergized) AmberVolt else tint,
          start = Offset(w * 0.2f, h * 0.78f),
          end = Offset(w * 0.8f, h * 0.22f),
          strokeWidth = 2.dp.toPx(),
        )
      }
      ComponentType.TIMER_ON_DELAY -> {
        drawCircle(tint, radius = w * 0.35f, style = stroke)
        drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.28f), strokeWidth = 2.2.dp.toPx())
        drawLine(AmberVolt, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.68f, h * 0.58f), strokeWidth = 2.2.dp.toPx())
      }
      ComponentType.LAMP -> {
        if (isEnergized) {
          drawCircle(AmberVolt.copy(alpha = 0.32f), radius = w * 0.45f)
        }
        drawCircle(if (isEnergized) AmberVolt else tint, radius = w * 0.32f, style = stroke)
        drawLine(if (isEnergized) AmberVolt else tint, Offset(w * 0.28f, h * 0.28f), Offset(w * 0.72f, h * 0.72f), strokeWidth = 2.dp.toPx())
        drawLine(if (isEnergized) AmberVolt else tint, Offset(w * 0.72f, h * 0.28f), Offset(w * 0.28f, h * 0.72f), strokeWidth = 2.dp.toPx())
      }
      ComponentType.SOCKET -> {
        drawCircle(tint, radius = w * 0.36f, style = stroke)
        drawCircle(tint, radius = 2.4.dp.toPx(), center = Offset(w * 0.36f, h * 0.5f))
        drawCircle(tint, radius = 2.4.dp.toPx(), center = Offset(w * 0.64f, h * 0.5f))
        drawLine(EmeraldSafe, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.3f), strokeWidth = 2.2.dp.toPx())
      }
      ComponentType.MOTOR_1P, ComponentType.MOTOR_3P -> {
        drawCircle(if (isEnergized) EmeraldSafe else tint, radius = w * 0.36f, style = stroke)
        // Rotor blades inside
        val c = Offset(w * 0.5f, h * 0.5f)
        for (i in 0..2) {
          val rad = Math.toRadians((i * 120.0))
          val ex = c.x + cos(rad).toFloat() * w * 0.22f
          val ey = c.y + sin(rad).toFloat() * h * 0.22f
          drawLine(if (isEnergized) EmeraldSafe else tint, c, Offset(ex, ey), strokeWidth = 2.dp.toPx())
        }
      }
      ComponentType.BUZZER -> {
        drawArc(
          color = if (isEnergized) AmberVolt else tint,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(w * 0.2f, h * 0.28f),
          size = Size(w * 0.6f, h * 0.52f),
          style = stroke,
        )
        drawLine(tint, Offset(w * 0.36f, h * 0.55f), Offset(w * 0.36f, h * 0.78f), strokeWidth = 2.dp.toPx())
        drawLine(tint, Offset(w * 0.64f, h * 0.55f), Offset(w * 0.64f, h * 0.78f), strokeWidth = 2.dp.toPx())
      }
    }
  }
}

/**
 * Interactive vector schematic preview inside step-by-step tutorials,
 * highlighting the active wiring section for the current step across all 28 real schematic diagrams.
 */
@Composable
fun TutorialSchematicCard(
  diagramType: SchematicDiagramType,
  activeHighlightTag: String,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "schematic_flow")
  val dashPhase by
    infinite.animateFloat(
      initialValue = 24f,
      targetValue = 0f,
      animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
      label = "dash_phase",
    )
  val canvasHeight = 235.dp
  val textMeasurer = rememberTextMeasurer()

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(NavyDeep)
        .border(1.dp, CyanElectric.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
        .padding(12.dp)
  ) {
    Text(
      text = "نقشه شماتیک استاندارد گام فعال",
      style = MaterialTheme.typography.labelMedium,
      color = CyanElectric,
      fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(canvasHeight)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF08111E)),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(canvasHeight).padding(10.dp)) {
        val w = size.width
        val h = size.height
        val step = 20.dp.toPx()
        var gx = 0f
        while (gx < w) {
          drawLine(Color(0x1400E5FF), Offset(gx, 0f), Offset(gx, h), 1f)
          gx += step
        }
        var gy = 0f
        while (gy < h) {
          drawLine(Color(0x1400E5FF), Offset(0f, gy), Offset(w, gy), 1f)
          gy += step
        }

        val animatedDash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), dashPhase)
        if (!drawBuildingSchematic(diagramType, activeHighlightTag, w, h, animatedDash, textMeasurer)) {
          drawIndustrialSchematic(diagramType, activeHighlightTag, w, h, animatedDash, textMeasurer)
        }
      }
    }
    val legendItems = schematicLegendItems(diagramType)
    if (legendItems.isNotEmpty()) {
      Spacer(modifier = Modifier.height(8.dp))
      SchematicLegend(items = legendItems)
    }
  }
}

@Composable
private fun SchematicLegend(items: List<Pair<Color, String>>) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    items.chunked(2).forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        rowItems.forEach { (color, label) ->
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFCBD5E1),
            )
          }
        }
        if (rowItems.size == 1) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}
