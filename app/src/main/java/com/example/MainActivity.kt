package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CampaignLevels
import com.example.ui.HelicaseViewModel
import com.example.ui.components.glassPanel
import com.example.ui.screens.CustomLevelsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelEditorScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioCyanGlow
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.HelicaseTheme
import com.example.ui.theme.TextMuted

private object Routes {
    const val HOME = "home"
    const val CUSTOM = "custom"
    const val SANDBOX_TAB = "sandbox_tab"
    const val SIMULATOR = "simulator"
    const val EDITOR = "editor"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HelicaseTheme {
                HelicaseApp()
            }
        }
    }
}

@Composable
fun HelicaseApp(viewModel: HelicaseViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val customLevels by viewModel.customLevels.collectAsStateWithLifecycle()
    val selectedPackId by viewModel.selectedPackId.collectAsStateWithLifecycle()
    val simState by viewModel.simState.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()

    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.CUSTOM)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AbyssBackground,
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .glassPanel(
                                shape = RoundedCornerShape(32.dp),
                                fillAlpha = 0.88f
                            )
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val items = listOf(
                            Triple(Routes.HOME, "Campagne", Pair(Icons.Filled.Biotech, Icons.Outlined.Biotech)),
                            Triple(Routes.CUSTOM, "Atelier", Pair(Icons.Filled.EditNote, Icons.Outlined.EditNote)),
                            Triple(Routes.SANDBOX_TAB, "Bac à sable", Pair(Icons.Filled.Science, Icons.Outlined.Science))
                        )
                        items.forEach { (route, label, icons) ->
                            val selected = currentDestination?.hierarchy?.any { it.route == route } == true
                            val tint by animateColorAsState(
                                targetValue = if (selected) AbyssBackground else TextMuted,
                                label = "navTint"
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Color(0xFFE8EAED) else Color.Transparent)
                                    .clickable {
                                        if (route == Routes.SANDBOX_TAB) {
                                            viewModel.openLevel(CampaignLevels.sandboxLevel)
                                            navController.navigate(Routes.SIMULATOR)
                                        } else {
                                            navController.navigate(route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                    .testTag("nav_$route"),
                                ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label,
                                        tint = tint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (route == Routes.SANDBOX_TAB) "Libre" else label,
                                        color = tint,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(start = 5.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    packs = viewModel.packs,
                    selectedPackId = selectedPackId,
                    progressMap = progressMap,
                    onSelectPack = viewModel::selectPack,
                    onOpenLevel = { level ->
                        viewModel.openLevel(level)
                        navController.navigate(Routes.SIMULATOR)
                    },
                    onOpenSandbox = {
                        viewModel.openLevel(CampaignLevels.sandboxLevel)
                        navController.navigate(Routes.SIMULATOR)
                    },
                    onOpenEditor = {
                        navController.navigate(Routes.CUSTOM) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    contentPadding = innerPadding
                )
            }

            composable(Routes.CUSTOM) {
                CustomLevelsScreen(
                    customLevels = customLevels,
                    progressMap = progressMap,
                    onCreateNew = {
                        viewModel.startNewCustomLevel()
                        navController.navigate(Routes.EDITOR)
                    },
                    onEditLevel = { level ->
                        viewModel.loadCustomLevelIntoEditor(level)
                        navController.navigate(Routes.EDITOR)
                    },
                    onPlayLevel = { level ->
                        viewModel.openLevel(level)
                        navController.navigate(Routes.SIMULATOR)
                    },
                    onDeleteLevel = { id -> viewModel.deleteCustomLevel(id) },
                    onImportRaw = { raw -> viewModel.importCustomLevel(raw) },
                    contentPadding = innerPadding
                )
            }

            composable(Routes.SIMULATOR) {
                val activePackLevels = CampaignLevels.packForLevel(simState.level.id)?.levels ?: viewModel.campaignLevels
                val currentIdx = activePackLevels.indexOfFirst { it.id == simState.level.id }
                val hasNext = currentIdx in 0 until activePackLevels.lastIndex

                SimulatorScreen(
                    state = simState,
                    hasNextLevel = hasNext,
                    onBack = {
                        viewModel.stopPlayback()
                        navController.popBackStack()
                    },
                    onNextLevel = {
                        if (hasNext) {
                            viewModel.openLevel(activePackLevels[currentIdx + 1])
                        }
                    },
                    onSelectTool = viewModel::selectTool,
                    onRotate = viewModel::rotateTool,
                    onToggleMirror = viewModel::toggleMirror,
                    onCellTap = viewModel::onCellTap,
                    onBeltDrag = viewModel::onBeltDrag,
                    onUndo = viewModel::undo,
                    onRedo = viewModel::redo,
                    onClear = viewModel::clearBoard,
                    onPlaySingle = viewModel::playSingleTrace,
                    onStepOnce = viewModel::stepOnce,
                    onStop = viewModel::stopPlayback,
                    onSkipToResults = viewModel::skipRunAnimationToResults,
                    onReplayFailure = viewModel::replayFailedCase,
                    onDismissFailure = viewModel::dismissFailureBanner,
                    onCycleSpeed = viewModel::cycleSpeed,
                    onRunAllTests = viewModel::runAllTests,
                    onUpdateCustomInput = viewModel::updateCustomTestInput,
                    onTogglePaths = viewModel::toggleShowPreviewPaths,
                    onSelectPreview = viewModel::selectPreviewPath,
                    onDismissResults = viewModel::dismissResultsSheet,
                    onImportCircuit = viewModel::importIntoSimulator
                )
            }

            composable(Routes.EDITOR) {
                LevelEditorScreen(
                    state = editorState,
                    onBack = { navController.popBackStack() },
                    onTitleChange = viewModel::updateEditorTitle,
                    onDescriptionChange = viewModel::updateEditorDescription,
                    onHintChange = viewModel::updateEditorHint,
                    onModeChange = viewModel::updateEditorMode,
                    onResizeGrid = viewModel::resizeEditorGrid,
                    onSelectMovingPort = viewModel::setEditorMovingPort,
                    onPortCellTap = viewModel::onEditorPortCellTap,
                    onToggleTool = viewModel::toggleEditorTool,
                    onAddTestCase = viewModel::addEditorTestCase,
                    onRemoveTestCase = viewModel::removeEditorTestCase,
                    onAutoGenerateTests = viewModel::autoGenerateEditorTests,
                    onSave = { viewModel.saveEditorLevel() },
                    onTestPlay = { level ->
                        viewModel.saveEditorLevel { saved ->
                            viewModel.openLevel(saved)
                            navController.navigate(Routes.SIMULATOR)
                        }
                    }
                )
            }
        }
    }
}
