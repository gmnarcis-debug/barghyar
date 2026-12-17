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

internal fun DrawScope.drawIndustrialSchematic(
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
    SchematicDiagramType.INDUSTRIAL_COMPONENTS -> {
      val kmActive = highlight == "CONTACTOR"
      val olActive = highlight == "OVERLOAD"
      val pbActive = highlight == "PUSH"

      drawSchematicBox(Offset(w * 0.03f, h * 0.12f), Size(w * 0.30f, h * 0.72f), if (kmActive) AmberVolt else CyanElectric, kmActive)
      drawSchematicLabel(textMeasurer, "کنتاکتور (KM)", w * 0.18f, h * 0.24f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "قدرت: 1L1..6T3", w * 0.18f, h * 0.40f, AmberVolt, 8f, w, h)
      drawSchematicLabel(textMeasurer, "فرمان: 13-14 NO", w * 0.18f, h * 0.54f, CyanElectric, 8f, w, h)
      drawSchematicLabel(textMeasurer, "بوبین: A1 - A2", w * 0.18f, h * 0.68f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.37f, h * 0.12f), Size(w * 0.28f, h * 0.72f), if (olActive) AmberVolt else EmeraldSafe, olActive)
      drawSchematicLabel(textMeasurer, "بی‌متال (OLR)", w * 0.51f, h * 0.24f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "95-96: NC قطع", w * 0.51f, h * 0.42f, CrimsonFault, 8f, w, h)
      drawSchematicLabel(textMeasurer, "97-98: NO خطا", w * 0.51f, h * 0.56f, AmberVolt, 8f, w, h)
      drawSchematicLabel(textMeasurer, "تنظیم جریان In", w * 0.51f, h * 0.70f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.69f, h * 0.12f), Size(w * 0.28f, h * 0.34f), if (pbActive) CrimsonFault else Color(0xFF64748B), pbActive)
      drawSchematicLabel(textMeasurer, "شستی استاپ (NC)", w * 0.83f, h * 0.23f, CrimsonFault, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "ترمینال 1 - 2", w * 0.83f, h * 0.36f, Color.White, 8f, w, h)

      drawSchematicBox(Offset(w * 0.69f, h * 0.50f), Size(w * 0.28f, h * 0.34f), if (pbActive) EmeraldSafe else Color(0xFF64748B), pbActive)
      drawSchematicLabel(textMeasurer, "شستی استارت (NO)", w * 0.83f, h * 0.61f, EmeraldSafe, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "ترمینال 3 - 4", w * 0.83f, h * 0.74f, Color.White, 8f, w, h)
      return true
    }

    SchematicDiagramType.DOL_SELF_HOLDING -> {
      // Top half: 3-phase power circuit
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.12f), Offset(w * 0.68f, h * 0.12f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.PhaseL2, Offset(w * 0.04f, h * 0.22f), Offset(w * 0.68f, h * 0.22f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.PhaseL3, Offset(w * 0.04f, h * 0.32f), Offset(w * 0.68f, h * 0.32f), lineW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "L1/L2/L3", w * 0.10f, h * 0.05f, WirePalette.PhaseL1, 8f, w, h)

      drawSchematicBox(Offset(w * 0.28f, h * 0.07f), Size(w * 0.16f, h * 0.30f), AmberVolt, false)
      drawSchematicLabel(textMeasurer, "KM1", w * 0.36f, h * 0.22f, Color.White, 9f, w, h)

      drawSchematicBox(Offset(w * 0.48f, h * 0.07f), Size(w * 0.14f, h * 0.30f), EmeraldSafe, false)
      drawSchematicLabel(textMeasurer, "OLR", w * 0.55f, h * 0.22f, Color.White, 8.5f, w, h)

      val motorActive = highlight == "MOTOR"
      drawCircle(if (motorActive) AmberVolt else EmeraldSafe, 18.dp.toPx(), Offset(w * 0.82f, h * 0.22f), style = Stroke(2.5.dp.toPx()))
      drawSchematicLabel(textMeasurer, "M3~", w * 0.82f, h * 0.22f, Color.White, 9f, w, h)
      drawLine(WirePalette.PhaseL1, Offset(w * 0.62f, h * 0.12f), Offset(w * 0.74f, h * 0.16f), lineW)
      drawLine(WirePalette.PhaseL2, Offset(w * 0.62f, h * 0.22f), Offset(w * 0.73f, h * 0.22f), lineW)
      drawLine(WirePalette.PhaseL3, Offset(w * 0.62f, h * 0.32f), Offset(w * 0.74f, h * 0.28f), lineW)

      // Bottom half: Control circuit (6A -> 95-96 -> Stop 1-2 -> Start 3-4 || 13-14 -> A1-A2)
      val stopActive = highlight == "STOP"
      val holdActive = highlight == "SELF_HOLD"
      drawSchematicLabel(textMeasurer, "مدار فرمان ۲۲۰V", w * 0.14f, h * 0.46f, CyanElectric, 8.5f, w, h)
      drawLine(CyanElectric, Offset(w * 0.04f, h * 0.58f), Offset(w * 0.14f, h * 0.58f), if (stopActive) hiW else lineW, pathEffect = dashEffect)

      drawSchematicBox(Offset(w * 0.14f, h * 0.49f), Size(w * 0.16f, h * 0.18f), if (stopActive) AmberVolt else CyanElectric, stopActive)
      drawSchematicLabel(textMeasurer, "95-96", w * 0.22f, h * 0.58f, Color.White, 8f, w, h)

      drawLine(CyanElectric, Offset(w * 0.30f, h * 0.58f), Offset(w * 0.34f, h * 0.58f), lineW)
      drawSchematicBox(Offset(w * 0.34f, h * 0.49f), Size(w * 0.16f, h * 0.18f), if (stopActive) CrimsonFault else Color.White, stopActive)
      drawSchematicLabel(textMeasurer, "Stop 1-2", w * 0.42f, h * 0.58f, CrimsonFault, 8f, w, h)

      drawLine(CyanElectric, Offset(w * 0.50f, h * 0.58f), Offset(w * 0.54f, h * 0.58f), lineW)
      drawSchematicBox(Offset(w * 0.54f, h * 0.49f), Size(w * 0.16f, h * 0.18f), if (holdActive) AmberVolt else EmeraldSafe, holdActive)
      drawSchematicLabel(textMeasurer, "Start 3-4", w * 0.62f, h * 0.58f, EmeraldSafe, 7.8f, w, h)

      // Self-hold parallel branch 13-14 below Start
      drawSchematicBox(Offset(w * 0.54f, h * 0.72f), Size(w * 0.16f, h * 0.18f), if (holdActive) AmberVolt else CyanElectric, holdActive)
      drawSchematicLabel(textMeasurer, "13-14 NO", w * 0.62f, h * 0.81f, AmberVolt, 8f, w, h)
      drawLine(AmberVolt, Offset(w * 0.52f, h * 0.58f), Offset(w * 0.52f, h * 0.81f), if (holdActive) hiW else lineW)
      drawLine(AmberVolt, Offset(w * 0.52f, h * 0.81f), Offset(w * 0.54f, h * 0.81f), if (holdActive) hiW else lineW)
      drawLine(AmberVolt, Offset(w * 0.70f, h * 0.81f), Offset(w * 0.73f, h * 0.81f), if (holdActive) hiW else lineW)
      drawLine(AmberVolt, Offset(w * 0.73f, h * 0.58f), Offset(w * 0.73f, h * 0.81f), if (holdActive) hiW else lineW)

      drawLine(CyanElectric, Offset(w * 0.70f, h * 0.58f), Offset(w * 0.78f, h * 0.58f), lineW, pathEffect = dashEffect)
      drawSchematicBox(Offset(w * 0.78f, h * 0.49f), Size(w * 0.18f, h * 0.22f), AmberVolt, true)
      drawSchematicLabel(textMeasurer, "بوبین A1-A2", w * 0.87f, h * 0.60f, Color.White, 8f, w, h)

      drawLine(WirePalette.NeutralN, Offset(w * 0.87f, h * 0.71f), Offset(w * 0.87f, h * 0.92f), lineW)
      drawLine(WirePalette.NeutralN, Offset(w * 0.87f, h * 0.92f), Offset(w * 0.04f, h * 0.92f), lineW)
      drawSchematicLabel(textMeasurer, "نول (N)", w * 0.22f, h * 0.86f, WirePalette.NeutralN, 8f, w, h)
      return true
    }

    SchematicDiagramType.FORWARD_REVERSE_INTERLOCK -> {
      val powerActive = highlight == "POWER"
      val lockActive = highlight == "INTERLOCK"

      // K1 Forward & K2 Reverse Power blocks
      drawSchematicBox(Offset(w * 0.04f, h * 0.08f), Size(w * 0.28f, h * 0.34f), if (powerActive) AmberVolt else CyanElectric, powerActive)
      drawSchematicLabel(textMeasurer, "K1 راست‌گرد", w * 0.18f, h * 0.19f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "L1-L2-L3 مستقیم", w * 0.18f, h * 0.32f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.04f, h * 0.50f), Size(w * 0.28f, h * 0.34f), if (powerActive) AmberVolt else AmberVolt, powerActive)
      drawSchematicLabel(textMeasurer, "K2 چپ‌گرد", w * 0.18f, h * 0.61f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "L2-L1-L3 (جابجا)", w * 0.18f, h * 0.74f, AmberVolt, 7.8f, w, h)

      // Interlock Control block
      drawSchematicBox(Offset(w * 0.40f, h * 0.12f), Size(w * 0.28f, h * 0.68f), if (lockActive) CrimsonFault else CyanElectric, lockActive)
      drawSchematicLabel(textMeasurer, "اینترلاک متقابل", w * 0.54f, h * 0.24f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "21-22 K2 → A1(K1)", w * 0.54f, h * 0.42f, CrimsonFault, 8f, w, h)
      drawSchematicLabel(textMeasurer, "21-22 K1 → A1(K2)", w * 0.54f, h * 0.58f, CrimsonFault, 8f, w, h)
      drawSchematicLabel(textMeasurer, "+ قفل مکانیکی", w * 0.54f, h * 0.71f, EmeraldSafe, 7.8f, w, h)

      // Motor 3~
      drawCircle(EmeraldSafe, 22.dp.toPx(), Offset(w * 0.84f, h * 0.46f), style = Stroke(2.5.dp.toPx()))
      drawSchematicLabel(textMeasurer, "M3~", w * 0.84f, h * 0.41f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "FWD / REV", w * 0.84f, h * 0.52f, EmeraldSafe, 7.5f, w, h)

      drawLine(WirePalette.PhaseL1, Offset(w * 0.32f, h * 0.24f), Offset(w * 0.40f, h * 0.24f), lineW, pathEffect = dashEffect)
      drawLine(AmberVolt, Offset(w * 0.32f, h * 0.66f), Offset(w * 0.40f, h * 0.66f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.68f, h * 0.46f), Offset(w * 0.76f, h * 0.46f), lineW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.STAR_DELTA_TIMER -> {
      val m6Active = highlight == "MOTOR_6"
      val tmrActive = highlight == "TIMER"
      val lockActive = highlight == "INTERLOCK"

      drawSchematicBox(Offset(w * 0.03f, h * 0.08f), Size(w * 0.26f, h * 0.26f), AmberVolt, false)
      drawSchematicLabel(textMeasurer, "KM (اصلی)", w * 0.16f, h * 0.21f, Color.White, 9f, w, h)

      drawSchematicBox(Offset(w * 0.03f, h * 0.39f), Size(w * 0.26f, h * 0.26f), if (lockActive) AmberVolt else CyanElectric, lockActive)
      drawSchematicLabel(textMeasurer, "KY (ستاره)", w * 0.16f, h * 0.52f, Color.White, 9f, w, h)

      drawSchematicBox(Offset(w * 0.03f, h * 0.70f), Size(w * 0.26f, h * 0.25f), if (lockActive) AmberVolt else EmeraldSafe, lockActive)
      drawSchematicLabel(textMeasurer, "KD (مثلث)", w * 0.16f, h * 0.82f, Color.White, 9f, w, h)

      drawSchematicBox(Offset(w * 0.37f, h * 0.16f), Size(w * 0.26f, h * 0.62f), if (tmrActive) AmberVolt else CyanElectric, tmrActive)
      drawSchematicLabel(textMeasurer, "تایمر Y/Δ", w * 0.50f, h * 0.30f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "ستاره: ۳ تا ۵ ثانیه", w * 0.50f, h * 0.46f, CyanElectric, 7.8f, w, h)
      drawSchematicLabel(textMeasurer, "مکث: 50ms", w * 0.50f, h * 0.58f, CrimsonFault, 8f, w, h)
      drawSchematicLabel(textMeasurer, "اینترلاک NC", w * 0.50f, h * 0.70f, EmeraldSafe, 7.8f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.14f), Size(w * 0.27f, h * 0.70f), if (m6Active) AmberVolt else EmeraldSafe, m6Active)
      drawSchematicLabel(textMeasurer, "موتور ۶ سر", w * 0.835f, h * 0.28f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "U1, V1, W1", w * 0.835f, h * 0.44f, AmberVolt, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "U2, V2, W2", w * 0.835f, h * 0.58f, CyanElectric, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "(بدون پل برنجی)", w * 0.835f, h * 0.72f, CrimsonFault, 7.5f, w, h)

      drawLine(AmberVolt, Offset(w * 0.29f, h * 0.21f), Offset(w * 0.70f, h * 0.36f), lineW, pathEffect = dashEffect)
      drawLine(CyanElectric, Offset(w * 0.29f, h * 0.52f), Offset(w * 0.37f, h * 0.52f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.29f, h * 0.82f), Offset(w * 0.70f, h * 0.62f), lineW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.SEQUENTIAL_PUMPS -> {
      val ctrlActive = highlight == "CONTROL"
      val olActive = highlight == "OVERLOAD"

      drawSchematicBox(Offset(w * 0.03f, h * 0.10f), Size(w * 0.28f, h * 0.36f), CyanElectric, ctrlActive)
      drawSchematicLabel(textMeasurer, "پمپ ۱ (K1)", w * 0.17f, h * 0.22f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "خروجی 13-14 NO", w * 0.17f, h * 0.36f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.38f, h * 0.10f), Size(w * 0.26f, h * 0.36f), AmberVolt, olActive)
      drawSchematicLabel(textMeasurer, "شرط و حفاظت", w * 0.51f, h * 0.22f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "فلوتر / ۹۵-۹۶", w * 0.51f, h * 0.36f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.70f, h * 0.10f), Size(w * 0.27f, h * 0.36f), EmeraldSafe, ctrlActive)
      drawSchematicLabel(textMeasurer, "پمپ ۲ (K2)", w * 0.835f, h * 0.22f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "وابسته به K1", w * 0.835f, h * 0.36f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.18f, h * 0.60f), Size(w * 0.64f, h * 0.30f), Color(0xFF64748B), false)
      drawSchematicLabel(textMeasurer, "توقف همزمان با تریپ بی‌متال ۱ یا فشارسنج سطح", w * 0.50f, h * 0.75f, Color(0xFFCBD5E1), 8.2f, w, h)

      drawLine(CyanElectric, Offset(w * 0.31f, h * 0.28f), Offset(w * 0.38f, h * 0.28f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.64f, h * 0.28f), Offset(w * 0.70f, h * 0.28f), lineW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.PHASE_FAILURE_PROTECTION -> {
      val relayActive = highlight == "PHASE_RELAY"
      val ctrlActive = highlight == "CONTROL"

      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.16f), Offset(w * 0.26f, h * 0.16f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.PhaseL2, Offset(w * 0.04f, h * 0.28f), Offset(w * 0.26f, h * 0.28f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.PhaseL3, Offset(w * 0.04f, h * 0.40f), Offset(w * 0.26f, h * 0.40f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.52f), Offset(w * 0.26f, h * 0.52f), lineW)

      drawSchematicBox(Offset(w * 0.26f, h * 0.10f), Size(w * 0.30f, h * 0.50f), if (relayActive) AmberVolt else CyanElectric, relayActive)
      drawSchematicLabel(textMeasurer, "رله کنترل فاز", w * 0.41f, h * 0.22f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "توالی + افت/اضافه‌ولتاژ", w * 0.41f, h * 0.35f, CyanElectric, 7.5f, w, h)
      drawSchematicLabel(textMeasurer, "رله خروجی: 15-18", w * 0.41f, h * 0.49f, EmeraldSafe, 8f, w, h)

      drawLine(EmeraldSafe, Offset(w * 0.56f, h * 0.42f), Offset(w * 0.70f, h * 0.42f), if (ctrlActive) hiW else lineW, pathEffect = dashEffect)
      drawSchematicBox(Offset(w * 0.70f, h * 0.20f), Size(w * 0.27f, h * 0.44f), if (ctrlActive) AmberVolt else EmeraldSafe, ctrlActive)
      drawSchematicLabel(textMeasurer, "مدار فرمان", w * 0.835f, h * 0.34f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "95 بی‌متال ← A1", w * 0.835f, h * 0.50f, EmeraldSafe, 8f, w, h)

      drawSchematicLabel(textMeasurer, "اتصال ورودی کنترل فاز همیشه قبل از کنتاکتور قدرت", w * 0.50f, h * 0.80f, AmberVolt, 8.5f, w, h)
      return true
    }

    SchematicDiagramType.IMPULSE_RELAY -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.22f), Offset(w * 0.94f, h * 0.22f), lineW)
      drawSchematicBox(Offset(w * 0.06f, h * 0.36f), Size(w * 0.24f, h * 0.34f), if (highlight == "PUSH") AmberVolt else CyanElectric, highlight == "PUSH")
      drawSchematicLabel(textMeasurer, "شستی‌های موازی", w * 0.18f, h * 0.48f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "۲ سیم به A1", w * 0.18f, h * 0.60f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.38f, h * 0.32f), Size(w * 0.26f, h * 0.44f), AmberVolt, true)
      drawSchematicLabel(textMeasurer, "رله ضربه‌ای", w * 0.51f, h * 0.46f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "A1-A2 / 1-2", w * 0.51f, h * 0.60f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.72f, h * 0.36f), Size(w * 0.24f, h * 0.34f), if (highlight == "LAMP") AmberVolt else EmeraldSafe, highlight == "LAMP")
      drawSchematicLabel(textMeasurer, "چراغ‌های سوله", w * 0.84f, h * 0.53f, Color.White, 8.5f, w, h)

      drawLine(CyanElectric, Offset(w * 0.30f, h * 0.54f), Offset(w * 0.38f, h * 0.54f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.SwitchedPhase, Offset(w * 0.64f, h * 0.54f), Offset(w * 0.72f, h * 0.54f), lineW, pathEffect = dashEffect)
      drawLine(WirePalette.NeutralN, Offset(w * 0.04f, h * 0.86f), Offset(w * 0.94f, h * 0.86f), lineW)
      return true
    }

    SchematicDiagramType.VFD_MOTOR_DRIVE -> {
      drawSchematicBox(Offset(w * 0.03f, h * 0.12f), Size(w * 0.22f, h * 0.42f), WirePalette.PhaseL1, highlight == "POWER")
      drawSchematicLabel(textMeasurer, "ورودی L1-L2-L3", w * 0.14f, h * 0.26f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "یا 1~ 220V", w * 0.14f, h * 0.40f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.33f, h * 0.08f), Size(w * 0.32f, h * 0.54f), CyanElectric, highlight == "DRIVE" || highlight == "CONTROL")
      drawSchematicLabel(textMeasurer, "اینورتر VFD", w * 0.49f, h * 0.20f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "U - V - W + PE", w * 0.49f, h * 0.33f, EmeraldSafe, 8f, w, h)
      drawSchematicLabel(textMeasurer, "DI1/COM + 10V/AI1", w * 0.49f, h * 0.47f, CyanElectric, 7.5f, w, h)

      drawSchematicBox(Offset(w * 0.72f, h * 0.12f), Size(w * 0.25f, h * 0.42f), EmeraldSafe, highlight == "MOTOR")
      drawSchematicLabel(textMeasurer, "موتور سه‌فاز", w * 0.845f, h * 0.26f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "دور متغیر Hz", w * 0.845f, h * 0.40f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.14f, h * 0.70f), Size(w * 0.34f, h * 0.22f), AmberVolt, highlight == "CONTROL")
      drawSchematicLabel(textMeasurer, "کلید فرمان + پتانسیومتر", w * 0.31f, h * 0.81f, Color.White, 8f, w, h)

      drawSchematicBox(Offset(w * 0.54f, h * 0.70f), Size(w * 0.34f, h * 0.22f), CrimsonFault, highlight == "BRAKE")
      drawSchematicLabel(textMeasurer, "مقاومت ترمز BR+/BR-", w * 0.71f, h * 0.81f, CrimsonFault, 8f, w, h)

      drawLine(WirePalette.PhaseL1, Offset(w * 0.25f, h * 0.33f), Offset(w * 0.33f, h * 0.33f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.65f, h * 0.33f), Offset(w * 0.72f, h * 0.33f), lineW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.ATS_GENERATOR_CHANGEOVER -> {
      drawSchematicBox(Offset(w * 0.03f, h * 0.08f), Size(w * 0.26f, h * 0.32f), CyanElectric, highlight == "GRID")
      drawSchematicLabel(textMeasurer, "برق شهر (K_Grid)", w * 0.16f, h * 0.24f, Color.White, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.03f, h * 0.56f), Size(w * 0.26f, h * 0.32f), AmberVolt, highlight == "GEN")
      drawSchematicLabel(textMeasurer, "ژنراتور (K_Gen)", w * 0.16f, h * 0.72f, Color.White, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.37f, h * 0.22f), Size(w * 0.28f, h * 0.54f), CrimsonFault, highlight == "INTERLOCK")
      drawSchematicLabel(textMeasurer, "کنترلر ATS", w * 0.51f, h * 0.36f, Color.White, 9.5f, w, h)
      drawSchematicLabel(textMeasurer, "اینترلاک مکانیکی/الکتریکی", w * 0.51f, h * 0.50f, CrimsonFault, 7.3f, w, h)
      drawSchematicLabel(textMeasurer, "تاخیر انتقال 3..5s", w * 0.51f, h * 0.64f, AmberVolt, 7.8f, w, h)

      drawSchematicBox(Offset(w * 0.72f, h * 0.30f), Size(w * 0.25f, h * 0.38f), EmeraldSafe, highlight == "LOAD")
      drawSchematicLabel(textMeasurer, "شینه بار اضطراری", w * 0.845f, h * 0.49f, Color.White, 8.5f, w, h)

      drawLine(CyanElectric, Offset(w * 0.29f, h * 0.24f), Offset(w * 0.37f, h * 0.34f), lineW, pathEffect = dashEffect)
      drawLine(AmberVolt, Offset(w * 0.29f, h * 0.72f), Offset(w * 0.37f, h * 0.62f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.65f, h * 0.49f), Offset(w * 0.72f, h * 0.49f), lineW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.CT_METERING_CAPACITOR -> {
      drawLine(WirePalette.PhaseL1, Offset(w * 0.04f, h * 0.22f), Offset(w * 0.94f, h * 0.22f), hiW, pathEffect = dashEffect)
      drawSchematicLabel(textMeasurer, "شینه سه‌فاز (P1 → P2)", w * 0.24f, h * 0.12f, WirePalette.PhaseL1, 8.5f, w, h)

      drawSchematicBox(Offset(w * 0.12f, h * 0.34f), Size(w * 0.26f, h * 0.44f), CyanElectric, highlight == "CT")
      drawSchematicLabel(textMeasurer, "ترانس جریان CT", w * 0.25f, h * 0.48f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "ثانویه S1 - S2(PE)", w * 0.25f, h * 0.64f, CyanElectric, 8f, w, h)

      drawSchematicBox(Offset(w * 0.44f, h * 0.34f), Size(w * 0.24f, h * 0.44f), AmberVolt, highlight == "REGULATOR")
      drawSchematicLabel(textMeasurer, "رگولاتور / آمپرمتر", w * 0.56f, h * 0.48f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "Cosφ = 0.98", w * 0.56f, h * 0.64f, AmberVolt, 8f, w, h)

      drawSchematicBox(Offset(w * 0.74f, h * 0.34f), Size(w * 0.23f, h * 0.44f), EmeraldSafe, highlight == "CAPACITOR")
      drawSchematicLabel(textMeasurer, "بانک خازن", w * 0.855f, h * 0.48f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "کنتاکتور پیش‌شارژ", w * 0.855f, h * 0.64f, EmeraldSafe, 7.5f, w, h)

      drawLine(CyanElectric, Offset(w * 0.38f, h * 0.56f), Offset(w * 0.44f, h * 0.56f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.68f, h * 0.56f), Offset(w * 0.74f, h * 0.56f), lineW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.INDUSTRIAL_SENSORS_PLC -> {
      drawSchematicBox(Offset(w * 0.03f, h * 0.08f), Size(w * 0.22f, h * 0.32f), AmberVolt, highlight == "POWER")
      drawSchematicLabel(textMeasurer, "منبع 24V DC", w * 0.14f, h * 0.24f, Color.White, 9f, w, h)

      drawSchematicBox(Offset(w * 0.03f, h * 0.50f), Size(w * 0.26f, h * 0.40f), CyanElectric, highlight == "SENSOR")
      drawSchematicLabel(textMeasurer, "سنسور PNP / NPN", w * 0.16f, h * 0.62f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "قهوه‌ای+ / آبی- / مشکی", w * 0.16f, h * 0.76f, CyanElectric, 7.5f, w, h)

      drawSchematicBox(Offset(w * 0.37f, h * 0.16f), Size(w * 0.28f, h * 0.64f), EmeraldSafe, highlight == "PLC")
      drawSchematicLabel(textMeasurer, "مینی PLC / لوگو", w * 0.51f, h * 0.30f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "ورودی دیجیتال I1..I8", w * 0.51f, h * 0.46f, CyanElectric, 7.8f, w, h)
      drawSchematicLabel(textMeasurer, "خروجی رله‌ای Q1..Q4", w * 0.51f, h * 0.62f, EmeraldSafe, 7.8f, w, h)

      drawSchematicBox(Offset(w * 0.72f, h * 0.26f), Size(w * 0.25f, h * 0.44f), AmberVolt, highlight == "ACTUATOR")
      drawSchematicLabel(textMeasurer, "عملگر / شیر برقی", w * 0.845f, h * 0.42f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "رله / SSR / بوبین", w * 0.845f, h * 0.56f, AmberVolt, 7.8f, w, h)

      drawLine(AmberVolt, Offset(w * 0.14f, h * 0.40f), Offset(w * 0.14f, h * 0.50f), lineW)
      drawLine(CyanElectric, Offset(w * 0.29f, h * 0.66f), Offset(w * 0.37f, h * 0.46f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.65f, h * 0.52f), Offset(w * 0.72f, h * 0.52f), lineW, pathEffect = dashEffect)
      return true
    }

    SchematicDiagramType.PANEL_TROUBLESHOOTING -> {
      val testActive = highlight == "TEST"
      val motorActive = highlight == "MOTOR"

      drawSchematicBox(Offset(w * 0.04f, h * 0.12f), Size(w * 0.28f, h * 0.46f), if (testActive) AmberVolt else CyanElectric, testActive)
      drawSchematicLabel(textMeasurer, "مولتی‌متر ۷۵۰V AC", w * 0.18f, h * 0.26f, Color.White, 8.5f, w, h)
      drawSchematicLabel(textMeasurer, "مشکی: ثابت روی N", w * 0.18f, h * 0.42f, Color(0xFFCBD5E1), 7.8f, w, h)

      drawSchematicBox(Offset(w * 0.38f, h * 0.12f), Size(w * 0.32f, h * 0.46f), CyanElectric, testActive)
      drawSchematicLabel(textMeasurer, "تست زنجیره فرمان", w * 0.54f, h * 0.25f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "فیوز ← 95-96 ← Stop ← A1", w * 0.54f, h * 0.42f, AmberVolt, 7.6f, w, h)

      drawSchematicBox(Offset(w * 0.74f, h * 0.12f), Size(w * 0.23f, h * 0.46f), if (motorActive) AmberVolt else EmeraldSafe, motorActive)
      drawSchematicLabel(textMeasurer, "کلمپ آمپر", w * 0.855f, h * 0.26f, Color.White, 9f, w, h)
      drawSchematicLabel(textMeasurer, "تعادل ۳ فاز", w * 0.855f, h * 0.42f, EmeraldSafe, 8f, w, h)

      drawSchematicBox(Offset(w * 0.08f, h * 0.68f), Size(w * 0.84f, h * 0.22f), CrimsonFault, false)
      drawSchematicLabel(textMeasurer, "قانون طلایی: قطع برق و تست میگر پیش از اتصال موتور + رعایت LOTO", w * 0.50f, h * 0.79f, CrimsonFault, 8f, w, h)

      drawLine(AmberVolt, Offset(w * 0.32f, h * 0.35f), Offset(w * 0.38f, h * 0.35f), lineW, pathEffect = dashEffect)
      drawLine(EmeraldSafe, Offset(w * 0.70f, h * 0.35f), Offset(w * 0.74f, h * 0.35f), lineW, pathEffect = dashEffect)
      return true
    }

    else -> return false
  }
}
