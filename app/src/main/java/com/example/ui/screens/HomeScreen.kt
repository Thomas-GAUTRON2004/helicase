package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CampaignPack
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.LevelProgress
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.PrimaryPillText
import com.example.ui.theme.PrimaryPillWhite
import com.example.ui.theme.ProtMet
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Ultra-clean, sentence-free HomeScreen with a horizontal track switcher
 * (Génétique / Classique / Rosalind / Automates) and a modern 2-column level grid.
 */
@Composable
fun HomeScreen(
    packs: List<CampaignPack>,
    selectedPackId: String,
    progressMap: Map<String, LevelProgress>,
    onSelectPack: (String) -> Unit,
    onOpenLevel: (LevelDefinition) -> Unit,
    onOpenSandbox: () -> Unit,
    onOpenEditor: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val activePack = packs.firstOrNull { it.id == selectedPackId } ?: packs.first()
    val levels = activePack.levels
    val solvedInPack = levels.count { progressMap[it.id]?.solved == true }
    val allLevels = packs.flatMap { it.levels }
    val totalSolved = allLevels.count { progressMap[it.id]?.solved == true }
    val completion = if (levels.isEmpty()) 0f else solvedInPack.toFloat() / levels.size
    val nextUnsolved = levels.firstOrNull { progressMap[it.id]?.solved != true } ?: levels.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 20.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Clean title + global numeric counter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.home_counter_format, totalSolved, allLevels.size),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (totalSolved == allLevels.size && allLevels.isNotEmpty()) StatusAccepted else TextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    // Sleek horizontal track selector pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        packs.forEach { pack ->
                            val isSelected = pack.id == activePack.id
                            val packSolved = pack.levels.count { progressMap[it.id]?.solved == true }
                            val packDone = packSolved == pack.levels.size && pack.levels.isNotEmpty()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimaryPillWhite else LabSurface)
                                    .border(
                                        width = 1.dp,
                                        color = when {
                                            isSelected -> PrimaryPillWhite
                                            packDone -> StatusAccepted.copy(alpha = 0.55f)
                                            else -> LabBorder
                                        },
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectPack(pack.id) }
                                    .padding(horizontal = 14.dp)
                                    .testTag("pack_tab_${pack.id}")
                            ) {
                                Text(
                                    text = pack.shortTitle,
                                    color = if (isSelected) PrimaryPillText else TextPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "$packSolved/${pack.levels.size}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        isSelected -> PrimaryPillText.copy(alpha = 0.72f)
                                        packDone -> StatusAccepted
                                        else -> TextMuted
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Minimal hairline progress bar for the selected pack
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF282E38))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(completion.coerceAtLeast(0.02f))
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(BioEmerald)
                        )
                    }

                    // Single crisp off-white Play pill for next unsolved level in active pack
                    if (nextUnsolved != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(CircleShape)
                                .background(PrimaryPillWhite)
                                .clickable { onOpenLevel(nextUnsolved) }
                                .testTag("hero_play_button")
                        ) {
                            Text(
                                text = stringResource(R.string.home_level_button_format, nextUnsolved.index, nextUnsolved.title),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PrimaryPillText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.size(8.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = PrimaryPillText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            items(levels, key = { it.id }) { level ->
                CleanLevelTile(
                    level = level,
                    solved = progressMap[level.id]?.solved == true,
                    onClick = { onOpenLevel(level) }
                )
            }
        }
    }
}

@Composable
private fun CleanLevelTile(
    level: LevelDefinition,
    solved: Boolean,
    onClick: () -> Unit
) {
    val isTransform = level.mode == LevelMode.TRANSFORM
    val isProtein = level.mode == LevelMode.PROTEIN
    val accent = when {
        solved -> StatusAccepted
        isProtein -> ProtMet
        isTransform -> BioAmber
        else -> BioCyan
    }
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(shape)
            .background(LabSurface)
            .border(
                width = 1.dp,
                color = if (solved) StatusAccepted.copy(alpha = 0.45f) else if (isProtein) ProtMet.copy(alpha = 0.32f) else LabBorder,
                shape = shape
            )
            .clickable { onClick() }
            .padding(14.dp)
            .testTag("level_card_${level.id}"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (solved) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.desc_validated),
                    tint = StatusAccepted,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = level.index.toString().padStart(2, '0'),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = accent
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = when {
                        isProtein -> Icons.Default.Hub
                        isTransform -> Icons.Default.SwapHoriz
                        else -> Icons.Default.FilterAlt
                    },
                    contentDescription = null,
                    tint = if (isProtein && !solved) ProtMet.copy(alpha = 0.85f) else TextMuted,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${level.width}×${level.height}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        Text(
            text = level.title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 19.sp
        )
    }
}
