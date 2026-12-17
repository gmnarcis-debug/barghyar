package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.tutorial.SkillLevel
import com.example.domain.tutorial.TutorialLesson
import com.example.domain.tutorial.TutorialRepository
import com.example.domain.tutorial.WiringCategory
import com.example.ui.components.AppCard
import com.example.ui.components.IconBadge
import com.example.ui.components.InfoPill
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.util.PersianUtils

@Composable
fun TutorialsScreen(
  initialCategory: WiringCategory?,
  completedLessonIds: Set<String>,
  onOpenLesson: (String) -> Unit,
  preferredLevel: String = "ALL",
) {
  // 0 = همه، 1 = ساختمان، 2 = صنعتی
  var selectedCategoryTab by
    rememberSaveable(initialCategory) {
      mutableIntStateOf(
        when (initialCategory) {
          WiringCategory.BUILDING -> 1
          WiringCategory.INDUSTRIAL -> 2
          null -> 0
        }
      )
    }
  // سطح مهارت انتخاب‌شده در صفحه خانه، به‌عنوان فیلتر پیش‌فرض اعمال می‌شود
  var selectedLevelName by
    rememberSaveable(preferredLevel) {
      mutableStateOf<String?>(
        when (preferredLevel) {
          "BEGINNER" -> SkillLevel.BEGINNER.name
          "PRO" -> SkillLevel.PRO.name
          else -> null
        }
      )
    }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val selectedLevel = selectedLevelName?.let { n -> SkillLevel.entries.firstOrNull { it.name == n } }

  val query = searchQuery.trim()
  val filteredLessons =
    remember(selectedCategoryTab, selectedLevelName, query) {
      TutorialRepository.allLessons.filter { lesson ->
        val catOk =
          when (selectedCategoryTab) {
            1 -> lesson.category == WiringCategory.BUILDING
            2 -> lesson.category == WiringCategory.INDUSTRIAL
            else -> true
          }
        val levelOk = selectedLevel == null || lesson.level == selectedLevel
        val queryOk =
          query.isEmpty() ||
            lesson.title.contains(query, ignoreCase = true) ||
            lesson.summary.contains(query, ignoreCase = true)
        catOk && levelOk && queryOk
      }
    }

  val totalCount = remember { TutorialRepository.allLessons.size }

  Column(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column {
          Text(
            text = "آموزش‌ها",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "${PersianUtils.toPersianDigits(filteredLessons.size)} درس از ${PersianUtils.toPersianDigits(totalCount)} درس",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("tutorial_search_input"),
        placeholder = {
          Text(
            "جستجو: تبدیل، کنتاکتور، محافظ جان…",
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Filled.Close, contentDescription = "پاک کردن جستجو")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
      )
    }

    // فیلترها: دسته + سطح در یک ردیف قابل اسکرول
    Row(
      modifier =
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf(0 to "همه", 1 to "برق ساختمان", 2 to "برق صنعتی").forEach { (idx, label) ->
        FilterChip(
          selected = selectedCategoryTab == idx,
          onClick = { selectedCategoryTab = idx },
          label = { Text(label, style = MaterialTheme.typography.labelLarge) },
          shape = RoundedCornerShape(50),
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.testTag("tutorial_cat_$idx"),
        )
      }
      Box(modifier = Modifier.width(1.dp).height(22.dp).background(MaterialTheme.colorScheme.outlineVariant))
      FilterChip(
        selected = selectedLevel == null,
        onClick = { selectedLevelName = null },
        label = { Text("همه سطوح", style = MaterialTheme.typography.labelMedium) },
        shape = RoundedCornerShape(50),
      )
      SkillLevel.entries.forEach { level ->
        FilterChip(
          selected = selectedLevel == level,
          onClick = { selectedLevelName = if (selectedLevel == level) null else level.name },
          label = { Text(level.titleFa, style = MaterialTheme.typography.labelMedium) },
          shape = RoundedCornerShape(50),
        )
      }
    }

    if (filteredLessons.isEmpty()) {
      Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          Icons.Filled.SearchOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "آموزشی با این مشخصات یافت نشد",
          style = MaterialTheme.typography.titleMedium,
        )
        Text(
          text = "عبارت جستجو یا فیلترها را تغییر دهید.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filteredLessons, key = { it.id }) { lesson ->
          LessonListCard(
            lesson = lesson,
            isCompleted = completedLessonIds.contains(lesson.id),
            onClick = { onOpenLesson(lesson.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun LessonListCard(
  lesson: TutorialLesson,
  isCompleted: Boolean,
  onClick: () -> Unit,
) {
  val accent = if (lesson.category == WiringCategory.BUILDING) CyanElectric else AmberVolt
  val levelColor =
    when (lesson.level) {
      SkillLevel.BEGINNER -> EmeraldSafe
      SkillLevel.INTERMEDIATE -> CyanElectric
      SkillLevel.PRO -> AmberVolt
    }

  AppCard(
    modifier = Modifier.fillMaxWidth().testTag("lesson_card_${lesson.id}"),
    onClick = onClick,
    accent = if (isCompleted) EmeraldSafe else null,
  ) {
    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
      IconBadge(
        icon = if (lesson.category == WiringCategory.BUILDING) Icons.Filled.Apartment else Icons.Filled.Factory,
        tint = accent,
        size = 46.dp,
        contentDescription = lesson.category.titleFa,
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = lesson.title,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 2,
        )
        Text(
          text = lesson.summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          InfoPill(text = lesson.level.titleFa, color = levelColor)
          InfoPill(
            text = "${PersianUtils.toPersianDigits(lesson.estimatedMinutes)} دقیقه",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = Icons.Filled.Schedule,
          )
          if (isCompleted) {
            InfoPill(text = "تکمیل شد", color = EmeraldSafe, icon = Icons.Filled.CheckCircle)
          }
        }
      }
    }
  }
}
