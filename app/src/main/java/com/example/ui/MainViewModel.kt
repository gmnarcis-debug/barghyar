package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BarghYarRepository
import com.example.data.local.CircuitEntity
import com.example.domain.simulator.CircuitComponent
import com.example.domain.simulator.CircuitDesign
import com.example.domain.simulator.CircuitPresets
import com.example.domain.simulator.CircuitSimulationEngine
import com.example.domain.simulator.CircuitWire
import com.example.domain.simulator.ComponentType
import com.example.domain.simulator.FaultChallenge
import com.example.domain.simulator.MotorRotation
import com.example.domain.simulator.SimulationResult
import com.example.domain.simulator.TerminalReading
import com.example.domain.simulator.WireColorType
import com.example.domain.simulator.terminals
import com.example.ui.theme.ThemeMode
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SimulatorMode(val titleFa: String) {
  DESIGN("طراحی"),
  RUN("اجرا و تست"),
  TROUBLESHOOT("عیب‌یابی"),
}

data class SimulatorUiState(
  val design: CircuitDesign = CircuitPresets.presets.first(),
  val mode: SimulatorMode = SimulatorMode.DESIGN,
  val simulationResult: SimulationResult = CircuitSimulationEngine.simulate(CircuitPresets.presets.first()),
  val selectedComponentId: String? = null,
  val pendingWireStart: Pair<String, String>? = null, // componentId to terminalId
  val selectedWireColor: WireColorType? = null, // null = automatic from terminal
  val probeModeEnabled: Boolean = false,
  val probedTerminalKey: String? = null,
  val probedReading: TerminalReading? = null,
  val activeChallenge: FaultChallenge? = null,
  val challengeSolved: Boolean = false,
  val timerSeconds: Map<String, Int> = emptyMap(),
  val beginnerGuidesEnabled: Boolean = true,
  val canvasZoom: Float = 1.0f,
  val statusMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: BarghYarRepository

  init {
    val db = AppDatabase.getInstance(application)
    repository = BarghYarRepository(db.barghYarDao(), application)
  }

  val themeMode: StateFlow<ThemeMode> =
    repository.themeMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.DARK)

  val preferredLevel: StateFlow<String> =
    repository.preferredLevel.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "ALL")

  val completedLessonIds: StateFlow<Set<String>> =
    repository.completedLessonIds.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptySet(),
    )

  val savedCircuits: StateFlow<List<CircuitEntity>> =
    repository.savedCircuits.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      emptyList(),
    )

  private val _simState = MutableStateFlow(SimulatorUiState())
  val simState: StateFlow<SimulatorUiState> = _simState.asStateFlow()

  private var timerTickerJob: Job? = null

  init {
    recomputeSimulation(preserveLatch = false)
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setPreferredLevel(level: String) {
    viewModelScope.launch { repository.setPreferredLevel(level) }
  }

  fun toggleLessonCompleted(lessonId: String, completed: Boolean) {
    viewModelScope.launch { repository.toggleLessonCompleted(lessonId, completed) }
  }

  fun setSimulatorMode(mode: SimulatorMode) {
    _simState.update {
      it.copy(
        mode = mode,
        pendingWireStart = null,
        probeModeEnabled = mode == SimulatorMode.TROUBLESHOOT || it.probeModeEnabled,
        statusMessage = null,
      )
    }
    if (mode == SimulatorMode.RUN || mode == SimulatorMode.TROUBLESHOOT) {
      startTimerTicker()
    } else {
      stopTimerTicker()
    }
    recomputeSimulation(preserveLatch = mode != SimulatorMode.DESIGN)
  }

  fun toggleProbeMode() {
    _simState.update {
      val next = !it.probeModeEnabled
      it.copy(
        probeModeEnabled = next,
        pendingWireStart = null,
        probedTerminalKey = if (!next) null else it.probedTerminalKey,
        probedReading = if (!next) null else it.probedReading,
      )
    }
  }

  fun selectWireColor(colorType: WireColorType?) {
    _simState.update { it.copy(selectedWireColor = colorType) }
  }

  fun toggleBeginnerGuides() {
    _simState.update {
      val next = !it.beginnerGuidesEnabled
      it.copy(
        beginnerGuidesEnabled = next,
        statusMessage = if (next) "راهنمای مبتدی و برچسب ترمینال‌ها فعال شد." else "نمای حرفه‌ای (بدون راهنما) فعال شد.",
      )
    }
  }

  fun setCanvasZoom(zoom: Float) {
    _simState.update { it.copy(canvasZoom = zoom.coerceIn(0.75f, 1.35f)) }
  }

  fun undoLastWire() {
    _simState.update { state ->
      if (state.design.wires.isEmpty()) return@update state
      state.copy(
        design = state.design.copy(wires = state.design.wires.dropLast(1)),
        pendingWireStart = null,
        statusMessage = "آخرین سیم حذف شد.",
      )
    }
    recomputeSimulation(preserveLatch = true)
  }

  fun clearAllWires() {
    _simState.update { state ->
      state.copy(
        design = state.design.copy(wires = emptyList()),
        pendingWireStart = null,
        statusMessage = "تمام سیم‌های مدار پاک شدند.",
      )
    }
    recomputeSimulation(preserveLatch = false)
  }

  fun renameComponent(componentId: String, newLabel: String) {
    val clean = newLabel.trim()
    if (clean.isEmpty()) return
    _simState.update { state ->
      state.copy(
        design =
          state.design.copy(
            components =
              state.design.components.map {
                if (it.id == componentId) it.copy(label = clean) else it
              }
          ),
        statusMessage = "نام قطعه به «$clean» تغییر یافت.",
      )
    }
  }

  fun repairBurnedComponent(componentId: String) {
    _simState.update { state ->
      state.copy(
        design =
          state.design.copy(
            components =
              state.design.components.map {
                if (it.id == componentId) it.copy(isFaultyBurned = false, isTripped = false) else it
              }
          ),
        statusMessage = "قطعه معیوب تعمیر و تعویض شد!",
      )
    }
    recomputeSimulation(preserveLatch = true)
  }

  fun injectRandomPracticeFault() {
    val state = _simState.value
    val wires = state.design.wires.filter { !it.isBrokenFault }
    if (wires.isEmpty()) {
      _simState.update { it.copy(statusMessage = "ابتدا مدار را سیم‌کشی کنید یا یک الگوی آماده باز کنید.") }
      return
    }
    val targetWire = wires.random()
    _simState.update { s ->
      s.copy(
        mode = SimulatorMode.TROUBLESHOOT,
        probeModeEnabled = true,
        activeChallenge = null,
        challengeSolved = false,
        design =
          s.design.copy(
            wires =
              s.design.wires.map {
                if (it.id == targetWire.id) it.copy(isBrokenFault = true) else it
              }
          ),
        statusMessage = "یک قطعی پنهان در مدار ایجاد شد! با فازمتر آن را پیدا و با لمس سیم تعمیر کنید.",
      )
    }
    startTimerTicker()
    recomputeSimulation(preserveLatch = false)
  }

  fun selectComponent(componentId: String?) {
    _simState.update { it.copy(selectedComponentId = componentId) }
  }

  fun addComponent(type: ComponentType) {
    val count = _simState.value.design.components.count { it.type == type } + 1
    val newId = "c_${UUID.randomUUID().toString().take(6)}"
    val offset = (_simState.value.design.components.size % 5) * 28f
    val newComp =
      CircuitComponent(
        id = newId,
        type = type,
        label = "${type.shortCode} $count",
        x = 70f + offset,
        y = 90f + offset,
        isClosed = type != ComponentType.PUSH_NO,
      )
    _simState.update { state ->
      val updated = state.design.copy(components = state.design.components + newComp)
      state.copy(
        design = updated,
        selectedComponentId = newId,
        statusMessage = "قطعه «${type.titleFa}» به صفحه اضافه شد.",
      )
    }
    recomputeSimulation(preserveLatch = false)
  }

  fun moveComponent(componentId: String, deltaX: Float, deltaY: Float) {
    _simState.update { state ->
      val updatedComps =
        state.design.components.map { c ->
          if (c.id == componentId) {
            c.copy(
              x = (c.x + deltaX).coerceIn(8f, 620f),
              y = (c.y + deltaY).coerceIn(8f, 760f),
            )
          } else c
        }
      state.copy(design = state.design.copy(components = updatedComps))
    }
  }

  fun deleteComponent(componentId: String) {
    _simState.update { state ->
      val updated =
        state.design.copy(
          components = state.design.components.filterNot { it.id == componentId },
          wires =
            state.design.wires.filterNot {
              it.fromComponentId == componentId || it.toComponentId == componentId
            },
        )
      state.copy(
        design = updated,
        selectedComponentId = null,
        pendingWireStart = null,
        statusMessage = "قطعه و سیم‌های متصل آن حذف شدند.",
      )
    }
    recomputeSimulation(preserveLatch = false)
  }

  /** شستی‌ها لحظه‌ای‌اند: با لمس فشرده می‌شوند و خودکار رها می‌شوند (مثل شستی واقعی). */
  private val pushReleaseJobs = mutableMapOf<String, Job>()

  private fun pressPushButton(componentId: String) {
    val comp = _simState.value.design.components.find { it.id == componentId } ?: return
    val pressedClosed = comp.type == ComponentType.PUSH_NO // NO با فشردن وصل می‌شود، NC باز
    val restClosed = comp.type == ComponentType.PUSH_NC
    fun setClosed(closed: Boolean) {
      _simState.update { state ->
        state.copy(
          design =
            state.design.copy(
              components =
                state.design.components.map {
                  if (it.id == componentId) it.copy(isClosed = closed) else it
                }
            )
        )
      }
      recomputeSimulation(preserveLatch = true)
    }
    setClosed(pressedClosed)
    pushReleaseJobs[componentId]?.cancel()
    pushReleaseJobs[componentId] =
      viewModelScope.launch {
        delay(450L)
        setClosed(restClosed)
        pushReleaseJobs.remove(componentId)
      }
  }

  fun toggleComponentInteractive(componentId: String) {
    val target = _simState.value.design.components.find { it.id == componentId }
    if (target != null &&
      (target.type == ComponentType.PUSH_NO || target.type == ComponentType.PUSH_NC)
    ) {
      pressPushButton(componentId)
      return
    }
    _simState.update { state ->
      val updatedComps =
        state.design.components.map { c ->
          if (c.id != componentId) c
          else {
            when {
              c.isTripped -> c.copy(isTripped = false, isClosed = true)
              c.type == ComponentType.MCB_1P ||
                c.type == ComponentType.RCD ||
                c.type == ComponentType.SWITCH_1P ||
                c.type == ComponentType.SWITCH_2WAY ||
                c.type == ComponentType.CROSS_SWITCH ||
                c.type == ComponentType.PUSH_NO ||
                c.type == ComponentType.PUSH_NC -> c.copy(isClosed = !c.isClosed)
              else -> c
            }
          }
        }
      state.copy(design = state.design.copy(components = updatedComps))
    }
    recomputeSimulation(preserveLatch = true)
  }

  fun adjustTimerDelay(componentId: String, seconds: Int) {
    _simState.update { state ->
      val updated =
        state.design.components.map {
          if (it.id == componentId) it.copy(delaySeconds = seconds.coerceIn(1, 15)) else it
        }
      state.copy(design = state.design.copy(components = updated))
    }
    recomputeSimulation(preserveLatch = true)
  }

  fun onTerminalTapped(componentId: String, terminalId: String) {
    val state = _simState.value
    // If probe mode is active (or in Run/Troubleshoot mode when probe enabled), read voltage!
    if (state.probeModeEnabled) {
      val key = CircuitSimulationEngine.nodeKey(componentId, terminalId)
      val reading = state.simulationResult.terminalReadings[key]
      _simState.update {
        it.copy(
          probedTerminalKey = key,
          probedReading = reading,
          statusMessage = reading?.let { r -> "${r.voltageLabel} — ${r.detailFa}" },
        )
      }
      return
    }

    if (state.mode == SimulatorMode.RUN) {
      // Quick toggle component if tapping in RUN mode without probe
      toggleComponentInteractive(componentId)
      return
    }

    val start = state.pendingWireStart
    if (start == null) {
      val srcComp = state.design.components.find { it.id == componentId }
      val termLabel = srcComp?.type?.terminals()?.find { it.id == terminalId }?.label ?: terminalId
      _simState.update {
        it.copy(
          pendingWireStart = componentId to terminalId,
          statusMessage = "مبدا: ${srcComp?.label ?: ""} ($termLabel) — ترمینال مقصد را لمس کنید.",
        )
      }
    } else if (start.first == componentId && start.second == terminalId) {
      _simState.update { it.copy(pendingWireStart = null, statusMessage = "سیم‌کشی لغو شد.") }
    } else {
      val duplicate =
        state.design.wires.any { w ->
          (w.fromComponentId == start.first &&
            w.fromTerminalId == start.second &&
            w.toComponentId == componentId &&
            w.toTerminalId == terminalId) ||
            (w.toComponentId == start.first &&
              w.toTerminalId == start.second &&
              w.fromComponentId == componentId &&
              w.fromTerminalId == terminalId)
        }
      if (duplicate) {
        _simState.update {
          it.copy(pendingWireStart = null, statusMessage = "این اتصال قبلاً برقرار شده است.")
        }
        return
      }
      val sourceComp = state.design.components.find { it.id == start.first }
      val autoColor =
        sourceComp?.type?.terminals()?.find { it.id == start.second }?.defaultWireColor
          ?: WireColorType.RETURN
      val chosenColor = state.selectedWireColor ?: autoColor
      val newWire =
        CircuitWire(
          id = "w_${UUID.randomUUID().toString().take(6)}",
          fromComponentId = start.first,
          fromTerminalId = start.second,
          toComponentId = componentId,
          toTerminalId = terminalId,
          colorType = chosenColor,
        )
      _simState.update {
        it.copy(
          design = it.design.copy(wires = it.design.wires + newWire),
          pendingWireStart = null,
          statusMessage = "سیم متصل شد.",
        )
      }
      recomputeSimulation(preserveLatch = true)
    }
  }

  fun onWireTapped(wireId: String) {
    val state = _simState.value
    val wire = state.design.wires.find { it.id == wireId } ?: return
    if (wire.isBrokenFault && state.mode == SimulatorMode.TROUBLESHOOT) {
      // Repair the broken wire!
      _simState.update { s ->
        val updatedWires =
          s.design.wires.map { if (it.id == wireId) it.copy(isBrokenFault = false) else it }
        s.copy(
          design = s.design.copy(wires = updatedWires),
          statusMessage = "قطعی داخلی سیم پیدا و تعمیر شد!",
        )
      }
      recomputeSimulation(preserveLatch = true)
    } else if (state.mode != SimulatorMode.RUN) {
      _simState.update { s ->
        s.copy(
          design = s.design.copy(wires = s.design.wires.filterNot { it.id == wireId }),
          statusMessage = "سیم انتخاب‌شده حذف شد.",
        )
      }
      recomputeSimulation(preserveLatch = true)
    }
  }

  fun loadPreset(presetId: String) {
    val preset = CircuitPresets.getById(presetId) ?: return
    _simState.update {
      it.copy(
        design = preset,
        activeChallenge = null,
        challengeSolved = false,
        pendingWireStart = null,
        selectedComponentId = null,
        timerSeconds = emptyMap(),
        probedReading = null,
        probedTerminalKey = null,
        statusMessage = "مدار آماده «${preset.name}» بارگذاری شد.",
      )
    }
    recomputeSimulation(preserveLatch = false)
  }

  fun newBlankCircuit(threePhase: Boolean = false) {
    val srcComp =
      if (threePhase) CircuitComponent("src3", ComponentType.SOURCE_3P, "سه‌فاز ۳۸۰V", 50f, 35f)
      else CircuitComponent("src1", ComponentType.SOURCE_1P, "تک‌فاز ۲۲۰V", 50f, 35f)
    val blank =
      CircuitDesign(
        id = "custom_${System.currentTimeMillis()}",
        name = if (threePhase) "تابلو سه‌فاز جدید" else "مدار تک‌فاز جدید",
        description = "مدار طراحی شده توسط کاربر",
        components = listOf(srcComp),
        wires = emptyList(),
      )
    _simState.update {
      it.copy(
        design = blank,
        mode = SimulatorMode.DESIGN,
        activeChallenge = null,
        challengeSolved = false,
        pendingWireStart = null,
        selectedComponentId = null,
        timerSeconds = emptyMap(),
        probedReading = null,
        probedTerminalKey = null,
        statusMessage =
          if (threePhase) "صفحه جدید با منبع سه‌فاز ۳۸۰V آماده طراحی است."
          else "صفحه جدید با منبع تک‌فاز ۲۲۰V آماده طراحی است.",
      )
    }
    stopTimerTicker()
    recomputeSimulation(preserveLatch = false)
  }

  fun startChallenge(challenge: FaultChallenge) {
    _simState.update {
      it.copy(
        design = challenge.brokenDesign,
        mode = SimulatorMode.TROUBLESHOOT,
        activeChallenge = challenge,
        challengeSolved = false,
        probeModeEnabled = true,
        pendingWireStart = null,
        selectedComponentId = null,
        timerSeconds = emptyMap(),
        probedReading = null,
        probedTerminalKey = null,
        statusMessage = "چالش عیب‌یابی شروع شد! با فازمتر نقاط مدار را بررسی کنید.",
      )
    }
    startTimerTicker()
    recomputeSimulation(preserveLatch = false)
  }

  fun saveCurrentCircuit(name: String) {
    val trimmed = name.trim().ifEmpty { "مدار بدون نام" }
    val updatedDesign = _simState.value.design.copy(name = trimmed)
    _simState.update { it.copy(design = updatedDesign, statusMessage = "مدار «$trimmed» ذخیره شد.") }
    val existingId = savedCircuits.value.firstOrNull { it.name == trimmed }?.id ?: 0L
    viewModelScope.launch {
      repository.saveCircuit(
        CircuitEntity(
          id = existingId,
          name = trimmed,
          description = updatedDesign.description,
          categoryLabel = "سفارشی",
          payloadJson = updatedDesign.toJson(),
        )
      )
    }
  }

  fun loadSavedCircuit(entity: CircuitEntity) {
    val parsed = CircuitDesign.fromJson(entity.payloadJson) ?: return
    _simState.update {
      it.copy(
        design = parsed,
        activeChallenge = null,
        challengeSolved = false,
        pendingWireStart = null,
        selectedComponentId = null,
        timerSeconds = emptyMap(),
        statusMessage = "مدار «${entity.name}» بارگذاری شد.",
      )
    }
    recomputeSimulation(preserveLatch = false)
  }

  fun deleteSavedCircuit(id: Long) {
    viewModelScope.launch { repository.deleteCircuit(id) }
  }

  fun clearStatusMessage() {
    _simState.update { it.copy(statusMessage = null) }
  }

  private fun recomputeSimulation(preserveLatch: Boolean) {
    val current = _simState.value
    val prevCoils = if (preserveLatch) current.simulationResult.energizedCoils else emptySet()
    val result =
      CircuitSimulationEngine.simulate(
        design = current.design,
        previousEnergizedCoils = prevCoils,
        timerElapsedSeconds = current.timerSeconds,
      )

    // Persist tripped state into design components if a short-circuit occurred
    val updatedDesign =
      if (result.shortCircuitDetected && result.trippedComponentIds.isNotEmpty()) {
        current.design.copy(
          components =
            current.design.components.map { c ->
              if (result.trippedComponentIds.contains(c.id)) c.copy(isTripped = true, isClosed = false)
              else c
            }
        )
      } else {
        current.design
      }

    // Check if active troubleshooting challenge is solved
    val challenge = current.activeChallenge
    val solved =
      if (challenge != null && !result.shortCircuitDetected) {
        val targetId = challenge.targetComponentIdToPower
        val targetWorking =
          result.litLamps.contains(targetId) ||
            result.poweredSockets.contains(targetId) ||
            result.motorStates[targetId] == MotorRotation.FORWARD ||
            result.motorStates[targetId] == MotorRotation.REVERSE
        // For challenge 2 (self-holding), also verify START pushbutton is released OR latch wire exists
        if (challenge.id == "fault_missing_self_hold") {
          val startButton = updatedDesign.components.find { it.id == "start1" }
          val hasLatchPath = result.energizedCoils.contains("km1") && startButton?.isClosed == false
          targetWorking && hasLatchPath
        } else {
          targetWorking
        }
      } else {
        current.challengeSolved
      }

    _simState.update {
      it.copy(
        design = updatedDesign,
        simulationResult = result,
        challengeSolved = solved,
        probedReading = it.probedTerminalKey?.let { k -> result.terminalReadings[k] },
      )
    }
  }

  private fun startTimerTicker() {
    if (timerTickerJob?.isActive == true) return
    timerTickerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val state = _simState.value
          if (state.mode == SimulatorMode.DESIGN) break
          val activeTimers =
            state.design.components.filter {
              it.type == ComponentType.TIMER_ON_DELAY &&
                state.simulationResult.energizedCoils.contains(it.id)
            }
          if (activeTimers.isNotEmpty()) {
            val nextMap = state.timerSeconds.toMutableMap()
            var changed = false
            activeTimers.forEach { t ->
              val cur = nextMap[t.id] ?: 0
              if (cur < t.delaySeconds) {
                nextMap[t.id] = cur + 1
                changed = true
              }
            }
            // Reset unenergized timers
            state.design.components
              .filter {
                it.type == ComponentType.TIMER_ON_DELAY &&
                  !state.simulationResult.energizedCoils.contains(it.id)
              }
              .forEach { t ->
                if ((nextMap[t.id] ?: 0) != 0) {
                  nextMap[t.id] = 0
                  changed = true
                }
              }
            if (changed) {
              _simState.update { it.copy(timerSeconds = nextMap) }
              recomputeSimulation(preserveLatch = true)
            }
          } else if (state.timerSeconds.values.any { it != 0 }) {
            _simState.update { it.copy(timerSeconds = emptyMap()) }
            recomputeSimulation(preserveLatch = true)
          }
        }
      }
  }

  private fun stopTimerTicker() {
    timerTickerJob?.cancel()
    timerTickerJob = null
  }

  override fun onCleared() {
    super.onCleared()
    pushReleaseJobs.values.forEach { it.cancel() }
    stopTimerTicker()
  }
}
