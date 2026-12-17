package com.example

import com.example.domain.simulator.CircuitDesign
import com.example.domain.simulator.CircuitPresets
import com.example.domain.simulator.CircuitSimulationEngine
import com.example.domain.simulator.CircuitWire
import com.example.domain.simulator.MotorRotation
import com.example.domain.simulator.WireColorType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CircuitSimulationEngineTest {

  @Test
  fun singlePoleLightingPreset_lightsLampWhenClosedAndTurnsOffWhenOpened() {
    val preset = CircuitPresets.getById("preset_single_pole")!!
    val resultOn = CircuitSimulationEngine.simulate(preset)
    assertTrue(resultOn.litLamps.contains("lamp1"))
    assertFalse(resultOn.shortCircuitDetected)

    val opened =
      preset.copy(
        components =
          preset.components.map { if (it.id == "sw1") it.copy(isClosed = false) else it }
      )
    val resultOff = CircuitSimulationEngine.simulate(opened)
    assertFalse(resultOff.litLamps.contains("lamp1"))
  }

  @Test
  fun twoWaySwitchPreset_togglesFromEitherSwitch() {
    val preset = CircuitPresets.getById("preset_two_way")!!
    // Both true -> lit
    assertTrue(CircuitSimulationEngine.simulate(preset).litLamps.contains("lamp1"))

    // Toggle switch A -> off
    val swAOff =
      preset.copy(
        components =
          preset.components.map { if (it.id == "sw_a") it.copy(isClosed = false) else it }
      )
    assertFalse(CircuitSimulationEngine.simulate(swAOff).litLamps.contains("lamp1"))

    // Toggle switch B too -> lit again!
    val bothSwitched =
      swAOff.copy(
        components =
          swAOff.components.map { if (it.id == "sw_b") it.copy(isClosed = false) else it }
      )
    assertTrue(CircuitSimulationEngine.simulate(bothSwitched).litLamps.contains("lamp1"))
  }

  @Test
  fun dolSelfHoldingPreset_latchesContactorAfterReleasingStartButton() {
    val preset = CircuitPresets.getById("preset_dol_motor")!!
    // Initially start button is open -> motor stopped
    val initial = CircuitSimulationEngine.simulate(preset)
    assertEquals(MotorRotation.STOPPED, initial.motorStates["m1"])

    // Press start button -> contactor energizes & motor runs
    val startPressed =
      preset.copy(
        components =
          preset.components.map { if (it.id == "start1") it.copy(isClosed = true) else it }
      )
    val whilePressed = CircuitSimulationEngine.simulate(startPressed)
    assertTrue(whilePressed.energizedCoils.contains("km1"))
    assertEquals(MotorRotation.FORWARD, whilePressed.motorStates["m1"])

    // Release start button while passing previous energized coil -> self-holding keeps motor running!
    val afterRelease =
      CircuitSimulationEngine.simulate(
        design = preset,
        previousEnergizedCoils = whilePressed.energizedCoils,
      )
    assertTrue(afterRelease.energizedCoils.contains("km1"))
    assertEquals(MotorRotation.FORWARD, afterRelease.motorStates["m1"])

    // Press stop (NC opens) -> contactor drops out!
    val stopPressed =
      preset.copy(
        components =
          preset.components.map { if (it.id == "stop1") it.copy(isClosed = false) else it }
      )
    val afterStop =
      CircuitSimulationEngine.simulate(
        design = stopPressed,
        previousEnergizedCoils = afterRelease.energizedCoils,
      )
    assertFalse(afterStop.energizedCoils.contains("km1"))
    assertEquals(MotorRotation.STOPPED, afterStop.motorStates["m1"])
  }

  @Test
  fun forwardReversePreset_switchesDirectionAndEnforcesInterlock() {
    val preset = CircuitPresets.getById("preset_forward_reverse")!!
    val fwdOn =
      preset.copy(
        components =
          preset.components.map { if (it.id == "sw_fwd") it.copy(isClosed = true) else it }
      )
    val fwdRes = CircuitSimulationEngine.simulate(fwdOn)
    assertEquals(MotorRotation.FORWARD, fwdRes.motorStates["m3"])

    // Turning reverse ON while forward is running should stay interlocked (K2 blocked!)
    val bothSwitches =
      fwdOn.copy(
        components =
          fwdOn.components.map { if (it.id == "sw_rev") it.copy(isClosed = true) else it }
      )
    val interlockedRes =
      CircuitSimulationEngine.simulate(
        design = bothSwitches,
        previousEnergizedCoils = fwdRes.energizedCoils,
      )
    assertTrue(interlockedRes.energizedCoils.contains("km1"))
    assertFalse(interlockedRes.energizedCoils.contains("km2"))
    assertEquals(MotorRotation.FORWARD, interlockedRes.motorStates["m3"])

    // Turn forward OFF, reverse ON -> Motor runs REVERSE
    val revOnly =
      preset.copy(
        components =
          preset.components.map { if (it.id == "sw_rev") it.copy(isClosed = true) else it }
      )
    val revRes = CircuitSimulationEngine.simulate(revOnly)
    assertEquals(MotorRotation.REVERSE, revRes.motorStates["m3"])
  }

  @Test
  fun shortCircuitDetection_tripsBreaker() {
    val preset = CircuitPresets.getById("preset_single_pole")!!
    val shorted =
      preset.copy(
        wires = preset.wires + CircuitWire("bad", "sw1", "OUT", "src1", "N", WireColorType.RETURN)
      )
    val res = CircuitSimulationEngine.simulate(shorted)
    assertTrue(res.shortCircuitDetected)
    assertTrue(res.trippedComponentIds.contains("mcb1"))
    assertFalse(res.litLamps.contains("lamp1"))
  }

  @Test
  fun jsonSerialization_roundTripsCleanly() {
    val preset = CircuitPresets.getById("preset_three_phase")!!
    val json = preset.toJson()
    val restored = CircuitDesign.fromJson(json)
    assertNotNull(restored)
    assertEquals(preset.components.size, restored!!.components.size)
    assertEquals(preset.wires.size, restored.wires.size)
  }

  @Test
  fun crossSwitchPreset_togglesLampFromAllThreeSwitches() {
    val preset = CircuitPresets.getById("preset_cross_switch")!!
    assertTrue(CircuitSimulationEngine.simulate(preset).litLamps.contains("lamp1"))

    // Toggle cross switch -> lamp turns off
    val crossToggled =
      preset.copy(
        components =
          preset.components.map { if (it.id == "sw_x") it.copy(isClosed = false) else it }
      )
    assertFalse(CircuitSimulationEngine.simulate(crossToggled).litLamps.contains("lamp1"))

    // Toggle switch B -> lamp turns back on
    val swBToggled =
      crossToggled.copy(
        components =
          crossToggled.components.map { if (it.id == "sw_b") it.copy(isClosed = false) else it }
      )
    assertTrue(CircuitSimulationEngine.simulate(swBToggled).litLamps.contains("lamp1"))
  }

  @Test
  fun phaseControlPreset_blocksMotorOnReversedPhaseSequence() {
    val valid = CircuitPresets.getById("preset_phase_control")!!
    val validRes = CircuitSimulationEngine.simulate(valid)
    assertTrue(validRes.energizedCoils.contains("pr1"))
    assertEquals(MotorRotation.FORWARD, validRes.motorStates["m3"])

    val faultChallenge =
      CircuitPresets.troubleshootingChallenges.first { it.id == "fault_phase_sequence" }
    val faultRes = CircuitSimulationEngine.simulate(faultChallenge.brokenDesign)
    assertFalse(faultRes.energizedCoils.contains("pr1"))
    assertEquals(MotorRotation.STOPPED, faultRes.motorStates["m3"])
  }
}
