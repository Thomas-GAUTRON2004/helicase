package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.Direction
import com.example.model.TileType
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.BioMagenta
import com.example.ui.theme.BioViolet
import com.example.ui.theme.BoardSubstrate
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TrackDotDark
import com.example.ui.theme.TrackWhite
import kotlin.math.min

/**
 * Miniature vector icon representing a DNA or protein grid tile, aligned with the board rendering.
 */
@Composable
fun GeometricTilePreview(
    type: TileType,
    mirrored: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val u = min(size.width, size.height)
        val w = u * 0.14f

        when {
            type == TileType.BELT -> {
                val left = Offset(c.x - u * 0.42f, c.y)
                val right = Offset(c.x + u * 0.42f, c.y)
                drawLine(TrackWhite, left, right, strokeWidth = w, cap = StrokeCap.Round)
                drawCircle(TrackDotDark, u * 0.045f, Offset(c.x - u * 0.18f, c.y))
                drawCircle(TrackDotDark, u * 0.045f, c)
                drawCircle(TrackDotDark, u * 0.045f, Offset(c.x + u * 0.18f, c.y))
            }
            type.isBranch -> {
                val (c1, c2) = when (type) {
                    TileType.BRANCH_CA -> BioCyan to BioCoral
                    TileType.BRANCH_GT -> BioEmerald to BioAmber
                    else -> BioViolet to BioMagenta
                }
                // Facing SOUTH: turnLeft (C/G) is screen right (+X), turnRight (A/T) is screen left (-X)
                val leftColor = if (mirrored) c1 else c2
                val rightColor = if (mirrored) c2 else c1
                drawLine(TrackWhite, c, Offset(c.x, c.y + u * 0.48f), strokeWidth = w, cap = StrokeCap.Butt)
                drawCircle(TrackWhite, u * 0.30f, c)
                drawLine(leftColor, c, Offset(c.x - u * 0.48f, c.y), strokeWidth = w, cap = StrokeCap.Butt)
                drawLine(rightColor, c, Offset(c.x + u * 0.48f, c.y), strokeWidth = w, cap = StrokeCap.Butt)
                drawDirectionChevron(c, Direction.SOUTH, u * 0.30f, TrackDotDark)
            }
            type == TileType.BRIDGE -> {
                drawLine(TrackWhite, Offset(c.x - u * 0.42f, c.y), Offset(c.x + u * 0.42f, c.y), strokeWidth = w)
                drawLine(BoardSubstrate, Offset(c.x, c.y - w * 1.1f), Offset(c.x, c.y + w * 1.1f), strokeWidth = w * 1.8f)
                drawLine(TrackWhite, Offset(c.x, c.y - u * 0.42f), Offset(c.x, c.y + u * 0.42f), strokeWidth = w)
            }
            type.isProteinWriter -> {
                val element = type.proteinElement!!
                val accent = element.primaryColor()
                val boxSize = u * 0.56f
                val tl = Offset(c.x - boxSize / 2f, c.y - boxSize / 2f)
                val cr = CornerRadius(boxSize * (if (element.isBond) 0.16f else 0.30f))
                drawRoundRect(BoardSubstrate, topLeft = tl, size = Size(boxSize, boxSize), cornerRadius = cr)
                drawRoundRect(
                    accent,
                    topLeft = tl,
                    size = Size(boxSize, boxSize),
                    cornerRadius = cr,
                    style = Stroke(width = u * 0.08f)
                )
                if (element.isBond) {
                    drawLine(accent, Offset(c.x - u * 0.12f, c.y - u * 0.07f), Offset(c.x + u * 0.12f, c.y - u * 0.07f), strokeWidth = u * 0.07f, cap = StrokeCap.Round)
                    drawLine(accent, Offset(c.x - u * 0.12f, c.y + u * 0.07f), Offset(c.x + u * 0.12f, c.y + u * 0.07f), strokeWidth = u * 0.07f, cap = StrokeCap.Round)
                } else {
                    drawRoundRect(
                        accent,
                        topLeft = Offset(c.x - u * 0.09f, c.y - u * 0.09f),
                        size = Size(u * 0.18f, u * 0.18f),
                        cornerRadius = CornerRadius(u * 0.05f)
                    )
                }
            }
            type == TileType.WRITER_C || type == TileType.WRITER_A ||
                type == TileType.WRITER_G || type == TileType.WRITER_T ||
                type == TileType.WRITER_X || type == TileType.WRITER_U -> {
                val accent = when (type) {
                    TileType.WRITER_C -> BioCyan
                    TileType.WRITER_A -> BioCoral
                    TileType.WRITER_G -> BioEmerald
                    TileType.WRITER_T -> BioAmber
                    TileType.WRITER_X -> BioViolet
                    else -> BioMagenta
                }
                drawCircle(BoardSubstrate, u * 0.28f, c)
                drawCircle(accent, u * 0.28f, c, style = Stroke(width = u * 0.08f))
                drawCircle(accent, u * 0.09f, c)
            }
            else -> {
                val s = u * 0.22f
                drawLine(StatusRejected, Offset(c.x - s, c.y - s), Offset(c.x + s, c.y + s), strokeWidth = u * 0.09f, cap = StrokeCap.Round)
                drawLine(StatusRejected, Offset(c.x + s, c.y - s), Offset(c.x - s, c.y + s), strokeWidth = u * 0.09f, cap = StrokeCap.Round)
            }
        }
    }
}
