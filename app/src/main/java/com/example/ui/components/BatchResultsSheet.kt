package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.DnaSimulator
import com.example.model.BatchRunResult
import com.example.model.TestCaseResult
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorderSoft
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.PrimaryPillText
import com.example.ui.theme.PrimaryPillWhite
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Feuille modale de résultats après l'exécution d'une suite de tests.
 */
@Composable
fun BatchResultsContent(
    levelLabel: String,
    levelTitle: String,
    batch: BatchRunResult,
    isProteinMode: Boolean = false,
    hasNextLevel: Boolean,
    onTraceCase: (TestCaseResult) -> Unit,
    onNextLevel: () -> Unit,
    onClose: () -> Unit
) {
    var showDetails by remember { mutableStateOf(!batch.allPassed) }
    val stampColor = if (batch.allPassed) StatusAccepted else StatusRejected
    val stampBg = if (batch.allPassed) Color(0xFF1A362C) else Color(0xFF38222B)
    val emptyLabel = stringResource(R.string.sim_tape_empty)
    val hiddenLabel = stringResource(R.string.sim_tape_hidden)
    val hiddenDots = stringResource(R.string.sim_tape_hidden_dots)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 22.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(levelLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary, fontSize = 12.sp)
                Text(
                    levelTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .rotate(-8f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(stampBg)
                    .border(2.dp, stampColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = stringResource(if (batch.allPassed) R.string.result_stamp_passed else R.string.result_stamp_failed),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = stampColor,
                    letterSpacing = 1.sp
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = LabBorderSoft)
            ResultStatRow(
                stringResource(R.string.result_stat_tests),
                "${batch.passedCount}/${batch.totalCount}",
                if (batch.allPassed) StatusAccepted else TextPrimary
            )
            HorizontalDivider(color = LabBorderSoft)
            ResultStatRow(stringResource(R.string.result_stat_parts), batch.partCount.toString(), TextPrimary)
            HorizontalDivider(color = LabBorderSoft)
            ResultStatRow(stringResource(R.string.result_stat_cycles), batch.averageSteps.toString(), TextPrimary)
            HorizontalDivider(color = LabBorderSoft)
        }

        if (showDetails) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(batch.results, key = { it.testCase.id }) { item ->
                    val accent = if (item.passed) StatusAccepted else StatusRejected
                    val hidden = item.testCase.isHidden
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LabSurfaceElevated)
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(enabled = !hidden) { onTraceCase(item) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (item.passed) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        if (hidden) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = hiddenLabel,
                                    tint = TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = hiddenDots,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }
                        } else {
                            DnaTapeRibbon(
                                tape = item.testCase.input,
                                beadSize = 18.dp,
                                solid = true,
                                dashedEmpty = true,
                                emptyLabel = emptyLabel,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (isProteinMode && !hidden && item.passed && item.testCase.expectedOutput != null) {
                            ProteinChainRibbon(
                                chain = item.simulation.finalProtein,
                                beadSize = 18.dp,
                                solid = true,
                                dashedEmpty = true,
                                emptyLabel = emptyLabel
                            )
                        } else {
                            val rightLabel = when {
                                hidden -> if (item.passed) "✓" else "✗"
                                item.failureReasonFr != null -> "✗"
                                item.testCase.expectedOutput != null -> "→ ${DnaSimulator.formatTape(if (isProteinMode) item.simulation.finalProtein else item.simulation.finalTape)}"
                                else -> "✓"
                            }
                            Text(
                                rightLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(CircleShape)
                .background(PrimaryPillWhite)
                .clickable {
                    if (batch.allPassed && hasNextLevel) onNextLevel()
                    else onClose()
                }
        ) {
            Text(
                text = stringResource(
                    when {
                        batch.allPassed && hasNextLevel -> R.string.result_action_next
                        batch.allPassed -> R.string.control_ok
                        else -> R.string.result_action_fix
                    }
                ),
                color = PrimaryPillText,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(onClick = { showDetails = !showDetails }) {
                Text(
                    text = stringResource(if (showDetails) R.string.result_toggle_hide else R.string.result_toggle_details),
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
            TextButton(onClick = onClose) {
                Text(stringResource(R.string.result_close), color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ResultStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = valueColor
        )
    }
}
