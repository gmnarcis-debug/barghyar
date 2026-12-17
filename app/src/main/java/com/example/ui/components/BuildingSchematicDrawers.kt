package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.dp
import com.example.domain.tutorial.SchematicDiagramType
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CrimsonFault
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.WirePalette

internal fun DrawScope.drawBuildingSchematic(
  type: SchematicDiagramType,
  highlight: String,
  w: Float,
  h: Float,
  dashEffect: PathEffect,
  textMeasurer: TextMeasurer,
): Boolean {
  val lineW = 2.6.dp.toPx()
  val hiW = 4.dp.toPx()

  when (type) {
    SchematicDiagramType.BASICS_PHASE_NEUTRAL_EARTH -> {
      val pW = if (highlight == "PHASE" || highlight == "ALL") hiW else lineW
      val nW = if (highlight == "NEUTRAL" || highlight == "ALL") hiW else lineW
      val eW = if (highlight == "EARTH" || highlight == "ALL") hiW else lineW

      drawSchematicLabel(textMeasurer, "L (فاز ۲۲۰V)", w * 0.16f, h * 0.14f, WirePalette.PhaseL1, 9.5f, w, h)
      drawLine(WirePalette.PhaseL1, Offset(w * 0.06f, h * 0.24f), Offset(w * 0.68f, h * 0.24f), pW, pathEffect = if (highlight == "PHASE" || highlight == "ALL") dashEffect else null)

      drawSchematicLabel(textMeasurer, "N (نول ۰V)", w * 0.15f, h * 0.42f, WirePalette.NeutralN, 9.5f, w, h)
      drawLine(WirePalette.NeutralN, Offset(w * 0.06f, h * 0.52f), Offset(w * 0.68f, h * 0.52f), nW, pathEffect = if (highlight == "NEUTRAL" || highlight == "ALL") dashEffect else null)

      drawSchematicLabel(textMeasurer, "PE (ارت حفاظتی)", w * 0.18f, h * 0.70f, WirePalette.EarthPE, 9.5f, w, h)
      drawLine(WirePalette.EarthPE, Offset(w * 0.06f, h * 0.80f), Offset(w * 0.68f, h * 0.80f), eW, pathEffect = if (highlight == "EARTH" || highlight == "ALL") dashEffect else null)

      // Voltmeter box on right
      drawSchematicBox(Offset(w * 0.72f, h * 0.14f), Size(w * 0.24f, h * 0.52f), AmberVolt, highlight == "ALL")
      drawSchematicLabel(textMeasurer, "تست ولتاژ", w * 0.84f, h * 0.25f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "L-N: 220V", w * 0.84f, h * 0.38f, AmberVolt, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "N-PE: <2V", w * 0.84f, h * 0.51f, EmeraldSafe, 8.5f, w, h)

      // Ground symbol
      drawLine(WirePalette.EarthPE, Offset(w * 0.84f, h * 0.80f), Offset(w * 0.84f, h * 0.88f), 2.dp.toPx())
      drawLine(WirePalette.EarthPE, Offset(w * 0.78f, h * 0.88f), Offset(w * 0.90f, h * 0.88f), 2.dp.toPx())
      drawLine(WirePalette.EarthPE, Offset(w * 0.80f, h * 0.93f), Offset(w * 0.88f, h * 0.93f), 2.dp.toPx())
      return true
    }

    SchematicDiagramType.SINGLE_POLE_SWITCH -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.26f), Offset(w * 0.16f, h * 0.26f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "L", w * 0.06f, h * 0.16f, WirePalette.PhaseL1, 9f, w, h)

      val mcbActive = highlight == "MCB"
      drawSchematicBox(Offset(w * 0.16f, h * 0.14f), Size(w * 0.18f, h * 0.24f), if (mcbActive) AmberVolt else CyanElectric, mcbActive)
      drawSchematicLabel(textMeasurer, "MCB 10A", w * 0.25f, h * 0.26f, Color.White, 8.5f, w, h)

      drawLine(WirePalette.PhaseL1, Offset(w * 0.34f, h * 0.26f), Offset(w * 0.44f, h * 0.26f), lineW)

      val swActive = highlight == "SWITCH"
      drawSchematicBox(Offset(w * 0.44f, h * 0.14f), Size(w * 0.20f, h * 0.24f), if (swActive) AmberVolt else Color.White, swActive)
      drawSchematicLabel(textMeasurer, "کلید تک‌پل", w * 0.54f, h * 0.26f, Color.White, 8.5f, w, h)

      val retW = if (highlight == "RETURN") hiW else lineW
      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.64f, h * 0.26f), Offset(w * 0.82f, h * 0.26f), retW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "برگشت L'", w * 0.73f, h * 0.16f, WirePalette.SwitchedPhase, 8.5f, w, h)
      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.82f, h * 0.26f), Offset(w * 0.82f, h * 0.43f), retW)

      val lampColor = if (highlight == "LAMP") AmberVolt else Color(0xFFFFE082)
      drawCircle(lampColor.copy(alpha = 0.2f), 22.dp.toPx(), Offset(w * 0.82f, h * 0.56f))
      drawCircle(lampColor, 18.dp.toPx(), Offset(w * 0.82f, h * 0.56f), style = Stroke(2.5.dp.toPx()))
      drawSchematicLabel(textMeasurer, "لامپ", w * 0.82f, h * 0.56f, Color.White, 8.5f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.82f, h * 0.69f), Offset(w * 0.82f, h * 0.84f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.82f, h * 0.84f), Offset(w * 0.04f, h * 0.84f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "N (نول مستقیم)", w * 0.22f, h * 0.76f, WirePalette.NeutralN, 8.5f, w, h)
      return true
    }

    SchematicDiagramType.DOUBLE_POLE_CHANDELIER -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.34f), Offset(w * 0.22f, h * 0.34f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "L (10A)", w * 0.12f, h * 0.24f, WirePalette.PhaseL1, 8.5f, w, h)

      val swActive = highlight == "SWITCH"
      drawSchematicBox(Offset(w * 0.22f, h * 0.18f), Size(w * 0.22f, h * 0.34f), if (swActive) AmberVolt else CyanElectric, swActive)
      drawSchematicLabel(textMeasurer, "کلید دوپل", w * 0.33f, h * 0.28f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "L → پل۱/پل۲", w * 0.33f, h * 0.42f, CyanElectric, 8f, w, h)

      val retW = if (highlight == "RETURN") hiW else lineW
      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.44f, h * 0.24f), Offset(w * 0.72f, h * 0.24f), retW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "برگشت L1'", w * 0.58f, h * 0.15f, WirePalette.SwitchedPhase, 8f, w, h)

      drawLine(AmberVolt, Offset(w * 0.44f, h * 0.46f), Offset(w * 0.72f, h * 0.46f), retW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "برگشت L2'", w * 0.58f, h * 0.38f, AmberVolt, 8f, w, h)

      val lampActive = highlight == "LAMP"
      drawSchematicBox(Offset(w * 0.72f, h * 0.12f), Size(w * 0.25f, h * 0.22f), if (lampActive) AmberVolt else Color(0xFFFFE082), lampActive)
      drawSchematicLabel(textMeasurer, "گروه لامپ ۱", w * 0.845f, h * 0.23f, Color.White, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.72f, h * 0.40f), Size(w * 0.25f, h * 0.22f), if (lampActive) AmberVolt else Color(0xFFFFE082), lampActive)
      drawSchematicLabel(textMeasurer, "گروه لامپ ۲", w * 0.845f, h * 0.51f, Color.White, 8.5f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.76f), Offset(w * 0.84f, h * 0.76f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.84f, h * 0.62f), Offset(w * 0.84f, h * 0.76f), lineW)
      drawSchematicLabel(textMeasurer, "N مشترک لوستر", w * 0.35f, h * 0.68f, WirePalette.NeutralN, 8.5f, w, h)

      drawLine(WirePalette.EarthPE, Offset(w * 0.04f, h * 0.90f), Offset(w * 0.84f, h * 0.90f), lineW)
      drawSchematicLabel(textMeasurer, "PE ارت بدنه فلزی لوستر", w * 0.35f, h * 0.84f, WirePalette.EarthPE, 8f, w, h)
      return true
    }

    SchematicDiagramType.TWO_WAY_STAIR_SWITCH -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.38f), Offset(w * 0.14f, h * 0.38f), if (highlight == "PHASE") hiW else lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "L", w * 0.07f, h * 0.28f, WirePalette.PhaseL1, 9f, w, h)

      drawSchematicBox(Offset(w * 0.14f, h * 0.18f), Size(w * 0.18f, h * 0.40f), if (highlight == "COM") AmberVolt else CyanElectric, highlight == "COM")
      drawSchematicLabel(textMeasurer, "تبدیل ۱", w * 0.23f, h * 0.30f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "COM→T1/T2", w * 0.23f, h * 0.46f, CyanElectric, 7.5f, w, h)

      val tW = if (highlight == "TRAVELERS") hiW else lineW
      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.32f, h * 0.26f), Offset(w * 0.56f, h * 0.26f), tW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "رابط ۱ (T1)", w * 0.44f, h * 0.17f, WirePalette.SwitchedPhase, 8f, w, h)
      drawLine(CyanElectric, Offset(w * 0.32f, h * 0.48f), Offset(w * 0.56f, h * 0.48f), tW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "رابط ۲ (T2)", w * 0.44f, h * 0.56f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.56f, h * 0.18f), Size(w * 0.18f, h * 0.40f), CyanElectric, highlight == "COM")
      drawSchematicLabel(textMeasurer, "تبدیل ۲", w * 0.65f, h * 0.30f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "T1/T2→COM", w * 0.65f, h * 0.46f, CyanElectric, 7.5f, w, h)

      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.74f, h * 0.38f), Offset(w * 0.86f, h * 0.38f), lineW)
      drawCircle(if (highlight == "LAMP") AmberVolt else Color(0xFFFFE082), 16.dp.toPx(), Offset(w * 0.88f, h * 0.54f), style = Stroke(2.5.dp.toPx()))
      drawSchematicLabel(textMeasurer, "لامپ", w * 0.88f, h * 0.54f, Color.White, 8f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.88f, h * 0.68f), Offset(w * 0.88f, h * 0.86f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.88f, h * 0.86f), Offset(w * 0.04f, h * 0.86f), lineW)
      drawSchematicLabel(textMeasurer, "N (نول مشترک)", w * 0.36f, h * 0.78f, WirePalette.NeutralN, 8.5f, w, h)
      return true
    }

    SchematicDiagramType.INTERMEDIATE_CROSS_SWITCH -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.03f, h * 0.38f), Offset(w * 0.12f, h * 0.38f), lineW, pathEffect = dashEffect)
      drawSchematicBox(Offset(w * 0.12f, h * 0.20f), Size(w * 0.16f, h * 0.36f), CyanElectric, false)
      drawSchematicLabel(textMeasurer, "تبدیل ۱", w * 0.20f, h * 0.38f, Color.White, 8.5f, w, h)

      val tW = if (highlight == "TRAVELERS" || highlight == "CROSS") hiW else lineW
      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.28f, h * 0.26f), Offset(w * 0.40f, h * 0.26f), tW, pathEffect = dashEffect)
      drawLine(CyanElectric, Offset(w * 0.28f, h * 0.48f), Offset(w * 0.40f, h * 0.48f), tW, pathEffect = dashEffect)

      val crossActive = highlight == "CROSS"
      drawSchematicBox(Offset(w * 0.40f, h * 0.16f), Size(w * 0.18f, h * 0.44f), AmberVolt, crossActive)
      drawLine(AmberVolt, Offset(w * 0.42f, h * 0.26f), Offset(w * 0.56f, h * 0.48f), 2.dp.toPx())
      drawLine(AmberVolt, Offset(w * 0.42f, h * 0.48f), Offset(w * 0.56f, h * 0.26f), 2.dp.toPx())
      drawSchematicLabel(textMeasurer, "صلیبی ۴پل", w * 0.49f, h * 0.10f, AmberVolt, 8.5f, w, h)

      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.58f, h * 0.26f), Offset(w * 0.68f, h * 0.26f), tW, pathEffect = dashEffect)
      drawLine(CyanElectric, Offset(w * 0.58f, h * 0.48f), Offset(w * 0.68f, h * 0.48f), tW, pathEffect = dashEffect)

      drawSchematicBox(Offset(w * 0.68f, h * 0.20f), Size(w * 0.16f, h * 0.36f), CyanElectric, false)
      drawSchematicLabel(textMeasurer, "تبدیل ۲", w * 0.76f, h * 0.38f, Color.White, 8.5f, w, h)

      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.84f, h * 0.38f), Offset(w * 0.90f, h * 0.38f), lineW)
      drawCircle(if (highlight == "LAMP") AmberVolt else Color(0xFFFFE082), 14.dp.toPx(), Offset(w * 0.91f, h * 0.56f), style = Stroke(2.5.dp.toPx()))
      drawSchematicLabel(textMeasurer, "لامپ", w * 0.91f, h * 0.56f, Color.White, 8f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.91f, h * 0.70f), Offset(w * 0.91f, h * 0.86f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.91f, h * 0.86f), Offset(w * 0.03f, h * 0.86f), lineW)
      drawSchematicLabel(textMeasurer, "N (نول)", w * 0.45f, h * 0.78f, WirePalette.NeutralN, 8.5f, w, h)
      return true
    }

    SchematicDiagramType.DIMMER_LED_DRIVER -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.28f), Offset(w * 0.18f, h * 0.28f), lineW, pathEffect = dashEffect)
      drawSchematicBox(Offset(w * 0.18f, h * 0.14f), Size(w * 0.22f, h * 0.30f), if (highlight == "DIMMER" || highlight == "SWITCH") AmberVolt else CyanElectric, true)
      drawSchematicLabel(textMeasurer, "دیمر / کلید", w * 0.29f, h * 0.24f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "AC 220V", w * 0.29f, h * 0.36f, AmberVolt, 8f, w, h)

      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.40f, h * 0.28f), Offset(w * 0.50f, h * 0.28f), lineW, pathEffect = dashEffect)
      drawSchematicBox(Offset(w * 0.50f, h * 0.12f), Size(w * 0.22f, h * 0.42f), EmeraldSafe, highlight == "DRIVER")
      drawSchematicLabel(textMeasurer, "درایور LED", w * 0.61f, h * 0.24f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "12V/24V DC", w * 0.61f, h * 0.38f, EmeraldSafe, 8f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.50f), Offset(w * 0.50f, h * 0.50f), lineW)
      drawSchematicLabel(textMeasurer, "N", w * 0.10f, h * 0.43f, WirePalette.NeutralN, 8.5f, w, h)

      // DC outputs (+ and -) to LED strip
      drawLine(WirePalette.PhaseL1, Offset(w * 0.72f, h * 0.24f), Offset(w * 0.82f, h * 0.24f), lineW, pathEffect = dashEffect)
      drawLine(Color(0xFFE2E8F0), Offset(w * 0.72f, h * 0.42f), Offset(w * 0.82f, h * 0.42f), lineW)
      drawSchematicBox(Offset(w * 0.82f, h * 0.14f), Size(w * 0.15f, h * 0.40f), AmberVolt, highlight == "LAMP")
      drawSchematicLabel(textMeasurer, "ریسه", w * 0.895f, h * 0.28f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "+ / -", w * 0.895f, h * 0.42f, AmberVolt, 8.5f, w, h)

      drawSchematicLabel(textMeasurer, "رعایت قطبیت + و - و توان ۲۰٪ بالاتر برای درایور", w * 0.50f, h * 0.80f, Color(0xFF94A3B8), 8.5f, w, h)
      return true
    }

    SchematicDiagramType.SOCKET_RCD_PROTECTION -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.26f), Offset(w * 0.18f, h * 0.26f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.54f), Offset(w * 0.18f, h * 0.54f), lineW)

      val rcdActive = highlight == "RCD"
      drawSchematicBox(Offset(w * 0.18f, h * 0.14f), Size(w * 0.22f, h * 0.50f), if (rcdActive) AmberVolt else CyanElectric, rcdActive)
      drawSchematicLabel(textMeasurer, "RCD 30mA", w * 0.29f, h * 0.28f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "محافظ جان", w * 0.29f, h * 0.44f, CyanElectric, 8.5f, w, h)

      drawLine(WirePalette.PhaseL1, Offset(w * 0.40f, h * 0.26f), Offset(w * 0.50f, h * 0.26f), lineW, pathEffect = dashEffect)
      val mcbActive = highlight == "MCB"
      drawSchematicBox(Offset(w * 0.50f, h * 0.14f), Size(w * 0.18f, h * 0.26f), if (mcbActive) AmberVolt else Color.White, mcbActive)
      drawSchematicLabel(textMeasurer, "MCB 16A", w * 0.59f, h * 0.27f, Color.White, 8.5f, w, h)

      drawLine(WirePalette.PhaseL1, Offset(w * 0.68f, h * 0.26f), Offset(w * 0.78f, h * 0.26f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.NeutralN, Offset(w * 0.40f, h * 0.54f), Offset(w * 0.78f, h * 0.54f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "شینه نول ایزوله", w * 0.58f, h * 0.46f, WirePalette.NeutralN, 8f, w, h)

      drawLine(WirePalette.EarthPE, Offset(w * 0.04f, h * 0.80f), Offset(w * 0.78f, h * 0.80f), lineW)
      drawSchematicLabel(textMeasurer, "PE (ارت ۲.۵)", w * 0.35f, h * 0.73f, WirePalette.EarthPE, 8.5f, w, h)

      val sockActive = highlight == "SOCKET"
      drawSchematicBox(Offset(w * 0.78f, h * 0.18f), Size(w * 0.19f, h * 0.68f), if (sockActive) AmberVolt else EmeraldSafe, sockActive)
      drawSchematicLabel(textMeasurer, "پریز ارت‌دار", w * 0.875f, h * 0.34f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "L / N / PE", w * 0.875f, h * 0.52f, EmeraldSafe, 8f, w, h)
      return true
    }

    SchematicDiagramType.EARTHING_BONDING_SYSTEM -> {
      // Main Panel PE Busbar -> Test Box -> Earth Rod/Plate + Equip. Bonding
      drawSchematicBox(Offset(w * 0.04f, h * 0.10f), Size(w * 0.26f, h * 0.40f), CyanElectric, highlight == "BONDING")
      drawSchematicLabel(textMeasurer, "تابلو اصلی", w * 0.17f, h * 0.22f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "شینه هم‌بندی PE", w * 0.17f, h * 0.36f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.40f, h * 0.10f), Size(w * 0.24f, h * 0.40f), AmberVolt, highlight == "TEST")
      drawSchematicLabel(textMeasurer, "جعبه تست ارت", w * 0.52f, h * 0.22f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "R < 2Ω", w * 0.52f, h * 0.36f, AmberVolt, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.72f, h * 0.10f), Size(w * 0.25f, h * 0.40f), EmeraldSafe, highlight == "BONDING")
      drawSchematicLabel(textMeasurer, "هم‌بندی اضافی", w * 0.845f, h * 0.22f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "لوله آب/گاز/حمام", w * 0.845f, h * 0.36f, CyanElectric, 7.5f, w, h)

      drawSchematicBox(Offset(w * 0.32f, h * 0.62f), Size(w * 0.38f, h * 0.30f), WirePalette.EarthPE, highlight == "EARTH" || highlight == "ROD")
      drawSchematicLabel(textMeasurer, "چاه ارت / راد مسی", w * 0.51f, h * 0.72f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "بنتونیت + صفحه مس", w * 0.51f, h * 0.84f, WirePalette.EarthPE, 8f, w, h)

      drawLine(WirePalette.EarthPE, Offset(w * 0.30f, h * 0.30f), Offset(w * 0.40f, h * 0.30f), hiW, pathEffect = dashEffect)
      drawLine(WirePalette.EarthPE, Offset(w * 0.64f, h * 0.30f), Offset(w * 0.72f, h * 0.30f), lineW)
      drawLine(WirePalette.EarthPE, Offset(w * 0.52f, h * 0.50f), Offset(w * 0.52f, h * 0.62f), hiW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.STAIRCASE_TIMER -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.20f), Offset(w * 0.94f, h * 0.20f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "L (فاز ۱۰A)", w * 0.14f, h * 0.12f, WirePalette.PhaseL1, 8.5f, w, h)

      // Push buttons in parallel
      drawSchematicBox(Offset(w * 0.06f, h * 0.34f), Size(w * 0.24f, h * 0.36f), if (highlight == "PUSH") AmberVolt else CyanElectric, highlight == "PUSH")
      drawSchematicLabel(textMeasurer, "شستی طبقات", w * 0.18f, h * 0.46f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "موازی (3)", w * 0.18f, h * 0.59f, CyanElectric, 8f, w, h)

      // Timer block
      drawSchematicBox(Offset(w * 0.40f, h * 0.30f), Size(w * 0.24f, h * 0.44f), if (highlight == "TIMER") AmberVolt else CyanElectric, highlight == "TIMER")
      drawSchematicLabel(textMeasurer, "تایمر راه‌پله", w * 0.52f, h * 0.43f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "L-N-3-4 (۱..۵m)", w * 0.52f, h * 0.58f, AmberVolt, 8f, w, h)

      // Lamps
      drawSchematicBox(Offset(w * 0.74f, h * 0.34f), Size(w * 0.22f, h * 0.36f), if (highlight == "LAMP") AmberVolt else Color(0xFFFFE082), highlight == "LAMP")
      drawSchematicLabel(textMeasurer, "لامپ راه‌پله", w * 0.85f, h * 0.46f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "موازی", w * 0.85f, h * 0.59f, AmberVolt, 8f, w, h)

      drawLine(CyanElectric, Offset(w * 0.30f, h * 0.52f), Offset(w * 0.40f, h * 0.52f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.64f, h * 0.52f), Offset(w * 0.74f, h * 0.52f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.86f), Offset(w * 0.94f, h * 0.86f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.52f, h * 0.74f), Offset(w * 0.52f, h * 0.86f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.85f, h * 0.70f), Offset(w * 0.85f, h * 0.86f), lineW)
      drawSchematicLabel(textMeasurer, "N (نول مشترک)", w * 0.25f, h * 0.80f, WirePalette.NeutralN, 8.5f, w, h)
      return true
    }

    SchematicDiagramType.PHOTOCELL_MOTION_SENSOR -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.26f), Offset(w * 0.28f, h * 0.26f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "مشکی / L", w * 0.14f, h * 0.18f, WirePalette.PhaseL1, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.28f, h * 0.16f), Size(w * 0.28f, h * 0.48f), if (highlight == "SENSOR") AmberVolt else CyanElectric, highlight == "SENSOR")
      drawSchematicLabel(textMeasurer, "فتوسل / چشمی", w * 0.42f, h * 0.30f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "LUX + TIME", w * 0.42f, h * 0.46f, CyanElectric, 8.5f, w, h)

      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.56f, h * 0.30f), Offset(w * 0.74f, h * 0.30f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "قرمز / L'", w * 0.65f, h * 0.21f, WirePalette.SwitchedPhase, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.74f, h * 0.20f), Size(w * 0.22f, h * 0.40f), if (highlight == "LAMP") AmberVolt else Color(0xFFFFE082), highlight == "LAMP")
      drawSchematicLabel(textMeasurer, "پروژکتور / لامپ", w * 0.85f, h * 0.40f, Color.White, 8.5f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.80f), Offset(w * 0.85f, h * 0.80f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.42f, h * 0.64f), Offset(w * 0.42f, h * 0.80f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.85f, h * 0.60f), Offset(w * 0.85f, h * 0.80f), lineW)
      drawSchematicLabel(textMeasurer, "سفید یا آبی (N مشترک)", w * 0.22f, h * 0.72f, WirePalette.NeutralN, 8.5f, w, h)
      return true
    }

    SchematicDiagramType.AUDIO_INTERCOM_5_WIRE -> {
      val thin = 2.dp.toPx()
      val busActive = highlight == "BUS" || highlight == "ALL"
      val powerActive = highlight == "POWER" || highlight == "ALL"
      val lockActive = highlight == "LOCK" || highlight == "ALL"

      drawSchematicBox(Offset(w * 0.02f, h * 0.05f), Size(w * 0.24f, h * 0.34f), if (powerActive) AmberVolt else CyanElectric, powerActive)
      drawSchematicLabel(textMeasurer, "ترانس 12V", w * 0.14f, h * 0.15f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "AC / DC", w * 0.14f, h * 0.28f, AmberVolt, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.02f, h * 0.48f), Size(w * 0.24f, h * 0.46f), if (busActive) CyanElectric else Color(0xFF64748B), busActive)
      drawSchematicLabel(textMeasurer, "پنل دم در", w * 0.14f, h * 0.59f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "A B C Z1 Z2", w * 0.14f, h * 0.72f, CyanElectric, 8f, w, h)
      drawSchematicLabel(textMeasurer, "D (رله)", w * 0.14f, h * 0.84f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.42f, h * 0.05f), Size(w * 0.27f, h * 0.36f), if (busActive || lockActive) CyanElectric else Color(0xFF64748B), busActive)
      drawSchematicLabel(textMeasurer, "گوشی واحد ۱", w * 0.555f, h * 0.15f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "A B C Z1 D", w * 0.555f, h * 0.29f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.42f, h * 0.47f), Size(w * 0.27f, h * 0.36f), if (busActive || lockActive) CyanElectric else Color(0xFF64748B), busActive)
      drawSchematicLabel(textMeasurer, "گوشی واحد ۲", w * 0.555f, h * 0.57f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "A B C Z2 D", w * 0.555f, h * 0.71f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.76f, h * 0.50f), Size(w * 0.22f, h * 0.38f), if (lockActive) EmeraldSafe else Color(0xFF64748B), lockActive)
      drawSchematicLabel(textMeasurer, "قفل برقی", w * 0.87f, h * 0.62f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "12V AC", w * 0.87f, h * 0.76f, EmeraldSafe, 8.5f, w, h)

      val pWidth = if (powerActive) 3.dp.toPx() else thin
      drawLine(AmberVolt, Offset(w * 0.10f, h * 0.39f), Offset(w * 0.10f, h * 0.48f), pWidth, pathEffect = if (powerActive) dashEffect else null)
      drawLine(Color(0xFFE2E8F0), Offset(w * 0.18f, h * 0.39f), Offset(w * 0.18f, h * 0.48f), pWidth)

      val busW = if (busActive) 2.8.dp.toPx() else thin
      val busEffect = if (busActive) dashEffect else null
      val busColors = listOf(CyanElectric, AmberVolt, Color(0xFFE2E8F0))
      busColors.forEachIndexed { idx, col ->
        val py = h * (0.54f + idx * 0.06f)
        val trunkX = w * (0.31f + idx * 0.025f)
        val u1y = h * (0.12f + idx * 0.06f)
        val u2y = h * (0.54f + idx * 0.06f)
        drawLine(col, Offset(w * 0.26f, py), Offset(trunkX, py), busW, pathEffect = busEffect)
        drawLine(col, Offset(trunkX, u1y), Offset(trunkX, u2y), busW, pathEffect = busEffect)
        drawLine(col, Offset(trunkX, u1y), Offset(w * 0.42f, u1y), busW, pathEffect = busEffect)
        drawLine(col, Offset(trunkX, u2y), Offset(w * 0.42f, u2y), busW, pathEffect = busEffect)
        drawCircle(col, 3.dp.toPx(), Offset(trunkX, u2y))
      }

      val zW = if (busActive || lockActive) 2.6.dp.toPx() else thin
      drawLine(WirePalette.PhaseL1, Offset(w * 0.26f, h * 0.74f), Offset(w * 0.38f, h * 0.74f), zW, pathEffect = if (lockActive) dashEffect else null)
      drawLine(WirePalette.PhaseL1, Offset(w * 0.38f, h * 0.74f), Offset(w * 0.38f, h * 0.33f), zW, pathEffect = if (lockActive) dashEffect else null)
      drawLine(WirePalette.PhaseL1, Offset(w * 0.38f, h * 0.33f), Offset(w * 0.42f, h * 0.33f), zW)
      drawLine(Color(0xFFF472B6), Offset(w * 0.26f, h * 0.80f), Offset(w * 0.42f, h * 0.76f), zW)

      val lW = if (lockActive) 3.dp.toPx() else thin
      val lEffect = if (lockActive) dashEffect else null
      drawLine(EmeraldSafe, Offset(w * 0.26f, h * 0.14f), Offset(w * 0.87f, h * 0.14f), lW, pathEffect = lEffect)
      drawLine(EmeraldSafe, Offset(w * 0.87f, h * 0.14f), Offset(w * 0.87f, h * 0.50f), lW, pathEffect = lEffect)
      drawLine(EmeraldSafe, Offset(w * 0.69f, h * 0.33f), Offset(w * 0.73f, h * 0.33f), lW)
      drawLine(EmeraldSafe, Offset(w * 0.69f, h * 0.74f), Offset(w * 0.76f, h * 0.74f), lW, pathEffect = lEffect)
      drawLine(EmeraldSafe, Offset(w * 0.73f, h * 0.33f), Offset(w * 0.73f, h * 0.74f), lW, pathEffect = lEffect)
      drawCircle(EmeraldSafe, 3.dp.toPx(), Offset(w * 0.73f, h * 0.74f))
      return true
    }

    SchematicDiagramType.VIDEO_INTERCOM_4_WIRE -> {
      val thin = 2.dp.toPx()
      val wire4Active = highlight == "4WIRE"
      val switcherActive = highlight == "SWITCHER"
      val lockActive = highlight == "LOCK"
      val monActive = highlight == "MONITOR"

      drawSchematicBox(Offset(w * 0.02f, h * 0.06f), Size(w * 0.24f, h * 0.46f), if (wire4Active) CyanElectric else Color(0xFF64748B), wire4Active)
      drawSchematicLabel(textMeasurer, "پنل دوربین‌دار", w * 0.14f, h * 0.16f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "1:صدا  2:GND", w * 0.14f, h * 0.28f, CyanElectric, 7.8f, w, h)
      drawSchematicLabel(textMeasurer, "3:+12V 4:تصویر", w * 0.14f, h * 0.38f, AmberVolt, 7.8f, w, h)
      drawSchematicLabel(textMeasurer, "COM / NO", w * 0.14f, h * 0.47f, EmeraldSafe, 7.5f, w, h)

      drawSchematicBox(Offset(w * 0.02f, h * 0.62f), Size(w * 0.24f, h * 0.30f), if (lockActive) EmeraldSafe else Color(0xFF64748B), lockActive)
      drawSchematicLabel(textMeasurer, "ترانس مجزا", w * 0.14f, h * 0.72f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "12V AC قفل", w * 0.14f, h * 0.84f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.36f, h * 0.10f), Size(w * 0.22f, h * 0.42f), if (switcherActive) AmberVolt else CyanElectric, switcherActive)
      drawSchematicLabel(textMeasurer, "سوئیچر مرکزی", w * 0.47f, h * 0.24f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "ورودی ← ۱..N", w * 0.47f, h * 0.37f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.05f), Size(w * 0.28f, h * 0.26f), if (monActive) CyanElectric else Color(0xFF64748B), monActive)
      drawSchematicLabel(textMeasurer, "مانیتور واحد ۱", w * 0.84f, h * 0.14f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "1-2-3-4 + 220V", w * 0.84f, h * 0.24f, CyanElectric, 7.8f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.36f), Size(w * 0.28f, h * 0.26f), if (monActive) CyanElectric else Color(0xFF64748B), monActive)
      drawSchematicLabel(textMeasurer, "مانیتور واحد ۲", w * 0.84f, h * 0.45f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "1-2-3-4 + 220V", w * 0.84f, h * 0.55f, CyanElectric, 7.8f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.68f), Size(w * 0.28f, h * 0.24f), if (lockActive) EmeraldSafe else Color(0xFF64748B), lockActive)
      drawSchematicLabel(textMeasurer, "قفل برقی درب", w * 0.84f, h * 0.77f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "بدون افت ولتاژ", w * 0.84f, h * 0.86f, EmeraldSafe, 7.8f, w, h)

      val busW = if (wire4Active || switcherActive || monActive) 2.6.dp.toPx() else thin
      val busEffect = if (wire4Active || switcherActive) dashEffect else null
      val fourColors = listOf(CyanElectric, Color(0xFF94A3B8), WirePalette.PhaseL1, AmberVolt)
      fourColors.forEachIndexed { i, col ->
        val py = h * (0.14f + i * 0.065f)
        drawLine(col, Offset(w * 0.26f, py), Offset(w * 0.36f, py), busW, pathEffect = busEffect)
        val m1y = h * (0.10f + i * 0.045f)
        val m2y = h * (0.41f + i * 0.045f)
        drawLine(col, Offset(w * 0.58f, py), Offset(w * 0.70f, m1y), busW, pathEffect = if (monActive) dashEffect else busEffect)
        drawLine(col, Offset(w * 0.58f, py + h * 0.08f), Offset(w * 0.70f, m2y), busW, pathEffect = if (monActive) dashEffect else null)
      }

      val lW = if (lockActive) 3.dp.toPx() else thin
      val lEffect = if (lockActive) dashEffect else null
      drawLine(EmeraldSafe, Offset(w * 0.14f, h * 0.62f), Offset(w * 0.14f, h * 0.52f), lW, pathEffect = lEffect)
      drawLine(EmeraldSafe, Offset(w * 0.26f, h * 0.50f), Offset(w * 0.32f, h * 0.50f), lW, pathEffect = lEffect)
      drawLine(EmeraldSafe, Offset(w * 0.32f, h * 0.50f), Offset(w * 0.32f, h * 0.73f), lW, pathEffect = lEffect)
      drawLine(EmeraldSafe, Offset(w * 0.32f, h * 0.73f), Offset(w * 0.70f, h * 0.73f), lW, pathEffect = lEffect)
      drawLine(AmberVolt, Offset(w * 0.26f, h * 0.85f), Offset(w * 0.70f, h * 0.85f), lW, pathEffect = lEffect)
      return true
    }

    SchematicDiagramType.DIGITAL_IP_INTERCOM -> {
      val thin = 2.dp.toPx()
      val busActive = highlight == "BUS_2W" || highlight == "POE"
      val monActive = highlight == "MONITOR"
      val lockActive = highlight == "LOCK"

      drawSchematicBox(Offset(w * 0.02f, h * 0.10f), Size(w * 0.25f, h * 0.44f), if (busActive) CyanElectric else Color(0xFF64748B), busActive)
      drawSchematicLabel(textMeasurer, "پنل دیجیتال/IP", w * 0.145f, h * 0.21f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "Bus 2W / RJ45", w * 0.145f, h * 0.33f, CyanElectric, 8f, w, h)
      drawSchematicLabel(textMeasurer, "رله ۱ و رله ۲", w * 0.145f, h * 0.44f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.36f, h * 0.10f), Size(w * 0.24f, h * 0.44f), if (busActive) AmberVolt else CyanElectric, busActive)
      drawSchematicLabel(textMeasurer, "مقسیم / PoE", w * 0.48f, h * 0.21f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "تغذیه 24V / دیتا", w * 0.48f, h * 0.34f, AmberVolt, 8f, w, h)
      drawSchematicLabel(textMeasurer, "T568B / 120Ω", w * 0.48f, h * 0.45f, CyanElectric, 7.5f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.05f), Size(w * 0.28f, h * 0.24f), if (monActive) AmberVolt else CyanElectric, monActive)
      drawSchematicLabel(textMeasurer, "مانیتور واحد ۱", w * 0.84f, h * 0.13f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "کد DIP: 001", w * 0.84f, h * 0.23f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.34f), Size(w * 0.28f, h * 0.24f), if (monActive) AmberVolt else CyanElectric, monActive)
      drawSchematicLabel(textMeasurer, "مانیتور واحد ۲", w * 0.84f, h * 0.42f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "کد DIP: 002", w * 0.84f, h * 0.52f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.24f, h * 0.68f), Size(w * 0.30f, h * 0.26f), if (lockActive) EmeraldSafe else Color(0xFF64748B), lockActive)
      drawSchematicLabel(textMeasurer, "قفل نفررو (رله ۱)", w * 0.39f, h * 0.77f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "خروجی 12V", w * 0.39f, h * 0.87f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.60f, h * 0.68f), Size(w * 0.38f, h * 0.26f), if (lockActive) Color(0xFFFB7185) else Color(0xFF64748B), lockActive)
      drawSchematicLabel(textMeasurer, "برد جک پارکینگی", w * 0.79f, h * 0.77f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "رله خشک COM/NO", w * 0.79f, h * 0.87f, Color(0xFFFB7185), 8f, w, h)

      val bW = if (busActive || monActive) 3.dp.toPx() else thin
      val bEffect = if (busActive || monActive) dashEffect else null
      drawLine(CyanElectric, Offset(w * 0.27f, h * 0.28f), Offset(w * 0.36f, h * 0.28f), bW, pathEffect = bEffect)
      drawLine(AmberVolt, Offset(w * 0.27f, h * 0.36f), Offset(w * 0.36f, h * 0.36f), bW, pathEffect = bEffect)
      drawLine(CyanElectric, Offset(w * 0.60f, h * 0.24f), Offset(w * 0.70f, h * 0.14f), bW, pathEffect = bEffect)
      drawLine(AmberVolt, Offset(w * 0.60f, h * 0.29f), Offset(w * 0.70f, h * 0.19f), bW, pathEffect = bEffect)
      drawLine(CyanElectric, Offset(w * 0.60f, h * 0.36f), Offset(w * 0.70f, h * 0.43f), bW, pathEffect = bEffect)
      drawLine(AmberVolt, Offset(w * 0.60f, h * 0.41f), Offset(w * 0.70f, h * 0.48f), bW, pathEffect = bEffect)

      val lW = if (lockActive) 3.dp.toPx() else thin
      val lEffect = if (lockActive) dashEffect else null
      drawLine(EmeraldSafe, Offset(w * 0.12f, h * 0.54f), Offset(w * 0.12f, h * 0.76f), lW, pathEffect = lEffect)
      drawLine(EmeraldSafe, Offset(w * 0.12f, h * 0.76f), Offset(w * 0.24f, h * 0.76f), lW, pathEffect = lEffect)
      drawLine(Color(0xFFFB7185), Offset(w * 0.19f, h * 0.54f), Offset(w * 0.19f, h * 0.62f), lW, pathEffect = lEffect)
      drawLine(Color(0xFFFB7185), Offset(w * 0.19f, h * 0.62f), Offset(w * 0.79f, h * 0.62f), lW, pathEffect = lEffect)
      drawLine(Color(0xFFFB7185), Offset(w * 0.79f, h * 0.62f), Offset(w * 0.79f, h * 0.68f), lW, pathEffect = lEffect)
      return true
    }

    SchematicDiagramType.SECURITY_CCTV_ALARM -> {
      drawSchematicBox(Offset(w * 0.03f, h * 0.10f), Size(w * 0.28f, h * 0.36f), CyanElectric, highlight == "SENSOR")
      drawSchematicLabel(textMeasurer, "سنسور / دوربین", w * 0.17f, h * 0.21f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "PIR + EOL / BNC", w * 0.17f, h * 0.34f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.38f, h * 0.10f), Size(w * 0.28f, h * 0.48f), AmberVolt, highlight == "PANEL")
      drawSchematicLabel(textMeasurer, "پنل مرکزی / NVR", w * 0.52f, h * 0.23f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "ZONE / PoE / 12V", w * 0.52f, h * 0.37f, AmberVolt, 8f, w, h)
      drawSchematicLabel(textMeasurer, "باطری بکاپ ۱۲V", w * 0.52f, h * 0.49f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.72f, h * 0.10f), Size(w * 0.25f, h * 0.34f), CrimsonFault, highlight == "SIREN")
      drawSchematicLabel(textMeasurer, "آژیر / مانیتور", w * 0.845f, h * 0.21f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "SIREN + / -", w * 0.845f, h * 0.34f, CrimsonFault, 8f, w, h)

      drawSchematicBox(Offset(w * 0.38f, h * 0.68f), Size(w * 0.28f, h * 0.24f), EmeraldSafe, highlight == "POWER")
      drawSchematicLabel(textMeasurer, "تغذیه + باطری 7Ah", w * 0.52f, h * 0.80f, Color.White, 8.5f, w, h)

      drawLine(CyanElectric, Offset(w * 0.31f, h * 0.28f), Offset(w * 0.38f, h * 0.28f), lineW, pathEffect = dashEffect)
      drawLine(CrimsonFault, Offset(w * 0.66f, h * 0.26f), Offset(w * 0.72f, h * 0.26f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.52f, h * 0.58f), Offset(w * 0.52f, h * 0.68f), lineW)
      return true
    }

    SchematicDiagramType.HVAC_PUMP_CONTROL -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.24f), Offset(w * 0.22f, h * 0.24f), lineW, pathEffect = dashEffect)
      drawSchematicBox(Offset(w * 0.22f, h * 0.12f), Size(w * 0.26f, h * 0.44f), AmberVolt, highlight == "CONTROL")
      drawSchematicLabel(textMeasurer, "کلید / ست‌کنترل", w * 0.35f, h * 0.24f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "تند / کند / پمپ", w * 0.35f, h * 0.39f, AmberVolt, 8f, w, h)

      drawLine(CyanElectric, Offset(w * 0.48f, h * 0.24f), Offset(w * 0.66f, h * 0.24f), lineW, pathEffect = dashEffect)
      drawLine(AmberVolt, Offset(w * 0.48f, h * 0.42f), Offset(w * 0.66f, h * 0.42f), lineW, pathEffect = dashEffect)

      drawSchematicBox(Offset(w * 0.66f, h * 0.12f), Size(w * 0.30f, h * 0.52f), EmeraldSafe, highlight == "MOTOR")
      drawSchematicLabel(textMeasurer, "موتور / کمپرسور", w * 0.81f, h * 0.25f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "اصلی + کمکی + خازن", w * 0.81f, h * 0.40f, CyanElectric, 7.8f, w, h)
      drawSchematicLabel(textMeasurer, "ارت بدنه PE", w * 0.81f, h * 0.54f, WirePalette.EarthPE, 8f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.78f), Offset(w * 0.81f, h * 0.78f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.81f, h * 0.64f), Offset(w * 0.81f, h * 0.78f), lineW)
      drawSchematicLabel(textMeasurer, "N (نول مشترک موتور و پمپ)", w * 0.34f, h * 0.71f, WirePalette.NeutralN, 8.5f, w, h)
      return true
    }

    SchematicDiagramType.SOLAR_UPS_BACKUP -> {
      drawSchematicBox(Offset(w * 0.03f, h * 0.12f), Size(w * 0.22f, h * 0.38f), AmberVolt, highlight == "PV")
      drawSchematicLabel(textMeasurer, "پنل خورشیدی", w * 0.14f, h * 0.25f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "PV + / -", w * 0.14f, h * 0.38f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.33f, h * 0.12f), Size(w * 0.28f, h * 0.40f), EmeraldSafe, highlight == "INVERTER")
      drawSchematicLabel(textMeasurer, "اینورتر / MPPT", w * 0.47f, h * 0.24f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "DC ← AC 220V", w * 0.47f, h * 0.38f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.33f, h * 0.64f), Size(w * 0.28f, h * 0.28f), CyanElectric, highlight == "BATTERY")
      drawSchematicLabel(textMeasurer, "باتری بکاپ ۱۲/۲۴V", w * 0.47f, h * 0.78f, Color.White, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.14f), Size(w * 0.27f, h * 0.38f), CyanElectric, highlight == "LOAD")
      drawSchematicLabel(textMeasurer, "مصرف‌کننده ضروری", w * 0.835f, h * 0.27f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "چنج‌اور AC 220V", w * 0.835f, h * 0.40f, CyanElectric, 8f, w, h)

      drawLine(AmberVolt, Offset(w * 0.25f, h * 0.30f), Offset(w * 0.33f, h * 0.30f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.47f, h * 0.52f), Offset(w * 0.47f, h * 0.64f), lineW, pathEffect = dashEffect)
      drawLine(CyanElectric, Offset(w * 0.61f, h * 0.30f), Offset(w * 0.70f, h * 0.30f), lineW, pathEffect = dashEffect)
      return true
    }

    else -> return false
  }
}
