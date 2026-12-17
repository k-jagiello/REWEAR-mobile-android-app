package com.example.rewear.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.rewear.data.local.dao.ClothingDao

class RewearViewModelFactory(
    private val clothingDao: ClothingDao,
    private val currentUserId: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(WardrobeViewModel::class.java) ->
                WardrobeViewModel(clothingDao, currentUserId) as T
            modelClass.isAssignableFrom(OutfitCreatorViewModel::class.java) ->
                OutfitCreatorViewModel(clothingDao, currentUserId) as T
            modelClass.isAssignableFrom(AssistantViewModel::class.java) ->
                AssistantViewModel(currentUserId) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(clothingDao, currentUserId) as T
            modelClass.isAssignableFrom(LocationViewModel::class.java) ->
                LocationViewModel(currentUserId) as T
            else -> throw IllegalArgumentException("Nieznany ViewModel: ${modelClass.name}")
        }
    }
}