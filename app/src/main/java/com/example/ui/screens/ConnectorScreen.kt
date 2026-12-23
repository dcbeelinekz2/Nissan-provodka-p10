package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ConnectorSpec
import com.example.data.PinCheckStatus
import com.example.data.PinInfo
import com.example.data.ReportFormatter
import com.example.data.WiringData
import com.example.ui.components.WireSwatch
import com.example.ui.theme.CautionBorderColor
import com.example.ui.theme.CautionTint
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusIssueRed
import com.example.ui.theme.StatusOkGreen

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConnectorScreen(
    selectedPinNumber: Int?,
    scrollToInfoTrigger: Int,
    pinStatuses: Map<Int, PinCheckStatus>,
    pinNotes: Map<Int, String>,
    favoritePins: Set<Int>,
    onPinSelected: (Int) -> Unit,
    onSetPinStatus: (Int, PinCheckStatus) -> Unit,
    onSetPinNote: (Int, String) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onResetChecklist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val verticalScrollState = rememberScrollState()
    val infoBringIntoViewRequester = remember { BringIntoViewRequester() }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(scrollToInfoTrigger) {
        if (scrollToInfoTrigger > 0) {
            infoBringIntoViewRequester.bringIntoView()
        }
    }

    val totalPins = WiringData.pins.size
    val checkedCount = pinStatuses.values.count { it != PinCheckStatus.UNCHECKED }
    val issueCount = pinStatuses.values.count { it == PinCheckStatus.ISSUE }
    val hasDataToReset = checkedCount > 0 || pinNotes.isNotEmpty()

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.checklist_reset_title)) },
            text = { Text(stringResource(R.string.checklist_reset_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetChecklist()
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("checklist_reset_confirm")
                ) {
                    Text(
                        text = stringResource(R.string.checklist_confirm),
                        color = StatusIssueRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.checklist_cancel))
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(verticalScrollState)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Checklist progress summary bar with report share action
        val context = LocalContext.current
        ChecklistProgressCard(
            checkedCount = checkedCount,
            totalPins = totalPins,
            issueCount = issueCount,
            canReset = hasDataToReset,
            onShareClick = {
                val report = ReportFormatter.buildChecklistReport(pinStatuses, pinNotes, favoritePins)
                ReportFormatter.shareReport(context, report)
            },
            onResetClick = { showResetDialog = true }
        )

        // Favorites quick bar (shown when user stars pins)
        if (favoritePins.isNotEmpty()) {
            FavoritesBar(
                favoritePins = favoritePins.sorted(),
                selectedPinNumber = selectedPinNumber,
                pinStatuses = pinStatuses,
                onPinSelected = onPinSelected
            )
        }

        Text(
            text = stringResource(R.string.connector_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        WiringData.connectors.forEach { spec ->
            ConnectorBlock(
                spec = spec,
                selectedPinNumber = selectedPinNumber,
                pinStatuses = pinStatuses,
                favoritePins = favoritePins,
                onPinSelected = onPinSelected
            )
        }

        PinDetailCard(
            pinInfo = selectedPinNumber?.let { WiringData.pins[it] },
            status = selectedPinNumber?.let { pinStatuses[it] } ?: PinCheckStatus.UNCHECKED,
            note = selectedPinNumber?.let { pinNotes[it] }.orEmpty(),
            isFavorite = selectedPinNumber != null && selectedPinNumber in favoritePins,
            onStatusChange = { status ->
                selectedPinNumber?.let { onSetPinStatus(it, status) }
            },
            onNoteChange = { text ->
                selectedPinNumber?.let { onSetPinNote(it, text) }
            },
            onToggleFavorite = {
                selectedPinNumber?.let { onToggleFavorite(it) }
            },
            modifier = Modifier.bringIntoViewRequester(infoBringIntoViewRequester)
        )

        SafetyNoticeCard()

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ChecklistProgressCard(
    checkedCount: Int,
    totalPins: Int,
    issueCount: Int,
    canReset: Boolean,
    onShareClick: () -> Unit,
    onResetClick: () -> Unit
) {
    val progress = if (totalPins > 0) checkedCount.toFloat() / totalPins.toFloat() else 0f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.checklist_progress, checkedCount, totalPins),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (issueCount > 0) {
                        Text(
                            text = "⚠ $issueCount",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = StatusIssueRed
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.testTag("checklist_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.checklist_share_cd),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (canReset) {
                        TextButton(
                            onClick = onResetClick,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("checklist_reset_button")
                        ) {
                            Text(
                                text = stringResource(R.string.checklist_reset),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                color = if (issueCount > 0) CautionBorderColor else StatusOkGreen,
                trackColor = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
private fun FavoritesBar(
    favoritePins: List<Int>,
    selectedPinNumber: Int?,
    pinStatuses: Map<Int, PinCheckStatus>,
    onPinSelected: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.favorites_title),
            style = MaterialTheme.typography.labelSmall,
            color = FavoriteGold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            favoritePins.forEach { pinNumber ->
                val info = WiringData.pins[pinNumber] ?: return@forEach
                val isSelected = selectedPinNumber == pinNumber
                val status = pinStatuses[pinNumber] ?: PinCheckStatus.UNCHECKED
                OutlinedButton(
                    onClick = { onPinSelected(pinNumber) },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else FavoriteGold.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("favorite_chip_$pinNumber")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else FavoriteGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$pinNumber",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    WireSwatch(
                        colorCode = info.wireColor,
                        cornerRadius = 2.dp,
                        modifier = Modifier
                            .width(18.dp)
                            .height(8.dp)
                    )
                    if (status != PinCheckStatus.UNCHECKED) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (status == PinCheckStatus.OK) StatusOkGreen else StatusIssueRed
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectorBlock(
    spec: ConnectorSpec,
    selectedPinNumber: Int?,
    pinStatuses: Map<Int, PinCheckStatus>,
    favoritePins: Set<Int>,
    onPinSelected: (Int) -> Unit
) {
    val rows = remember(spec) { spec.pins.chunked(spec.columns) }
    val title = stringResource(spec.titleRes)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "H.S.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(6.dp)
                    .background(
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                    )
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useHorizontalScroll = spec.columns >= 10 && maxWidth < 368.dp
            val containerShape = RoundedCornerShape(10.dp)
            val baseModifier = Modifier
                .fillMaxWidth()
                .clip(containerShape)
                .border(1.dp, MaterialTheme.colorScheme.outline, containerShape)
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
            val gridModifier = if (useHorizontalScroll) {
                baseModifier.horizontalScroll(rememberScrollState()).padding(4.dp)
            } else {
                baseModifier.padding(4.dp)
            }

            Column(modifier = gridModifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                rows.forEach { rowPins ->
                    Row(
                        modifier = if (useHorizontalScroll) Modifier else Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        rowPins.forEach { pinNumber ->
                            val pinInfo = WiringData.pins[pinNumber]
                            PinCell(
                                pinNumber = pinNumber,
                                pinInfo = pinInfo,
                                isSelected = selectedPinNumber == pinNumber,
                                status = pinStatuses[pinNumber] ?: PinCheckStatus.UNCHECKED,
                                isFavorite = pinNumber in favoritePins,
                                onClick = { onPinSelected(pinNumber) },
                                modifier = if (useHorizontalScroll) Modifier.width(38.dp) else Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinCell(
    pinNumber: Int,
    pinInfo: PinInfo?,
    isSelected: Boolean,
    status: PinCheckStatus,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = pinInfo != null
    val activeCd = if (pinInfo != null) {
        stringResource(R.string.pin_cd_active, pinNumber, pinInfo.title, pinInfo.wireColor)
    } else {
        stringResource(R.string.pin_cd_empty, pinNumber)
    }

    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isActive -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
    }
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        status == PinCheckStatus.OK -> StatusOkGreen
        status == PinCheckStatus.ISSUE -> StatusIssueRed
        isFavorite -> FavoriteGold.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.outline
    }
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .height(50.dp)
            .alpha(if (isActive) 1f else 0.32f)
            .clip(shape)
            .background(backgroundColor)
            .border(
                width = if (isSelected || status != PinCheckStatus.UNCHECKED) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .semantics {
                contentDescription = activeCd
                selected = isSelected
            }
            .testTag("pin_button_$pinNumber")
            .then(if (isActive) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 2.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = pinNumber.toString(),
                color = textColor,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = if (pinNumber >= 100) 10.5.sp else 12.sp,
                lineHeight = 14.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )

            if (pinInfo != null) {
                WireSwatch(
                    colorCode = pinInfo.wireColor,
                    cornerRadius = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(horizontal = 1.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Tiny corner indicators for check status & favorite
        if (status != PinCheckStatus.UNCHECKED) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (status == PinCheckStatus.OK) StatusOkGreen else StatusIssueRed)
            )
        }
        if (isFavorite) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(FavoriteGold)
            )
        }
    }
}

@Composable
private fun PinDetailCard(
    pinInfo: PinInfo?,
    status: PinCheckStatus,
    note: String,
    isFavorite: Boolean,
    onStatusChange: (PinCheckStatus) -> Unit,
    onNoteChange: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pin_info_card"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (pinInfo != null) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {
        AnimatedContent(
            targetState = pinInfo,
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
            },
            label = "pin_detail_transition"
        ) { pin ->
            if (pin == null) {
                Text(
                    text = stringResource(R.string.pin_select_prompt),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            } else {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.pin_title_format, pin.number, pin.title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("pin_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = stringResource(
                                    if (isFavorite) R.string.favorite_remove_cd else R.string.favorite_add_cd
                                ),
                                tint = if (isFavorite) FavoriteGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WireSwatch(
                            colorCode = pin.wireColor,
                            cornerRadius = 3.dp,
                            modifier = Modifier
                                .width(38.dp)
                                .height(14.dp)
                        )
                        Text(
                            text = pin.wireColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = stringResource(R.string.pin_connectors_format, pin.connectors),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = pin.checkInstruction,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Checklist status chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusChip(
                            label = stringResource(R.string.status_unchecked),
                            selected = status == PinCheckStatus.UNCHECKED,
                            activeColor = MaterialTheme.colorScheme.outline,
                            onClick = { onStatusChange(PinCheckStatus.UNCHECKED) },
                            modifier = Modifier.weight(1f).testTag("status_unchecked_button")
                        )
                        StatusChip(
                            label = stringResource(R.string.status_ok),
                            selected = status == PinCheckStatus.OK,
                            activeColor = StatusOkGreen,
                            onClick = { onStatusChange(PinCheckStatus.OK) },
                            modifier = Modifier.weight(1f).testTag("status_ok_button")
                        )
                        StatusChip(
                            label = stringResource(R.string.status_issue),
                            selected = status == PinCheckStatus.ISSUE,
                            activeColor = StatusIssueRed,
                            onClick = { onStatusChange(PinCheckStatus.ISSUE) },
                            modifier = Modifier.weight(1f).testTag("status_issue_button")
                        )
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = onNoteChange,
                        label = { Text(stringResource(R.string.pin_note_label)) },
                        placeholder = { Text(stringResource(R.string.pin_note_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_note_input")
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    selected: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) activeColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
            contentColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) activeColor else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SafetyNoticeCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CautionTint,
        border = BorderStroke(1.dp, CautionBorderColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = CautionBorderColor,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Text(
                text = stringResource(R.string.pin_safety_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
