package com.example.domain.simulator

object CircuitSimulationEngine {

  fun nodeKey(componentId: String, terminalId: String): String = "$componentId:$terminalId"

  fun simulate(
    design: CircuitDesign,
    previousEnergizedCoils: Set<String> = emptySet(),
    timerElapsedSeconds: Map<String, Int> = emptyMap(),
  ): SimulationResult {
    val componentsById = design.components.associateBy { it.id }

    // Seed coils and timers for iterative fixed-point resolution (supports self-holding & interlocks)
    var currentEnergizedCoils = previousEnergizedCoils.toMutableSet()
    val currentTimerTriggered =
      design.components
        .filter { c ->
          c.type == ComponentType.TIMER_ON_DELAY &&
            previousEnergizedCoils.contains(c.id) &&
            (timerElapsedSeconds[c.id] ?: 0) >= c.delaySeconds
        }
        .map { it.id }
        .toMutableSet()

    // Track short-circuit tripped breakers during this evaluation
    val newlyTrippedIds =
      design.components.filter { it.isTripped }.map { it.id }.toMutableSet()

    var lastSignalsByNode: Map<String, Set<ElectricalSignal>> = emptyMap()
    var shortCircuitDetected = false

    // Up to 6 iterations handles cascaded contactors, self-holding latches, and electrical interlocks
    for (iter in 0 until 6) {
      val adjacency = buildAdjacencyGraph(
        design = design,
        energizedCoils = currentEnergizedCoils,
        timerTriggered = currentTimerTriggered,
        trippedIds = newlyTrippedIds,
      )
      val signalsByNode = propagateSignals(design, adjacency)
      lastSignalsByNode = signalsByNode

      // Check for short circuits (e.g., Phase + Neutral, Phase + Earth, or Phase + different Phase)
      var foundShort = false
      for ((_, sigs) in signalsByNode) {
        if (hasShortConflict(sigs)) {
          foundShort = true
          break
        }
      }
      if (foundShort) {
        shortCircuitDetected = true
        // Trip any closed MCB or RCD that is feeding energized nodes
        design.components.forEach { comp ->
          if ((comp.type == ComponentType.MCB_1P || comp.type == ComponentType.RCD) &&
            comp.isClosed &&
            !newlyTrippedIds.contains(comp.id)
          ) {
            newlyTrippedIds.add(comp.id)
          }
        }
        // Re-evaluate once with tripped protection
        val postTripAdj =
          buildAdjacencyGraph(
            design = design,
            energizedCoils = emptySet(),
            timerTriggered = emptySet(),
            trippedIds = newlyTrippedIds,
          )
        lastSignalsByNode = propagateSignals(design, postTripAdj)
        currentEnergizedCoils = mutableSetOf()
        currentTimerTriggered.clear()
        break
      }

      val nextEnergized = mutableSetOf<String>()
      for (comp in design.components) {
        if (comp.isFaultyBurned) continue
        if (comp.type == ComponentType.CONTACTOR || comp.type == ComponentType.TIMER_ON_DELAY) {
          val a1 = signalsByNode[nodeKey(comp.id, "A1")].orEmpty()
          val a2 = signalsByNode[nodeKey(comp.id, "A2")].orEmpty()
          if (has220Or380Across(a1, a2)) {
            nextEnergized.add(comp.id)
          }
        } else if (comp.type == ComponentType.PHASE_RELAY) {
          val l1 = signalsByNode[nodeKey(comp.id, "L1")].orEmpty().firstPhase()
          val l2 = signalsByNode[nodeKey(comp.id, "L2")].orEmpty().firstPhase()
          val l3 = signalsByNode[nodeKey(comp.id, "L3")].orEmpty().firstPhase()
          if (l1 != null && l2 != null && l3 != null &&
            setOf(l1, l2, l3).size == 3 &&
            isForwardPhaseSequence(l1, l2, l3)
          ) {
            nextEnergized.add(comp.id)
          }
        }
      }

      val nextTimerTriggered =
        design.components
          .filter { c ->
            c.type == ComponentType.TIMER_ON_DELAY &&
              nextEnergized.contains(c.id) &&
              (timerElapsedSeconds[c.id] ?: 0) >= c.delaySeconds
          }
          .map { it.id }
          .toSet()

      if (nextEnergized == currentEnergizedCoils && nextTimerTriggered == currentTimerTriggered) {
        break
      }
      currentEnergizedCoils = nextEnergized
      currentTimerTriggered.clear()
      currentTimerTriggered.addAll(nextTimerTriggered)
    }

    // Evaluate loads
    val litLamps = mutableSetOf<String>()
    val activeBuzzers = mutableSetOf<String>()
    val poweredSockets = mutableSetOf<String>()
    val motorStates = mutableMapOf<String, MotorRotation>()

    for (comp in design.components) {
      when (comp.type) {
        ComponentType.LAMP -> {
          if (!comp.isFaultyBurned) {
            val t1 = lastSignalsByNode[nodeKey(comp.id, "T1")].orEmpty()
            val t2 = lastSignalsByNode[nodeKey(comp.id, "T2")].orEmpty()
            if (has220Or380Across(t1, t2)) {
              litLamps.add(comp.id)
            }
          }
        }
        ComponentType.BUZZER -> {
          if (!comp.isFaultyBurned) {
            val t1 = lastSignalsByNode[nodeKey(comp.id, "T1")].orEmpty()
            val t2 = lastSignalsByNode[nodeKey(comp.id, "T2")].orEmpty()
            if (has220Or380Across(t1, t2)) {
              activeBuzzers.add(comp.id)
            }
          }
        }
        ComponentType.SOCKET -> {
          val l = lastSignalsByNode[nodeKey(comp.id, "L")].orEmpty()
          val n = lastSignalsByNode[nodeKey(comp.id, "N")].orEmpty()
          if (has220Or380Across(l, n)) {
            poweredSockets.add(comp.id)
          }
        }
        ComponentType.MOTOR_1P -> {
          if (!comp.isFaultyBurned) {
            val l = lastSignalsByNode[nodeKey(comp.id, "L")].orEmpty()
            val n = lastSignalsByNode[nodeKey(comp.id, "N")].orEmpty()
            motorStates[comp.id] =
              if (has220Or380Across(l, n)) MotorRotation.FORWARD else MotorRotation.STOPPED
          } else {
            motorStates[comp.id] = MotorRotation.STOPPED
          }
        }
        ComponentType.MOTOR_3P -> {
          if (comp.isFaultyBurned) {
            motorStates[comp.id] = MotorRotation.STOPPED
          } else {
            val u1 = lastSignalsByNode[nodeKey(comp.id, "U1")].orEmpty().firstPhase()
            val v1 = lastSignalsByNode[nodeKey(comp.id, "V1")].orEmpty().firstPhase()
            val w1 = lastSignalsByNode[nodeKey(comp.id, "W1")].orEmpty().firstPhase()
            val phases = listOfNotNull(u1, v1, w1)
            motorStates[comp.id] =
              when {
                phases.isEmpty() -> MotorRotation.STOPPED
                phases.toSet().size < 3 -> MotorRotation.PHASE_LOSS
                isForwardPhaseSequence(u1!!, v1!!, w1!!) -> MotorRotation.FORWARD
                else -> MotorRotation.REVERSE
              }
          }
        }
        else -> Unit
      }
    }

    // Build wire visual signals
    val wireSignals = mutableMapOf<String, ElectricalSignal>()
    val energizedWireIds = mutableSetOf<String>()
    for (wire in design.wires) {
      if (wire.isBrokenFault) {
        wireSignals[wire.id] = ElectricalSignal.NONE
        continue
      }
      val sigs =
        lastSignalsByNode[nodeKey(wire.fromComponentId, wire.fromTerminalId)].orEmpty() +
          lastSignalsByNode[nodeKey(wire.toComponentId, wire.toTerminalId)].orEmpty()
      val dominant = pickDominantSignal(sigs)
      wireSignals[wire.id] = dominant
      if (dominant != ElectricalSignal.NONE) {
        energizedWireIds.add(wire.id)
      }
    }

    // Build virtual multimeter readings for every terminal
    val terminalReadings = mutableMapOf<String, TerminalReading>()
    for (comp in design.components) {
      for (term in comp.type.terminals()) {
        val key = nodeKey(comp.id, term.id)
        val sigs = lastSignalsByNode[key].orEmpty()
        val dominant = pickDominantSignal(sigs)
        terminalReadings[key] = toTerminalReading(dominant)
      }
    }

    val diagnostics =
      analyzeCircuit(
        design = design,
        componentsById = componentsById,
        signalsByNode = lastSignalsByNode,
        energizedCoils = currentEnergizedCoils,
        motorStates = motorStates,
        litLamps = litLamps,
        shortCircuitDetected = shortCircuitDetected,
        trippedIds = newlyTrippedIds,
      )

    return SimulationResult(
      energizedCoils = currentEnergizedCoils,
      activeTimersElapsed = timerElapsedSeconds,
      timerTriggered = currentTimerTriggered,
      litLamps = litLamps,
      activeBuzzers = activeBuzzers,
      poweredSockets = poweredSockets,
      motorStates = motorStates,
      energizedWireIds = energizedWireIds,
      wireSignals = wireSignals,
      terminalReadings = terminalReadings,
      shortCircuitDetected = shortCircuitDetected,
      trippedComponentIds = newlyTrippedIds,
      diagnostics = diagnostics,
    )
  }

  private fun buildAdjacencyGraph(
    design: CircuitDesign,
    energizedCoils: Set<String>,
    timerTriggered: Set<String>,
    trippedIds: Set<String>,
  ): Map<String, Set<String>> {
    val adj = mutableMapOf<String, MutableSet<String>>()
    fun connect(a: String, b: String) {
      adj.getOrPut(a) { mutableSetOf() }.add(b)
      adj.getOrPut(b) { mutableSetOf() }.add(a)
    }

    // External wires
    for (wire in design.wires) {
      if (!wire.isBrokenFault) {
        connect(
          nodeKey(wire.fromComponentId, wire.fromTerminalId),
          nodeKey(wire.toComponentId, wire.toTerminalId),
        )
      }
    }

    // Internal conduction paths of each component
    for (comp in design.components) {
      val id = comp.id
      val effectiveTripped = trippedIds.contains(id) || comp.isTripped
      when (comp.type) {
        ComponentType.MCB_1P -> {
          if (comp.isClosed && !effectiveTripped && !comp.isFaultyBurned) {
            connect(nodeKey(id, "IN"), nodeKey(id, "OUT"))
          }
        }
        ComponentType.RCD -> {
          if (comp.isClosed && !effectiveTripped && !comp.isFaultyBurned) {
            connect(nodeKey(id, "L_IN"), nodeKey(id, "L_OUT"))
            connect(nodeKey(id, "N_IN"), nodeKey(id, "N_OUT"))
          }
        }
        ComponentType.THERMAL_OVERLOAD -> {
          if (!comp.isFaultyBurned) {
            connect(nodeKey(id, "T1_IN"), nodeKey(id, "T1_OUT"))
            connect(nodeKey(id, "T2_IN"), nodeKey(id, "T2_OUT"))
            connect(nodeKey(id, "T3_IN"), nodeKey(id, "T3_OUT"))
            if (!effectiveTripped) {
              connect(nodeKey(id, "NC_95"), nodeKey(id, "NC_96"))
            }
          }
        }
        ComponentType.SWITCH_1P -> {
          if (comp.isClosed && !comp.isFaultyBurned) {
            connect(nodeKey(id, "IN"), nodeKey(id, "OUT"))
          }
        }
        ComponentType.SWITCH_2WAY -> {
          if (!comp.isFaultyBurned) {
            if (comp.isClosed) {
              connect(nodeKey(id, "COM"), nodeKey(id, "T1"))
            } else {
              connect(nodeKey(id, "COM"), nodeKey(id, "T2"))
            }
          }
        }
        ComponentType.CROSS_SWITCH -> {
          if (!comp.isFaultyBurned) {
            if (comp.isClosed) {
              connect(nodeKey(id, "IN1"), nodeKey(id, "OUT1"))
              connect(nodeKey(id, "IN2"), nodeKey(id, "OUT2"))
            } else {
              connect(nodeKey(id, "IN1"), nodeKey(id, "OUT2"))
              connect(nodeKey(id, "IN2"), nodeKey(id, "OUT1"))
            }
          }
        }
        ComponentType.PHASE_RELAY -> {
          if (!comp.isFaultyBurned && energizedCoils.contains(id)) {
            connect(nodeKey(id, "COM"), nodeKey(id, "NO"))
          }
        }
        ComponentType.PUSH_NO -> {
          if (comp.isClosed && !comp.isFaultyBurned) {
            connect(nodeKey(id, "IN"), nodeKey(id, "OUT"))
          }
        }
        ComponentType.PUSH_NC -> {
          // NC conducts unless user presses it (isClosed == false means pressed/open)
          if (comp.isClosed && !comp.isFaultyBurned) {
            connect(nodeKey(id, "IN"), nodeKey(id, "OUT"))
          }
        }
        ComponentType.CONTACTOR -> {
          val energized = energizedCoils.contains(id) && !comp.isFaultyBurned
          if (energized) {
            connect(nodeKey(id, "L1_IN"), nodeKey(id, "L1_OUT"))
            connect(nodeKey(id, "L2_IN"), nodeKey(id, "L2_OUT"))
            connect(nodeKey(id, "L3_IN"), nodeKey(id, "L3_OUT"))
            connect(nodeKey(id, "NO_13"), nodeKey(id, "NO_14"))
          } else if (!comp.isFaultyBurned) {
            connect(nodeKey(id, "NC_21"), nodeKey(id, "NC_22"))
          }
        }
        ComponentType.TIMER_ON_DELAY -> {
          if (!comp.isFaultyBurned) {
            if (timerTriggered.contains(id)) {
              connect(nodeKey(id, "COM"), nodeKey(id, "NO"))
            } else {
              connect(nodeKey(id, "COM"), nodeKey(id, "NC"))
            }
          }
        }
        else -> Unit
      }
    }
    return adj
  }

  private fun propagateSignals(
    design: CircuitDesign,
    adjacency: Map<String, Set<String>>,
  ): Map<String, Set<ElectricalSignal>> {
    val result = mutableMapOf<String, MutableSet<ElectricalSignal>>()

    fun bfs(startNode: String, signal: ElectricalSignal) {
      val queue = ArrayDeque<String>()
      val visited = mutableSetOf<String>()
      queue.add(startNode)
      visited.add(startNode)
      while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        result.getOrPut(current) { mutableSetOf() }.add(signal)
        for (next in adjacency[current].orEmpty()) {
          if (visited.add(next)) {
            queue.add(next)
          }
        }
      }
    }

    for (comp in design.components) {
      when (comp.type) {
        ComponentType.SOURCE_1P -> {
          bfs(nodeKey(comp.id, "L"), ElectricalSignal.PHASE_L1)
          bfs(nodeKey(comp.id, "N"), ElectricalSignal.NEUTRAL)
          bfs(nodeKey(comp.id, "PE"), ElectricalSignal.EARTH)
        }
        ComponentType.SOURCE_3P -> {
          bfs(nodeKey(comp.id, "L1"), ElectricalSignal.PHASE_L1)
          bfs(nodeKey(comp.id, "L2"), ElectricalSignal.PHASE_L2)
          bfs(nodeKey(comp.id, "L3"), ElectricalSignal.PHASE_L3)
          bfs(nodeKey(comp.id, "N"), ElectricalSignal.NEUTRAL)
          bfs(nodeKey(comp.id, "PE"), ElectricalSignal.EARTH)
        }
        else -> Unit
      }
    }
    return result
  }

  private fun hasShortConflict(sigs: Set<ElectricalSignal>): Boolean {
    val phases = sigs.filter { it.isPhase() }.toSet()
    if (phases.size >= 2) return true // Phase-to-Phase short!
    if (phases.isNotEmpty() && (sigs.contains(ElectricalSignal.NEUTRAL) || sigs.contains(ElectricalSignal.EARTH))) {
      return true // Phase-to-Neutral or Phase-to-Earth short!
    }
    return false
  }

  private fun has220Or380Across(a: Set<ElectricalSignal>, b: Set<ElectricalSignal>): Boolean {
    if (a.isEmpty() || b.isEmpty()) return false
    val aPhase = a.firstPhase()
    val bPhase = b.firstPhase()
    if (aPhase != null && b.contains(ElectricalSignal.NEUTRAL)) return true
    if (bPhase != null && a.contains(ElectricalSignal.NEUTRAL)) return true
    if (aPhase != null && bPhase != null && aPhase != bPhase) return true
    return false
  }

  private fun ElectricalSignal.isPhase(): Boolean =
    this == ElectricalSignal.PHASE_L1 ||
      this == ElectricalSignal.PHASE_L2 ||
      this == ElectricalSignal.PHASE_L3

  private fun Set<ElectricalSignal>.firstPhase(): ElectricalSignal? =
    firstOrNull { it.isPhase() }

  private fun isForwardPhaseSequence(
    u: ElectricalSignal,
    v: ElectricalSignal,
    w: ElectricalSignal,
  ): Boolean {
    return (u == ElectricalSignal.PHASE_L1 && v == ElectricalSignal.PHASE_L2 && w == ElectricalSignal.PHASE_L3) ||
      (u == ElectricalSignal.PHASE_L2 && v == ElectricalSignal.PHASE_L3 && w == ElectricalSignal.PHASE_L1) ||
      (u == ElectricalSignal.PHASE_L3 && v == ElectricalSignal.PHASE_L1 && w == ElectricalSignal.PHASE_L2)
  }

  private fun pickDominantSignal(sigs: Set<ElectricalSignal>): ElectricalSignal {
    if (hasShortConflict(sigs)) return ElectricalSignal.SHORT_CIRCUIT
    return when {
      sigs.contains(ElectricalSignal.PHASE_L1) -> ElectricalSignal.PHASE_L1
      sigs.contains(ElectricalSignal.PHASE_L2) -> ElectricalSignal.PHASE_L2
      sigs.contains(ElectricalSignal.PHASE_L3) -> ElectricalSignal.PHASE_L3
      sigs.contains(ElectricalSignal.NEUTRAL) -> ElectricalSignal.NEUTRAL
      sigs.contains(ElectricalSignal.EARTH) -> ElectricalSignal.EARTH
      else -> ElectricalSignal.NONE
    }
  }

  private fun toTerminalReading(signal: ElectricalSignal): TerminalReading =
    when (signal) {
      ElectricalSignal.PHASE_L1 -> TerminalReading(signal, "۲۲۰V (L1)", "فاز ۱ برق‌دار (فازمتر روشن)")
      ElectricalSignal.PHASE_L2 -> TerminalReading(signal, "۲۲۰V (L2)", "فاز ۲ برق‌دار (فازمتر روشن)")
      ElectricalSignal.PHASE_L3 -> TerminalReading(signal, "۲۲۰V (L3)", "فاز ۳ برق‌دار (فازمتر روشن)")
      ElectricalSignal.NEUTRAL -> TerminalReading(signal, "۰V (N)", "سیم نول متصل به شینه")
      ElectricalSignal.EARTH -> TerminalReading(signal, "۰V (PE)", "سیم ارت حفاظتی متصل")
      ElectricalSignal.SHORT_CIRCUIT -> TerminalReading(signal, "خطر!", "اتصال کوتاه مستقیم شناسایی شد!")
      ElectricalSignal.NONE -> TerminalReading(signal, "۰V / باز", "بی‌برق یا مدار قطع است")
    }

  private fun analyzeCircuit(
    design: CircuitDesign,
    componentsById: Map<String, CircuitComponent>,
    signalsByNode: Map<String, Set<ElectricalSignal>>,
    energizedCoils: Set<String>,
    motorStates: Map<String, MotorRotation>,
    litLamps: Set<String>,
    shortCircuitDetected: Boolean,
    trippedIds: Set<String>,
  ): List<CircuitDiagnostic> {
    val list = mutableListOf<CircuitDiagnostic>()

    if (shortCircuitDetected) {
      list.add(
        CircuitDiagnostic(
          severity = DiagnosticSeverity.ERROR,
          title = "اتصال کوتاه (Short Circuit)!",
          message = "سیم فاز مستقیماً به نول، ارت یا فاز دیگر متصل شده است. فیوز حفاظتی برای جلوگیری از آتش‌سوزی تریپ داد.",
        )
      )
    }

    if (design.components.none {
        it.type == ComponentType.SOURCE_1P || it.type == ComponentType.SOURCE_3P
      }
    ) {
      list.add(
        CircuitDiagnostic(
          severity = DiagnosticSeverity.WARNING,
          title = "نبود منبع تغذیه",
          message = "برای اجرای شبیه‌سازی، یک منبع تک‌فاز یا سه‌فاز به مدار اضافه کنید.",
        )
      )
    }

    val hasProtection =
      design.components.any { it.type == ComponentType.MCB_1P || it.type == ComponentType.RCD }
    if (design.components.isNotEmpty() && !hasProtection) {
      list.add(
        CircuitDiagnostic(
          severity = DiagnosticSeverity.WARNING,
          title = "نبود حفاظت فیوز/محافظ جان",
          message = "طبق استاندارد مبحث ۱۳، پیش از کلیدها و بارها حتماً از فیوز مینیاتوری (MCB) یا محافظ جان استفاده کنید.",
        )
      )
    }

    trippedIds.forEach { id ->
      componentsById[id]?.let { comp ->
        list.add(
          CircuitDiagnostic(
            severity = DiagnosticSeverity.ERROR,
            title = "قطع حفاظتی (${comp.label})",
            message = "تجهیز حفاظتی در وضعیت قطع/تریپ است. پس از رفع خطا با لمس آن ریست کنید.",
          )
        )
      }
    }

    motorStates.forEach { (id, state) ->
      val comp = componentsById[id] ?: return@forEach
      when (state) {
        MotorRotation.PHASE_LOSS ->
          list.add(
            CircuitDiagnostic(
              severity = DiagnosticSeverity.ERROR,
              title = "خطای دو فاز شدن (${comp.label})",
              message = "موتور سه‌فاز تمام سه فاز L1, L2, L3 را دریافت نمی‌کند! خطر سوختن سیم‌پیچ وجود دارد.",
            )
          )
        MotorRotation.FORWARD ->
          list.add(
            CircuitDiagnostic(
              severity = DiagnosticSeverity.OK,
              title = "${comp.label} در حال کار (راست‌گرد)",
              message = "موتور با توالی فاز استاندارد در جهت عقربه‌های ساعت می‌چرخد.",
            )
          )
        MotorRotation.REVERSE ->
          list.add(
            CircuitDiagnostic(
              severity = DiagnosticSeverity.OK,
              title = "${comp.label} در حال کار (چپ‌گرد)",
              message = "به دلیل جابجایی دو فاز، موتور در خلاف جهت عقربه‌های ساعت می‌چرخد.",
            )
          )
        MotorRotation.STOPPED -> Unit
      }

      // Check PE grounding on motors
      val peSigs = signalsByNode[nodeKey(id, "PE")].orEmpty()
      if (!peSigs.contains(ElectricalSignal.EARTH)) {
        list.add(
          CircuitDiagnostic(
            severity = DiagnosticSeverity.WARNING,
            title = "نبود ارت بدنه (${comp.label})",
            message = "ترمینال PE موتور به سیم ارت متصل نیست.",
          )
        )
      }
    }

    // Check ungrounded sockets
    design.components.filter { it.type == ComponentType.SOCKET }.forEach { sock ->
      val peSigs = signalsByNode[nodeKey(sock.id, "PE")].orEmpty()
      if (!peSigs.contains(ElectricalSignal.EARTH)) {
        list.add(
          CircuitDiagnostic(
            severity = DiagnosticSeverity.WARNING,
            title = "پریز بدون اتصال ارت (${sock.label})",
            message = "پین ارت پریز به خط PE متصل نشده است.",
          )
        )
      }
    }

    // Check lamps with phase on T1 but missing neutral on T2
    design.components.filter { it.type == ComponentType.LAMP }.forEach { lamp ->
      if (!litLamps.contains(lamp.id)) {
        val t1 = signalsByNode[nodeKey(lamp.id, "T1")].orEmpty()
        val t2 = signalsByNode[nodeKey(lamp.id, "T2")].orEmpty()
        if (t1.any { it.isPhase() } && !t2.contains(ElectricalSignal.NEUTRAL)) {
          list.add(
            CircuitDiagnostic(
              severity = DiagnosticSeverity.WARNING,
              title = "قطعی نول لامپ (${lamp.label})",
              message = "فاز به لامپ رسیده ولی مسیر برگشت نول (N) برقرار نیست.",
            )
          )
        }
      }
    }

    // Report faulty/burned components
    design.components.filter { it.isFaultyBurned }.forEach { comp ->
      list.add(
        CircuitDiagnostic(
          severity = DiagnosticSeverity.ERROR,
          title = "خرابی قطعه (${comp.label})",
          message = "قطعه دچار سوختگی بوبین یا خرابی تیغه داخلی است؛ در حالت عیب‌یابی آن را تعمیر/تعویض کنید.",
        )
      )
    }

    // Report phase relay status if present
    design.components.filter { it.type == ComponentType.PHASE_RELAY && !it.isFaultyBurned }.forEach { pr ->
      if (!energizedCoils.contains(pr.id)) {
        val l1 = signalsByNode[nodeKey(pr.id, "L1")].orEmpty().firstPhase()
        val l2 = signalsByNode[nodeKey(pr.id, "L2")].orEmpty().firstPhase()
        val l3 = signalsByNode[nodeKey(pr.id, "L3")].orEmpty().firstPhase()
        val msg =
          if (listOfNotNull(l1, l2, l3).toSet().size < 3)
            "رله کنترل فاز یک یا چند فاز ورودی ندارد و فرمان را قطع نگه داشته است."
          else
            "توالی فازهای ورودی به کنترل فاز جابجا است (L1/L2 را اصلاح کنید)."
        list.add(
          CircuitDiagnostic(
            severity = DiagnosticSeverity.ERROR,
            title = "خطای رله کنترل فاز (${pr.label})",
            message = msg,
          )
        )
      }
    }

    // Check burned components or broken wires during live debug hints if nothing running
    if (list.isEmpty() && (litLamps.isNotEmpty() || energizedCoils.isNotEmpty())) {
      list.add(
        CircuitDiagnostic(
          severity = DiagnosticSeverity.OK,
          title = "مدار سالم و استاندارد است",
          message = "تمامی اتصالات، مسیر تغذیه و حفاظت‌ها در وضعیت مطلوب قرار دارند.",
        )
      )
    }

    return list
  }
}
