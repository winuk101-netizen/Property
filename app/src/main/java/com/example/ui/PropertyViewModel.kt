package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PropertyEntity
import com.example.data.PropertyRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    LIST,
    COMPARE
}

enum class SortOption(val label: String) {
    NEWEST("Newest"),
    LOWEST_AMOUNT("Lowest Price"),
    LOWEST_RATE("Best Rate/sq.ft"),
    LARGEST_AREA("Largest Area")
}

sealed interface PropertyScreen {
    data object Main : PropertyScreen
    data class AddEdit(val editingProperty: PropertyEntity? = null) : PropertyScreen
    data class Detail(val propertyId: Long) : PropertyScreen
}

data class PropertyUiState(
    val allProperties: List<PropertyEntity> = emptyList(),
    val filteredProperties: List<PropertyEntity> = emptyList(),
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.NEWEST,
    val activeTab: AppTab = AppTab.LIST,
    val screen: PropertyScreen = PropertyScreen.Main,
    val isSelectionMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val compareIds: Set<Long> = emptySet(),
    val isLoaded: Boolean = false
) {
    val canCompare: Boolean get() = allProperties.size >= 2
    val compareProperties: List<PropertyEntity>
        get() = allProperties.filter { it.id in compareIds }
    val selectedDetailProperty: PropertyEntity?
        get() = (screen as? PropertyScreen.Detail)?.let { detail ->
            allProperties.firstOrNull { it.id == detail.propertyId }
        }
}

private data class FilterControls(
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.NEWEST,
    val activeTab: AppTab = AppTab.LIST,
    val screen: PropertyScreen = PropertyScreen.Main,
    val isSelectionMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val compareIds: Set<Long> = emptySet()
)

class PropertyViewModel(
    private val repository: PropertyRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val sortOption = MutableStateFlow(SortOption.NEWEST)
    private val activeTab = MutableStateFlow(AppTab.LIST)
    private val screen = MutableStateFlow<PropertyScreen>(PropertyScreen.Main)
    private val isSelectionMode = MutableStateFlow(false)
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val compareIds = MutableStateFlow<Set<Long>>(emptySet())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    private val firstRow = combine(
        searchQuery,
        sortOption,
        activeTab,
        screen
    ) { q, sort, tab, scr ->
        FilterControls(
            searchQuery = q,
            sortOption = sort,
            activeTab = tab,
            screen = scr
        )
    }

    private val secondRow = combine(
        isSelectionMode,
        selectedIds,
        compareIds
    ) { selMode, selIds, cmpIds ->
        Triple(selMode, selIds, cmpIds)
    }

    private val controlsFlow = combine(firstRow, secondRow) { first, (selMode, selIds, cmpIds) ->
        first.copy(
            isSelectionMode = selMode,
            selectedIds = selIds,
            compareIds = cmpIds
        )
    }

    val uiState: StateFlow<PropertyUiState> = combine(
        repository.allProperties,
        controlsFlow
    ) { items, controls ->
        val validIds = items.mapTo(mutableSetOf()) { it.id }
        val cleanSelected = controls.selectedIds.intersect(validIds)
        val cleanCompare = controls.compareIds.intersect(validIds).ifEmpty {
            if (items.size >= 2) items.take(3).mapTo(mutableSetOf()) { it.id } else emptySet()
        }
        val query = controls.searchQuery.trim().lowercase()

        val filtered = items
            .filter { item ->
                if (query.isEmpty()) {
                    true
                } else {
                    item.projectName.lowercase().contains(query) ||
                        item.configuration.lowercase().contains(query) ||
                        item.location.lowercase().contains(query) ||
                        item.remark.lowercase().contains(query) ||
                        item.contactName.lowercase().contains(query) ||
                        item.contactNumber.lowercase().contains(query)
                }
            }
            .let { list ->
                when (controls.sortOption) {
                    SortOption.NEWEST -> list.sortedByDescending { it.updatedAt }
                    SortOption.LOWEST_AMOUNT -> list.sortedWith(
                        compareBy<PropertyEntity> { if (it.amountRupees > 0) 0 else 1 }
                            .thenBy { it.amountRupees }
                    )
                    SortOption.LOWEST_RATE -> list.sortedWith(
                        compareBy<PropertyEntity> { if (it.ratePerSqFt > 0) 0 else 1 }
                            .thenBy { it.ratePerSqFt }
                    )
                    SortOption.LARGEST_AREA -> list.sortedByDescending { it.areaSqFt }
                }
            }

        val resolvedTab = if (controls.activeTab == AppTab.COMPARE && items.size < 2) {
            AppTab.LIST
        } else {
            controls.activeTab
        }

        PropertyUiState(
            allProperties = items,
            filteredProperties = filtered,
            searchQuery = controls.searchQuery,
            sortOption = controls.sortOption,
            activeTab = resolvedTab,
            screen = controls.screen,
            isSelectionMode = controls.isSelectionMode && items.isNotEmpty(),
            selectedIds = cleanSelected,
            compareIds = cleanCompare,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PropertyUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSortOptionSelected(option: SortOption) {
        sortOption.value = option
    }

    fun onTabSelected(tab: AppTab) {
        if (tab == AppTab.COMPARE && uiState.value.allProperties.size < 2) {
            _events.tryEmit("Save at least 2 properties to compare.")
            return
        }
        activeTab.value = tab
        if (tab == AppTab.COMPARE) {
            isSelectionMode.value = false
            selectedIds.value = emptySet()
            val currentCompare = compareIds.value.intersect(
                uiState.value.allProperties.mapTo(mutableSetOf()) { it.id }
            )
            if (currentCompare.size < 2) {
                compareIds.value = uiState.value.allProperties.take(3).mapTo(mutableSetOf()) { it.id }
            }
        }
        screen.value = PropertyScreen.Main
    }

    fun openAddProperty() {
        exitSelectionMode()
        screen.value = PropertyScreen.AddEdit(editingProperty = null)
    }

    fun openEditProperty(property: PropertyEntity) {
        exitSelectionMode()
        screen.value = PropertyScreen.AddEdit(editingProperty = property)
    }

    fun openDetail(propertyId: Long) {
        if (isSelectionMode.value) {
            toggleSelection(propertyId)
            return
        }
        screen.value = PropertyScreen.Detail(propertyId)
    }

    fun navigateBack() {
        when (screen.value) {
            is PropertyScreen.AddEdit -> screen.value = PropertyScreen.Main
            is PropertyScreen.Detail -> screen.value = PropertyScreen.Main
            PropertyScreen.Main -> {
                if (isSelectionMode.value) {
                    exitSelectionMode()
                } else if (activeTab.value == AppTab.COMPARE) {
                    activeTab.value = AppTab.LIST
                }
            }
        }
    }

    fun onPropertyLongPress(propertyId: Long) {
        if (!isSelectionMode.value) {
            isSelectionMode.value = true
            selectedIds.value = setOf(propertyId)
        } else {
            toggleSelection(propertyId)
        }
    }

    fun toggleSelection(propertyId: Long) {
        val current = selectedIds.value.toMutableSet()
        if (!current.add(propertyId)) {
            current.remove(propertyId)
        }
        selectedIds.value = current
        if (current.isEmpty()) {
            isSelectionMode.value = false
        }
    }

    fun selectAllFiltered() {
        val allFiltered = uiState.value.filteredProperties.mapTo(mutableSetOf()) { it.id }
        if (allFiltered.isEmpty()) return
        isSelectionMode.value = true
        selectedIds.value = if (selectedIds.value.containsAll(allFiltered)) {
            emptySet<Long>().also { isSelectionMode.value = false }
        } else {
            allFiltered
        }
    }

    fun exitSelectionMode() {
        isSelectionMode.value = false
        selectedIds.value = emptySet()
    }

    fun compareSelectedProperties() {
        val chosen = selectedIds.value
        if (chosen.size < 2) {
            _events.tryEmit("Select at least 2 properties to compare.")
            return
        }
        compareIds.value = chosen
        isSelectionMode.value = false
        selectedIds.value = emptySet()
        activeTab.value = AppTab.COMPARE
        screen.value = PropertyScreen.Main
    }

    fun toggleCompareMember(propertyId: Long) {
        val allIds = uiState.value.allProperties.mapTo(mutableSetOf()) { it.id }
        val current = compareIds.value.intersect(allIds).toMutableSet()
        if (propertyId in current) {
            if (current.size <= 2) {
                _events.tryEmit("Keep at least 2 properties in comparison.")
                return
            }
            current.remove(propertyId)
        } else {
            current.add(propertyId)
        }
        compareIds.value = current
    }

    fun openCompareWith(propertyId: Long) {
        val others = uiState.value.allProperties
            .filter { it.id != propertyId }
            .take(2)
            .map { it.id }
        if (others.isEmpty()) {
            _events.tryEmit("Add one more property to compare side-by-side.")
            return
        }
        compareIds.value = (listOf(propertyId) + others).toSet()
        activeTab.value = AppTab.COMPARE
        screen.value = PropertyScreen.Main
    }

    fun saveProperty(property: PropertyEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (property.id == 0L) {
                val newId = repository.insert(property.copy(createdAt = now, updatedAt = now))
                _events.tryEmit("Saved \"${property.projectName}\"")
                // Pre-populate compare list cleanly if user just saved their 2nd or 3rd property
                if (compareIds.value.size < 3) {
                    compareIds.value = compareIds.value + newId
                }
            } else {
                repository.update(property.copy(updatedAt = now))
                _events.tryEmit("Updated \"${property.projectName}\"")
            }
            screen.value = PropertyScreen.Main
        }
    }

    fun deleteProperty(property: PropertyEntity) {
        viewModelScope.launch {
            repository.delete(property)
            selectedIds.value = selectedIds.value - property.id
            compareIds.value = compareIds.value - property.id
            if (selectedIds.value.isEmpty()) {
                isSelectionMode.value = false
            }
            if ((screen.value as? PropertyScreen.Detail)?.propertyId == property.id) {
                screen.value = PropertyScreen.Main
            }
            _events.tryEmit("Deleted \"${property.projectName}\"")
        }
    }

    fun deleteSelectedProperties() {
        val toDeleteIds = selectedIds.value
        if (toDeleteIds.isEmpty()) return
        val targets = uiState.value.allProperties.filter { it.id in toDeleteIds }
        viewModelScope.launch {
            targets.forEach { repository.delete(it) }
            exitSelectionMode()
            compareIds.value = compareIds.value - toDeleteIds
            _events.tryEmit("Deleted ${targets.size} properties")
        }
    }

    companion object {
        fun factory(repository: PropertyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PropertyViewModel(repository) as T
                }
            }
    }
}
