package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.simulator.ComponentType
import com.example.ui.components.AppCard
import com.example.ui.components.ElectricalComponentSymbol
import com.example.ui.components.IconBadge
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CrimsonFault
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.WirePalette
import com.example.util.PersianUtils
import kotlin.math.sqrt

@Composable
fun ToolsScreen() {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }

  Column(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp)) {
      Text(
        text = "ابزارهای مهندسی",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "محاسبات سریع مبحث ۱۳، مرجع نمادها و چک‌لیست ایمنی",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.background,
      contentColor = MaterialTheme.colorScheme.primary,
    ) {
      listOf("محاسبه‌گر سیم", "نماد و رنگ", "چک‌لیست ایمنی").forEachIndexed { i, label ->
        Tab(
          selected = selectedTab == i,
          onClick = { selectedTab = i },
          text = { Text(label, style = MaterialTheme.typography.labelLarge) },
        )
      }
    }

    when (selectedTab) {
      0 -> CableCalculatorTab()
      1 -> SymbolsAndWireColorsTab()
      2 -> SafetyChecklistTab()
    }
  }
}

/** اعداد فارسی/عربی و جداکننده‌های اعشار را به عدد استاندارد تبدیل می‌کند. */
private fun parseNumber(raw: String): Double? {
  if (raw.isBlank()) return null
  val sb = StringBuilder()
  for (ch in raw) {
    when (ch) {
      in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
      in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
      in '0'..'9' -> sb.append(ch)
      '.', '٫', ',', '،' -> sb.append('.')
      else -> Unit
    }
  }
  return sb.toString().toDoubleOrNull()
}

private fun isNumberChar(ch: Char): Boolean =
  ch in '0'..'9' || ch in '۰'..'۹' || ch in '٠'..'٩' || ch == '.' || ch == '٫' || ch == ','

@Composable
private fun CableCalculatorTab() {
  var isThreePhase by rememberSaveable { mutableStateOf(false) }
  var isCopper by rememberSaveable { mutableStateOf(true) }
  var powerText by rememberSaveable { mutableStateOf("3500") }
  var lengthText by rememberSaveable { mutableStateOf("25") }

  val powerWatts = parseNumber(powerText)
  val lengthMeters = parseNumber(lengthText)
  val inputValid = powerWatts != null && powerWatts > 0.0 && lengthMeters != null && lengthMeters > 0.0

  val cosPhi = if (isThreePhase) 0.85 else 0.92
  val voltage = if (isThreePhase) 380.0 else 220.0
  val current =
    if (!inputValid) 0.0
    else if (isThreePhase) powerWatts!! / (sqrt(3.0) * voltage * cosPhi)
    else powerWatts!! / (voltage * cosPhi)

  val kappa = if (isCopper) 56.0 else 35.0
  val sizes = listOf(1.5, 2.5, 4.0, 6.0, 10.0, 16.0, 25.0, 35.0, 50.0, 70.0, 95.0)
  val copperAmpacity =
    mapOf(
      1.5 to 15.0, 2.5 to 21.0, 4.0 to 28.0, 6.0 to 36.0, 10.0 to 50.0, 16.0 to 68.0,
      25.0 to 89.0, 35.0 to 110.0, 50.0 to 134.0, 70.0 to 171.0, 95.0 to 207.0,
    )
  val breakers = listOf(6, 10, 16, 20, 25, 32, 40, 50, 63, 80, 100, 125)

  fun dropPercent(size: Double, len: Double): Double {
    val dv =
      if (isThreePhase) (sqrt(3.0) * len * current * cosPhi) / (kappa * size)
      else (2.0 * len * current * cosPhi) / (kappa * size)
    return dv / voltage * 100.0
  }

  // ۱) فیوز: کوچک‌ترین مقدار استاندارد ≥ جریان مصرفی
  val breaker = if (inputValid) breakers.firstOrNull { it >= current } else null
  // ۲) کابل: ظرفیت جریان ≥ فیوز (Ib ≤ In ≤ Iz) و افت ولتاژ ≤ ۳٪ (آلومینیوم از ۱۶ mm² به بالا)
  val cable =
    if (breaker != null && lengthMeters != null) {
      sizes.firstOrNull { s ->
        val iz = (copperAmpacity[s] ?: 0.0) * (if (isCopper) 1.0 else 0.78)
        (isCopper || s >= 16.0) && iz >= breaker && dropPercent(s, lengthMeters) <= 3.0
      }
    } else null
  val drop = if (cable != null && lengthMeters != null) dropPercent(cable, lengthMeters) else 0.0

  LazyColumn(
    modifier = Modifier.fillMaxSize().imePadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("نوع شبکه", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = !isThreePhase, onClick = { isThreePhase = false }, label = { Text("تک‌فاز ۲۲۰V") }, shape = RoundedCornerShape(50), modifier = Modifier.testTag("calc_single_phase"))
          FilterChip(selected = isThreePhase, onClick = { isThreePhase = true }, label = { Text("سه‌فاز ۳۸۰V") }, shape = RoundedCornerShape(50), modifier = Modifier.testTag("calc_three_phase"))
        }
        Text("جنس هادی", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = isCopper, onClick = { isCopper = true }, label = { Text("مس") }, shape = RoundedCornerShape(50))
          FilterChip(selected = !isCopper, onClick = { isCopper = false }, label = { Text("آلومینیوم") }, shape = RoundedCornerShape(50))
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = powerText,
          onValueChange = { v -> powerText = v.filter(::isNumberChar).take(9) },
          label = { Text("توان کل (وات)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = fieldColors(),
          modifier = Modifier.weight(1f).testTag("calc_power_input"),
        )
        OutlinedTextField(
          value = lengthText,
          onValueChange = { v -> lengthText = v.filter(::isNumberChar).take(7) },
          label = { Text("طول مسیر (متر)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = fieldColors(),
          modifier = Modifier.weight(1f).testTag("calc_length_input"),
        )
      }
    }

    item {
      AppCard(modifier = Modifier.fillMaxWidth(), accent = MaterialTheme.colorScheme.primary) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = Icons.Filled.Calculate, tint = MaterialTheme.colorScheme.primary, size = 40.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text("نتیجه محاسبه", style = MaterialTheme.typography.titleMedium)
          }

          if (!inputValid) {
            Text(
              text = "توان و طول مسیر را با عدد بزرگ‌تر از صفر وارد کنید.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            ResultMetricRow("جریان مصرفی", "${PersianUtils.formatDecimal(current, 1)} آمپر", CyanElectric)
            ResultMetricRow(
              "فیوز مینیاتوری پیشنهادی",
              if (breaker != null) "${PersianUtils.toPersianDigits(breaker)} آمپر" else "بیش از ۱۲۵ آمپر",
              if (breaker != null) EmeraldSafe else CrimsonFault,
            )
            ResultMetricRow(
              "سطح مقطع سیم پیشنهادی",
              if (cable != null) "${PersianUtils.formatDecimal(cable, 1)} میلی‌متر مربع" else "نامشخص",
              if (cable != null) AmberVolt else CrimsonFault,
            )
            ResultMetricRow(
              "افت ولتاژ (مجاز ≤ ۳٪)",
              if (cable != null) "${PersianUtils.formatDecimal(drop, 2)}٪" else "—",
              if (cable != null && drop <= 3.0) EmeraldSafe else CrimsonFault,
            )
            if (breaker == null || cable == null) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CrimsonFault.copy(alpha = 0.12f))
                    .padding(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = CrimsonFault, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text =
                    if (breaker == null) "جریان از محدوده این ماشین‌حساب بیشتر است؛ طراحی باید با تابلوی اختصاصی و مهندس انجام شود."
                    else "با این طول و جنس، سیمی در محدوده‌ی استاندارد افت ولتاژ مجاز را برآورده نمی‌کند. مسیر را کوتاه‌تر کنید یا سیم مسی بگیرید.",
                  style = MaterialTheme.typography.bodySmall,
                  color = CrimsonFault,
                )
              }
            }
          }
        }
      }
    }

    item {
      Text(
        text = "فرض‌ها: ضریب توان ${PersianUtils.formatDecimal(cosPhi, 2)}، کابل PVC داخل لوله، شرایط استاندارد. فیوز طوری انتخاب می‌شود که از ظرفیت جریان کابل بیشتر نباشد. این محاسبه راهنماست و جایگزین طراحی مهندسی نیست.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun fieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
  )

@Composable
private fun ResultMetricRow(label: String, value: String, accent: Color) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
      color = accent,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun SymbolsAndWireColorsTab() {
  val wireColors =
    listOf(
      Triple("فاز اول (L1)", "قرمز یا قهوه‌ای — حامل ۲۲۰V", WirePalette.PhaseL1),
      Triple("فاز دوم (L2)", "نارنجی یا مشکی — فاز دوم سه‌فاز", WirePalette.PhaseL2),
      Triple("فاز سوم (L3)", "خاکستری یا بنفش — فاز سوم سه‌فاز", WirePalette.PhaseL3),
      Triple("سیم نول (N)", "آبی آسمانی — مسیر برگشت جریان", WirePalette.NeutralN),
      Triple("سیم ارت (PE)", "سبز-زرد — اتصال زمین حفاظتی", WirePalette.EarthPE),
      Triple("برگشت کلید / فرمان", "زرد یا سفید — سیم بین کلید و مصرف‌کننده", WirePalette.SwitchedPhase),
    )

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item { Text("استاندارد رنگ‌بندی سیم‌ها (IEC)", style = MaterialTheme.typography.titleMedium) }
    items(wireColors) { (title, desc, color) ->
      AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
          Box(modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(color))
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(6.dp))
      Text("نمادهای تجهیزات در شبیه‌ساز", style = MaterialTheme.typography.titleMedium)
    }
    items(ComponentType.entries) { type ->
      AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
          ElectricalComponentSymbol(type = type, size = 34.dp, tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(text = "${type.titleFa} (${type.shortCode})", style = MaterialTheme.typography.titleSmall)
            Text(text = "دسته: ${type.category.titleFa}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
  }
}

@Composable
private fun SafetyChecklistTab() {
  val checklistItems =
    remember {
      listOf(
        "قطع بودن فیوز اصلی و اطمینان با فازمتر پیش از شروع کار",
        "جداسازی کامل مدار روشنایی (۱۰A) از مدار پریزها (۱۶A)",
        "نصب کلید محافظ جان ۳۰mA برای مدارهای پریز، حمام و آشپزخانه",
        "اتصال صحیح سیم ارت (سبز-زرد) به بدنه فلزی موتورها و پین ارت پریزها",
        "سفت بودن کامل پیچ‌های ترمینال‌ها و استفاده از وایرشو برای سیم افشان",
        "بررسی اینترلاک الکتریکی NC در مدارهای چپ‌گرد/راست‌گرد و ستاره-مثلث",
        "تنظیم آمپر بی‌متال دقیقاً مطابق جریان نامی پلاک موتور",
        "تست عایقی (مگر) و عدم وجود اتصال کوتاه بین فازها، نول و بدنه پیش از برق‌دار کردن",
      )
    }
  val checked = remember { mutableStateMapOf<Int, Boolean>() }
  val doneCount = checklistItems.indices.count { checked[it] == true }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      AppCard(modifier = Modifier.fillMaxWidth(), accent = EmeraldSafe) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldSafe)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "بازرسی ایمنی پیش از برق‌دار کردن مدار",
              style = MaterialTheme.typography.titleSmall,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "${PersianUtils.toPersianDigits(doneCount)}/${PersianUtils.toPersianDigits(checklistItems.size)}",
              style = MaterialTheme.typography.labelLarge,
              color = EmeraldSafe,
            )
          }
          LinearProgressIndicator(
            progress = { doneCount.toFloat() / checklistItems.size },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
            color = EmeraldSafe,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
          )
        }
      }
    }
    items(checklistItems.size) { index ->
      val isChecked = checked[index] == true
      AppCard(
        modifier = Modifier.fillMaxWidth(),
        accent = if (isChecked) EmeraldSafe else null,
        onClick = { checked[index] = !isChecked },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(checked = isChecked, onCheckedChange = { checked[index] = it })
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = checklistItems[index], style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }
}
