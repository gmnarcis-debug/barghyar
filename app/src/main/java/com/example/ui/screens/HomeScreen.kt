package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.tutorial.SkillLevel
import com.example.domain.tutorial.TutorialRepository
import com.example.domain.tutorial.WiringCategory
import com.example.ui.components.AppCard
import com.example.ui.components.IconBadge
import com.example.ui.components.InfoPill
import com.example.ui.components.ProgressRing
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.BrandGradientEnd
import com.example.ui.theme.BrandGradientStart
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.LocalDarkTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.VoltGradientEnd
import com.example.ui.theme.VoltGradientStart
import com.example.util.PersianUtils

@Composable
fun HomeScreen(
  themeMode: ThemeMode,
  preferredLevel: String,
  completedLessonIds: Set<String>,
  onToggleTheme: () -> Unit,
  onSelectLevel: (String) -> Unit,
  onOpenTutorialsCategory: (WiringCategory) -> Unit,
  onOpenLesson: (String) -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenTroubleshooter: () -> Unit,
  onOpenTools: () -> Unit,
  onOpenAbout: () -> Unit,
) {
  val isDark = LocalDarkTheme.current
  val allLessons = TutorialRepository.allLessons
  val totalLessons = allLessons.size
  val completedCount = allLessons.count { completedLessonIds.contains(it.id) }
  val progressFraction = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f

  val buildingCount = remember { allLessons.count { it.category == WiringCategory.BUILDING } }
  val industrialCount = remember { allLessons.count { it.category == WiringCategory.INDUSTRIAL } }

  val levelFilter: SkillLevel? =
    when (preferredLevel) {
      "BEGINNER" -> SkillLevel.BEGINNER
      "PRO" -> SkillLevel.PRO
      else -> null
    }
  val nextLesson =
    allLessons.firstOrNull { !completedLessonIds.contains(it.id) && (levelFilter == null || it.level == levelFilter) }
      ?: allLessons.firstOrNull { !completedLessonIds.contains(it.id) }

  val heroBrush =
    if (isDark) Brush.linearGradient(listOf(VoltGradientStart, VoltGradientEnd))
    else Brush.linearGradient(listOf(BrandGradientStart, BrandGradientEnd))
  val heroContent = if (isDark) Color(0xFF1F1200) else Color.White

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // ───── هدر ─────
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(44.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentScale = ContentScale.Crop,
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "سلام، خوش آمدید 👋",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
        IconButton(
          onClick = onToggleTheme,
          modifier =
            Modifier.size(44.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceContainer)
              .testTag("toggle_theme_button"),
        ) {
          Icon(
            imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = "تغییر تم روشن و تاریک",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    // ───── کارت پیشرفت و ادامه یادگیری ─────
    item {
      Box(
        modifier =
          Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(heroBrush).padding(18.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(
              progress = progressFraction,
              centerText = "${PersianUtils.toPersianDigits((progressFraction * 100).toInt())}٪",
              size = 78.dp,
              trackColor = heroContent.copy(alpha = 0.22f),
              progressColor = heroContent,
              textColor = heroContent,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "پیشرفت یادگیری شما",
                style = MaterialTheme.typography.titleMedium,
                color = heroContent,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text =
                  "${PersianUtils.toPersianDigits(completedCount)} از ${PersianUtils.toPersianDigits(totalLessons)} درس تکمیل شده",
                style = MaterialTheme.typography.bodyMedium,
                color = heroContent.copy(alpha = 0.85f),
              )
            }
          }
          if (nextLesson != null) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(heroContent.copy(alpha = 0.14f))
                  .clickable { onOpenLesson(nextLesson.id) }
                  .padding(12.dp)
                  .testTag("home_continue_lesson"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (completedCount == 0) "شروع یادگیری" else "ادامه یادگیری",
                  style = MaterialTheme.typography.labelMedium,
                  color = heroContent.copy(alpha = 0.8f),
                )
                Text(
                  text = nextLesson.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = heroContent,
                  maxLines = 1,
                  overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Filled.Schedule, contentDescription = null, tint = heroContent.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${PersianUtils.toPersianDigits(nextLesson.estimatedMinutes)} دقیقه • ${nextLesson.level.titleFa}",
                    style = MaterialTheme.typography.labelSmall,
                    color = heroContent.copy(alpha = 0.8f),
                  )
                }
              }
              Spacer(modifier = Modifier.width(8.dp))
              Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(heroContent),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.Filled.PlayArrow,
                  contentDescription = "شروع درس",
                  tint = if (isDark) VoltGradientStart else BrandGradientStart,
                )
              }
            }
          }
        }
      }
    }

    // ───── سطح مهارت ─────
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "سطح مهارت شما",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("ALL" to "همه سطوح", "BEGINNER" to "مبتدی", "PRO" to "حرفه‌ای").forEach { (key, label) ->
            FilterChip(
              selected = preferredLevel == key,
              onClick = { onSelectLevel(key) },
              label = { Text(label, style = MaterialTheme.typography.labelLarge) },
              shape = RoundedCornerShape(50),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
              modifier = Modifier.testTag("home_level_$key"),
            )
          }
        }
      }
    }

    // ───── شبیه‌ساز ─────
    item {
      ImageFeatureCard(
        imageRes = R.drawable.img_simulator_lab,
        badge = "آزمایشگاه زنده مدار",
        title = "شبیه‌ساز طراحی، اجرا و عیب‌یابی",
        subtitle = "مدار ببندید، برق وصل کنید، ولتاژ را با فازمتر بسنجید و اتصال کوتاه را کشف کنید.",
        accent = AmberVolt,
        icon = Icons.Filled.PlayCircle,
        height = 190,
        testTag = "home_open_simulator",
        onClick = onOpenSimulator,
      )
    }

    // ───── دسته‌بندی‌ها ─────
    item { SectionHeader(title = "آموزش‌های گام‌به‌گام") }

    item {
      ImageFeatureCard(
        imageRes = R.drawable.img_building_wiring,
        badge = "${PersianUtils.toPersianDigits(buildingCount)} درس",
        title = "سیم‌کشی برق ساختمان",
        subtitle = "از مبانی فاز و نول تا کلیدهای چندنقطه، محافظ جان، تایمر پله و آیفون",
        accent = CyanElectric,
        icon = Icons.Filled.Apartment,
        height = 160,
        testTag = "home_open_building",
        onClick = { onOpenTutorialsCategory(WiringCategory.BUILDING) },
      )
    }
    item {
      ImageFeatureCard(
        imageRes = R.drawable.img_industrial_wiring,
        badge = "${PersianUtils.toPersianDigits(industrialCount)} درس",
        title = "سیم‌کشی برق صنعتی و تابلو",
        subtitle = "کنتاکتور، بی‌متال، خودنگهدار، ستاره-مثلث، درایو و عیب‌یابی تابلو",
        accent = AmberVolt,
        icon = Icons.Filled.Factory,
        height = 160,
        testTag = "home_open_industrial",
        onClick = { onOpenTutorialsCategory(WiringCategory.INDUSTRIAL) },
      )
    }

    // ───── دسترسی سریع ─────
    item { SectionHeader(title = "ابزارهای مهندسی") }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        QuickTile(
          modifier = Modifier.weight(1f).testTag("home_open_troubleshooter"),
          title = "چالش عیب‌یابی",
          subtitle = "رفع خطای مدارهای معیوب",
          icon = Icons.Filled.Build,
          accent = Color(0xFFFF7A45),
          onClick = onOpenTroubleshooter,
        )
        QuickTile(
          modifier = Modifier.weight(1f).testTag("home_open_tools"),
          title = "محاسبه‌گر سیم",
          subtitle = "سایز کابل، فیوز و افت ولتاژ",
          icon = Icons.Filled.Calculate,
          accent = CyanElectric,
          onClick = onOpenTools,
        )
      }
    }

    item {
      AppCard(modifier = Modifier.fillMaxWidth().testTag("home_open_about"), onClick = onOpenAbout) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
          IconBadge(icon = Icons.Filled.Info, tint = EmeraldSafe, size = 42.dp)
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(text = "درباره ما و پشتیبانی", style = MaterialTheme.typography.titleSmall)
            Text(
              text = "تیم نرم‌افزاری ردلاین سافت البرز",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ImageFeatureCard(
  imageRes: Int,
  badge: String,
  title: String,
  subtitle: String,
  accent: Color,
  icon: ImageVector,
  height: Int,
  testTag: String,
  onClick: () -> Unit,
) {
  val shape = RoundedCornerShape(24.dp)
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(height.dp)
        .clip(shape)
        .border(1.dp, accent.copy(alpha = 0.35f), shape)
        .clickable(onClick = onClick)
        .testTag(testTag)
  ) {
    Image(
      painter = painterResource(id = imageRes),
      contentDescription = title,
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(listOf(Color(0x3308111E), Color(0xB308111E), Color(0xF008111E)))
          )
    )
    Column(
      modifier = Modifier.fillMaxSize().padding(16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        InfoPill(text = badge, color = accent)
        Box(
          modifier = Modifier.size(36.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
      }
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
          fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD5E1F2),
            maxLines = 2,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "ورود",
            tint = accent,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun QuickTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AppCard(modifier = modifier, onClick = onClick) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      IconBadge(icon = icon, tint = accent, size = 44.dp)
      Column {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
        )
      }
    }
  }
}
