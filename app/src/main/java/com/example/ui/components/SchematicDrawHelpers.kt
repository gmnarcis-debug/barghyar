package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.tutorial.SchematicDiagramType
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CrimsonFault
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.WirePalette

internal fun DrawScope.drawSchematicLabel(
  textMeasurer: TextMeasurer,
  text: String,
  centerX: Float,
  centerY: Float,
  color: Color,
  fontSizeSp: Float = 9f,
  maxW: Float,
  maxH: Float,
) {
  val measured =
    textMeasurer.measure(
      text = AnnotatedString(text),
      style = TextStyle(color = color, fontSize = fontSizeSp.sp, fontWeight = FontWeight.SemiBold),
    )
  val x =
    (centerX - measured.size.width / 2f).coerceIn(
      2f,
      (maxW - measured.size.width - 2f).coerceAtLeast(2f),
    )
  val y =
    (centerY - measured.size.height / 2f).coerceIn(
      2f,
      (maxH - measured.size.height - 2f).coerceAtLeast(2f),
    )
  drawText(textLayoutResult = measured, topLeft = Offset(x, y))
}

internal fun DrawScope.drawSchematicBox(
  topLeft: Offset,
  boxSize: Size,
  borderColor: Color,
  isHighlighted: Boolean,
) {
  val r = 7.dp.toPx()
  drawRoundRect(
    color = if (isHighlighted) borderColor.copy(alpha = 0.14f) else Color(0xFF0E1B2E),
    topLeft = topLeft,
    size = boxSize,
    cornerRadius = CornerRadius(r, r),
  )
  drawRoundRect(
    color = borderColor,
    topLeft = topLeft,
    size = boxSize,
    cornerRadius = CornerRadius(r, r),
    style = Stroke(width = if (isHighlighted) 2.5.dp.toPx() else 1.5.dp.toPx()),
  )
}

internal fun schematicLegendItems(diagramType: SchematicDiagramType): List<Pair<Color, String>> =
  when (diagramType) {
    SchematicDiagramType.BASICS_PHASE_NEUTRAL_EARTH ->
      listOf(
        WirePalette.PhaseL1 to "L: فاز (۲۲۰V AC)",
        WirePalette.NeutralN to "N: نول (۰V)",
        WirePalette.EarthPE to "PE: ارت حفاظتی",
      )
    SchematicDiagramType.SINGLE_POLE_SWITCH ->
      listOf(
        WirePalette.PhaseL1 to "فاز دائم به کلید",
        WirePalette.SwitchedPhase to "برگشت کلید (L')",
        WirePalette.NeutralN to "نول مستقیم لامپ",
      )
    SchematicDiagramType.DOUBLE_POLE_CHANDELIER ->
      listOf(
        WirePalette.PhaseL1 to "L مشترک ورودی",
        WirePalette.SwitchedPhase to "L1': گروه لامپ ۱",
        AmberVolt to "L2': گروه لامپ ۲",
        WirePalette.NeutralN to "نول + PE بدنه",
      )
    SchematicDiagramType.TWO_WAY_STAIR_SWITCH ->
      listOf(
        WirePalette.PhaseL1 to "فاز به COM تبدیل ۱",
        CyanElectric to "T1 / T2: دو سیم رابط",
        WirePalette.SwitchedPhase to "برگشت COM2 به لامپ",
      )
    SchematicDiagramType.INTERMEDIATE_CROSS_SWITCH ->
      listOf(
        WirePalette.PhaseL1 to "فاز به COM تبدیل ۱",
        AmberVolt to "کلید صلیبی ۴ پل وسط",
        CyanElectric to "مسیر ضربدری T1/T2",
        WirePalette.NeutralN to "نول لامپ",
      )
    SchematicDiagramType.DIMMER_LED_DRIVER ->
      listOf(
        WirePalette.PhaseL1 to "ورودی ۲۲۰V به دیمر",
        AmberVolt to "خروجی کنترل‌شونده به درایور",
        EmeraldSafe to "+/- 12V/24V DC ریسه",
      )
    SchematicDiagramType.SOCKET_RCD_PROTECTION ->
      listOf(
        CyanElectric to "محافظ جان RCD 30mA",
        WirePalette.PhaseL1 to "فاز خروجی MCB 16A",
        WirePalette.NeutralN to "شینه نول ایزوله",
        WirePalette.EarthPE to "ارت وسط پریز (PE)",
      )
    SchematicDiagramType.EARTHING_BONDING_SYSTEM ->
      listOf(
        WirePalette.EarthPE to "سیم مسی چاه ارت (PE)",
        EmeraldSafe to "هم‌بندی بدنه، لوله‌ها و شینه",
        AmberVolt to "جعبه تست ارت (< ۲ اهم)",
      )
    SchematicDiagramType.STAIRCASE_TIMER ->
      listOf(
        WirePalette.PhaseL1 to "L: فاز دائم تایمر",
        CyanElectric to "3: شستی‌های موازی طبقات",
        WirePalette.SwitchedPhase to "4: خروجی لامپ راه‌پله",
        WirePalette.NeutralN to "N: نول مشترک",
      )
    SchematicDiagramType.PHOTOCELL_MOTION_SENSOR ->
      listOf(
        WirePalette.PhaseL1 to "مشکی/L: ورودی فاز",
        WirePalette.NeutralN to "سفید/آبی: نول سنسور",
        WirePalette.SwitchedPhase to "قرمز/A: خروجی به لامپ",
      )
    SchematicDiagramType.AUDIO_INTERCOM_5_WIRE ->
      listOf(
        CyanElectric to "A/1: صدا رفت",
        AmberVolt to "B/2: صدا برگشت",
        Color(0xFFE2E8F0) to "C/3: منفی مشترک",
        WirePalette.PhaseL1 to "Z: زنگ واحد",
        EmeraldSafe to "D / 12V AC: قفل درب",
      )
    SchematicDiagramType.VIDEO_INTERCOM_4_WIRE ->
      listOf(
        CyanElectric to "۱ سفید: صدا",
        Color(0xFF94A3B8) to "۲ مشکی: GND",
        WirePalette.PhaseL1 to "۳ قرمز: +12V",
        AmberVolt to "۴ زرد: تصویر",
        EmeraldSafe to "قفل: ترانس مجزا 12V AC",
      )
    SchematicDiagramType.DIGITAL_IP_INTERCOM ->
      listOf(
        CyanElectric to "Bus 2W / Cat6 PoE",
        AmberVolt to "آدرس‌دهی واحد (ID)",
        EmeraldSafe to "رله ۱: قفل نفررو",
        Color(0xFFFB7185) to "رله ۲: جک پارکینگ (Dry)",
      )
    SchematicDiagramType.SECURITY_CCTV_ALARM ->
      listOf(
        CyanElectric to "دوربین PoE / کواکسیال BNC",
        AmberVolt to "زون دزدگیر + مقاومت EOL",
        EmeraldSafe to "باطری بکاپ ۱۲V DC",
        CrimsonFault to "خروجی آژیر / فلاشر",
      )
    SchematicDiagramType.HVAC_PUMP_CONTROL ->
      listOf(
        WirePalette.PhaseL1 to "ورودی فاز به کلید/ترموستات",
        CyanElectric to "دور کند / فرمان پمپ",
        AmberVolt to "دور تند / سیم‌پیچ کمکی + خازن",
        WirePalette.NeutralN to "نول مشترک موتور",
      )
    SchematicDiagramType.SOLAR_UPS_BACKUP ->
      listOf(
        AmberVolt to "PV +/- پنل خورشیدی",
        EmeraldSafe to "باتری DC و کنترلر MPPT",
        CyanElectric to "خروجی ۲۲۰V AC اینورتر/UPS",
      )
    SchematicDiagramType.INDUSTRIAL_COMPONENTS ->
      listOf(
        AmberVolt to "قدرت: 1L1-2T1, 3L2-4T2, 5L3-6T3",
        CyanElectric to "فرمان: 13-14 NO و 21-22 NC",
        EmeraldSafe to "بی‌متال: 95-96 NC و 97-98 NO",
      )
    SchematicDiagramType.DOL_SELF_HOLDING ->
      listOf(
        WirePalette.PhaseL1 to "مدار قدرت ۳ فاز + بی‌متال",
        CyanElectric to "زنجیره فرمان: 95-96 ← Stop ← Start",
        AmberVolt to "خودنگهدار 13-14 موازی با Start",
      )
    SchematicDiagramType.FORWARD_REVERSE_INTERLOCK ->
      listOf(
        WirePalette.PhaseL1 to "K1: ترتیب L1-L2-L3",
        CyanElectric to "K2: جابجایی دو فاز L2-L1-L3",
        CrimsonFault to "اینترلاک NC متقابل (21-22)",
      )
    SchematicDiagramType.STAR_DELTA_TIMER ->
      listOf(
        AmberVolt to "K_M: کنتاکتور اصلی (U1,V1,W1)",
        CyanElectric to "K_Y: ستاره‌ساز موقت (U2,V2,W2)",
        EmeraldSafe to "K_D: مثلث دائم پس از مکث تایمر",
      )
    SchematicDiagramType.SEQUENTIAL_PUMPS ->
      listOf(
        CyanElectric to "پمپ ۱ (K1) + تیغه شرط 13-14",
        EmeraldSafe to "پمپ ۲ (K2) منوط به روشن‌بودن K1",
        AmberVolt to "فلوتر / رله سطح + قطع همزمان",
      )
    SchematicDiagramType.PHASE_FAILURE_PROTECTION ->
      listOf(
        WirePalette.PhaseL1 to "L1, L2, L3, N قبل از کنتاکتور",
        EmeraldSafe to "کنتاکت خروجی 15-18 سری در فرمان",
        CrimsonFault to "تریپ در افت ولتاژ / دوفاز / توالی",
      )
    SchematicDiagramType.IMPULSE_RELAY ->
      listOf(
        CyanElectric to "شستی‌های موازی به بوبین A1",
        AmberVolt to "رله پله‌ای (تغییر وضعیت با هر پالس)",
        WirePalette.SwitchedPhase to "کنتاکت 1-2 تغذیه روشنایی سوله",
      )
    SchematicDiagramType.VFD_MOTOR_DRIVE ->
      listOf(
        WirePalette.PhaseL1 to "ورودی L1/L2/L3 ← خروجی U/V/W",
        CyanElectric to "فرمان: DI1/DI2/COM + پتانسیومتر AI1",
        CrimsonFault to "مقاومت ترمز BR+/BR-",
      )
    SchematicDiagramType.ATS_GENERATOR_CHANGEOVER ->
      listOf(
        CyanElectric to "کنتاکتور شهر (K_Grid) + اینترلاک",
        AmberVolt to "کنتاکتور ژنراتور (K_Gen) + تاخیر",
        EmeraldSafe to "تغذیه بار اضطراری + فرمان استارت ژنراتور",
      )
    SchematicDiagramType.CT_METERING_CAPACITOR ->
      listOf(
        WirePalette.PhaseL1 to "عبور کابل/شینه از هسته CT (P1→P2)",
        CyanElectric to "ثانویه S1-S2 به آمپرمتر / رگولاتور (S2 ارت)",
        EmeraldSafe to "کنتاکتور خازنی + بانک خازن سه‌فاز",
      )
    SchematicDiagramType.INDUSTRIAL_SENSORS_PLC ->
      listOf(
        AmberVolt to "منبع 24V DC: قهوه‌ای (+) / آبی (0V)",
        CyanElectric to "سیم مشکی سیگنال سنسور به ورودی PLC",
        EmeraldSafe to "خروجی PLC (Q1) به بوبین رله/کنتاکتور",
      )
    SchematicDiagramType.PANEL_TROUBLESHOOTING ->
      listOf(
        Color(0xFF94A3B8) to "پراب مشکی ثابت روی شینه نول (N)",
        AmberVolt to "تست پله‌ای با پراب قرمز (۲۲۰V AC)",
        EmeraldSafe to "تست تعادل جریان فازها با کلمپ",
      )
  }
