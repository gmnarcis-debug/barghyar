package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.tutorial.TutorialRepository
import com.example.ui.components.TutorialSchematicCard
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CrimsonFault
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.util.PersianUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonDetailScreen(
  lessonId: String,
  isCompleted: Boolean,
  onBack: () -> Unit,
  onToggleCompleted: (Boolean) -> Unit,
  onLaunchSimulatorPreset: (String) -> Unit,
) {
  BackHandler { onBack() }

  val lesson = remember(lessonId) { TutorialRepository.getById(lessonId) }
  if (lesson == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("درس مورد نظر یافت نشد.")
    }
    return
  }

  var stepIndex by rememberSaveable(lessonId) { mutableIntStateOf(0) }
  if (stepIndex !in lesson.steps.indices) stepIndex = 0
  val currentStep = lesson.steps[stepIndex]
  val totalSteps = lesson.steps.size

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
          )
        },
        colors =
          androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
          }
        },
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Animated Schematic Diagram
      item {
        TutorialSchematicCard(
          diagramType = lesson.diagramType,
          activeHighlightTag = currentStep.activeHighlightTag,
        )
      }

      // Technical Spec Badges (Wire Gauge + Breaker + Level)
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "مشخصات فنی استاندارد",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "• سطح مقطع سیم پیشنهادی: ${lesson.recommendedWireGauge}",
              style = MaterialTheme.typography.bodySmall,
            )
            Text(
              text = "• حفاظت و فیوز مناسب: ${lesson.breakerRating}",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }

      // Step-by-Step Interactive Guide Card
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
          shape = RoundedCornerShape(24.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text =
                  "گام ${PersianUtils.toPersianDigits(stepIndex + 1)} از ${PersianUtils.toPersianDigits(totalSteps)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = lesson.level.titleFa,
                style = MaterialTheme.typography.labelMedium,
                color = CyanElectric,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
              progress = { (stepIndex + 1).toFloat() / totalSteps },
              modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
              strokeCap = StrokeCap.Round,
            )
            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(targetState = currentStep, label = "lesson_step_content") { step ->
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                  text = step.title,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.ExtraBold,
                )
                Text(
                  text = step.instruction,
                  style = MaterialTheme.typography.bodyLarge,
                )

                // Beginner Tip
                Surface(
                  color = EmeraldSafe.copy(alpha = 0.12f),
                  shape = RoundedCornerShape(14.dp),
                  modifier =
                    Modifier.fillMaxWidth()
                      .border(1.dp, EmeraldSafe.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                ) {
                  Row(modifier = Modifier.padding(12.dp)) {
                    Icon(
                      Icons.Filled.Lightbulb,
                      contentDescription = null,
                      tint = EmeraldSafe,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = "نکته برای مبتدی‌ها",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSafe,
                        fontWeight = FontWeight.Bold,
                      )
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(text = step.beginnerTip, style = MaterialTheme.typography.bodySmall)
                    }
                  }
                }

                // Pro Note
                Surface(
                  color = CyanElectric.copy(alpha = 0.10f),
                  shape = RoundedCornerShape(14.dp),
                  modifier =
                    Modifier.fillMaxWidth()
                      .border(1.dp, CyanElectric.copy(alpha = 0.30f), RoundedCornerShape(14.dp)),
                ) {
                  Row(modifier = Modifier.padding(12.dp)) {
                    Icon(
                      Icons.Filled.Engineering,
                      contentDescription = null,
                      tint = CyanElectric,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = "نکته تخصصی مهندسی",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanElectric,
                        fontWeight = FontWeight.Bold,
                      )
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(text = step.proNote, style = MaterialTheme.typography.bodySmall)
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stepper Controls
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { if (stepIndex > 0) stepIndex-- },
                enabled = stepIndex > 0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("step_prev_button"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("گام قبلی")
              }
              Button(
                onClick = { if (stepIndex < totalSteps - 1) stepIndex++ },
                enabled = stepIndex < totalSteps - 1,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("step_next_button"),
              ) {
                Text("گام بعدی")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }

      // Safety Warning
      item {
        Surface(
          color = CrimsonFault.copy(alpha = 0.12f),
          shape = RoundedCornerShape(16.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, CrimsonFault.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(
              Icons.Filled.Warning,
              contentDescription = "هشدار ایمنی",
              tint = CrimsonFault,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "هشدار ایمنی حیاتی",
                style = MaterialTheme.typography.titleSmall,
                color = CrimsonFault,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = lesson.safetyWarning, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }

      // Tools Needed
      item {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Filled.Build,
              contentDescription = null,
              tint = AmberVolt,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "ابزار مورد نیاز",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            lesson.toolsNeeded.forEach { tool ->
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = tool,
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
      }

      // Actions: Launch in Simulator + Mark Complete
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          lesson.simulatorPresetId?.let { presetId ->
            Button(
              onClick = { onLaunchSimulatorPreset(presetId) },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("launch_preset_simulator"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = AmberVolt,
                  contentColor = Color(0xFF1F1600),
                ),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "اجرا و تمرین همین مدار در شبیه‌ساز",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          FilledTonalButton(
            onClick = { onToggleCompleted(!isCompleted) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("toggle_lesson_completed"),
          ) {
            Icon(
              Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = if (isCompleted) EmeraldSafe else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isCompleted) "این درس تکمیل شده است (لغو)" else "ثبت به عنوان یادگرفته شده",
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}
