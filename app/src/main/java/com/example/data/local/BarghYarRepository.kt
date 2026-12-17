package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "barghyar_prefs")

class BarghYarRepository(
  private val dao: BarghYarDao,
  private val context: Context,
) {
  private val themeKey = stringPreferencesKey("theme_mode")
  private val skillFilterKey = stringPreferencesKey("preferred_skill")

  val savedCircuits: Flow<List<CircuitEntity>> = dao.getAllCircuits()

  val completedLessonIds: Flow<Set<String>> =
    dao.getAllProgress().map { list -> list.filter { it.completed }.map { it.lessonId }.toSet() }

  val themeMode: Flow<ThemeMode> =
    context.settingsDataStore.data.map { prefs ->
      when (prefs[themeKey]) {
        ThemeMode.LIGHT.name -> ThemeMode.LIGHT
        ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
        else -> ThemeMode.DARK
      }
    }

  val preferredLevel: Flow<String> =
    context.settingsDataStore.data.map { prefs -> prefs[skillFilterKey] ?: "ALL" }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.settingsDataStore.edit { it[themeKey] = mode.name }
  }

  suspend fun setPreferredLevel(level: String) {
    context.settingsDataStore.edit { it[skillFilterKey] = level }
  }

  suspend fun saveCircuit(entity: CircuitEntity): Long = dao.upsertCircuit(entity)

  suspend fun deleteCircuit(id: Long) = dao.deleteCircuit(id)

  suspend fun toggleLessonCompleted(lessonId: String, completed: Boolean) {
    if (completed) {
      dao.setLessonProgress(LessonProgressEntity(lessonId = lessonId, completed = true))
    } else {
      dao.removeLessonProgress(lessonId)
    }
  }
}
