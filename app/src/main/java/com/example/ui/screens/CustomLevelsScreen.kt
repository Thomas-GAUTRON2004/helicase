package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LevelDefinition
import com.example.model.LevelProgress
import com.example.ui.components.ExportCodeDialog
import com.example.ui.components.ImportCodeDialog
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabSurface
import com.example.ui.theme.PrimaryPillText
import com.example.ui.theme.PrimaryPillWhite
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Ultra-clean, sentence-free Atelier screen.
 */
@Composable
fun CustomLevelsScreen(
    customLevels: List<LevelDefinition>,
    progressMap: Map<String, LevelProgress>,
    onCreateNew: () -> Unit,
    onEditLevel: (LevelDefinition) -> Unit,
    onPlayLevel: (LevelDefinition) -> Unit,
    onDeleteLevel: (String) -> Unit,
    onImportRaw: (String) -> Result<LevelDefinition>,
    contentPadding: PaddingValues = PaddingValues()
) {
    var showImportDialog by remember { mutableStateOf(false) }
    var levelToExport by remember { mutableStateOf<LevelDefinition?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = contentPadding.calculateTopPadding() + 20.dp,
                    bottom = contentPadding.calculateBottomPadding()
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = stringResource(R.string.workshop_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (customLevels.isNotEmpty()) {
                    Text(
                        text = customLevels.size.toString(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(PrimaryPillWhite)
                        .clickable { onCreateNew() }
                        .testTag("create_custom_level_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryPillText, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.workshop_create), fontWeight = FontWeight.Bold, color = PrimaryPillText, fontSize = 15.sp)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(LabSurface)
                        .border(1.dp, LabBorder, CircleShape)
                        .clickable { showImportDialog = true }
                        .testTag("import_custom_level_button")
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.workshop_import), fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(22.dp))

            if (customLevels.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridView,
                            contentDescription = null,
                            tint = TextMuted.copy(alpha = 0.55f),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = stringResource(R.string.workshop_empty),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    items(customLevels, key = { it.id }) { level ->
                        CleanCustomLevelRow(
                            level = level,
                            solved = progressMap[level.id]?.solved == true,
                            onPlay = { onPlayLevel(level) },
                            onEdit = { onEditLevel(level) },
                            onExport = { levelToExport = level },
                            onDelete = { onDeleteLevel(level.id) }
                        )
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        ImportCodeDialog(
            title = stringResource(R.string.dialog_import_title),
            helperText = "",
            onDismiss = { showImportDialog = false },
            onImport = { raw -> onImportRaw(raw).map { it.title } }
        )
    }

    levelToExport?.let { lvl ->
        ExportCodeDialog(
            level = lvl,
            board = emptyMap(),
            title = lvl.title,
            onDismiss = { levelToExport = null }
        )
    }
}

@Composable
private fun CleanCustomLevelRow(
    level: LevelDefinition,
    solved: Boolean,
    onPlay: () -> Unit,
    onEdit: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(LabSurface)
            .border(1.dp, if (solved) StatusAccepted.copy(alpha = 0.45f) else LabBorder, shape)
            .clickable { onPlay() }
            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (solved) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusAccepted, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(level.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
            Text(
                text = "${level.width}×${level.height} · ${level.tests.size}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = TextMuted
            )
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.action_edit), tint = BioCyan, modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onExport) {
            Icon(Icons.Default.Share, contentDescription = stringResource(R.string.action_export), tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.action_delete), tint = BioCoral, modifier = Modifier.size(18.dp))
        }
    }
}
