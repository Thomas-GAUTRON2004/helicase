package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Nucleotide
import com.example.model.ProteinElement
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioAmberDark
import com.example.ui.theme.BioAmberGlow
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCoralDark
import com.example.ui.theme.BioCoralGlow
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioCyanDark
import com.example.ui.theme.BioCyanGlow
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.BioEmeraldDark
import com.example.ui.theme.BioEmeraldGlow
import com.example.ui.theme.BioMagenta
import com.example.ui.theme.BioMagentaDark
import com.example.ui.theme.BioMagentaGlow
import com.example.ui.theme.BioViolet
import com.example.ui.theme.BioVioletDark
import com.example.ui.theme.BioVioletGlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderBright
import com.example.ui.theme.LabSurface
import com.example.ui.theme.ProtBond
import com.example.ui.theme.ProtHis
import com.example.ui.theme.ProtLeu
import com.example.ui.theme.ProtLys
import com.example.ui.theme.ProtMet
import com.example.ui.theme.ProtPhe
import com.example.ui.theme.ProtPro
import com.example.ui.theme.ProtSer
import com.example.ui.theme.ProtTrp
import com.example.ui.theme.TextMuted

fun Nucleotide.primaryColor(): Color = when (this) {
    Nucleotide.C -> BioCyan
    Nucleotide.A -> BioCoral
    Nucleotide.G -> BioEmerald
    Nucleotide.T -> BioAmber
    Nucleotide.X -> BioViolet
    Nucleotide.U -> BioMagenta
}

fun Nucleotide.glowColor(): Color = when (this) {
    Nucleotide.C -> BioCyanGlow
    Nucleotide.A -> BioCoralGlow
    Nucleotide.G -> BioEmeraldGlow
    Nucleotide.T -> BioAmberGlow
    Nucleotide.X -> BioVioletGlow
    Nucleotide.U -> BioMagentaGlow
}

fun Nucleotide.containerColor(): Color = when (this) {
    Nucleotide.C -> BioCyanDark
    Nucleotide.A -> BioCoralDark
    Nucleotide.G -> BioEmeraldDark
    Nucleotide.T -> BioAmberDark
    Nucleotide.X -> BioVioletDark
    Nucleotide.U -> BioMagentaDark
}

fun ProteinElement.primaryColor(): Color = when (this) {
    ProteinElement.M -> ProtMet
    ProteinElement.L -> ProtLeu
    ProteinElement.S -> ProtSer
    ProteinElement.K -> ProtLys
    ProteinElement.P -> ProtPro
    ProteinElement.W -> ProtTrp
    ProteinElement.F -> ProtPhe
    ProteinElement.H -> ProtHis
    ProteinElement.Z -> ProtBond
}

@Composable
fun ProteinBead(
    element: ProteinElement,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    solid: Boolean = true
) {
    val fg = element.primaryColor()
    val shape = if (element.isBond) RoundedCornerShape(5.dp) else RoundedCornerShape(size * 0.30f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(
                if (element.isBond) Modifier.height(size).padding(horizontal = 0.dp)
                else Modifier.size(size)
            )
            .clip(shape)
            .background(if (solid) fg else fg.copy(alpha = 0.16f))
            .then(
                if (solid && !element.isBond) Modifier
                else Modifier.border(
                    width = 1.2.dp,
                    color = fg,
                    shape = shape
                )
            )
            .then(if (element.isBond) Modifier.padding(horizontal = 4.dp) else Modifier)
    ) {
        Text(
            text = element.label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (element.isBond) (size.value * 0.42f).sp else (size.value * 0.52f).sp,
            color = if (solid) Color(0xFF14181E) else fg,
            lineHeight = (size.value * 0.56f).sp,
            maxLines = 1
        )
    }
}

@Composable
fun ProteinChainRibbon(
    chain: String,
    modifier: Modifier = Modifier,
    beadSize: Dp = 22.dp,
    solid: Boolean = true,
    dashedEmpty: Boolean = false,
    emptyLabel: String = "∅"
) {
    val scroll = rememberScrollState()
    Row(
        modifier = modifier.horizontalScroll(scroll),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (chain.isEmpty()) {
            if (dashedEmpty) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(beadSize)
                        .clip(RoundedCornerShape(beadSize * 0.30f))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = LabBorderBright,
                            cornerRadius = CornerRadius(size.height * 0.3f, size.height * 0.3f),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(4.dp.toPx(), 3.dp.toPx()),
                                    0f
                                )
                            )
                        )
                    }
                    Text(
                        text = emptyLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            } else {
                Text(
                    text = emptyLabel,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        } else {
            chain.forEach { ch ->
                val element = ProteinElement.fromChar(ch) ?: return@forEach
                ProteinBead(
                    element = element,
                    size = beadSize,
                    solid = solid
                )
            }
        }
    }
}

@Composable
fun NucleotideBead(
    base: Nucleotide,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    highlight: Boolean = false,
    solid: Boolean = false
) {
    val fg = base.primaryColor()
    val filled = highlight || solid
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (filled) fg else fg.copy(alpha = 0.16f))
            .then(
                if (solid && !highlight) Modifier
                else Modifier.border(
                    width = if (highlight) 1.5.dp else 1.2.dp,
                    color = fg,
                    shape = CircleShape
                )
            )
    ) {
        Text(
            text = base.code.toString(),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.54f).sp,
            color = if (filled) Color(0xFF14181E) else fg,
            lineHeight = (size.value * 0.58f).sp
        )
    }
}

@Composable
fun DnaTapeRibbon(
    tape: String,
    modifier: Modifier = Modifier,
    beadSize: Dp = 22.dp,
    highlightHead: Boolean = false,
    solid: Boolean = false,
    dashedEmpty: Boolean = false,
    emptyLabel: String = "∅"
) {
    val scroll = rememberScrollState()
    Row(
        modifier = modifier.horizontalScroll(scroll),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (solid) 4.dp else 5.dp)
    ) {
        if (tape.isEmpty()) {
            if (dashedEmpty) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(beadSize)
                        .clip(CircleShape)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = LabBorderBright,
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(4.dp.toPx(), 3.dp.toPx()),
                                    0f
                                )
                            )
                        )
                    }
                    Text(
                        text = emptyLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .height(beadSize)
                        .clip(RoundedCornerShape(6.dp))
                        .background(LabSurface)
                        .border(1.dp, LabBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
        } else {
            tape.forEachIndexed { index, ch ->
                val nucleotide = Nucleotide.fromChar(ch) ?: return@forEachIndexed
                NucleotideBead(
                    base = nucleotide,
                    size = beadSize,
                    highlight = highlightHead && index == 0,
                    solid = solid
                )
            }
        }
    }
}
