package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CircuitEntity
import com.example.domain.simulator.CircuitDesign
import com.example.domain.simulator.CircuitDiagnostic
import com.example.domain.simulator.CircuitPresets
import com.example.domain.simulator.ComponentCategory
import com.example.domain.simulator.ComponentType
import com.example.domain.simulator.DiagnosticSeverity
import com.example.domain.simulator.FaultChallenge
import com.example.ui.components.ElectricalComponentSymbol
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CrimsonFault
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentPaletteSheet(
  onDismiss: () -> Unit,
  onSelectComponent: (ComponentType) -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
      Text(
        text = "افزودن قطعه به مدار",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "قطعه مورد نظر را انتخاب کنید، سپس با کشیدن جابجا کرده و ترمینال‌ها را به هم وصل کنید.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(420.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ComponentCategory.entries.forEach { category ->
          item {
            Text(
              text = category.titleFa,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
          }
          val itemsInCat = ComponentType.entries.filter { it.category == category }
          items(itemsInCat.chunked(2)) { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              rowItems.forEach { compType ->
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(14.dp),
                  modifier =
                    Modifier.weight(1f)
                      .clip(RoundedCornerShape(14.dp))
                      .clickable {
                        onSelectComponent(compType)
                        onDismiss()
                      }
                      .testTag("add_comp_${compType.name}"),
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    ElectricalComponentSymbol(
                      type = compType,
                      size = 30.dp,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = compType.titleFa,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = compType.shortCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
              if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetsAndSavedSheet(
  savedCircuits: List<CircuitEntity>,
  onDismiss: () -> Unit,
  onSelectPreset: (CircuitDesign) -> Unit,
  onSelectSaved: (CircuitEntity) -> Unit,
  onDeleteSaved: (Long) -> Unit,
  onNewBlankSinglePhase: () -> Unit,
  onNewBlankThreePhase: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
      Text(
        text = "مدارهای آماده، جدید و ذخیره‌شده",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = {
            onNewBlankSinglePhase()
            onDismiss()
          },
          modifier = Modifier.weight(1f).testTag("sim_new_blank_1p"),
        ) {
          Text("مدار خالی تک‌فاز", style = MaterialTheme.typography.labelMedium)
        }
        OutlinedButton(
          onClick = {
            onNewBlankThreePhase()
            onDismiss()
          },
          modifier = Modifier.weight(1f).testTag("sim_new_blank_3p"),
        ) {
          Text("تابلو خالی سه‌فاز", style = MaterialTheme.typography.labelMedium)
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(400.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (savedCircuits.isNotEmpty()) {
          item {
            Text(
              text = "مدارهای ذخیره شده شما (آفلاین)",
              style = MaterialTheme.typography.labelLarge,
              color = EmeraldSafe,
              fontWeight = FontWeight.Bold,
            )
          }
          items(savedCircuits, key = { "saved_${it.id}" }) { entity ->
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable {
                    onSelectSaved(entity)
                    onDismiss()
                  },
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = entity.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = entity.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(onClick = { onDeleteSaved(entity.id) }) {
                  Icon(
                    Icons.Filled.Delete,
                    contentDescription = "حذف مدار",
                    tint = CrimsonFault,
                  )
                }
              }
            }
          }
        }

        item {
          Text(
            text = "الگوهای استاندارد ساختمان و صنعتی",
            style = MaterialTheme.typography.labelLarge,
            color = AmberVolt,
            fontWeight = FontWeight.Bold,
          )
        }

        items(CircuitPresets.presets, key = { it.id }) { preset ->
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  onSelectPreset(preset)
                  onDismiss()
                }
                .testTag("preset_${preset.id}"),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = preset.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = preset.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengesAndDiagnosticsSheet(
  diagnostics: List<CircuitDiagnostic>,
  onDismiss: () -> Unit,
  onStartChallenge: (FaultChallenge) -> Unit,
  onInjectRandomFault: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
      Text(
        text = "تحلیلگر عیب و چالش‌های تعاملی",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(8.dp))

      FilledTonalButton(
        onClick = {
          onInjectRandomFault()
          onDismiss()
        },
        modifier = Modifier.fillMaxWidth().testTag("sim_inject_random_fault"),
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = AmberVolt.copy(alpha = 0.2f),
            contentColor = AmberVolt,
          ),
      ) {
        Icon(Icons.Filled.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("ایجاد خطای تمرینی تصادفی روی مدار فعلی", fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(10.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(400.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Text(
            text = "گزارش وضعیت مدار فعلی",
            style = MaterialTheme.typography.labelLarge,
            color = CyanElectric,
            fontWeight = FontWeight.Bold,
          )
        }
        if (diagnostics.isEmpty()) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "مدار را به حالت «اجرا و تست» ببرید و کلیدها را بزنید تا تحلیل زنده نمایش داده شود.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        } else {
          items(diagnostics) { diag ->
            val color =
              when (diag.severity) {
                DiagnosticSeverity.ERROR -> CrimsonFault
                DiagnosticSeverity.WARNING -> AmberVolt
                DiagnosticSeverity.OK -> EmeraldSafe
              }
            val icon =
              when (diag.severity) {
                DiagnosticSeverity.ERROR -> Icons.Filled.Error
                DiagnosticSeverity.WARNING -> Icons.Filled.Warning
                DiagnosticSeverity.OK -> Icons.Filled.CheckCircle
              }
            Surface(
              color = color.copy(alpha = 0.12f),
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
            ) {
              Row(modifier = Modifier.padding(12.dp)) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = diag.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = color,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(text = diag.message, style = MaterialTheme.typography.bodySmall)
                }
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "چالش‌های عملی عیب‌یابی (مدار معیوب را تعمیر کنید)",
            style = MaterialTheme.typography.labelLarge,
            color = AmberVolt,
            fontWeight = FontWeight.Bold,
          )
        }

        items(CircuitPresets.troubleshootingChallenges, key = { it.id }) { ch ->
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  onStartChallenge(ch)
                  onDismiss()
                }
                .testTag("challenge_${ch.id}"),
          ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier.size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AmberVolt.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Build, contentDescription = null, tint = AmberVolt)
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${ch.title} (${ch.difficulty})",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = ch.symptom,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}

@Composable
fun SaveCircuitDialog(
  initialName: String,
  onDismiss: () -> Unit,
  onConfirmSave: (String) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("ذخیره مدار در حافظه آفلاین") },
    text = {
      Column {
        Text(
          text = "نامی برای مدار طراحی شده وارد کنید:",
          style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          singleLine = true,
          label = { Text("نام مدار") },
        )
      }
    },
    confirmButton = {
      Button(onClick = {
        onConfirmSave(name)
        onDismiss()
      }) {
        Text("ذخیره")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("انصراف") }
    },
  )
}

@Composable
fun RenameComponentDialog(
  initialLabel: String,
  onDismiss: () -> Unit,
  onConfirmRename: (String) -> Unit,
) {
  var label by remember { mutableStateOf(initialLabel) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("تغییر نام قطعه") },
    text = {
      OutlinedTextField(
        value = label,
        onValueChange = { label = it },
        singleLine = true,
        label = { Text("نام یا کد قطعه (مثلاً K1)") },
      )
    },
    confirmButton = {
      Button(onClick = {
        onConfirmRename(label)
        onDismiss()
      }) {
        Text("تایید")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("انصراف") }
    },
  )
}
