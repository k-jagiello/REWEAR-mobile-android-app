package com.example.rewear.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rewear.data.local.dao.ClothingDao
import com.example.rewear.data.local.entity.ClothingEntity
import com.example.rewear.data.local.entity.OutfitEntity
import com.example.rewear.data.local.entity.OutfitItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OutfitCreatorUiState(
    val userClothes: List<ClothingEntity> = emptyList(),
    val initialName: String = "",
    val initialItems: List<ClothingEntity> = emptyList(),
    val draftName: String = "",
    val draftItems: List<ClothingEntity> = emptyList(),
    val saveStatus: SaveStatus = SaveStatus.Idle,
    val fieldErrors: List<ValidationError> = emptyList()
)

class OutfitCreatorViewModel(
    private val clothingDao: ClothingDao,
    private val currentUserId: Long,
    private val onPersistOutfit: suspend (OutfitEntity, List<OutfitItemEntity>) -> Boolean = { _, _ -> true }
) : ViewModel() {

    private val _uiState = MutableStateFlow(OutfitCreatorUiState())
    val uiState: StateFlow<OutfitCreatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            clothingDao.getAll().collect { list ->
                val userList = list.filter { it.user_id == currentUserId }
                _uiState.update { it.copy(userClothes = userList) }
            }
        }
    }

    fun prepareDraft(name: String, items: List<ClothingEntity>) {
        val uniqueItems = items.distinctBy { it.id }
        _uiState.update {
            it.copy(
                initialName = name,
                initialItems = uniqueItems,
                draftName = name,
                draftItems = uniqueItems,
                saveStatus = SaveStatus.Idle,
                fieldErrors = emptyList()
            )
        }
    }

    fun updateDraftName(name: String) {
        _uiState.update { it.copy(draftName = name) }
    }

    fun addItem(item: ClothingEntity) {
        _uiState.update { state ->
            if (state.draftItems.any { it.id == item.id }) state
            else state.copy(draftItems = state.draftItems + item)
        }
    }

    fun removeItem(clothingId: Long) {
        _uiState.update { state ->
            state.copy(draftItems = state.draftItems.filterNot { it.id == clothingId })
        }
    }

    fun replaceItem(oldId: Long, newItem: ClothingEntity) {
        _uiState.update { state ->
            val updated = state.draftItems.map { if (it.id == oldId) newItem else it }.distinctBy { it.id }
            state.copy(draftItems = updated)
        }
    }

    fun saveOutfit(name: String = _uiState.value.draftName, items: List<ClothingEntity> = _uiState.value.draftItems) {
        if (_uiState.value.saveStatus is SaveStatus.Saving) return

        val errors = validate(name, items)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(fieldErrors = emptyList(), saveStatus = SaveStatus.Saving) }
            try {
                val outfit = OutfitEntity(user_id = currentUserId, name = name.trim())
                val links = items.distinctBy { it.id }.map { OutfitItemEntity(outfit_id = outfit.id, clothing_id = it.id) }
                val saved = onPersistOutfit(outfit, links)
                if (saved) {
                    _uiState.update { it.copy(saveStatus = SaveStatus.Success) }
                } else {
                    _uiState.update { it.copy(saveStatus = SaveStatus.Error(ValidationMessages.GENERIC_SAVE_ERROR)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(saveStatus = SaveStatus.Error(ValidationMessages.GENERIC_SAVE_ERROR)) }
            }
        }
    }

    private fun validate(name: String, items: List<ClothingEntity>): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()
        if (name.trim().isEmpty()) {
            errors.add(ValidationError("name", ValidationCodes.NAME_REQUIRED, "Podaj nazwę stylizacji"))
        }
        if (items.isEmpty()) {
            errors.add(ValidationError("items", ValidationCodes.EMPTY_OUTFIT, ValidationMessages.EMPTY_OUTFIT))
        } else {
            val validIds = _uiState.value.userClothes.map { it.id }.toSet()
            val invalid = items.firstOrNull { it.id !in validIds }
            if (invalid != null) {
                errors.add(
                    ValidationError(
                        field = "items_${invalid.id}",
                        code = ValidationCodes.ITEM_UNAVAILABLE,
                        message = ValidationMessages.ITEM_UNAVAILABLE
                    )
                )
            }
        }
        return errors
    }
}