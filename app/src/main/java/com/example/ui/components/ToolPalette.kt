package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.abs
import com.example.model.Direction
import com.example.model.Nucleotide
import com.example.model.ProteinElement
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
    draggingTool: TileType? = null,
    onSelectTool: (TileType) -> Unit,
    onRotate: () -> Unit,
    onToggleMirror: () -> Unit,
    onToolDragStart: (TileType, Offset) -> Unit = { _, _ -> },
    onToolDrag: (Offset) -> Unit = {},
    onToolDragEnd: () -> Unit = {},
    onToolDragCancel: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val curStart by rememberUpdatedState(onToolDragStart)
    val curDrag by rememberUpdatedState(onToolDrag)
    val curEnd by rememberUpdatedState(onToolDragEnd)
    val curCancel by rememberUpdatedState(onToolDragCancel)

    val orderedTools = listOf(
        TileType.BELT,
        TileType.BRANCH_CA,
        TileType.BRANCH_GT,
        TileType.BRANCH_XU,
        TileType.WRITER_C,
        TileType.WRITER_A,
        TileType.WRITER_G,
        TileType.WRITER_T,
        TileType.WRITER_X,
        TileType.WRITER_U,
        TileType.WRITER_M,
        TileType.WRITER_L,
        TileType.WRITER_S,
        TileType.WRITER_K,
        TileType.WRITER_P,
        TileType.WRITER_W,
        TileType.WRITER_F,
        TileType.WRITER_H,
        TileType.WRITER_Z,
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
                val isBeingDragged = tool == draggingTool
                val shape = RoundedCornerShape(16.dp)
                var tileTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(56.dp)
                        .onGloballyPositioned { coords ->
                            tileTopLeftInRoot = coords.positionInRoot()
                        }
                        .graphicsLayer {
                            alpha = if (isBeingDragged) 0.35f else 1f
                        }
                        .clip(shape)
                        .background(if (isSelected) LabSurfaceElevated else Color(0xFF1E2229))
                        .border(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) LabBorderBright else LabBorder,
                            shape = shape
                        )
                        .clickable { onSelectTool(tool) }
                        .pointerInput(tool) {
                            val touchSlop = viewConfiguration.touchSlop
                            val longPressMs = 200L
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val downTime = System.currentTimeMillis()
                                var dragging = false
                                var aborted = false
                                var lastPos = down.position

                                while (!dragging && !aborted) {
                                    val elapsed = System.currentTimeMillis() - downTime
                                    val remaining = (longPressMs - elapsed).coerceAtLeast(1L)
                                    val event = withTimeoutOrNull(remaining) {
                                        awaitPointerEvent(PointerEventPass.Main)
                                    }
                                    if (event == null) {
                                        // Hold threshold reached: lift tile into drag mode
                                        dragging = true
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        curStart(tool, tileTopLeftInRoot + lastPos)
                                        break
                                    }
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || change.changedToUpIgnoreConsumed()) {
                                        aborted = true
                                        break
                                    }
                                    if (change.isConsumed) {
                                        // Parent horizontal scroll claimed this gesture
                                        aborted = true
                                        break
                                    }
                                    lastPos = change.position
                                    val dx = lastPos.x - down.position.x
                                    val dy = lastPos.y - down.position.y
                                    if (dy < -touchSlop && abs(dy) > abs(dx) * 0.75f) {
                                        // Immediate upward swipe off the tray starts dragging right away
                                        dragging = true
                                        change.consume()
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        curStart(tool, tileTopLeftInRoot + lastPos)
                                    } else if (abs(dx) > touchSlop * 1.2f && abs(dx) > abs(dy)) {
                                        aborted = true
                                    }
                                }

                                if (dragging) {
                                    var ended = false
                                    while (!ended) {
                                        val event = awaitPointerEvent(PointerEventPass.Main)
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                        if (change == null || change.changedToUpIgnoreConsumed()) {
                                            change?.consume()
                                            curEnd()
                                            ended = true
                                        } else {
                                            change.consume()
                                            curDrag(tileTopLeftInRoot + change.position)
                                        }
                                    }
                                }
                            }
                        }
                        .testTag("tool_${tool.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    val proteinEl = tool.proteinElement
                    if (proteinEl != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            GeometricTilePreview(
                                type = tool,
                                mirrored = currentMirrored,
                                modifier = Modifier.size(30.dp)
                            )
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
                    } else {
                        GeometricTilePreview(
                            type = tool,
                            mirrored = currentMirrored,
                            modifier = Modifier
                                .size(44.dp)
                                .graphicsLayer {
                                    if (isSelected) {
                                        rotationZ = when {
                                            tool == TileType.BELT -> currentDirection.degrees
                                            tool.isBranch -> currentDirection.degrees - 90f
                                            else -> 0f
                                        }
                                    }
                                }
                        )
                    }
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
                    contentDescription = stringResource(R.string.control_rotate),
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
                    contentDescription = stringResource(R.string.control_mirror),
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
        Nucleotide.dnaBases.forEach { base ->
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
                contentDescription = stringResource(R.string.control_backspace),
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

@Composable
fun ProteinKeyboard(
    onAppend: (ProteinElement) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elements = ProteinElement.entries
    val firstRow = elements.take(5)
    val secondRow = elements.drop(5)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("editor_protein_keyboard"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            firstRow.forEach { element ->
                ProteinKeyButton(
                    element = element,
                    onClick = { onAppend(element) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            secondRow.forEach { element ->
                ProteinKeyButton(
                    element = element,
                    onClick = { onAppend(element) },
                    modifier = Modifier.weight(1f)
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
                    .clickable { onBackspace() }
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.control_backspace),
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
}

@Composable
private fun ProteinKeyButton(
    element: ProteinElement,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = element.primaryColor()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.16f))
            .border(1.2.dp, accent, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag("protein_key_${element.code.lowercaseChar()}")
    ) {
        Text(
            text = element.label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            fontSize = if (element.isBond) 12.sp else 15.sp,
            maxLines = 1
        )
    }
}
