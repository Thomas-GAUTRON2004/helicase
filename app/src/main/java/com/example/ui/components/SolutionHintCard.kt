package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.engine.DnaSimulator
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.TileType
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BoardSubstrate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderBright
import com.example.ui.theme.LabSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

/**
 * Aperçu non interactif du circuit complet (Indice 4), agrandissable en plein écran.
 */
@Composable
fun SolutionHintSnapshotCard(
    level: LevelDefinition,
    solutionBoard: Map<GridPoint, GridCell>,
    hintIndex: Int,
    modifier: Modifier = Modifier
) {
    var expanded by remember(level.id) { mutableStateOf(false) }
    val partsCount = remember(level.id, solutionBoard) {
        DnaSimulator.countPlacedParts(solutionBoard, level.entry, level.exit)
    }
    val expandDesc = stringResource(R.string.tools_hint_solution_expand_desc)
    val boardAspect = level.width.toFloat() / level.height.toFloat()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(BoardSubstrate)
            .border(1.dp, LabBorder, RoundedCornerShape(10.dp))
            .clickable(role = Role.Button) { expanded = true }
            .semantics { contentDescription = expandDesc }
            .testTag("solution_hint_snapshot")
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.tools_hint_solution_label, partsCount),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = BioAmber.copy(alpha = 0.85f)
            )
            Icon(
                imageVector = Icons.Outlined.OpenInFull,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(13.dp)
            )
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
                    DnaBoardCanvas(
                        level = level,
                        board = solutionBoard,
                        selectedTool = TileType.EMPTY,
                        onCellTap = {},
                        onBeltDrag = { _, _, _ -> },
                        interactive = false,
                        canvasTestTag = "solution_hint_board_canvas",
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .fillMaxWidth()
                            .aspectRatio(boardAspect)
                    )
        }
    }

    if (expanded) {
        Dialog(
            onDismissRequest = { expanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(LabSurface)
                    .border(1.dp, LabBorderBright, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.tools_hint_solution_title, hintIndex, partsCount),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BioAmber
                    )
                    IconButton(
                        onClick = { expanded = false },
                        modifier = Modifier.testTag("solution_hint_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.result_close),
                            tint = TextPrimary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BoardSubstrate)
                        .border(1.dp, LabBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DnaBoardCanvas(
                        level = level,
                        board = solutionBoard,
                        selectedTool = TileType.EMPTY,
                        onCellTap = {},
                        onBeltDrag = { _, _, _ -> },
                        interactive = false,
                        zoomEnabled = true,
                        canvasTestTag = "solution_hint_expanded_canvas",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp, max = 520.dp)
                    )
                }
            }
        }
    }
}
