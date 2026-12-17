package com.example.rewear.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rewear.data.local.dao.ClothingDao
import com.example.rewear.data.local.entity.ClothingEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WardrobeUiState(
    val query: String = "",
    val filters: ClothingFilters = ClothingFilters(),
    val visibleClothes: List<ClothingEntity> = emptyList(),
    val selectedClothing: ClothingEntity? = null,
    val saveStatus: SaveStatus = SaveStatus.Idle,
    val fieldErrors: List<ValidationError> = emptyList()
)

class WardrobeViewModel(
    private val clothingDao: ClothingDao,
    private val currentUserId: Long
) : ViewModel() {

    private var allUserClothes: List<ClothingEntity> = emptyList()

    private val _uiState = MutableStateFlow(WardrobeUiState())
    val uiState: StateFlow<WardrobeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            clothingDao.getAll().collect { list ->
                allUserClothes = list.filter { it.user_id == currentUserId }
                recalculateVisibleClothes()
            }
        }
    }

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
        recalculateVisibleClothes()
    }

    fun setFilters(filters: ClothingFilters) {
        _uiState.update { it.copy(filters = filters) }
        recalculateVisibleClothes()
    }

    fun selectClothing(id: Long?) {
        val found = id?.let { targetId -> allUserClothes.find { it.id == targetId } }
        _uiState.update {
            it.copy(
                selectedClothing = found,
                saveStatus = SaveStatus.Idle,
                fieldErrors = emptyList()
            )
        }
    }

    fun startNewClothing() {
        _uiState.update {
            it.copy(
                selectedClothing = null,
                saveStatus = SaveStatus.Idle,
                fieldErrors = emptyList()
            )
        }
    }

    fun saveClothing(item: ClothingEntity) {
        if (_uiState.value.saveStatus is SaveStatus.Saving) return

        val errors = validate(item)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(fieldErrors = emptyList(), saveStatus = SaveStatus.Saving) }
            try {
                if (item.id == 0L) {
                    clothingDao.insert(item)
                } else {
                    clothingDao.update(item)
                }
                _uiState.update { it.copy(saveStatus = SaveStatus.Success, selectedClothing = item) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(saveStatus = SaveStatus.Error(ValidationMessages.GENERIC_SAVE_ERROR))
                }
            }
        }
    }

    fun deleteClothing(item: ClothingEntity) {
        viewModelScope.launch {
            clothingDao.delete(item)
            if (_uiState.value.selectedClothing?.id == item.id) {
                _uiState.update { it.copy(selectedClothing = null) }
            }
        }
    }

    fun resetSaveStatus() {
        _uiState.update { it.copy(saveStatus = SaveStatus.Idle, fieldErrors = emptyList()) }
    }

    private fun validate(draft: ClothingEntity): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (draft.name.trim().isEmpty()) {
            errors.add(
                ValidationError("name", ValidationCodes.NAME_REQUIRED, ValidationMessages.NAME_REQUIRED)
            )
        }

        if (draft.rating !in 1..5) {
            errors.add(
                ValidationError("rating", ValidationCodes.RATING_RANGE, ValidationMessages.RATING_RANGE)
            )
        }

        if (draft.user_id != currentUserId) {
            errors.add(
                ValidationError("item", ValidationCodes.ITEM_UNAVAILABLE, ValidationMessages.ITEM_UNAVAILABLE)
            )
        } else if (draft.id != 0L) {
            val selected = _uiState.value.selectedClothing
            val existsForUser = allUserClothes.any { it.id == draft.id }
            if (selected == null || selected.id != draft.id || !existsForUser) {
                errors.add(
                    ValidationError("item", ValidationCodes.ITEM_UNAVAILABLE, ValidationMessages.ITEM_UNAVAILABLE)
                )
            }
        }

        return errors
    }

    private fun recalculateVisibleClothes() {
        val current = _uiState.value
        val q = current.query.trim().lowercase()
        val f = current.filters

        val filtered = allUserClothes.filter { item ->
            val matchesQuery = q.isEmpty() || item.name.lowercase().contains(q)
            val matchesCategory = f.category.isNullOrBlank() || item.category.equals(f.category, ignoreCase = true)
            val matchesColor = f.color.isNullOrBlank() ||
                    item.main_color.equals(f.color, ignoreCase = true) ||
                    item.colors.any { it.equals(f.color, ignoreCase = true) }
            val matchesSeason = f.season.isNullOrBlank() || when (f.season.lowercase()) {
                "wiosna", "spring" -> item.spring
                "lato", "summer" -> item.summer
                "jesień", "autumn" -> item.autumn
                "zima", "winter" -> item.winter
                else -> true
            }
            val matchesClean = f.isClean == null || item.is_clean == f.isClean

            matchesQuery && matchesCategory && matchesColor && matchesSeason && matchesClean
        }

        _uiState.update { state ->
            val updatedSelected = state.selectedClothing?.let { sel ->
                allUserClothes.find { it.id == sel.id }
            }
            state.copy(visibleClothes = filtered, selectedClothing = updatedSelected)
        }
    }
}