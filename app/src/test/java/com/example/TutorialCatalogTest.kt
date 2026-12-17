package com.example

import com.example.domain.simulator.CircuitPresets
import com.example.domain.tutorial.SchematicDiagramType
import com.example.domain.tutorial.TutorialRepository
import com.example.domain.tutorial.WiringCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorialCatalogTest {
  @Test
  fun catalogHasAtLeast200UniqueRealLessonsAcrossBothCategories() {
    val lessons = TutorialRepository.allLessons
    assertTrue("Expected >= 200 lessons, got ${lessons.size}", lessons.size >= 200)

    val ids = lessons.map { it.id }
    assertEquals("Duplicate lesson IDs detected", ids.size, ids.toSet().size)

    val titles = lessons.map { it.title.trim() }
    assertEquals("Duplicate lesson titles detected", titles.size, titles.toSet().size)

    val buildingCount = lessons.count { it.category == WiringCategory.BUILDING }
    val industrialCount = lessons.count { it.category == WiringCategory.INDUSTRIAL }
    assertTrue("Expected >= 100 building lessons, got $buildingCount", buildingCount >= 100)
    assertTrue("Expected >= 100 industrial lessons, got $industrialCount", industrialCount >= 100)
  }

  @Test
  fun everyLessonHasValidStepsSchematicsAndPresets() {
    val lessons = TutorialRepository.allLessons
    val usedDiagrams = lessons.map { it.diagramType }.toSet()

    // Ensure every SchematicDiagramType is represented in real lessons
    assertEquals(
      "Unused schematic diagram types: ${SchematicDiagramType.entries.toSet() - usedDiagrams}",
      SchematicDiagramType.entries.toSet(),
      usedDiagrams,
    )

    for (lesson in lessons) {
      assertTrue("${lesson.id} has blank title", lesson.title.isNotBlank())
      assertTrue("${lesson.id} has blank summary", lesson.summary.isNotBlank())
      assertTrue("${lesson.id} has blank wire gauge", lesson.recommendedWireGauge.isNotBlank())
      assertTrue("${lesson.id} has blank breaker rating", lesson.breakerRating.isNotBlank())
      assertTrue("${lesson.id} has blank safety warning", lesson.safetyWarning.isNotBlank())
      assertTrue("${lesson.id} needs tools", lesson.toolsNeeded.isNotEmpty())
      assertTrue("${lesson.id} needs >= 2 steps", lesson.steps.size >= 2)

      lesson.simulatorPresetId?.let { presetId ->
        assertNotNull(
          "Lesson ${lesson.id} references unknown simulator preset '$presetId'",
          CircuitPresets.getById(presetId),
        )
      }

      lesson.steps.forEachIndexed { index, step ->
        assertEquals("${lesson.id} stepNumber mismatch", index + 1, step.stepNumber)
        assertTrue("${lesson.id} step ${step.stepNumber} blank title", step.title.isNotBlank())
        assertTrue("${lesson.id} step ${step.stepNumber} blank instruction", step.instruction.isNotBlank())
        assertTrue("${lesson.id} step ${step.stepNumber} blank tip", step.beginnerTip.isNotBlank())
        assertTrue("${lesson.id} step ${step.stepNumber} blank proNote", step.proNote.isNotBlank())
        assertTrue("${lesson.id} step ${step.stepNumber} blank highlightTag", step.activeHighlightTag.isNotBlank())
      }
    }
  }
}
