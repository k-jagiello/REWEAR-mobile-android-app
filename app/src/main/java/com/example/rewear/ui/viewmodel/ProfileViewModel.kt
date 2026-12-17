package com.example.rewear.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rewear.data.local.dao.ClothingDao
import com.example.rewear.data.local.entity.ClothingEntity
import com.example.rewear.data.local.entity.OutfitEntity
import com.example.rewear.data.local.entity.OutfitItemEntity
import com.example.rewear.data.local.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserEntity? = null,
    val clothesCount: Int = 0,
    val outfitsCount: Int = 0,
    val friendsCount: Int = 0,
    val savedOutfits: List<OutfitEntity> = emptyList(),
    val laundryList: List<ClothingEntity> = emptyList(),
    val selectedOutfit: OutfitEntity? = null,
    val selectedOutfitItems: List<ClothingEntity> = emptyList(),
    val saveStatus: SaveStatus = SaveStatus.Idle
)

class ProfileViewModel(
    private val clothingDao: ClothingDao,
    private val currentUserId: Long,
    initialUser: UserEntity? = null,
    private val onPersistProfilePhoto: suspend (String) -> Boolean = { true }
) : ViewModel() {

    private var allUserClothes: List<ClothingEntity> = emptyList()
    private var outfitItemsLinks: List<OutfitItemEntity> = emptyList()

    private val _uiState = MutableStateFlow(ProfileUiState(user = initialUser))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            clothingDao.getAll().collect { list ->
                allUserClothes = list.filter { it.user_id == currentUserId }
                _uiState.update { state ->
                    state.copy(
                        clothesCount = allUserClothes.size,
                        laundryList = allUserClothes.filter { !it.is_clean },
                        selectedOutfitItems = resolveOutfitItems(state.selectedOutfit?.id)
                    )
                }
            }
        }
    }

    fun setOutfitsData(outfits: List<OutfitEntity>, links: List<OutfitItemEntity>, friendsCount: Int = 0) {
        val userOutfits = outfits.filter { it.user_id == currentUserId }
        outfitItemsLinks = links
        _uiState.update {
            it.copy(
                savedOutfits = userOutfits,
                outfitsCount = userOutfits.size,
                friendsCount = friendsCount,
                selectedOutfitItems = resolveOutfitItems(it.selectedOutfit?.id)
            )
        }
    }

    fun updateProfilePhoto(uri: String) {
        if (_uiState.value.saveStatus is SaveStatus.Saving) return

        viewModelScope.launch {
            _uiState.update { it.copy(saveStatus = SaveStatus.Saving) }
            try {
                val ok = onPersistProfilePhoto(uri)
                if (ok) {
                    _uiState.update { state ->
                        state.copy(
                            user = state.user?.copy(profile_photo = uri),
                            saveStatus = SaveStatus.Success
                        )
                    }
                } else {
                    _uiState.update { it.copy(saveStatus = SaveStatus.Error(ValidationMessages.GENERIC_SAVE_ERROR)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(saveStatus = SaveStatus.Error(ValidationMessages.GENERIC_SAVE_ERROR)) }
            }
        }
    }

    fun selectOutfit(id: Long?) {
        val found = id?.let { target -> _uiState.value.savedOutfits.find { it.id == target } }
        _uiState.update {
            it.copy(
                selectedOutfit = found,
                selectedOutfitItems = resolveOutfitItems(found?.id)
            )
        }
    }

    private fun resolveOutfitItems(outfitId: Long?): List<ClothingEntity> {
        if (outfitId == null) return emptyList()
        val clothingIds = outfitItemsLinks.filter { it.outfit_id == outfitId }.map { it.clothing_id }.toSet()
        return allUserClothes.filter { it.id in clothingIds }
    }
}