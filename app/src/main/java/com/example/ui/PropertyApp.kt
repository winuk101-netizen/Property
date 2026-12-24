package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.AddEditPropertyScreen
import com.example.ui.screens.ComparePropertiesScreen
import com.example.ui.screens.PropertyDetailScreen
import com.example.ui.screens.PropertyListScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyApp(
    viewModel: PropertyViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showBulkDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    // Handle back press when in selection mode or on Compare tab
    BackHandler(enabled = uiState.screen == PropertyScreen.Main && (uiState.isSelectionMode || uiState.activeTab == AppTab.COMPARE)) {
        viewModel.navigateBack()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        AnimatedContent(
            targetState = uiState.screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition"
        ) { currentScreen ->
            when (currentScreen) {
                is PropertyScreen.AddEdit -> {
                    AddEditPropertyScreen(
                        editingProperty = currentScreen.editingProperty,
                        onSave = viewModel::saveProperty,
                        onBack = viewModel::navigateBack
                    )
                }

                is PropertyScreen.Detail -> {
                    val property = uiState.allProperties.firstOrNull { it.id == currentScreen.propertyId }
                    if (property == null) {
                        LaunchedEffect(Unit) { viewModel.navigateBack() }
                    } else {
                        PropertyDetailScreen(
                            property = property,
                            canCompare = uiState.canCompare,
                            onBack = viewModel::navigateBack,
                            onEdit = viewModel::openEditProperty,
                            onDelete = viewModel::deleteProperty,
                            onCompare = viewModel::openCompareWith,
                            onMessage = showMessage
                        )
                    }
                }

                PropertyScreen.Main -> {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            if (uiState.isSelectionMode) {
                                TopAppBar(
                                    title = {
                                        Text(
                                            text = "${uiState.selectedIds.size} selected",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                    },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = viewModel::exitSelectionMode,
                                            modifier = Modifier.testTag("exit_selection_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_close_selection)
                                            )
                                        }
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = viewModel::selectAllFiltered,
                                            modifier = Modifier.testTag("select_all_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.SelectAll,
                                                contentDescription = stringResource(R.string.cd_select_all)
                                            )
                                        }
                                        IconButton(
                                            onClick = { showBulkDeleteDialog = true },
                                            enabled = uiState.selectedIds.isNotEmpty(),
                                            modifier = Modifier.testTag("delete_selected_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = stringResource(R.string.cd_delete),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    )
                                )
                            } else {
                                TopAppBar(
                                    title = {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = if (uiState.activeTab == AppTab.LIST) {
                                                        stringResource(R.string.app_name)
                                                    } else {
                                                        stringResource(R.string.compare_properties)
                                                    },
                                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.background
                                    )
                                )
                            }
                        },
                        floatingActionButton = {
                            if (uiState.activeTab == AppTab.LIST && !uiState.isSelectionMode) {
                                FloatingActionButton(
                                    onClick = viewModel::openAddProperty,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shape = RoundedCornerShape(18.dp),
                                    elevation = FloatingActionButtonDefaults.elevation(4.dp),
                                    modifier = Modifier
                                        .then(
                                            if (!uiState.canCompare) Modifier.navigationBarsPadding() else Modifier
                                        )
                                        .size(60.dp)
                                        .testTag("add_property_fab")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.cd_add_property),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        },
                        bottomBar = {
                            // Show List / Compare tab bar once 2+ properties are saved!
                            if (uiState.canCompare && !uiState.isSelectionMode) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 3.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    NavigationBarItem(
                                        selected = uiState.activeTab == AppTab.LIST,
                                        onClick = { viewModel.onTabSelected(AppTab.LIST) },
                                        icon = {
                                            Icon(
                                                imageVector = if (uiState.activeTab == AppTab.LIST) {
                                                    Icons.Rounded.HomeWork
                                                } else {
                                                    Icons.Outlined.HomeWork
                                                },
                                                contentDescription = stringResource(R.string.tab_listings)
                                            )
                                        },
                                        label = { Text(stringResource(R.string.tab_listings)) },
                                        modifier = Modifier.testTag("tab_listings")
                                    )

                                    NavigationBarItem(
                                        selected = uiState.activeTab == AppTab.COMPARE,
                                        onClick = { viewModel.onTabSelected(AppTab.COMPARE) },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (uiState.compareProperties.size >= 2) {
                                                        Badge {
                                                            Text("${uiState.compareProperties.size}")
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (uiState.activeTab == AppTab.COMPARE) {
                                                        Icons.Rounded.CompareArrows
                                                    } else {
                                                        Icons.Outlined.CompareArrows
                                                    },
                                                    contentDescription = stringResource(R.string.tab_compare)
                                                )
                                            }
                                        },
                                        label = { Text(stringResource(R.string.tab_compare)) },
                                        modifier = Modifier.testTag("tab_compare")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        when (uiState.activeTab) {
                            AppTab.LIST -> {
                                PropertyListScreen(
                                    uiState = uiState,
                                    onSearchQueryChange = viewModel::onSearchQueryChange,
                                    onSortOptionSelected = viewModel::onSortOptionSelected,
                                    onPropertyClick = viewModel::openDetail,
                                    onPropertyLongClick = viewModel::onPropertyLongPress,
                                    onCompareSelected = viewModel::compareSelectedProperties,
                                    onQuickMessage = showMessage,
                                    contentPadding = innerPadding
                                )
                            }

                            AppTab.COMPARE -> {
                                ComparePropertiesScreen(
                                    allProperties = uiState.allProperties,
                                    selectedProperties = uiState.compareProperties,
                                    onToggleProperty = viewModel::toggleCompareMember,
                                    onOpenDetail = viewModel::openDetail,
                                    onMessage = showMessage,
                                    contentPadding = innerPadding
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBulkDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteDialog = false },
            title = { Text("Delete ${uiState.selectedIds.size} properties?") },
            text = { Text("This will permanently remove the selected properties from your device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBulkDeleteDialog = false
                        viewModel.deleteSelectedProperties()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_bulk_delete_button")
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
