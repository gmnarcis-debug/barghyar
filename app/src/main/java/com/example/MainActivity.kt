package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.simulator.CircuitPresets
import com.example.domain.tutorial.WiringCategory
import com.example.ui.MainViewModel
import com.example.ui.SimulatorMode
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.TutorialsScreen
import com.example.ui.theme.BarghYarTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { BarghYarApp() }
  }
}

private enum class BottomTab(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
  TUTORIALS(R.string.nav_tutorials, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_tutorials"),
  SIMULATOR(R.string.nav_simulator, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, "nav_simulator"),
  TOOLS(R.string.nav_tools, Icons.Filled.Build, Icons.Outlined.Build, "nav_tools"),
  ABOUT(R.string.nav_about, Icons.Filled.Info, Icons.Outlined.Info, "nav_about"),
}

@Composable
fun BarghYarApp(viewModel: MainViewModel = viewModel()) {
  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val preferredLevel by viewModel.preferredLevel.collectAsStateWithLifecycle()
  val completedLessons by viewModel.completedLessonIds.collectAsStateWithLifecycle()
  val savedCircuits by viewModel.savedCircuits.collectAsStateWithLifecycle()
  val simState by viewModel.simState.collectAsStateWithLifecycle()

  // وضعیت‌ها با rememberSaveable تا با چرخش صفحه یا بازسازی اکتیویتی از دست نروند
  var showSplash by rememberSaveable { mutableStateOf(true) }
  var currentTabIndex by rememberSaveable { mutableIntStateOf(0) }
  var tutorialCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
  var openedLessonId by rememberSaveable { mutableStateOf<String?>(null) }

  val currentTab = BottomTab.entries[currentTabIndex.coerceIn(0, BottomTab.entries.lastIndex)]
  val tutorialCategoryFilter =
    tutorialCategoryName?.let { name -> WiringCategory.entries.firstOrNull { it.name == name } }

  val systemDark = isSystemInDarkTheme()
  val useDark =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> systemDark
    }

  // آیکون‌های نوار وضعیت/ناوبری باید با تم خود برنامه هماهنگ باشند (نه تم گوشی)
  val activity = LocalContext.current as? ComponentActivity
  DisposableEffect(useDark, activity) {
    activity?.enableEdgeToEdge(
      statusBarStyle =
        if (useDark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle =
        if (useDark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
    )
    onDispose {}
  }

  BarghYarTheme(themeMode = themeMode) {
    val lessonId = openedLessonId
    if (showSplash) {
      SplashScreen(onFinished = { showSplash = false })
    } else if (lessonId != null) {
      LessonDetailScreen(
        lessonId = lessonId,
        isCompleted = completedLessons.contains(lessonId),
        onBack = { openedLessonId = null },
        onToggleCompleted = { done -> viewModel.toggleLessonCompleted(lessonId, done) },
        onLaunchSimulatorPreset = { presetId ->
          viewModel.loadPreset(presetId)
          viewModel.setSimulatorMode(SimulatorMode.RUN)
          openedLessonId = null
          currentTabIndex = BottomTab.SIMULATOR.ordinal
        },
      )
    } else {
      if (currentTab != BottomTab.HOME) {
        BackHandler { currentTabIndex = BottomTab.HOME.ordinal }
      }
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 0.dp,
          ) {
            BottomTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = {
                  if (tab == BottomTab.TUTORIALS && currentTab != BottomTab.TUTORIALS) {
                    tutorialCategoryName = null
                  }
                  currentTabIndex = tab.ordinal
                },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(tab.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          Crossfade(targetState = currentTab, label = "tab_content") { tab ->
            when (tab) {
              BottomTab.HOME ->
                HomeScreen(
                  themeMode = themeMode,
                  preferredLevel = preferredLevel,
                  completedLessonIds = completedLessons,
                  onToggleTheme = {
                    viewModel.setThemeMode(if (useDark) ThemeMode.LIGHT else ThemeMode.DARK)
                  },
                  onSelectLevel = viewModel::setPreferredLevel,
                  onOpenTutorialsCategory = { cat ->
                    tutorialCategoryName = cat.name
                    currentTabIndex = BottomTab.TUTORIALS.ordinal
                  },
                  onOpenLesson = { id -> openedLessonId = id },
                  onOpenSimulator = {
                    viewModel.setSimulatorMode(SimulatorMode.DESIGN)
                    currentTabIndex = BottomTab.SIMULATOR.ordinal
                  },
                  onOpenTroubleshooter = {
                    viewModel.startChallenge(CircuitPresets.troubleshootingChallenges.first())
                    currentTabIndex = BottomTab.SIMULATOR.ordinal
                  },
                  onOpenTools = { currentTabIndex = BottomTab.TOOLS.ordinal },
                  onOpenAbout = { currentTabIndex = BottomTab.ABOUT.ordinal },
                )
              BottomTab.TUTORIALS ->
                TutorialsScreen(
                  initialCategory = tutorialCategoryFilter,
                  preferredLevel = preferredLevel,
                  completedLessonIds = completedLessons,
                  onOpenLesson = { id -> openedLessonId = id },
                )
              BottomTab.SIMULATOR ->
                SimulatorScreen(
                  state = simState,
                  savedCircuits = savedCircuits,
                  onSetMode = viewModel::setSimulatorMode,
                  onToggleProbe = viewModel::toggleProbeMode,
                  onSelectWireColor = viewModel::selectWireColor,
                  onAddComponent = viewModel::addComponent,
                  onMoveComponent = viewModel::moveComponent,
                  onSelectComponent = viewModel::selectComponent,
                  onDeleteComponent = viewModel::deleteComponent,
                  onToggleComponentInteractive = viewModel::toggleComponentInteractive,
                  onAdjustTimerDelay = viewModel::adjustTimerDelay,
                  onTapTerminal = viewModel::onTerminalTapped,
                  onTapWire = viewModel::onWireTapped,
                  onLoadPreset = viewModel::loadPreset,
                  onNewBlank = viewModel::newBlankCircuit,
                  onSaveCircuit = viewModel::saveCurrentCircuit,
                  onLoadSaved = viewModel::loadSavedCircuit,
                  onDeleteSaved = viewModel::deleteSavedCircuit,
                  onStartChallenge = viewModel::startChallenge,
                )
              BottomTab.TOOLS -> ToolsScreen()
              BottomTab.ABOUT -> AboutScreen()
            }
          }
        }
      }
    }
  }
}
