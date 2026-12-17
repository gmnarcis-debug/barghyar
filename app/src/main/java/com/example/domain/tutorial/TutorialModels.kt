package com.example.domain.tutorial

enum class WiringCategory(val titleFa: String, val subtitleFa: String) {
  BUILDING("برق ساختمان", "روشنایی، پریز، کلیدهای چندنقطه و حفاظت"),
  INDUSTRIAL("برق صنعتی", "تابلو برق، کنتاکتور، موتور سه‌فاز و تایمر"),
}

enum class SkillLevel(val titleFa: String) {
  BEGINNER("مبتدی"),
  INTERMEDIATE("متوسط"),
  PRO("حرفه‌ای"),
}

enum class SchematicDiagramType {
  BASICS_PHASE_NEUTRAL_EARTH,
  SINGLE_POLE_SWITCH,
  DOUBLE_POLE_CHANDELIER,
  TWO_WAY_STAIR_SWITCH,
  INTERMEDIATE_CROSS_SWITCH,
  DIMMER_LED_DRIVER,
  SOCKET_RCD_PROTECTION,
  EARTHING_BONDING_SYSTEM,
  STAIRCASE_TIMER,
  PHOTOCELL_MOTION_SENSOR,
  AUDIO_INTERCOM_5_WIRE,
  VIDEO_INTERCOM_4_WIRE,
  DIGITAL_IP_INTERCOM,
  SECURITY_CCTV_ALARM,
  HVAC_PUMP_CONTROL,
  SOLAR_UPS_BACKUP,
  INDUSTRIAL_COMPONENTS,
  DOL_SELF_HOLDING,
  FORWARD_REVERSE_INTERLOCK,
  STAR_DELTA_TIMER,
  SEQUENTIAL_PUMPS,
  PHASE_FAILURE_PROTECTION,
  IMPULSE_RELAY,
  VFD_MOTOR_DRIVE,
  ATS_GENERATOR_CHANGEOVER,
  CT_METERING_CAPACITOR,
  INDUSTRIAL_SENSORS_PLC,
  PANEL_TROUBLESHOOTING,
}

data class TutorialStep(
  val stepNumber: Int,
  val title: String,
  val instruction: String,
  val beginnerTip: String,
  val proNote: String,
  val activeHighlightTag: String,
)

data class TutorialLesson(
  val id: String,
  val title: String,
  val summary: String,
  val category: WiringCategory,
  val level: SkillLevel,
  val estimatedMinutes: Int,
  val recommendedWireGauge: String,
  val breakerRating: String,
  val safetyWarning: String,
  val toolsNeeded: List<String>,
  val diagramType: SchematicDiagramType,
  val simulatorPresetId: String?,
  val steps: List<TutorialStep>,
)
