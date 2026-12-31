package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.HintGraphEdge
import com.example.model.HintGraphNode
import com.example.model.HintNodeStyle
import com.example.model.HintPatternToken
import com.example.model.HintTone
import com.example.model.VisualHintDiagram
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.BoardGridDot
import com.example.ui.theme.BoardSubstrate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderBright
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.ProtMet
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrackWhite
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private fun HintTone.color(): Color = when (this) {
    HintTone.NEUTRAL -> TextSecondary
    HintTone.CYAN -> BioCyan
    HintTone.CORAL -> BioCoral
    HintTone.EMERALD -> BioEmerald
    HintTone.AMBER -> BioAmber
    HintTone.VIOLET -> ProtMet
    HintTone.REJECT -> StatusRejected
    HintTone.WHITE -> TrackWhite
}

@Composable
fun VisualHintDiagramCard(
    diagram: VisualHintDiagram,
    hintIndex: Int,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val expandable = diagram !is VisualHintDiagram.PatternStrip
    val expandDesc = stringResource(R.string.tools_hint_diagram_expand_desc)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BoardSubstrate)
            .border(1.dp, LabBorder, RoundedCornerShape(10.dp))
            .then(
                if (expandable) {
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button) { expanded = true }
                        .semantics { contentDescription = expandDesc }
                        .testTag("visual_hint_diagram_$hintIndex")
                } else {
                    Modifier.testTag("visual_hint_diagram_$hintIndex")
                }
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = diagram.kindLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = BioAmber.copy(alpha = 0.85f)
            )
            if (expandable) {
                Icon(
                    imageVector = Icons.Outlined.OpenInFull,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        when (diagram) {
            is VisualHintDiagram.PatternStrip -> PatternStripView(diagram)
            is VisualHintDiagram.StateGraph -> StateGraphView(diagram, height = 140.dp)
            is VisualHintDiagram.PipelineFlow -> PipelineFlowView(diagram, compact = true)
        }
    }

    if (expanded) {
        Dialog(
            onDismissRequest = { expanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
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
                        text = stringResource(R.string.tools_hint_diagram_title, hintIndex, diagram.kindLabel),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BioAmber
                    )
                    IconButton(onClick = { expanded = false }) {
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
                        .padding(10.dp)
                ) {
                    when (diagram) {
                        is VisualHintDiagram.PatternStrip -> PatternStripView(diagram)
                        is VisualHintDiagram.StateGraph -> StateGraphView(diagram, height = 240.dp, expanded = true)
                        is VisualHintDiagram.PipelineFlow -> PipelineFlowView(diagram, compact = false)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatternStripView(diagram: VisualHintDiagram.PatternStrip) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        diagram.rows.forEach { row ->
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (!row.prefixLabel.isNullOrBlank()) {
                    Text(
                        text = row.prefixLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMuted,
                        modifier = Modifier.padding(end = 2.dp)
                    )
                }
                row.tokens.forEach { token ->
                    when (token) {
                        is HintPatternToken.Dna -> NucleotideBead(
                            base = token.base,
                            size = 20.dp,
                            solid = true
                        )
                        is HintPatternToken.Protein -> ProteinBead(
                            element = token.element,
                            size = 20.dp,
                            solid = true
                        )
                        is HintPatternToken.Chip -> {
                            val tint = token.tone.color()
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(tint.copy(alpha = 0.14f))
                                    .border(0.9.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp)
                            ) {
                                Text(
                                    text = token.text,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (token.tone == HintTone.NEUTRAL) TextSecondary else tint,
                                    maxLines = 1
                                )
                            }
                        }
                        HintPatternToken.Arrow -> Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        is HintPatternToken.Verdict -> {
                            val color = if (token.accepted) StatusAccepted else StatusRejected
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = 0.18f))
                                    .border(1.dp, color.copy(alpha = 0.7f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (token.accepted) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = if (token.accepted) "Accepté" else "Rejeté",
                                    tint = color,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineFlowView(
    diagram: VisualHintDiagram.PipelineFlow,
    compact: Boolean
) {
    val hasLoop = diagram.loopFromIndex != null && diagram.loopToIndex != null
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Column(modifier = Modifier.width(IntrinsicSize.Max)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(vertical = if (compact) 4.dp else 8.dp)
            ) {
            diagram.steps.forEachIndexed { idx, step ->
                val accent = step.tone.color()
                val shape = when (step.style) {
                    HintNodeStyle.ENTRY, HintNodeStyle.EXIT -> CircleShape
                    HintNodeStyle.WRITER_PROTEIN -> RoundedCornerShape(8.dp)
                    else -> RoundedCornerShape(9.dp)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(shape)
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.2.dp, accent.copy(alpha = 0.65f), shape)
                        .padding(
                            horizontal = if (compact) 8.dp else 12.dp,
                            vertical = if (compact) 5.dp else 8.dp
                        )
                ) {
                    Text(
                        text = step.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = if (compact) 10.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1
                    )
                    if (!step.subLabel.isNullOrBlank()) {
                        Text(
                            text = step.subLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = if (compact) 8.sp else 10.sp,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
                if (idx < diagram.steps.lastIndex) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = LabBorderBright,
                        modifier = Modifier.size(if (compact) 13.dp else 16.dp)
                    )
                }
            }
        }

        if (hasLoop) {
            val fromIdx = diagram.loopFromIndex!!.coerceIn(0, diagram.steps.lastIndex)
            val toIdx = diagram.loopToIndex!!.coerceIn(0, diagram.steps.lastIndex)
            val total = diagram.steps.size.coerceAtLeast(1)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 26.dp else 36.dp)
            ) {
                val startX = size.width * ((fromIdx + 0.5f) / total)
                val endX = size.width * ((toIdx + 0.5f) / total)
                val topY = 2.dp.toPx()
                val ctrlY = size.height * 0.92f
                val loopColor = BioAmber
                val path = Path().apply {
                    if (fromIdx == toIdx) {
                        val r = 18.dp.toPx()
                        moveTo(startX + r * 0.7f, topY)
                        cubicTo(startX + r * 1.1f, ctrlY, startX - r * 1.1f, ctrlY, startX - r * 0.7f, topY)
                    } else {
                        moveTo(startX, topY)
                        quadraticTo((startX + endX) / 2f, ctrlY, endX, topY)
                    }
                }
                drawPath(
                    path = path,
                    color = loopColor.copy(alpha = 0.85f),
                    style = Stroke(
                        width = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
                    )
                )
                // Arrowhead at destination pointing upward
                val arrowX = if (fromIdx == toIdx) startX - 18.dp.toPx() * 0.7f else endX
                val head = 4.5.dp.toPx()
                drawLine(loopColor, Offset(arrowX, topY), Offset(arrowX - head, topY + head), 1.6.dp.toPx(), StrokeCap.Round)
                drawLine(loopColor, Offset(arrowX, topY), Offset(arrowX + head, topY + head), 1.6.dp.toPx(), StrokeCap.Round)

                if (diagram.loopLabel.isNotBlank()) {
                    val fontSize = with(density) { (if (compact) 8.5f else 10.5f).sp }
                    val measured = textMeasurer.measure(
                        text = diagram.loopLabel,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = fontSize,
                            fontWeight = FontWeight.SemiBold,
                            color = loopColor
                        )
                    )
                    val cx = ((startX + endX) / 2f).coerceIn(
                        measured.size.width / 2f + 2.dp.toPx(),
                        (size.width - measured.size.width / 2f - 2.dp.toPx()).coerceAtLeast(measured.size.width / 2f)
                    )
                    drawRoundRect(
                        color = BoardSubstrate,
                        topLeft = Offset(cx - measured.size.width / 2f - 4.dp.toPx(), ctrlY * 0.42f - measured.size.height / 2f - 1.dp.toPx()),
                        size = Size(measured.size.width + 8.dp.toPx(), measured.size.height + 2.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawText(
                        measured,
                        topLeft = Offset(cx - measured.size.width / 2f, ctrlY * 0.42f - measured.size.height / 2f)
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun StateGraphView(
    diagram: VisualHintDiagram.StateGraph,
    height: Dp,
    expanded: Boolean = false
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
    ) {
        // Subtle dot-grid blueprint background matching the game board
        val step = 18.dp.toPx()
        var gx = step / 2f
        while (gx < size.width) {
            var gy = step / 2f
            while (gy < size.height) {
                drawCircle(
                    color = BoardGridDot.copy(alpha = 0.25f),
                    radius = 1.dp.toPx(),
                    center = Offset(gx, gy)
                )
                gy += step
            }
            gx += step
        }

        val nodeMap = diagram.nodes.associateBy { it.id }
        val nodeRadius = (if (expanded) 20.dp else 14.5.dp).toPx()
        val padX = nodeRadius + 10.dp.toPx()
        val padY = nodeRadius + 12.dp.toPx()
        val innerW = (size.width - padX * 2f).coerceAtLeast(1f)
        val innerH = (size.height - padY * 2f).coerceAtLeast(1f)

        fun pos(node: HintGraphNode): Offset = Offset(
            x = padX + node.x.coerceIn(0f, 1f) * innerW,
            y = padY + node.y.coerceIn(0f, 1f) * innerH
        )

        // Draw edges first so nodes sit cleanly on top
        diagram.edges.forEach { edge ->
            val fromNode = nodeMap[edge.from] ?: return@forEach
            val toNode = nodeMap[edge.to] ?: return@forEach
            val start = pos(fromNode)
            val end = pos(toNode)
            drawGraphEdge(
                edge = edge,
                start = start,
                end = end,
                nodeRadius = nodeRadius,
                textMeasurer = textMeasurer,
                expanded = expanded
            )
        }

        // Draw nodes
        diagram.nodes.forEach { node ->
            drawGraphNode(
                node = node,
                center = pos(node),
                radius = nodeRadius,
                textMeasurer = textMeasurer,
                expanded = expanded
            )
        }
    }
}

private fun DrawScope.drawGraphEdge(
    edge: HintGraphEdge,
    start: Offset,
    end: Offset,
    nodeRadius: Float,
    textMeasurer: TextMeasurer,
    expanded: Boolean
) {
    val color = edge.tone.color()
    val strokeW = (if (expanded) 2.2.dp else 1.7.dp).toPx()
    val effect = if (edge.dashed) PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())) else null

    if (edge.from == edge.to) {
        // Self-loop above (curve < 0) or below (curve >= 0) the node
        val dir = if (edge.curve <= 0f) -1f else 1f
        val loopH = nodeRadius * 2.05f
        val loopW = nodeRadius * 1.15f
        val p0 = Offset(start.x - nodeRadius * 0.42f, start.y + dir * nodeRadius * 0.85f)
        val p3 = Offset(start.x + nodeRadius * 0.42f, start.y + dir * nodeRadius * 0.85f)
        val c1 = Offset(start.x - loopW, start.y + dir * (nodeRadius + loopH))
        val c2 = Offset(start.x + loopW, start.y + dir * (nodeRadius + loopH))
        val path = Path().apply {
            moveTo(p0.x, p0.y)
            cubicTo(c1.x, c1.y, c2.x, c2.y, p3.x, p3.y)
        }
        drawPath(path, color.copy(alpha = 0.9f), style = Stroke(strokeW, cap = StrokeCap.Round, pathEffect = effect))
        val tangentAngle = atan2(p3.y - c2.y, p3.x - c2.x)
        drawArrowHead(p3, tangentAngle, color, (if (expanded) 6.dp else 5.dp).toPx())

        if (edge.label.isNotBlank()) {
            val labelPos = Offset(start.x, start.y + dir * (nodeRadius + loopH * 0.86f))
            drawEdgeLabelPill(edge.label, labelPos, color, textMeasurer, expanded)
        }
        return
    }

    val dx = end.x - start.x
    val dy = end.y - start.y
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / dist
    val ny = dx / dist
    val curveOffset = edge.curve * (if (expanded) 44.dp else 30.dp).toPx()
    val mid = Offset((start.x + end.x) / 2f + nx * curveOffset, (start.y + end.y) / 2f + ny * curveOffset)

    // Trim start/end along tangent to stop cleanly at node borders
    val startAngle = atan2(mid.y - start.y, mid.x - start.x)
    val endAngle = atan2(end.y - mid.y, end.x - mid.x)
    val pStart = Offset(start.x + cos(startAngle) * nodeRadius, start.y + sin(startAngle) * nodeRadius)
    val pEnd = Offset(end.x - cos(endAngle) * (nodeRadius + 2.dp.toPx()), end.y - sin(endAngle) * (nodeRadius + 2.dp.toPx()))

    val path = Path().apply {
        moveTo(pStart.x, pStart.y)
        quadraticTo(mid.x, mid.y, pEnd.x, pEnd.y)
    }
    drawPath(path, color.copy(alpha = 0.88f), style = Stroke(strokeW, cap = StrokeCap.Round, pathEffect = effect))
    drawArrowHead(pEnd, endAngle, color, (if (expanded) 6.5.dp else 5.2.dp).toPx())

    if (edge.label.isNotBlank()) {
        // Point at t = 0.5 on quadratic Bezier
        val lx = 0.25f * pStart.x + 0.5f * mid.x + 0.25f * pEnd.x
        val ly = 0.25f * pStart.y + 0.5f * mid.y + 0.25f * pEnd.y
        drawEdgeLabelPill(edge.label, Offset(lx, ly), color, textMeasurer, expanded)
    }
}

private fun DrawScope.drawArrowHead(tip: Offset, angleRad: Float, color: Color, len: Float) {
    val spread = 28.0 * PI / 180.0
    val x1 = tip.x - len * cos(angleRad - spread).toFloat()
    val y1 = tip.y - len * sin(angleRad - spread).toFloat()
    val x2 = tip.x - len * cos(angleRad + spread).toFloat()
    val y2 = tip.y - len * sin(angleRad + spread).toFloat()
    val head = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(x1, y1)
        lineTo(x2, y2)
        close()
    }
    drawPath(head, color)
}

private fun DrawScope.drawEdgeLabelPill(
    text: String,
    center: Offset,
    color: Color,
    textMeasurer: TextMeasurer,
    expanded: Boolean
) {
    val fontSize = (if (expanded) 10.sp else 7.8.sp)
    val measured = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = color
        )
    )
    val padH = 3.dp.toPx()
    val padV = 1.dp.toPx()
    val w = measured.size.width + padH * 2f
    val h = measured.size.height + padV * 2f
    val tl = Offset(
        (center.x - w / 2f).coerceIn(1f, (size.width - w - 1f).coerceAtLeast(1f)),
        (center.y - h / 2f).coerceIn(1f, (size.height - h - 1f).coerceAtLeast(1f))
    )
    drawRoundRect(
        color = BoardSubstrate.copy(alpha = 0.94f),
        topLeft = tl,
        size = Size(w, h),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawText(measured, topLeft = Offset(tl.x + padH, tl.y + padV))
}

private fun DrawScope.drawGraphNode(
    node: HintGraphNode,
    center: Offset,
    radius: Float,
    textMeasurer: TextMeasurer,
    expanded: Boolean
) {
    val accent = node.tone.color()
    val strokeW = (if (expanded) 2.dp else 1.5.dp).toPx()

    when (node.style) {
        HintNodeStyle.ENTRY -> {
            drawCircle(LabSurfaceElevated, radius, center)
            drawCircle(TrackWhite, radius, center, style = Stroke(strokeW))
        }
        HintNodeStyle.EXIT -> {
            drawCircle(BioEmerald.copy(alpha = 0.22f), radius * 1.15f, center)
            drawCircle(BioEmerald.copy(alpha = 0.24f), radius, center)
            drawCircle(BioEmerald, radius, center, style = Stroke(strokeW * 1.15f))
        }
        HintNodeStyle.REJECT -> {
            drawCircle(StatusRejected.copy(alpha = 0.16f), radius, center)
            drawCircle(StatusRejected, radius, center, style = Stroke(strokeW))
        }
        HintNodeStyle.ACCEPT_STATE -> {
            drawCircle(BioEmerald.copy(alpha = 0.16f), radius * 1.16f, center)
            drawCircle(BoardSubstrate, radius, center)
            drawCircle(BioEmerald, radius, center, style = Stroke(strokeW))
            drawCircle(BioEmerald, radius * 0.78f, center, style = Stroke((if (expanded) 1.2.dp else 1.dp).toPx()))
        }
        HintNodeStyle.VALVE_CA -> {
            drawCircle(LabSurfaceElevated, radius, center)
            // Dual C/A accent arc halves matching the valve colors
            drawArc(BioCyan, 90f, 180f, false, Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f), style = Stroke(strokeW * 1.2f))
            drawArc(BioCoral, -90f, 180f, false, Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f), style = Stroke(strokeW * 1.2f))
        }
        HintNodeStyle.VALVE_GT -> {
            drawCircle(LabSurfaceElevated, radius, center)
            drawArc(BioEmerald, 90f, 180f, false, Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f), style = Stroke(strokeW * 1.2f))
            drawArc(BioAmber, -90f, 180f, false, Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f), style = Stroke(strokeW * 1.2f))
        }
        HintNodeStyle.WRITER_DNA -> {
            drawCircle(BoardSubstrate, radius, center)
            drawCircle(accent, radius, center, style = Stroke(strokeW * 1.15f))
        }
        HintNodeStyle.WRITER_PROTEIN -> {
            val s = radius * 1.88f
            val tl = Offset(center.x - s / 2f, center.y - s / 2f)
            val cr = CornerRadius(s * 0.28f, s * 0.28f)
            drawRoundRect(ProtMet.copy(alpha = 0.16f), tl, Size(s, s), cr)
            drawRoundRect(ProtMet, tl, Size(s, s), cr, style = Stroke(strokeW * 1.15f))
        }
        HintNodeStyle.STATE -> {
            drawCircle(LabSurfaceElevated, radius, center)
            drawCircle(accent, radius, center, style = Stroke(strokeW))
        }
    }

    val labelColor = when (node.style) {
        HintNodeStyle.EXIT, HintNodeStyle.ACCEPT_STATE -> BioEmerald
        HintNodeStyle.REJECT -> StatusRejected
        HintNodeStyle.WRITER_PROTEIN -> ProtMet
        HintNodeStyle.WRITER_DNA -> accent
        else -> TextPrimary
    }
    val baseSp = when {
        node.label.length >= 5 -> if (expanded) 7.5f else 5.8f
        node.label.length >= 4 -> if (expanded) 8.5f else 6.6f
        else -> if (expanded) 10f else 7.6f
    }
    val measured = textMeasurer.measure(
        text = node.label,
        style = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = baseSp.sp,
            fontWeight = FontWeight.Bold,
            color = labelColor
        )
    )
    drawText(
        measured,
        topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f)
    )
}
