package com.example.domain.simulator

object CircuitPresets {

  val presets: List<CircuitDesign> =
    listOf(
      singlePoleLightingPreset(),
      twoWayStairPreset(),
      crossSwitchPreset(),
      socketRcdPreset(),
      dolSelfHoldingPreset(),
      threePhaseMotorPreset(),
      phaseControlMotorPreset(),
      forwardReversePreset(),
      timerAutoPreset(),
    )

  fun getById(id: String): CircuitDesign? = presets.find { it.id == id }

  private fun singlePoleLightingPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_single_pole",
      name = "روشنایی با کلید تک‌پل و فیوز",
      description = "مدار پایه ساختمان: منبع ۲۲۰V ← فیوز ۱۰A ← کلید تک‌پل ← لامپ ← نول",
      components =
        listOf(
          CircuitComponent("src1", ComponentType.SOURCE_1P, "ورودی ۲۲۰V", 60f, 40f),
          CircuitComponent("mcb1", ComponentType.MCB_1P, "فیوز ۱۰A", 60f, 185f, isClosed = true),
          CircuitComponent("sw1", ComponentType.SWITCH_1P, "کلید تک‌پل", 60f, 330f, isClosed = true),
          CircuitComponent("lamp1", ComponentType.LAMP, "لامپ ۱", 230f, 330f),
        ),
      wires =
        listOf(
          CircuitWire("w1", "src1", "L", "mcb1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w2", "mcb1", "OUT", "sw1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w3", "sw1", "OUT", "lamp1", "T1", WireColorType.RETURN),
          CircuitWire("w4", "src1", "N", "lamp1", "T2", WireColorType.NEUTRAL),
        ),
    )

  private fun twoWayStairPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_two_way",
      name = "مدار کلید تبدیل راهرو (دو نقطه)",
      description = "کنترل یک لامپ از دو کلید تبدیل مستقل با سیم‌های رابط",
      components =
        listOf(
          CircuitComponent("src1", ComponentType.SOURCE_1P, "برق ۲۲۰V", 40f, 35f),
          CircuitComponent("mcb1", ComponentType.MCB_1P, "فیوز ۱۰A", 40f, 175f, isClosed = true),
          CircuitComponent("sw_a", ComponentType.SWITCH_2WAY, "تبدیل ۱", 40f, 325f, isClosed = true),
          CircuitComponent("sw_b", ComponentType.SWITCH_2WAY, "تبدیل ۲", 205f, 325f, isClosed = true),
          CircuitComponent("lamp1", ComponentType.LAMP, "چراغ راهرو", 215f, 175f),
        ),
      wires =
        listOf(
          CircuitWire("w1", "src1", "L", "mcb1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w2", "mcb1", "OUT", "sw_a", "COM", WireColorType.PHASE_L1),
          CircuitWire("w3", "sw_a", "T1", "sw_b", "T1", WireColorType.RETURN),
          CircuitWire("w4", "sw_a", "T2", "sw_b", "T2", WireColorType.RETURN),
          CircuitWire("w5", "sw_b", "COM", "lamp1", "T1", WireColorType.RETURN),
          CircuitWire("w6", "src1", "N", "lamp1", "T2", WireColorType.NEUTRAL),
        ),
    )

  private fun crossSwitchPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_cross_switch",
      name = "مدار کلید صلیبی (کنترل از ۳ نقطه)",
      description = "تبدیل ۱ ← کلید صلیبی ← تبدیل ۲ ← چراغ سالن",
      components =
        listOf(
          CircuitComponent("src1", ComponentType.SOURCE_1P, "برق ۲۲۰V", 35f, 30f),
          CircuitComponent("mcb1", ComponentType.MCB_1P, "فیوز ۱۰A", 35f, 165f, isClosed = true),
          CircuitComponent("sw_a", ComponentType.SWITCH_2WAY, "تبدیل ۱", 35f, 310f, isClosed = true),
          CircuitComponent("sw_x", ComponentType.CROSS_SWITCH, "صلیبی", 175f, 310f, isClosed = true),
          CircuitComponent("sw_b", ComponentType.SWITCH_2WAY, "تبدیل ۲", 325f, 310f, isClosed = true),
          CircuitComponent("lamp1", ComponentType.LAMP, "چراغ سالن", 285f, 165f),
        ),
      wires =
        listOf(
          CircuitWire("w1", "src1", "L", "mcb1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w2", "mcb1", "OUT", "sw_a", "COM", WireColorType.PHASE_L1),
          CircuitWire("w3", "sw_a", "T1", "sw_x", "IN1", WireColorType.RETURN),
          CircuitWire("w4", "sw_a", "T2", "sw_x", "IN2", WireColorType.RETURN),
          CircuitWire("w5", "sw_x", "OUT1", "sw_b", "T1", WireColorType.RETURN),
          CircuitWire("w6", "sw_x", "OUT2", "sw_b", "T2", WireColorType.RETURN),
          CircuitWire("w7", "sw_b", "COM", "lamp1", "T1", WireColorType.RETURN),
          CircuitWire("w8", "src1", "N", "lamp1", "T2", WireColorType.NEUTRAL),
        ),
    )

  private fun socketRcdPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_socket_rcd",
      name = "پریز برق با کلید محافظ جان و ارت",
      description = "حفاظت کامل در برابر برق‌گرفتگی با RCD ۳۰mA و فیوز ۱۶A",
      components =
        listOf(
          CircuitComponent("src1", ComponentType.SOURCE_1P, "ورودی ۲۲۰V", 45f, 35f),
          CircuitComponent("rcd1", ComponentType.RCD, "محافظ جان", 45f, 175f, isClosed = true),
          CircuitComponent("mcb1", ComponentType.MCB_1P, "فیوز ۱۶A", 45f, 320f, isClosed = true),
          CircuitComponent("sock1", ComponentType.SOCKET, "پریز ارت‌دار", 215f, 320f),
        ),
      wires =
        listOf(
          CircuitWire("w1", "src1", "L", "rcd1", "L_IN", WireColorType.PHASE_L1),
          CircuitWire("w2", "src1", "N", "rcd1", "N_IN", WireColorType.NEUTRAL),
          CircuitWire("w3", "rcd1", "L_OUT", "mcb1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w4", "mcb1", "OUT", "sock1", "L", WireColorType.PHASE_L1),
          CircuitWire("w5", "rcd1", "N_OUT", "sock1", "N", WireColorType.NEUTRAL),
          CircuitWire("w6", "src1", "PE", "sock1", "PE", WireColorType.EARTH),
        ),
    )

  private fun dolSelfHoldingPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_dol_motor",
      name = "مدار فرمان موتور با خودنگهدار (DOL)",
      description = "راه‌اندازی موتور با کنتاکتور، بی‌متال، شستی استاپ/استارت و تیغه ۱۳-۱۴",
      components =
        listOf(
          CircuitComponent("src1", ComponentType.SOURCE_1P, "تغذیه ۲۲۰V", 30f, 25f),
          CircuitComponent("mcb1", ComponentType.MCB_1P, "فیوز ۶A", 30f, 155f, isClosed = true),
          CircuitComponent("stop1", ComponentType.PUSH_NC, "استاپ (NC)", 165f, 155f, isClosed = true),
          CircuitComponent("start1", ComponentType.PUSH_NO, "استارت (NO)", 165f, 270f, isClosed = false),
          CircuitComponent("km1", ComponentType.CONTACTOR, "کنتاکتور K1", 30f, 320f),
          CircuitComponent("m1", ComponentType.MOTOR_1P, "موتور تک‌فاز", 215f, 465f),
        ),
      wires =
        listOf(
          // Control circuit
          CircuitWire("w1", "src1", "L", "mcb1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w2", "mcb1", "OUT", "stop1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w3", "stop1", "OUT", "start1", "IN", WireColorType.RETURN),
          CircuitWire("w4", "stop1", "OUT", "km1", "NO_13", WireColorType.RETURN),
          CircuitWire("w5", "start1", "OUT", "km1", "A1", WireColorType.RETURN),
          CircuitWire("w6", "km1", "NO_14", "km1", "A1", WireColorType.RETURN),
          CircuitWire("w7", "src1", "N", "km1", "A2", WireColorType.NEUTRAL),
          // Power circuit
          CircuitWire("w8", "mcb1", "OUT", "km1", "L1_IN", WireColorType.PHASE_L1),
          CircuitWire("w9", "km1", "L1_OUT", "m1", "L", WireColorType.PHASE_L1),
          CircuitWire("w10", "src1", "N", "m1", "N", WireColorType.NEUTRAL),
          CircuitWire("w11", "src1", "PE", "m1", "PE", WireColorType.EARTH),
        ),
    )

  private fun threePhaseMotorPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_three_phase",
      name = "راه‌اندازی موتور سه‌فاز با بی‌متال",
      description = "مدار کامل قدرت و فرمان موتور سه‌فاز ۳۸۰V به همراه رله حرارتی ۹۵-۹۶",
      components =
        listOf(
          CircuitComponent("src3", ComponentType.SOURCE_3P, "سه‌فاز ۳۸۰V", 30f, 20f),
          CircuitComponent("mcb_c", ComponentType.MCB_1P, "فیوز فرمان", 220f, 20f, isClosed = true),
          CircuitComponent("start1", ComponentType.PUSH_NO, "استارت", 220f, 145f, isClosed = false),
          CircuitComponent("km1", ComponentType.CONTACTOR, "کنتاکتور K1", 30f, 175f),
          CircuitComponent("olr1", ComponentType.THERMAL_OVERLOAD, "بی‌متال", 30f, 345f),
          CircuitComponent("m3", ComponentType.MOTOR_3P, "موتور سه‌فاز", 30f, 485f),
        ),
      wires =
        listOf(
          CircuitWire("w1", "src3", "L1", "km1", "L1_IN", WireColorType.PHASE_L1),
          CircuitWire("w2", "src3", "L2", "km1", "L2_IN", WireColorType.PHASE_L2),
          CircuitWire("w3", "src3", "L3", "km1", "L3_IN", WireColorType.PHASE_L3),
          CircuitWire("w4", "km1", "L1_OUT", "olr1", "T1_IN", WireColorType.PHASE_L1),
          CircuitWire("w5", "km1", "L2_OUT", "olr1", "T2_IN", WireColorType.PHASE_L2),
          CircuitWire("w6", "km1", "L3_OUT", "olr1", "T3_IN", WireColorType.PHASE_L3),
          CircuitWire("w7", "olr1", "T1_OUT", "m3", "U1", WireColorType.PHASE_L1),
          CircuitWire("w8", "olr1", "T2_OUT", "m3", "V1", WireColorType.PHASE_L2),
          CircuitWire("w9", "olr1", "T3_OUT", "m3", "W1", WireColorType.PHASE_L3),
          CircuitWire("w10", "src3", "PE", "m3", "PE", WireColorType.EARTH),
          // Control
          CircuitWire("w11", "src3", "L1", "mcb_c", "IN", WireColorType.PHASE_L1),
          CircuitWire("w12", "mcb_c", "OUT", "olr1", "NC_95", WireColorType.RETURN),
          CircuitWire("w13", "olr1", "NC_96", "start1", "IN", WireColorType.RETURN),
          CircuitWire("w14", "olr1", "NC_96", "km1", "NO_13", WireColorType.RETURN),
          CircuitWire("w15", "start1", "OUT", "km1", "A1", WireColorType.RETURN),
          CircuitWire("w16", "km1", "NO_14", "km1", "A1", WireColorType.RETURN),
          CircuitWire("w17", "src3", "N", "km1", "A2", WireColorType.NEUTRAL),
        ),
    )

  private fun phaseControlMotorPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_phase_control",
      name = "مدار حفاظت موتور با رله کنترل فاز",
      description = "کنترل توالی و حضور سه فاز پیش از صدور فرمان به بوبین کنتاکتور",
      components =
        listOf(
          CircuitComponent("src3", ComponentType.SOURCE_3P, "سه‌فاز ۳۸۰V", 30f, 20f),
          CircuitComponent("pr1", ComponentType.PHASE_RELAY, "کنترل فاز", 215f, 20f),
          CircuitComponent("sw1", ComponentType.SWITCH_1P, "کلید فرمان", 230f, 175f, isClosed = true),
          CircuitComponent("km1", ComponentType.CONTACTOR, "کنتاکتور K1", 30f, 185f),
          CircuitComponent("m3", ComponentType.MOTOR_3P, "موتور سه‌فاز", 30f, 380f),
        ),
      wires =
        listOf(
          CircuitWire("p1", "src3", "L1", "km1", "L1_IN", WireColorType.PHASE_L1),
          CircuitWire("p2", "src3", "L2", "km1", "L2_IN", WireColorType.PHASE_L2),
          CircuitWire("p3", "src3", "L3", "km1", "L3_IN", WireColorType.PHASE_L3),
          CircuitWire("p4", "km1", "L1_OUT", "m3", "U1", WireColorType.PHASE_L1),
          CircuitWire("p5", "km1", "L2_OUT", "m3", "V1", WireColorType.PHASE_L2),
          CircuitWire("p6", "km1", "L3_OUT", "m3", "W1", WireColorType.PHASE_L3),
          CircuitWire("pe", "src3", "PE", "m3", "PE", WireColorType.EARTH),
          CircuitWire("s1", "src3", "L1", "pr1", "L1", WireColorType.PHASE_L1),
          CircuitWire("s2", "src3", "L2", "pr1", "L2", WireColorType.PHASE_L2),
          CircuitWire("s3", "src3", "L3", "pr1", "L3", WireColorType.PHASE_L3),
          CircuitWire("c1", "src3", "L1", "pr1", "COM", WireColorType.RETURN),
          CircuitWire("c2", "pr1", "NO", "sw1", "IN", WireColorType.RETURN),
          CircuitWire("c3", "sw1", "OUT", "km1", "A1", WireColorType.RETURN),
          CircuitWire("c4", "src3", "N", "km1", "A2", WireColorType.NEUTRAL),
        ),
    )

  private fun forwardReversePreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_forward_reverse",
      name = "مدار چپ‌گرد و راست‌گرد با اینترلاک",
      description = "کنتاکتور راست‌گرد (K1) و چپ‌گرد (K2) با جابجایی L1-L2 و اینترلاک NC",
      components =
        listOf(
          CircuitComponent("src3", ComponentType.SOURCE_3P, "سه‌فاز ۳۸۰V", 85f, 20f),
          CircuitComponent("km1", ComponentType.CONTACTOR, "راست‌گرد K1", 20f, 165f),
          CircuitComponent("km2", ComponentType.CONTACTOR, "چپ‌گرد K2", 195f, 165f),
          CircuitComponent("sw_fwd", ComponentType.SWITCH_1P, "فرمان راست", 20f, 345f, isClosed = false),
          CircuitComponent("sw_rev", ComponentType.SWITCH_1P, "فرمان چپ", 230f, 345f, isClosed = false),
          CircuitComponent("m3", ComponentType.MOTOR_3P, "موتور سه‌فاز", 105f, 470f),
        ),
      wires =
        listOf(
          // Power K1 (Forward: L1->U1, L2->V1, L3->W1)
          CircuitWire("p1", "src3", "L1", "km1", "L1_IN", WireColorType.PHASE_L1),
          CircuitWire("p2", "src3", "L2", "km1", "L2_IN", WireColorType.PHASE_L2),
          CircuitWire("p3", "src3", "L3", "km1", "L3_IN", WireColorType.PHASE_L3),
          CircuitWire("p4", "km1", "L1_OUT", "m3", "U1", WireColorType.PHASE_L1),
          CircuitWire("p5", "km1", "L2_OUT", "m3", "V1", WireColorType.PHASE_L2),
          CircuitWire("p6", "km1", "L3_OUT", "m3", "W1", WireColorType.PHASE_L3),
          // Power K2 (Reverse: L2->U1, L1->V1, L3->W1)
          CircuitWire("r1", "src3", "L2", "km2", "L1_IN", WireColorType.PHASE_L2),
          CircuitWire("r2", "src3", "L1", "km2", "L2_IN", WireColorType.PHASE_L1),
          CircuitWire("r3", "src3", "L3", "km2", "L3_IN", WireColorType.PHASE_L3),
          CircuitWire("r4", "km2", "L1_OUT", "m3", "U1", WireColorType.PHASE_L2),
          CircuitWire("r5", "km2", "L2_OUT", "m3", "V1", WireColorType.PHASE_L1),
          CircuitWire("r6", "km2", "L3_OUT", "m3", "W1", WireColorType.PHASE_L3),
          CircuitWire("pe", "src3", "PE", "m3", "PE", WireColorType.EARTH),
          // Control with mutual NC interlocks
          CircuitWire("c1", "src3", "L1", "sw_fwd", "IN", WireColorType.PHASE_L1),
          CircuitWire("c2", "sw_fwd", "OUT", "km2", "NC_21", WireColorType.RETURN),
          CircuitWire("c3", "km2", "NC_22", "km1", "A1", WireColorType.RETURN),
          CircuitWire("c4", "src3", "L1", "sw_rev", "IN", WireColorType.PHASE_L1),
          CircuitWire("c5", "sw_rev", "OUT", "km1", "NC_21", WireColorType.RETURN),
          CircuitWire("c6", "km1", "NC_22", "km2", "A1", WireColorType.RETURN),
          CircuitWire("n1", "src3", "N", "km1", "A2", WireColorType.NEUTRAL),
          CircuitWire("n2", "src3", "N", "km2", "A2", WireColorType.NEUTRAL),
        ),
    )

  private fun timerAutoPreset(): CircuitDesign =
    CircuitDesign(
      id = "preset_timer_delay",
      name = "مدار تایمر تاخیر وصل (۳ ثانیه)",
      description = "با بستن کلید، چراغ آماده (NC) روشن است و پس از ۳ ثانیه به چراغ اصلی (NO) سوئیچ می‌شود",
      components =
        listOf(
          CircuitComponent("src1", ComponentType.SOURCE_1P, "تغذیه ۲۲۰V", 35f, 30f),
          CircuitComponent("sw1", ComponentType.SWITCH_1P, "کلید فرمان", 35f, 175f, isClosed = true),
          CircuitComponent("kt1", ComponentType.TIMER_ON_DELAY, "تایمر ۳ ثانیه", 185f, 175f, delaySeconds = 3),
          CircuitComponent("lamp_nc", ComponentType.LAMP, "چراغ انتظار", 50f, 355f),
          CircuitComponent("lamp_no", ComponentType.LAMP, "چراغ اصلی", 215f, 355f),
        ),
      wires =
        listOf(
          CircuitWire("w1", "src1", "L", "sw1", "IN", WireColorType.PHASE_L1),
          CircuitWire("w2", "sw1", "OUT", "kt1", "A1", WireColorType.RETURN),
          CircuitWire("w3", "sw1", "OUT", "kt1", "COM", WireColorType.RETURN),
          CircuitWire("w4", "src1", "N", "kt1", "A2", WireColorType.NEUTRAL),
          CircuitWire("w5", "kt1", "NC", "lamp_nc", "T1", WireColorType.RETURN),
          CircuitWire("w6", "kt1", "NO", "lamp_no", "T1", WireColorType.RETURN),
          CircuitWire("w7", "src1", "N", "lamp_nc", "T2", WireColorType.NEUTRAL),
          CircuitWire("w8", "src1", "N", "lamp_no", "T2", WireColorType.NEUTRAL),
        ),
    )

  val troubleshootingChallenges: List<FaultChallenge> =
    listOf(
      FaultChallenge(
        id = "fault_open_neutral",
        title = "چالش ۱: لامپ روشن نمی‌شود (مدار تک‌فاز)",
        symptom = "کلید تک‌پل و فیوز وصل هستند، اما لامپ روشن نمی‌شود! با فازمتر ترمینال‌های لامپ را چک کنید و ایراد را پیدا کنید.",
        difficulty = "مبتدی",
        hint = "یک سر لامپ فاز دارد ولی سیم نول در مسیر قطع شده است؛ سیم معیوب را حذف و مجدد وصل کنید یا بررسی نمایید.",
        targetComponentIdToPower = "lamp1",
        brokenDesign =
          CircuitDesign(
            id = "fault_open_neutral",
            name = "عیب‌یابی ۱: قطعی سیم نول",
            description = "سیم‌کشی ظاهراً کامل است ولی یک رشته سیم نول از داخل قطع شده!",
            components = singlePoleLightingPreset().components,
            wires =
              listOf(
                CircuitWire("w1", "src1", "L", "mcb1", "IN", WireColorType.PHASE_L1),
                CircuitWire("w2", "mcb1", "OUT", "sw1", "IN", WireColorType.PHASE_L1),
                CircuitWire("w3", "sw1", "OUT", "lamp1", "T1", WireColorType.RETURN),
                CircuitWire(
                  "w4",
                  "src1",
                  "N",
                  "lamp1",
                  "T2",
                  WireColorType.NEUTRAL,
                  isBrokenFault = true,
                ),
              ),
          ),
      ),
      FaultChallenge(
        id = "fault_missing_self_hold",
        title = "چالش ۲: موتور فقط هنگام نگه داشتن شستی کار می‌کند",
        symptom = "با زدن شستی استارت موتور روشن می‌شود ولی به محض رها کردن دست، موتور متوقف می‌گردد!",
        difficulty = "متوسط",
        hint = "تیغه کمکی خودنگهدار کنتاکتور (13NO و 14NO) یا سیم‌کشی آن به درستی بسته نشده است.",
        targetComponentIdToPower = "m1",
        brokenDesign =
          CircuitDesign(
            id = "fault_missing_self_hold",
            name = "عیب‌یابی ۲: خطای خودنگهدار کنتاکتور",
            description = "سیم پل خودنگهدار از 14NO به A1 یا از 13NO جا افتاده است.",
            components = dolSelfHoldingPreset().components,
            wires =
              dolSelfHoldingPreset().wires.filterNot { it.id == "w6" }, // Missing 14NO -> A1 latch wire!
          ),
      ),
      FaultChallenge(
        id = "fault_phase_loss_3p",
        title = "چالش ۳: موتور سه‌فاز دوفاز شده و نمی‌چرخد",
        symptom = "کنتاکتور جذب می‌شود، اما موتور سه‌فاز خطای قطع فاز (Phase Loss) می‌دهد!",
        difficulty = "حرفه‌ای",
        hint = "فاز L2 در مسیر بین کنتاکتور و بی‌متال یا موتور قطع است. با فازمتر پایه‌های U1, V1, W1 را تست کنید.",
        targetComponentIdToPower = "m3",
        brokenDesign =
          CircuitDesign(
            id = "fault_phase_loss_3p",
            name = "عیب‌یابی ۳: دوفاز شدن موتور سه‌فاز",
            description = "یکی از سه فاز قدرت در ترمینال بی‌متال قطع شده است.",
            components =
              threePhaseMotorPreset().components.map {
                if (it.id == "start1") it.copy(isClosed = true) else it
              },
            wires =
              threePhaseMotorPreset().wires.map {
                if (it.id == "w5") it.copy(isBrokenFault = true) else it
              },
          ),
      ),
      FaultChallenge(
        id = "fault_short_circuit",
        title = "چالش ۴: فیوز مینیاتوری بلافاصله تریپ می‌دهد",
        symptom = "به محض وصل کردن کلید، فیوز مینیاتوری (MCB) می‌پرد و هشدار اتصال کوتاه نمایش داده می‌شود!",
        difficulty = "متوسط",
        hint = "سیم برگشت کلید به جای ترمینال لامپ یا همراه با آن، مستقیم به نول یا ارت اتصال پیدا کرده است. سیم خطادار را حذف کنید.",
        targetComponentIdToPower = "lamp1",
        brokenDesign =
          CircuitDesign(
            id = "fault_short_circuit",
            name = "عیب‌یابی ۴: رفع اتصال کوتاه مدار روشنایی",
            description = "یک اتصال اشتباه فاز و نول در جعبه تقسیم باعث پریدن فیوز شده است.",
            components = singlePoleLightingPreset().components,
            wires =
              singlePoleLightingPreset().wires +
                CircuitWire("w_short", "sw1", "OUT", "src1", "N", WireColorType.RETURN),
          ),
      ),
      FaultChallenge(
        id = "fault_phase_sequence",
        title = "چالش ۵: رله کنترل فاز اجازه استارت نمی‌دهد",
        symptom = "کلید فرمان وصل است اما کنتاکتور جذب نمی‌شود و رله کنترل فاز خطای توالی فاز نشان می‌دهد.",
        difficulty = "حرفه‌ای",
        hint = "جای دو فاز L1 و L2 در ورودی کنترل فاز جابجا بسته شده است؛ سیم‌های اشتباه ورودی کنترل فاز را حذف و به ترتیب صحیح وصل کنید.",
        targetComponentIdToPower = "m3",
        brokenDesign =
          phaseControlMotorPreset().copy(
            id = "fault_phase_sequence",
            name = "عیب‌یابی ۵: خطای توالی کنترل فاز",
            description = "جای دو فاز در ورودی رله کنترل فاز جابجا شده است.",
            wires =
              phaseControlMotorPreset().wires.map { w ->
                when (w.id) {
                  "s1" -> w.copy(fromTerminalId = "L2", colorType = WireColorType.PHASE_L2)
                  "s2" -> w.copy(fromTerminalId = "L1", colorType = WireColorType.PHASE_L1)
                  else -> w
                }
              },
          ),
      ),
    )
}
