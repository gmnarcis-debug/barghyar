package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.AppCard
import com.example.ui.components.IconBadge
import com.example.ui.components.InfoPill
import com.example.ui.theme.AmberVolt
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated

@Composable
fun AboutScreen() {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val supportEmail = stringResource(R.string.support_email)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      val shape = RoundedCornerShape(26.dp)
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(NavyDeep, NavyElevated, Color(0xFF16284A))))
            .border(1.dp, AmberVolt.copy(alpha = 0.4f), shape)
            .padding(24.dp)
      ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(92.dp).clip(CircleShape).border(2.5.dp, AmberVolt, CircleShape),
            contentScale = ContentScale.Crop,
          )
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.app_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = AmberVolt,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(12.dp))
          InfoPill(text = "نسخه ${com.example.util.PersianUtils.toPersianDigits(BuildConfig.VERSION_NAME)} • کاملاً آفلاین", color = EmeraldSafe, icon = Icons.Filled.OfflineBolt)
        }
      }
    }

    item {
      AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Text("درباره ما", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
          AboutInfoRow(Icons.Filled.Code, "توسعه‌دهنده", stringResource(R.string.dev_team_name), CyanElectric)
          AboutInfoRow(Icons.Filled.Person, "مدیریت", stringResource(R.string.manager_name), AmberVolt)
          AboutInfoRow(Icons.Filled.Email, "پشتیبانی", supportEmail, EmeraldSafe, isMonospace = true)

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = {
                clipboard.setText(AnnotatedString(supportEmail))
                Toast.makeText(context, "ایمیل پشتیبانی کپی شد", Toast.LENGTH_SHORT).show()
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("about_copy_email"),
            ) {
              Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("کپی ایمیل")
            }
            Button(
              onClick = {
                val intent =
                  Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$supportEmail")
                    putExtra(Intent.EXTRA_SUBJECT, "پشتیبانی برنامه برق‌یار")
                  }
                try {
                  context.startActivity(intent)
                } catch (_: Exception) {
                  clipboard.setText(AnnotatedString(supportEmail))
                  Toast.makeText(context, "برنامه ایمیل یافت نشد؛ آدرس ایمیل کپی شد.", Toast.LENGTH_SHORT).show()
                }
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("about_send_email"),
            ) {
              Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("ارسال ایمیل")
            }
          }
        }
      }
    }

    item {
      AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("ویژگی‌های کلیدی", style = MaterialTheme.typography.titleMedium)
          listOf(
              "آموزش ۱۰۰٪ آفلاین برق ساختمان و صنعتی، از مبتدی تا حرفه‌ای",
              "شبیه‌ساز طراحی مدار، اجرای زنده و عیب‌یابی با فازمتر مجازی",
              "محاسبه‌گر سطح مقطع سیم، افت ولتاژ و فیوز بر پایه مبحث ۱۳",
            )
            .forEach { line ->
              Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSafe, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = line, style = MaterialTheme.typography.bodyMedium)
              }
            }
        }
      }
    }
  }
}

@Composable
private fun AboutInfoRow(
  icon: ImageVector,
  label: String,
  value: String,
  accent: Color,
  isMonospace: Boolean = false,
) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    IconBadge(icon = icon, tint = accent, size = 42.dp)
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(
        text = value,
        style =
          if (isMonospace) MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily)
          else MaterialTheme.typography.titleMedium,
      )
    }
  }
}
