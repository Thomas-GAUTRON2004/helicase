package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Direction
import com.example.model.Nucleotide
import com.example.model.TileType
import com.example.ui.theme.BioCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderBright
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Clean centered geometric tile tray directly inspired by the reference screenshot:
 * Minimal rounded square node buttons displaying live GeometricTilePreview vectors!
 */
@Composable
fun ToolPaletteBar(
    allowedTools: Set<TileType>,
    selectedTool: TileType,
    currentDirection: Direction,
    currentMirrored: Boolean,
    onSelectTool: (TileType) -> Unit,
    onRotate: () -> Unit,
    onToggleMirror: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orderedTools = listOf(
        TileType.BELT,
        TileType.BRANCH_CA,
        TileType.BRANCH_GT,
        TileType.WRITER_C,
        TileType.WRITER_A,
        TileType.WRITER_G,
        TileType.WRITER_T,
        TileType.BRIDGE
    ).filter { it in allowedTools }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            orderedTools.forEach { tool ->
                val isSelected = tool == selectedTool
                val shape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(56.dp)
                        .clip(shape)
                        .background(if (isSelected) LabSurfaceElevated else Color(0xFF1E2229))
                        .border(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) LabBorderBright else LabBorder,
                            shape = shape
                        )
                        .clickable { onSelectTool(tool) }
                        .testTag("tool_${tool.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    GeometricTilePreview(
                        type = tool,
                        mirrored = currentMirrored,
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                if (tool.isRotatable && isSelected) {
                                    rotationZ = currentDirection.degrees - 90f
                                }
                            }
                    )
                }
            }
        }

        if (selectedTool.isRotatable) {
            Spacer(Modifier.width(8.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LabSurface)
                    .border(1.dp, LabBorder, RoundedCornerShape(14.dp))
                    .clickable { onRotate() }
                    .testTag("rotate_tool_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.RotateRight,
                    contentDescription = "Pivoter 90°",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (selectedTool.supportsMirror) {
            Spacer(Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (currentMirrored) BioCoral.copy(alpha = 0.22f) else LabSurface)
                    .border(1.dp, if (currentMirrored) BioCoral else LabBorder, RoundedCornerShape(14.dp))
                    .clickable { onToggleMirror() }
                    .testTag("toggle_mirror_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Flip,
                    contentDescription = "Inverser branches",
                    tint = if (currentMirrored) BioCoral else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun NucleotideKeyboard(
    onAppend: (Nucleotide) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Nucleotide.entries.forEach { base ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(base.primaryColor().copy(alpha = 0.16f))
                    .border(1.2.dp, base.primaryColor(), RoundedCornerShape(12.dp))
                    .clickable { onAppend(base) }
            ) {
                Text(
                    text = base.code.toString(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = base.primaryColor(),
                    fontSize = 16.sp
                )
            }
        }
        Spacer(Modifier.width(2.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LabSurface)
                .border(1.dp, LabBorder, RoundedCornerShape(12.dp))
                .clickable { onBackspace() }
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Effacer une base",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LabSurface)
                .border(1.dp, LabBorder, RoundedCornerShape(12.dp))
                .clickable { onClear() }
        ) {
            Text(
                text = "∅",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                fontSize = 16.sp
            )
        }
    }
}
