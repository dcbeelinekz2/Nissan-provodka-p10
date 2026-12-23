package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DiagnosticsData
import com.example.data.MeasurementGroup
import com.example.data.PinCheckStatus
import com.example.data.RelayItem
import com.example.data.SymptomGuide
import com.example.data.WiringData
import com.example.ui.components.WireSwatch
import com.example.ui.theme.CautionBorderColor
import com.example.ui.theme.CautionTint
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusIssueRed
import com.example.ui.theme.StatusOkGreen

private enum class HelpSection(val labelRes: Int) {
    SYMPTOMS(R.string.help_section_symptoms),
    RELAYS(R.string.help_section_relays),
    MEASUREMENTS(R.string.help_section_measurements)
}

@Composable
fun HelpScreen(
    pinStatuses: Map<Int, PinCheckStatus>,
    onPinClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf(HelpSection.SYMPTOMS) }
    var expandedSymptomId by remember { mutableStateOf<String?>(DiagnosticsData.symptoms.first().id) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HelpSection.entries.forEach { section ->
                val isSelected = activeSection == section
                OutlinedButton(
                    onClick = { activeSection = section },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("help_section_${section.name.lowercase()}")
                ) {
                    Text(
                        text = stringResource(section.labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.help_open_pin_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (activeSection) {
                HelpSection.SYMPTOMS -> {
                    items(DiagnosticsData.symptoms, key = { it.id }) { guide ->
                        SymptomCard(
                            guide = guide,
                            expanded = expandedSymptomId == guide.id,
                            pinStatuses = pinStatuses,
                            onToggle = {
                                expandedSymptomId = if (expandedSymptomId == guide.id) null else guide.id
                            },
                            onPinClick = onPinClick
                        )
                    }
                }

                HelpSection.RELAYS -> {
                    items(DiagnosticsData.relaysAndFuses, key = { it.id }) { relay ->
                        RelayCard(
                            item = relay,
                            pinStatuses = pinStatuses,
                            onPinClick = onPinClick
                        )
                    }
                }

                HelpSection.MEASUREMENTS -> {
                    item(key = "ect_calculator") {
                        EctCalculatorCard(
                            pinStatus = pinStatuses[31] ?: PinCheckStatus.UNCHECKED,
                            onOpenPin31 = { onPinClick(31) }
                        )
                    }
                    items(DiagnosticsData.measurementGroups, key = { it.id }) { group ->
                        MeasurementCard(
                            group = group,
                            pinStatuses = pinStatuses,
                            onPinClick = onPinClick
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SymptomCard(
    guide: SymptomGuide,
    expanded: Boolean,
    pinStatuses: Map<Int, PinCheckStatus>,
    onToggle: () -> Unit,
    onPinClick: (Int) -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = 500f),
        label = "symptom_chevron"
    )

    Surface(
        modifier = Modifier.fillMaxWidth().testTag("symptom_card_${guide.id}"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(role = Role.Button, onClick = onToggle)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = guide.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp).rotate(rotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring(stiffness = 450f)),
                exit = shrinkVertically(animationSpec = spring(stiffness = 450f))
            ) {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    guide.steps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        guide.pins.forEach { pinNumber ->
                            PinJumpChip(
                                pinNumber = pinNumber,
                                status = pinStatuses[pinNumber] ?: PinCheckStatus.UNCHECKED,
                                onClick = { onPinClick(pinNumber) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelayCard(
    item: RelayItem,
    pinStatuses: Map<Int, PinCheckStatus>,
    onPinClick: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("relay_card_${item.id}"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = item.code,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = item.location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.details,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (item.relatedPins.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.relatedPins.forEach { pinNumber ->
                        PinJumpChip(
                            pinNumber = pinNumber,
                            status = pinStatuses[pinNumber] ?: PinCheckStatus.UNCHECKED,
                            onClick = { onPinClick(pinNumber) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeasurementCard(
    group: MeasurementGroup,
    pinStatuses: Map<Int, PinCheckStatus>,
    onPinClick: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("measure_card_${group.id}"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = group.expectation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (group.warning != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CautionTint,
                    border = BorderStroke(1.dp, CautionBorderColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = CautionBorderColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = group.warning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                group.pins.forEach { pinNumber ->
                    PinJumpChip(
                        pinNumber = pinNumber,
                        status = pinStatuses[pinNumber] ?: PinCheckStatus.UNCHECKED,
                        onClick = { onPinClick(pinNumber) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EctCalculatorCard(
    pinStatus: PinCheckStatus,
    onOpenPin31: () -> Unit
) {
    // Verified Nissan FSM NTC thermistor reference points (kOhm)
    val tempRanges = remember {
        listOf(
            Triple("20°C", 2.1, 2.9),
            Triple("50°C", 0.68, 1.00),
            Triple("80°C", 0.30, 0.33)
        )
    }
    var selectedTempIndex by remember { mutableStateOf(0) }
    var readingText by remember { mutableStateOf("") }

    val (tempLabel, minKohm, maxKohm) = tempRanges[selectedTempIndex]
    val rangeText = "${String.format("%.2f", minKohm)}–${String.format("%.2f", maxKohm)}"
    val parsedValue = readingText.trim().replace(',', '.').toDoubleOrNull()

    Surface(
        modifier = Modifier.fillMaxWidth().testTag("ect_calculator_card"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.ect_calc_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.ect_calc_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tempRanges.forEachIndexed { index, (label, _, _) ->
                    val selected = index == selectedTempIndex
                    OutlinedButton(
                        onClick = { selectedTempIndex = index },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ect_temp_$index")
                    ) {
                        Text(text = label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = readingText,
                    onValueChange = { readingText = it },
                    label = { Text(stringResource(R.string.ect_calc_input_label)) },
                    placeholder = { Text(stringResource(R.string.ect_calc_input_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f).testTag("ect_resistance_input")
                )

                PinJumpChip(
                    pinNumber = 31,
                    status = pinStatus,
                    onClick = onOpenPin31
                )
            }

            if (readingText.isNotBlank()) {
                val (message, color) = when {
                    parsedValue == null || parsedValue < 0.0 ->
                        stringResource(R.string.ect_calc_invalid) to MaterialTheme.colorScheme.onSurfaceVariant
                    parsedValue in minKohm..maxKohm ->
                        "$tempLabel: " + stringResource(R.string.ect_calc_in_range, rangeText) to StatusOkGreen
                    parsedValue < minKohm ->
                        "$tempLabel: " + stringResource(R.string.ect_calc_too_low, rangeText) to CautionBorderColor
                    else ->
                        "$tempLabel: " + stringResource(R.string.ect_calc_too_high, rangeText) to StatusIssueRed
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = color.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().testTag("ect_calc_result")
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PinJumpChip(
    pinNumber: Int,
    status: PinCheckStatus,
    onClick: () -> Unit
) {
    val pinInfo = WiringData.pins[pinNumber] ?: return
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when (status) {
                PinCheckStatus.OK -> StatusOkGreen
                PinCheckStatus.ISSUE -> StatusIssueRed
                PinCheckStatus.UNCHECKED -> MaterialTheme.colorScheme.outline
            }
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("help_pin_chip_$pinNumber")
    ) {
        Text(
            text = pinNumber.toString(),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.width(6.dp))
        WireSwatch(
            colorCode = pinInfo.wireColor,
            cornerRadius = 2.dp,
            modifier = Modifier.width(18.dp).height(8.dp)
        )
        if (status != PinCheckStatus.UNCHECKED) {
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (status == PinCheckStatus.OK) StatusOkGreen else StatusIssueRed)
            )
        }
    }
}
