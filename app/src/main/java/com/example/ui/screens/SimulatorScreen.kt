package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.CircuitEntity
import com.example.domain.simulator.CircuitComponent
import com.example.domain.simulator.CircuitDesign
import com.example.domain.simulator.CircuitSimulationEngine
import com.example.domain.simulator.ComponentType
import com.example.domain.simulator.DiagnosticSeverity
import com.example.domain.simulator.ElectricalSignal
import com.example.domain.simulator.FaultChallenge
import com.example.domain.simulator.MotorRotation
import com.example.domain.simulator.SimulationResult
import com.example.domain.simulator.WireColorType
import com.example.domain.simulator.terminals
import com.example.ui.MainViewModel
import com.example.ui.SimulatorMode
import com.example.ui.SimulatorUiState
import com.example.ui.components.ElectricalComponentSymbol
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CrimsonFault
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.WirePalette
import com.example.util.PersianUtils
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun SimulatorScreen(
  state: SimulatorUiState,
  savedCircuits: List<CircuitEntity>,
  onSetMode: (SimulatorMode) -> Unit,
  onToggleProbe: () -> Unit,
  onSelectWireColor: (WireColorType?) -> Unit,
  onAddComponent: (ComponentType) -> Unit,
  onMoveComponent: (String, Float, Float) -> Unit,
  onSelectComponent: (String?) -> Unit,
  onDeleteComponent: (String) -> Unit,
  onToggleComponentInteractive: (String) -> Unit,
  onAdjustTimerDelay: (String, Int) -> Unit,
  onTapTerminal: (String, String) -> Unit,
  onTapWire: (String) -> Unit,
  onLoadPreset: (String) -> Unit,
  onNewBlank: () -> Unit,
  onSaveCircuit: (String) -> Unit,
  onLoadSaved: (CircuitEntity) -> Unit,
  onDeleteSaved: (Long) -> Unit,
  onStartChallenge: (FaultChallenge) -> Unit,
) {
  val vm: MainViewModel = viewModel()
  var showPalette by remember { mutableStateOf(false) }
  var showPresetsSheet by remember { mutableStateOf(false) }
  var showDiagnosticsSheet by remember { mutableStateOf(false) }
  var showSaveDialog by remember { mutableStateOf(false) }
  var renamingComponent by remember { mutableStateOf<CircuitComponent?>(null) }

  val errorCount =
    state.simulationResult.diagnostics.count { it.severity == DiagnosticSeverity.ERROR }

  Column(modifier = Modifier.fillMaxSize()) {
    // Top Toolbar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = state.design.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                when (state.mode) {
                  SimulatorMode.DESIGN -> "قطعات را بکشید و دو ترمینال را لمس کنید تا سیم کشیده شود"
                  SimulatorMode.RUN -> "کلیدها، شستی‌ها و فیوزها را برای تست زنده لمس کنید"
                  SimulatorMode.TROUBLESHOOT -> "با فازمتر نقاط را چک کرده و سیم/قطعه معیوب را اصلاح کنید"
                },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { showPresetsSheet = true },
              modifier = Modifier.testTag("sim_presets_button"),
            ) {
              Icon(Icons.Filled.FolderOpen, contentDescription = "مدارهای آماده و ذخیره شده")
            }
            IconButton(
              onClick = { showSaveDialog = true },
              modifier = Modifier.testTag("sim_save_button"),
            ) {
              Icon(Icons.Filled.Save, contentDescription = "ذخیره مدار")
            }
            IconButton(
              onClick = { showDiagnosticsSheet = true },
              modifier = Modifier.testTag("sim_diagnostics_button"),
            ) {
              Icon(
                imageVector = if (errorCount > 0) Icons.Filled.Warning else Icons.Filled.Build,
                contentDescription = "تحلیلگر و چالش‌های عیب‌یابی",
                tint = if (errorCount > 0) CrimsonFault else AmberVolt,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Mode Segmented Bar (Design / Run / Troubleshoot)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SimulatorMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
              selected = state.mode == mode,
              onClick = { onSetMode(mode) },
              shape = SegmentedButtonDefaults.itemShape(index, SimulatorMode.entries.size),
              modifier = Modifier.testTag("sim_mode_${mode.name}"),
              icon = {
                Icon(
                  imageVector =
                    when (mode) {
                      SimulatorMode.DESIGN -> Icons.Filled.Science
                      SimulatorMode.RUN -> Icons.Filled.PlayArrow
                      SimulatorMode.TROUBLESHOOT -> Icons.Filled.Build
                    },
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
            ) {
              Text(mode.titleFa, style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }

    // Beginner Guide Card (toggleable so both beginners and pros feel comfortable)
    AnimatedVisibility(visible = state.beginnerGuidesEnabled && state.mode == SimulatorMode.DESIGN) {
      Surface(
        color = CyanElectric.copy(alpha = 0.09f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text =
            "راهنمای سریع: ۱) با دکمه «+» قطعه اضافه کنید  ۲) دو ترمینال (دایره) را پشت سر هم لمس کنید تا سیم کشیده شود  ۳) با لمس سیم آن را حذف و سپس «اجرا و تست» را بزنید.",
          style = MaterialTheme.typography.labelSmall,
          color = CyanElectric,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }

    // Active Challenge / Multimeter / Short-Circuit Alert Strip
    if (state.activeChallenge != null) {
      val ch = state.activeChallenge
      Surface(
        color =
          if (state.challengeSolved) EmeraldSafe.copy(alpha = 0.16f)
          else AmberVolt.copy(alpha = 0.14f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (state.challengeSolved) Icons.Filled.CheckCircle else Icons.Filled.Build,
            contentDescription = null,
            tint = if (state.challengeSolved) EmeraldSafe else AmberVolt,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text =
                if (state.challengeSolved) "آفرین! مدار معیوب با موفقیت تعمیر و راه‌اندازی شد!"
                else ch.title,
              style = MaterialTheme.typography.labelLarge,
              color = if (state.challengeSolved) EmeraldSafe else AmberVolt,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = if (state.challengeSolved) "می‌توانید چالش بعدی را از منوی عیب‌یابی انتخاب کنید." else ch.hint,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }
    }

    if (state.simulationResult.shortCircuitDetected) {
      Surface(color = CrimsonFault.copy(alpha = 0.2f), modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Filled.Warning, contentDescription = null, tint = CrimsonFault, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "خطای اتصال کوتاه! فیوز حفاظتی پرید — سیم خطا را حذف کرده و فیوز را ریست کنید.",
            style = MaterialTheme.typography.labelMedium,
            color = CrimsonFault,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    // Multimeter, Beginner Guide, Undo, Zoom & Wire Color Quick Strip
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 10.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FilterChip(
        selected = state.probeModeEnabled,
        onClick = onToggleProbe,
        label = {
          Text(
            text = if (state.probeModeEnabled) "فازمتر: روشن" else "فازمتر / مولتی‌متر",
            style = MaterialTheme.typography.labelMedium,
          )
        },
        leadingIcon = {
          Icon(
            Icons.Filled.ElectricBolt,
            contentDescription = null,
            tint = if (state.probeModeEnabled) AmberVolt else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        },
        modifier = Modifier.testTag("sim_probe_toggle"),
      )

      FilterChip(
        selected = state.beginnerGuidesEnabled,
        onClick = { vm.toggleBeginnerGuides() },
        label = { Text("راهنمای مبتدی", style = MaterialTheme.typography.labelSmall) },
        leadingIcon = {
          Icon(Icons.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(15.dp))
        },
        modifier = Modifier.testTag("sim_beginner_toggle"),
      )

      if (state.mode == SimulatorMode.DESIGN && !state.probeModeEnabled) {
        if (state.design.wires.isNotEmpty()) {
          FilterChip(
            selected = false,
            onClick = { vm.undoLastWire() },
            label = { Text("واگرد سیم", style = MaterialTheme.typography.labelSmall) },
            leadingIcon = {
              Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(15.dp))
            },
            modifier = Modifier.testTag("sim_undo_wire"),
          )
          FilterChip(
            selected = false,
            onClick = { vm.clearAllWires() },
            label = { Text("حذف سیم‌ها", style = MaterialTheme.typography.labelSmall) },
            leadingIcon = {
              Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(15.dp))
            },
          )
        }
        val wireChoices =
          listOf(
            null to "رنگ خودکار",
            WireColorType.PHASE_L1 to "فاز قرمز",
            WireColorType.PHASE_L2 to "فاز ۲ نارنجی",
            WireColorType.PHASE_L3 to "فاز ۳ بنفش",
            WireColorType.NEUTRAL to "نول آبی",
            WireColorType.EARTH to "ارت سبز",
            WireColorType.RETURN to "فرمان زرد",
          )
        wireChoices.forEach { (wType, label) ->
          FilterChip(
            selected = state.selectedWireColor == wType,
            onClick = { onSelectWireColor(wType) },
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }

      state.probedReading?.let { reading ->
        Surface(
          color = NavyDeep,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.border(1.dp, CyanElectric, RoundedCornerShape(10.dp)),
        ) {
          Text(
            text = "${reading.voltageLabel} • ${reading.detailFa}",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
            color = CyanElectric,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }

    // Main Interactive Blueprint Canvas
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val hScroll = rememberScrollState()
      val vScroll = rememberScrollState()

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(Color(0xFF07101C))
              .horizontalScroll(hScroll)
              .verticalScroll(vScroll)
        ) {
          InteractiveCircuitCanvas(
            design = state.design,
            simResult = state.simulationResult,
            mode = state.mode,
            zoom = state.canvasZoom,
            showPinLabels = state.beginnerGuidesEnabled || state.mode != SimulatorMode.RUN,
            selectedComponentId = state.selectedComponentId,
            pendingWireStart = state.pendingWireStart,
            probedTerminalKey = state.probedTerminalKey,
            timerSeconds = state.timerSeconds,
            onMoveComponent = onMoveComponent,
            onSelectComponent = onSelectComponent,
            onToggleComponentInteractive = onToggleComponentInteractive,
            onTapTerminal = onTapTerminal,
            onTapWire = onTapWire,
          )
        }
      }

      // Zoom Controls (Top-Start in RTL = Top-Right visually)
      Surface(
        color = NavySurface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(10.dp)
            .border(1.dp, Color(0xFF284266), RoundedCornerShape(14.dp)),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = { vm.setCanvasZoom(state.canvasZoom - 0.15f) }) {
            Icon(Icons.Filled.ZoomOut, contentDescription = "کوچک‌نمایی", tint = Color.White)
          }
          Text(
            text = "${PersianUtils.toPersianDigits((state.canvasZoom * 100).roundToInt())}٪",
            style = MaterialTheme.typography.labelSmall,
            color = CyanElectric,
          )
          IconButton(onClick = { vm.setCanvasZoom(state.canvasZoom + 0.15f) }) {
            Icon(Icons.Filled.ZoomIn, contentDescription = "بزرگ‌نمایی", tint = Color.White)
          }
        }
      }

      // Floating Add Component Button (Design / Troubleshoot modes)
      if (state.mode != SimulatorMode.RUN) {
        FloatingActionButton(
          onClick = { showPalette = true },
          containerColor = AmberVolt,
          contentColor = Color(0xFF1F1600),
          modifier =
            Modifier.align(Alignment.BottomStart)
              .padding(16.dp)
              .testTag("sim_add_component_fab"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = "افزودن قطعه")
        }
      }

      // Selected Component Quick Action Bar
      val selectedComp = state.design.components.find { it.id == state.selectedComponentId }
      if (selectedComp != null && state.mode != SimulatorMode.RUN) {
        Surface(
          color = NavySurface.copy(alpha = 0.96f),
          shape = RoundedCornerShape(16.dp),
          tonalElevation = 4.dp,
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .padding(16.dp)
              .border(1.dp, CyanElectric.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = selectedComp.label,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = { renamingComponent = selectedComp }) {
              Icon(Icons.Filled.Edit, contentDescription = "تغییر نام قطعه", tint = CyanElectric)
            }
            if (selectedComp.type == ComponentType.TIMER_ON_DELAY) {
              Button(
                onClick = {
                  val next = if (selectedComp.delaySeconds >= 10) 2 else selectedComp.delaySeconds + 1
                  onAdjustTimerDelay(selectedComp.id, next)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyElevated),
              ) {
                Text("${PersianUtils.toPersianDigits(selectedComp.delaySeconds)} ثانیه")
              }
            }
            if (selectedComp.isTripped) {
              IconButton(onClick = { onToggleComponentInteractive(selectedComp.id) }) {
                Icon(Icons.Filled.RestartAlt, contentDescription = "ریست فیوز", tint = AmberVolt)
              }
            }
            if (selectedComp.isFaultyBurned) {
              IconButton(onClick = { vm.repairBurnedComponent(selectedComp.id) }) {
                Icon(Icons.Filled.Healing, contentDescription = "تعمیر قطعه سوخته", tint = EmeraldSafe)
              }
            }
            if (selectedComp.type != ComponentType.SOURCE_1P &&
              selectedComp.type != ComponentType.SOURCE_3P
            ) {
              IconButton(
                onClick = { onDeleteComponent(selectedComp.id) },
                modifier = Modifier.testTag("sim_delete_selected"),
              ) {
                Icon(Icons.Filled.Delete, contentDescription = "حذف قطعه", tint = CrimsonFault)
              }
            }
          }
        }
      }

      // Status toast pill at top of canvas
      state.statusMessage?.let { msg ->
        Surface(
          color = NavyElevated.copy(alpha = 0.94f),
          shape = RoundedCornerShape(50),
          modifier =
            Modifier.align(Alignment.TopStart)
              .padding(top = 12.dp, start = 12.dp, end = 135.dp)
              .border(1.dp, AmberVolt.copy(alpha = 0.5f), RoundedCornerShape(50)),
        ) {
          Text(
            text = msg,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }
  }

  if (showPalette) {
    ComponentPaletteSheet(
      onDismiss = { showPalette = false },
      onSelectComponent = onAddComponent,
    )
  }
  if (showPresetsSheet) {
    PresetsAndSavedSheet(
      savedCircuits = savedCircuits,
      onDismiss = { showPresetsSheet = false },
      onSelectPreset = { onLoadPreset(it.id) },
      onSelectSaved = onLoadSaved,
      onDeleteSaved = onDeleteSaved,
      onNewBlankSinglePhase = onNewBlank,
      onNewBlankThreePhase = { vm.newBlankCircuit(threePhase = true) },
    )
  }
  if (showDiagnosticsSheet) {
    ChallengesAndDiagnosticsSheet(
      diagnostics = state.simulationResult.diagnostics,
      onDismiss = { showDiagnosticsSheet = false },
      onStartChallenge = onStartChallenge,
      onInjectRandomFault = { vm.injectRandomPracticeFault() },
    )
  }
  if (showSaveDialog) {
    SaveCircuitDialog(
      initialName = state.design.name,
      onDismiss = { showSaveDialog = false },
      onConfirmSave = onSaveCircuit,
    )
  }
  renamingComponent?.let { comp ->
    RenameComponentDialog(
      initialLabel = comp.label,
      onDismiss = { renamingComponent = null },
      onConfirmRename = { newName -> vm.renameComponent(comp.id, newName) },
    )
  }
}

@Composable
private fun InteractiveCircuitCanvas(
  design: CircuitDesign,
  simResult: SimulationResult,
  mode: SimulatorMode,
  zoom: Float,
  showPinLabels: Boolean,
  selectedComponentId: String?,
  pendingWireStart: Pair<String, String>?,
  probedTerminalKey: String?,
  timerSeconds: Map<String, Int>,
  onMoveComponent: (String, Float, Float) -> Unit,
  onSelectComponent: (String?) -> Unit,
  onToggleComponentInteractive: (String) -> Unit,
  onTapTerminal: (String, String) -> Unit,
  onTapWire: (String) -> Unit,
) {
  val density = LocalDensity.current
  val infinite = rememberInfiniteTransition(label = "sim_current_flow")
  val dashOffset by
    infinite.animateFloat(
      initialValue = 28f,
      targetValue = 0f,
      animationSpec = infiniteRepeatable(tween(750, easing = LinearEasing), RepeatMode.Restart),
      label = "wire_dash",
    )

  val workspaceW = (780f * zoom).dp
  val workspaceH = (880f * zoom).dp

  fun terminalCenterPx(comp: CircuitComponent, terminalId: String): Offset {
    val term = comp.type.terminals().find { it.id == terminalId }
    val rx = term?.relX ?: 0.5f
    val ry = term?.relY ?: 0.5f
    return with(density) {
      Offset(
        x = ((comp.x + comp.type.widthDp * rx) * zoom).dp.toPx(),
        y = ((comp.y + comp.type.heightDp * ry) * zoom).dp.toPx(),
      )
    }
  }

  Box(modifier = Modifier.size(workspaceW, workspaceH)) {
    // Layer 1: Blueprint Grid + Wires (with tap-to-delete/repair hit detection)
    Canvas(
      modifier =
        Modifier.fillMaxSize().pointerInput(design.components, design.wires, mode, zoom) {
          detectTapGestures { tapPos ->
            val termRadiusPx = (26f * zoom).dp.toPx()
            var bestTerm: Pair<String, String>? = null
            var bestDist = Float.MAX_VALUE
            for (comp in design.components) {
              for (term in comp.type.terminals()) {
                val center = terminalCenterPx(comp, term.id)
                val dist = hypot(tapPos.x - center.x, tapPos.y - center.y)
                if (dist <= termRadiusPx && dist < bestDist) {
                  bestDist = dist
                  bestTerm = comp.id to term.id
                }
              }
            }
            if (bestTerm != null) {
              onTapTerminal(bestTerm.first, bestTerm.second)
              return@detectTapGestures
            }

            val wireHitPx = (18f * zoom).dp.toPx()
            var hitWireId: String? = null
            var bestWireDist = Float.MAX_VALUE
            for (wire in design.wires) {
              val fromC = design.components.find { it.id == wire.fromComponentId } ?: continue
              val toC = design.components.find { it.id == wire.toComponentId } ?: continue
              val p1 = terminalCenterPx(fromC, wire.fromTerminalId)
              val p2 = terminalCenterPx(toC, wire.toTerminalId)
              val midY = (p1.y + p2.y) / 2f
              val d =
                minOf(
                  distToSegment(tapPos, p1, Offset(p1.x, midY)),
                  distToSegment(tapPos, Offset(p1.x, midY), Offset(p2.x, midY)),
                  distToSegment(tapPos, Offset(p2.x, midY), p2),
                )
              if (d <= wireHitPx && d < bestWireDist) {
                bestWireDist = d
                hitWireId = wire.id
              }
            }
            if (hitWireId != null) {
              onTapWire(hitWireId)
            } else {
              onSelectComponent(null)
            }
          }
        }
    ) {
      val step = (28f * zoom).dp.toPx()
      var gx = 0f
      while (gx < size.width) {
        drawLine(Color(0x1600E5FF), Offset(gx, 0f), Offset(gx, size.height), 1f)
        gx += step
      }
      var gy = 0f
      while (gy < size.height) {
        drawLine(Color(0x1600E5FF), Offset(0f, gy), Offset(size.width, gy), 1f)
        gy += step
      }

      design.wires.forEach { wire ->
        val fromComp = design.components.find { it.id == wire.fromComponentId } ?: return@forEach
        val toComp = design.components.find { it.id == wire.toComponentId } ?: return@forEach
        val p1 = terminalCenterPx(fromComp, wire.fromTerminalId)
        val p2 = terminalCenterPx(toComp, wire.toTerminalId)
        val midY = (p1.y + p2.y) / 2f

        val path =
          Path().apply {
            moveTo(p1.x, p1.y)
            lineTo(p1.x, midY)
            lineTo(p2.x, midY)
            lineTo(p2.x, p2.y)
          }

        val liveSignal = simResult.wireSignals[wire.id] ?: ElectricalSignal.NONE
        val baseColor =
          when (wire.colorType) {
            WireColorType.PHASE_L1 -> WirePalette.PhaseL1
            WireColorType.PHASE_L2 -> WirePalette.PhaseL2
            WireColorType.PHASE_L3 -> WirePalette.PhaseL3
            WireColorType.NEUTRAL -> WirePalette.NeutralN
            WireColorType.EARTH -> WirePalette.EarthPE
            WireColorType.RETURN -> WirePalette.SwitchedPhase
          }

        val isEnergized = liveSignal != ElectricalSignal.NONE && !wire.isBrokenFault
        val drawColor =
          when {
            wire.isBrokenFault && mode == SimulatorMode.TROUBLESHOOT -> Color(0xFF757575)
            liveSignal == ElectricalSignal.SHORT_CIRCUIT -> CrimsonFault
            isEnergized -> baseColor
            else -> baseColor.copy(alpha = 0.45f)
          }

        if (isEnergized) {
          drawPath(
            path = path,
            color = drawColor.copy(alpha = 0.25f),
            style = Stroke(width = (7f * zoom).dp.toPx(), cap = StrokeCap.Round),
          )
        }

        drawPath(
          path = path,
          color = drawColor,
          style =
            Stroke(
              width = (2.8f * zoom).dp.toPx(),
              cap = StrokeCap.Round,
              pathEffect =
                when {
                  wire.isBrokenFault ->
                    PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
                  isEnergized && mode != SimulatorMode.DESIGN ->
                    PathEffect.dashPathEffect(floatArrayOf(18f, 10f), dashOffset)
                  else -> null
                },
            ),
        )
      }
    }

    // Layer 2: Draggable & Interactive Component Cards with Pin Labels
    design.components.forEach { comp ->
      val isSelected = selectedComponentId == comp.id
      val isCoilEnergized = simResult.energizedCoils.contains(comp.id)
      val isLampLit = simResult.litLamps.contains(comp.id)
      val isBuzzerOn = simResult.activeBuzzers.contains(comp.id)
      val isSocketOn = simResult.poweredSockets.contains(comp.id)
      val motorRot = simResult.motorStates[comp.id] ?: MotorRotation.STOPPED
      val isActiveLoad =
        isCoilEnergized ||
          isLampLit ||
          isBuzzerOn ||
          isSocketOn ||
          motorRot == MotorRotation.FORWARD ||
          motorRot == MotorRotation.REVERSE

      val borderColor =
        when {
          comp.isTripped || comp.isFaultyBurned || motorRot == MotorRotation.PHASE_LOSS -> CrimsonFault
          isActiveLoad -> AmberVolt
          isSelected -> CyanElectric
          else -> Color(0xFF314D72)
        }

      Box(
        modifier =
          Modifier.absoluteOffset {
              IntOffset(
                with(density) { (comp.x * zoom).dp.toPx().roundToInt() },
                with(density) { (comp.y * zoom).dp.toPx().roundToInt() },
              )
            }
            .size((comp.type.widthDp * zoom).dp, (comp.type.heightDp * zoom).dp)
            .pointerInput(comp.id, mode, zoom) {
              if (mode != SimulatorMode.RUN) {
                detectDragGestures { change, dragAmount ->
                  change.consume()
                  val dxDp = with(density) { dragAmount.x.toDp().value / zoom }
                  val dyDp = with(density) { dragAmount.y.toDp().value / zoom }
                  onMoveComponent(comp.id, dxDp, dyDp)
                }
              }
            }
            .pointerInput(comp.id, mode, zoom) {
              detectTapGestures { tapOffset ->
                val localTerminals = comp.type.terminals()
                val hitRadiusPx = with(density) { (24f * zoom).dp.toPx() }
                val nearest =
                  localTerminals.minByOrNull { t ->
                    val tx = size.width * t.relX
                    val ty = size.height * t.relY
                    hypot(tapOffset.x - tx, tapOffset.y - ty)
                  }
                if (nearest != null) {
                  val tx = size.width * nearest.relX
                  val ty = size.height * nearest.relY
                  if (hypot(tapOffset.x - tx, tapOffset.y - ty) <= hitRadiusPx) {
                    onTapTerminal(comp.id, nearest.id)
                    return@detectTapGestures
                  }
                }
                if (mode == SimulatorMode.DESIGN) {
                  onSelectComponent(comp.id)
                } else {
                  onToggleComponentInteractive(comp.id)
                }
              }
            }
      ) {
        Surface(
          color = NavySurface.copy(alpha = 0.94f),
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.fillMaxSize()
              .padding((6f * zoom).dp)
              .border(1.8.dp, borderColor, RoundedCornerShape(14.dp)),
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            ElectricalComponentSymbol(
              type = comp.type,
              size = (26f * zoom).dp,
              tint = if (isActiveLoad) AmberVolt else CyanElectric,
              isEnergized = isActiveLoad,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = comp.label,
              fontSize = (10f * zoom).sp,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val statusText =
              when {
                comp.isFaultyBurned -> "سوخته / خراب"
                comp.isTripped -> "تریپ (قطع)"
                comp.type == ComponentType.MCB_1P || comp.type == ComponentType.RCD ->
                  if (comp.isClosed) "وصل (ON)" else "قطع (OFF)"
                comp.type == ComponentType.SWITCH_1P ->
                  if (comp.isClosed) "بسته" else "باز"
                comp.type == ComponentType.SWITCH_2WAY ->
                  if (comp.isClosed) "حالت ۱" else "حالت ۲"
                comp.type == ComponentType.CROSS_SWITCH ->
                  if (comp.isClosed) "مستقیم" else "ضربدری"
                comp.type == ComponentType.PUSH_NO || comp.type == ComponentType.PUSH_NC ->
                  if (comp.isClosed) "وصل" else "باز"
                comp.type == ComponentType.CONTACTOR ->
                  if (isCoilEnergized) "جذب (ON)" else "خاموش"
                comp.type == ComponentType.PHASE_RELAY ->
                  if (isCoilEnergized) "سالم (۱۵-۱۸)" else "خطای فاز!"
                comp.type == ComponentType.TIMER_ON_DELAY -> {
                  val sec = timerSeconds[comp.id] ?: 0
                  if (isCoilEnergized) "${PersianUtils.toPersianDigits(sec)}/${PersianUtils.toPersianDigits(comp.delaySeconds)}s"
                  else "${PersianUtils.toPersianDigits(comp.delaySeconds)} ثانیه"
                }
                comp.type == ComponentType.MOTOR_3P ->
                  when (motorRot) {
                    MotorRotation.FORWARD -> "راست‌گرد ↻"
                    MotorRotation.REVERSE -> "چپ‌گرد ↺"
                    MotorRotation.PHASE_LOSS -> "خطا: دوفاز!"
                    MotorRotation.STOPPED -> "توقف"
                  }
                comp.type == ComponentType.MOTOR_1P ->
                  if (motorRot == MotorRotation.FORWARD) "در حال کار" else "توقف"
                comp.type == ComponentType.LAMP -> if (isLampLit) "روشن" else "خاموش"
                comp.type == ComponentType.SOCKET -> if (isSocketOn) "برق‌دار" else "بی‌برق"
                else -> comp.type.shortCode
              }
            Text(
              text = statusText,
              fontSize = (8.5f * zoom).sp,
              color =
                when {
                  comp.isTripped || comp.isFaultyBurned || motorRot == MotorRotation.PHASE_LOSS -> CrimsonFault
                  isActiveLoad -> EmeraldSafe
                  else -> Color(0xFF9DB2CE)
                },
              maxLines = 1,
            )
          }
        }

        // Terminal Pins + Pin Labels
        comp.type.terminals().forEach { term ->
          val key = CircuitSimulationEngine.nodeKey(comp.id, term.id)
          val isPending = pendingWireStart?.first == comp.id && pendingWireStart.second == term.id
          val isProbed = probedTerminalKey == key
          val reading = simResult.terminalReadings[key]
          val pinColor =
            when {
              isPending -> Color.White
              isProbed -> CyanElectric
              reading?.signal == ElectricalSignal.SHORT_CIRCUIT -> CrimsonFault
              reading?.signal == ElectricalSignal.PHASE_L1 -> WirePalette.PhaseL1
              reading?.signal == ElectricalSignal.PHASE_L2 -> WirePalette.PhaseL2
              reading?.signal == ElectricalSignal.PHASE_L3 -> WirePalette.PhaseL3
              reading?.signal == ElectricalSignal.NEUTRAL -> WirePalette.NeutralN
              reading?.signal == ElectricalSignal.EARTH -> WirePalette.EarthPE
              else -> Color(0xFF8AA4C8)
            }

          Box(
            modifier =
              Modifier.absoluteOffset {
                  IntOffset(
                    with(density) { ((comp.type.widthDp * term.relX - 9f) * zoom).dp.toPx().roundToInt() },
                    with(density) { ((comp.type.heightDp * term.relY - 9f) * zoom).dp.toPx().roundToInt() },
                  )
                }
                .size((18f * zoom).dp)
                .clip(CircleShape)
                .background(NavyDeep)
                .border(if (isPending) 2.5.dp else 1.8.dp, pinColor, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Box(modifier = Modifier.size((7f * zoom).dp).clip(CircleShape).background(pinColor))
          }

          if (showPinLabels) {
            val labelOffsetY = if (term.relY < 0.2f) -11f else if (term.relY > 0.8f) 9f else -10f
            val labelOffsetX = if (term.relX < 0.1f) -10f else if (term.relX > 0.88f) 6f else -9f
            Text(
              text = term.label,
              fontSize = (7.5f * zoom).sp,
              fontFamily = JetBrainsMonoFamily,
              color = if (isPending) Color.White else Color(0xFFBBD0EB),
              modifier =
                Modifier.absoluteOffset {
                    IntOffset(
                      with(density) { ((comp.type.widthDp * term.relX + labelOffsetX) * zoom).dp.toPx().roundToInt() },
                      with(density) { ((comp.type.heightDp * term.relY + labelOffsetY) * zoom).dp.toPx().roundToInt() },
                    )
                  }
                  .background(Color(0xB307101C), RoundedCornerShape(4.dp))
                  .padding(horizontal = 2.dp),
            )
          }
        }
      }
    }
  }
}

private fun distToSegment(p: Offset, v: Offset, w: Offset): Float {
  val l2 = (v.x - w.x) * (v.x - w.x) + (v.y - w.y) * (v.y - w.y)
  if (l2 == 0f) return hypot(p.x - v.x, p.y - v.y)
  val t = (((p.x - v.x) * (w.x - v.x) + (p.y - v.y) * (w.y - v.y)) / l2).coerceIn(0f, 1f)
  val projX = v.x + t * (w.x - v.x)
  val projY = v.y + t * (w.y - v.y)
  return hypot(p.x - projX, p.y - projY)
}
