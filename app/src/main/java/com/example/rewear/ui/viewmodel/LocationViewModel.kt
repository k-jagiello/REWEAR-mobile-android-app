package com.example.rewear.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rewear.data.local.entity.ClothingEntity
import com.example.rewear.data.local.entity.LocationEntity
import com.example.rewear.data.local.entity.OutfitEntity
import com.example.rewear.data.local.entity.OutfitItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocationUiState(
    val locations: List<LocationEntity> = emptyList(),
    val selectedLocation: LocationEntity? = null,
    val newPointLat: Double? = null,
    val newPointLon: Double? = null,
    val availableOutfits: List<OutfitEntity> = emptyList(),
    val assignedOutfit: OutfitEntity? = null,
    val assignedOutfitItems: List<ClothingEntity> = emptyList(),
    val previewMediaUri: String? = null,
    val playingAudioUri: String? = null,
    val audioProgress: Float = 0f,
    val audioDuration: Long = 0L,
    val saveStatus: SaveStatus = SaveStatus.Idle,
    val fieldErrors: List<ValidationError> = emptyList()
)

class LocationViewModel(
    private val currentUserId: Long,
    private val onPersistLocation: suspend (LocationEntity) -> Boolean = { true }
) : ViewModel() {

    private var allClothes: List<ClothingEntity> = emptyList()
    private var outfitItemsLinks: List<OutfitItemEntity> = emptyList()

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    fun setReferenceData(
        locations: List<LocationEntity>,
        outfits: List<OutfitEntity>,
        links: List<OutfitItemEntity>,
        clothes: List<ClothingEntity>
    ) {
        allClothes = clothes.filter { it.user_id == currentUserId }
        outfitItemsLinks = links
        val userLocations = locations.filter { it.user_id == currentUserId }
        val userOutfits = outfits.filter { it.user_id == currentUserId }
        _uiState.update { state ->
            state.copy(
                locations = userLocations,
                availableOutfits = userOutfits
            )
        }
    }

    fun selectLocation(id: Long?) {
        val state = _uiState.value
        val found = id?.let { target -> state.locations.find { it.id == target } }
        val outfit = found?.outfit_id?.let { oId -> state.availableOutfits.find { it.id == oId } }
        val items = outfit?.id?.let { oId ->
            val cIds = outfitItemsLinks.filter { it.outfit_id == oId }.map { it.clothing_id }.toSet()
            allClothes.filter { it.id in cIds }
        } ?: emptyList()

        _uiState.update {
            it.copy(
                selectedLocation = found,
                assignedOutfit = outfit,
                assignedOutfitItems = items,
                saveStatus = SaveStatus.Idle,
                fieldErrors = emptyList()
            )
        }
    }

    fun setCoordinates(lat: Double?, lon: Double?) {
        _uiState.update { it.copy(newPointLat = lat, newPointLon = lon) }
    }

    fun saveLocation(location: LocationEntity, lat: Double? = location.latitude, lon: Double? = location.longitude) {
        if (_uiState.value.saveStatus is SaveStatus.Saving) return

        val errors = validate(location, lat, lon)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(fieldErrors = emptyList(), saveStatus = SaveStatus.Saving) }
            try {
                val toSave = location.copy(
                    user_id = currentUserId,
                    latitude = lat!!,
                    longitude = lon!!
                )
                val ok = onPersistLocation(toSave)
                if (ok) {
                    _uiState.update { state ->
                        val updatedList = if (state.locations.any { it.id == toSave.id && toSave.id != 0L }) {
                            state.locations.map { if (it.id == toSave.id) toSave else it }
                        } else {
                            state.locations + toSave
                        }
                        state.copy(
                            locations = updatedList,
                            selectedLocation = toSave,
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

    fun onPhotoClick(uri: String) {
        _uiState.update { it.copy(previewMediaUri = uri) }
    }

    fun onVideoClick(uri: String) {
        _uiState.update { it.copy(previewMediaUri = uri) }
    }

    fun onAudioClick(uri: String) {
        _uiState.update { state ->
            val next = if (state.playingAudioUri == uri) null else uri
            state.copy(playingAudioUri = next)
        }
    }

    fun updateAudioPlayback(progress: Float, duration: Long) {
        _uiState.update { it.copy(audioProgress = progress, audioDuration = duration) }
    }

    private fun validate(location: LocationEntity, lat: Double?, lon: Double?): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (location.name.trim().isEmpty()) {
            errors.add(ValidationError("name", ValidationCodes.NAME_REQUIRED, "Podaj nazwę lokalizacji"))
        }

        if (lat == null || lon == null) {
            errors.add(ValidationError("point", ValidationCodes.POINT_REQUIRED, ValidationMessages.POINT_REQUIRED))
        } else if (lat !in -90.0..90.0 || lon !in -180.0..180.0) {
            errors.add(ValidationError("point", ValidationCodes.POINT_RANGE, ValidationMessages.POINT_RANGE))
        }

        if (location.user_id != currentUserId) {
            errors.add(ValidationError("location", ValidationCodes.ITEM_UNAVAILABLE, "Brak uprawnień do lokalizacji"))
        }

        return errors
    }
}