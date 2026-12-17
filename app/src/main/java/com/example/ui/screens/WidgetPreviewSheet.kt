package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ColdnessComparison
import com.example.model.DailyWeatherRecord
import com.example.model.SkyCategory
import com.example.model.WeatherDashboardState
import com.example.ui.components.WeatherAtmosphereEffect
import com.example.widget.WeatherAppWidgetProvider
import com.example.widget.WidgetStateStore
import kotlinx.coroutines.launch

@Composable
fun WidgetPreviewScreen(
  dashboard: WeatherDashboardState,
  onChangeDefaultCity: () -> Unit = {},
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  val pagerState = rememberPagerState(pageCount = { 2 })
  val scope = rememberCoroutineScope()

  var pinStatusMessage by remember { mutableStateOf<String?>(null) }
  var showManualGuideDialog by remember { mutableStateOf(false) }

  val openHomeLauncher = {
    val homeIntent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      }
    runCatching { context.startActivity(homeIntent) }
      .onFailure {
        Toast.makeText(context, "请返回系统桌面添加“知冷知热”小组件", Toast.LENGTH_LONG).show()
      }
  }

  Surface(
    modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
    color = MaterialTheme.colorScheme.background,
  ) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("widget_preview_back_button")) {
          Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "4×2 双卡桌面插件",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Surface(
        onClick = onChangeDefaultCity,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth().testTag("widget_default_city_banner"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = Color(0xFFD97706),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "当前展示默认城市：${dashboard.city.name}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "更换",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = "更换默认城市",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "插件将始终同步并展示默认城市天气；晴天显示动态太阳光晕，阴雨雪自动切换对应动画。",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(16.dp))

      HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 4.dp),
        pageSpacing = 12.dp,
        modifier = Modifier.fillMaxWidth().testTag("widget_dual_card_pager"),
      ) { page ->
        if (page == 0) {
          DualWidgetPreviewCard(
            cityName = dashboard.city.name,
            dayLabel = "今日",
            isTomorrow = false,
            record = dashboard.today,
            comparison = dashboard.todayVsYesterday,
            tempText = "${dashboard.today.displayTemp}°C",
            onSelectToday = { scope.launch { pagerState.animateScrollToPage(0) } },
            onSelectTomorrow = { scope.launch { pagerState.animateScrollToPage(1) } },
          )
        } else {
          val tm = dashboard.tomorrow ?: dashboard.today
          DualWidgetPreviewCard(
            cityName = dashboard.city.name,
            dayLabel = "明日",
            isTomorrow = true,
            record = tm,
            comparison = dashboard.tomorrowVsToday,
            tempText = "${tm.tempLow}~${tm.tempHigh}°",
            onSelectToday = { scope.launch { pagerState.animateScrollToPage(0) } },
            onSelectTomorrow = { scope.launch { pagerState.animateScrollToPage(1) } },
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        repeat(2) { idx ->
          val active = pagerState.currentPage == idx
          Box(
            modifier =
              Modifier.padding(horizontal = 4.dp)
                .height(7.dp)
                .width(if (active) 20.dp else 7.dp)
                .clip(CircleShape)
                .background(
                  if (active) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline
                )
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = {
          WidgetStateStore.saveAndUpdateWidgets(
            context = context,
            cityName = dashboard.city.name,
            today = dashboard.today,
            tomorrow = dashboard.tomorrow,
            todayVsYesterday = dashboard.todayVsYesterday,
            tomorrowVsToday = dashboard.tomorrowVsToday,
          )
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, WeatherAppWidgetProvider::class.java)
            if (manager.isRequestPinAppWidgetSupported) {
              val callbackIntent =
                Intent(context, WeatherAppWidgetProvider::class.java).apply {
                  action = WeatherAppWidgetProvider.ACTION_WIDGET_PINNED
                }
              val successCallback =
                PendingIntent.getBroadcast(
                  context,
                  101,
                  callbackIntent,
                  PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
              val accepted =
                runCatching { manager.requestPinAppWidget(provider, null, successCallback) }
                  .getOrDefault(false)
              if (accepted) {
                pinStatusMessage = "已向系统桌面发起添加请求，请在系统弹窗中确认；若桌面未弹出确认框，可点击下方按钮手动添加。"
                Toast.makeText(context, "请在系统弹窗中确认添加到桌面", Toast.LENGTH_SHORT).show()
              } else {
                pinStatusMessage = "当前桌面未接受自动固定请求，请按下方指引前往系统桌面添加。"
                showManualGuideDialog = true
              }
            } else {
              pinStatusMessage = "当前桌面不支持一键固定，请前往桌面通过「微件」手动添加。"
              showManualGuideDialog = true
            }
          } else {
            pinStatusMessage = "当前系统版本不支持一键固定，请前往桌面通过「微件」手动添加。"
            showManualGuideDialog = true
          }
        },
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("pin_widget_button"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Icon(imageVector = Icons.Rounded.AddToHomeScreen, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "添加到系统桌面 (4×2 双卡)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      if (pinStatusMessage != null) {
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text(
              text = pinStatusMessage.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
              onClick = { openHomeLauncher() },
              modifier = Modifier.fillMaxWidth().testTag("go_home_add_widget_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(imageVector = Icons.Rounded.Home, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("前往系统桌面手动添加")
            }
          }
        }
      }
    }
  }

  if (showManualGuideDialog) {
    AlertDialog(
      onDismissRequest = { showManualGuideDialog = false },
      title = { Text("前往桌面添加 4×2 天气卡片", fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "1. 点击「前往桌面」回到主屏幕\n2. 长按桌面空白处，选择「微件 / 小组件」\n3. 找到「知冷知热」并拖放到桌面即可使用"
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showManualGuideDialog = false
            openHomeLauncher()
          }
        ) {
          Text("前往桌面")
        }
      },
      dismissButton = {
        TextButton(onClick = { showManualGuideDialog = false }) { Text("关闭") }
      },
    )
  }
}

@Composable
private fun DualWidgetPreviewCard(
  cityName: String,
  dayLabel: String,
  isTomorrow: Boolean,
  record: DailyWeatherRecord,
  comparison: ColdnessComparison,
  tempText: String,
  onSelectToday: () -> Unit,
  onSelectTomorrow: () -> Unit,
) {
  val bgColors =
    when (record.skyEnum) {
      SkyCategory.SUNNY -> listOf(Color(0xFF1558CE), Color(0xFF3D8BFF))
      SkyCategory.RAIN -> listOf(Color(0xFF0C213D), Color(0xFF1E416B))
      SkyCategory.SNOW -> listOf(Color(0xFF0A4768), Color(0xFF278AB5))
      SkyCategory.CLOUDY,
      SkyCategory.OVERCAST -> listOf(Color(0xFF3F4A59), Color(0xFF5F6D80))
    }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(152.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(Brush.linearGradient(bgColors)),
  ) {
    WeatherAtmosphereEffect(
      skyCategory = record.skyEnum,
      compact = true,
      modifier = Modifier.matchParentSize(),
    )

    Row(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left: Basic Data
      Box(
        modifier =
          Modifier.weight(1f)
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.24f))
            .padding(10.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = "$cityName · $dayLabel",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFB8D4EA),
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = skyIcon(record.skyEnum),
              contentDescription = record.weatherText,
              tint = Color(0xFFFFD166),
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = tempText,
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
              fontWeight = FontWeight.ExtraBold,
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${record.skyEnum.label} · ${record.windDirection} ${record.windLevel}级",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE8F1FA),
          )
          Text(
            text = record.precipitationText,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF8EE3F5),
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      // Right: Big Poster Headline at Top + Segmented Today/Tomorrow Toggle at Bottom-Right
      Column(
        modifier = Modifier.weight(1.38f).fillMaxSize().padding(top = 4.dp, bottom = 2.dp),
      ) {
        Text(
          text = comparison.posterTitle,
          fontSize = 26.sp,
          lineHeight = 31.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = comparison.reasonSummary,
          fontSize = 14.sp,
          lineHeight = 19.sp,
          color = Color(0xFFF1F5F9),
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
          modifier =
            Modifier.align(Alignment.End)
              .clip(RoundedCornerShape(50))
              .background(Color.White.copy(alpha = 0.16f))
              .padding(3.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          WidgetDayChip(
            label = "今日",
            selected = !isTomorrow,
            onClick = onSelectToday,
          )
          WidgetDayChip(
            label = "明日",
            selected = isTomorrow,
            onClick = onSelectTomorrow,
          )
        }
      }
    }
  }
}

@Composable
private fun WidgetDayChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(50))
        .background(if (selected) Color.White.copy(alpha = 0.28f) else Color.Transparent)
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 3.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
      color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
    )
  }
}
