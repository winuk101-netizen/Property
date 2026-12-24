package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.PropertyEntity
import com.example.util.IndianFormat
import com.example.util.PropertyActions
import kotlin.math.abs

@Composable
fun ComparePropertiesScreen(
    allProperties: List<PropertyEntity>,
    selectedProperties: List<PropertyEntity>,
    onToggleProperty: (Long) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onMessage: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    if (allProperties.size < 2) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Add at least 2 properties",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Save 2 or more projects, then long-press them on the list or switch here to compare prices, area, and sq.ft rate side-by-side.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val compareList = if (selectedProperties.size >= 2) selectedProperties else allProperties.take(3)

    val lowestRate = remember(compareList) {
        compareList.map { it.ratePerSqFt }.filter { it > 0.0 }.minOrNull()
    }
    val highestRate = remember(compareList) {
        compareList.map { it.ratePerSqFt }.filter { it > 0.0 }.maxOrNull()
    }
    val lowestAmount = remember(compareList) {
        compareList.map { it.amountRupees }.filter { it > 0.0 }.minOrNull()
    }
    val largestArea = remember(compareList) {
        compareList.map { it.areaSqFt }.filter { it > 0.0 }.maxOrNull()
    }

    val bestRateProp = remember(compareList, lowestRate) {
        lowestRate?.let { min -> compareList.firstOrNull { abs(it.ratePerSqFt - min) < 0.01 } }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Selector chip strip to add/remove properties from comparison
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Comparing ${compareList.size} properties",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
                Text(
                    text = "Tap any chip below to add or remove a project from this comparison.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allProperties, key = { it.id }) { prop ->
                        val isInCompare = compareList.any { it.id == prop.id }
                        FilterChip(
                            selected = isInCompare,
                            onClick = { onToggleProperty(prop.id) },
                            label = {
                                Text(
                                    text = prop.projectName,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = if (isInCompare) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("compare_chip_${prop.id}")
                        )
                    }
                }
            }

            // Best value winner banner
            if (bestRateProp != null && lowestRate != null && highestRate != null && compareList.size >= 2) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lowest Rate / sq.ft",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${bestRateProp.projectName} • ${IndianFormat.formatRate(lowestRate)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            val diff = highestRate - lowestRate
                            if (diff > 1.0) {
                                Text(
                                    text = "Saves ${IndianFormat.formatRate(diff)} vs highest compared option",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Visual rate/sq.ft bar chart card
            if (highestRate != null && highestRate > 0.0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Rate per sq.ft Visual Comparison",
                            style = MaterialTheme.typography.titleMedium
                        )
                        compareList.forEach { prop ->
                            val isLowest = lowestRate != null && prop.ratePerSqFt > 0 && abs(prop.ratePerSqFt - lowestRate) < 0.01
                            val targetRatio = if (prop.ratePerSqFt > 0) (prop.ratePerSqFt / highestRate).toFloat().coerceIn(0.06f, 1f) else 0f
                            val animatedRatio by animateFloatAsState(
                                targetValue = targetRatio,
                                animationSpec = spring(),
                                label = "rate_bar_${prop.id}"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = prop.projectName,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isLowest) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "Best",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (prop.ratePerSqFt > 0) IndianFormat.formatRate(prop.ratePerSqFt) else "—",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isLowest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    if (animatedRatio > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animatedRatio)
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (isLowest) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Side-by-side matrix with sticky left label column
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("comparison_table"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                val labelWidth = 112.dp
                val valueWidth = 148.dp
                val horizontalScroll = rememberScrollState()

                Row(modifier = Modifier.fillMaxWidth()) {
                    // Sticky attribute column
                    Column(
                        modifier = Modifier
                            .width(labelWidth)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    ) {
                        StickyLabelCell("Project", height = 68.dp, isHeader = true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Config", height = 52.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Amount", height = 68.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Area (sq.ft)", height = 54.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Rate / sq.ft", height = 74.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("vs Lowest Rate", height = 54.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Location", height = 62.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Remark", height = 82.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Contact", height = 54.dp)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StickyLabelCell("Number", height = 66.dp)
                    }

                    // Scrollable property value columns
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(horizontalScroll)
                    ) {
                        compareList.forEachIndexed { idx, prop ->
                            val isBestRate = lowestRate != null && prop.ratePerSqFt > 0 && abs(prop.ratePerSqFt - lowestRate) < 0.01
                            val isLowestAmt = lowestAmount != null && prop.amountRupees > 0 && abs(prop.amountRupees - lowestAmount) < 0.01
                            val isBiggest = largestArea != null && prop.areaSqFt > 0 && abs(prop.areaSqFt - largestArea) < 0.01

                            Column(
                                modifier = Modifier
                                    .width(valueWidth)
                                    .background(
                                        if (idx % 2 == 1) {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                            ) {
                                // Header: Project Name (clickable to view details)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(68.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                        .clickable { onOpenDetail(prop.id) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = prop.projectName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Configuration
                                ValueCell(
                                    text = prop.configuration.ifBlank { "—" },
                                    height = 52.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Amount
                                ValueCell(
                                    text = if (prop.amountRupees > 0) IndianFormat.formatCompactRupees(prop.amountRupees) else "—",
                                    subText = if (prop.amountRupees >= 100_000) IndianFormat.formatRupees(prop.amountRupees) else null,
                                    badge = if (isLowestAmt) "Lowest" else null,
                                    highlight = isLowestAmt,
                                    height = 68.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Area
                                ValueCell(
                                    text = if (prop.areaSqFt > 0) IndianFormat.formatArea(prop.areaSqFt) else "—",
                                    badge = if (isBiggest) "Largest" else null,
                                    highlight = isBiggest,
                                    height = 54.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Rate / sq.ft
                                ValueCell(
                                    text = if (prop.ratePerSqFt > 0) IndianFormat.formatRate(prop.ratePerSqFt) else "—",
                                    subText = if (prop.isRateManuallyEdited) "Edited" else "Auto",
                                    badge = if (isBestRate) "Best Rate" else null,
                                    highlight = isBestRate,
                                    height = 74.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Difference vs lowest rate
                                val diffText = when {
                                    lowestRate == null || prop.ratePerSqFt <= 0.0 -> "—"
                                    isBestRate -> "Lowest"
                                    else -> "+₹${IndianFormat.formatIndianNumber(prop.ratePerSqFt - lowestRate, 0)}/sq.ft"
                                }
                                ValueCell(
                                    text = diffText,
                                    highlight = isBestRate,
                                    height = 54.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Location
                                ValueCell(
                                    text = prop.location.ifBlank { "—" },
                                    maxLines = 2,
                                    height = 62.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Remark
                                ValueCell(
                                    text = prop.remark.ifBlank { "—" },
                                    maxLines = 3,
                                    height = 82.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Contact Name
                                ValueCell(
                                    text = prop.contactName.ifBlank { "—" },
                                    maxLines = 2,
                                    height = 54.dp
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Contact Number (tappable to dial)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(66.dp)
                                        .then(
                                            if (prop.contactNumber.isNotBlank()) {
                                                Modifier.clickable {
                                                    if (!PropertyActions.dialNumber(context, prop.contactNumber)) {
                                                        onMessage("Unable to open dialer.")
                                                    }
                                                }
                                            } else Modifier
                                        )
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (prop.contactNumber.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Call,
                                                contentDescription = "Call",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = prop.contactNumber,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "—",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StickyLabelCell(
    text: String,
    height: Dp,
    isHeader: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            style = if (isHeader) {
                MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.labelMedium
            },
            color = if (isHeader) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ValueCell(
    text: String,
    height: Dp,
    subText: String? = null,
    badge: String? = null,
    highlight: Boolean = false,
    maxLines: Int = 1
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(
                if (highlight) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                }
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (!badge.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (highlight) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis
            )
            if (!subText.isNullOrBlank()) {
                Text(
                    text = subText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
