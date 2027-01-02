package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.DnaSimulator
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.TileType
import com.example.ui.EditorUiState
import com.example.ui.components.DnaBoardCanvas
import com.example.ui.components.DnaTapeRibbon
import com.example.ui.components.ExportCodeDialog
import com.example.ui.components.GeometricTilePreview
import com.example.ui.components.NucleotideKeyboard
import com.example.ui.components.ProteinChainRibbon
import com.example.ui.components.ProteinKeyboard
import com.example.ui.components.primaryColor
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderBright
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.PrimaryPillText
import com.example.ui.theme.PrimaryPillWhite
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Ultra-clean, sentence-free visual level editor:
 * Uses visual tile icons, solid DNA beads, and crisp pill selectors.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LevelEditorScreen(
    state: EditorUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onHintChange: (String) -> Unit,
    onModeChange: (LevelMode) -> Unit,
    onResizeGrid: (Int, Int) -> Unit,
    onSelectMovingPort: (String) -> Unit,
    onPortCellTap: (GridPoint) -> Unit,
    onToggleTool: (TileType) -> Unit,
    onAddTestCase: (String, Boolean, String?) -> Unit,
    onRemoveTestCase: (String) -> Unit,
    onAutoGenerateTests: () -> Unit,
    onSave: () -> Unit,
    onTestPlay: (LevelDefinition) -> Unit
) {
    var showExportDialog by remember { mutableStateOf(false) }
    var draftInput by remember { mutableStateOf("") }
    var draftExpectedOutput by remember { mutableStateOf("") }
    var draftAccept by remember { mutableStateOf(true) }
    var editingOutputField by remember { mutableStateOf(false) }

    val previewLevel = remember(state) { state.toLevelDefinition() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Minimal header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(LabSurface)
                    .border(1.dp, LabBorder, CircleShape)
                    .clickable { onBack() }
                    .testTag("editor_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Retour", tint = TextPrimary)
            }
            Text(
                text = if (state.isExisting) "Modifier" else "Éditeur",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(LabSurface)
                    .border(1.dp, LabBorder, CircleShape)
                    .clickable { showExportDialog = true }
                    .testTag("editor_export_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = "Exporter", tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Metadata Card
                EditorCard {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = onTitleChange,
                        label = { Text("Titre") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_title_input")
                    )
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = onDescriptionChange,
                        label = { Text("Règle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PillOption(
                            label = stringResource(R.string.editor_mode_filter),
                            selected = state.mode == LevelMode.FILTER,
                            onClick = {
                                editingOutputField = false
                                onModeChange(LevelMode.FILTER)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_mode_filter")
                        )
                        PillOption(
                            label = stringResource(R.string.editor_mode_transform),
                            selected = state.mode == LevelMode.TRANSFORM,
                            onClick = {
                                draftExpectedOutput = ""
                                onModeChange(LevelMode.TRANSFORM)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_mode_transform")
                        )
                        PillOption(
                            label = stringResource(R.string.editor_mode_protein),
                            selected = state.mode == LevelMode.PROTEIN,
                            onClick = {
                                draftExpectedOutput = ""
                                draftAccept = true
                                onModeChange(LevelMode.PROTEIN)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_mode_protein")
                        )
                    }
                }

                // Grid & Ports Card
                EditorCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.width}×${state.height}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MiniStepper("L", state.width, { onResizeGrid(-1, 0) }, { onResizeGrid(1, 0) })
                            MiniStepper("H", state.height, { onResizeGrid(0, -1) }, { onResizeGrid(0, 1) })
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PillOption("IN", state.movingPort == "IN", { onSelectMovingPort("IN") }, Modifier.weight(1f))
                        PillOption("OUT", state.movingPort == "OUT", { onSelectMovingPort("OUT") }, Modifier.weight(1f))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DnaBoardCanvas(
                            level = previewLevel,
                            board = emptyMap(),
                            selectedTool = TileType.EMPTY,
                            isEditingPorts = true,
                            onCellTap = onPortCellTap,
                            onBeltDrag = { _, _, _ -> },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Visual Tool Toggles Card (DNA tools + Protein writer tools when in Protein mode)
                EditorCard {
                    val toggleable = listOf(
                        TileType.BRIDGE,
                        TileType.BRANCH_CA,
                        TileType.BRANCH_GT,
                        TileType.WRITER_C,
                        TileType.WRITER_A,
                        TileType.WRITER_G,
                        TileType.WRITER_T
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        toggleable.forEach { tool ->
                            val enabled = tool in state.allowedTools
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (enabled) LabSurfaceElevated else Color(0xFF191C22))
                                    .border(
                                        width = if (enabled) 1.5.dp else 1.dp,
                                        color = if (enabled) LabBorderBright else LabBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onToggleTool(tool) }
                                    .alpha(if (enabled) 1f else 0.35f)
                            ) {
                                GeometricTilePreview(type = tool, modifier = Modifier.size(38.dp))
                            }
                        }
                    }

                    if (state.mode == LevelMode.PROTEIN) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.tools_protein_legend),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TileType.proteinWriterTools.forEach { tool ->
                                val enabled = tool in state.allowedTools
                                val proteinEl = tool.proteinElement!!
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (enabled) LabSurfaceElevated else Color(0xFF191C22))
                                        .border(
                                            width = if (enabled) 1.5.dp else 1.dp,
                                            color = if (enabled) proteinEl.primaryColor().copy(alpha = 0.7f) else LabBorder,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onToggleTool(tool) }
                                        .alpha(if (enabled) 1f else 0.35f)
                                        .testTag("editor_tool_${tool.name.lowercase()}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        GeometricTilePreview(type = tool, modifier = Modifier.size(28.dp))
                                        Text(
                                            text = proteinEl.label,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (proteinEl.isBond) 9.sp else 11.sp,
                                            color = proteinEl.primaryColor(),
                                            lineHeight = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Visual Tests Builder Card
                EditorCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tests · ${state.tests.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(LabSurfaceElevated)
                                .border(1.dp, LabBorder, CircleShape)
                                .clickable { onAutoGenerateTests() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = BioAmber)
                            Text("6", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                        }
                    }

                    // IN Tape preview
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LabSurfaceElevated)
                            .border(
                                width = if (!editingOutputField) 1.5.dp else 1.dp,
                                color = if (!editingOutputField) BioCyan else LabBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { editingOutputField = false }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("IN", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BioCyan)
                        DnaTapeRibbon(
                            tape = draftInput,
                            beadSize = 20.dp,
                            solid = true,
                            dashedEmpty = true,
                            emptyLabel = "vide",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (state.mode == LevelMode.FILTER || state.mode == LevelMode.PROTEIN) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(if (draftAccept) Color(0xFF1A362C) else LabSurfaceElevated)
                                    .border(1.dp, if (draftAccept) StatusAccepted else LabBorder, CircleShape)
                                    .clickable { draftAccept = true }
                            ) {
                                Icon(Icons.Outlined.Check, contentDescription = null, tint = if (draftAccept) StatusAccepted else TextMuted, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Sortie", color = if (draftAccept) StatusAccepted else TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(if (!draftAccept) Color(0xFF36222B) else LabSurfaceElevated)
                                    .border(1.dp, if (!draftAccept) StatusRejected else LabBorder, CircleShape)
                                    .clickable {
                                        draftAccept = false
                                        editingOutputField = false
                                    }
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = null, tint = if (!draftAccept) StatusRejected else TextMuted, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Rejet", color = if (!draftAccept) StatusRejected else TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }

                    if (state.mode == LevelMode.TRANSFORM) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LabSurfaceElevated)
                                .border(
                                    width = if (editingOutputField) 1.5.dp else 1.dp,
                                    color = if (editingOutputField) BioAmber else LabBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { editingOutputField = true }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("OUT", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BioAmber)
                            DnaTapeRibbon(
                                tape = draftExpectedOutput,
                                beadSize = 20.dp,
                                solid = true,
                                dashedEmpty = true,
                                emptyLabel = "vide",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else if (state.mode == LevelMode.PROTEIN && draftAccept) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LabSurfaceElevated)
                                .border(
                                    width = if (editingOutputField) 1.5.dp else 1.dp,
                                    color = if (editingOutputField) BioAmber else LabBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { editingOutputField = true }
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                                .testTag("editor_protein_output_field"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.editor_protein_out_tag),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BioAmber
                            )
                            ProteinChainRibbon(
                                chain = draftExpectedOutput,
                                beadSize = 20.dp,
                                solid = true,
                                dashedEmpty = true,
                                emptyLabel = "vide",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (state.mode == LevelMode.PROTEIN && editingOutputField && draftAccept) {
                        ProteinKeyboard(
                            onAppend = { el ->
                                draftExpectedOutput = (draftExpectedOutput + el.code).take(DnaSimulator.MAX_EDITOR_TEST_LENGTH)
                            },
                            onBackspace = {
                                draftExpectedOutput = draftExpectedOutput.dropLast(1)
                            },
                            onClear = {
                                draftExpectedOutput = ""
                            }
                        )
                    } else {
                        NucleotideKeyboard(
                            onAppend = { base ->
                                if (editingOutputField && state.mode == LevelMode.TRANSFORM) {
                                    draftExpectedOutput = (draftExpectedOutput + base.code).take(DnaSimulator.MAX_EDITOR_TEST_LENGTH)
                                } else {
                                    draftInput = (draftInput + base.code).take(DnaSimulator.MAX_EDITOR_TEST_LENGTH)
                                }
                            },
                            onBackspace = {
                                if (editingOutputField && state.mode == LevelMode.TRANSFORM) {
                                    draftExpectedOutput = draftExpectedOutput.dropLast(1)
                                } else {
                                    draftInput = draftInput.dropLast(1)
                                }
                            },
                            onClear = {
                                if (editingOutputField && state.mode == LevelMode.TRANSFORM) draftExpectedOutput = ""
                                else draftInput = ""
                            }
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(PrimaryPillWhite)
                            .clickable {
                                val expectAccept = if (state.mode == LevelMode.TRANSFORM) true else draftAccept
                                val outVal = when {
                                    state.mode == LevelMode.TRANSFORM -> draftExpectedOutput
                                    state.mode == LevelMode.PROTEIN && draftAccept -> draftExpectedOutput
                                    else -> null
                                }
                                onAddTestCase(draftInput, expectAccept, outVal)
                                draftInput = ""
                                draftExpectedOutput = ""
                            }
                            .testTag("editor_add_test_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryPillText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ajouter", color = PrimaryPillText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    state.tests.forEach { tc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LabSurfaceElevated)
                                .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DnaTapeRibbon(
                                tape = tc.input,
                                beadSize = 19.dp,
                                solid = true,
                                dashedEmpty = true,
                                emptyLabel = "vide",
                                modifier = Modifier.weight(1f)
                            )
                            when {
                                state.mode == LevelMode.TRANSFORM -> {
                                    Text(
                                        text = "→ ${DnaSimulator.formatTape(tc.expectedOutput.orEmpty())}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = BioAmber
                                    )
                                }
                                state.mode == LevelMode.PROTEIN && tc.expectAccept -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "→",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = BioAmber
                                        )
                                        ProteinChainRibbon(
                                            chain = tc.expectedOutput.orEmpty(),
                                            beadSize = 18.dp,
                                            solid = true,
                                            emptyLabel = "∅"
                                        )
                                    }
                                }
                                else -> {
                                    Text(
                                        text = if (tc.expectAccept) "✓" else "×",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (tc.expectAccept) StatusAccepted else StatusRejected
                                    )
                                }
                            }
                            IconButton(onClick = { onRemoveTestCase(tc.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = BioCoral, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
            }
        }

        // Bottom Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AbyssBackground)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(LabSurface)
                    .border(1.dp, LabBorder, CircleShape)
                    .clickable { onSave() }
                    .testTag("editor_save_button")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sauver", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(PrimaryPillWhite)
                    .clickable { onTestPlay(previewLevel) }
                    .testTag("editor_test_play_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryPillText, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("Tester", color = PrimaryPillText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }

    if (showExportDialog) {
        ExportCodeDialog(
            level = previewLevel,
            board = emptyMap(),
            title = previewLevel.title,
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
private fun EditorCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LabSurface)
            .border(1.dp, LabBorder, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
private fun PillOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(if (selected) PrimaryPillWhite else LabSurfaceElevated)
            .border(1.dp, if (selected) PrimaryPillWhite else LabBorder, CircleShape)
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (selected) PrimaryPillText else TextSecondary
        )
    }
}

@Composable
private fun MiniStepper(
    label: String,
    value: Int,
    onDec: () -> Unit,
    onInc: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = TextMuted)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(LabSurfaceElevated)
                .clickable(enabled = value > 5) { onDec() }
        ) {
            Icon(Icons.Default.Remove, contentDescription = null, tint = if (value > 5) TextPrimary else TextMuted, modifier = Modifier.size(16.dp))
        }
        Text(value.toString(), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(LabSurfaceElevated)
                .clickable(enabled = value < 15) { onInc() }
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = if (value < 15) TextPrimary else TextMuted, modifier = Modifier.size(16.dp))
        }
    }
}
