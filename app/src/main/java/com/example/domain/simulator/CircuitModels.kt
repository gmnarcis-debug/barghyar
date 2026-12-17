package com.example.domain.simulator

enum class ComponentCategory(val titleFa: String) {
  SOURCES("منابع تغذیه"),
  PROTECTION("حفاظت و ایمنی"),
  CONTROL("کلید و فرمان"),
  LOADS("موتور و مصرف‌کننده"),
}

enum class ComponentType(
  val titleFa: String,
  val shortCode: String,
  val category: ComponentCategory,
  val widthDp: Float,
  val heightDp: Float,
) {
  SOURCE_1P("تغذیه تک‌فاز ۲۲۰V", "220V", ComponentCategory.SOURCES, 118f, 92f),
  SOURCE_3P("تغذیه سه‌فاز ۳۸۰V", "380V", ComponentCategory.SOURCES, 148f, 96f),
  MCB_1P("فیوز مینیاتوری", "MCB", ComponentCategory.PROTECTION, 96f, 88f),
  RCD("محافظ جان", "RCD", ComponentCategory.PROTECTION, 114f, 92f),
  THERMAL_OVERLOAD("بی‌متال حرارتی", "OLR", ComponentCategory.PROTECTION, 126f, 102f),
  SWITCH_1P("کلید تک‌پل", "SW1", ComponentCategory.CONTROL, 94f, 84f),
  SWITCH_2WAY("کلید تبدیل", "SW2", ComponentCategory.CONTROL, 106f, 92f),
  CROSS_SWITCH("کلید صلیبی (۴ پل)", "SWX", ComponentCategory.CONTROL, 118f, 98f),
  PUSH_NO("شستی استارت (NO)", "START", ComponentCategory.CONTROL, 98f, 84f),
  PUSH_NC("شستی استاپ (NC)", "STOP", ComponentCategory.CONTROL, 98f, 84f),
  CONTACTOR("کنتاکتور قدرت/فرمان", "KM", ComponentCategory.CONTROL, 148f, 134f),
  TIMER_ON_DELAY("تایمر تاخیر وصل", "KT", ComponentCategory.CONTROL, 124f, 106f),
  PHASE_RELAY("رله کنترل فاز", "PR", ComponentCategory.PROTECTION, 128f, 102f),
  LAMP("لامپ روشنایی", "LAMP", ComponentCategory.LOADS, 92f, 88f),
  SOCKET("پریز ارت‌دار", "SOCK", ComponentCategory.LOADS, 104f, 92f),
  MOTOR_1P("موتور تک‌فاز", "M1~", ComponentCategory.LOADS, 110f, 96f),
  MOTOR_3P("موتور سه‌فاز", "M3~", ComponentCategory.LOADS, 128f, 104f),
  BUZZER("بازر / آژیر خطا", "BUZ", ComponentCategory.LOADS, 94f, 86f),
}

enum class WireColorType(val titleFa: String) {
  PHASE_L1("فاز ۱ (قرمز)"),
  PHASE_L2("فاز ۲ (نارنجی)"),
  PHASE_L3("فاز ۳ (بنفش)"),
  NEUTRAL("نول (آبی)"),
  EARTH("ارت (سبز)"),
  RETURN("برگشت / فرمان (زرد)"),
}

data class TerminalDef(
  val id: String,
  val label: String,
  val relX: Float, // 0f..1f within component box
  val relY: Float, // 0f..1f within component box
  val defaultWireColor: WireColorType = WireColorType.RETURN,
)

fun ComponentType.terminals(): List<TerminalDef> =
  when (this) {
    ComponentType.SOURCE_1P ->
      listOf(
        TerminalDef("L", "L", 0.22f, 0.96f, WireColorType.PHASE_L1),
        TerminalDef("N", "N", 0.50f, 0.96f, WireColorType.NEUTRAL),
        TerminalDef("PE", "PE", 0.78f, 0.96f, WireColorType.EARTH),
      )
    ComponentType.SOURCE_3P ->
      listOf(
        TerminalDef("L1", "L1", 0.14f, 0.96f, WireColorType.PHASE_L1),
        TerminalDef("L2", "L2", 0.32f, 0.96f, WireColorType.PHASE_L2),
        TerminalDef("L3", "L3", 0.50f, 0.96f, WireColorType.PHASE_L3),
        TerminalDef("N", "N", 0.68f, 0.96f, WireColorType.NEUTRAL),
        TerminalDef("PE", "PE", 0.86f, 0.96f, WireColorType.EARTH),
      )
    ComponentType.MCB_1P ->
      listOf(
        TerminalDef("IN", "ورودی", 0.50f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("OUT", "خروجی", 0.50f, 0.96f, WireColorType.PHASE_L1),
      )
    ComponentType.RCD ->
      listOf(
        TerminalDef("L_IN", "L ورود", 0.28f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("N_IN", "N ورود", 0.72f, 0.04f, WireColorType.NEUTRAL),
        TerminalDef("L_OUT", "L خروج", 0.28f, 0.96f, WireColorType.PHASE_L1),
        TerminalDef("N_OUT", "N خروج", 0.72f, 0.96f, WireColorType.NEUTRAL),
      )
    ComponentType.THERMAL_OVERLOAD ->
      listOf(
        TerminalDef("T1_IN", "1", 0.18f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("T2_IN", "3", 0.42f, 0.04f, WireColorType.PHASE_L2),
        TerminalDef("T3_IN", "5", 0.66f, 0.04f, WireColorType.PHASE_L3),
        TerminalDef("T1_OUT", "2", 0.18f, 0.96f, WireColorType.PHASE_L1),
        TerminalDef("T2_OUT", "4", 0.42f, 0.96f, WireColorType.PHASE_L2),
        TerminalDef("T3_OUT", "6", 0.66f, 0.96f, WireColorType.PHASE_L3),
        TerminalDef("NC_95", "95", 0.92f, 0.24f, WireColorType.RETURN),
        TerminalDef("NC_96", "96", 0.92f, 0.76f, WireColorType.RETURN),
      )
    ComponentType.SWITCH_1P ->
      listOf(
        TerminalDef("IN", "L", 0.50f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("OUT", "L'", 0.50f, 0.96f, WireColorType.RETURN),
      )
    ComponentType.SWITCH_2WAY ->
      listOf(
        TerminalDef("COM", "COM", 0.50f, 0.04f, WireColorType.RETURN),
        TerminalDef("T1", "1", 0.25f, 0.96f, WireColorType.RETURN),
        TerminalDef("T2", "2", 0.75f, 0.96f, WireColorType.RETURN),
      )
    ComponentType.CROSS_SWITCH ->
      listOf(
        TerminalDef("IN1", "A1", 0.26f, 0.04f, WireColorType.RETURN),
        TerminalDef("IN2", "A2", 0.74f, 0.04f, WireColorType.RETURN),
        TerminalDef("OUT1", "B1", 0.26f, 0.96f, WireColorType.RETURN),
        TerminalDef("OUT2", "B2", 0.74f, 0.96f, WireColorType.RETURN),
      )
    ComponentType.PUSH_NO ->
      listOf(
        TerminalDef("IN", "3", 0.06f, 0.50f, WireColorType.RETURN),
        TerminalDef("OUT", "4", 0.94f, 0.50f, WireColorType.RETURN),
      )
    ComponentType.PUSH_NC ->
      listOf(
        TerminalDef("IN", "1", 0.06f, 0.50f, WireColorType.RETURN),
        TerminalDef("OUT", "2", 0.94f, 0.50f, WireColorType.RETURN),
      )
    ComponentType.CONTACTOR ->
      listOf(
        TerminalDef("L1_IN", "1L1", 0.16f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("L2_IN", "3L2", 0.36f, 0.04f, WireColorType.PHASE_L2),
        TerminalDef("L3_IN", "5L3", 0.56f, 0.04f, WireColorType.PHASE_L3),
        TerminalDef("NO_13", "13NO", 0.76f, 0.04f, WireColorType.RETURN),
        TerminalDef("NC_21", "21NC", 0.92f, 0.22f, WireColorType.RETURN),
        TerminalDef("L1_OUT", "2T1", 0.16f, 0.96f, WireColorType.PHASE_L1),
        TerminalDef("L2_OUT", "4T2", 0.36f, 0.96f, WireColorType.PHASE_L2),
        TerminalDef("L3_OUT", "6T3", 0.56f, 0.96f, WireColorType.PHASE_L3),
        TerminalDef("NO_14", "14NO", 0.76f, 0.96f, WireColorType.RETURN),
        TerminalDef("NC_22", "22NC", 0.92f, 0.78f, WireColorType.RETURN),
        TerminalDef("A1", "A1", 0.05f, 0.35f, WireColorType.RETURN),
        TerminalDef("A2", "A2", 0.05f, 0.68f, WireColorType.NEUTRAL),
      )
    ComponentType.TIMER_ON_DELAY ->
      listOf(
        TerminalDef("A1", "A1", 0.16f, 0.04f, WireColorType.RETURN),
        TerminalDef("A2", "A2", 0.84f, 0.04f, WireColorType.NEUTRAL),
        TerminalDef("COM", "15", 0.22f, 0.96f, WireColorType.RETURN),
        TerminalDef("NO", "18NO", 0.52f, 0.96f, WireColorType.RETURN),
        TerminalDef("NC", "16NC", 0.82f, 0.96f, WireColorType.RETURN),
      )
    ComponentType.PHASE_RELAY ->
      listOf(
        TerminalDef("L1", "L1", 0.18f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("L2", "L2", 0.50f, 0.04f, WireColorType.PHASE_L2),
        TerminalDef("L3", "L3", 0.82f, 0.04f, WireColorType.PHASE_L3),
        TerminalDef("COM", "15", 0.28f, 0.96f, WireColorType.RETURN),
        TerminalDef("NO", "18", 0.72f, 0.96f, WireColorType.RETURN),
      )
    ComponentType.LAMP ->
      listOf(
        TerminalDef("T1", "فاز", 0.28f, 0.04f, WireColorType.RETURN),
        TerminalDef("T2", "نول", 0.72f, 0.04f, WireColorType.NEUTRAL),
      )
    ComponentType.SOCKET ->
      listOf(
        TerminalDef("L", "L", 0.22f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("N", "N", 0.50f, 0.04f, WireColorType.NEUTRAL),
        TerminalDef("PE", "PE", 0.78f, 0.04f, WireColorType.EARTH),
      )
    ComponentType.MOTOR_1P ->
      listOf(
        TerminalDef("L", "L", 0.22f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("N", "N", 0.50f, 0.04f, WireColorType.NEUTRAL),
        TerminalDef("PE", "PE", 0.78f, 0.04f, WireColorType.EARTH),
      )
    ComponentType.MOTOR_3P ->
      listOf(
        TerminalDef("U1", "U1", 0.16f, 0.04f, WireColorType.PHASE_L1),
        TerminalDef("V1", "V1", 0.39f, 0.04f, WireColorType.PHASE_L2),
        TerminalDef("W1", "W1", 0.62f, 0.04f, WireColorType.PHASE_L3),
        TerminalDef("PE", "PE", 0.86f, 0.04f, WireColorType.EARTH),
      )
    ComponentType.BUZZER ->
      listOf(
        TerminalDef("T1", "ورودی", 0.28f, 0.04f, WireColorType.RETURN),
        TerminalDef("T2", "نول", 0.72f, 0.04f, WireColorType.NEUTRAL),
      )
  }

data class CircuitComponent(
  val id: String,
  val type: ComponentType,
  val label: String,
  val x: Float,
  val y: Float,
  val isClosed: Boolean = true, // MCB/RCD/Switch1P closed state; Switch2Way position (true->T1, false->T2); Push pressed
  val isTripped: Boolean = false,
  val isFaultyBurned: Boolean = false, // Hidden fault for troubleshooting mode (e.g. open coil or burned contact)
  val delaySeconds: Int = 3, // For TIMER_ON_DELAY
)

data class CircuitWire(
  val id: String,
  val fromComponentId: String,
  val fromTerminalId: String,
  val toComponentId: String,
  val toTerminalId: String,
  val colorType: WireColorType,
  val isBrokenFault: Boolean = false, // Hidden open-wire fault in troubleshooting challenges
)

data class CircuitDesign(
  val id: String = "custom_circuit",
  val name: String = "مدار جدید من",
  val description: String = "طراحی سفارشی کاربر",
  val components: List<CircuitComponent> = emptyList(),
  val wires: List<CircuitWire> = emptyList(),
) {
  fun toJson(): String {
    val sb = StringBuilder()
    sb.append("HEADER\t").append(esc(id)).append('\t').append(esc(name)).append('\t').append(esc(description)).append('\n')
    components.forEach { c ->
      sb.append("COMP\t")
        .append(esc(c.id)).append('\t')
        .append(c.type.name).append('\t')
        .append(esc(c.label)).append('\t')
        .append(c.x).append('\t')
        .append(c.y).append('\t')
        .append(c.isClosed).append('\t')
        .append(c.isTripped).append('\t')
        .append(c.isFaultyBurned).append('\t')
        .append(c.delaySeconds)
        .append('\n')
    }
    wires.forEach { w ->
      sb.append("WIRE\t")
        .append(esc(w.id)).append('\t')
        .append(esc(w.fromComponentId)).append('\t')
        .append(esc(w.fromTerminalId)).append('\t')
        .append(esc(w.toComponentId)).append('\t')
        .append(esc(w.toTerminalId)).append('\t')
        .append(w.colorType.name).append('\t')
        .append(w.isBrokenFault)
        .append('\n')
    }
    return sb.toString()
  }

  companion object {
    private fun esc(s: String): String =
      s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

    private fun unesc(s: String): String {
      val sb = StringBuilder(s.length)
      var i = 0
      while (i < s.length) {
        val ch = s[i]
        if (ch == '\\' && i + 1 < s.length) {
          when (s[i + 1]) {
            'n' -> sb.append('\n')
            't' -> sb.append('\t')
            '\\' -> sb.append('\\')
            else -> sb.append(ch).append(s[i + 1])
          }
          i += 2
        } else {
          sb.append(ch)
          i++
        }
      }
      return sb.toString()
    }

    fun fromJson(payload: String): CircuitDesign? =
      try {
        var id = "saved"
        var name = "مدار ذخیره شده"
        var description = ""
        val components = mutableListOf<CircuitComponent>()
        val wires = mutableListOf<CircuitWire>()
        payload.lineSequence().filter { it.isNotBlank() }.forEach { line ->
          val parts = line.split('\t')
          when (parts.firstOrNull()) {
            "HEADER" -> if (parts.size >= 4) {
              id = unesc(parts[1])
              name = unesc(parts[2])
              description = unesc(parts[3])
            }
            "COMP" -> if (parts.size >= 10) {
              components.add(
                CircuitComponent(
                  id = unesc(parts[1]),
                  type = ComponentType.valueOf(parts[2]),
                  label = unesc(parts[3]),
                  x = parts[4].toFloat(),
                  y = parts[5].toFloat(),
                  isClosed = parts[6].toBoolean(),
                  isTripped = parts[7].toBoolean(),
                  isFaultyBurned = parts[8].toBoolean(),
                  delaySeconds = parts[9].toInt(),
                )
              )
            }
            "WIRE" -> if (parts.size >= 8) {
              wires.add(
                CircuitWire(
                  id = unesc(parts[1]),
                  fromComponentId = unesc(parts[2]),
                  fromTerminalId = unesc(parts[3]),
                  toComponentId = unesc(parts[4]),
                  toTerminalId = unesc(parts[5]),
                  colorType = WireColorType.valueOf(parts[6]),
                  isBrokenFault = parts[7].toBoolean(),
                )
              )
            }
          }
        }
        CircuitDesign(id = id, name = name, description = description, components = components, wires = wires)
      } catch (_: Exception) {
        null
      }
  }
}

enum class MotorRotation {
  STOPPED,
  FORWARD,
  REVERSE,
  PHASE_LOSS,
}

enum class DiagnosticSeverity {
  OK,
  WARNING,
  ERROR,
}

data class CircuitDiagnostic(
  val severity: DiagnosticSeverity,
  val title: String,
  val message: String,
)

enum class ElectricalSignal {
  NONE,
  PHASE_L1,
  PHASE_L2,
  PHASE_L3,
  NEUTRAL,
  EARTH,
  SHORT_CIRCUIT,
}

data class TerminalReading(
  val signal: ElectricalSignal,
  val voltageLabel: String,
  val detailFa: String,
)

data class SimulationResult(
  val energizedCoils: Set<String> = emptySet(),
  val activeTimersElapsed: Map<String, Int> = emptyMap(),
  val timerTriggered: Set<String> = emptySet(),
  val litLamps: Set<String> = emptySet(),
  val activeBuzzers: Set<String> = emptySet(),
  val poweredSockets: Set<String> = emptySet(),
  val motorStates: Map<String, MotorRotation> = emptyMap(),
  val energizedWireIds: Set<String> = emptySet(),
  val wireSignals: Map<String, ElectricalSignal> = emptyMap(),
  val terminalReadings: Map<String, TerminalReading> = emptyMap(),
  val shortCircuitDetected: Boolean = false,
  val trippedComponentIds: Set<String> = emptySet(),
  val diagnostics: List<CircuitDiagnostic> = emptyList(),
)

data class FaultChallenge(
  val id: String,
  val title: String,
  val symptom: String,
  val difficulty: String,
  val hint: String,
  val targetComponentIdToPower: String,
  val brokenDesign: CircuitDesign,
)
