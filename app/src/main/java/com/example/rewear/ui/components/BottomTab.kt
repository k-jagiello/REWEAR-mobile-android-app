package com.example.rewear.ui.components

import androidx.annotation.DrawableRes
import com.example.rewear.R

enum class BottomTab(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
) {
    WARDROBE("wardrobe", "Garderoba", R.drawable.garderoba),
    CREATOR("creator", "Kreator", R.drawable.kreator),
    ASSISTANT("assistant", "Asystent", R.drawable.asystant),
    MAP("map", "Mapa", R.drawable.map),
    PROFILE("profile", "Konto", R.drawable.konto)
}

object AppRoutes {
    const val LOCATION_CREATOR = "location_creator"
    const val LOCATION_DETAILS = "location_details/{locationId}"
    fun locationDetails(locationId: Long) = "location_details/$locationId"
    const val CLOTHING_DETAILS = "clothing_details/{clothingId}"
    fun clothingDetails(clothingId: Long) = "clothing_details/$clothingId"
    const val EDIT_CLOTHING = "edit_clothing/{clothingId}"
    fun editClothing(clothingId: Long) = "edit_clothing/$clothingId"
}