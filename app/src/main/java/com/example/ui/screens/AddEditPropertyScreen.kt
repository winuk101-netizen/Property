package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PropertyEntity
import com.example.util.AmountUnit
import com.example.util.IndianFormat

private val ConfigPresets = listOf("1 BHK", "2 BHK", "3 BHK", "4 BHK", "Villa", "Shop", "Plot")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditPropertyScreen(
    editingProperty: PropertyEntity?,
    onSave: (PropertyEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var projectName by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.projectName.orEmpty())
    }
    var configuration by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.configuration.orEmpty())
    }
    var amountUnitKey by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.amountUnit ?: AmountUnit.CR.key)
    }
    var amountText by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.amountInputText.orEmpty())
    }
    var areaText by rememberSaveable(editingProperty?.id) {
        mutableStateOf(
            editingProperty?.areaSqFt?.let { IndianFormat.formatPlainEditableNumber(it) }.orEmpty()
        )
    }
    var isRateManual by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.isRateManuallyEdited ?: false)
    }
    var manualRateText by rememberSaveable(editingProperty?.id) {
        mutableStateOf(
            if (editingProperty?.isRateManuallyEdited == true) {
                IndianFormat.formatPlainEditableNumber(editingProperty.ratePerSqFt)
            } else {
                ""
            }
        )
    }
    var location by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.location.orEmpty())
    }
    var remark by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.remark.orEmpty())
    }
    var contactName by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.contactName.orEmpty())
    }
    var contactNumber by rememberSaveable(editingProperty?.id) {
        mutableStateOf(editingProperty?.contactNumber.orEmpty())
    }

    var projectNameError by remember { mutableStateOf(false) }

    val amountUnit = AmountUnit.fromKey(amountUnitKey)
    val amountRupees = remember(amountText, amountUnit) {
        IndianFormat.toRupees(amountText, amountUnit)
    }
    val areaSqFt = remember(areaText) {
        IndianFormat.parseNumericInput(areaText)
    }
    val autoRate = remember(amountRupees, areaSqFt) {
        IndianFormat.calculateRatePerSqFt(amountRupees, areaSqFt)
    }

    val displayedRateText = if (isRateManual) {
        manualRateText
    } else {
        autoRate?.let { IndianFormat.formatPlainEditableNumber(it) }.orEmpty()
    }

    val finalRateValue = if (isRateManual) {
        IndianFormat.parseNumericInput(manualRateText) ?: 0.0
    } else {
        autoRate ?: 0.0
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (editingProperty == null) {
                            stringResource(R.string.add_property)
                        } else {
                            stringResource(R.string.edit_property)
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("form_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            if (projectName.isBlank()) {
                                projectNameError = true
                                return@Button
                            }
                            val entity = PropertyEntity(
                                id = editingProperty?.id ?: 0L,
                                projectName = projectName.trim(),
                                configuration = configuration.trim(),
                                amountRupees = amountRupees ?: 0.0,
                                amountInputText = amountText.trim(),
                                amountUnit = amountUnit.key,
                                areaSqFt = areaSqFt ?: 0.0,
                                ratePerSqFt = finalRateValue,
                                isRateManuallyEdited = isRateManual,
                                location = location.trim(),
                                remark = remark.trim(),
                                contactName = contactName.trim(),
                                contactNumber = contactNumber.trim(),
                                createdAt = editingProperty?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis()
                            )
                            onSave(entity)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .height(54.dp)
                            .testTag("save_property_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (editingProperty == null) {
                                stringResource(R.string.save_property)
                            } else {
                                stringResource(R.string.update_property)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Project Name
                FormSectionHeader(index = "1", title = stringResource(R.string.label_project_name), required = true)
                OutlinedTextField(
                    value = projectName,
                    onValueChange = {
                        projectName = it
                        if (it.isNotBlank()) projectNameError = false
                    },
                    placeholder = { Text("e.g. Skyline Residency") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Apartment, contentDescription = null)
                    },
                    isError = projectNameError,
                    supportingText = if (projectNameError) {
                        { Text("Please enter a project name") }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_project_name")
                )

                // 2. Configuration
                FormSectionHeader(index = "2", title = stringResource(R.string.label_configuration))
                OutlinedTextField(
                    value = configuration,
                    onValueChange = { configuration = it },
                    placeholder = { Text("e.g. 2 BHK, Shop, Plot") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_configuration")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ConfigPresets.forEach { preset ->
                        FilterChip(
                            selected = configuration.equals(preset, ignoreCase = true),
                            onClick = { configuration = preset },
                            label = { Text(preset) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("config_chip_${preset.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                // 3. Amount + unit switcher (₹ / Lac / Cr)
                FormSectionHeader(index = "3", title = stringResource(R.string.label_amount))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AmountUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = amountUnit == unit,
                            onClick = { amountUnitKey = unit.key },
                            label = {
                                Text(
                                    text = unit.label,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("amount_unit_${unit.key.lowercase()}")
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (input.matches(Regex("^[0-9.,]*$"))) {
                            amountText = input
                        }
                    },
                    placeholder = { Text(amountUnit.hint) },
                    leadingIcon = {
                        Icon(Icons.Outlined.CurrencyRupee, contentDescription = null)
                    },
                    suffix = {
                        if (amountUnit != AmountUnit.RUPEE) {
                            Text(
                                text = amountUnit.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    supportingText = if (amountRupees != null && amountRupees > 0.0) {
                        {
                            Text(
                                text = "Total: ${IndianFormat.formatRupees(amountRupees)} (${IndianFormat.formatCompactRupees(amountRupees)})",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_amount")
                )

                // 4. Area (sq.ft)
                FormSectionHeader(index = "4", title = stringResource(R.string.label_area_sqft))
                OutlinedTextField(
                    value = areaText,
                    onValueChange = { input ->
                        if (input.matches(Regex("^[0-9.,]*$"))) {
                            areaText = input
                        }
                    },
                    placeholder = { Text("e.g. 500") },
                    leadingIcon = {
                        Icon(Icons.Rounded.SquareFoot, contentDescription = null)
                    },
                    suffix = {
                        Text(
                            text = "sq.ft",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_area_sqft")
                )

                // 5. Rate per sq.ft — AUTO-CALCULATED & EDITABLE!
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isRateManual) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isRateManual) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FormSectionHeader(
                                    index = "5",
                                    title = stringResource(R.string.label_rate_sqft)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isRateManual) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isRateManual) Icons.Rounded.Edit else Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (isRateManual) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimary
                                            },
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = if (isRateManual) {
                                                stringResource(R.string.badge_edited)
                                            } else {
                                                stringResource(R.string.badge_auto)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isRateManual) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimary
                                            }
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = isRateManual) {
                                TextButton(
                                    onClick = {
                                        isRateManual = false
                                        manualRateText = ""
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("reset_auto_rate_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = stringResource(R.string.cd_reset_rate),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.reset_auto))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = displayedRateText,
                            onValueChange = { input ->
                                if (input.matches(Regex("^[0-9.,]*$"))) {
                                    isRateManual = true
                                    manualRateText = input
                                }
                            },
                            placeholder = { Text("Auto-calculated (Amount ÷ Area)") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Calculate, contentDescription = null)
                            },
                            suffix = {
                                Text(
                                    text = "/ sq.ft",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_rate_sqft")
                        )

                        // Live formula explanation
                        val formulaText = when {
                            autoRate != null && amountRupees != null && areaSqFt != null -> {
                                val base = "${IndianFormat.formatRupees(amountRupees)} ÷ ${IndianFormat.formatIndianNumber(areaSqFt, 2)} sq.ft = ${IndianFormat.formatRate(autoRate)}"
                                if (isRateManual) {
                                    "Manual rate applied • Auto formula: $base"
                                } else {
                                    base
                                }
                            }
                            else -> "Enter Amount & Area (e.g. 1 Cr ÷ 500 sq.ft = ₹20,000 / sq.ft). You can also edit manually."
                        }
                        Text(
                            text = formulaText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 6. Location
                FormSectionHeader(index = "6", title = stringResource(R.string.label_location))
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    placeholder = { Text("e.g. Baner, Pune") },
                    leadingIcon = {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_location")
                )

                // 7. Remark
                FormSectionHeader(index = "7", title = stringResource(R.string.label_remark))
                OutlinedTextField(
                    value = remark,
                    onValueChange = { remark = it },
                    placeholder = { Text("Write any notes, floor, facing, possession, negotiation…") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Notes, contentDescription = null)
                    },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remark")
                )

                // 8. Contact Name
                FormSectionHeader(index = "8", title = stringResource(R.string.label_contact_name))
                OutlinedTextField(
                    value = contactName,
                    onValueChange = { contactName = it },
                    placeholder = { Text("e.g. Rajesh Sharma (Broker / Builder)") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Person, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_contact_name")
                )

                // 9. Contact Number
                FormSectionHeader(index = "9", title = stringResource(R.string.label_contact_number))
                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    placeholder = { Text("e.g. +91 98765 43210") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Phone, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_contact_number")
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FormSectionHeader(
    index: String,
    title: String,
    required: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = index,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = if (required) "$title *" else title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
