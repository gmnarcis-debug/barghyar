package com.example.domain.tutorial

object TutorialRepository {
  val allLessons: List<TutorialLesson> by lazy {
    BuildingTutorials.lessons +
      BuildingLightingExtraTutorials.lessons +
      BuildingProtectionExtraTutorials.lessons +
      BuildingSystemsIntercomTutorials.lessons +
      BuildingHvacSolarBackupTutorials.lessons +
      IndustrialTutorials.lessons +
      IndustrialMotorControlExtraTutorials.lessons +
      IndustrialProtectionAutomationTutorials.lessons +
      IndustrialDrivesPowerTroubleshootingTutorials.lessons
  }

  fun getById(id: String): TutorialLesson? = allLessons.find { it.id == id }
}
