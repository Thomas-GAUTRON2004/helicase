package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.DnaSimulator
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.PreviewPathTrace
import com.example.model.TestCase
import com.example.model.TileType
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderSoft
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.PrimaryPillText
import com.example.ui.theme.PrimaryPillWhite
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun previewPathColor(index: Int, passed: Boolean): Color = when (index % 4) {
    0 -> if (passed) BioEmerald else BioCoral
    1 -> BioCyan
    2 -> BioAmber
    else -> Color(0xFFA78BFA)
}

/**
 * Highlights standalone nucleotide base letters (C, A, G, T) inline with their vivid colors.
 */
fun highlightBasesInText(text: String): AnnotatedString = buildAnnotatedString {
    val words = text.split(" ")
    words.forEachIndexed { idx, w ->
        val stripped = w.trim('.', ',', '(', ')', '…', '«', '»', ':', ';', '!', '?')
        when (stripped) {
            "C" -> withStyle(SpanStyle(color = BioCyan, fontWeight = FontWeight.Bold)) { append(w) }
            "A" -> withStyle(SpanStyle(color = BioCoral, fontWeight = FontWeight.Bold)) { append(w) }
            "G" -> withStyle(SpanStyle(color = BioEmerald, fontWeight = FontWeight.Bold)) { append(w) }
            "T" -> withStyle(SpanStyle(color = BioAmber, fontWeight = FontWeight.Bold)) { append(w) }
            else -> append(w)
        }
        if (idx < words.lastIndex) append(" ")
    }
}

/**
 * Minimalist icon-first sequence preview strip right above the board:
 * Route toggle icon + compact numbered pills (1 C ✓, 2 A ✗, ...).
 * Tapping any chip animates that exact sequence across the board!
 */
@Composable
fun ExampleSequencesStrip(
    levelMode: LevelMode,
    previews: List<PreviewPathTrace>,
    focusedIndex: Int?,
    showPaths: Boolean,
    onTogglePaths: () -> Unit,
    onSelectPreview: (PreviewPathTrace) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (showPaths) PrimaryPillWhite else LabSurface)
                .border(1.dp, if (showPaths) PrimaryPillWhite else LabBorder, CircleShape)
                .clickable { onTogglePaths() }
                .testTag("toggle_paths_button")
        ) {
            Icon(
                Icons.Outlined.Route,
                contentDescription = "Afficher les chemins",
                tint = if (showPaths) Color(0xFF1A1E24) else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            previews.forEachIndexed { idx, trace ->
                val isFocused = focusedIndex == idx
                val pathColor = previewPathColor(idx, trace.passed)
                val expectGood = trace.testCase.expectAccept
                val badgeSymbol = if (levelMode == LevelMode.TRANSFORM) "→"
                else if (expectGood) "✓" else "✗"
                val statusAccent = if (levelMode == LevelMode.TRANSFORM) {
                    if (trace.passed) StatusAccepted else BioAmber
                } else if (expectGood) StatusAccepted else StatusRejected

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isFocused) pathColor.copy(alpha = 0.22f) else LabSurface)
                        .border(
                            width = if (isFocused) 1.5.dp else 1.dp,
                            color = if (isFocused) pathColor else statusAccent.copy(alpha = 0.42f),
                            shape = CircleShape
                        )
                        .clickable { onSelectPreview(trace) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("example_seq_${trace.displayNumber}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(pathColor)
                    ) {
                        Text(
                            text = trace.displayNumber.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(0xFF12151A)
                        )
                    }
                    Text(
                        text = if (trace.testCase.input.isEmpty()) "vide" else trace.testCase.input,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = if (levelMode == LevelMode.TRANSFORM && trace.testCase.expectedOutput != null) {
                            "$badgeSymbol${DnaSimulator.formatTape(trace.testCase.expectedOutput)}"
                        } else badgeSymbol,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = statusAccent
                    )
                }
            }
        }
    }
}

/**
 * Clean CodonCraft-inspired Examples Modal Bottom Sheet:
 * Drag handle, level label + title, outlined rule card, crisp table of solid DNA beads
 * with Sortie (emerald hexagon) / Rejet (rose ×) destination pills, footer note, and white pill CTA.
 * Tapping any example row immediately closes the sheet and animates that sequence on the board!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamplesBottomSheet(
    level: LevelDefinition,
    onTraceSequence: (TestCase) -> Unit,
    onDismiss: () -> Unit
) {
    val examples = remember(level.id, level.tests) {
        val visible = level.tests.filter { !it.isHidden }
        if (level.mode == LevelMode.TRANSFORM) {
            visible.take(6)
        } else {
            val goods = visible.filter { it.expectAccept }
            val bads = visible.filter { !it.expectAccept }
            val emptyCase = visible.firstOrNull { it.input.isEmpty() }
            val interleaved = mutableListOf<TestCase>()
            var gi = 0
            var bi = 0
            while (interleaved.size < 6 && (gi < goods.size || bi < bads.size)) {
                if (gi < goods.size && goods[gi].input.isNotEmpty()) {
                    interleaved.add(goods[gi])
                    gi++
                } else if (gi < goods.size) {
                    gi++
                }
                if (interleaved.size < 6 && bi < bads.size && bads[bi].input.isNotEmpty()) {
                    interleaved.add(bads[bi])
                    bi++
                } else if (bi < bads.size) {
                    bi++
                }
            }
            if (emptyCase != null && interleaved.none { it.id == emptyCase.id }) {
                if (interleaved.size >= 6) interleaved[interleaved.lastIndex] = emptyCase
                else interleaved.add(emptyCase)
            }
            interleaved.ifEmpty { visible.take(6) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF1F242C),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4A5362))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 18.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = if (level.isSandbox) "Mode libre"
                else if (level.isCustom) "Niveau perso"
                else "Niveau ${level.index}",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = level.title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            )

            Spacer(Modifier.height(14.dp))

            // Outlined rule box matching reference screenshot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF232932))
                    .border(1.dp, Color(0xFF3A4250), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = remember(level.description) { highlightBasesInText(level.description) },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            }

            if (examples.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))

                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Brin entrée",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(34.dp))
                    Text(
                        text = if (level.mode == LevelMode.TRANSFORM) "Sortie" else "Destination",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(104.dp)
                    )
                }

                Spacer(Modifier.height(4.dp))

                // Clean hairline-separated rows
                examples.forEachIndexed { idx, tc ->
                    HorizontalDivider(color = LabBorderSoft, thickness = 1.dp)
                    ExampleSheetRow(
                        testCase = tc,
                        isTransform = level.mode == LevelMode.TRANSFORM,
                        onClick = {
                            onDismiss()
                            onTraceSequence(tc)
                        }
                    )
                    if (idx == examples.lastIndex) {
                        HorizontalDivider(color = LabBorderSoft, thickness = 1.dp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Full-width crisp off-white pill CTA matching screenshot
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(CircleShape)
                    .background(PrimaryPillWhite)
                    .clickable { onDismiss() }
                    .testTag("examples_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = PrimaryPillText,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Retour",
                    color = PrimaryPillText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun ExampleSheetRow(
    testCase: TestCase,
    isTransform: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 2.dp)
            .testTag("sheet_example_${testCase.id}")
    ) {
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier.weight(1f)
        ) {
            DnaTapeRibbon(
                tape = testCase.input,
                beadSize = 23.dp,
                solid = true,
                dashedEmpty = true,
                emptyLabel = "vide"
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(16.dp)
        )

        if (isTransform && testCase.expectedOutput != null) {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier.width(104.dp)
            ) {
                DnaTapeRibbon(
                    tape = testCase.expectedOutput,
                    beadSize = 21.dp,
                    solid = true,
                    dashedEmpty = true,
                    emptyLabel = "vide"
                )
            }
        } else {
            DestinationPill(
                accepted = testCase.expectAccept,
                modifier = Modifier.width(104.dp)
            )
        }
    }
}

@Composable
private fun DestinationPill(
    accepted: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (accepted) Color(0xFF1A362C) else Color(0xFF36222B)
    val fgColor = if (accepted) StatusAccepted else Color(0xFFEF6B8A)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 10.dp)
    ) {
        if (accepted) {
            MiniHexagonIcon(color = fgColor, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Sortie",
                color = fgColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 1
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Rejet",
                color = fgColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniHexagonIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.44f
        val path = Path()
        for (i in 0 until 6) {
            val angle = (PI / 3.0 * i - PI / 2.0)
            val x = center.x + r * cos(angle).toFloat()
            val y = center.y + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = color, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
        drawCircle(color = color, radius = r * 0.34f, center = center)
    }
}

/**
 * Compact lightbulb guide & secondary tools sheet (hint, valve colors, speed, import/export, reset).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickToolsSheet(
    level: LevelDefinition,
    speedLabel: String,
    onCycleSpeed: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenExamples: () -> Unit,
    onResetBoard: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF1F242C),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4A5362))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Outils",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            if (TileType.BRANCH_CA in level.allowedTools || TileType.BRANCH_GT in level.allowedTools) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(LabSurfaceElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (TileType.BRANCH_CA in level.allowedTools) {
                        VisualValveKeyRow(
                            type = TileType.BRANCH_CA,
                            left = com.example.model.Nucleotide.A,
                            right = com.example.model.Nucleotide.C
                        )
                    }
                    if (TileType.BRANCH_GT in level.allowedTools) {
                        VisualValveKeyRow(
                            type = TileType.BRANCH_GT,
                            left = com.example.model.Nucleotide.T,
                            right = com.example.model.Nucleotide.G
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactActionChip(speedLabel, onClick = onCycleSpeed, modifier = Modifier.weight(1f))
                CompactActionChip("Exemples", onClick = {
                    onDismiss()
                    onOpenExamples()
                }, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconActionPill("Import", Icons.Outlined.FileDownload, onOpenImport, Modifier.weight(1f))
                IconActionPill("Export", Icons.Outlined.Share, onOpenExport, Modifier.weight(1f))
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TextButton(onClick = { onDismiss(); onResetBoard() }) {
                    Text("Vider", color = StatusRejected, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CompactActionChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(LabSurfaceElevated)
            .border(1.dp, LabBorder, CircleShape)
            .clickable { onClick() }
    ) {
        Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}

@Composable
private fun IconActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(LabSurfaceElevated)
            .border(1.dp, LabBorder, CircleShape)
            .clickable { onClick() }
    ) {
        Icon(icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}

@Composable
private fun VisualValveKeyRow(
    type: TileType,
    left: com.example.model.Nucleotide,
    right: com.example.model.Nucleotide
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        NucleotideBead(base = left, size = 24.dp, solid = true)
        Text(" ← ", fontFamily = JetBrainsMonoFontFamily, color = TextSecondary, fontWeight = FontWeight.Bold)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF15181D))
        ) {
            GeometricTilePreview(type = type, modifier = Modifier.size(28.dp))
        }
        Text(" → ", fontFamily = JetBrainsMonoFontFamily, color = TextSecondary, fontWeight = FontWeight.Bold)
        NucleotideBead(base = right, size = 24.dp, solid = true)
    }
}
