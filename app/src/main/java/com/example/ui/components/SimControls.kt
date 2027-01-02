package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioCyanGlow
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

private val DockShape = RoundedCornerShape(30.dp)

/** Bouton qui se contracte légèrement à l'appui, sans ripple, avec un ressort. */
fun Modifier.pressScale(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "pressScale"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun DockIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    accent: Color = PrimaryPillWhite
) {
    val bg by animateColorAsState(
        if (active) accent.copy(alpha = 0.16f) else Color.Transparent,
        label = "dockBg"
    )
    val tint by animateColorAsState(
        when {
            !enabled -> TextMuted.copy(alpha = 0.5f)
            active -> accent
            else -> TextPrimary
        },
        label = "dockTint"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(bg)
            .semantics { contentDescription = description }
            .pressScale(enabled = enabled, onClick = onClick)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun GhostPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(56.dp)
            .clip(CircleShape)
            .background(LabSurfaceElevated)
            .border(1.dp, LabBorder, CircleShape)
            .pressScale(onClick = onClick)
    ) {
        Icon(icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

/** Action principale : dégradé cyan, légère réduction à l'appui. */
@Composable
private fun ExecuteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(56.dp)
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(BioCyan, BioCyanGlow)))
            .pressScale(onClick = onClick)
    ) {
        Icon(
            Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = AbyssBackground,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            stringResource(R.string.control_execute),
            color = AbyssBackground,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

/** Dock fixe sous le plateau : outils d'édition en haut, actions en bas. */
@Composable
fun ControlDock(
    canUndo: Boolean,
    canRedo: Boolean,
    eraserActive: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleEraser: () -> Unit,
    onTest: () -> Unit,
    onExecute: () -> Unit,
    showMirrorMode: Boolean = false,
    mirrorModeActive: Boolean = false,
    onToggleMirrorMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DockShape)
            .background(LabSurface.copy(alpha = 0.94f))
            .border(1.dp, LabBorderSoft, DockShape)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                DockIconButton(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    description = stringResource(R.string.control_undo),
                    enabled = canUndo,
                    onClick = onUndo
                )
                DockIconButton(
                    icon = Icons.AutoMirrored.Filled.Redo,
                    description = stringResource(R.string.control_redo),
                    enabled = canRedo,
                    onClick = onRedo
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (showMirrorMode) {
                    DockIconButton(
                        icon = Icons.Default.Flip,
                        description = stringResource(R.string.control_mirror_mode),
                        active = mirrorModeActive,
                        accent = BioCoral,
                        onClick = onToggleMirrorMode,
                        modifier = Modifier.testTag("board_mirror_mode_button")
                    )
                }
                DockIconButton(
                    icon = Icons.Outlined.Backspace,
                    description = stringResource(R.string.control_erase),
                    active = eraserActive,
                    accent = StatusRejected,
                    onClick = onToggleEraser,
                    modifier = Modifier.testTag("tool_empty")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GhostPill(
                label = stringResource(R.string.control_test),
                icon = Icons.Outlined.Science,
                onClick = onTest,
                modifier = Modifier
                    .weight(1f)
                    .testTag("play_single_button")
            )
            ExecuteButton(
                onClick = onExecute,
                modifier = Modifier
                    .weight(1.5f)
                    .testTag("verify_all_button")
            )
        }
    }
}

/** Panneau pendant l'exécution, plus compact, avec une progression en segments. */
@Composable
fun RunHud(
    title: String,
    status: String,
    failed: Boolean,
    speedLabel: String,
    dots: List<Boolean?>,
    showSkip: Boolean,
    tape: @Composable (Modifier) -> Unit,
    onCycleSpeed: () -> Unit,
    onSkip: () -> Unit,
    onStop: () -> Unit,
    onReplay: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        if (failed) StatusRejected.copy(alpha = 0.5f) else LabBorderSoft,
        label = "hudBorder"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DockShape)
            .background(LabSurface.copy(alpha = 0.94f))
            .border(1.dp, borderColor, DockShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = status,
                    color = if (failed) StatusRejected else TextSecondary,
                    fontWeight = if (failed) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 12.sp
                )
                AnimatedContent(
                    targetState = title,
                    transitionSpec = {
                        (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 2 }) togetherWith
                            (fadeOut(tween(120)) + slideOutVertically(tween(160)) { -it / 2 })
                    },
                    label = "hudTitle"
                ) { t ->
                    Text(
                        text = t,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }

            if (failed) {
                DockIconButton(
                    icon = Icons.Outlined.Replay,
                    description = stringResource(R.string.control_replay),
                    onClick = onReplay,
                    modifier = Modifier.testTag("replay_failure_button")
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryPillWhite)
                        .pressScale(onClick = onDismiss)
                        .padding(horizontal = 22.dp)
                        .testTag("dismiss_failure_button")
                ) {
                    Text(stringResource(R.string.control_ok), color = PrimaryPillText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(LabSurfaceElevated)
                        .border(1.dp, LabBorder, CircleShape)
                        .pressScale(onClick = onCycleSpeed)
                        .padding(horizontal = 12.dp)
                        .testTag("speed_toggle_button")
                ) {
                    Text(
                        speedLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }
                if (showSkip) {
                    Spacer(Modifier.width(6.dp))
                    DockIconButton(
                        icon = Icons.Outlined.SkipNext,
                        description = stringResource(R.string.control_skip),
                        onClick = onSkip,
                        modifier = Modifier.testTag("skip_run_button")
                    )
                }
                DockIconButton(
                    icon = Icons.Outlined.Stop,
                    description = stringResource(R.string.control_stop),
                    accent = StatusRejected,
                    active = true,
                    onClick = onStop,
                    modifier = Modifier.testTag("stop_run_button")
                )
            }
        }

        // Ruban 5' -> 3' fourni par l'appelant (gère le masquage des tests cachés)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("5'", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = TextMuted)
            tape(Modifier.weight(1f))
            Text("3'", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = TextMuted)
        }

        if (dots.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                dots.forEach { res ->
                    val segment by animateColorAsState(
                        when (res) {
                            true -> StatusAccepted
                            false -> StatusRejected
                            null -> Color(0xFF38404C)
                        },
                        animationSpec = tween(250),
                        label = "segment"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(segment)
                    )
                }
            }
        }
    }
}

/** Affichage d'un test caché : cadenas et points, sans révéler la chaîne. */
@Composable
fun MaskedTape(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Outlined.Lock, contentDescription = stringResource(R.string.sim_tape_hidden), tint = TextMuted, modifier = Modifier.size(15.dp))
        Text(stringResource(R.string.sim_tape_hidden_dots), fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, color = TextMuted)
    }
}
